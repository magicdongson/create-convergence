"""Textures, item models, English names and item tags for Alloy Gear, from alloygear/res/alloygear_materials.json.
Each piece recolours iron's sprite (the Ashen bundle's if it has one, else vanilla's): iron's greys are mapped onto the
alloy's dark-to-light ramp, other pixels (wooden handles) stay. Armor layers get the same ramp.
Run with the game's mods folder present:  python3 -I convergence-src/tools/alloygear_art.py"""
import colorsys, glob, io, json, os, zipfile
import numpy as np
from PIL import Image

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
INST = os.path.dirname(SRC)
RES = os.path.join(SRC, "alloygear", "res")
OUT = os.path.join(RES, "assets", "alloygear")
TOOLS = ("sword", "pickaxe", "axe", "shovel", "hoe")
ARMOR = ("helmet", "chestplate", "leggings", "boots")
TAGS = {"sword": "swords", "pickaxe": "pickaxes", "axe": "axes", "shovel": "shovels", "hoe": "hoes",
        "helmet": "head_armor", "chestplate": "chest_armor", "leggings": "leg_armor", "boots": "foot_armor"}


def find_texture(path):
    want = f"assets/minecraft/textures/{path}.png"
    bundle = os.path.join(INST, "minecraft", "resourcepacks", "Ashen Bundle (dino magic).zip")
    prism = os.path.abspath(os.path.join(INST, "..", ".."))
    vanilla = sorted(glob.glob(os.path.join(prism, "libraries/net/minecraft/client/*/client-*-extra.jar")))[-1:]
    for j in [bundle] + vanilla:
        try:
            z = zipfile.ZipFile(j)
            if want in z.namelist():
                return Image.open(io.BytesIO(z.read(want))).convert("RGBA")
        except (zipfile.BadZipFile, FileNotFoundError):
            continue
    raise SystemExit(f"{want} not found")


def tint(im, dark, light, everything=False):
    a = np.asarray(im, np.float64) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    hsv = np.stack(np.vectorize(colorsys.rgb_to_hsv)(rgb[..., 0], rgb[..., 1], rgb[..., 2]), -1)
    metal = (al > 0.05) & ((hsv[..., 1] < 0.2) | everything)
    v = hsv[..., 2]
    if metal.any():
        lo, hi = np.percentile(v[metal], 2), np.percentile(v[metal], 98)
        t = np.clip((v - lo) / max(hi - lo, 1e-3), 0, 1) ** 0.9
    else:
        t = v
    d, l = np.array(dark) / 255.0, np.array(light) / 255.0
    ramp = d + (l - d) * t[..., None]
    out = np.where(metal[..., None], ramp, rgb)
    res = np.dstack([out, al])
    return Image.fromarray((res * 255 + 0.5).astype(np.uint8), "RGBA")


def dump(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(obj, fh, indent=1)


def main():
    spec = json.load(open(os.path.join(RES, "alloygear_materials.json"), encoding="utf-8"))["materials"]
    lang, tags = {"itemGroup.alloygear": "Alloy Gear"}, {}
    for m in spec:
        dark, light = m["colour"]
        for piece in TOOLS + ARMOR:
            item = f"{m['id']}_{piece}"
            img = tint(find_texture(f"item/iron_{piece}"), dark, light)
            os.makedirs(os.path.join(OUT, "textures", "item"), exist_ok=True)
            img.save(os.path.join(OUT, "textures", "item", item + ".png"), optimize=True)
            parent = "minecraft:item/handheld" if piece in TOOLS else "minecraft:item/generated"
            dump(os.path.join(OUT, "models", "item", item + ".json"), {"parent": parent, "textures": {"layer0": f"alloygear:item/{item}"}})
            lang[f"item.alloygear.{item}"] = f"{m['name']} {piece.title()}"
            tags.setdefault(TAGS[piece], []).append("alloygear:" + item)
            if piece in ARMOR:
                tags.setdefault("trimmable_armor", []).append("alloygear:" + item)
        for layer in (1, 2):
            img = tint(find_texture(f"models/armor/iron_layer_{layer}"), dark, light, everything=True)
            os.makedirs(os.path.join(OUT, "textures", "models", "armor"), exist_ok=True)
            img.save(os.path.join(OUT, "textures", "models", "armor", f"{m['id']}_layer_{layer}.png"), optimize=True)
    dump(os.path.join(OUT, "lang", "en_us.json"), lang)
    for tag, items in tags.items():
        dump(os.path.join(RES, "data", "minecraft", "tags", "item", tag + ".json"), {"replace": False, "values": items})
    print(f"{len(spec)} alloys: {len(lang) - 1} items, textures, models, lang and tags written under {RES}")


main()
