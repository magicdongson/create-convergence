"""Machine routing: any remaining shaped recipe for late-game metal GEAR (tools, weapons, armor, rings, machines)
is moved into Create's Mechanical Crafter. Storage/compression and decorative recipes stay at the crafting table.
Runs after the hand-written modules, so it never touches a recipe another module already wrote."""
import json, re
REQUIRES = ["create"]

LATE = re.compile(r"netherite|ignitium|witherite|cursium|black_steel|ancient_metal|wolfram|electrum|mithril|thaumium|void_metal|levitite|energized_core")
SKIP = re.compile(r"block|nugget|ingot|scrap|fence|window|pane|sconce|lamp|bulb|lantern|bracket|decor|stairs|slab|wall|door|bars|chain|metal_thaumium|metal_void|plate_|tile|brick|spool|from_")
# Namespaces whose own benches already gate them (Thaumaturge arcane workbench recipes are not crafting_shaped anyway).
NAMESPACES = {"cataclysm", "irons_spellbooks", "irons_artifice", "thaumaturge", "createaddition", "lendersdelight",
              "subterrous", "legendarysurvivaloverhaul", "ec_ad", "create_thaumaturgy", "simulated", "aeronautics"}


def build(g):
    moved = []
    for rid, raw in sorted(g.orig_index.items()):
        ns, path = rid.split(":", 1)
        if ns not in NAMESPACES or rid in g.written or SKIP.search(path):
            continue
        try:
            r = json.loads(raw.decode("utf-8-sig"))
        except Exception:
            continue
        if r.get("type") != "minecraft:crafting_shaped" or not LATE.search(json.dumps(r.get("key", {}))):
            continue
        g.write(rid, g.mechify(r))
        moved.append(rid)
    g.file("routing_report.json", moved)  # outside data/: not packaged, for review
