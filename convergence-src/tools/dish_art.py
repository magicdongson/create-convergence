"""Textures, item models and English names for Flavor Buffs' dishes, from flavorbuffs/res/flavorbuffs_foods.json.
Each dish takes a base sprite from an installed mod (art: [texture, hue shift deg, saturation x, value x]), recolours it
into its own palette, then brings its colours to the strength the pack's other foods have (gentle contrast, small
shared palette). The base sprites are Ashen's, so they are muted already: muting them again made every dish grey.
Run with the game's mods folder present:  python3 -I convergence-src/tools/dish_art.py"""
import colorsys, glob, io, json, os, sys, zipfile
import numpy as np
from PIL import Image

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, SRC)
import pack_paths  # noqa: E402
MODS = pack_paths.MODS
RES = os.path.join(SRC, "flavorbuffs", "res")
OUT = os.path.join(RES, "assets", "flavorbuffs")
CONTRAST, COLORS = 0.92, 10   # soft contrast, limited palette
CHROMA, MOST = 0.28, 3.0      # how colourful the strongest colours of a dish are (0 grey .. 1), and the most a sprite is pushed


def find_texture(rid):
    ns, path = rid.split(":", 1)
    want = f"assets/{ns}/textures/{path}.png"
    # Ashen bundle first (the look the pack uses), then mods, then vanilla's client jar
    bundle = os.path.join(os.path.dirname(SRC), "minecraft", "resourcepacks", "Ashen Bundle (dino magic).zip")
    vanilla = [pack_paths.need_vanilla()]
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
    hsv[..., 1] = np.clip(hsv[..., 1] * np.where(coloured, sat, 1.0), 0, 1)
    v = hsv[..., 2] * val
    m = v[al > 0.1].mean() if (al > 0.1).any() else 0.5
    hsv[..., 2] = np.clip(m + CONTRAST * (v - m), 0, 1)
    out = np.stack(np.vectorize(colorsys.hsv_to_rgb)(hsv[..., 0], hsv[..., 1], hsv[..., 2]), -1)
    # push the colours apart from grey until the dish is as colourful as its neighbours; true greys (plates, bones) stay grey
    seen = al > 0.3
    grey = out @ np.array([.299, .587, .114])
    chroma = out.max(-1) - out.min(-1)
    push = np.clip(CHROMA / max(np.percentile(chroma[seen], 85), .02), 1, MOST)
    part = np.clip((chroma / np.maximum(out.max(-1), .05) - .06) / .12, 0, 1)
    out = np.clip(grey[..., None] + (out - grey[..., None]) * (1 + (push - 1) * part)[..., None], 0, 1)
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
    lang_file = os.path.join(OUT, "lang", "en_us.json")
    lang = json.load(open(lang_file, encoding="utf-8")) if os.path.exists(lang_file) else {}  # infusions.py writes here too
    for f in spec:
        base, hue, sat, val = f["art"]
        img = recolour(find_texture(base), hue, sat, val)
        img.save(os.path.join(OUT, "textures", "item", f["id"] + ".png"), optimize=True)
        with open(os.path.join(OUT, "models", "item", f["id"] + ".json"), "w") as fh:
            json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"flavorbuffs:item/{f['id']}"}}, fh, indent=1)
        lang[f"item.flavorbuffs.{f['id']}"] = f["name"]
    with open(lang_file, "w", encoding="utf-8") as fh:
        json.dump(lang, fh, indent=1)
    sys.path.insert(1, os.path.join(SRC, "tools"))
    import slice_art
    slice_art.fillets()     # the four fillets are drawn new
    print(f"{len(spec)} dishes: textures, models, lang written to {OUT}")


main()
