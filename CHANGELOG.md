# Changelog

## v1.1-shell-ne-research (versionCode 2) — 2026-12-30

### Added
- `docs/NE_RESEARCH.md`: NE-DLL `.RSC` research — `win16-ne-tools`/`nefile`
  parse all 52 `.RSC` files (5,812 resources) and raw-extract them; custom
  resource types 32513–32517 still need semantic decoding.
- Release signing wired in (`key.properties` + `release-keystore.jks`,
  both gitignored, never committed). First signed release.

### Fixed
- None in app code this round (research + signing only).

### Removed
- None.

### Known unported
- All 52 `.RSC` rooms (Calendar, Clubhouse, Freeform, Music Composer,
  Rhythm, Scenes, sign-in speech, grade packs) — pending chunk decoding.
- PLC adaptive difficulty is preference-backed storage only.

### Previous
- v1.0-shell (versionCode 1): initial shell — sign-in/PLC store, landscape
  player, all converted SMK/MOV media, adaptive icons.
