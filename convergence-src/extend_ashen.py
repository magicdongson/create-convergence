#!/usr/bin/env python3
"""Extend the Ashen bundle to the rest of the pack's mods, without needing the source packs.

usage: python extend_ashen.py            (run with the game closed; safe to re-run after adding mods)
       python extend_ashen.py --only REGEX   replaces only the added files whose path matches and keeps the others

build_ashen_bundle.py recolours mod *block* textures. This adds, for every installed mod:
  blocks    what the bundle skipped by size or name, most importantly connected-texture sheets, matched to their base
  items     Ashen's item grading, measured against vanilla (luma 0.80x+0.04, chroma x0.62)
  entities  mobs, block entities and armour (luma 0.89x+0.03, chroma x0.89)
  leaves    leaf blocks without a bushy model get one, in their own colours
  particles those with more colour than any of Ashen's come down to its limit, a whole animation by the same share
  weather   rain and snow with vanilla's density, in Ashen's colours (replaces the bundle's)
  folders   that mods invented for mobs, worn things, guns and food on the board (OTHER)
  menus     only screens drawn in vanilla's grey, remapped to the greys Ashen uses for vanilla menus
Blocks and items then go through the rules in tools/ashen_rules.py: Ashen's rock behind ores, one copper, fewer tones, limits.
Left alone: glow/emissive layers, biome-tinted masks, coloured GUI art, dyes, and anything a source pack provides.
Handcrafted's furniture goes through tools/furniture.py instead: each colour to Ashen's shades of the block it was painted from.
Files it adds are listed in ADDED inside the zip, so a re-run replaces them instead of stacking.
Ashen must sit ABOVE mod_resources in options.txt, or the mods' own textures cover all of this.
"""
import ast, collections, io, os, re, sys, zipfile
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from json import dumps, loads
from pack_paths import INST, MODS, need_vanilla
sys.path.insert(1, os.path.join(HERE, "tools"))
import ashen_rules, furniture, ie_style

PACK = os.environ.get("ASHEN_BUNDLE") or f"{INST}/minecraft/resourcepacks/Ashen Bundle (dino magic).zip"
ADDED = "convergence_added.txt"
VAN_JAR = zipfile.ZipFile(need_vanilla())
VAN_NAMES = VAN_JAR.namelist()

# reuse the block recolour from build_ashen_bundle.py (that file runs a whole build on import)
_want = {"_jars", "_tinted_textures", "ashenify_png", "LUM_A", "ASHEN_STRENGTH", "MAX_SIDE"}
for _n in ast.parse(open(f"{HERE}/../build_ashen_bundle.py", encoding="utf-8").read()).body:
    _t = _n.targets[0] if isinstance(_n, ast.Assign) else None
    _id = getattr(_n, "name", None) or (getattr(_t, "id", None) or (getattr(_t.elts[0], "id", None) if isinstance(_t, ast.Tuple) else None) if _t else None)
    if _id in _want:
        exec(compile(ast.Module([_n], []), "build_ashen_bundle.py", "exec"), globals())

EXCLUDE = {"minecraft", "convergence", "ftbquests", "delicate_dyes", "moonlight", "iris", "sodium", "ars_n_spells", "comforts",
           "flavorbuffs", "brassterminal", "wildorchard", "nexus", "firebox", "alloygear", "supergear", "craftingtree", "shaderfixes", "combine", "bossbags", "throwbackfit", "classes", "settlements"}  # drawn in Ashen's colours already: grading them again left them grey
# build_ashen_bundle.py adds these, but the mod's own version is the finished one
DROP = {"assets/brassterminal/textures/block/storage_link_port.png"}
# food keeps at least this much colour (85th percentile of max - min), unless the original has less; one texture per line
FOOD, FOOD_CHROMA = set(open(f"{HERE}/tools/food_textures.txt").read().split()), .22
SKIP = re.compile(r"(leaves|leaf|grass|foliage|vine|moss_carpet|tint|glow(?!shroom)|highlight|emissive|eyes|overlay|mask|lightmap|frame_data|_mcm|atlas|"
                  r"(^|[_/])water(?!_wheel)|water_(still|flow))", re.I)
AURORA = re.compile(r"betterend/textures/(models/armor/crystalite|entity/elytra_)")
# folders with names of their own -> how to treat them
OTHER = [(ie_style.MODELS, "machine"),
         (re.compile(r"assets/(undead_revamp2|protection_pixel|throwback)/textures/entities/"), "entity"),
         (re.compile(r"assets/(cgs/textures/(weapons|projectile)|ntgl/textures/weapons)/"), "entity"),
         (re.compile(r"assets/(backpacked|backpacked_shells|leans_extra_backpacks)/textures/backpack/"), "entity"),   # not backpackedwoc: dyes
         (re.compile(r"assets/cataclysm/textures/(armor|curiositem)/"), "entity"),
         (re.compile(r"assets/farmers_spell/textures/armor/"), "entity"),
         (re.compile(r"assets/thaumaturge/textures/tainted/"), "entity"),
         (re.compile(r"assets/ars_nouveau/textures/model/"), "entity"),
         (re.compile(r"assets/lootr/textures/(old_)?(chest|shulker)[a-z_]*\.png$"), "entity"),
         (re.compile(r"assets/windchimes/textures/[a-z]+_chime\.png$"), "entity"),
         (re.compile(r"assets/legendary_monsters/textures/(lava_eater|skeletosaurus|large_shulker_shell)\.png$"), "entity"),
         (re.compile(r"assets/kaleidoscope_\w+/textures/(chopping_board|stockpot|pressing_tub)/"), "food")]
GLOSS = {"betterend", "betternether"}    # *_s is always a gloss map here, also where its picture is called *_bricks or *_shelf_side
SHINES = re.compile(r"glow(?!shroom)|emissive|eyes|overlay|mask|_[ens]$", re.I)
W = np.array([.299, .587, .114])


def load(b):
    return np.asarray(Image.open(io.BytesIO(b)).convert("RGBA")).copy()


def png(a):
    o = io.BytesIO()
    Image.fromarray(a, "RGBA").save(o, "PNG", optimize=True)
    return o.getvalue()


def grade(a, k, b, chroma):
    rgb = a[..., :3] / 255.0
    L = (rgb @ W)[..., None]
    out = np.clip(k * L + b + (rgb - L) * chroma, 0, 1)
    r = a.copy()
    op = a[..., 3] > 5
    r[op, :3] = (out[op] * 255 + .5).astype(np.uint8)
    return r


def from_base(a, base, done):
    """Recolour a sheet with the colour map its base texture got."""
    if base.shape != done.shape:
        return None
    mp = {}
    for p, q in zip(base.reshape(-1, 4), done.reshape(-1, 4)):
        if p[3] > 5:
            mp.setdefault(tuple(int(x) for x in p[:3]), tuple(int(x) for x in q[:3]))
    if not mp:
        return None
    keys = np.array(list(mp), float)
    vals = np.array(list(mp.values()), float)
    r = a.copy()
    op = a[..., 3] > 5
    cols, inv = np.unique(a[op][:, :3], axis=0, return_inverse=True)
    d = ((cols[:, None, :].astype(float) - keys[None]) ** 2).sum(-1)
    near = d.argmin(1)
    new = vals[near] + (cols - keys[near]) * .7   # unseen colours keep their offset from the nearest known one
    r[op, :3] = np.clip(new, 0, 255).astype(np.uint8)[inv.reshape(-1)]
    return r


# vanilla menu grey -> Ashen's own menu greys, spaced so slots, bevels and arrows stay readable
GREYS = {0: (0, 0, 0), 55: (60, 64, 58), 85: (79, 84, 76), 139: (93, 97, 89), 198: (135, 134, 131), 255: (181, 177, 172)}
LUT = np.stack([np.interp(np.arange(256), list(GREYS), [v[i] for v in GREYS.values()]) for i in range(3)], 1).astype(np.uint8)


GREY_MENUS = re.compile(r"betterend/textures/gui/(jei_infusion|rei_infusion|smelter_gui)|backpacked/textures/gui/customise_backpack")   # nearly vanilla's grey


def menu(a, sure=False):
    op = a[..., 3] > 200
    if op.sum() < 64:
        return None
    grey = np.ptp(a[..., :3].astype(int), axis=-1) < 6
    v = a[..., 0]
    if not sure and (((v == 198) & grey & op).sum() < .08 * op.sum() or (np.isin(v, (198, 139, 55, 255, 85)) & grey & op).sum() < .5 * op.sum()):
        return None
    r = a.copy()
    m = grey & (a[..., 3] > 5) & (v > 0)
    r[m, :3] = LUT[v[m]]
    return r


# leaf blocks Ashen has no bushy model for -> (bushy texture whose shape to borrow, model parent)
BUSHY_SHAPE = {"larch": ("natures_spirit:block/larch_bushy", "minecraft:block/spruce_fixed"),
               "azalea": ("minecraft:block/azalea_bushy", "minecraft:block/default_fixed"),
               "": ("minecraft:block/oak_bushy", "minecraft:block/default_fixed")}


def bushy(leaf, shape):
    """The shape and shading of an Ashen bushy texture in the colours of a leaf texture."""
    lum = lambda px: px[:, :3] @ W
    src = leaf[leaf[..., 3] > 128]
    src = src[np.argsort(lum(src), kind="stable")]
    r, op = shape.copy(), shape[..., 3] > 5
    px = shape[op]
    order = np.argsort(lum(px) + np.random.default_rng(7).random(len(px)) * 6, kind="stable")   # mix equal shades
    col = np.empty((len(px), 3), np.uint8)
    col[order] = src[(np.arange(len(px)) * len(src) // len(px)), :3]
    r[op, :3] = col
    return r


def bushy_leaves(src, have, jars):
    out = {}
    tex = lambda t: "assets/{}/textures/{}.png".format(*t.split(":"))
    for _, z in jars:
        zn = set(z.namelist())
        for n in sorted(zn):
            m = re.match(r"assets/([^/]+)/models/block/([^/]*leaves[^/]*)\.json$", n)
            if not m or n in have or f"assets/{m[1]}/blockstates/{m[2]}.json" not in zn:
                continue
            d = loads(z.read(n))
            t = (d.get("textures") or {}).get("all")
            if d.get("parent") not in ("minecraft:block/leaves", "minecraft:block/cube_all") or not t or tex(t) not in zn | have:
                continue
            shape, parent = next(v for k, v in BUSHY_SHAPE.items() if k in m[2])
            leaf = load(src.read(tex(t)) if tex(t) in have else z.read(tex(t)))
            name = f"{m[1]}:block/{m[2]}_bushy"
            out[tex(name)] = png(bushy(leaf, load(src.read(tex(shape)))))
            out[n] = dumps({"parent": parent, "render_type": "minecraft:cutout_mipped", "textures": {"bushy": name}}).encode()
            mid = f"{m[1]}:block/{m[2]}"
            out[f"assets/{m[1]}/blockstates/{m[2]}.json"] = dumps({"variants": {"": [
                {"model": mid}, {"model": mid, "y": 90}, {"model": mid, "x": 90}, {"model": mid, "x": 90, "y": 90}]}}).encode()
    return out


def weather():
    """Ashen's rain has a quarter of vanilla's opacity and its snow a quarter of the flakes: all but invisible once
    Create Atmospherics and the shader fade them further. Vanilla's shapes, in Ashen's colours."""
    out = {}
    for name, colour in (("rain", (110, 156, 212)), ("snow", (225, 235, 239))):
        n = f"assets/minecraft/textures/environment/{name}.png"
        a = load(VAN_JAR.read(n))
        op = a[..., 3] > 0
        L = a[op][:, :3] @ W
        shade = np.clip(L / L.mean(), .75, 1.25)[:, None]
        a[op, :3] = np.clip(np.array(colour) * shade, 0, 255).astype(np.uint8)
        out[n] = png(a)
    return out


def main():
    src = zipfile.ZipFile(PACK)
    old = set(src.read(ADDED).decode().split("\n")) if ADDED in src.namelist() else set()
    names = [n for n in src.namelist() if n not in old and n != ADDED and n not in DROP]
    have = set(names)
    jars = list(_jars())
    tint = _tinted_textures(jars)
    new, stat = {}, collections.Counter()
    van = set(VAN_NAMES)
    rules = ashen_rules.Rules(lambda n: VAN_JAR.read(n) if n in van else None, lambda n: src.read(n) if n in have else None)
    hosts, look = loads(src.read(ashen_rules.HOSTS))["onto"] if ashen_rules.HOSTS in have else {}, {}
    names = [n for n in names if n != ashen_rules.HOSTS]
    home = furniture.Furniture(lambda n: VAN_JAR.read(n) if n in van else None, lambda n: src.read(n) if n in have else None)
    for _, z in jars:
        zn = set(z.namelist())
        for n in sorted(zn):
            if furniture.WANT.match(n):
                r = home.restyle(n, load(z.read(n)), grade)
                new[n] = r if isinstance(r, bytes) else png(r)
                stat["furniture", "in Ashen's shades"] += 1
                continue
            m = re.match(r"assets/([^/]+)/textures/(blocks?|items?|entity|models/armor|gui)/(.+)\.png$", n)
            other = None if m else next((k for rx, k in OTHER if rx.match(n)), None)
            if other:
                m = re.match(r"assets/([^/]+)/textures/()(.+)\.png$", n)
            thing = m and (f"{m[2]}/{m[3]}" if m[2] else m[3])
            industry = bool(m) and m[1] == "immersiveengineering" and ie_style.wants(thing) and not re.search(r"_[ens]$", m[3])
            if not m or (n in have and not industry) or n in new or m[1] in EXCLUDE:
                continue
            ns, kind, rel = m.groups()
            kind = other or kind
            tail = re.search(r"_[ens]$", rel)
            if industry and (ie_style.MASKED.search(rel) or f"{ns}:{kind}/{rel}" not in tint):   # Create's materials instead of a plain grading
                r = ie_style.restyle(load(z.read(n)), thing)
                if r is not None:
                    new[n] = png(r)
                    if n + ".mcmeta" in zn:
                        new[n + ".mcmeta"] = z.read(n + ".mcmeta")
                    stat[kind, "in Create's materials"] += 1
                    continue
            if kind != "gui" and (SKIP.search(rel) or f"{ns}:{kind}/{rel}" in tint or (tail and (n[:-6] + ".png" in zn or tail[0] == "_s" and ns in GLOSS))):
                if ashen_rules.NEON.match(ns) and kind in ("block", "item") and not SHINES.search(rel) and f"{ns}:{kind}/{rel}" not in tint:
                    a = load(z.read(n))
                    r = ashen_rules.calm(a, kind)     # leaves and vines keep their own look, but not louder than Ashen's
                    if kind == "block" and rel.endswith("_side") and rules.host(a):      # earth under grass
                        r, hosts[n] = rules.finish(a, a, ns, rel)
                    if r is not a:
                        new[n] = png(r)
                        if n + ".mcmeta" in zn:
                            new[n + ".mcmeta"] = z.read(n + ".mcmeta")
                        stat[kind, "calmed"] += 1
                        continue
                stat[kind, "left alone"] += 1
                continue
            try:
                raw = z.read(n)
                a, r = load(raw), None
                if kind == "gui":
                    r = menu(a, bool(GREY_MENUS.search(n)))
                elif kind.startswith("block"):
                    base = re.sub(r"(_connected|_ctm)(?=(_\w+)?\.png$)", "", n)
                    if base != n and base in zn:
                        d = src.read(base) if base in have else new.get(base) or ashenify_png(z.read(base), None)
                        r = from_base(a, load(z.read(base)), load(d)) if d else None
                    if r is None:
                        q = ashenify_png(raw, None)
                        r, h = rules.finish(a, load(q) if q else grade(a, .77, .05, .62), ns, rel)
                        if h:
                            hosts[n] = h
                elif kind.startswith("item") or kind == "food":
                    keep = .62
                    if n in FOOD or kind == "food":
                        rgb = a[a[..., 3] > 100][:, :3].astype(int)
                        full = np.percentile(rgb.max(1) - rgb.min(1), 85) / 255 if len(rgb) else 0
                        keep = float(np.clip(FOOD_CHROMA / max(full * .8, .01), .62, 1))  # .8: the luma step takes some too
                    r = grade(a, .80, .04, keep)
                    rules.copper(a, r, rel)
                    r = ashen_rules.item(r, rel)
                    if ashen_rules.NEON.match(ns):
                        r = ashen_rules.calm(r, "item")
                else:
                    r = grade(a, .89, .03, .89)
                    rules.copper(a, r, rel)
                    if AURORA.search(n):               # as muted on the body as in the hand
                        r = ashen_rules.calm(grade(a, .84, .04, .55), "item")
                    if ns == "undead_revamp2" and kind == "entity":
                        r = ashen_rules.calm(r, "entity")
            except Exception as e:
                print("  could not read", n, type(e).__name__)
                continue
            if r is None:
                stat[kind, "left alone"] += 1
                continue
            new[n] = png(r)
            if n + ".mcmeta" in zn:      # metadata is only looked up in the same pack or above
                new[n + ".mcmeta"] = z.read(n + ".mcmeta")
            stat[kind, "recoloured"] += 1
    for _, z in jars:
        zn, sets = set(z.namelist()), {}
        for n in sorted(zn):
            m = re.match(r"assets/([^/]+)/textures/particles?/.+\.png$", n)
            if m and n not in have and n not in new and m[1] not in EXCLUDE:
                sets.setdefault((m[1], re.sub(r"[_/]?\d+\.png$", "", n)), []).append(n)
        for (ns, _), group in sets.items():
            try:
                r = ashen_rules.particles({n: load(z.read(n)) for n in group}, "entity" if ns == "undead_revamp2" else "particle")   # that mod's mobs have the lower limit too
            except Exception as e:
                print("  could not read", group[0], type(e).__name__)
                continue
            for n, a in r.items():
                new[n] = png(a)
                if n + ".mcmeta" in zn:
                    new[n + ".mcmeta"] = z.read(n + ".mcmeta")
            stat["particle", "calmed" if r else "left alone"] += len(group)
    b = bushy_leaves(src, have, jars)
    new.update(b)
    print("bushy leaves:", ", ".join(sorted(n.split("/")[-1][:-10] for n in b if n.endswith("_bushy.png"))))
    new.update(weather())
    if "--only" in sys.argv:  # what is not named stays exactly as it is in the zip
        want = re.compile(sys.argv[sys.argv.index("--only") + 1])
        pick = lambda n: want.search(n[:-7] if n.endswith(".mcmeta") else n)
        kept = {n: src.read(n) for n in old if n and n in src.namelist() and not pick(n)}
        new = kept | {n: d for n, d in new.items() if pick(n)}
    # barrels, shelves and crafting tables of the End and Nether woods: Ashen's drawing in the colours of that wood
    served = lambda n: new[n] if n in new else src.read(n) if n in have else None
    mods = {n for _, z in jars for n in z.namelist() if re.match(r"assets/better(end|nether)/textures/block/", n)}
    for n in sorted(mods):
        m = re.match(r"(assets/\w+/textures/block/\w+?)_(" + "|".join(sorted(ashen_rules.FURNITURE, key=len, reverse=True)) + r")\.png$", n)
        planks, own = m and (served(m[1] + "_planks.png") or served(re.sub(r"better(end|nether)", "minecraft", m[1]) + "_planks.png")), m and f"assets/minecraft/textures/block/{m[2]}.png"
        if planks and own in have:
            new[n] = png(rules.wood(load(src.read(own)), load(planks)))
            look[n] = own
            stat["block", "Ashen's furniture"] += 1
    names = [n for n in names if n not in new]
    hosts = {"onto": {n: h for n, h in hosts.items() if n in new or n in have}, "look": look}
    tmp = PACK + ".tmp"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as o:
        for n in names:
            o.writestr(src.getinfo(n), src.read(n), compress_type=src.getinfo(n).compress_type)
        for n in sorted(new):
            i = zipfile.ZipInfo(n, (2025, 1, 1, 0, 0, 0))
            o.writestr(i, new[n], compress_type=zipfile.ZIP_DEFLATED)
        o.writestr(zipfile.ZipInfo(ashen_rules.HOSTS, (2025, 1, 1, 0, 0, 0)), dumps(hosts, indent=0, sort_keys=True))
        o.writestr(zipfile.ZipInfo(ADDED, (2025, 1, 1, 0, 0, 0)), "\n".join(sorted(new)))
    src.close()
    os.replace(tmp, PACK)
    for k in sorted(stat):
        print(f"{k[0]:13} {k[1]:11} {stat[k]}")


if __name__ == "__main__":
    main()
