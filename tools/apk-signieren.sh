#!/usr/bin/env bash
# Signiert eine Version zum Veröffentlichen und prüft das Ergebnis:
# Android 7 bis 8.1 sieht den alten Schlüssel, ab Android 9 gilt der neue.
# Aufruf: tools/apk-signieren.sh <unsigniert.apk> <fertig.apk>
# Braucht: ANDROID_HOME, NEW_KEYSTORE (Pfad), NEW_KEY_ALIAS, NEW_KEYSTORE_PASSWORD
set -euo pipefail

input=$1
output=$2
: "${NEW_KEYSTORE:?fehlt}" "${NEW_KEY_ALIAS:?fehlt}" "${NEW_KEYSTORE_PASSWORD:?fehlt}"

tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -n 1)
work=$(mktemp -d)
trap 'rm -rf "${work:?}"' EXIT

# Der alte Schlüssel ist öffentlich, sein Passwort steht auch in app/build.gradle.kts.
old=(--ks "$(dirname "$0")/../app/einmaleins.keystore" --ks-key-alias einmaleins --ks-pass pass:einmaleins)
new=(--ks "$NEW_KEYSTORE" --ks-key-alias "$NEW_KEY_ALIAS" --ks-pass env:NEW_KEYSTORE_PASSWORD)
old_cert=fb47454ae1836ddb563c20d9a7d9f41371ed8eca16af6e4cb25b6854ed5b9921

# Nachweis, dass der neue Schlüssel der Nachfolger des alten ist.
"$tools/apksigner" rotate --out "$work/lineage" --old-signer "${old[@]}" --new-signer "${new[@]}"
"$tools/apksigner" sign --lineage "$work/lineage" --rotation-min-sdk-version 28 \
  "${old[@]}" --next-signer "${new[@]}" --out "$output" "$input"

# Fingerabdruck des Schlüssels, den eine bestimmte Android-Version sieht.
cert() {
  "$tools/apksigner" verify --print-certs --min-sdk-version "$1" --max-sdk-version "$1" "$output" |
    sed -n 's/.*certificate SHA-256 digest: //p' | sort -u
}
expect() {
  [ "$2" = "$3" ] || { echo "Falscher Schlüssel für Android-API $1: $2" >&2; exit 1; }
}

"$tools/zipalign" -c 4 "$output"
"$tools/apksigner" verify "$output"
new_cert=$(cert 28)
[[ $new_cert =~ ^[0-9a-f]{64}$ && $new_cert != "$old_cert" ]] || { echo "Der neue Schlüssel wird nicht verwendet." >&2; exit 1; }
for api in 24 27; do expect "$api" "$(cert "$api")" "$old_cert"; done
for api in 33 35; do expect "$api" "$(cert "$api")" "$new_cert"; done
echo "Signiert. Neuer Schlüssel: $new_cert"
