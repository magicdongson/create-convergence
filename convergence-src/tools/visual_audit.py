#!/usr/bin/env python3
"""How well does every mod's art fit Ashen? Reads the mods and the built packs, changes nothing.

usage (from convergence-src, with PRISM_DATA and PACK_MODS set):
  python tools/visual_audit.py reference              Ashen's own numbers: palette, tones, contrast, light, ore backgrounds
  python tools/visual_audit.py audit OUT.tsv          one line per flagged texture or block, and a summary per mod on screen
  python tools/visual_audit.py check FILE.png ...     tests new art (block or item, by its folder) against Ashen's limits
  python tools/visual_audit.py sss                    subsurface scattering: which blocks have an id in the shader, which lack one
  python tools/visual_audit.py sheet REGEX OUT.png    contact sheet: mod's own | as served | Ashen's stone. NEVER commit it: it shows other authors' art

What a texture is compared with is Ashen's hand drawn vanilla set. "Served" means what the game loads:
vanilla < mods < Ashen Bundle < Convergence Fixes.
"""
import collections, glob, io, json, os, re, sys, zipfile
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.dirname(HERE))
from pack_paths import INST, MODS, need_vanilla

LIVE = os.environ.get("AUDIT_PACKS") or os.path.dirname(MODS)   # the packs lie next to the mods folder; AUDIT_PACKS: another folder that holds resourcepacks and shaderpacks
PACK = f"{LIVE}/resourcepacks/Ashen Bundle (dino magic).zip"
FIXES = f"{LIVE}/resourcepacks/Convergence Fixes"
SHADER = f"{LIVE}/shaderpacks/Eclipse Convergence.zip"
OURS = {"convergence", "flavorbuffs", "brassterminal", "wildorchard", "nexus", "firebox", "alloygear", "supergear", "blockxp",
        "craftingtree", "questitems", "titlescreen", "worldrules", "packview", "shaderfixes", "tetheredcam", "thinoutline", "steadyconnection", "pairdoors", "nexustest", "mealtime", "handfit", "kitchenhands", "wrenchmore", "tomes"}
WANT = re.compile(r"assets/[^/]+/(textures/.+\.png|models/.+\.json|blockstates/.+\.json)$")
W = np.array([.299, .587, .114])
# vanilla blocks a mod is likely to have copied as the background of its own block
HOSTS = ("stone deepslate deepslate_top netherrack end_stone cobblestone cobbled_deepslate andesite diorite granite tuff calcite basalt_side "
         "basalt_top smooth_basalt blackstone blackstone_top sandstone sandstone_top sandstone_bottom red_sandstone red_sandstone_top stone_bricks mossy_stone_bricks "
         "deepslate_bricks deepslate_tiles polished_deepslate polished_andesite polished_diorite polished_granite polished_blackstone smooth_stone "
         "nether_bricks red_nether_bricks end_stone_bricks bricks dirt coarse_dirt rooted_dirt gravel sand red_sand clay mud packed_mud terracotta obsidian "
         "oak_planks spruce_planks birch_planks jungle_planks acacia_planks dark_oak_planks mangrove_planks cherry_planks bamboo_planks crimson_planks "
         "warped_planks iron_block gold_block copper_block netherite_block diamond_block emerald_block lapis_block amethyst_block quartz_block_side "
         "quartz_block_top snow ice packed_ice blue_ice moss_block soul_sand soul_soil magma glowstone hay_block_side hay_block_top "
         "oak_log spruce_log birch_log jungle_log acacia_log dark_oak_log oak_log_top prismarine purpur_block bookshelf barrel_side barrel_top "
         "furnace_side furnace_top furnace_front crafting_table_top crafting_table_side cauldron_side bedrock dripstone_block").split()


def jars():
    def walk(z, label):
        yield label, z
        for n in z.namelist():
            if n.endswith(".jar") and "META-INF/jarjar" in n:
                yield from walk(zipfile.ZipFile(io.BytesIO(z.read(n))), label)
    for j in sorted(glob.glob(f"{glob.escape(MODS)}/*.jar")):
        yield from walk(zipfile.ZipFile(j), os.path.basename(j))


class Packs:
    """Every layer as {path: bytes}."""
    def __init__(self, data=False):
        v = zipfile.ZipFile(need_vanilla())
        self.van = {n: v.read(n) for n in v.namelist() if WANT.match(n)}
        self.mods, self.jar, self.data, self.ids, self.lang = {}, {}, [], {"minecraft"}, set()
        for label, z in jars():
            for n in z.namelist():
                if WANT.match(n):
                    self.mods[n], self.jar[n] = z.read(n), label
                elif n.endswith("neoforge.mods.toml"):
                    self.ids |= set(re.findall(r'^\s*modId\s*=\s*"([^"]+)"', z.read(n).decode("utf-8", "replace").split("[[dependencies")[0], re.M))
                elif data and n.endswith("/lang/en_us.json"):
                    try: self.lang |= set(json.loads(z.read(n).decode("utf-8-sig"), strict=False))
                    except ValueError: pass
                elif data and n.endswith(".json") and re.match(r"data/[^/]+/(worldgen|recipe|neoforge/biome_modifier|loot_table/blocks|tags/block)/", n):
                    self.data.append((n, z.read(n)))
        a = zipfile.ZipFile(PACK)
        self.ashen = {n: a.read(n) for n in a.namelist() if WANT.match(n)}
        self.added = set(a.read("convergence_added.txt").decode().split("\n"))
        self.fixes = {}
        for d, _, files in os.walk(FIXES):
            for f in files:
                p = os.path.relpath(os.path.join(d, f), FIXES).replace("\\", "/")
                if WANT.match(p):
                    path = os.path.abspath(os.path.join(d, f))
                    self.fixes[p] = open("\\\\?\\" + path if os.name == "nt" else path, "rb").read()   # a worktree's paths are longer than Windows likes

    def get(self, n):
        for layer in (self.fixes, self.ashen, self.mods, self.van):
            if n in layer:
                return layer[n]


def img(b):
    return np.asarray(Image.open(io.BytesIO(b)).convert("RGBA"))


def tex(name, kind="block"):
    return f"assets/minecraft/textures/{kind}/{name}.png"


def lab(rgb):
    """Oklab of 0..255 RGB; a distance of 0.02 is just visible, 0.05 plain, 0.10 another colour."""
    c = np.asarray(rgb, float) / 255
    c = np.where(c <= .04045, c / 12.92, ((c + .055) / 1.055) ** 2.4)
    m = np.cbrt(c @ np.array([[.4122214708, .2119034982, .0883024619], [.5363325363, .6806995451, .2817188376], [.0514459929, .1073969566, .6299787005]]))
    return m @ np.array([[.2104542553, 1.9779984951, .0259040371], [.7936177850, -2.4285922050, .7827717662], [-.0040720468, .4505937099, -.8086757660]])


def opaque(a):
    return a[a[..., 3] > 127][:, :3]


def first(a):
    """First frame of an animation strip."""
    return a[:a.shape[1]] if a.shape[0] > a.shape[1] and a.shape[0] % a.shape[1] == 0 else a


def stats(a):
    px = opaque(first(a))
    if len(px) < 16:
        return None
    c = px / 255
    l = c @ W
    al = a[..., 3]
    return dict(tones=len(np.unique(px.astype(np.int32) @ [65536, 256, 1])), light=l.mean(), contrast=np.percentile(l, 95) - np.percentile(l, 5),
                colour=(c.max(1) - c.min(1)).mean(), soft=float(((al > 5) & (al < 250)).mean()))


class Ashen:
    """Ashen's hand drawn set, measured."""
    def __init__(self, p):
        self.p, count = p, collections.Counter()
        self.rows = {"block": [], "item": []}
        for n, b in p.ashen.items():
            m = re.match(r"assets/minecraft/textures/(block|item)/([^/]+)\.png$", n)
            if not m or n in p.added:
                continue
            a = img(b)
            if a.shape[1] != 16:
                continue
            count.update(set(map(tuple, opaque(a).tolist())))
            s = stats(a)
            if s and n in p.van:
                self.rows[m[1]].append(s)
        self.master = np.array(sorted(c for c, k in count.items() if k >= 10))     # colours Ashen uses again and again
        self.count, m = count, lab(self.master).astype(np.float32)
        g = np.arange(64) * 4 + 1.5
        cube = lab(np.stack(np.meshgrid(g, g, g, indexing="ij"), -1).reshape(-1, 3)).astype(np.float32)
        near = [np.sqrt(np.maximum((q * q).sum(1)[:, None] + (m * m).sum(1)[None] - 2 * q @ m.T, 0).min(1)) for q in np.array_split(cube, 32)]
        self.table = np.concatenate(near).reshape(64, 64, 64)
        self.limit = {k: {s: np.percentile([r[s] for r in v], [2.5, 50, 97.5]) for s in v[0]} for k, v in self.rows.items()}

    def far(self, a):
        """Mean distance of a texture's pixels from the nearest master colour (table of 64 steps per channel)."""
        px = opaque(first(a)) >> 2
        return float(self.table[px[:, 0], px[:, 1], px[:, 2]].mean()) if len(px) else 0.

    def judge(self, a, kind):
        """What is outside the range in which 95% of Ashen's own textures lie."""
        s = stats(a)
        if not s:
            return s, []
        lim, out = self.limit[kind], []
        if s["colour"] > lim["colour"][2]: out.append("too colourful")
        if s["light"] > lim["light"][2]: out.append("too bright")
        if s["light"] < lim["light"][0]: out.append("too dark")
        if s["contrast"] > lim["contrast"][2]: out.append("too much contrast")
        if s["tones"] > 1.5 * lim["tones"][2]: out.append("too many tones")
        return s, out


def full(i):
    return i if ":" in i else "minecraft:" + i


def path(i, kind, ext):
    ns, p = full(i).split(":", 1)
    return f"assets/{ns}/{kind}/{p}{ext}"


class Models:
    def __init__(self, p):
        self.p, self.memo = p, {}

    def load(self, i):
        i = full(i)
        if i not in self.memo:
            b = self.p.get(path(i, "models", ".json"))
            try:
                self.memo[i] = json.loads(b.decode("utf-8-sig")) if b else None
            except ValueError:
                self.memo[i] = None
        return self.memo[i]

    def resolve(self, i):
        """(textures, elements, missing parent) of a model."""
        t, el, d = {}, None, self.load(i)
        if d is None:
            return {}, None, i
        for _ in range(16):
            for k, v in (d.get("textures") or {}).items():
                if isinstance(v, str): t.setdefault(k, v)
            for part in (d.get("children") or {}).values() if isinstance(d.get("children"), dict) else ():
                if isinstance(part, dict):
                    for k, v in (part.get("textures") or {}).items():
                        if isinstance(v, str): t.setdefault("child_" + k, v)
                    if isinstance(part.get("parent"), str) and part["parent"] != i:
                        for k, v in self.resolve(part["parent"])[0].items(): t.setdefault("child_" + k, v)
            el = el or d.get("elements")
            q = d.get("parent")
            if not isinstance(q, str) or "builtin/" in q:
                break
            n = self.load(q)
            if n is None:
                return self.flat(t), el, None if q.split(":")[0] in ("neoforge", "forge") else full(q)
            d = n
        return self.flat(t), el, None

    @staticmethod
    def flat(t):
        for _ in range(8):
            t = {k: t.get(v[1:], v) if v.startswith("#") else v for k, v in t.items()}
        return t


def state_models(d):
    """Model ids a blockstate file names."""
    out = []
    def walk(x):
        if isinstance(x, dict):
            if isinstance(x.get("model"), str): out.append(x["model"])
            for v in x.values(): walk(v)
        elif isinstance(x, list):
            for v in x: walk(v)
    walk(d)
    return list(dict.fromkeys(out))


def density(t, el, size):
    """Pixels per block of the model's largest face (16 is right)."""
    best = (0, None)
    for e in el or ():
        f, to = e.get("from"), e.get("to")
        for side, q in (e.get("faces") or {}).items():
            uv, name = q.get("uv"), q.get("texture", "")
            name = t.get(name.lstrip("#"), name)
            if not uv or name not in size or not f or not to:
                continue
            ax = {"up": (0, 2), "down": (0, 2), "north": (0, 1), "south": (0, 1), "east": (2, 1), "west": (2, 1)}.get(side)
            if not ax: continue
            w, h = abs(to[ax[0]] - f[ax[0]]), abs(to[ax[1]] - f[ax[1]])
            if q.get("rotation", 0) % 180: w, h = h, w
            if w * h > best[0] and w and h:
                tw, th = size[name]
                best = (w * h, np.sqrt(max(abs(uv[2] - uv[0]) * tw * abs(uv[3] - uv[1]) * th, 0) / (w * h)))
    return best[1]


def copied(p, a, hosts):
    """The vanilla block this texture was painted on: (name, share of equal pixels), or None."""
    a = first(a)
    if a.shape != (16, 16, 4):
        return None
    k = (a[..., 0].astype(np.uint32) << 16 | a[..., 1].astype(np.uint32) << 8 | a[..., 2]) * (a[..., 3] > 127)
    eq = (hosts[1] == k[None]).reshape(len(hosts[0]), -1)
    s = eq.mean(1)
    i = int(s.argmax())
    if s[i] < .25 or len(np.unique(k.reshape(-1)[eq[i]])) < 3:
        return None
    return hosts[0][i], float(s[i]), eq[i].reshape(16, 16)


def host_table(p):
    names, keys = [], []
    for h in HOSTS:
        b = p.van.get(tex(h))
        if b is None: continue
        a = first(img(b))
        if a.shape[:2] != (16, 16): continue
        names.append(h)
        keys.append(a[..., 0].astype(np.uint32) << 16 | a[..., 1].astype(np.uint32) << 8 | a[..., 2])
    return names, np.array(keys)


def origin(p, n):
    if n in p.fixes: return "own pixels"
    ns = n.split("/")[1]
    if ns in OURS: return "own pixels"
    if n not in p.ashen: return "untouched"
    if n in p.added: return "recoloured"
    if n not in p.mods: return "hand made"
    a, b = img(p.ashen[n]), img(p.mods[n])
    if a.shape != b.shape: return "hand made"
    if (a == b).all(): return "untouched"
    if not (a[..., 3] == b[..., 3]).all(): return "hand made"
    op = b[..., 3] > 5                              # a recolour turns every old shade into the same new one, give or take
    old = b[op][:, :3].astype(int) @ [65536, 256, 1]
    new = lab(a[op][:, :3])
    u, inv, c = np.unique(old, return_inverse=True, return_counts=True)
    mean = np.stack([np.bincount(inv, new[:, i]) / c for i in range(3)], 1)
    return "recoloured" if np.sqrt(((new - mean[inv]) ** 2).sum(1)).mean() < .02 else "hand made"


def seen(p):
    """How often a player meets a block or item: worldgen, recipes and quests, on a rough scale of 0 to about 12."""
    world, uses = set(), collections.Counter()
    ident = re.compile(rb'"([a-z0-9_.-]+:[a-z0-9_./-]+)"')
    for n, b in p.data:
        ids = {x.decode() for x in ident.findall(b)}
        if "/worldgen/" in n: world |= ids
        elif "/recipe/" in n: uses.update(ids)
    q = collections.Counter()
    for f in glob.glob(f"{glob.escape(INST)}/minecraft/config/ftbquests/quests/chapters/*.snbt"):
        q.update(set(re.findall(r'"([a-z0-9_.-]+:[a-z0-9_./-]+)"', open(f, encoding="utf-8").read())))
    return lambda i: (5 if i in world else 0) + min(4, np.log2(1 + uses[i])) + (2 if q[i] else 0)


def registered():
    return set(open(os.path.join(os.path.dirname(HERE), "registered_items.txt"), encoding="utf-8").read().split())


# sprites their mods put together while loading (atlases/blocks.json of ars_n_spells, create_thaumaturgy, framedblocks)
RUNTIME = re.compile(r"iron_glyph_icon/|cluster_tin_zinc$|stonecutter_saw_still$")
LEFTOVER = {"ars_nouveau:source_gem"}     # block files of a thing that is only an item
PLAIN = re.compile(r"(leaves|leaf|grass|vine|foliage|glow|emissive|eyes|mask|overlay|lightmap|water|tint|dye)", re.I)     # stay as they are on purpose


def tinted(mod):
    """Textures the game colours itself (biome, dye): grey masks, not art."""
    out = set()
    for n in mod.p.mods:
        m = re.match(r"assets/([^/]+)/models/(.+)\.json$", n)
        if not m or b"tintindex" not in mod.p.mods[n]: continue
        t, el, _ = mod.resolve(f"{m[1]}:{m[2]}")
        for e in el or ():
            for q in (e.get("faces") or {}).values():
                if "tintindex" in q: out.add(full(t.get(q.get("texture", "").lstrip("#"), "")))
    return out


def audit(out):
    p = Packs(data=True)
    ash, mod, hosts, vis = Ashen(p), Models(p), host_table(p), seen(p)
    ash_tab = {h: first(img(p.ashen[tex(h)])) for h in hosts[0] if tex(h) in p.ashen}
    items = registered()
    known = p.ids | {i.split(":")[0] for i in items}      # some mods register under another name than their id
    spaces = {n.split("/")[1] for n in p.mods if n.split("/")[1] in known}
    tint = tinted(mod)
    use, rows, per = collections.defaultdict(set), [], collections.defaultdict(collections.Counter)
    thick, blocks = {}, {n for n in p.mods if "/blockstates/" in n}
    size = {}
    def sized(t):
        if t not in size:
            b = p.get(path(t, "textures", ".png"))
            if b:
                w, h = Image.open(io.BytesIO(b)).size
                size[t] = (w, w if h > w and h % w == 0 else h)
        return t in size
    jobs = [("block", re.sub(r"assets/([^/]+)/blockstates/(.+)\.json", r"\1:\2", n), n) for n in sorted(blocks)]
    jobs += [("item", i, None) for i in sorted(items) if not i.startswith("minecraft:")]
    for kind, i, n in jobs:
        ns = i.split(":")[0]
        if ns not in spaces or n and i in LEFTOVER: continue
        real = i in items or ns in p.ids and "block." + i.replace(":", ".").replace("/", ".") in p.lang   # many jars ship files of blocks they no longer have
        try:
            ms = state_models(json.loads(p.get(n).decode("utf-8-sig"))) if n else [i.replace(":", ":item/", 1)]
        except ValueError:
            rows.append((ns, i, "", "broken blockstate", 0, vis(i))); continue
        for m in ms:
            t, el, missing = mod.resolve(m)
            if missing and full(missing).split(":")[0] in spaces and not el:
                if real:
                    rows.append((ns, i, full(missing), "missing model", 0, vis(i)))
                continue
            if not n and not el and sized(full(t.get("layer0", "#"))) and size[full(t["layer0"])][0] != 16:
                rows.append((ns, i, f"{size[full(t['layer0'])][0]} pixels wide", "wrong pixel size", 0, vis(i)))
            for k, v in t.items():
                if v.startswith("#"): continue
                v = full(v)
                if sized(v): use[v].add(i)
                elif real and v.split(":")[0] in spaces and k != "particle" and not RUNTIME.search(v):
                    rows.append((ns, i, v, "missing texture", 0, vis(i)))
            if n:
                d = density({k: full(v) for k, v in t.items()}, el, size)
                if d and (d > 24 or d < 11) and not re.search(r"potted|_pot$", i): thick[i] = max(thick.get(i, 0), d) if d > 22 else thick.get(i, d)
    for i, d in thick.items():
        rows.append((i.split(":")[0], i, f"{d:.0f} pixels per block", "wrong pixel size", 0, vis(i)))
    for t in sorted(p.mods):
        m = re.match(r"assets/([^/]+)/textures/(.+)\.png$", t)
        if not m or m[1] == "minecraft" or re.search(r"_[nse]$", m[2]): continue
        ns, i = m[1], f"{m[1]}:{m[2]}"
        users = use.get(i, ())
        if not users: continue
        kind = "item" if re.match(r"items?/", m[2]) else "block"
        v = max(map(vis, users))
        try:
            served, old = img(p.get(t)), img(p.mods[t])
        except Exception:
            rows.append((ns, i, "", "unreadable texture", 0, v)); continue
        o = origin(p, t)
        s, bad = ash.judge(served, kind)
        if s is None: continue
        far = ash.far(served)
        per[ns][o] += 1
        per[ns]["all"] += 1
        if o == "untouched" and i not in tint and not PLAIN.search(m[2]): bad.append("never recoloured")
        if far > .045: bad.append("off palette")
        h = copied(p, old, hosts) if kind == "block" else None
        if h and h[0] in ash_tab and o != "hand made" and first(served).shape == (16, 16, 4):
            d = np.sqrt(((lab(served[:16][h[2]][:, :3]) - lab(ash_tab[h[0]][h[2]][:, :3])) ** 2).sum(-1)).mean()
            if d > .02: bad.append(f"background is vanilla {h[0]} ({h[1]:.0%} of the picture, {d:.3f} off)")
        if bad:
            per[ns]["flagged"] += 1
            per[ns]["seen"] += v
            rows.append((ns, i, o, "; ".join(bad), far, v))
        per[ns]["far"] += far
    rows.sort(key=lambda r: (-r[5], r[0], r[1]))
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        f.write("mod\tthing\tstate\tproblem\tdistance\tseen\n")
        for r in dict.fromkeys(rows):
            f.write("\t".join((r[0], r[1], r[2], r[3], f"{r[4]:.3f}", f"{r[5]:.1f}")) + "\n")
    print(f"{'mod':28}{'used':>6}{'untouched':>10}{'recolour':>9}{'handmade':>9}{'own':>5}{'flagged':>8}{'mean dist':>10}{'weight':>8}")
    for ns, c in sorted(per.items(), key=lambda x: -x[1]["seen"]):
        print(f"{ns:28}{c['all']:6}{c['untouched']:10}{c['recoloured']:9}{c['hand made']:9}{c['own pixels']:5}{c['flagged']:8}{c['far'] / c['all']:10.3f}{c['seen']:8.0f}")
    kinds = collections.Counter(re.sub(r" \(.*", "", x) for r in dict.fromkeys(rows) for x in r[3].split("; "))
    print(kinds)


def reference():
    p = Packs()
    a = Ashen(p)
    n = sum(a.count.values())
    print(f"colours used by 10 textures or more: {len(a.master)}")
    for k, lim in a.limit.items():
        print(k, len(a.rows[k]), "textures; 2.5% | median | 97.5%")
        for s, v in lim.items(): print(f"  {s:9}", " ".join(f"{x:.3f}" for x in v))
    for kind in ("block", "item"):
        d = [a.far(img(b)) for q, b in p.ashen.items() if re.match(rf"assets/minecraft/textures/{kind}/[^/]+\.png$", q) and q in p.van and q not in p.added]
        print(kind, "distance from the master palette, median / 90% / 97.5%", np.round(np.percentile(d, [50, 90, 97.5]), 3))
    for ns in ("mods as shipped", "mods as served"):
        d = [a.far(img(p.mods[q] if "shipped" in ns else p.get(q))) for q in sorted(p.mods)[::7] if re.match(r"assets/(?!minecraft)[^/]+/textures/block/.+\.png$", q)
             and len(opaque(img(p.mods[q]))) > 30]
        print(ns, "median / 90% / 97.5%", np.round(np.percentile(d, [50, 90, 97.5]), 3))


def check(files):
    a, bad = Ashen(Packs()), 0
    for f in files:
        i = np.asarray(Image.open(f).convert("RGBA"))
        kind = "item" if "/item" in f.replace("\\", "/") else "block"
        s, out = a.judge(i, kind)
        far = a.far(i) if s else 0
        if i.shape[1] != 16: out.append(f"{i.shape[1]} pixels wide")
        if s and s["soft"]: out.append("half transparent pixels")
        if far > .03: out.append("off palette")
        bad += bool(out)
        print(f"{'NO ' if out else 'ok '} {f}  distance {far:.3f}  {s and s['tones']} tones  {'; '.join(out)}")
    sys.exit(bool(bad))


SCATTER = {79: 1., 80: 1., 87: 1., 56: 1., 54: .5, 55: .5, 12: .5, 13: .5, 14: .5, 81: .5, 82: .5, 89: .5, 195: .5, 409: .5, 401: .5, 101: .5, 102: .5,
           103: .5, 11: .5, 15: .5, 282: .5, 21: .5, 84: .5, 85: .5, 90: .5, 83: .4, **{i: .5 for i in range(269, 275)}}
# what should scatter light, by name, and the id of the vanilla block it is like
from patch_shader_ids import GROUPS, NOT, ORE   # one table for the audit and the build


def shader_ids():
    z = zipfile.ZipFile(SHADER)
    raw = z.read(next(n for n in z.namelist() if n.endswith("shaders/block.properties"))).decode("utf-8").replace("\r", "").replace("\\\n", " ")
    out = {}
    for line in raw.split("\n"):
        m = re.match(r"\s*block\.(-?\d+)\s*=(.*)", line)
        if m:
            for x in m[2].split():
                k = re.sub(r"(:[a-z_0-9]+=.*)$", "", x)
                out.setdefault(full(k), set()).add(int(m[1]))
    return out


def sss():
    p, ids = Packs(), shader_ids()
    blocks = sorted(re.sub(r"assets/([^/]+)/blockstates/(.+)\.json", r"\1:\2", n) for n in p.mods if "/blockstates/" in n and "/minecraft/" not in n)
    blocks = [b for b in blocks if b.split(":")[0] not in {"byg", "biomeswevegone"}]
    named = {b: ids[b] for b in blocks if b in ids}
    print(f"{len(blocks)} blocks of mods; {len(named)} have an id in the shader, {sum(any(i in SCATTER for i in v) for v in named.values())} of them scatter light")
    ores = [b for b in blocks if ORE.search(b.split(":")[1])]
    print(f"ores: {len(ores)}, with the ore glow id 502: {sum(502 in ids.get(b, ()) for b in ores)}")
    for name, i, rx in GROUPS:
        hit = [b for b in blocks if re.search(rx, b) and not NOT.search(b.split(":")[1])]
        lack = [b for b in hit if not any(j in SCATTER for j in ids.get(b, ()))]
        c = collections.Counter(b.split(":")[0] for b in lack)
        print(f"\n{name} (block.{i}): {len(hit)} blocks, {len(lack)} without scattering: " + ", ".join(f"{k} {v}" for k, v in c.most_common(12)))
        print("   " + " ".join(lack[:400]))


def sheet(rx, out, step=1):
    p = Packs()
    want = re.compile(rx)
    names = [n for n in sorted(p.mods) if want.search(n) and n.endswith(".png")][:240]
    cell, cols = 64, 6
    w, h = cols * (cell * 2 + 24), (len(names) + cols - 1) // cols * (cell + 26) + 8
    from PIL import ImageDraw
    o = Image.new("RGB", (w, max(h, 90)), (120, 120, 120))
    d = ImageDraw.Draw(o)
    for k, n in enumerate(names):
        x, y = k % cols * (cell * 2 + 24) + 6, k // cols * (cell + 26) + 6
        for j, b in enumerate((p.mods[n], p.get(n))):
            a = Image.fromarray(first(img(b)))
            f = cell / max(a.size)
            a = a.resize((max(1, int(a.width * f)), max(1, int(a.height * f))), Image.NEAREST)
            o.paste(a, (x + j * (cell + 4), y), a)
        d.text((x, y + cell + 2), n.split("/")[1][:10] + ":" + n.rsplit("/", 1)[1][:-4][-14:], fill=(255, 255, 255))
    o.save(out)
    print(len(names), "textures on", out)


if __name__ == "__main__":
    cmd, rest = (sys.argv[1] if len(sys.argv) > 1 else ""), sys.argv[2:]
    if cmd == "reference": reference()
    elif cmd == "audit" and rest: audit(rest[0])
    elif cmd == "check" and rest: check(rest)
    elif cmd == "sss": sss()
    elif cmd == "sheet" and len(rest) == 2:
        if os.path.abspath(rest[1]).startswith(os.path.abspath(INST)):
            sys.exit("Put the sheet outside the repository: it shows other authors' textures.")
        sheet(*rest)
    else: sys.exit(__doc__)
