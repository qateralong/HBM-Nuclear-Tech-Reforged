#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/deps
fetch_core() {
    local jar="golemcore-neoforge-1.0.9+$1-dev.jar"
    local file="build/deps/$jar"
    if [[ ! -f "$file" ]] || ! echo "$2  $file" | sha256sum --check --status; then
        curl -fsSL --retry 3 "https://github.com/Warfactory-Official/Golem-Core/releases/download/v1.0.9/$jar" -o "$file"
    fi
    echo "$2  $file" | sha256sum --check
}
fetch_core 1.21.1 321fb64d38e6bc6060fcda37bd7ebfcc0843f782f40ea310d45ec64a6aef68ef
# Continuum generates the shared recipe tables on its 26.1 node.
fetch_core 26.1 d8a1e1d4a96f50c2e280c720890a9ebff97934bdca6a17cf48b85b024a0ad91d
# The headless recipe server needs ModDev's properties file but no client assets.
moddev=versions/26.1-neoforge/build/moddev
mkdir -p "$moddev/server-assets"
if [[ ! -e "$moddev/minecraft_assets.properties" ]]; then
    printf 'assets_root=%s/server-assets\nasset_index=headless\n' "$PWD/$moddev" > "$moddev/minecraft_assets.properties"
fi
exec bash gradlew :1.21.1-neoforge:releaseJar -x :26.1-neoforge:downloadAssets --configure-on-demand --max-workers=2 -PcoreDir=build/deps -Pgemrender.run=false "$@"
