package mkvbridge

import (
	"context"
	"fmt"
	"os"
	"path/filepath"
	"strings"
	"unicode"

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
		switch track.Type {
		case matroska.VideoTrack, matroska.SubtitleTrack:
			expected[i] = "PlayMax"
			continue
		case matroska.AudioTrack:
			// Audio titles are normalized below; other track types are preserved.
		default:
			continue
		}
		lang := ""
		if track.LanguageBCP47 != "" {
			lang = track.LanguageBCP47
		} else if track.LanguagePresent {
			lang = track.Language
		}
		label := playMaxLanguageLabel(lang)
		// Some MKV files leave the language field empty/undefined but include
		// a clear language token in the track title (for example "@MoviesU2 - Telugu").
		// Use only an exact supported language token; never infer from uploader names.
		if label == "" {
			label = playMaxLanguageFromTrackName(track.Name)
		}
		if label != "" {
			expected[i] = playMaxTrackName(track.Name, label, track.ChannelLayout())
		}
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
		// Normalize the Segment (global) title as well as every video and
		// subtitle TrackName. This prevents uploader tags such as @MoviesU2
		// from leaking into VLC/MX Player while preserving language metadata.
		file.Info.Title = "PlayMax"
		for i := range file.Tracks {
			if title, ok := expected[i]; ok {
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
	if verified.Info.Title != "PlayMax" {
		return "", fmt.Errorf("global title verification failed; original download was left unchanged")
	}
	for index, title := range expected {
		if index >= len(verified.Tracks) || verified.Tracks[index].Type != source.Tracks[index].Type || verified.Tracks[index].Name != title {
			return "", fmt.Errorf("track title verification failed; original download was left unchanged")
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
	return fmt.Sprintf("Updated PlayMax global title and %d track title(s).", len(expected)), nil
}

func playMaxTrackName(_ string, languageLabel string, channelLayout string) string {
	// VLC and other players append the Matroska language metadata to the
	// displayed track title. Keep the language out of TrackName so it appears
	// only once in the player UI; channel layout still distinguishes tracks.
	_ = languageLabel
	label := "PlayMax"
	switch strings.ToLower(strings.TrimSpace(channelLayout)) {
	case "mono":
		return label + " - 1.0"
	case "stereo":
		return label + " - 2.0"
	case "5.1", "5.1(side)":
		return label + " - 5.1"
	case "7.1":
		return label + " - 7.1"
	default:
		return label
	}
}

func playMaxLanguageFromTrackName(name string) string {
	words := strings.FieldsFunc(strings.ToLower(name), func(r rune) bool {
		return !unicode.IsLetter(r)
	})
	for _, word := range words {
		switch word {
		case "telugu":
			return "Telugu"
		case "tamil":
			return "Tamil"
		case "hindi":
			return "Hindi"
		case "malayalam":
			return "Malayalam"
		case "kannada":
			return "Kannada"
		}
	}
	return ""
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
