# Changelog

The game itself changes all the time and is described in the [README](README.md). This file tracks the
Android app's releases and the project's docs.

## 1.0.0-beta.1 (2026-12-20)

First Android release, installed on a Samsung Galaxy Z Fold 8 through the app hub.

### Android app
- The game in a full-screen app (package `com.serena.twelverounds`), installed and updated by the app
  hub, or sideloaded from the release APK.
- The game ships inside the app and works offline, except for its web fonts. Saves get their own stable
  storage on the phone.
- Survives folding, unfolding and rotation without reloading. The back button closes an open dialog
  first.
- Copying and keep-awake during fights go through Android. Haptics use the phone's vibration.
- Move a career in with an export code: paste it in **Settings > Import save**, or put it in the app's
  import file (see [RELEASES.md](RELEASES.md)).
- Release-signed, with tag-driven releases: `vX.Y.Z` stable, `vX.Y.Z-beta.N` beta.
- Only two permissions: internet (only for Google Fonts) and vibration.
- Not yet tested on the phone: fold/unfold mid-fight, the back button, haptics and keep-awake.

### Docs
- MIT [LICENSE](LICENSE) for the game's own code and art.
- [THIRD_PARTY.md](THIRD_PARTY.md): what isn't covered by it, with owners and terms, plus the open
  questions about the generated models and the Duncan model.
- The raw Mixamo files and the source models moved to a private repo. The game's built models and
  motion data stay, so builds are unchanged.
- README: how to play (browser and Android), and Privacy, Disclaimer and License sections.
