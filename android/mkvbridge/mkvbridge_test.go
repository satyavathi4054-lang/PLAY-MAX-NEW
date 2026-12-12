package mkvbridge

import "testing"

func TestPlayMaxTrackNameUsesSingleBrandAndLanguage(t *testing.T) {
	tests := []struct {
		name, input, language, want string
	}{
		{"replace source channel", "U TV - Telugu - DDP5.1 640kb/s", "Telugu", "Pay Max - Telugu - DDP5.1 640kb/s"},
		{"replace arbitrary source brand", "HDhub - Telugu - DDP5.1 640kb/s", "Telugu", "Pay Max - Telugu - DDP5.1 640kb/s"},
		{"do not duplicate existing brand", "Pay Max - Telugu - DDP5.1 640kb/s", "Telugu", "Pay Max - Telugu - DDP5.1 640kb/s"},
		{"remove repeated language", "U TV - Telugu - DDP5.1 640kb/s - Telugu", "Telugu", "Pay Max - Telugu - DDP5.1 640kb/s"},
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
