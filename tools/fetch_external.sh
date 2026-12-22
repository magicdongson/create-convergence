#!/bin/sh
# Mods whose licence forbids redistributing the jar outside CurseForge: download them from CurseForge instead.
# Run from the instance folder after cloning: sh tools/fetch_external.sh
set -e
cd "$(dirname "$0")/../minecraft/mods"
get() { [ -f "$2" ] || { curl -fL -o "$2.tmp" "$1" && mv "$2.tmp" "$2" && echo "fetched $2"; }; }
# The Ravenous 3.0 (CurseForge file 8742945, 4569485 bytes): "only in CurseForge-hosted packs".
get "https://mediafilez.forgecdn.net/files/8742/945/the_ravenous-3.0-neoforge-1.21.1.jar" the_ravenous-3.0-neoforge-1.21.1.jar
