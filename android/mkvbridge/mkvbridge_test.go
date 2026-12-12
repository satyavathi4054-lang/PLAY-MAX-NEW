package mkvbridge

// These unit tests cover the brand/language normalization used by the Android bridge.

import "testing"

func TestPlayMaxTrackNameUsesSingleBrandAndLanguage(t *testing.T) {
	tests := []struct {
		name, input, language, want string
	}{
		{"replace source channel and discard extra details", "Movie Blaster - Telugu - DDP5.1", "Telugu", "Pay Max - Telugu"},
		{"replace arbitrary source brand", "HDhub Telugu", "Telugu", "Pay Max - Telugu"},
		{"do not duplicate existing brand or language", "Pay Max - Telugu - Telugu", "Telugu", "Pay Max - Telugu"},
		{"replace source title for Tamil", "Movie Blaster - Tamil", "Tamil", "Pay Max - Tamil"},
		{"replace source title for Hindi", "Original Hindi Audio", "Hindi", "Pay Max - Hindi"},
		{"no title", "", "Telugu", "Pay Max - Telugu"},
	}
	for _, tt := range tests {
		t.Run(tt.name, func(t *testing.T) {
			if got := playMaxTrackName(tt.input, tt.language); got != tt.want {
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
