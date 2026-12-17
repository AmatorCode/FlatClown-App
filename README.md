# FlatClown 🤡🌍

🇬🇧 [English version](README.en.md)

[![Otwarcia aplikacji](https://kounter.kerolloz.dev/badge/amatorcode-flatclown-app?silent=true&style=for-the-badge&label=otwarcia%20aplikacji&color=ff3b5c)](https://amatorcode.github.io/FlatClown-App/)
[![Wydanie](https://img.shields.io/github/v/release/AmatorCode/FlatClown-App?label=wydanie)](https://github.com/AmatorCode/FlatClown-App/releases/latest)
[![Pobrania](https://img.shields.io/github/downloads/AmatorCode/FlatClown-App/total?label=pobrania)](https://github.com/AmatorCode/FlatClown-App/releases)
[![Pobrania najnowszej wersji](https://img.shields.io/github/downloads/AmatorCode/FlatClown-App/latest/total?label=pobrania%20najnowszej)](https://github.com/AmatorCode/FlatClown-App/releases/latest)
[![Polub](https://kounter.kerolloz.dev/badge/amatorcode-flatclown-app-likes?style=flat&color=e3405f&label=%F0%9F%91%8D%20polubienia&silent=true)](https://amatorcode.github.io/AmatorCode/like.html?p=FlatClown-App)
[![Gwiazdki](https://img.shields.io/github/stars/AmatorCode/FlatClown-App?label=gwiazdki&logo=github)](https://github.com/AmatorCode/FlatClown-App/stargazers)
[![Forki](https://img.shields.io/github/forks/AmatorCode/FlatClown-App?label=forki&logo=github)](https://github.com/AmatorCode/FlatClown-App/forks)
[![Ostatnia zmiana](https://img.shields.io/github/last-commit/AmatorCode/FlatClown-App?label=ostatnia%20zmiana)](https://github.com/AmatorCode/FlatClown-App/commits)
[![Zgłoszenia](https://img.shields.io/github/issues/AmatorCode/FlatClown-App?label=zg%C5%82oszenia)](https://github.com/AmatorCode/FlatClown-App/issues)
[![Licencja](https://img.shields.io/github/license/AmatorCode/FlatClown-App?label=licencja)](LICENSE)

**Płaska Ziemia. Prawdziwa fizyka. Zero powagi.**
*Flat Earth. Real physics. Zero seriousness.*

FlatClown to satyryczna aplikacja w stylu map „Flat Earth”: Ziemia jest talerzem z lodową ścianą zamiast Antarktydy, Słońce i Księżyc krążą nad nim… ale wszystko, co widać, jest liczone z prawdziwej astronomii jak na kuli ziemskiej. Im dłużej się patrzy, tym bardziej talerz się nie zgadza.

▶ **Uruchom w przeglądarce:** https://amatorcode.github.io/FlatClown-App/
(działa na Androidzie, iPhonie, Chromebooku i komputerze; można zainstalować jak aplikację)

![FlatClown – widok główny](docs/screen-desktop.jpg)

| Zaćmienie Słońca 2.08.2027 | Widok z boku | Telefon |
|---|---|---|
| ![](docs/screen-eclipse.jpg) | ![](docs/screen-side.jpg) | ![](docs/screen-phone.jpg) |

## Co potrafi

**Prawdziwa fizyka na płaskiej mapie**
- Położenie Słońca i Księżyca liczone dla dowolnej daty i godziny; granica dnia i nocy ze zmierzchem, pory roku, dzień i noc polarna.
- Fazy Księżyca, pływy (dwa garby wody), zorze polarne.
- Prawdziwe zaćmienie Słońca 2.08.2027 (Gibraltar → Luksor) i zaćmienie Księżyca 31.12.2028 – na orbitach, po których krążą Słońce i Księżyc.
- Samoloty na prawdziwych trasach (koła wielkie) i satelity „na balonach” na prawdziwych orbitach (ISS, Hubble, GPS…).
- Roje meteorów według kalendarza, burze w tropikach, wahadło Foucaulta, statek znikający za horyzontem, tsunami 2011, erupcja Eyjafjallajökull 2010.
- Linijka „płasko vs kula” i skala mapy Gleasona (z prawdziwym zniekształceniem wzdłuż równoleżników).

**Część niepoważna**
- Bogdan patrzy z góry i komentuje, Lucek odpowiada z dołu. Reptilianie, Latający Potwór Spaghetti, Nibiru, strażnicy Ściany Lodu, Trójkąt Bermudzki, kosmici pytający o złoto.
- Car Bomba na Antarktydzie (fala uderzeniowa w zwolnionym tempie 3 km/s, widok z góry, z boku i w prawdziwej skali).
- Lewiatan, który się budzi i poluje na płaskoziemców.
- Kopuła, która zdmuchuje tornada.
- Test dodawania do 10 dla dzieci.
- Przy wyjściu: wypis ze szpitala, który dopasowuje się do kraju użytkownika.

## Języki

Aplikacja sama wybiera język urządzenia: **polski, angielski, niemiecki, hiszpański, francuski, włoski, portugalski, ukraiński**. Inne języki dostają wersję angielską. Język można zmienić w Menu → Język.

## Instalacja jako aplikacja

W aplikacji: **☰ Menu → Zainstaluj aplikację** albo baner „Zainstaluj FlatClown na tym urządzeniu”, który pojawia się sam.

- **Android, Chromebook, Chrome/Edge na komputerze:** jedno kliknięcie, systemowe okno instalacji.
- **iPhone / iPad (Safari):** aplikacja pokazuje instrukcję: Udostępnij → „Do ekranu początkowego”.

Po instalacji FlatClown działa offline, na pełnym ekranie i sam dopasowuje się do rozdzielczości i orientacji urządzenia (do 4K). Język ustawia się według systemu.

### Aktualizacje

Zainstalowana aplikacja sama sprawdza, czy jest nowa wersja (przy starcie, przy powrocie do aplikacji i co 30 minut). Gdy jest, **pyta o zgodę**; dopiero po kliknięciu „Zaktualizuj” pobiera nowe pliki i uruchamia się ponownie. „Później” – zapyta znowu za kilka godzin. Ręcznie: ☰ Menu → Sprawdź aktualizacje.

Wydanie nowej wersji (dla autora): `python3 tools/bump_version.py`, potem commit i push na `main`.

## Aplikacja na Androida (APK podpisany kluczem autora)

Pobierz `FlatClown-<wersja>.apk` z [Releases](https://github.com/AmatorCode/FlatClown-App/releases/latest) i zainstaluj (Android poprosi o zgodę na instalację z tego źródła).

**Aktualizacje:** aplikacja sama sprawdza wydania **tylko** w tym repozytorium, pyta o zgodę i dopiero wtedy pobiera APK. Przed instalacją sprawdza, że nowy plik jest podpisany **tym samym kluczem** co zainstalowana aplikacja (i zgadza się jego SHA-256). APK z obcym kluczem jest odrzucany – także przez sam Android. Klucz prywatny jest tylko u autora, nie ma go na GitHubie.

**Wydanie nowej wersji (autor):**
1. Raz: `bash tools/android_keygen.sh` – tworzy `~/flatclown-release.jks`. **Zrób kopię zapasową klucza i hasła.**
2. Podbij wersję (`python3 tools/bump_version.py`) i wyślij zmiany do `main`.
3. GitHub Actions zbuduje `FlatClown-<wersja>-unsigned.apk` i sam utworzy **szkic** wydania `v<wersja>`.
4. Pobierz go i podpisz u siebie: `bash tools/android_sign.sh FlatClown-<wersja>-unsigned.apk`.
5. Wrzuć podpisany `FlatClown-<wersja>.apk` do katalogu `release/` i wyślij do `main`. Workflow **Publish signed APK** sprawdzi, że podpisał go klucz o odcisku z `release/klucz-sha256.txt`, i dopiero wtedy opublikuje wydanie.

Na Windowsie kroki 1 i 4 robi `START-podpisz.bat` (przenośna Java, klucz w `%USERPROFILE%\FlatClown-klucz`).

## Aplikacja na iPhone i iPad

Projekt jest w katalogu `ios/` (WKWebView, iPhone + iPad, pełny ekran, język systemu). Budowanie wymaga Maca z Xcode i konta Apple Developer:

```bash
brew install xcodegen
bash tools/ios_prepare.sh
cd ios && xcodegen && open FlatClown.xcodeproj
```
W Xcode wybierz swój Team (Signing & Capabilities) → Product → Archive → wyślij do App Store Connect (TestFlight / App Store). Aktualizacje na iOS przychodzą przez App Store i są podpisane Twoim certyfikatem Apple – nikt inny nie wyda aktualizacji Twojej aplikacji.

## Wesprzyj

Jak ci się podoba, to wesprzyj twórcę: **[paypal.me/pwrp543](https://paypal.me/pwrp543)** (przycisk ♥ Wesprzyj u góry aplikacji).

## Uruchomienie lokalnie

To jeden plik `index.html` bez zależności – można go po prostu otworzyć w przeglądarce. Do instalacji jako PWA potrzebny jest serwer HTTPS (np. GitHub Pages) albo lokalnie:

```bash
python3 -m http.server 8000
# potem http://localhost:8000
```

## Struktura

| Plik | Co to |
|---|---|
| `index.html` | cała aplikacja (grafika, fizyka, tłumaczenia) |
| `manifest.json`, `sw.js`, `icon-*.png` | instalacja jako aplikacja i tryb offline |
| `version.json` | numer bieżącej wersji – według niego aplikacje wykrywają aktualizacje |
| `tools/bump_version.py` | podbija wersję w `index.html`, `sw.js` i `version.json` |
| `tools/i18n_src.txt` | tłumaczenia: `polski|en|de|es|fr|it|pt|uk` w jednej linii |
| `tools/i18n_build.py` | wkleja tłumaczenia do `index.html` (`python3 tools/i18n_build.py`) |

## Publikacja (GitHub Pages)

Settings → Pages → *Build and deployment* → Source: **Deploy from a branch**, Branch: **main**, folder **/ (root)** → Save. Po minucie strona działa pod adresem z góry tej strony, a każdy push na `main` ją aktualizuje.

## Licznik otwarć

Plakietka u góry pokazuje, ile razy otwarto aplikację pod adresem `amatorcode.github.io/FlatClown-App`. Liczy ją darmowa usługa [kounter](https://github.com/kerolloz/kounter): przy każdym otwarciu strona wysyła jedno zapytanie bez ciasteczek i bez adresu strony w nagłówku (`no-referrer`). Otwarcia z pliku na dysku ani z podglądu nie są liczone. Wyświetlenie samej plakietki tutaj licznika nie zwiększa. Aktualny stan: https://kounter.kerolloz.dev/count/amatorcode-flatclown-app

## Uwagi

- Kontury lądów są uproszczone i rysowane ręcznie, astronomia używa przybliżonych wzorów (dokładność ok. 1°) – do zabawy wystarczy, do nawigacji nie.
- **To satyra.** Postacie, wypis ze szpitala i diagnozy są zmyślone; nazwy miejsc na wypisie to popularne powiedzenia. Ziemia jest (mniej więcej) kulą.

---

### English

Full English description: [README.en.md](README.en.md)

### English summary

FlatClown is a satirical flat-earth map where the Sun and Moon circle above a plate with an ice wall – but day and night, seasons, polar night, tides, eclipses, flight routes and satellite orbits are all computed with real globe astronomy. Includes Bogdan (above) and Lucek (below) arguing, reptilians, Nibiru, a slow-motion Tsar Bomba on Antarctica, a Leviathan, a kids' maths quiz, and a localized hospital discharge note on exit. Auto-detects the device language (PL, EN, DE, ES, FR, IT, PT, UK; others fall back to English). Single self-contained HTML file, installable as a PWA.

## Licencja

[MIT](LICENSE)
