#!/usr/bin/env bash
# Plain-JVM regression tests (no emulator or JUnit). Run from the repository root.
set -euo pipefail
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME}}"
tools="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
"$tools/aapt2" compile --dir res -o "$work/res.zip"
"$tools/aapt2" link -I "$jar" --java "$work" --manifest AndroidManifest.xml -o "$work/base.apk" "$work/res.zip"
mkdir -p "$work/classes"
javac -encoding UTF-8 --release 8 -cp "$jar" -d "$work/classes" src/*.java tests/*.java "$work/com/ukbuild/padlinklab/R.java"
for test in tests/*Test.java; do
  name=$(basename "$test" .java)
  echo "== $name"
  java -cp "$work/classes:$jar" "com.ukbuild.padlinklab.$name" src
done
echo "All JVM tests passed."
