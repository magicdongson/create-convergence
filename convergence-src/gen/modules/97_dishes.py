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
    for f in foods:
        out = "flavorbuffs:" + f["id"]
        r = f["recipe"]
        ings = r["pot"] if isinstance(r, dict) else r
        g.need(*[i for i in ings if not i.startswith("#") and i not in mine])
        if isinstance(r, dict):
            g.write(f"convergence:cooking/{f['id']}", {"type": "farmersdelight:cooking", "experience": 1.0, "cookingtime": 200,
                    "recipe_book_tab": "meals", "ingredients": [g.I(i) for i in ings], "result": {"count": f.get("count", 1), "id": out}})
        else:
            g.write(f"convergence:dishes/{f['id']}", {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [g.I(i) for i in ings], "result": {"count": f.get("count", 1), "id": out}})
