#!/usr/bin/env bash
# Podpisuje niepodpisany APK z GitHub Actions TWOIM kluczem.
#
#   bash tools/android_sign.sh FlatClown-2026.12.06.04-unsigned.apk [~/flatclown-release.jks]
#
# Wymaga Android build-tools (apksigner, zipalign), np.:
#   sdkmanager "build-tools;35.0.0"   albo pakiet z dystrybucji (android-sdk-build-tools).
set -euo pipefail
IN="${1:?Podaj plik *-unsigned.apk}"
KS="${2:-$HOME/flatclown-release.jks}"
[ -f "$IN" ] || { echo "Nie ma pliku $IN"; exit 1; }
[ -f "$KS" ] || { echo "Nie ma klucza $KS (utwórz: bash tools/android_keygen.sh)"; exit 1; }

find_tool() {
  if command -v "$1" >/dev/null; then command -v "$1"; return; fi
  for d in "${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" "$HOME/Android/Sdk" /opt/android-sdk /usr/lib/android-sdk; do
    [ -n "$d" ] && [ -d "$d/build-tools" ] || continue
    f=$(ls -d "$d"/build-tools/*/"$1" 2>/dev/null | sort -V | tail -1)
    [ -n "$f" ] && { echo "$f"; return; }
  done
  echo "Brak $1 – zainstaluj Android build-tools." >&2; exit 1
}
ZIPALIGN=$(find_tool zipalign); APKSIGNER=$(find_tool apksigner)

OUT="${IN/-unsigned/}"; [ "$OUT" = "$IN" ] && OUT="${IN%.apk}-signed.apk"
TMP="$(mktemp --suffix=.apk)"
"$ZIPALIGN" -p -f 4 "$IN" "$TMP"
"$APKSIGNER" sign --ks "$KS" --ks-key-alias flatclown --out "$OUT" "$TMP"
rm -f "$TMP" "$OUT.idsig"
echo
"$APKSIGNER" verify --print-certs "$OUT" | grep -E "Signer|SHA-256"
echo
echo "Gotowe: $OUT"
echo "Wgraj go do szkicu wydania na GitHubie (Releases), usuń plik *-unsigned.apk i kliknij Publish."
