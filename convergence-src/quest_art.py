#!/usr/bin/env python3
"""Quest-book art for Create: Convergence: real item icons, recipe cards, banners, flow strips.

Run with `python3 -I`. Output PNGs go to build-data/assets/convergence/textures/quests/.
Icons are resolved: resource pack -> mod jars (nested too) -> vanilla client jar.
"""
import io, json, math, os, random, re, subprocess, sys, zipfile
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pack_paths import CACHE, HERE, INST, MODS, need_vanilla

PACK = f"{INST}/minecraft/resourcepacks/Ashen Bundle (dino magic).zip"
VAN = need_vanilla()
BUILD = f"{HERE}/build-data"
OUT = f"{BUILD}/assets/convergence/textures/quests"
INV = f"{CACHE}/inv.json"  # item/tag index from tools/inventory.py; delete it after changing mods
UNRESOLVED = {}
MADE = {}  # name -> (w, h)
SPOTS = {}  # name -> [[x, y, w, h, item id]]: where the items are on each picture, for the `questitems` mod

BRASS, BRASS_D, BRASS_L = (203, 165, 76), (150, 108, 40), (240, 214, 130)
ANDES, ANDES_D = (140, 140, 134), (86, 86, 82)
DARK, CREAM = (30, 26, 22), (242, 232, 204)
COPPER = (205, 120, 72)

# ---------------------------------------------------------------- resource index
IDX, DIDX = {}, {}


def _add(zf, tgt_assets=True):
    for n in zf.namelist():
        if n.startswith("assets/"):
            IDX.setdefault(n, (zf, n))
        elif n.startswith("data/") and re.search(r"/recipes?/.*\.json$", n):
            DIDX.setdefault(n, (zf, n))
        elif n.endswith(".jar") and "META-INF" in n:
            try:
                _add(zipfile.ZipFile(io.BytesIO(zf.read(n))))
            except Exception:
                pass


def _build():
    if IDX:
        return
    if os.path.exists(PACK):
        _add(zipfile.ZipFile(PACK))
    for f in sorted(os.listdir(MODS)):
        if f.endswith(".jar"):
            try:
                _add(zipfile.ZipFile(f"{MODS}/{f}"))
            except Exception:
                pass
    _add(zipfile.ZipFile(VAN))


def _read(path):
    _build()
    t = IDX.get(path)
    return t[0].read(t[1]) if t else None


def _jget(path):
    b = _read(path)
    if b is None:
        return None
    try:
        return json.loads(b.decode("utf-8-sig"))
    except Exception:
        return None


def _split(rid):
    ns, sep, p = rid.partition(":")
    return (ns, p) if sep else ("minecraft", rid)


def _texture(ref, textures):
    n = 0
    while isinstance(ref, str) and ref.startswith("#") and n < 12:
        ref, n = textures.get(ref[1:]), n + 1
    if not isinstance(ref, str):
        return None
    ref, _, part = ref.partition("@")  # "@x,y,w,h,turn" takes one piece of an entity texture
    ns, p = _split(ref)
    b = _read(f"assets/{ns}/textures/{p}.png")
    if b is None:
        return None
    im = Image.open(io.BytesIO(b)).convert("RGBA")
    if part:
        x, y, w, h, turn = map(int, part.split(","))
        return im.crop((x, y, x + w, y + h)).rotate(turn, expand=True)
    if im.height > im.width and im.height % im.width == 0:
        im = im.crop((0, 0, im.width, im.width))
    return im


def _model(mid, d=0):
    ns, p = _split(mid)
    m = _jget(f"assets/{ns}/models/{p}.json")
    if m is None:
        return None
    out = {"textures": {}, "elements": None, "flat": False, "entity": False}
    par = m.get("parent")
    if par:
        pn = _split(par)[1]
        if pn in ("builtin/generated", "item/generated"):
            out["flat"] = True
        elif pn == "builtin/entity":
            out["entity"] = True
        elif d < 14:
            pr = _model(par, d + 1)
            if pr:
                out.update({k: (dict(v) if isinstance(v, dict) else v) for k, v in pr.items()})
    out["textures"].update(m.get("textures", {}))
    if "elements" in m:
        out["elements"] = m["elements"]
    return out


def _up(im, size=32):
    if im.size == (size, size):
        return im
    return im.resize((size, size), Image.NEAREST)


def _tint(im, name):
    if re.search(r"leaves|grass|vine|fern|lily", name):
        px = im.load()
        for y in range(im.height):
            for x in range(im.width):
                r, g, b, a = px[x, y]
                px[x, y] = (r * 110 // 255, g * 170 // 255, b * 75 // 255, a)
    return im


def _render(els, tx):
    """Mini isometric renderer (z-buffered, axis-aligned elements only)."""
    px = [[None] * 32 for _ in range(32)]
    zb = [[-1e9] * 32 for _ in range(32)]
    texc = {}

    def tex(f):
        ref = f.get("texture")
        if ref not in texc:
            im = _texture(ref, tx)
            if im is not None:
                im = im.resize((16, 16), Image.NEAREST) if im.size != (16, 16) else im
                if "tintindex" in f:
                    im = _tint(im.copy(), ref)
            texc[ref] = im.load() if im is not None else None
        return texc[ref]

    for el in els:
        x1, y1, z1 = el.get("from", [0, 0, 0])
        x2, y2, z2 = el.get("to", [16, 16, 16])
        fc = el.get("faces", {})
        for fname, shade in (("up", 1.0), ("south", 0.78), ("east", 0.58)):
            f = fc.get(fname)
            if not f:
                continue
            t = tex(f)
            if t is None:
                continue
            uv = f.get("uv")
            for Y in range(32):
                for X in range(32):
                    sx, sy = X + 0.5, Y + 0.5
                    if fname == "up":
                        x = ((sx - 16) + 2 * (sy - 16 + y2)) / 2
                        z = (2 * (sy - 16 + y2) - (sx - 16)) / 2
                        if not (x1 <= x <= x2 and z1 <= z <= z2):
                            continue
                        u0 = uv or [x1, z1, x2, z2]
                        tx_ = u0[0] + (x - x1) / max(x2 - x1, 1e-6) * (u0[2] - u0[0])
                        ty_ = u0[1] + (z - z1) / max(z2 - z1, 1e-6) * (u0[3] - u0[1])
                        dep = x + y2 + z
                    elif fname == "south":
                        x = sx - 16 + z2
                        y = (x + z2) / 2 + 16 - sy
                        if not (x1 <= x <= x2 and y1 <= y <= y2):
                            continue
                        u0 = uv or [x1, 16 - y2, x2, 16 - y1]
                        tx_ = u0[0] + (x - x1) / max(x2 - x1, 1e-6) * (u0[2] - u0[0])
                        ty_ = u0[1] + (y2 - y) / max(y2 - y1, 1e-6) * (u0[3] - u0[1])
                        dep = x + y + z2
                    else:
                        z = 16 + x2 - sx
                        y = (x2 + z) / 2 + 16 - sy
                        if not (z1 <= z <= z2 and y1 <= y <= y2):
                            continue
                        u0 = uv or [16 - z2, 16 - y2, 16 - z1, 16 - y1]
                        tx_ = u0[0] + (z2 - z) / max(z2 - z1, 1e-6) * (u0[2] - u0[0])
                        ty_ = u0[1] + (y2 - y) / max(y2 - y1, 1e-6) * (u0[3] - u0[1])
                        dep = x2 + y + z
                    c = t[min(15, max(0, int(tx_))), min(15, max(0, int(ty_)))]
                    if c[3] < 128 or dep <= zb[Y][X]:
                        continue
                    zb[Y][X] = dep
                    px[Y][X] = (int(c[0] * shade), int(c[1] * shade), int(c[2] * shade), 255)
    out = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    o = out.load()
    n = 0
    for Y in range(32):
        for X in range(32):
            if px[Y][X]:
                o[X, Y] = px[Y][X]
                n += 1
    return out if n > 20 else None


def _shade(im, f):
    r, g, b, a = im.split()
    return Image.merge("RGBA", [c.point(lambda v: int(v * f)) for c in (r, g, b)] + [a])


def _missing(rid):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle((3, 3, 28, 28), fill=(70, 62, 90, 255), outline=(190, 150, 220, 255), width=2)
    d.rectangle((14, 8, 18, 18), fill=(235, 220, 255, 255))
    d.rectangle((14, 21, 18, 24), fill=(235, 220, 255, 255))
    return im


_ICONS = {}


def _face(el, names, textures):
    for n in names:
        f = el.get("faces", {}).get(n)
        if not f or "texture" not in f:
            continue
        im = _texture(f["texture"], textures)
        if im is None:
            continue
        im = _up(im, 16) if im.width != 16 else im
        uv = f.get("uv")
        if uv:
            x1, y1, x2, y2 = [max(0, min(16, round(v))) for v in uv]
            if x2 < x1:
                x1, x2 = x2, x1
            if y2 < y1:
                y1, y2 = y2, y1
            if x2 - x1 >= 1 and y2 - y1 >= 1:
                im = im.crop((x1, y1, x2, y2)).resize((16, 16), Image.NEAREST)
        if "tintindex" in f:
            im = _tint(im.copy(), f["texture"])
        return im
    return None


STANDIN = {"ars_nouveau:archmage_spell_book": "minecraft:item/enchanted_book", "backpacked:backpack": "minecraft:item/bundle"}
ALIAS_TEX = {"create:crushing_wheel": "create:block/crushing_wheel_plates", "sereneseasons:calendar": "sereneseasons:item/calendar_03",
             "ars_nouveau:archmage_spell_book": STANDIN["ars_nouveau:archmage_spell_book"], "backpacked:backpack": STANDIN["backpacked:backpack"],
             "create:blaze_burner": "create:block/blaze_burner_flame", "create:empty_blaze_burner": "minecraft:block/soul_sand"}


def _box(a, b, tex, **faces):
    return {"from": a, "to": b, "faces": {k: {"texture": f"minecraft:entity/{tex}@{v}", "uv": [0, 0, 16, 16]} for k, v in faces.items()}}


def _drawn_by_code(rid):
    """Chests, beds and shields have no block model: the game draws them from an entity texture."""
    if rid in ("minecraft:chest", "minecraft:trapped_chest"):
        t = "chest/" + ("trapped" if "trapped" in rid else "normal")
        return [_box([1, 0, 1], [15, 10, 15], t, south="42,33,14,10,180", east="28,33,14,10,180"),
                _box([1, 10, 1], [15, 15, 15], t, up="28,0,14,14,0", south="42,14,14,5,180", east="28,14,14,5,180"),
                _box([7, 7, 15], [9, 11, 16], t, up="1,0,2,1,0", south="1,1,2,4,0", east="0,1,1,4,0")]
    if rid == "minecraft:shield":
        return [_box([3, -1, 7], [13, 17, 9], "shield_base_nopattern", south="1,1,12,22,0", east="0,1,1,22,0", up="1,0,12,1,0")]
    if m := re.fullmatch(r"minecraft:(\w+)_bed", rid):
        t = "bed/" + m[1]
        return [_box([3, 1, 0], [13, 6, 8], t, up="6,6,16,16,0", east="22,6,6,16,90"),
                _box([3, 1, 8], [13, 6, 16], t, up="6,28,16,16,0", east="22,28,6,16,90", south="22,22,16,6,180")]


def icon(rid):
    """32x32 RGBA icon for an item id (cached)."""
    if rid in _ICONS:
        return _ICONS[rid]
    if rid in ALIAS_TEX:
        t = _texture(ALIAS_TEX[rid], {})
        if t is not None:
            _ICONS[rid] = _up(t)
            if rid in STANDIN:
                UNRESOLVED[rid] = "stand-in texture " + STANDIN[rid]
            return _ICONS[rid]
    ns, p = _split(rid)
    res = None
    m = None
    for cand in (f"{ns}:item/{p}", f"{ns}:block/{p}", f"{ns}:block/{p}/block", f"{ns}:block/{p}/item"):
        m = _model(cand)
        if m and (m["flat"] or m["elements"]):
            break
        m = None
    if els := _drawn_by_code(rid):
        res = _render(els, {})
    elif m and m["flat"]:
        layers = [k for k in m["textures"] if re.fullmatch(r"layer\d+", k)]
        base = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        ok = False
        for k in sorted(layers, key=lambda s: int(s[5:])):
            t = _texture(m["textures"][k], m["textures"])
            if t is not None:
                base.alpha_composite(_up(t))
                ok = True
        res = base if ok else None
    elif m and m["elements"]:
        res = _render(m["elements"], m["textures"])
    if res is None and _read(f"assets/{ns}/geo/weapons/{p}.geo.json"):  # only a 3D model: draw it from the side
        import quest_geo
        tex = Image.open(io.BytesIO(_read(f"assets/{ns}/textures/weapons/{p}/{p}.png"))).convert("RGBA")
        res = quest_geo.render(_jget(f"assets/{ns}/geo/weapons/{p}.geo.json"), tex, p)
    if res is None:  # texture-name fallbacks
        for sub in (f"item/{p}", f"block/{p}", f"block/{p}_top", f"item/{p}_0"):
            t = _texture(f"{ns}:{sub}", {})
            if t is not None:
                res = _up(t)
                break
    if res is None:
        UNRESOLVED[rid] = "no model/texture"
        res = _missing(rid)
    _ICONS[rid] = res
    return res


# ---------------------------------------------------------------- bitmap font
_FONT = None


def _font():
    global _FONT
    if _FONT is None:
        z = zipfile.ZipFile(VAN)
        im = Image.open(io.BytesIO(z.read("assets/minecraft/textures/font/ascii.png"))).convert("RGBA")
        cs = im.width // 16
        g = {}
        for c in range(256):
            cell = im.crop(((c % 16) * cs, (c // 16) * cs, (c % 16) * cs + cs, (c // 16) * cs + cs))
            a = cell.split()[3]
            w = 0
            for x in range(cs):
                if any(a.getpixel((x, y)) > 0 for y in range(cs)):
                    w = x + 1
            g[c] = (a, w if w else (4 * cs // 8 - 1 if c == 32 else 0))
        _FONT = (g, cs)
    return _FONT


def text_w(s, scale=1):
    g, cs = _font()
    return sum((g[min(ord(c), 255)][1] + 1) for c in s) * scale - scale


def text(im, x, y, s, col=CREAM, scale=1, shadow=True):
    g, cs = _font()
    s = s.encode("ascii", "replace").decode()
    cx = x
    for ch in s:
        a, w = g[min(ord(ch), 255)]
        if w:
            m = a.resize((cs * scale, cs * scale), Image.NEAREST) if scale != 1 else a
            if shadow:
                im.paste((col[0] // 5, col[1] // 5, col[2] // 5, 255), (cx + scale, y + scale), m)
            im.paste(tuple(col) + (255,), (cx, y), m)
        cx += (w + 1) * scale
    return cx


def text_c(im, cx, y, s, col=CREAM, scale=1, shadow=True):
    text(im, cx - text_w(s, scale) // 2, y, s, col, scale, shadow)


def wrap(s, n):
    out, cur = [], ""
    for w in s.split():
        if len(cur) + len(w) + (1 if cur else 0) > n and cur:
            out.append(cur)
            cur = w
        else:
            cur = (cur + " " + w).strip()
    if cur:
        out.append(cur)
    return out


# ---------------------------------------------------------------- primitives
def panel(w, h, accent=BRASS):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, w - 1, h - 1), fill=(20, 17, 14, 255))
    d.rectangle((1, 1, w - 2, h - 2), fill=tuple(int(c * 0.55) for c in accent) + (255,))
    d.rectangle((2, 2, w - 3, h - 3), fill=(40, 34, 28, 255))
    d.rectangle((3, 3, w - 4, h - 4), outline=(58, 50, 40, 255))
    for cx, cy in ((5, 5), (w - 6, 5), (5, h - 6), (w - 6, h - 6)):
        d.rectangle((cx - 1, cy - 1, cx + 1, cy + 1), fill=accent + (255,))
    return im


def spot(im, x, y, w, h, item):
    """Remember that this part of a picture shows an item, so the game can treat it as one."""
    if item != "minecraft:barrier":
        im.spots = getattr(im, "spots", []) + [[int(x), int(y), int(w), int(h), item]]


def put(im, item, x, y, size=32):
    """An item's icon without a slot around it."""
    ic = icon(item)
    im.alpha_composite(ic if size == 32 else ic.resize((size, size), Image.NEAREST), (int(x), int(y)))
    spot(im, x, y, size, size, item)


def slot(im, x, y, item=None, count=1, size=36, label=None):
    d = ImageDraw.Draw(im)
    d.rectangle((x, y, x + size - 1, y + size - 1), fill=(139, 139, 139, 255))
    d.line((x, y, x + size - 1, y), fill=(55, 55, 55, 255))
    d.line((x, y, x, y + size - 1), fill=(55, 55, 55, 255))
    d.line((x + size - 1, y + 1, x + size - 1, y + size - 1), fill=(255, 255, 255, 255))
    d.line((x + 1, y + size - 1, x + size - 1, y + size - 1), fill=(255, 255, 255, 255))
    if item:
        ic = icon(item) if isinstance(item, str) else item
        im.alpha_composite(ic, (x + (size - 32) // 2, y + (size - 32) // 2))
        if isinstance(item, str):
            spot(im, x, y, size, size, item)
        if count and count > 1:
            s = str(count)
            text(im, x + size - 3 - text_w(s), y + size - 11, s, (255, 255, 255), 1)


def arrow(im, x, y, col=BRASS, w=26):
    d = ImageDraw.Draw(im)
    d.rectangle((x, y - 2, x + w - 8, y + 1), fill=col + (255,))
    d.polygon([(x + w - 9, y - 7), (x + w, y), (x + w - 9, y + 6)], fill=col + (255,))


def _save(im, name):
    os.makedirs(OUT, exist_ok=True)
    im.save(f"{OUT}/{name}.png", optimize=True)
    MADE[name] = im.size
    if getattr(im, "spots", None):
        SPOTS[name] = im.spots
    return name, im.size[0], im.size[1]


def header(im, title, sub=None):
    text(im, 10, 8, title, BRASS_L, 1)
    if sub:
        text(im, im.width - 10 - text_w(sub), 8, sub, ANDES, 1)
    ImageDraw.Draw(im).line((8, 20, im.width - 9, 20), fill=BRASS_D + (255,))


# ---------------------------------------------------------------- tags / recipes
DEFAULT_TAGS = {
    "convergence:dyed/bed": "minecraft:red_bed", "minecraft:wool": "minecraft:white_wool", "minecraft:logs": "minecraft:oak_log",
    "minecraft:wooden_slabs": "minecraft:oak_slab", "minecraft:wooden_pressure_plates": "minecraft:oak_pressure_plate", "c:bookshelves": "minecraft:bookshelf", "c:tools/shear": "minecraft:shears", "c:storage_blocks/raw_iron": "minecraft:raw_iron_block",
    "c:ingots/gold": "minecraft:gold_ingot", "c:ingots/iron": "minecraft:iron_ingot", "c:plates/gold": "create:golden_sheet",
    "c:plates/iron": "create:iron_sheet", "c:plates/brass": "create:brass_sheet", "c:plates/copper": "create:copper_sheet",
    "c:water": "minecraft:water_bucket", "c:ingots/copper": "minecraft:copper_ingot", "c:ingots/brass": "create:brass_ingot",
    "c:ingots/zinc": "create:zinc_ingot", "c:ingots/wolfram": "subterrous:wolfram_ingot",
    "c:planks": "minecraft:oak_planks", "minecraft:planks": "minecraft:oak_planks", "c:logs": "minecraft:oak_log",
    "c:nuggets/diamond": "create_wt:diamond_nugget",
    "convergence:orb_trophies/ice": "cataclysm:black_steel_ingot",
    "c:gems/diamond": "minecraft:diamond", "c:gems/emerald": "minecraft:emerald", "c:dusts/redstone": "minecraft:redstone",
    "c:nuggets/iron": "minecraft:iron_nugget", "c:nuggets/gold": "minecraft:gold_nugget",
    "c:stones": "minecraft:stone", "c:cobblestones": "minecraft:cobblestone", "c:glass_blocks": "minecraft:glass",
    "c:rods/wooden": "minecraft:stick", "c:leathers": "minecraft:leather", "c:strings": "minecraft:string",
    "c:gems/ruby": "betternether:nether_ruby", "c:dusts/ender_pearl": "betterend:ender_dust",
    "c:ingots/netherite": "minecraft:netherite_ingot", "c:ingots/mithril": "irons_spellbooks:mithril_ingot",
}
_INV = None


def tag_item(tag):
    global _INV
    tag = tag.lstrip("#")
    if _INV is None:
        if not os.path.exists(INV):
            os.makedirs(CACHE, exist_ok=True)
            subprocess.run([sys.executable, "-I", f"{HERE}/tools/inventory.py", MODS, INV], check=True,
                           stdout=subprocess.DEVNULL)
        _INV = json.load(open(INV, encoding="utf-8"))["tags"]
    if tag in DEFAULT_TAGS:
        return DEFAULT_TAGS[tag]
    for k in (f"item#{tag}",):
        for v in _INV.get(k, []):
            if isinstance(v, str) and ":" in v and not v.startswith(("{", "#")):
                return v
    own = f"{BUILD}/data/{tag.replace(':', '/tags/item/', 1)}.json"
    if os.path.exists(own):
        ids = [v["id"] if isinstance(v, dict) else v for v in json.load(open(own, encoding="utf-8"))["values"]]
        if ids:
            return next((i for i in ids if i.startswith("minecraft:")), ids[0]).lstrip("#")
    UNRESOLVED["#" + tag] = "tag without item"
    return "minecraft:barrier"


def bucket(fluid):
    """The bucket a fluid is shown as: its own one."""
    own = {"create:honey": "create:honey_bucket", "minecraft:milk": "minecraft:milk_bucket"}.get(fluid, fluid.replace(":flowing_", ":") + "_bucket")
    ns, p = _split(own)
    if ns == "minecraft" or _read(f"assets/{ns}/models/item/{p}.json"):
        return own
    UNRESOLVED["fluid:" + fluid] = "fluid without a bucket"
    return "minecraft:water_bucket"


def ing(x):
    """Ingredient JSON -> (item id, count) ; fluids become buckets."""
    if isinstance(x, list):
        x = x[0]
    if not isinstance(x, dict):
        return ("minecraft:barrier", 1)
    n = x.get("count", 1)
    if "item" in x:
        return (x["item"] if isinstance(x["item"], str) else x["item"].get("id"), n)
    if "id" in x:
        iid = x["id"]
        if "amount" in x or "fluid" in x:
            return (bucket(iid), 1)
        return (iid, n)
    if "tag" in x:
        t = x["tag"]
        if "amount" in x and t.split(":")[-1] in ("lava", "milk", "honey", "experience"):
            return ({"lava": "minecraft:lava_bucket", "milk": "minecraft:milk_bucket", "honey": "create:honey_bucket"}.get(t.split(":")[-1], "minecraft:experience_bottle"), 1)
        if t.startswith("c:water") or "water" in t:
            return ("minecraft:water_bucket", 1)
        return (tag_item(t), n)
    if "fluid" in x:
        return (bucket(x["fluid"]), 1)
    return ("minecraft:barrier", 1)


def recipe(rid):
    ns, p = _split(rid)
    for path in (f"{BUILD}/data/{ns}/recipe/{p}.json", f"{HERE}/{ns}/res/data/{ns}/recipe/{p}.json"):
        if os.path.exists(path):
            return json.load(open(path, encoding="utf-8"))
    _build()
    for pre in ("recipe", "recipes"):
        t = DIDX.get(f"data/{ns}/{pre}/{p}.json")
        if t:
            return json.loads(t[0].read(t[1]).decode("utf-8-sig"))
    return None


MACHINE = {"create:crushing": ("create:crushing_wheel", "Crushing"), "create:mixing": ("create:mechanical_mixer", "Mixing"),
           "create:mechanical_crafting": ("create:mechanical_crafter", "Mech. crafting"), "alloyed:forging_shaped": ("alloyed:forge", "Alloy Forge"),
           "createaddition:rolling": ("createaddition:rolling_mill", "Rolling"), "create:pressing": ("create:mechanical_press", "Pressing"),
           "create:milling": ("create:millstone", "Milling"), "minecraft:smelting": ("minecraft:furnace", "Smelting"),
           "create:compacting": ("create:basin", "Compacting"), "create:splashing": ("create:encased_fan", "Washing"),
           "create:haunting": ("create:encased_fan", "Haunting"), "create:cutting": ("create:mechanical_saw", "Sawing"),
           "minecraft:blasting": ("minecraft:blast_furnace", "Blasting"), "kaleidoscope_cookery:chopping_board": ("kaleidoscope_cookery:chopping_board", "Chopping"),
           "kaleidoscope_cookery:bamboo_tray": ("kaleidoscope_cookery:bamboo_tray", "Tray")}


def card_recipe(rid, name=None, title=None, sub=None, result_name=None, rjson=None):
    r = rjson or recipe(rid)
    name = name or "rc_" + re.sub(r"\W+", "_", rid)
    if r is None:
        UNRESOLVED["recipe:" + rid] = "recipe json not found"
        return None
    t = r.get("type", "")
    res = r.get("result") or r.get("output") or (r.get("results") or [{}])[0]
    ritem = ing(res) if isinstance(res, (dict, list)) else (res, 1)
    title = title or ritem[0].split(":")[1].replace("_", " ").title()
    if t in ("minecraft:crafting_shaped", "create:mechanical_crafting", "alloyed:forging_shaped"):
        mach = ("minecraft:crafting_table", "Crafting table") if t == "minecraft:crafting_shaped" else MACHINE[t]
        return grid(name, title, mach[1] if not sub else sub, r["pattern"], {k: ing(v) for k, v in r["key"].items()}, ritem,
                    machine=mach[0])
    if t == "minecraft:crafting_shapeless":
        pat = [[None] * 3 for _ in range(3)]
        for i, x in enumerate(r["ingredients"][:9]):
            pat[i // 3][i % 3] = ing(x)
        return grid(name, title, sub or "Shapeless", ["ABC", "DEF", "GHI"],
                    {c: pat[i // 3][i % 3] for i, c in enumerate("ABCDEFGHI") if pat[i // 3][i % 3]}, ritem, machine="minecraft:crafting_table")
    if t == "create:sequenced_assembly":
        steps = []
        for s in r["sequence"]:
            st = s["type"].split(":")[1]
            if st == "deploying":
                steps.append(("Deploy", ing(s["ingredients"][1])))
            elif st == "filling":
                steps.append(("Fill", ing(s["ingredients"][1])))
            elif st == "pressing":
                steps.append(("Press", ("create:mechanical_press", 1)))
            elif st == "cutting":
                steps.append(("Saw", ("create:mechanical_saw", 1)))
            else:
                steps.append((st.title(), ("minecraft:barrier", 1)))
        return assembly(name, title, ing(r["ingredient"]), steps, r.get("loops", 1), ing(r["results"][0]), sub)
    if t in MACHINE:
        ins = [ing(x) for x in (r.get("ingredients") or [r["ingredient"]])]
        merged = {}
        for i, c in ins:
            merged[i] = merged.get(i, 0) + c
        outs = r.get("results") or r["result"]
        outs = [ing(x) for x in (outs if isinstance(outs, list) else [outs])][:4]
        heat = r.get("heat_requirement")
        return flow(name, title, sub or MACHINE[t][1], list(merged.items()), MACHINE[t][0],
                    {"heated": "Heated", "superheated": "Superheated"}.get(heat, MACHINE[t][1]), outs, heat=heat)
    if t == "create:deploying":
        return flow(name, title, sub or "Deployer", [ing(x) for x in r["ingredients"]], "create:deployer", "Deployer", [ing(x) for x in r["results"]][:4])
    if t == "minecraft:smithing_transform":
        return flow(name, title, sub or "Smithing Table", [ing(r[k]) for k in ("template", "base", "addition")], "minecraft:smithing_table", "Smithing", [ritem])
    if t == "ars_nouveau:imbuement":
        return flow(name, title, sub or "Imbuement Chamber", [ing(r["input"])], "ars_nouveau:imbuement_chamber", "Imbue", [ing(r["output"])])
    UNRESOLVED["recipe:" + rid] = "unsupported type " + t
    return None


_RIDX = None
_RANK = ["create:sequenced_assembly", "create:mechanical_crafting", "minecraft:crafting_shaped", "minecraft:crafting_shapeless",
         "create:mixing", "create:crushing", "createaddition:rolling", "create:pressing"]


def _res_id(r):
    res = r.get("result") or r.get("output") or (r.get("results") or [None])[0]
    if isinstance(res, str):
        return res
    if isinstance(res, dict):
        return res.get("id") or res.get("item")
    return None


def _best(item_id):
    """(score, recipe id, recipe) of the best recipe producing item_id (pack overrides first), or None."""
    global _RIDX
    if _RIDX is None:
        _RIDX = {}
        _build()
        srcs = []
        for root, _, fs in os.walk(f"{BUILD}/data"):
            for f in fs:
                if f.endswith(".json") and re.search(r"[/\\]recipes?[/\\]", root + "/"):
                    p = os.path.join(root, f)
                    m = re.search(r"data/([^/]+)/recipes?/(.+)\.json$", p.replace("\\", "/"))
                    if m:
                        srcs.append((f"{m.group(1)}:{m.group(2)}", lambda p=p: json.load(open(p, encoding="utf-8")), 0))
        for n, (zf, zn) in DIDX.items():
            m = re.match(r"data/([^/]+)/recipes?/(.+)\.json$", n)
            if not m:
                continue
            srcs.append((f"{m.group(1)}:{m.group(2)}", lambda zf=zf, zn=zn: json.loads(zf.read(zn).decode("utf-8-sig")), 1))
        for rid, ld, pri in srcs:
            try:
                r = ld()
            except Exception:
                continue
            t = r.get("type", "")
            if t not in _RANK:
                continue
            out = _res_id(r)
            if not out:
                continue
            score = (pri, _RANK.index(t))
            if out not in _RIDX or score < _RIDX[out][0]:
                _RIDX[out] = (score, rid, r)
    return _RIDX.get(item_id)


def best_recipe(item_id):
    hit = _best(item_id)
    return hit and hit[2]


def card_item(item_id, **kw):
    """Render a card for the best recipe producing item_id."""
    hit = _best(item_id)
    if not hit:
        UNRESOLVED["recipe-for:" + item_id] = "no supported recipe"
        return None
    _, rid, r = hit
    return card_recipe(rid, rjson=r, **kw)


def grid(name, title, sub, pattern, key, result, machine=None, note=None):
    rows, cols = len(pattern), max(len(x) for x in pattern)
    cell = 36
    gw, gh = cols * cell, rows * cell
    W = 16 + gw + 78 + 56 + 14
    H = 30 + max(gh, 60) + (16 if note else 0) + 12
    im = panel(W, H)
    header(im, title, sub)
    oy = 30 + (max(gh, 60) - gh) // 2
    for ry, row in enumerate(pattern):
        for cx, ch in enumerate(row):
            it = key.get(ch)
            slot(im, 14 + cx * cell, oy + ry * cell, it[0] if it else None, it[1] if it else 1)
    ax = 14 + gw + 14
    cy = 30 + max(gh, 60) // 2
    arrow(im, ax + 6, cy + 10)
    if machine:
        put(im, machine, ax + 3, cy - 30)
    slot(im, W - 14 - 44, cy - 22, result[0], result[1], size=44)
    if note:
        text(im, 12, H - 22, note, ANDES)
    return _save(im, name)


def assembly(name, title, inp, steps, loops, result, sub=None):
    n = len(steps)
    W = 14 + 40 + 20 + n * 60 + 56 + 62 + 14
    H = 98
    im = panel(W, H)
    header(im, title, sub or "Sequenced assembly")
    slot(im, 14, 40, inp[0], 1, 36)
    x = 14 + 36 + 6
    arrow(im, x, 58, w=18)
    x += 24
    for lbl, it in steps:
        text_c(im, x + 18, 28, lbl, BRASS_L)
        slot(im, x, 40, it[0], 1, 36)
        arrow(im, x + 38, 58, w=16)
        x += 56
    text_c(im, x + 6, 44, f"x{loops}", BRASS_L, 2)
    text_c(im, x + 6, 66, "loops", ANDES)
    slot(im, W - 14 - 40, 38, result[0], 1, 40)
    return _save(im, name)


def flow(name, title, sub, inputs, machine, mlabel, outputs, heat=None):
    cols = 3 if len(inputs) > 4 else 2 if len(inputs) > 2 else 1
    rows = math.ceil(len(inputs) / cols)
    ih = max(rows * 36, len(outputs) * 40, 60)
    W = 14 + cols * 36 + 100 + 56 + 14 + (46 if len(outputs) > 2 else 0)
    H = 32 + ih + 14
    im = panel(W, H)
    header(im, title, sub)
    oy = 30 + (ih - rows * 36) // 2
    for i, (it, c) in enumerate(inputs):
        slot(im, 14 + (i % cols) * 36, oy + (i // cols) * 36, it, c)
    mx = 14 + cols * 36 + 14
    cy = 30 + ih // 2
    put(im, machine, mx + 28, cy - 34)
    arrow(im, mx + 12, cy + 6, w=56)
    text_c(im, mx + 40, cy + 18, mlabel, BRASS_L)
    if heat:
        put(im, "create:blaze_burner", mx, cy - 34)
    oy2 = 30 + (ih - len(outputs) * 40) // 2
    for i, (it, c) in enumerate(outputs):
        slot(im, W - 14 - 40, oy2 + i * 40, it, c, 40)
    return _save(im, name)


def strip(name, title, nodes, accent=BRASS, arrows=True):
    """Row of (item_id, label), with arrows if they are steps. Up to 7 nodes."""
    n = len(nodes)
    nw = 60 if n <= 7 else 52
    W = 16 + n * nw + (n - 1) * 14 + 16
    maxl = 3
    H = 28 + 40 + maxl * 10 + 14
    im = panel(W, H, accent)
    header(im, title)
    for i, (it, lbl) in enumerate(nodes):
        x = 16 + i * (nw + 14)
        slot(im, x + (nw - 36) // 2, 30, it, 1, 36)
        for j, line in enumerate(wrap(lbl, nw // 7)[:maxl]):
            text_c(im, x + nw // 2, 72 + j * 10, line, CREAM)
        if arrows and i < n - 1:
            arrow(im, x + nw - 2, 49, accent, w=16)
    return _save(im, name)


def divider(name, accent=BRASS):
    W, H = 256, 14
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.line((8, 7, 108, 7), fill=accent + (255,))
    d.line((148, 7, 248, 7), fill=accent + (255,))
    d.line((8, 8, 108, 8), fill=tuple(c // 2 for c in accent) + (255,))
    d.line((148, 8, 248, 8), fill=tuple(c // 2 for c in accent) + (255,))
    _gear(d, 128, 7, 5, 8, accent, (0, 0, 0, 0))
    return _save(im, name)


def _gear(d, cx, cy, r, teeth, col, hole, tw=0.25):
    for i in range(teeth):
        a = 2 * math.pi * i / teeth
        pts = []
        for ra, da in ((r - 1, -tw), (r + max(2, r // 4), -tw * 0.6), (r + max(2, r // 4), tw * 0.6), (r - 1, tw)):
            pts.append((cx + ra * math.cos(a + da), cy + ra * math.sin(a + da)))
        d.polygon(pts, fill=col + (255,) if len(col) == 3 else col)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=col + (255,) if len(col) == 3 else col)
    hr = max(1, int(r * 0.4))
    d.ellipse((cx - hr, cy - hr, cx + hr, cy + hr), fill=hole)


def banner(name, title, sub, icons, accent=BRASS):
    W, H = 512, 96
    rng = random.Random(name)
    im = Image.new("RGBA", (W, H), DARK + (255,))
    d = ImageDraw.Draw(im)
    for y in range(0, H, 4):
        for x in range(0, W, 4):
            v = rng.randint(-7, 7)
            k = 1.0 - abs(y - H / 2) / H * 0.5
            d.rectangle((x, y, x + 3, y + 3), fill=(int((46 + v) * k), int((40 + v) * k), int((34 + v) * k), 255))
    dark_acc = tuple(c // 3 for c in accent)
    for gx, gy, gr, gt in ((40, 70, 34, 12), (470, 24, 28, 10), (255, 98, 20, 8), (120, 8, 16, 8), (400, 90, 22, 9)):
        _gear(d, gx, gy, gr, gt, dark_acc, (38, 33, 28, 255))
    d.rectangle((0, 0, W - 1, H - 1), outline=BRASS_D + (255,), width=3)
    d.rectangle((3, 3, W - 4, H - 4), outline=accent + (255,))
    for cx, cy in ((7, 7), (W - 8, 7), (7, H - 8), (W - 8, H - 8)):
        d.rectangle((cx - 2, cy - 2, cx + 2, cy + 2), fill=BRASS_L + (255,))
    xs = [26, W - 26 - 64] if len(icons) >= 2 else [26]
    for ic, x in zip(icons[:2], xs):
        d.ellipse((x - 4, 14, x + 68, 86), fill=(24, 20, 16, 255), outline=accent + (255,), width=2)
        put(im, ic, x, 18, 64)
    tx0, tx1 = 112, W - 112
    sc = 3
    while sc > 1 and text_w(title, sc) > tx1 - tx0 - 8:
        sc -= 1
    pl = Image.new("RGBA", (tx1 - tx0, 66), (16, 13, 10, 200))
    im.alpha_composite(pl, (tx0, 15))
    d.rectangle((tx0, 15, tx1 - 1, 80), outline=BRASS_D + (255,))
    ty = 24 if sub else 36
    text_c(im, (tx0 + tx1) // 2, ty + (0 if sc == 3 else 4), title, accent, sc)
    if sub:
        text_c(im, (tx0 + tx1) // 2, 60, sub[:48], CREAM, 1)
    return _save(im, name)


def save_spots():
    """The list of items on each picture still in use. A later item covers an earlier one, so the last comes first."""
    path = f"{BUILD}/assets/convergence/quest_items.json"
    rows = [f'  {json.dumps(n)}: {{"w": {MADE[n][0]}, "h": {MADE[n][1]}, "items": {json.dumps(SPOTS[n][::-1])}}}' for n in sorted(SPOTS)]
    open(path, "w", encoding="utf-8", newline="\n").write("{\n" + ",\n".join(rows) + "\n}\n")
    return sum(map(len, SPOTS.values()))


PANEL = 194  # the quest window is 200 wide unless the title is longer; wider images get cut off on both sides


def tag(name, w=None, h=None, align="center"):
    """Description line for an image already rendered."""
    nw, nh = MADE[name]
    dw = min(nw, PANEL)
    dh = round(nh * dw / nw)
    return f"{{image:convergence:textures/quests/{name}.png width:{dw} height:{dh} align:{align}}}"


if __name__ == "__main__":
    import sys
    banner("t_banner", "Brass Age", "Heat, brass and automation", ["create:brass_ingot", "create:precision_mechanism"])
    card_recipe("create:sequenced_assembly/precision_mechanism")
    card_recipe("cataclysm:desert_eye")
    card_recipe("createaddition:mixing/electrum")
    strip("t_strip", "Tiers", [("create:andesite_alloy", "Andesite"), ("create:brass_ingot", "Brass"), ("createaddition:electric_motor", "Electric")])
    print(MADE, UNRESOLVED)
