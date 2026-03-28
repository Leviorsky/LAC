#!/usr/bin/env bash
set -euo pipefail

PLUGIN_DIR="${PLUGIN_DIR:-$HOME/minecraft-server/plugins}"
mkdir -p "$PLUGIN_DIR"

# Avoid stale Gradle state from host or previous runs
rm -rf .gradle build

docker run --rm \
  --platform linux/arm64 \
  -v "$PWD":/app \
  -v "$PLUGIN_DIR":/plugins \
  -w /app \
  -e GRADLE_USER_HOME=/tmp/gradle-home \
  gradle:9.4.0-jdk25 \
  bash -lc 'gradle --no-daemon clean build && JAR=$(find build/libs -maxdepth 1 -type f -name "*.jar" ! -name "*-sources.jar" | head -n 1) && test -n "$JAR" && cp "$JAR" /plugins/'

echo "Fertig. Die Plugin-JAR liegt jetzt in: $PLUGIN_DIR"
