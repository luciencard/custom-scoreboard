#!/usr/bin/env bash
# Build one loader for one Minecraft version:  ./build.sh fabric 1.20.1
# Needs JAVA_HOME pointing at a JDK 25+ and GRADLE pointing at Gradle 9.8+ (or `gradle` on PATH).
set -e
loader=$1; mc=$2
cd "$(dirname "$0")"
"${GRADLE:-./gradlew}" -p "$loader" build -Pmc="$mc" --console=plain -q
