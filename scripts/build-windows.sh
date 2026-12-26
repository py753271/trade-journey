#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
: "${ELECTRON_WINDOWS_X64_ZIP:?Set to verified official Electron 45.8.2 win32-x64 ZIP}"
mkdir -p "$root/dist/windows/Trade Journey Windows"
out="$root/dist/windows/Trade Journey Windows"
unzip -q "$ELECTRON_WINDOWS_X64_ZIP" -d "$out"
[ "$(cat "$out/version")" = '45.8.2' ]
mkdir -p "$out/resources/app"
cp "$root/windows/"{main.cjs,preload.cjs,security.cjs,package.json} "$out/resources/app/"
cp -a "$root/assets" "$out/resources/app/"
mv "$out/electron.exe" "$out/Trade Journey.exe"
(cd "$root/dist/windows" && zip -q -r '../Trade-Journey-Windows-x64.zip' 'Trade Journey Windows')
