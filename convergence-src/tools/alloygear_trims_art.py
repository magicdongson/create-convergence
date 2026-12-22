"""Assets and data for Alloy Gear's casting and trim effects, from alloygear/res/alloygear_casting.json and
alloygear_trims.json: cast head textures (Create Weaponry's iron heads recoloured to each metal's ingot), the one
greyscale molten-metal texture (tinted in code), trim palettes and trim_material entries for metals that had none,
the minecraft:trim_materials tag, and English names. Run with the game's mods folder reachable (PACK_MODS in a
worktree):  python3 -I convergence-src/tools/alloygear_trims_art.py"""
import io, json, os, re, sys, zipfile
import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from pack_paths import MODS  # noqa: E402

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(SRC, "alloygear", "res")
A = os.path.join(RES, "assets", "alloygear")
TOOLS = ("sword", "pickaxe", "axe", "shovel", "hoe")

_index = {}


def index():
    if _index:
        return _index

    def walk(z, opener):
        for n in z.namelist():
            if n.endswith(".jar"):
                try:
                    inner = zipfile.ZipFile(io.BytesIO(z.read(n)))
                    walk(inner, (lambda zz: (lambda p: zz.read(p)))(inner))
                except zipfile.BadZipFile:
                    pass
            elif n.startswith("assets/") and n.endswith(".png"):
                _index.setdefault(n, opener)
    for f in sorted(os.listdir(MODS)):
        if f.endswith(".jar"):
            z = zipfile.ZipFile(os.path.join(MODS, f))
            walk(z, (lambda zz: (lambda p: zz.read(p)))(z))
    return _index


def tex(rl):
    ns, path = rl.split(":")
    p = f"assets/{ns}/textures/{path}.png"
    if p not in index():
        raise SystemExit(f"texture not found: {rl}")
    im = Image.open(io.BytesIO(index()[p](p))).convert("RGBA")
    return im.crop((0, 0, im.width, im.width)) if im.height > im.width else im


def metal_pixels(im):
    a = np.asarray(im, np.float64)
    px = a[a[..., 3] > 128][:, :3]
    return px


def lum(px):
    return px @ np.array([0.299, 0.587, 0.114])


def ramp(im):
    px = metal_pixels(im)
    l = lum(px)
    lo, hi = np.percentile(l, 8), np.percentile(l, 96)
    dark = px[l <= lo].mean(0)
    light = px[l >= hi].mean(0)
    return dark, light


def recolour(base, dark, light):
    a = np.asarray(base, np.float64) / 255.0
    rgb, al = a[..., :3], a[..., 3]
    mx, mn = rgb.max(-1), rgb.min(-1)
    sat = np.where(mx > 0, (mx - mn) / np.maximum(mx, 1e-6), 0)
    metal = (al > 0.05) & (sat < 0.2)
    v = mx
    lo, hi = np.percentile(v[metal], 2), np.percentile(v[metal], 98)
    t = np.clip((v - lo) / max(hi - lo, 1e-3), 0, 1)
    d, l = dark / 255.0, light / 255.0
    out = np.where(metal[..., None], d + (l - d) * t[..., None], rgb)
    return Image.fromarray((np.dstack([out, al]) * 255 + 0.5).astype(np.uint8), "RGBA")


def palette(im):
    """8 colours, light to dark, like vanilla's trims/color_palettes."""
    px = metal_pixels(im)
    l = lum(px)
    keep = (l >= np.percentile(l, 4)) & (l <= np.percentile(l, 94))
    px = px[keep] if keep.sum() >= 8 else px
    order = np.argsort(-lum(px))
    px = px[order]
    out = [px[int(i * (len(px) - 1) / 7)] if len(px) else (128, 128, 128) for i in range(8)]
    # spread a little so flat textures still give a ramp
    out = np.array(out)
    l = lum(out)
    if l[0] - l[-1] < 60:
        f = np.linspace(1.25, 0.6, 8)[:, None]
        out = np.clip(out * f, 0, 255)
    img = Image.new("RGBA", (8, 1))
    for i, c in enumerate(out):
        img.putpixel((i, 0), tuple(int(x) for x in c) + (255,))
    return img


def dump(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as fh:
        json.dump(obj, fh, indent=1)


def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path, optimize=True)


def main():
    cast = json.load(open(os.path.join(RES, "alloygear_casting.json"), encoding="utf-8"))
    trims = json.load(open(os.path.join(RES, "alloygear_trims.json"), encoding="utf-8"))
    lang_path = os.path.join(A, "lang", "en_us.json")
    lang = json.load(open(lang_path, encoding="utf-8"))
    lang = {k: v for k, v in lang.items() if not k.startswith(("item.alloygear.", "fluid_type.alloygear.", "trim_material.alloygear.", "attribute.alloygear.", "alloygear."))
            or re.match(r"item\.alloygear\.(bronze|brass|constantan)_(sword|pickaxe|axe|shovel|hoe|helmet|chestplate|leggings|boots)$", k)}
    colours = {}

    # ---- cast heads and molten metals
    for m in cast["metals"]:
        if "melt" in m and "wt_fluid" not in m:
            ingot = tex(ingot_texture(m["ingot"]))
            dark, light = ramp(ingot)
            px = metal_pixels(ingot)
            colours[m["id"]] = [int(x) for x in (px.mean(0) * 0.6 + light * 0.4)]
            lang[f"fluid_type.alloygear.molten_{m['id']}"] = f"Molten {m['name']}"
            if m["heads"] == "own":
                for t in m.get("only", TOOLS):
                    name = f"{m['id']}_{t}_head"
                    save(recolour(tex(f"create_wt:item/heads/iron/{t}"), dark, light), os.path.join(A, "textures", "item", name + ".png"))
                    dump(os.path.join(A, "models", "item", name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"alloygear:item/{name}"}})
                    lang[f"item.alloygear.{name}"] = f"{m['name']} {'Sword' if t == 'sword' else t.title()} Head"
    dump(os.path.join(RES, "alloygear_fluid_colours.json"), colours)
    # one greyscale molten texture pair, from Create Weaponry's molten iron
    for kind in ("still", "flow"):
        p = f"assets/create_wt/textures/block/fluid/iron/{'still' if kind == 'still' else 'flowing'}.png"
        im = Image.open(io.BytesIO(index()[p](p))).convert("RGBA")
        a = np.asarray(im, np.float64)
        l = lum(a[..., :3])
        l = (l - l.min()) / max(l.max() - l.min(), 1) * 120 + 135
        g = np.dstack([l, l, l, a[..., 3]]).astype(np.uint8)
        save(Image.fromarray(g, "RGBA"), os.path.join(A, "textures", "block", f"molten_metal_{kind}.png"))
        meta = json.loads(index_raw(p + ".mcmeta")) if index_raw(p + ".mcmeta") else {"animation": {"frametime": 2}}
        dump(os.path.join(A, "textures", "block", f"molten_metal_{kind}.png.mcmeta"), meta)

    # ---- trim materials
    perms, tag = {}, []
    for t in trims["materials"]:
        if "new" in t:
            ns, name = t["key"].split(":")
            img = palette(tex(t["texture"]))
            save(img, os.path.join(A, "textures", "trims", "color_palettes", name + ".png"))
            perms[f"alloygear_{name}"] = f"alloygear:trims/color_palettes/{name}"
            c = img.getpixel((2, 0))
            dump(os.path.join(RES, "data", "alloygear", "trim_material", name + ".json"), {
                "asset_name": f"alloygear_{name}", "ingredient": t["item"],
                "item_model_index": round(0.9 + len(tag) * 0.001, 4),
                "description": {"translate": f"trim_material.alloygear.{name}", "color": "#%02X%02X%02X" % c[:3]}})
            lang[f"trim_material.alloygear.{name}"] = f"{t['new']} Material"
            tag.append(t["item"])
        elif t.get("redirect"):
            tag.append(t["item"])
    dump(os.path.join(RES, "assets", "minecraft", "atlases", "armor_trims.json"), {"sources": [{"type": "paletted_permutations", "textures": [
        "trims/models/armor/coast", "trims/models/armor/coast_leggings", "trims/models/armor/sentry", "trims/models/armor/sentry_leggings",
        "trims/models/armor/dune", "trims/models/armor/dune_leggings", "trims/models/armor/wild", "trims/models/armor/wild_leggings",
        "trims/models/armor/ward", "trims/models/armor/ward_leggings", "trims/models/armor/eye", "trims/models/armor/eye_leggings",
        "trims/models/armor/vex", "trims/models/armor/vex_leggings", "trims/models/armor/tide", "trims/models/armor/tide_leggings",
        "trims/models/armor/snout", "trims/models/armor/snout_leggings", "trims/models/armor/rib", "trims/models/armor/rib_leggings",
        "trims/models/armor/spire", "trims/models/armor/spire_leggings", "trims/models/armor/wayfinder", "trims/models/armor/wayfinder_leggings",
        "trims/models/armor/shaper", "trims/models/armor/shaper_leggings", "trims/models/armor/silence", "trims/models/armor/silence_leggings",
        "trims/models/armor/raiser", "trims/models/armor/raiser_leggings", "trims/models/armor/host", "trims/models/armor/host_leggings",
        "trims/models/armor/flow", "trims/models/armor/flow_leggings", "trims/models/armor/bolt", "trims/models/armor/bolt_leggings",
        "thaumaturge:trims/models/armor/arcane", "thaumaturge:trims/models/armor/arcane_leggings",
        "thaumaturge:trims/models/armor/occult", "thaumaturge:trims/models/armor/occult_leggings"],
        "palette_key": "trims/color_palettes/trim_palette", "permutations": perms}]})
    dump(os.path.join(RES, "data", "minecraft", "tags", "item", "trim_materials.json"), {"replace": False, "values": [{"id": i, "required": False} for i in tag]})

    # ---- effect and bonus names
    for k, e in trims["effects"].items():
        if k.startswith("_"):
            continue
        lang[f"alloygear.effect.{k}"] = e["name"]
        if "custom" in e:
            lang[f"attribute.alloygear.trim.{k}"] = f"{e['name']}: {e['desc']}"
    lang.update({
        "alloygear.tooltip.trim": "Trim effect: %s",
        "alloygear.tooltip.trim_strength": "  %s from this piece (armour tier ×%s)",
        "alloygear.tooltip.trim_missing": "  (needs %s, not installed)",
        "alloygear.tooltip.set": "%s set (%s/4):",
        "effect.alloygear.rended": "Rended",
    })
    bon = json.load(open(os.path.join(RES, "alloygear_bonuses.json"), encoding="utf-8"))
    for fam, b in bon["families"].items():
        lang[f"alloygear.set.{fam}"] = b["name"]
        for k in ("two", "four", "tool"):
            if k in b:
                lang[f"alloygear.set.{fam}.{k}"] = b[k]
    dump(lang_path, dict(sorted(lang.items())))
    print(f"heads/fluids: {len(colours)} metals; trim materials: {len(perms)} new; tag: {len(tag)}")


TEX = {"undead_revamp2:bostroxingot": "undead_revamp2:item/brostox_ingot"}


def ingot_texture(item):
    if item in TEX:
        return TEX[item]
    ns, path = item.split(":")
    for cand in (f"{ns}:item/{path}", f"{ns}:item/metal_{path}"):
        if f"assets/{ns}/textures/{cand.split(':')[1]}.png" in index():
            return cand
    hits = [k for k in index() if k.startswith(f"assets/{ns}/textures/item/") and k.endswith(f"/{path}.png")]
    if hits:
        return ns + ":" + hits[0].split("/textures/")[1][:-4]
    raise SystemExit(f"no texture for {item}")


def index_raw(p):
    # mcmeta files are not in the png index; look them up directly
    for f in sorted(os.listdir(MODS)):
        if f.startswith("create_wt"):
            z = zipfile.ZipFile(os.path.join(MODS, f))
            if p in z.namelist():
                return z.read(p).decode("utf-8")
    return None


if __name__ == "__main__":
    main()
