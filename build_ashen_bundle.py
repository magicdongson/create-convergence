#!/usr/bin/env python3
"""Build one merged resource pack for the 1.21.1(1) instance.

Layers selected packs (flattening overlays valid for pack_format 34), merges
lang/atlas/sounds JSON, generates Ashen-style random variants for Terrain Slabs,
and fills textures the game log reports missing.
"""
import io, json, os, re, sys, zipfile
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "convergence-src"))
from pack_paths import INST as INSTANCE, MODS, PRISM, need_vanilla

# Source packs are not in the repo; set ASHEN_SOURCES to the folder that holds them.
SRC = os.environ.get("ASHEN_SOURCES") or f"{PRISM}/instances/1.21.1/minecraft/resourcepacks"
INST = f"{INSTANCE}/minecraft"
VANILLA = need_vanilla()
OUT = sys.argv[1]
FMT = 34

# lowest priority first
PACKS = [
    "Ashen_16x (1).zip",
    "bushy-leaves-1-6-5.zip",
    "Ashen_Autumn_Forest.zip",
    "Ashen + Nature's Spirit 1.21.1.zip",
    "Ashen - Curios Compat.zip",
    "Farmer's Delight Refabricated Ashen Compat (1).zip",
    "FreshAnimations_v1.11.2_1.20+.zip",
    "FA+All_Extensions-v1.10.1.zip",
    "Ashen_Custom_Mobs.zip",
    "Ashen_Custom_Mobs_x_Fresh_Animations.zip",
    "Torrezx-Blaze_rework.zip",
    "§6Effect Icons Recrafted§8.zip",
]

MERGE_RE = re.compile(r"^assets/[^/]+/(lang/[^/]+\.json|atlases/[^/]+\.json|sounds\.json)$")
JUNK = re.compile(r"(Thumbs\.db|\.DS_Store|desktop\.ini)$", re.I)

files: dict[str, bytes] = {}
history: dict[str, list[tuple[str, bytes]]] = {}  # path -> every (pack, data) that supplied it, lowest priority first
CURRENT = [""]
jem_src: dict[str, str] = {}  # CEM model path -> pack that supplied it
log = []


def loads(b):
    return json.loads(b.decode("utf-8-sig"))


def put(path, data):
    if JUNK.search(path):
        return
    if MERGE_RE.match(path) and path in files:
        try:
            old, new = loads(files[path]), loads(data)
            if path.split("/")[2] == "atlases":
                old.setdefault("sources", []).extend(new.get("sources", []))
            else:
                old.update(new)
            files[path] = json.dumps(old, ensure_ascii=False, indent=1).encode()
            return
        except Exception:
            pass
    files[path] = data
    if path.endswith(".jem"):
        jem_src[path] = CURRENT[0]
    if path.endswith(".png") and ("/textures/entity/" in path or "/optifine/random/entity/" in path):
        history.setdefault(path, []).append((CURRENT[0], data))


def overlay_dirs(meta):
    out = []
    for e in (meta.get("overlays") or {}).get("entries", []):
        f = e.get("formats")
        if isinstance(f, int):
            lo = hi = f
        elif isinstance(f, list):
            lo, hi = f
        elif isinstance(f, dict):
            lo, hi = f.get("min_inclusive", 0), f.get("max_inclusive", 9999)
        else:
            lo, hi = e.get("min_format", [0])[0], e.get("max_format", [9999])[0]
        if lo <= FMT <= hi:
            out.append(e["directory"])
    return out


for name in PACKS:
    z = zipfile.ZipFile(f"{SRC}/{name}")
    try:
        meta = loads(z.read("pack.mcmeta"))
    except Exception:
        meta = {}
    dirs = [""] + [d + "/" for d in overlay_dirs(meta)]
    CURRENT[0] = name
    n = 0
    for d in dirs:
        for info in z.infolist():
            p = info.filename
            if info.is_dir() or not p.startswith(d + "assets/"):
                continue
            put(p[len(d):], z.read(info))
            n += 1
    log.append(f"{name}: {n} files, overlays {dirs[1:]}")

# ---------------------------------------------------------------- entity layout repair
# Packs disagree on entity texture layouts (e.g. Fresh Animations ships 64x64 cows, Ashen Custom Mobs' cow model
# expects Ashen's 64x32 one). For every entity texture, find the layout the final model needs (the bundle's CEM
# model textureSize, else vanilla 1.21.1) and, if the winning texture doesn't fit, fall back to the highest-priority
# version from any pack that does, or to vanilla.
import struct

CEM_FOR = {"red_mooshroom": "mooshroom", "brown_mooshroom": "mooshroom", "magmacube": "magma_cube",
           "spider_eyes": "spider", "trident_riptide": "trident_riptide"}


def png_size(b):
    return struct.unpack(">II", b[16:24])


def needed_ratio(path):
    stem = path.rsplit("/", 1)[1][:-4]
    parent = path.split("/textures/entity/", 1)[1].split("/")[0]
    for name in (CEM_FOR.get(stem), stem, parent if stem.startswith(parent) else None):
        if not name:
            continue
        jem = f"assets/minecraft/optifine/cem/{name}.jem"
        if jem in files:
            try:
                ts = loads(files[jem])["textureSize"]
                return ts[0] / ts[1], f"{name}.jem", jem_src.get(jem, "")
            except Exception:
                pass
    vp = path if path.startswith("assets/minecraft/") else None
    if vp and vp in VAN_NAMES:
        w, h = png_size(VAN_JAR.read(vp))
        return w / h, "vanilla", ""
    return None, None, ""


VAN_JAR = zipfile.ZipFile(VANILLA)
VAN_NAMES = set(VAN_JAR.namelist())
for path in sorted(history):
    if path not in VAN_NAMES or "/entity/banner/" in path or "/entity/shield/" in path:  # only textures 1.21.1 loads; patterns are not mobs
        continue
    want, why, model_pack = needed_ratio(path)
    if want is None:
        continue
    w, h = png_size(files[path])
    if abs(w / h - want) < 0.01:
        continue
    # Prefer the model's own pack, then Ashen packs (the bundle's art style), then plain priority order.
    cands = list(reversed(history[path][:-1]))
    cands.sort(key=lambda c: 0 if c[0] == model_pack else 1 if c[0].startswith("Ashen") else 2)
    for pack, data in cands:
        a, b = png_size(data)
        if abs(a / b - want) < 0.01:
            files[path] = data
            log.append(f"layout fix {path}: {w}x{h} -> {a}x{b} from {pack} (needed by {why})")
            break
    else:
        if path in VAN_NAMES and why == "vanilla":
            files[path] = VAN_JAR.read(path)
            log.append(f"layout fix {path}: {w}x{h} -> vanilla (no pack fits)")
        else:
            log.append(f"layout UNFIXED {path}: {w}x{h}, needs ratio {want:.2f} ({why})")

# ---------------------------------------------------------------- Ashen Custom Mobs texture match
# Ashen Custom Mobs' models (sheep, husk...) map onto Ashen's own vanilla-layout textures, but name none, so they use the
# default path. Fresh Animations ships a texture of the SAME size there with a different layout (its eyes are separate
# model parts, so the face is drawn without eyes), and it outranks Ashen. The ratio check above cannot see that, and the
# result was eyeless sheep. When the winning model is an Ashen Custom Mobs one and its texture came from a Fresh
# Animations pack, use Ashen's texture, and drop the Fresh Animations random variants of it (same layout problem).
ACM_PACKS = {"Ashen_Custom_Mobs.zip", "Ashen_Custom_Mobs_x_Fresh_Animations.zip"}
for jem, src in sorted(jem_src.items()):
    if src not in ACM_PACKS or jem not in files:
        continue
    name = jem.rsplit("/", 1)[1][:-4]
    try:
        if loads(files[jem]).get("texture"):
            continue
    except Exception:
        continue
    for tex in (f"assets/minecraft/textures/entity/{name}/{name}.png", f"assets/minecraft/textures/entity/{name}.png",
                f"assets/minecraft/textures/entity/zombie/{name}.png", f"assets/minecraft/textures/entity/skeleton/{name}.png"):
        hist = history.get(tex)
        if not hist or not hist[-1][0].startswith(("FreshAnimations", "FA+")):
            continue
        ashen = next((d for pk, d in reversed(hist) if pk.startswith("Ashen")), None)
        if ashen is None:
            continue
        files[tex] = ashen
        rnd = tex.replace("/textures/entity/", "/optifine/random/entity/")[:-4]
        gone = [f for f in list(files) if re.fullmatch(re.escape(rnd) + r"[0-9]+\.png", f)
                and all(pk.startswith(("FreshAnimations", "FA+")) for pk, _ in history.get(f, [("?", b"")]))]
        for f in gone:
            del files[f]
        if gone and rnd + ".properties" in files:
            del files[rnd + ".properties"]
        log.append(f"ACM texture match {tex}: Ashen's texture for {src} {name}.jem (was Fresh Animations'), dropped {len(gone)} FA variants")
        break

# CEM models whose texture (after the repair above) has a different layout are dropped; the entity falls back to its
# base model (e.g. cow_baby.jem -> cow.jem) or vanilla.
for jem in sorted(p for p in files if re.match(r"assets/minecraft/optifine/cem/[a-z0-9_]+\.jem$", p)):
    name = jem.rsplit("/", 1)[1][:-4]
    try:
        j = loads(files[jem])
        ts = j["textureSize"]
    except Exception:
        continue
    if j.get("texture"):
        continue  # model names its own texture
    base = re.sub(r"_(baby)$", "", name)
    tex = next((t for t in (f"assets/minecraft/textures/entity/{base}/{base}.png", f"assets/minecraft/textures/entity/{base}.png")
                if t in files and t in VAN_NAMES), None)
    if not tex:
        continue
    w, h = png_size(files[tex])
    if abs(w / h - ts[0] / ts[1]) > 0.01:
        del files[jem]
        log.append(f"dropped {name}.jem: expects {ts[0]}x{ts[1]} layout, texture is {w}x{h}")


# ---------------------------------------------------------------- ETF random-variant size repair
# ETF swaps in optifine/random/entity/<mob>/<name>N.png for the base texture <name>.png but the CEM model keeps ONE
# textureSize. A 1.21.5 style 64x64 variant (Fresh Animations extensions ship pig2-4, cow2, enderman2 ...) on a 64x32
# model samples the wrong texels: most faces land on transparent pixels and vanish, leaving a head cube plus loose
# planes. So every variant must have the base texture's aspect ratio. Fix order: same path from another pack that fits
# (e.g. Ashen's own 64x32 overlay version), else a copy of the base texture itself (variant becomes identical).
RANDOM_RE = re.compile(r"^assets/minecraft/optifine/random/entity/(.+?)/([a-z0-9_]+?)(\d+)\.png$")


def served_entity_tex(rel):
    p = "assets/minecraft/textures/entity/" + rel
    if p in files:
        return files[p]
    return VAN_JAR.read(p) if p in VAN_NAMES else None


variant_fixed = variant_copied = 0
for path in sorted(p for p in files if RANDOM_RE.match(p)):
    m = RANDOM_RE.match(path)
    base = next((b for b in (served_entity_tex(f"{m[1]}/{m[2]}.png"), served_entity_tex(f"{m[2]}.png")) if b), None)
    if base is None:
        continue
    bw, bh = png_size(base)
    w, h = png_size(files[path])
    if abs(w / h - bw / bh) < 0.01:
        continue
    for pack, data in reversed(history.get(path, [])[:-1]):
        a, b = png_size(data)
        if abs(a / b - bw / bh) < 0.01:
            files[path] = data
            variant_fixed += 1
            log.append(f"variant fix {path}: {w}x{h} -> {a}x{b} from {pack}")
            break
    else:
        files[path] = base
        variant_copied += 1
        log.append(f"variant fix {path}: {w}x{h} -> copy of base {bw}x{bh} (no pack version fits)")
log.append(f"variant repair: {variant_fixed} taken from another pack, {variant_copied} replaced by the base texture")


# ---------------------------------------------------------------- cloud texture repair
# Ashen's environment/clouds.png is a 1.21.2+ style soft, speckled mask (57% of texels non-zero, partial alpha). 1.21.1 /
# mod cloud renderers (Create Atmospherics draws vanilla clouds under Eclipse) turn EVERY texel with alpha >= 10 into a
# separate 12 px cube, so the sky fills with hundreds of lone grey squares. 1.21.1 needs vanilla's coherent mask: opaque
# (alpha 255) blobs, transparent elsewhere. Any bundle clouds.png that is not strictly binary-alpha or not vanilla-sized
# is replaced by vanilla's.
CLOUDS = "assets/minecraft/textures/environment/clouds.png"
if CLOUDS in files:
    _im = Image.open(io.BytesIO(files[CLOUDS])).convert("RGBA")
    _alpha = set(_im.getchannel("A").getdata())
    if not _alpha <= {0, 255} or png_size(files[CLOUDS]) != png_size(VAN_JAR.read(CLOUDS)):
        files[CLOUDS] = VAN_JAR.read(CLOUDS)
        log.append(f"cloud fix: {CLOUDS} had soft alpha ({len(_alpha)} levels) -> vanilla binary clouds.png")

# ---------------------------------------------------------------- resolution
van = zipfile.ZipFile(VANILLA)
TS = zipfile.ZipFile(f"{MODS}/terrain_slabs-neoforge-3.1.2.jar")
TS_NAMES = set(TS.namelist())
vnames = set(van.namelist())


def nid(t):
    return t if ":" in t else "minecraft:" + t


def rpath(rid, kind, ext=".json"):
    ns, p = nid(rid).split(":", 1)
    return f"assets/{ns}/{kind}/{p}{ext}"


def read_json(path, vanilla_only=False):
    if not vanilla_only and path in files:
        return loads(files[path])
    if path in vnames:
        return loads(van.read(path))
    if not vanilla_only and path in TS_NAMES:
        return loads(TS.read(path))
    return None


def model_textures(mid, vanilla_only=False, depth=0):
    m = read_json(rpath(mid, "models"), vanilla_only)
    if m is None or depth > 20:
        return {}
    tex = {}
    if "parent" in m:
        tex.update(model_textures(m["parent"], vanilla_only, depth + 1))
    tex.update(m.get("textures", {}))
    # resolve #refs
    for _ in range(10):
        for k, v in list(tex.items()):
            if isinstance(v, str) and v.startswith("#"):
                tex[k] = tex.get(v[1:], v)
    return {k: nid(v) for k, v in tex.items() if isinstance(v, str) and not v.startswith("#")}


def parse_key(k):
    return dict(x.split("=") for x in k.split(",") if x) if k else {}


def match_key(variants, props):
    best, score = None, -1
    for k in variants:
        kp = parse_key(k)
        if all(props.get(a) == b for a, b in kp.items()) and len(kp) > score:
            best, score = k, len(kp)
    return best


def as_list(v):
    return v if isinstance(v, list) else [v]


SOURCE_ALIAS = {
    "coarse": "coarse_dirt", "path": "dirt_path", "endstone": "end_stone",
    "moss": "moss_block", "grass": "grass_block", "snow": "snow_block",
}


def source_block(slab_name):
    if slab_name.endswith("_on_top"):
        b = slab_name[: -len("_on_top")]
        return "snow" if b == "snow" else b
    b = slab_name[: -len("_slab")] if slab_name.endswith("_slab") else slab_name
    b = b.removeprefix("terrain_")
    return SOURCE_ALIAS.get(b, b)


# textures renamed by Mojang that Terrain Slabs still points at
RENAMED = {"minecraft:block/grass": "minecraft:block/short_grass"}

# ---------------------------------------------------------- terrain slabs
ts = zipfile.ZipFile(f"{MODS}/terrain_slabs-neoforge-3.1.2.jar")
gen_models = gen_states = 0
for p in ts.namelist():
    m = re.match(r"assets/terrain_slabs/blockstates/(.+)\.json$", p)
    if not m:
        continue
    slab = m.group(1)
    src = source_block(slab)
    a_bs = read_json(f"assets/minecraft/blockstates/{src}.json")
    v_bs = read_json(f"assets/minecraft/blockstates/{src}.json", vanilla_only=True)
    if not a_bs or not v_bs or "variants" not in a_bs or "variants" not in v_bs:
        continue
    state = loads(ts.read(p))
    if "variants" not in state:
        continue
    changed = False
    new_variants = {}
    for key, entries in state["variants"].items():
        props = parse_key(key)
        ak, vk = match_key(a_bs["variants"], props), match_key(v_bs["variants"], props)
        if ak is None or vk is None:
            new_variants[key] = entries
            continue
        a_list = as_list(a_bs["variants"][ak])
        v_tex = model_textures(as_list(v_bs["variants"][vk])[0]["model"], vanilla_only=True)
        out = []
        for e in as_list(entries):
            mid = nid(e["model"])
            if mid.startswith("minecraft:block/"):
                # full (double) block: reuse Ashen's own variant list
                for av in a_list:
                    ne = {"model": av["model"]}
                    for r in ("x", "y"):
                        if av.get(r):
                            ne[r] = av[r]
                    if av.get("weight", 1) != 1:
                        ne["weight"] = av["weight"]
                    out.append(ne)
                continue
            base_tex = {k: RENAMED.get(v, v) for k, v in model_textures(mid).items()}
            for i, av in enumerate(a_list):
                a_tex = model_textures(av["model"])
                subst = {v_tex[k]: a_tex[k] for k in v_tex if k in a_tex and v_tex[k] != a_tex[k]}
                new_tex = {k: subst.get(v, v) for k, v in base_tex.items()}
                if new_tex != base_tex:
                    vname = f"block/ashen/{slab}/{mid.rsplit('/', 1)[1]}_{i}"
                    path = f"assets/terrain_slabs/models/{vname}.json"
                    if path not in files:
                        files[path] = json.dumps({"parent": mid, "textures": new_tex}, indent=1).encode()
                        gen_models += 1
                    ne = {"model": f"terrain_slabs:{vname}"}
                else:
                    ne = {"model": mid}
                y = (e.get("y", 0) + av.get("y", 0)) % 360
                if y:
                    ne["y"] = y
                if e.get("x"):
                    ne["x"] = e["x"]
                if e.get("uvlock"):
                    ne["uvlock"] = True
                if av.get("weight", 1) != 1:
                    ne["weight"] = av["weight"]
                out.append(ne)
        # dedupe while keeping order
        seen, ded = set(), []
        for o in out:
            s = json.dumps(o, sort_keys=True)
            if s not in seen:
                seen.add(s)
                ded.append(o)
        if len(ded) > 1 or json.dumps(ded) != json.dumps(as_list(entries)):
            changed = True
        new_variants[key] = ded
    if changed:
        files[p] = json.dumps({"variants": new_variants}, indent=1).encode()
        gen_states += 1
log.append(f"terrain_slabs: {gen_states} blockstates, {gen_models} variant models")


# ---------------------------------------------------------- missing textures
def jar_read(jar, path):
    with zipfile.ZipFile(f"{MODS}/{jar}") as z:
        return z.read(path)


def ensure(path, data, why):
    if path not in files:
        files[path] = data
        log.append(f"filled {path} ({why})")


aces = "aces_spell_utils-1.2.7.5-1.21.1.jar"
ensure("assets/aces_spell_utils/textures/item/scroll_ritual.png",
       jar_read(aces, "assets/aces_spell_utils/textures/item/ritual_scroll.png"), "renamed ritual_scroll")
for s in ("hydro", "ritual"):
    ensure(f"assets/discerning_the_eldritch/textures/item/affinity_ring_{s}.png",
           jar_read(aces, f"assets/aces_spell_utils/textures/item/affinity_ring_{s}.png"), "copied from aces")

ns = "natures_spirit-neoforge-1.21.1-2.4.3.jar"


def img(b):
    return Image.open(io.BytesIO(b)).convert("RGBA")


def ns_tex(name):
    p = f"assets/natures_spirit/textures/block/{name}.png"
    return files.get(p) or jar_read(ns, p)


fir, frosty_fir, larch = img(ns_tex("fir_leaves")), img(ns_tex("frosty_fir_leaves")), img(ns_tex("larch_leaves"))
frost = larch.copy()
if fir.size == frosty_fir.size == larch.size:
    fp, ffp, out = fir.load(), frosty_fir.load(), frost.load()
    for y in range(larch.size[1]):
        for x in range(larch.size[0]):
            if ffp[x, y] != fp[x, y] and ffp[x, y][3] > 0:
                out[x, y] = ffp[x, y]
else:  # fallback: lighten
    frost = Image.blend(larch, Image.new("RGBA", larch.size, (235, 245, 255, 255)), 0.35)
    frost.putalpha(larch.getchannel("A"))
buf = io.BytesIO()
frost.save(buf, "PNG")
ensure("assets/natures_spirit/textures/block/frosty_larch_leaves.png", buf.getvalue(), "frost mask from fir")

if "assets/farmersdelight/textures/block/tray_pie_leftover.png" not in files:
    log.append("WARN tray_pie_leftover still missing")

# ---------------------------------------------------------------- GUI nine-slice size repair
# Some packs (Ashen) ship 1.21.2+ style GUI sprites whose pixel size / nine-slice metadata differ from 1.21.1's. Vanilla
# 1.21.1 code draws these sprites at a FIXED size (e.g. slider handle 8x20, system toast 160x32), so a nine-slice with
# 20 px borders drawn 8 px wide (or a 64 px tall toast sprite drawn 32 px tall) renders as garbage. For every GUI
# sprite with nine_slice scaling, no animation, and a png size different from vanilla 1.21.1's same path, shrink the
# image to vanilla's size by keeping its corner/edge pixels (cropping the stretchable middle) and rewrite the mcmeta.
def shrink_axis(S, a, b):
    """New (a', b') border sizes with a' + b' <= S - 1: the game rejects nine-slices without a centre slice."""
    if a + b < S:
        return a, b
    if b < (S - 1) // 2:
        return S - 1 - b, b  # keep the (small) far border, shorten the near one
    return (S - 1) // 2, S - 1 - (S - 1) // 2


def borders(bd):
    if isinstance(bd, int):
        return bd, bd, bd, bd
    return bd["left"], bd["top"], bd["right"], bd["bottom"]


for mp in sorted(p for p in files if p.startswith("assets/minecraft/textures/gui/sprites/") and p.endswith(".png.mcmeta")):
    png = mp[:-7]
    if png not in files or png not in VAN_NAMES:
        continue
    try:
        meta_j = loads(files[mp])
    except Exception:
        continue
    sc = (meta_j.get("gui") or {}).get("scaling")
    if not sc or sc.get("type") != "nine_slice" or meta_j.get("animation"):
        continue
    vw, vh = png_size(VAN_JAR.read(png))
    w, h = png_size(files[png])
    if (w, h) == (vw, vh) or (sc["width"], sc["height"]) == (vw, vh):
        continue
    if vw > w or vh > h:
        continue  # only shrinking is handled; a larger vanilla size would need synthesised pixels
    l, t, r, b = borders(sc["border"])
    nl, nr = shrink_axis(vw, min(l, w), min(r, w))
    nt, nb = shrink_axis(vh, min(t, h), min(b, h))
    src = Image.open(io.BytesIO(files[png])).convert("RGBA")
    dst = Image.new("RGBA", (vw, vh))
    # 3x3 resample: borders copied 1:1, middle row/column stretched (nearest) to whatever room is left
    sx = [(0, nl), (nl, w - nr), (w - nr, w)]
    dx = [(0, nl), (nl, vw - nr), (vw - nr, vw)]
    sy = [(0, nt), (nt, h - nb), (h - nb, h)]
    dy = [(0, nt), (nt, vh - nb), (vh - nb, vh)]
    for i in range(3):
        for j in range(3):
            (a0, a1), (b0, b1), (c0, c1), (d0, d1) = sx[i], dx[i], sy[j], dy[j]
            if a1 <= a0 or b1 <= b0 or c1 <= c0 or d1 <= d0:
                continue
            piece = src.crop((a0, c0, a1, c1))
            if piece.size != (b1 - b0, d1 - d0):
                piece = piece.resize((b1 - b0, d1 - d0), Image.NEAREST)
            dst.paste(piece, (b0, d0))
    out = io.BytesIO()
    dst.save(out, "PNG")
    files[png] = out.getvalue()
    sc.update({"width": vw, "height": vh, "border": {"left": nl, "top": nt, "right": nr, "bottom": nb}})
    files[mp] = json.dumps(meta_j, indent=1).encode()
    log.append(f"gui nine-slice fix {png.split('sprites/')[1]}: {w}x{h} -> {vw}x{vh}, border L{nl} T{nt} R{nr} B{nb} (vanilla draws it at that size)")

# ================================================================ ASHENIFY (generated Ashen look for mod blocks)
# Mod BLOCK textures that no source pack themes are recoloured to match Ashen_16x. The transform was FITTED from
# 939 vanilla->Ashen block pairs (Ashen is hand-drawn, so this is a statistical match, not a pixel copy):
#   * luminance: Ashen is darker and flatter. Per-texture mean luma  L_mean' = 0.77*L_mean + 0.038 ; the pixel
#     deviations around the mean are scaled x0.90 (Ashen keeps ~89% of the within-texture contrast).
#   * saturation: x0.80 median (warm hues lose more: R-B spread fits 0.53x+0.02) -> chroma scaled by SAT (0.70 after HSV-level re-check; the lower luma raises HSV saturation), red-vs-blue
#     axis damped further by WARM_DAMP, which gives Ashen's muted grey-brown cast.
#   * palette: Ashen textures use ~8 distinct colours vs ~14 in vanilla -> each texture (whole strip) is median-cut
#     quantised to PALETTE_K colours after the colour transform.
#   * edges: Ashen's border/interior luma difference equals vanilla's (-0.017 both), so no extra edge rule is added.
# Alpha is copied untouched; animation strips keep their frames (palette shared across the strip) and .mcmeta.
# Tune: ASHEN_STRENGTH (0..1 blend with the original), ASHEN_INCLUDE/EXCLUDE, SAT/CONTRAST/PALETTE_K below.
import os
ASHEN_ON = True
ASHEN_STRENGTH = 1.0           # 0 = leave textures alone, 1 = full Ashen transform
ASHEN_INCLUDE: list[str] = []  # non-empty = ONLY these namespaces
ASHEN_VANILLA = True           # also recolour vanilla 1.21.1 block textures that no source pack provides
ASHEN_OURS = {"flavorbuffs", "brassterminal", "wildorchard", "nexus", "firebox", "alloygear", "supergear", "convergence", "craftingtree", "comforts", "shaderfixes", "combine"}  # drawn in Ashen's colours by us
ASHEN_EXCLUDE = ASHEN_OURS | {              # functional / data / tinted / library textures that must keep their exact pixels
    "minecraft", "ftbquests", "jei", "iris", "sodium", "embeddium", "rubidium", "oculus", "emi", "rei", "xaeros_minimap",
    "moonlight", "framedblocks", "sereneseasons", "delicate_dyes", "rustling_leaves", "backpacked", "icys-better-horses",
}
LUM_A, LUM_B, CONTRAST, SAT, WARM_DAMP, PALETTE_K = 0.77, 0.05, 0.90, 0.70, 0.85, 8  # re-tuned so mean HSV sat/val match Ashen (0.33/0.45)
MAX_SIDE = 64                  # skip anything wider than this (big/odd data sheets)
# Name filters. Each fragment is anchored so it hits what it is meant to (a layer, a tint mask, a fluid, a leaf/plant) and not
# real blocks that merely contain the letters: "sheetmetal" is not a texture sheet, "waterwheel" is not water,
# "glowing_pillar" is a visible block (only a "_glow" LAYER is skipped), and ore overlays ("ore_amber_overlay": the coloured
# ore blobs drawn over a stone, the thing you actually look at) ARE recoloured. Other overlays stay (tint/quoin masks).
SKIP_NAME = re.compile(r"(leaves|leaf|grass|foliage|vine|moss_carpet|_tint|tint_|ctm|connected|mask|emissive|lightmap|particle|border|frame_data|_mcm|atlas|"
                       r"(^|[_/])water($|_still|_flow|_overlay)|(^|[_/])(cold|hot|quickened)_water|water_plant|"
                       r"(^|[_/])glow($|_)|_glow($|_)|"
                       r"(^|[_/])sheet$|"
                       r"(^|[_/])(e|n|s|lit|on_e)$|_(e|n|s)$)", re.I)
OVERLAY = re.compile(r"(?<![a-z])overlay(?![a-z])")
ORE_NAME = re.compile(r"(^|[_/])ores?($|[_/])")


def skip_by_name(rel):
    """Name filter: SKIP_NAME, plus overlays unless they are ore overlays."""
    return bool(SKIP_NAME.search(rel)) or (bool(OVERLAY.search(rel)) and not ORE_NAME.search(rel))


ashen_log: dict[str, int] = {}
ashen_skip: dict[str, int] = {}


def _jars():
    import glob
    def walk(z, label):
        yield label, z
        for n in z.namelist():
            if n.endswith(".jar") and "META-INF/jarjar" in n:
                try:
                    yield from walk(zipfile.ZipFile(io.BytesIO(z.read(n))), f"{label}!{n}")
                except Exception:
                    pass
    for j in sorted(glob.glob(f"{MODS}/*.jar")):
        yield from walk(zipfile.ZipFile(j), os.path.basename(j))


def _tinted_textures(jars):
    """Texture ids used by any model face that has tintindex (biome/colour tinted -> grayscale masks, must not be recoloured)."""
    models = {}
    for _, z in jars:
        for n in z.namelist():
            m = re.match(r"assets/([^/]+)/models/(block|item)/(.+)\.json$", n)
            if m and f"{m[1]}:{m[2]}/{m[3]}" not in models:
                try:
                    models[f"{m[1]}:{m[2]}/{m[3]}"] = loads(z.read(n))
                except Exception:
                    pass
    for n in VAN_NAMES:
        m = re.match(r"assets/minecraft/models/(block|item)/(.+)\.json$", n)
        if m and f"minecraft:{m[1]}/{m[2]}" not in models:
            try:
                models[f"minecraft:{m[1]}/{m[2]}"] = loads(VAN_JAR.read(n))
            except Exception:
                pass
    tinted = set()
    for mid, md in models.items():
        texs, faces, cur, d = {}, [], md, 0
        while cur is not None and d < 12:
            for k, v in (cur.get("textures") or {}).items():
                texs.setdefault(k, v)
            for e in cur.get("elements") or []:
                for f in (e.get("faces") or {}).values():
                    if isinstance(f, dict) and "tintindex" in f and isinstance(f.get("texture"), str):
                        faces.append(f["texture"])
            par = cur.get("parent")
            cur = models.get(par if ":" in (par or "") else f"minecraft:{par}") if par else None
            d += 1
        for t in faces:
            for _ in range(8):
                if t.startswith("#"):
                    t = texs.get(t[1:], "")
                else:
                    break
            if t and not t.startswith("#"):
                tinted.add(t if ":" in t else f"minecraft:{t}")
    return tinted


def ashenify_png(data, mcm):
    im = Image.open(io.BytesIO(data))
    im.load()
    rgba = im.convert("RGBA")
    w, h = rgba.size
    if w % 16 or h % 16 or w > MAX_SIDE or (h > w and h % w) or (h < w):
        return None
    arr = np.asarray(rgba, dtype=np.float64) / 255.0
    rgb, al = arr[..., :3], arr[..., 3]
    op = al > 0.02
    if op.sum() < 16:
        return None
    frames = max(1, h // w) if h > w else 1
    out = rgb.copy()
    fh = h // frames
    for f in range(frames):  # luma mean is graded per frame so animated frames keep their relative changes
        sl = slice(f * fh, (f + 1) * fh)
        px, m = rgb[sl], op[sl]
        if m.sum() == 0:
            continue
        L = px @ np.array([.299, .587, .114])
        mean = L[m].mean()
        newL = (LUM_A * mean + LUM_B) + CONTRAST * (L - mean)
        c = px - L[..., None]
        c = c * SAT
        d = (c[..., 0] - c[..., 2]) * (1 - WARM_DAMP) / 2  # damp the red-vs-blue axis -> grey-brown cast
        c[..., 0] -= d
        c[..., 2] += d
        out[sl] = np.clip(newL[..., None] + c, 0, 1)
    # shared-palette quantisation over opaque pixels
    k = min(32, PALETTE_K * int(np.ceil(frames ** 0.5)))
    flat = (out[op] * 255 + 0.5).astype(np.uint8)
    if len(np.unique(flat, axis=0)) > k:
        side = int(np.ceil(np.sqrt(len(flat))))
        pad = np.zeros((side * side, 3), np.uint8)
        pad[:len(flat)] = flat
        q = Image.fromarray(pad.reshape(side, side, 3), "RGB").quantize(colors=k, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
        pal = np.array(q.getpalette()[:k * 3], np.uint8).reshape(-1, 3)
        idx = np.asarray(q).reshape(-1)[:len(flat)]
        out[op] = pal[idx] / 255.0
    final = rgb * (1 - ASHEN_STRENGTH) + out * ASHEN_STRENGTH
    res = np.zeros((h, w, 4), np.uint8)
    res[..., :3] = (np.clip(final, 0, 1) * 255 + 0.5).astype(np.uint8)
    res[~op, :3] = np.asarray(rgba)[..., :3][~op]  # near-transparent pixels keep their colour
    res[..., 3] = np.asarray(rgba)[..., 3]          # alpha exactly preserved
    o = io.BytesIO()
    Image.fromarray(res, "RGBA").save(o, "PNG", optimize=True)
    return o.getvalue()


if ASHEN_ON and ASHEN_STRENGTH > 0:
    import numpy as np
    _jl = list(_jars())
    # vanilla block textures are a source too: 1.21.1 has blocks Ashen never redrew (ASHEN_VANILLA), but only those NO
    # source pack provides (`_n in files` below) -- the Ashen art always wins where it exists.
    if ASHEN_VANILLA:
        _jl.append(("vanilla", VAN_JAR))
    _tint = _tinted_textures([j for j in _jl if j[0] != "vanilla"])
    _raw: dict[str, bytes] = {}      # what was recoloured, for the rules afterwards
    decisions: dict[str, str] = {}   # texture path -> "ok" | skip reason (dumped when ASHEN_DEBUG is set)
    for _label, _z in _jl:
        for _n in _z.namelist():
            _m = re.match(r"assets/([^/]+)/textures/(blocks?)/(.+)\.png$", _n)
            if not _m:
                continue
            _ns, _rel = _m[1], _m[3]
            if _ns in ASHEN_EXCLUDE and not (_ns == "minecraft" and ASHEN_VANILLA):
                continue
            if ASHEN_INCLUDE and _ns not in ASHEN_INCLUDE:
                continue
            if _n in files:  # already provided by a source pack (or an earlier jar / generated step)
                continue
            _tid = f"{_ns}:{_m[2]}/{_rel}"
            _why = None
            if skip_by_name(_rel):
                _why = "name"
            elif _tid in _tint or f"{_ns}:block/{_rel}" in _tint:
                _why = "tinted"
            _d = None
            if _why is None:
                try:
                    _d = ashenify_png(_z.read(_n), None)
                except Exception as _e:
                    _d = None
                if _d is None:
                    _why = "size/format"
            if _why:
                decisions[_n] = _why
                ashen_skip[_ns] = ashen_skip.get(_ns, 0) + 1
                continue
            decisions[_n] = "ok"
            files[_n], _raw[_n] = _d, _z.read(_n)
            if _n + ".mcmeta" in _z.namelist() and _n + ".mcmeta" not in files:
                files[_n + ".mcmeta"] = _z.read(_n + ".mcmeta")
            ashen_log[_ns] = ashen_log.get(_ns, 0) + 1
    # rock behind ores, copied shades, Create's copper, strong colours: convergence-src/tools/ashen_rules.py
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "convergence-src", "tools"))
    import ashen_rules
    _rules = ashen_rules.Rules(lambda n: VAN_JAR.read(n) if n in VAN_NAMES else None, files.get)
    _hosts = {}
    for _n, _b in _raw.items():
        _m = re.match(r"assets/([^/]+)/textures/blocks?/(.+)\.png$", _n)
        if _m[1] == "minecraft":
            continue
        _px, _h = _rules.finish(ashen_rules.load(_b), ashen_rules.load(files[_n]), _m[1], _m[2])
        files[_n] = ashen_rules.png(_px)
        if _h:
            _hosts[_n] = _h
    files[ashen_rules.HOSTS] = json.dumps({"onto": _hosts, "look": {}}, indent=0, sort_keys=True).encode()
    log.append(f"on Ashen's own rock: {len(_hosts)} textures")
    if os.environ.get("ASHEN_DEBUG"):
        json.dump(decisions, open(os.environ["ASHEN_DEBUG"], "w"))
    log.append(f"ashenify: {sum(ashen_log.values())} textures recoloured (strength {ASHEN_STRENGTH}), {sum(ashen_skip.values())} skipped (tinted/data/odd size)")

# Obsidian family match: Ashen paints vanilla obsidian blue (hue ~234), while every mod draws its obsidian purple (~264), so
# a Thaumaturge tile or Cataclysm brick next to plain obsidian looks like a different stone. Rotate the plain modded obsidian
# textures onto the hue and saturation of the bundle's own obsidian.png. Variants that are meant to differ keep their colour.
OBSIDIAN_KEEP = re.compile(r"(blue_|crying|weeping|glass|mossy|_on$|_e$|glow)", re.I)
if ASHEN_ON and "assets/minecraft/textures/block/obsidian.png" in files:
    import colorsys
    import numpy as np
    def _hsv_mean(b):
        a = np.asarray(Image.open(io.BytesIO(b)).convert("RGBA"), np.float64) / 255.0
        o = a[..., 3] > 0.1
        return a, o, colorsys.rgb_to_hsv(*a[..., :3][o].mean(0))
    _, _, (_th, _ts, _) = _hsv_mean(files["assets/minecraft/textures/block/obsidian.png"])
    _obs = 0
    for _n in [n for n in files if re.match(r"assets/(?!minecraft/)[^/]+/textures/(blocks?|item)/.*obsidian[^/]*\.png$", n)]:
        _stem = _n.rsplit("/", 1)[1][:-4]
        if OBSIDIAN_KEEP.search(_stem):
            continue
        a, o, (h, s_, v) = _hsv_mean(files[_n])
        if not (0.62 < h < 0.82):  # only purples; anything else was drawn on purpose
            continue
        rgb = a[..., :3]
        mx, mn = rgb.max(-1), rgb.min(-1)
        hsv = np.stack(np.vectorize(colorsys.rgb_to_hsv)(rgb[..., 0], rgb[..., 1], rgb[..., 2]), -1)
        hsv[..., 0] = (hsv[..., 0] + (_th - h)) % 1.0
        hsv[..., 1] = np.clip(hsv[..., 1] * (_ts / max(s_, 1e-3)), 0, 1)
        new = np.stack(np.vectorize(colorsys.hsv_to_rgb)(hsv[..., 0], hsv[..., 1], hsv[..., 2]), -1)
        res = np.asarray(Image.open(io.BytesIO(files[_n])).convert("RGBA")).copy()
        res[o, :3] = (np.clip(new[o], 0, 1) * 255 + 0.5).astype(np.uint8)
        _b = io.BytesIO(); Image.fromarray(res, "RGBA").save(_b, "PNG", optimize=True)
        files[_n] = _b.getvalue(); _obs += 1
    log.append(f"obsidian match: {_obs} modded obsidian textures moved to Ashen's obsidian hue")
    for _ns, _c in sorted(ashen_log.items(), key=lambda t: -t[1]):
        log.append(f"ashenify {_ns}: {_c} recoloured, {ashen_skip.get(_ns, 0)} skipped")
    log.append("ashenify excluded namespaces: " + ", ".join(sorted(ASHEN_EXCLUDE)))

# repair JSON with trailing junk from source packs
for p, data in list(files.items()):
    if p.endswith((".json", ".mcmeta")):
        txt = data.decode("utf-8-sig", errors="replace")
        try:
            json.loads(txt)
        except json.JSONDecodeError:
            try:
                obj, _ = json.JSONDecoder().raw_decode(txt.lstrip())
                files[p] = json.dumps(obj, indent=1).encode()
                log.append(f"repaired json {p}")
            except json.JSONDecodeError:
                log.append(f"WARN unparseable json {p}")

# Dead model overrides: Ashen's item models (netherite_sword, diamond_sword, soul_torch) carry custom_model_data overrides
# that point at models of mods we do not run (incendium:item/*), and the game logs "Unable to load model" for each one.
# Keep an override only if its model is in the bundle, the vanilla jar or a mod jar (nested jarjar jars included).
_known_models = {n for n in files if "/models/" in n} | {n for n in VAN_NAMES if "/models/" in n}
for _label, _z in _jars():
    _known_models.update(n for n in _z.namelist() if "/models/" in n and n.endswith(".json"))
_dead = 0
for p in [p for p in files if re.match(r"assets/[^/]+/models/.+\.json$", p)]:
    try:
        d = loads(files[p])
    except Exception:
        continue
    if not isinstance(d, dict) or not isinstance(d.get("overrides"), list):
        continue
    keep = []
    for o in d["overrides"]:
        m = o.get("model", "") if isinstance(o, dict) else ""
        ns, _, path = m.partition(":") if ":" in m else ("minecraft", "", m)
        if m and f"assets/{ns}/models/{path}.json" not in _known_models:
            log.append(f"dead override dropped {p}: {m}")
            _dead += 1
            continue
        keep.append(o)
    if len(keep) != len(d["overrides"]):
        if keep:
            d["overrides"] = keep
        else:
            del d["overrides"]
        files[p] = json.dumps(d, indent=1).encode()
log.append(f"dead model overrides: {_dead} dropped")

# ---------------------------------------------------------------- write
meta = {"pack": {"pack_format": FMT, "supported_formats": [34, 34],
                 "description": "Ashen bundle for dino magic 1.21.1 (+FA, compat, terrain slabs)"}}
with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED, compresslevel=6) as z:
    z.writestr("pack.mcmeta", json.dumps(meta, indent=2))
    with zipfile.ZipFile(f"{SRC}/Ashen_16x (1).zip") as a:
        if "pack.png" in a.namelist():
            z.writestr("pack.png", a.read("pack.png"))
    for p in sorted(files):
        z.writestr(p, files[p])
    z.writestr("bundle-contents.txt", "\n".join(PACKS + [""] + log) + "\n")
print("\n".join(log))
print(f"total files: {len(files)}")
