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
import json
import qc_main, qc_magic, qc_world, qc_tech, qc_dims, qc_new, qc_immersive, qc_occult, qc_pixel, qc_guns, qc_combine, qc_guides, qc_everyday, qc_brew, qc_beyond, qc_web, qc_super, qc_tiers  # noqa

# links to quests in other chapters, worked out from the recipes by tools/quest_flow.py
_links = json.load(open(os.path.join(E.HERE, "quest_links.json"), encoding="utf-8"))
import quest_merge  # noqa
MERGED = quest_merge.apply(E.CH, _links)
_src = json.load(open(os.path.join(E.HERE, "quest_sources.json"), encoding="utf-8"))
from quest_hints import HINTS, NEEDS  # noqa
for c in E.CH:
    for q in c["quests"]:
        first = q["task"].split("+")[0].replace("item:", "", 1).split("*")[0]
        where = HINTS.get(q["key"]) or _src.get(first)
        if where:
            q["desc"] = (q["desc"] if isinstance(q["desc"], list) else [*q["desc"].split("\n")]) + ["", "&6Where to get it&r: " + where]
        if q["key"] in NEEDS:
            q["desc"] = (q["desc"] if isinstance(q["desc"], list) else q["desc"].split("\n")) + ["", NEEDS[q["key"]]]
        q["deps"] += [d for d in _links.get(q["key"], []) if d not in q["deps"]]

import qc_flow  # noqa
qc_flow.NODES = {g: (col, " ".join(dict.fromkeys(MERGED.get(k, k) for k in ks.split()))) for g, (col, ks) in qc_flow.NODES.items()}
print("flowchart: %d crossing lines, starts at %s, %d arrows" % qc_flow.build())
import qc_goals  # noqa
print("wishes: %d cards, %d links" % qc_goals.build())
quest_layout.apply(E.CH)
nq, nimg, stats = E.write_all(OUT, REFS)
# drop stale PNGs that no quest references
for f in os.listdir(art.OUT):
    if f.endswith(".png") and f[:-4] not in art.MADE:
        os.remove(f"{art.OUT}/{f}")
art.SPOTS = {n: s for n, s in art.SPOTS.items() if n in art.MADE}
nspot = art.save_spots()
errs, nids, ndeps = E.check(OUT)
ov = E.overlaps()
print(f"{len(CH)} chapters, {nq} quests, {nimg} chapter images, {len(art.MADE)} PNGs, {nids} ids, {ndeps} deps")
for k, n in stats:
    print(f"  {k}: {n}")
print("sanity errors:", errs or "none", "| overlaps:", ov or "none", "| tangled lines:", quest_layout.report(E.CH) or "none")
print(f"live items: {nspot} on {len(art.SPOTS)} pictures, {sum(E.quest_items.LINKED.values())} in the text ({len(E.quest_items.LINKED)} different)")
print("unresolved art:", art.UNRESOLVED or "none")
