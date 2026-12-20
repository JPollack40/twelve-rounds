# Releases (Android app)

The Android app in `android/` is the game's web build (`docs/`) inside a full-screen WebView, so it can be
installed and updated by the workshop's app hub. Releases are built and signed by GitHub Actions when a
version tag is pushed. The browser version on GitHub Pages carries on as before (`pages.yml`).

| | |
|---|---|
| Package ID | `com.serena.twelverounds` |
| Release APK | `twelve-rounds-<version>.apk` on the GitHub release |
| Signing cert SHA-256 | `b68182bec5b439a39dfb2a1b7ba3e604ee35fb7c6924b4885a048f7fa4e0270f` |

## The signing key

Lives outside the repo, in `C:\dev\twelve-rounds-keys`:

- `twelve-rounds-release.jks`: the key store (alias `twelverounds`)
- `keystore.properties`: its path and password, read by local builds through
  `twelverounds.signing=C\:/dev/twelve-rounds-keys/keystore.properties` in `android/local.properties`
- `twelve-rounds-release.jks.base64.txt`: the same key store as one line of text, for the GitHub secret

**Back it up** outside the VM (a password manager is ideal). If it's lost, phones can't take updates
until the app is uninstalled and reinstalled, which deletes the careers saved in it (export them first).
Never commit it: `*.jks` and `keystore.properties` are git-ignored.

Local builds (Android Studio, the tray tool) are signed with the same key, so a local build and a
release can replace each other without reinstalling.

## One-time: give GitHub the key (4 secrets)

github.com/JPollack40/twelve-rounds > **Settings > Secrets and variables > Actions > New repository secret**:

| Name | Value |
|---|---|
| `TWELVEROUNDS_KEYSTORE_BASE64` | the whole contents of `twelve-rounds-release.jks.base64.txt` |
| `TWELVEROUNDS_KEYSTORE_PASSWORD` | `storePassword` from `keystore.properties` |
| `TWELVEROUNDS_KEY_ALIAS` | `twelverounds` |
| `TWELVEROUNDS_KEY_PASSWORD` | the same password again |

Copy the base64 text without opening it (PowerShell):

```
Get-Content C:\dev\twelve-rounds-keys\twelve-rounds-release.jks.base64.txt -Raw | Set-Clipboard
```

## Making a release

```
git tag v1.0.0-beta.1
git push origin v1.0.0-beta.1
```

`v1.0.0` is stable; `v1.0.0-beta.1` is a beta (a pre-release, never "latest"). The version code is
MAJOR × 1,000,000 + MINOR × 10,000 + PATCH × 100 + n (the beta number, or 99 for stable), the same rule
as ChargeWatt and Earshot. A local build is the latest tag's code + 1: it installs over that release,
and the next release installs over it.

The workflow runs `build.sh` first, so the APK always has the game as it is in `src/`.

## Building on the VM

Run `bash build.sh` after changing the game (the APK packs `docs/`), then from `android/`:

```
.\gradlew.bat assembleDebug --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g -Pkotlin.compiler.execution.strategy=in-process
```

`android/local.properties` (git-ignored) needs `sdk.dir` and the `twelverounds.signing` line above.

## Moving a career into the app

The app keeps its own saves, separate from the browser's. To move a career in:

1. In the browser version: **Settings > Export save > Copy**. Or use a code you already have.
2. Either paste it in the app: **Settings > Import save**,
3. or put it in the app's import file over adb, and the app imports it into the first free slot the
   next time it opens (then deletes the file):

```
adb push my-save.txt /sdcard/Android/data/com.serena.twelverounds/files/import.txt
```

The folder exists once the app has been opened once. Export copies one career; the Legends gallery
and settings stay with each copy of the game.
