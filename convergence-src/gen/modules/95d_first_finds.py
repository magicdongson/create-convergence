"""Two finds that came an age early: a finished netherite sword in the graves of Iron's Ancient Battleground, and two whole
Crushing Wheels in the vault of the Engineer's Workshop, a house beside the first village. The sword becomes one scrap. The
wheels become millstones, the grinder of that age; the Colossus Foundry keeps its pair, behind its boss's guards.
Both files are read from the mods, so the rest follows their updates. The house changes in new chunks only."""
import glob, json, os, zipfile


def build(g):
    def read(jar, path):
        with zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, jar))[0]) as z:
            return json.loads(z.read(path))

    if g.has("irons_spellbooks"):
        path = "data/irons_spellbooks/loot_table/chests/battleground/burial_loot.json"
        table = read("irons_spellbooks-1*.jar", path)
        swords = [e for p in table["pools"] for e in p["entries"] if e.get("name") == "minecraft:netherite_sword"]
        assert swords, path
        for e in swords:
            e["name"] = "minecraft:netherite_scrap"
            e.pop("functions", None)
        g.file(path, table)

    if g.has("create_thaumaturgy") and g.has("create"):
        path = "data/create_thaumaturgy/worldgen/processor_list/engineers_workshop.json"
        steps = read("create_thaumaturgy-*.jar", path)
        rules = next(p for p in steps["processors"] if p["processor_type"] == "minecraft:rule")["rules"]
        g.need("create:millstone")
        # by tag: tools/packdata.py takes every block named in a worldgen file for one that grows in the world
        g.tag("block", "convergence:too_early_in_workshops", ["create:crushing_wheel"])
        rules.append({"input_predicate": {"predicate_type": "minecraft:tag_match", "tag": "convergence:too_early_in_workshops"},
                      "location_predicate": {"predicate_type": "minecraft:always_true"},
                      "output_state": {"Name": "create:millstone"}, "block_entity_modifier": {"type": "minecraft:clear"}})
        g.file(path, steps)
