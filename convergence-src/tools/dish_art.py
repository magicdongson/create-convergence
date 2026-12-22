"""Textures, item models and English names for Flavor Buffs' dishes, from flavorbuffs/res/flavorbuffs_foods.json.
Each dish takes a base sprite from an installed mod (art: [texture, hue shift deg, saturation x, value x]), recolours it
into its own palette, then grades it toward Ashen (muted saturation, gentle contrast, small shared palette).
Run with the game's mods folder present:  python3 -I convergence-src/tools/dish_art.py"""
import colorsys, glob, io, json, os, zipfile
import numpy as np
from PIL import Image

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MODS = os.path.join(os.path.dirname(SRC), "minecraft", "mods")
RES = os.path.join(SRC, "flavorbuffs", "res")
OUT = os.path.join(RES, "assets", "flavorbuffs")
SAT, CONTRAST, COLORS = 0.78, 0.92, 10   # Ashen grade: mean saturation ~0.33, soft contrast, limited palette


def find_texture(rid):
    ns, path = rid.split(":", 1)
    want = f"assets/{ns}/textures/{path}.png"
    # Ashen bundle first (the look the pack uses), then mods, then vanilla's client jar
    bundle = os.path.join(os.path.dirname(SRC), "minecraft", "resourcepacks", "Ashen Bundle (dino magic).zip")
    prism = os.path.abspath(os.path.join(MODS, "..", "..", "..", ".."))
    vanilla = sorted(glob.glob(os.path.join(prism, "libraries/net/minecraft/client/*/client-*-extra.jar")))[-1:]
    for j in [bundle] + sorted(glob.glob(os.path.join(MODS, "*.jar"))) + vanilla:
        try:
            z = zipfile.ZipFile(j)
            if want in z.namelist():
                return Image.open(io.BytesIO(z.read(want))).convert("RGBA")
        except (zipfile.BadZipFile, FileNotFoundError):
            continue
    raise SystemExit(f"base texture {rid} not found in {MODS}")


def recolour(im, hue, sat, val):
    a = np.asarray(im, np.float64) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    hsv = np.stack(np.vectorize(colorsys.rgb_to_hsv)(rgb[..., 0], rgb[..., 1], rgb[..., 2]), -1)
    # shift only the food's warm/coloured pixels; greys (bowls, sticks' highlights, outlines) keep their hue
    coloured = hsv[..., 1] > 0.18
    hsv[..., 0] = np.where(coloured, (hsv[..., 0] + hue / 360.0) % 1.0, hsv[..., 0])
    hsv[..., 1] = np.clip(hsv[..., 1] * np.where(coloured, sat, 1.0) * SAT, 0, 1)
    v = hsv[..., 2] * val
    m = v[al > 0.1].mean() if (al > 0.1).any() else 0.5
    hsv[..., 2] = np.clip(m + CONTRAST * (v - m), 0, 1)
    out = np.stack(np.vectorize(colorsys.hsv_to_rgb)(hsv[..., 0], hsv[..., 1], hsv[..., 2]), -1)
    res = np.zeros_like(a)
    res[..., :3], res[..., 3] = out, al
    img = Image.fromarray((res * 255 + 0.5).astype(np.uint8), "RGBA")
    # shared small palette like Ashen's hand-made sprites (alpha kept exactly)
    q = img.convert("RGB").quantize(colors=COLORS, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert("RGB")
    q = np.asarray(q).copy()
    final = np.dstack([q, np.asarray(img)[..., 3]])
    return Image.fromarray(final.astype(np.uint8), "RGBA")


def main():
    spec = json.load(open(os.path.join(RES, "flavorbuffs_foods.json")))["foods"]
    os.makedirs(os.path.join(OUT, "textures", "item"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "models", "item"), exist_ok=True)
    os.makedirs(os.path.join(OUT, "lang"), exist_ok=True)
    lang = {}
    for f in spec:
        base, hue, sat, val = f["art"]
        img = recolour(find_texture(base), hue, sat, val)
        img.save(os.path.join(OUT, "textures", "item", f["id"] + ".png"), optimize=True)
        with open(os.path.join(OUT, "models", "item", f["id"] + ".json"), "w") as fh:
            json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"flavorbuffs:item/{f['id']}"}}, fh, indent=1)
        lang[f"item.flavorbuffs.{f['id']}"] = f["name"]
    with open(os.path.join(OUT, "lang", "en_us.json"), "w") as fh:
        json.dump(lang, fh, indent=1)
    print(f"{len(spec)} dishes: textures, models, lang written to {OUT}")


main()
