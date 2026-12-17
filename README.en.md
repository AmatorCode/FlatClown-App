# FlatClown 🤡🌍

🇵🇱 [Wersja polska](README.md)

[![App opens](https://kounter.kerolloz.dev/badge/amatorcode-flatclown-app?silent=true&style=for-the-badge&label=app%20opens&color=ff3b5c)](https://amatorcode.github.io/FlatClown-App/)
[![Release](https://img.shields.io/github/v/release/AmatorCode/FlatClown-App?label=release)](https://github.com/AmatorCode/FlatClown-App/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/AmatorCode/FlatClown-App/total?label=downloads)](https://github.com/AmatorCode/FlatClown-App/releases)
[![Latest downloads](https://img.shields.io/github/downloads/AmatorCode/FlatClown-App/latest/total?label=latest%20downloads)](https://github.com/AmatorCode/FlatClown-App/releases/latest)
[![Like](https://kounter.kerolloz.dev/badge/amatorcode-flatclown-app-likes?style=flat&color=e3405f&label=%F0%9F%91%8D%20likes&silent=true)](https://amatorcode.github.io/AmatorCode/like.html?p=FlatClown-App)
[![Stars](https://img.shields.io/github/stars/AmatorCode/FlatClown-App?label=stars&logo=github)](https://github.com/AmatorCode/FlatClown-App/stargazers)
[![Forks](https://img.shields.io/github/forks/AmatorCode/FlatClown-App?label=forks&logo=github)](https://github.com/AmatorCode/FlatClown-App/forks)
[![Last commit](https://img.shields.io/github/last-commit/AmatorCode/FlatClown-App?label=last%20commit)](https://github.com/AmatorCode/FlatClown-App/commits)
[![Issues](https://img.shields.io/github/issues/AmatorCode/FlatClown-App?label=issues)](https://github.com/AmatorCode/FlatClown-App/issues)
[![License](https://img.shields.io/github/license/AmatorCode/FlatClown-App?label=license)](LICENSE)

**Flat Earth. Real physics. Zero seriousness.**

FlatClown is a satirical take on "Flat Earth" map apps: the Earth is a plate with an ice wall instead of Antarctica, and the Sun and Moon circle above it… but everything you see is computed with real astronomy, exactly as on the globe. The longer you look, the less the plate adds up.

▶ **Open in your browser:** https://amatorcode.github.io/FlatClown-App/
(works on Android, iPhone, iPad, Chromebook and desktop; installable as an app)

![FlatClown – main view](docs/screen-desktop.jpg)

| Solar eclipse 2 Aug 2027 | Side view | Phone |
|---|---|---|
| ![](docs/screen-eclipse.jpg) | ![](docs/screen-side.jpg) | ![](docs/screen-phone.jpg) |

## Features

**Real physics on a flat map**
- Sun and Moon positions for any date and time; day/night boundary with twilight, seasons, polar day and night.
- Moon phases, tides (two water bulges), auroras.
- The real solar eclipse of 2 Aug 2027 (Gibraltar → Luxor) and the lunar eclipse of 31 Dec 2028 – on the orbits the Sun and Moon fly along.
- Planes on real routes (great circles) and satellites "on balloons" on real orbits (ISS, Hubble, GPS…).
- Meteor showers by calendar, tropical thunderstorms, Foucault pendulum, a ship vanishing over the horizon, the 2011 tsunami, the 2010 Eyjafjallajökull eruption.
- "Flat vs globe" ruler and Gleason's map scale (with the real stretching along parallels).

**The silly part**
- Bogdan watches from above and comments, Lucek talks back from below. Reptilians, the Flying Spaghetti Monster, Nibiru, Ice Wall guards, the Bermuda Triangle, aliens asking for gold.
- Tsar Bomba on Antarctica (shock wave slowed to 3 km/s; close-up, top, side and true-scale views).
- A Leviathan that wakes up and hunts flat-earthers.
- The Dome that blows tornadoes away.
- An addition quiz (up to 10) for kids.
- On exit: a hospital discharge note that adapts to the user's country.

## Languages

The app follows the device language: **Polish, English, German, Spanish, French, Italian, Portuguese, Ukrainian**. Other languages get English. You can switch manually in Menu → Language.

## Installing as an app

In the app: **☰ Menu → Install app**, or the "Install FlatClown on this device" banner that appears by itself.

- **Android, Chromebook, Chrome/Edge on desktop:** one click, system install dialog.
- **iPhone / iPad (Safari):** the app shows the steps: Share → "Add to Home Screen".

Once installed, FlatClown works offline, full-screen, and adapts to the device's resolution and orientation (up to 4K). The language follows the system.

### Updates

The installed app checks for a new version by itself (on start, when you come back to it, and every 30 minutes). When there is one, it **asks for permission**; only after you tap "Update" does it download the new files and restart. "Later" asks again in a few hours. Manually: ☰ Menu → Check for updates.

Releasing a new version (for the author): `python3 tools/bump_version.py`, then commit and push to `main`.

## Android app (APK signed with the author's key)

Download `FlatClown-<version>.apk` from [Releases](https://github.com/AmatorCode/FlatClown-App/releases/latest) and install it (Android will ask you to allow installs from this source).

**Updates:** the app checks releases **only** in this repository, asks for your consent and only then downloads the APK. Before installing it verifies that the new file is signed with **the same key** as the installed app (and that its SHA-256 matches). An APK with a different key is rejected – also by Android itself. The private key stays with the author and is not on GitHub.

**Releasing a new version (author):**
1. Once: `bash tools/android_keygen.sh` – creates `~/flatclown-release.jks`. **Back up the key and its password.**
2. Bump the version (`python3 tools/bump_version.py`) and push to `main`.
3. GitHub Actions builds `FlatClown-<version>-unsigned.apk` and creates a **draft** release `v<version>` by itself.
4. Download it and sign it locally: `bash tools/android_sign.sh FlatClown-<version>-unsigned.apk`.
5. Put the signed `FlatClown-<version>.apk` into `release/` and push to `main`. The **Publish signed APK** workflow checks that it is signed by the key whose fingerprint is in `release/klucz-sha256.txt`, and only then publishes the release.

## iPhone and iPad app

The project lives in `ios/` (WKWebView, iPhone + iPad, full screen, system language). Building needs a Mac with Xcode and an Apple Developer account:

```bash
brew install xcodegen
bash tools/ios_prepare.sh
cd ios && xcodegen && open FlatClown.xcodeproj
```
In Xcode pick your Team (Signing & Capabilities) → Product → Archive → upload to App Store Connect (TestFlight / App Store). iOS updates come through the App Store, signed with your Apple certificate – nobody else can ship updates to your app.

## Support

If you like it, support the creator: **[paypal.me/pwrp543](https://paypal.me/pwrp543)** (the ♥ Support button at the top of the app).

## Running locally

It's a single `index.html` with no dependencies – you can just open it in a browser. Installing as a PWA needs HTTPS (e.g. GitHub Pages) or a local server:

```bash
python3 -m http.server 8000
# then http://localhost:8000
```

## Files

| File | What it is |
|---|---|
| `index.html` | the whole app (graphics, physics, translations) |
| `manifest.json`, `sw.js`, `icon-*.png` | installing as an app and offline mode |
| `version.json` | current version number – installed apps compare against it |
| `tools/bump_version.py` | bumps the version in `index.html`, `sw.js` and `version.json` |
| `tools/i18n_src.txt` | translations: `polish|en|de|es|fr|it|pt|uk` on one line |
| `tools/i18n_build.py` | injects translations into `index.html` (`python3 tools/i18n_build.py`) |

## Publishing (GitHub Pages)

Settings → Pages → *Build and deployment* → Source: **Deploy from a branch**, Branch: **main**, folder **/ (root)** → Save. Every push to `main` updates the site.

## Open counter

The badge at the top shows how many times the app was opened at `amatorcode.github.io/FlatClown-App`. Counting is done by the free [kounter](https://github.com/kerolloz/kounter) service: each open sends one request, without cookies and without the page address in the header (`no-referrer`). Opening the file from disk or in a preview is not counted. Viewing the badge here does not increase the counter.

## Notes

- Coastlines are simplified and hand-drawn; the astronomy uses approximate formulas (about 1° accuracy) – fine for fun, not for navigation.
- **This is satire.** Characters, the discharge note and the diagnoses are made up; place names on the note are popular sayings. The Earth is (more or less) a ball.

## License

[MIT](LICENSE)
