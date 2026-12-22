"""Recipes for Flavor Buffs' dishes (animal drops that had no recipes beyond cooking: mammoth, ancient meat, venison,
bushmeat, duck, drumstick, lizard tail, crab, clam, skygrazer, toxlacanth). The dishes, their effects and their art live
in flavorbuffs/res/flavorbuffs_foods.json; this reads the same file. Shapeless crafting, or the Farmer's Delight
cooking pot for stews (the pot takes the bowl from the dish's crafting remainder)."""
import json, os
REQUIRES = ["flavorbuffs", "farmersdelight", "naturalist", "wan_ancient_beasts", "upfall"]
SPEC = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "flavorbuffs", "res", "flavorbuffs_foods.json")


def build(g):
    foods = json.load(open(SPEC, encoding="utf-8"))["foods"]
    mine = {"flavorbuffs:" + f["id"] for f in foods}
    spec = json.load(open(SPEC, encoding="utf-8"))

    def drop(item, mob, lo, hi):
        ns, name = mob.split(":")
        iname = item.split(":")[1]
        g.need(item)
        g.file(f"data/convergence/loot_table/entities/food/{iname}_{ns}_{name}.json", {"type": "minecraft:entity", "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
                {"function": "minecraft:furnace_smelt", "conditions": [{"condition": "minecraft:entity_properties", "entity": "this",
                    "predicate": {"flags": {"is_on_fire": True}}}]},
                {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}]})
        g.loot(f"food_{iname}_{ns}_{name}", f"{ns}:entities/{name}", f"convergence:entities/food/{iname}_{ns}_{name}")

    # meats for animals that dropped no food (killed while burning: cooked, via the smelting recipes below)
    for f in foods:
        for mob, (lo, hi) in f.get("drops", {}).items():
            if g.has(mob.split(":")[0]):
                drop("flavorbuffs:" + f["id"], mob, lo, hi)
    for item, mobs in spec.get("extra_drops", {}).items():
        if g.has(item.split(":")[0]):
            for mob, (lo, hi) in mobs.items():
                if g.has(mob.split(":")[0]):
                    drop(item, mob, lo, hi)
    for f in foods:
        out = "flavorbuffs:" + f["id"]
        if f.get("cook"):
            for kind, t, xp in (("smelting", 200, 0.35), ("smoking", 100, 0.35), ("campfire_cooking", 600, 0.35)):
                g.write(f"convergence:{kind}/{f['id']}", {"type": f"minecraft:{kind}", "category": "food", "ingredient": g.I(f["cook"]),
                        "result": {"id": out}, "experience": xp, "cookingtime": t})
        r = f["recipe"]
        if r is None:
            continue
        ings = r["pot"] if isinstance(r, dict) else r
        g.need(*[i for i in ings if not i.startswith("#") and i not in mine])
        if isinstance(r, dict):
            g.write(f"convergence:cooking/{f['id']}", {"type": "farmersdelight:cooking", "experience": 1.0, "cookingtime": 200,
                    "recipe_book_tab": "meals", "ingredients": [g.I(i) for i in ings], "result": {"count": f.get("count", 1), "id": out}})
        else:
            g.write(f"convergence:dishes/{f['id']}", {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [g.I(i) for i in ings], "result": {"count": f.get("count", 1), "id": out}})
