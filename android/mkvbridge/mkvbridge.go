package mkvbridge

import (
	"context"
	"fmt"
	"os"
	"path/filepath"
	"strings"

	"github.com/gravity-zero/mkvgo/matroska"
)

// RenameAudioTrackTitles edits only audio TrackEntry names. It writes and
// validates a sibling temporary file first, then atomically replaces the
// original. Unknown or absent language metadata is never guessed.
func RenameAudioTrackTitles(path string) (string, error) {
	ctx := context.Background()
	source, err := matroska.OpenMeta(ctx, path)
	if err != nil {
		return "", fmt.Errorf("read MKV metadata: %w", err)
	}

	expected := make(map[int]string)
	for i := range source.Tracks {
		track := &source.Tracks[i]
		if track.Type != matroska.AudioTrack {
			continue
		}
		lang := ""
		if track.LanguageBCP47 != "" {
			lang = track.LanguageBCP47
		} else if track.LanguagePresent {
			lang = track.Language
		}
		if label := playMaxLanguageLabel(lang); label != "" {
			expected[i] = playMaxTrackName(track.Name, label)
		}
	}
	if len(expected) == 0 {
		return "No audio tracks with a supported, explicitly declared language were found.", nil
	}

	dir := filepath.Dir(path)
	base := filepath.Base(path)
	tempPath := filepath.Join(dir, "."+base+".playmax-metadata-tmp")
	mode := os.O_CREATE | os.O_EXCL | os.O_WRONLY
	reservation, err := os.OpenFile(tempPath, mode, 0600)
	if err != nil {
		return "", fmt.Errorf("cannot reserve safe temporary file beside the download: %w", err)
	}
	if err := reservation.Close(); err != nil {
		_ = os.Remove(tempPath)
		return "", fmt.Errorf("close temporary file reservation: %w", err)
	}
	_ = os.Remove(tempPath)
	defer os.Remove(tempPath)

	err = matroska.EditMetadata(ctx, path, tempPath, func(file *matroska.Container) {
		for i := range file.Tracks {
			if title, ok := expected[i]; ok && file.Tracks[i].Type == matroska.AudioTrack {
				file.Tracks[i].Name = title
			}
		}
	})
	if err != nil {
		return "", fmt.Errorf("safe metadata copy failed; original download was left unchanged: %w", err)
	}

	verified, err := matroska.OpenMeta(ctx, tempPath)
	if err != nil {
		return "", fmt.Errorf("temporary MKV verification failed; original download was left unchanged: %w", err)
	}
	if len(verified.Tracks) != len(source.Tracks) {
		return "", fmt.Errorf("track count changed during metadata edit; original download was left unchanged")
	}
	for index, title := range expected {
		if index >= len(verified.Tracks) || verified.Tracks[index].Type != matroska.AudioTrack || verified.Tracks[index].Name != title {
			return "", fmt.Errorf("audio title verification failed; original download was left unchanged")
		}
	}

	info, err := os.Stat(path)
	if err != nil {
		return "", fmt.Errorf("cannot inspect original download; original was left unchanged: %w", err)
	}
	if err := os.Chmod(tempPath, info.Mode().Perm()); err != nil {
		return "", fmt.Errorf("cannot preserve download permissions; original was left unchanged: %w", err)
	}
	out, err := os.OpenFile(tempPath, os.O_RDWR, 0)
	if err != nil {
		return "", fmt.Errorf("cannot open verified temporary file; original was left unchanged: %w", err)
	}
	if err := out.Sync(); err != nil {
		_ = out.Close()
		return "", fmt.Errorf("cannot sync verified temporary file; original was left unchanged: %w", err)
	}
	if err := out.Close(); err != nil {
		return "", fmt.Errorf("cannot close verified temporary file; original was left unchanged: %w", err)
	}

	if err := os.Rename(tempPath, path); err != nil {
		return "", fmt.Errorf("atomic replacement failed; original download was left unchanged: %w", err)
	}
	return fmt.Sprintf("Updated %d audio track title(s).", len(expected)), nil
}

func playMaxTrackName(originalName, languageLabel string) string {
	// Keep one PLAY MAX brand and one language label. Discard any source
	// channel/uploader prefix before the declared language.
	name := strings.TrimSpace(originalName)
	lower := strings.ToLower(name)
	label := strings.ToLower(languageLabel)
	if index := strings.Index(lower, label); index >= 0 {
		details := strings.TrimSpace(name[index:])
		details = strings.TrimLeft(details, " -_:.")
		// Remove repeated language tokens in the track title, e.g.
		// "Telugu - DDP5.1 - Telugu" -> "Telugu - DDP5.1".
		parts := strings.FieldsFunc(details, func(r rune) bool {
			return r == '-' || r == '|' || r == '–' || r == '—'
		})
		cleaned := make([]string, 0, len(parts))
		languageSeen := false
		for _, part := range parts {
			part = strings.TrimSpace(part)
			if part == "" {
				continue
			}
			if strings.EqualFold(part, languageLabel) {
				if languageSeen {
					continue
				}
				languageSeen = true
			}
			cleaned = append(cleaned, part)
		}
		if len(cleaned) > 0 {
			return "Pay Max - " + strings.Join(cleaned, " - ")
		}
	}
	// No source title: use one brand and the explicitly declared language.
	return "Pay Max - " + languageLabel
}

func playMaxLanguageLabel(language string) string {
	code := strings.ToLower(strings.TrimSpace(language))
	if cut := strings.IndexAny(code, "-_"); cut >= 0 {
		code = code[:cut]
	}
	switch code {
	case "tel", "te":
		return "Telugu"
	case "tam", "ta":
		return "Tamil"
	case "hin", "hi":
		return "Hindi"
	case "mal", "ml":
		return "Malayalam"
	case "kan", "kn":
		return "Kannada"
	default:
		return ""
	}
}
