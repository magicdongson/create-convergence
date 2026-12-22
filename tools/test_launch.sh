#!/usr/bin/env bash
# Test launch with the lowest view and simulation distance; puts the player's own options back afterwards.
# usage: tools/test_launch.sh "<world>" [grep pattern]   (run from the instance root; stop with: flatpak kill org.prismlauncher.PrismLauncher)
set -u
cd minecraft || exit 1
W="$1"; PAT="${2:-joined the game}"
cp options.txt options.txt.player
sed -i -E 's/^renderDistance:.*/renderDistance:2/; s/^simulationDistance:.*/simulationDistance:5/' options.txt
(nohup flatpak run org.prismlauncher.PrismLauncher -l "1.21.1(1)" -w "$W" >/dev/null 2>&1 &)
L=logs/latest.log; S=$(date +%s); sleep 40
until [ "$(stat -c %Y $L)" -gt "$S" ] && grep -qE "joined the game|Crash report|Mod loading has failed|Failed to load level" $L; do
  sleep 5; [ $(( $(date +%s)-S )) -gt 900 ] && { echo timeout; break; }; done
sleep 5
# restore the player's distances (keep any other option the game rewrote)
for k in renderDistance simulationDistance; do v=$(grep "^$k:" options.txt.player); sed -i "s/^$k:.*/$v/" options.txt; done
grep -E "joined the game|Crash report|Mod loading has failed|Failed to load level|$PAT" $L | cut -c1-300
echo "recipe parse errors: $(grep -c 'Parsing error loading recipe' $L)"
