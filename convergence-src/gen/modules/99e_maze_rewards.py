"""The mazes of the Outer Lands pay for the trip in the Arcane Age, where nothing forces a player in. The boss reliquary gave a
Primordial Pearl, which waits for the last age, and mostly gold nuggets. It also gives one Upgrade Orb and two draws of arcane
material now. Everything here can be made in the same age, and the eyes that open a maze already ask for mithril.
Runs after 99a_gates, which takes the Nether Star out of the same five tables, and adds to what it wrote."""
import json, os
REQUIRES = ["thaumaturge", "irons_spellbooks"]
IS, MC = "irons_spellbooks:", "minecraft:"
BOSSES = ("warden", "golem", "hierophant", "taint_swarm", "crimson_portal")
DRAWS = [(IS + "arcane_ingot", 4, 2, 4), (IS + "ancient_knowledge_fragment", 3, 1, 2), (IS + "mithril_scrap", 3, 2, 4), ("thaumaturge:void_seed", 2, 1, 2)]


def build(g):
    orb = IS + "upgrade_orb"
    for i in [orb] + [d[0] for d in DRAWS]:
        g.need(i)
    for boss in BOSSES:
        path = f"data/thaumaturge/loot_table/labyrinth/reward/{boss}.json"
        with open(os.path.join(g.out, path), encoding="utf-8") as f:
            table = json.load(f)
        table["pools"] += [
            {"rolls": 1, "entries": [{"type": MC + "item", "name": orb}]},
            {"rolls": 2, "entries": [{"type": MC + "item", "name": i, "weight": w, "functions": [
                {"function": MC + "set_count", "count": {"type": MC + "uniform", "min": lo, "max": hi}}]} for i, w, lo, hi in DRAWS]}]
        g.file(path, table)
