"""Item models, English names and item tags for Alloy Gear, from alloygear/res/alloygear_materials.json. The pictures are drawn by
gear_art.py, which runs at the end; a new alloy needs an entry in METAL there.
Run:  python3 convergence-src/tools/alloygear_art.py"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gear_art  # noqa: E402

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(SRC, "alloygear", "res")
OUT = os.path.join(RES, "assets", "alloygear")
TOOLS = ("sword", "pickaxe", "axe", "shovel", "hoe")
ARMOR = ("helmet", "chestplate", "leggings", "boots")
TAGS = {"sword": "swords", "pickaxe": "pickaxes", "axe": "axes", "shovel": "shovels", "hoe": "hoes",
        "helmet": "head_armor", "chestplate": "chest_armor", "leggings": "leg_armor", "boots": "foot_armor"}


def dump(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(obj, fh, indent=1)


def main():
    spec = json.load(open(os.path.join(RES, "alloygear_materials.json"), encoding="utf-8"))["materials"]
    lang, tags = {"itemGroup.alloygear": "Alloy Gear"}, {}
    for m in spec:
        for piece in TOOLS + ARMOR:
            item = f"{m['id']}_{piece}"
            parent = "minecraft:item/handheld" if piece in TOOLS else "minecraft:item/generated"
            dump(os.path.join(OUT, "models", "item", item + ".json"), {"parent": parent, "textures": {"layer0": f"alloygear:item/{item}"}})
            lang[f"item.alloygear.{item}"] = f"{m['name']} {piece.title()}"
            tags.setdefault(TAGS[piece], []).append("alloygear:" + item)
            if piece in ARMOR:
                tags.setdefault("trimmable_armor", []).append("alloygear:" + item)
    path = os.path.join(OUT, "lang", "en_us.json")      # the other names there are alloygear_trims_art.py's and hand-written
    old = json.load(open(path, encoding="utf-8")) if os.path.exists(path) else {}
    dump(path, {**old, **lang})
    for tag, items in tags.items():
        dump(os.path.join(RES, "data", "minecraft", "tags", "item", tag + ".json"), {"replace": False, "values": items})
    print(f"{len(spec)} alloys: {len(lang) - 1} items, textures, models, lang and tags written under {RES}")
    gear_art.main()


main()
