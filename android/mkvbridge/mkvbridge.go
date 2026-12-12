package mkvbridge

import (
	"context"
	"fmt"
	"strings"

	"github.com/gravity-zero/mkvgo/matroska"
)

// RenameAudioTrackTitles changes only audio TrackEntry names in-place.
// It skips tracks whose language is not explicitly present in the source file.
func RenameAudioTrackTitles(path string) (string, error) {
	ctx := context.Background()
	container, err := matroska.OpenMeta(ctx, path)
	if err != nil {
		return "", fmt.Errorf("read MKV metadata: %w", err)
	}

	changed := 0
	for i := range container.Tracks {
		track := &container.Tracks[i]
		if track.Type != matroska.AudioTrack {
			continue
		}
		lang := ""
		if track.LanguageBCP47 != "" {
			lang = track.LanguageBCP47
		} else if track.LanguagePresent {
			lang = track.Language
		}
		label := playMaxLanguageLabel(lang)
		if label == "" {
			continue
		}
		track.Name = "PLAY MAX " + label
		changed++
	}
	if changed == 0 {
		return "No audio tracks with a supported, explicitly declared language were found.", nil
	}

	err = matroska.EditInPlace(ctx, path, func(file *matroska.Container) {
		for i := range file.Tracks {
			if file.Tracks[i].Type != matroska.AudioTrack {
				continue
			}
			lang := ""
			if file.Tracks[i].LanguageBCP47 != "" {
				lang = file.Tracks[i].LanguageBCP47
			} else if file.Tracks[i].LanguagePresent {
				lang = file.Tracks[i].Language
			}
			if label := playMaxLanguageLabel(lang); label != "" {
				file.Tracks[i].Name = "PLAY MAX " + label
			}
		}
	})
	if err != nil {
		return "", fmt.Errorf("in-place MKV metadata update failed; original file was not replaced: %w", err)
	}
	return fmt.Sprintf("Updated %d audio track title(s).", changed), nil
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
