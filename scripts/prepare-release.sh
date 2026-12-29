#!/bin/sh
# Builds the signed APK and latest.json, the file the app reads to find new versions.
# Usage: scripts/prepare-release.sh <signing properties file>
set -eu

[ $# -eq 1 ] || { echo "Usage: $0 <signing properties file>" >&2; exit 1; }
signing=$(realpath "$1")
cd "$(dirname "$0")/.."

./gradlew --quiet assembleRelease -PreleaseSigningFile="$signing"

built=app/build/outputs/apk/release
field() { sed -n "s/.*\"$1\": \"\{0,1\}\([^\",]*\).*/\1/p" "$built/output-metadata.json" | head -n 1; }
code=$(field versionCode)
name=$(field versionName)
file=$(field outputFile)
case $file in
  "" | *unsigned*) echo "The APK is not signed" >&2; exit 1 ;;
esac

out=build/release
apk=simple-radio-browser-$name.apk
rm -rf "$out"
mkdir -p "$out"
cp "$built/$file" "$out/$apk"
size=$(wc -c < "$out/$apk" | tr -d ' ')
sha256=$(sha256sum "$out/$apk" | cut -d ' ' -f 1)
cat > "$out/latest.json" <<JSON
{
  "versionCode": $code,
  "versionName": "$name",
  "apk": "$apk",
  "size": $size,
  "sha256": "$sha256"
}
JSON

echo "Version $name ($code) is ready in $out"
