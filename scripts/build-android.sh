#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
: "${ANDROID_SDK_ROOT:?Set to installed Android SDK}"
: "${ECJ_JAR:?Set to ECJ 3.39.0 jar}"
: "${KEYSTORE:?Set path to release keystore outside repository}"
: "${KEYSTORE_PASS_FILE:?Set path to password file outside repository}"
BT="$ANDROID_SDK_ROOT/build-tools/35.0.0"; JAR="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
[ -x "$BT/aapt2" ] && [ -f "$JAR" ]
out="$root/dist/android"; mkdir -p "$out/classes" "$out/dex"
"$BT/aapt2" compile --dir "$root/android/res" -o "$out/resources.zip"
"$BT/aapt2" link -I "$JAR" --manifest "$root/android/AndroidManifest.xml" -A "$root/assets" -o "$out/unsigned.apk" "$out/resources.zip"
java -jar "$ECJ_JAR" -source 1.8 -target 1.8 -classpath "$JAR" -proc:none -d "$out/classes" $(find "$root/android/src" -name '*.java' -print)
"$BT/d8" --min-api 23 --lib "$JAR" --output "$out/dex" $(find "$out/classes" -name '*.class' -print)
(cd "$out/dex" && zip -q -j "$out/unsigned.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$out/unsigned.apk" "$out/aligned.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" --out "$out/Trade-Journal-Community.apk" "$out/aligned.apk"
"$BT/apksigner" verify --print-certs "$out/Trade-Journal-Community.apk"
