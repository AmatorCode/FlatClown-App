#!/usr/bin/env bash
# Tworzy TWÓJ klucz podpisu aplikacji FlatClown na Androida.
# Uruchom RAZ, na swoim komputerze. Klucz nigdy nie trafia na GitHub.
#
#   bash tools/android_keygen.sh            -> ~/flatclown-release.jks
#   bash tools/android_keygen.sh /ścieżka/klucz.jks
set -euo pipefail
KS="${1:-$HOME/flatclown-release.jks}"
command -v keytool >/dev/null || { echo "Brak keytool. Zainstaluj JDK (np. openjdk 17)."; exit 1; }
[ -e "$KS" ] && { echo "Plik $KS już istnieje – nie nadpisuję go."; exit 1; }

echo "Tworzę klucz: $KS (alias: flatclown). Za chwilę podasz hasło – zapamiętaj je!"
keytool -genkeypair -v -keystore "$KS" -storetype PKCS12 -alias flatclown \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=AmatorCode, O=FlatClown, C=PL"
chmod 600 "$KS"

echo
echo "Odcisk certyfikatu (SHA-256) – zapisz go, po nim rozpoznasz swój klucz:"
keytool -list -v -keystore "$KS" -alias flatclown | grep -E "SHA256:" || true
cat <<MSG

WAŻNE:
 * Zrób KOPIĘ pliku $KS i hasła (pendrive / menedżer haseł). Bez nich nie wydasz
   już żadnej aktualizacji – Android przyjmie tylko APK podpisany tym samym kluczem.
 * Nie wysyłaj tego pliku nikomu i nie dodawaj go do repozytorium.
MSG
