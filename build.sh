#!/usr/bin/env bash
set -euo pipefail
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME}}"
tools="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/dex"
"$tools/aapt2" compile --dir res -o "$work/res.zip"
"$tools/aapt2" link -I "$jar" --java "$work" --manifest AndroidManifest.xml -o "$work/base.apk" "$work/res.zip"
javac -encoding UTF-8 --release 8 -cp "$jar" -d "$work/classes" src/*.java "$work/com/ukbuild/padlinklab/R.java"
"$tools/d8" --min-api 28 --lib "$jar" --output "$work/dex" "$work"/classes/com/ukbuild/padlinklab/*.class
(cd "$work/dex" && zip -q "$work/base.apk" classes.dex)
"$tools/zipalign" -f 4 "$work/base.apk" unsigned.apk
"$tools/aapt" dump badging unsigned.apk | head -c 1500 || true
