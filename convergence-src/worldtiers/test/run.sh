#!/usr/bin/env bash
# Tests 1 and 2, no game: run.sh <empty folder for the generator's output>. Needs PRISM_DATA and PACK_MODS like tools/build.sh, after tools/build.sh worldtiers.
set -e
[ -n "$1" ] || { echo "usage: run.sh <empty folder>"; exit 1; }
here="$(cd "$(dirname "$0")" && pwd)"
java -Xmx256m -cp "$here/../classes" "$here/TierRulesTest.java"
python -I "$here/../../gen/run.py" "$PACK_MODS" "$1" | grep -E "96b|recipes total"
python -I "$here/check_data.py" "$PACK_MODS" "$1"
