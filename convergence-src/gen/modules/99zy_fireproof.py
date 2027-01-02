"""convergence:fireproof, every item with the game's own fireproof mark. ItemPhysic's config names this tag as what does not burn.
The items cannot stand in the config itself: CreativeCore sends it to every player as one text, and a text over 32,767 characters throws the
player off the server. The list is what nexustest B10Lava logs as FIREPROOF; it fails when one is missing."""
import json, os


def build(g):
    with open(os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "fireproof.json"), encoding="utf-8") as f: ids = json.load(f)
    g.tag("item", "convergence:fireproof", [i for i in ids if i.startswith("minecraft:") or g.has(i.split(":")[0])])
