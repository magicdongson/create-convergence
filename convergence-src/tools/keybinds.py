#!/usr/bin/env python3
"""Writes KEYBINDS.md from a running game's keys: python nexustest/run.py looks looks --all --part keys, then
python tools/keybinds.py testrun/looks/keys.tsv"""
import collections, os, sys
rows = [l.split("\t") for l in open(sys.argv[1], encoding="utf-8").read().splitlines() if l.count("\t") == 5]
OWN = ("nexus", "tetheredcam", "craftingtree", "supergear", "prone", "convergence")
own = lambda n: any(o in n.lower() for o in OWN)
shown = lambda r: r[3] if r[4] != "key.keyboard.unknown" else "-"
def table(rs): return ["| Action | Key | Internal name |", "|---|---|---|"] + [f"| {r[2].replace('|', '/')} | {shown(r)} | `{r[0]}` |" for r in rs]
out = ["# Keys", "", "The keys a new player gets. This file is written by `convergence-src/tools/keybinds.py`; the keys themselves are in `minecraft/config/nexus-default-keys.txt`.", "",
       "## How keys are kept", "",
       "For each key the first of these that knows it decides:", "",
       "1. the player's own `options.txt`,", "2. `config/nexus-keys.txt`, what the player last had. The game writes it whenever options are saved, so a lost `options.txt`, an update or a mod that was missing for a while resets nothing,",
       "3. `config/nexus-default-keys.txt`, the pack's choice. The Reset buttons in Controls also go back to this,", "4. the mod itself.", "",
       "- **Change a default:** edit its line in `nexus-default-keys.txt`. Players who already have a key saved keep theirs.",
       "- **A mod renames a key:** add `old.name > new.name` to that file. What the player chose for the old name moves to the new one.",
       "- **Never** put `key_` lines back into the pack's `options.txt`.", "",
       "Code: `convergence-src/nexus`, `client/KeyMemory.java` and `mixin/OptionsMixin.java`. Test: `nexustest/.../Looks.java`, part `keys`.", "",
       "## Keys of the pack's own mods", "", *table([r for r in rows if own(r[0])]), "", "## All other keys that are set", ""]
groups = collections.OrderedDict()
for r in rows:
    if not own(r[0]) and shown(r) != "-": groups.setdefault(r[1], []).append(r)
for g, rs in groups.items(): out += [f"### {g}", "", *table(rs), ""]
none = [r for r in rows if not own(r[0]) and shown(r) == "-"]
out += ["## Not set", "", f"{len(none)} more actions have no key. Set one in Options, Controls, Key Binds if you want it.", "", "## Keys used more than once", "",
        "Create, the spell mods and the guns only listen while you hold their item, ride or look at their block, so most of these never meet. `GUI` keys only count in a window.", "", "| Key | Actions |", "|---|---|"]
same = collections.defaultdict(list)
for r in rows:
    if shown(r) != "-": same[(r[4], "GUI" if "GUI" in r[5].upper() else "")].append(r)
for (k, gui), rs in sorted(same.items()):
    if len(rs) > 1: out.append(f"| {rs[0][3]}{' (GUI)' if gui else ''} | {', '.join(r[2] + ' (' + r[1] + ')' for r in rs)} |")
open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "KEYBINDS.md"), "w", encoding="utf-8", newline="\n").write("\n".join(out) + "\n")
print(len(rows), "keys")
