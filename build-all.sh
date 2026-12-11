#!/usr/bin/env bash
# Builds every Minecraft version listed in versions.txt for every loader it supports. Jars go to dist/.
# usage: ./build-all.sh [fabric|forge|neoforge ...]
cd "$(dirname "$0")"
loaders=${*:-fabric neoforge forge}
mkdir -p dist
failed=()
grep -v '^\s*#' versions.txt | grep -v '^\s*$' | sed -E 's/ {2,}/\t/g' | while IFS=$'\t' read -r mc era java range forge neo; do
  for l in $loaders; do
    [ "$l" = forge ] && [ "$forge" = "-" ] && continue
    [ "$l" = neoforge ] && [ "$neo" = "-" ] && continue
    echo "=== $l $mc"
    if "${GRADLE:-./gradlew}" -p "$l" build -Pmc="$mc" --console=plain -q; then
      cp "$l"/build/libs/*+"$l-$mc".jar dist/
    else
      echo "!!! $l $mc failed"
    fi
  done
done
ls dist
