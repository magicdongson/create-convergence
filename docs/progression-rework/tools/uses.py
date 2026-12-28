"""Who uses a part: the recipes that take an item, sorted by the planned age of what they make.

    python uses.py BUILD_DIR ITEM...
Colour and wood variants count as recipes; "things" counts different results.
"""
import collections, sys
from packdata import load
from ways import build
from dependency_graph import MADE, ages


def uses(w, age, item, exact=12):
    """{age: {result: recipe}} for recipes in which the item stands in a slot with few alternatives."""
    got = collections.defaultdict(dict)
    for rid, kind, needs, outs in w.all:
        if kind in MADE: continue
        if any(item in n and len(n) <= exact for n in needs):
            for o in outs:
                if o != item and o in age: got[age[o]].setdefault(o, rid)
    return got


if __name__ == "__main__":
    p = load(sys.argv[1]); w = build(p); age, _, _ = ages(w, True)
    for x in sys.argv[2:]:
        u = uses(w, age, x)
        print(f"## {x} (age {age.get(x)})  " + "  ".join(f"{a}:{len(d)}" for a, d in sorted(u.items())))
        for a, d in sorted(u.items()): print(f"   {a}: " + ", ".join(sorted(d))[:420])
