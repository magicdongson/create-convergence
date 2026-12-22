#!/usr/bin/env bash
# Stop a test launch and make sure the player's own view/simulation distance is back.
cd "$(dirname "$0")/../minecraft" || exit 1
flatpak kill org.prismlauncher.PrismLauncher 2>/dev/null; sleep 3
if [ -f options.txt.player ]; then
  for k in renderDistance simulationDistance; do v=$(grep "^$k:" options.txt.player); sed -i "s/^$k:.*/$v/" options.txt; done
  rm -f options.txt.player
fi
grep -E "^(renderDistance|simulationDistance)" options.txt
