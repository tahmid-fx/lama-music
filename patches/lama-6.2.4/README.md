# v6.2.4 purple design source

This folder holds the new and rewritten source files of the v6.2.4 purple redesign. The rest of the
app is the upstream LastWave tree plus the patches in the parent folder.

| File | Role |
|---|---|
| `GlassDesign.kt` | Design tokens: `#190D32` base, purple/magenta/violet/blue accents, glass colours and borders, action-tile gradients, `applyGlassSurfaces(...)` |
| `VioletUi.kt` | Shared components: `VioletBackdrop`, `GlassPanel`, `CategoryChip`, `GradientActionTile`, `VioletSectionHeader` |
| `CircularArtwork.kt` | Now Playing sleeve: circular cover, layered glass rings, live progress arc from `PlaybackProgressState` |

## Edits made inside existing files

- `ui/theme/Theme.kt` - `LastWaveTheme` applies `applyGlassSurfaces(scheme, isDark)`, so every surface uses the purple stack while primary/secondary/tertiary become brand purple.
- `ui/feed/FeedScreen.kt` - adds `VioletBackdrop`; header title becomes `Hello, <name> 👋` with a solid `#2A0F4A` band; adds a "Recently Played" LazyRow from `feedData.recentAlbums`; renames the top-artists header to "Trending Artists".
- `ui/feed/FeedTiles.kt` - `PinnedChipsBar` now draws `VioletChipButton` pills: `GlassDesign.ChipActive` gradient when selected, thin white outline when not.
- `ui/feed/FeedShelves.kt` - `HomeContainerSection` uses `GlassDesign.Colors.Glass` plus a 1dp glass border and 12dp side margins.
- `ui/generate/GenerateScreen.kt` - `VioletBackdrop`, header title "Create", and a row of three `GradientActionTile`s wired to `GenerateMode.TOP`, `SIMILAR_TRACKS` and `RECOMMENDATIONS`.
- `ui/player/FullPlayer.kt` - a lavender-to-blue vertical wash over the blurred artwork on the Now Playing tab; `CircularArtwork` replaces the square sleeve.
- `ui/search/SearchScreen.kt` - `VioletBackdrop` plus a glass header surface; search logic unchanged.
- `ui/shell/LiquidNavigationBar.kt` - `railTint` dark value is `Color(0xFF2E1650)` at 55% alpha.
- `app/build.gradle.kts` - versionCode 64, versionName 6.2.4.

## Build and signature

`scripts/build-source.sh --version 6.2.4 --version-code 64 --no-rebrand`.
Artifact `out/LamaMusic-v6.2.4-universal.apk`, 38,709,091 bytes, SHA-256
`f4a47cb244a78cc5b2b53f886e8166dfc743e1265af4e08328eae493050054f6`, signed with the Lama Music key.

## Known dead code (not removed in the shipped build)

`HomeHeroHeader.kt`, `CategoryChip`, `GlassPanel` and `violetGlow` are unused; `ExpressiveGreetingHeader`
is now unused; `FeedScreen` keeps the unused `greeting`, `formattedDate` and `CategoryChip` import. They
do not affect behaviour and are left in place so the shipped APK hash stays stable.
