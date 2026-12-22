#!/usr/bin/env python3
"""Create: Convergence quest book generator. Usage: python3 -I gen_quests.py <quests dir> <refs json>
Engine: quest_engine.py; art: quest_art.py; content: qc_*.py (imported in order below)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from quest_engine import *  # noqa
import quest_engine as E
import quest_layout

OUT, REFS = sys.argv[1], sys.argv[2]
group("guide", "Start Here")
group("main", "Main Questline")
group("magic", "Magic & Mysticism")
group("world", "Survival & Exploration")
group("tech", "Engineering & Home")
import qc_main, qc_magic, qc_world, qc_tech  # noqa

quest_layout.apply(E.CH)
nq, nimg, stats = E.write_all(OUT, REFS)
# drop stale PNGs that no quest references
for f in os.listdir(art.OUT):
    if f.endswith(".png") and f[:-4] not in art.MADE:
        os.remove(f"{art.OUT}/{f}")
errs, nids, ndeps = E.check(OUT)
ov = E.overlaps()
print(f"{len(CH)} chapters, {nq} quests, {nimg} chapter images, {len(art.MADE)} PNGs, {nids} ids, {ndeps} deps")
for k, n in stats:
    print(f"  {k}: {n}")
print("sanity errors:", errs or "none", "| overlaps:", ov or "none", "| tangled lines:", quest_layout.report(E.CH) or "none")
print("unresolved art:", art.UNRESOLVED or "none")
