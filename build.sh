#!/bin/bash
# Gradle-free APK build for a plain Java Android project.
# Run from the project root. Expects:
#   AndroidManifest.xml, res/, src/ (Java sources)
# Produces a signed APK and verifies it. The signing key is created once
# under signing/ and reused for every later version so updates install
# over the top and granted permissions such as root survive.
#
# Usage: build-apk.sh <output-apk-path>
set -euo pipefail
# Run from the project root, or copy this file into the project root as
# build.sh and run it there. If the current directory has no manifest,
# fall back to the directory holding this script.
if [ ! -f "AndroidManifest.xml" ]; then
  cd "$(dirname "$0")"
fi
if [ ! -f "AndroidManifest.xml" ]; then
  echo "AndroidManifest.xml not found. Run from the project root." >&2
  exit 1
fi

OUT="${1:?usage: build-apk.sh <output-apk-path>}"

if [ -x "$HOME/workspace/tools/jdk/bin/java" ]; then
  export JAVA_HOME="$HOME/workspace/tools/jdk"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
SDK="${ANDROID_SDK_ROOT:-$HOME/workspace/tools/android-sdk}"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"
BUILD="build"

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$(dirname "$OUT")"

echo "== aapt2 compile =="
"$BT/aapt2" compile --dir res -o "$BUILD/res.zip"

echo "== aapt2 link =="
"$BT/aapt2" link -o "$BUILD/unsigned.apk" -I "$PLATFORM" \
  --manifest AndroidManifest.xml "$BUILD/res.zip" --java "$BUILD/gen"

echo "== javac =="
find src "$BUILD/gen" -name "*.java" > "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -cp "$PLATFORM" -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "== d8 =="
find "$BUILD/classes" -name "*.class" > "$BUILD/classes.txt"
"$BT/d8" --lib "$PLATFORM" --output "$BUILD/dex" @"$BUILD/classes.txt"

echo "== package dex =="
cp "$BUILD/unsigned.apk" "$BUILD/with-dex.apk"
(cd "$BUILD/dex" && zip -q "../with-dex.apk" classes.dex)

echo "== zipalign =="
"$BT/zipalign" -f 4 "$BUILD/with-dex.apk" "$BUILD/aligned.apk"

echo "== keystore =="
mkdir -p signing
if [ ! -f "signing/debug.keystore" ]; then
  keytool -genkeypair -v -keystore "signing/debug.keystore" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Muse,C=EG" > /dev/null 2>&1
fi

echo "== sign =="
"$BT/apksigner" sign --ks "signing/debug.keystore" --ks-pass pass:android --key-pass pass:android \
  --out "$OUT" "$BUILD/aligned.apk"

echo "== verify =="
"$BT/apksigner" verify --verbose "$OUT"
"$BT/aapt2" dump badging "$OUT" | head -20
ls -lh "$OUT"
echo "BUILD OK"
