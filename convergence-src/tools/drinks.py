#!/usr/bin/env python3
"""Everything around infused drinks in Flavor Buffs: the list of drinks, two recipes for each (redstone: longer, glowstone:
stronger), the badges and their names. Add a drink to DRINKS and run: python3 tools/drinks.py"""
import json, os, shutil
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "flavorbuffs", "res")
ARS = "bastion bombegrante dawnberry flashpine frostaya lightchee mendosteen source_berry".split()
DRINKS = {
    "legendarysurvivaloverhaul": [f + "_juice" for f in "apple beetroot cactus carrot chorus_fruit glistering_melon glow_berries golden_apple golden_carrot melon pumpkin sweet_berries".split()],
    "farmersdelight": ["apple_cider", "hot_cocoa", "melon_juice"],
    "wildorchard": [f + "_juice" for f in "pear plum orange cherry black_apple gildfruit enchanted_golden_apple root_fruit golden_root_fruit".split()] + ["lemonade", "coconut_water"],
    "farmers_spell": ["goodberry_juice", "pumpkin_juice", "butterbeer", "arcane_cocoa"],
    "arsdelight": [f + k for f in ARS for k in ("_tea", "_hornbeer")],
    "ends_delight": ["bubble_tea", "chorus_flower_tea", "chorus_fruit_milk_tea", "chorus_fruit_wine"],
    "create": ["builders_tea"],
    "betterend": ["umbrella_cluster_juice"],
}
INFUSIONS = {"caffeinated": "c:dusts/redstone", "potent": "c:dusts/glowstone"}
BADGE = {"caffeinated": ("...002.", "..0230.", ".0230..", "0233320", ".00230.", "..020..", ".00....", dict(zip("023", ("3a0505", "c81414", "ff5a4a")))),
         "potent": ("...0...", "..030..", ".00300.", "0332330", ".02320.", "0230320", "00...00", dict(zip("023", ("5a3408", "f0a52c", "ffe98a"))))}


def save(path, data):
    p = os.path.join(RES, path); os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w") as f: json.dump(data, f, indent=1)


def main():
    out = os.path.join(RES, "data", "flavorbuffs", "recipe", "infusing")
    shutil.rmtree(out, ignore_errors=True)
    save("flavorbuffs_drinks.json", [f"{m}:{d}" for m, l in DRINKS.items() for d in l])
    for how, dust in INFUSIONS.items():
        for mod, names in DRINKS.items():
            for d in names:
                # an item's name may be stored as its own or as its block's: the game's fallback covers both
                name = {"translate": "flavorbuffs.infused." + how, "with": [{"translate": f"item.{mod}.{d}"}]}
                save(f"data/flavorbuffs/recipe/infusing/{how}/{mod}/{d}.json", {
                    "neoforge:conditions": [{"type": "neoforge:item_exists", "item": f"{mod}:{d}"}], "type": "flavorbuffs:infusing", "category": "misc", "group": "infused_" + d,
                    "ingredients": [{"item": f"{mod}:{d}"}, {"tag": dust}],
                    "result": {"id": f"{mod}:{d}", "count": 1, "components": {"flavorbuffs:infusion": how, "minecraft:item_name": json.dumps(name)}}})
        *rows, colours = BADGE[how]
        img = Image.new("RGBA", (7, 7), (0, 0, 0, 0))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != ".": img.putpixel((x, y), tuple(int(colours[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
        p = os.path.join(RES, "assets", "flavorbuffs", "textures", "gui", how + ".png"); os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p)
    p = os.path.join(RES, "assets", "flavorbuffs", "lang", "en_us.json")
    lang = json.load(open(p))
    lang.update({"flavorbuffs.infused.caffeinated": "Caffeinated %s", "flavorbuffs.infused.potent": "Potent %s",
                 "flavorbuffs.infusion.caffeinated": "Infused with redstone: lasts 2.5x as long", "flavorbuffs.infusion.potent": "Infused with glowstone: one level stronger, half as long"})
    json.dump(lang, open(p, "w"), indent=1, ensure_ascii=False)


if __name__ == "__main__": main()
