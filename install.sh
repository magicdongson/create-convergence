#!/usr/bin/env bash
# Installs or updates Create: Convergence, Progression Rework, for Prism Launcher on Linux and Mac.
# Run it again to update. Your worlds, keys and video settings stay.
main() {
set -euo pipefail
repo=https://github.com/magicdongson/create-convergence.git
branch=convergence-progression-rework
name="Create Convergence Progression Rework"
stop() { echo; echo "$1" >&2; exit 1; }
command -v git >/dev/null || stop "Git is missing. Please install it, then run this again."
py=""
for c in python3 python3.14 python3.13 python3.12 python3.11; do
    if command -v "$c" >/dev/null && "$c" -c 'import sys; sys.exit(sys.version_info < (3, 11))' 2>/dev/null; then py=$c; break; fi
done
[ -n "$py" ] || stop "Python 3.11 or newer is missing. Please install it, then run this again."
prism="${PRISM_DATA:-}"
if [ -z "$prism" ]; then
    for d in "${XDG_DATA_HOME:-$HOME/.local/share}/PrismLauncher" "$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher" "$HOME/Library/Application Support/PrismLauncher"; do
        if [ -f "$d/prismlauncher.cfg" ]; then prism=$d; break; fi
    done
fi
[ -n "$prism" ] || stop "Prism Launcher was not found. Install it, open it once and sign in, then run this again."
export PRISM_DATA="$prism"
sub=$(sed -n 's/^InstanceDir=//p' "$prism/prismlauncher.cfg" | head -n 1 | tr -d '"\r')
case "$sub" in "") instances="$prism/instances" ;; /*) instances=$sub ;; *) instances="$prism/$sub" ;; esac
mkdir -p "$instances"
dir="$instances/$name"
if [ -d "$dir/.git" ]; then
    echo "Updating the pack"
    opt="$dir/minecraft/options.txt"; keep=$(mktemp)
    if [ -f "$opt" ]; then cp "$opt" "$keep"; fi
    git -C "$dir" fetch --depth 1 origin "$branch"
    # settings files the game rewrote are put aside, not lost: "git stash list" shows them
    git -C "$dir" -c user.name=player -c user.email=player@localhost stash push -q
    git -C "$dir" reset -q --hard FETCH_HEAD
    if [ -s "$keep" ]; then cp "$keep" "$opt"; fi
    rm -f "$keep"
elif [ -e "$dir" ]; then stop "There is already a folder without this pack's data: $dir  Rename it, then run this again."
else
    echo "Downloading the pack"
    git clone --depth 1 --branch "$branch" "$repo" "$dir"
fi
if [ ! -f "$dir/instance.cfg" ]; then
    id=$("$py" -c 'import uuid; print(uuid.uuid4().hex)')
    sed -e "s/^name=.*/name=$name/" -e "s/^uuid=.*/uuid=$id/" "$dir/instance.portable.cfg" > "$dir/instance.cfg"
fi
echo "Downloading the mods and textures (about 1 GB the first time)"
"$py" "$dir/tools/setup.py" || stop "Not everything could be downloaded. Read the messages above, then run the same command again: it only gets what is missing."
echo; echo "Done. Restart Prism Launcher and start \"$name\"."
}
main "$@"
