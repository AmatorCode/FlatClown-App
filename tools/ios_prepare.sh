#!/usr/bin/env bash
# Kopiuje aplikację webową do projektu iOS i ustawia numer wersji. Uruchamiaj przed xcodegen.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ROOT/ios/FlatClown/www"
cp "$ROOT/index.html" "$ROOT/ios/FlatClown/www/index.html"
VER=$(python3 -c "import json;print(json.load(open('$ROOT/version.json'))['version'])")
IFS=. read -r Y M D N <<<"$VER"
# App Store: wersja max 3 liczby, build musi rosnąć.
MV="$((10#$Y)).$((10#$M * 100 + 10#$D)).$((10#$N))"
BUILD="$(( (10#$Y - 2000) * 1000000 + 10#$M * 10000 + 10#$D * 100 + 10#$N ))"
printf 'MARKETING_VERSION = %s\nCURRENT_PROJECT_VERSION = %s\n' "$MV" "$BUILD" > "$ROOT/ios/Version.xcconfig"
echo "iOS: wersja $MV (build $BUILD)"
