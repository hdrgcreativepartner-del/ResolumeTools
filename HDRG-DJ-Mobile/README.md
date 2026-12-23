# HDRG DJ Mobile (MVP 0.1.0)

Standalone Android DJ mixer prototype. Original HDRG interface and implementation.

## Features
- Two local audio decks (A/B), load audio from Android document picker
- Play, pause and stop-to-start
- Per-deck level, crossfader and master volume
- 16 assignable Sound FX pads; tap to trigger and long-press to assign WAV/MP3

## Build
JDK 17+, Android Gradle Plugin 8.7.3 and Android SDK Platform 35.
Run `gradle assembleDebug` from this directory. GitHub Actions builds and publishes the APK release automatically.

## MVP limitations
This is an initial prototype, not performance-certified for live DJ use. It uses Android MediaPlayer and SoundPool; latency varies by device. No beatmatching, BPM, waveform, EQ, cue points, pitch control or recording yet. Wired headphones/audio interface are recommended; Bluetooth may add latency. FX pads start unassigned.