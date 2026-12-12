package mkvbridge

// These unit tests cover the brand/language normalization used by the Android bridge.

import "testing"

func TestPlayMaxTrackNameUsesSingleBrandAndLanguage(t *testing.T) {
	tests := []struct {
		name, input, language, channels, want string
	}{
		{"Telugu 5.1 keeps language out of title", "Uploader Telugu", "Telugu", "5.1(side)", "PLAY MAX - 5.1"},
		{"Telugu stereo keeps language out of title", "Uploader Telugu", "Telugu", "stereo", "PLAY MAX - 2.0"},
		{"mono is identified", "Uploader Tamil", "Tamil", "mono", "PLAY MAX - 1.0"},
		{"unknown layout keeps brand", "Uploader Hindi", "Hindi", "", "PLAY MAX"},
		{"no source title", "", "Telugu", "stereo", "PLAY MAX - 2.0"},
	}
	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			if got := playMaxTrackName(tt.input, tt.language, tt.channels); got != tt.want {
				t.Fatalf("playMaxTrackName() = %q, want %q", got, tt.want)
			}
		})
	}
}

func TestPlayMaxLanguageLabelUsesExplicitSupportedCodes(t *testing.T) {
	tests := map[string]string{
		"tel": "Telugu", "te": "Telugu", "te-IN": "Telugu",
		"tam": "Tamil", "ta": "Tamil", "ta-IN": "Tamil",
		"hin": "Hindi", "hi": "Hindi", "hi-IN": "Hindi",
		"mal": "Malayalam", "ml": "Malayalam", "ml-IN": "Malayalam",
		"kan": "Kannada", "kn": "Kannada", "kn-IN": "Kannada",
		"eng": "", "und": "", "": "",
	}
	for input, want := range tests {
		t.Run(input, func(t *testing.T) {
			if got := playMaxLanguageLabel(input); got != want {
				t.Fatalf("playMaxLanguageLabel(%q) = %q, want %q", input, got, want)
			}
		})
	}
}

func TestPlayMaxLanguageFromTrackNameUsesOnlyExplicitLanguageTokens(t *testing.T) {
	tests := map[string]string{
		"@MoviesU2 - Telugu": "Telugu",
		"@MoviesU2 - Tamil": "Tamil",
		"@MoviesU2 - Hindi": "Hindi",
		"@MoviesU2 - Malayalam": "Malayalam",
		"@MoviesU2 - Kannada": "Kannada",
		"MoviesU2 - Unknown": "",
		"Teluguish": "",
		"Uploader - English": "",
	}
	for input, want := range tests {
		t.Run(input, func(t *testing.T) {
			if got := playMaxLanguageFromTrackName(input); got != want {
				t.Fatalf("playMaxLanguageFromTrackName(%q) = %q, want %q", input, got, want)
			}
		})
	}
}
