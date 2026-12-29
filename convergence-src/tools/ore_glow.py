#!/usr/bin/env python3
"""Finds the ore in every ore texture of the pack and writes the glow masks of the mod "packpolish".
Usage: ore_glow.py [--sheet picture.png]     PACK_MODS and PACK_RESOURCES name the mods and resource packs, as for the other tools.

A mask is a LabPBR map (<texture>_s.png) with nothing in it but the strength of the glow in its alpha, so it holds no pixel of
anyone's drawing. Shader packs read it as it is. Without a shader pack the mod cuts the ore out of the loaded texture with the
same mask (packpolish: OreGlow) and draws it darkened, but in its own colour, where no light falls on it.
Run it again after a change of the ore textures (Ashen Bundle, Convergence Fixes) or of the list of mods."""
import glob, io, json, os, re, sys, zipfile
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
MC = os.path.join(HERE, "..", "..", "minecraft")
MODS = os.environ.get("PACK_MODS") or os.path.join(MC, "mods")
PACKS = os.environ.get("PACK_RESOURCES") or os.path.join(MC, "resourcepacks")
PRISM = os.environ.get("PRISM_DATA") or os.path.join(HERE, "..", "..", "..", "..")
OUT = os.path.abspath(os.path.join(HERE, "..", "packpolish", "res", "assets"))   # a short path: Windows stops at 260 letters

# How bright the ore is by itself, as light that leaves the block. The shader opens its eye in the dark and shows about ten times as much.
PLAIN, MAGIC = 0.0028, 0.0045
STRONGEST = 0.018, 0.05    # plain, magic: a black ore cannot shine in its own colour, so it stays darker than the others
SEEN = (0.09, 0.125)       # the same two without a shader pack: brightness on the screen, 0 to 1
DIMMEST, BRIGHTEST = 0.08, (0.24, 0.35)   # and how much of its texture's brightness an ore may show then
RICH = re.compile(r"redstone|lapis|diamond|emerald|amber|cinnabar|kairite|levitite|nimbusite|mithril|arcane|ender|iesnium|ruby|uranium|quartz_overlay")
ORE = re.compile(r"(^|_)ore(_|$)|debris$|^bostroxore$|^gilded_blackstone$")
NOT = re.compile(r"leaves|^lit_")
HOSTS = ["stone", "stone1", "stone2", "stone3", "deepslate", "deepslate1", "deepslate2", "netherrack", "netherrack1", "netherrack2", "netherrack3",
         "netherrack4", "end_stone", "end_stone1", "end_stone2", "end_stone3", "blackstone", "blackstone1", "natures_spirit:chert",
         "upfall:rustslate", "upfall:pearlstone", "upfall:duskslate"]
files = {}


def walk(z):
    for n in z.namelist():
        if re.match(r"assets/[^/]+/(blockstates|models/block|textures/block)/.+", n):
            files[n] = lambda z=z, n=n: z.read(n)
        elif n.endswith(".jar") and "META-INF/jar" in n:
            walk(zipfile.ZipFile(io.BytesIO(z.read(n))))


def load():
    walk(zipfile.ZipFile(glob.glob(os.path.join(glob.escape(PRISM), "libraries/com/mojang/minecraft/1.21.1/*client.jar"))[0]))
    for j in sorted(glob.glob(os.path.join(glob.escape(MODS), "*.jar"))):
        if os.path.basename(j) != "packpolish.jar":
            walk(zipfile.ZipFile(j))
    walk(zipfile.ZipFile(os.path.join(PACKS, "Ashen Bundle (dino magic).zip")))
    top = os.path.join(PACKS, "Convergence Fixes")
    for p in glob.glob(os.path.join(glob.escape(top), "assets", "*", "*", "block", "**", "*"), recursive=True):
        if os.path.isfile(p):
            files[os.path.relpath(p, top).replace("\\", "/")] = lambda p=p: open(p, "rb").read()


def full(t, folder="", ext=""):
    ns, _, p = t.rpartition(":")
    return f"assets/{ns or 'minecraft'}/{folder}/{p}{ext}" if folder else f"{ns or 'minecraft'}:{p}"


def textures(state):
    """Every texture the models of a block use."""
    out = set()
    for m in set(re.findall(r'"model"\s*:\s*"([^"]+)"', files[state]().decode("utf-8", "replace"))):
        while m and full(m, "models", ".json") in files:
            d = json.loads(files[full(m, "models", ".json")]())
            out |= {full(v) for v in d.get("textures", {}).values() if isinstance(v, str) and v[0] != "#"}
            m = d.get("parent")
    return out


def lin(c): return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def lab(px):
    r, g, b = (lin(v / 255) for v in px[:3])
    l, m, s = (0.4122 * r + 0.5363 * g + 0.0515 * b) ** (1 / 3), (0.2119 * r + 0.6807 * g + 0.1074 * b) ** (1 / 3), (0.0883 * r + 0.2817 * g + 0.6300 * b) ** (1 / 3)
    return 0.2105 * l + 0.7936 * m - 0.0041 * s, 1.9780 * l - 2.4286 * m + 0.4506 * s, 0.0259 * l + 0.7828 * m - 0.8087 * s


def light(px): r, g, b = (lin(v / 255) for v in px[:3]); return 0.2126 * r + 0.7152 * g + 0.0722 * b
def far(a, b): return sum((x - y) ** 2 for x, y in zip(a, b)) ** 0.5


def find(name, im, hosts):
    """The pixels that are ore: {(x, y)}. Rock is what the plain stone has at that place, or what looks like any pixel of it."""
    w, h = im.size
    px = im.load()
    solid = [(x, y) for y in range(h) for x in range(w) if px[x, y][3] > 127]
    if len(solid) < 0.7 * w * h:                      # an overlay: the rock is another texture
        return set(solid)
    tone = {p: lab(px[p]) for p in solid}
    best = max(hosts, key=lambda k: sum(far(tone[p], hosts[k][p[0], p[1] % 16]) < 0.02 for p in solid if p[1] < 16))
    host = hosts[best]
    same = sum(far(tone[p], host[p[0], p[1] % 16]) < 0.02 for p in solid if p[1] < 16)
    if same < 36:                                     # its own drawing without a rock below: the lightest third is the ore
        order = sorted(solid, key=lambda p: tone[p][0] + 1.5 * (tone[p][1] ** 2 + tone[p][2] ** 2) ** 0.5)
        return set(order[-len(order) // 3:])
    shades = list({c for c in host.values()})
    odd = {p for p in solid if far(tone[p], host[p[0], p[1] % 16]) > 0.035 and min(far(tone[p], c) for c in shades) > 0.022}
    if len(odd) < 12:                                 # an ore in the rock's own shades: only its place tells
        odd = {p for p in solid if far(tone[p], host[p[0], p[1] % 16]) > 0.012}
    if "coal" in name or not odd:
        return odd
    mid = [sum(c[i] for c in shades) / len(shades) for i in range(3)]
    hue = {p: far(tone[p][1:], mid[1:]) for p in odd}
    top = sorted(hue.values())[-1 - len(odd) // 5]
    pure = set()
    if top > 0.06:                                    # a coloured ore: the grey pixels beside it are its shadow and its rim
        bright = max(c[0] for c in shades) + 0.02
        pure = {p for p in odd if hue[p] > 0.7 * top}
        odd = {p for p in odd if hue[p] > 0.5 * top or tone[p][0] > bright}
    elif 2 * sum(tone[p][0] < mid[0] for p in odd) > 1.3 * len(odd) and "iron" not in name:   # a dark metal, its light rim is no ore
        return {p for p in odd if tone[p][0] < mid[0]}
    # the dark line around an ore belongs to its shadow
    def cut(part, some):
        ls = sorted(tone[p][0] for p in part)
        return ls[len(ls) // 20] + some * (ls[-1 - len(ls) // 20] - ls[len(ls) // 20])
    least = min(cut(q, 0.22) for q in (odd, pure) if q)
    out = {p for p in odd if tone[p][0] >= least or p in pure and tone[p][0] >= cut(odd, 0.08)}
    return out if len(out) >= 10 else odd


def main():
    load()
    hosts = {}
    for t in HOSTS:
        ns, _, p = t.rpartition(":")
        f = full(f"{ns or 'minecraft'}:block/{p}", "textures", ".png")
        if f in files:
            i = Image.open(io.BytesIO(files[f]())).convert("RGBA").load()
            hosts[full(t)] = {(x, y): lab(i[x, y]) for x in range(16) for y in range(16)}
    blocks, wanted = [], set()
    for n in sorted(files):
        m = re.match(r"assets/([^/]+)/blockstates/([^/]+)\.json$", n)
        if m and ORE.search(m[2]) and not NOT.search(m[2]):
            blocks.append(f"{m[1]}:{m[2]}")
            wanted |= textures(n)
    rocks = {full(f"{t.split(':')[0]}:block/{t.split(':')[1]}") for t in map(full, HOSTS)}
    for old in glob.glob(os.path.join(glob.escape(OUT), "*", "textures", "block", "**", "*_s.png*"), recursive=True):
        os.remove(old)                                # masks of an earlier run
    index, sheet = {}, []
    for t in sorted(wanted - rocks):
        f = full(t, "textures", ".png")
        if f not in files:
            print("no texture", t); continue
        im = Image.open(io.BytesIO(files[f]())).convert("RGBA")
        ore = find(t, im, hosts)
        if not ore:
            print("no ore found in", t); continue
        rich = bool(RICH.search(t.split("/")[-1]))
        mean = sum(light(im.getpixel(p)) for p in ore) / len(ore)
        k = min((MAGIC if rich else PLAIN) / mean, STRONGEST[rich])
        a = max(1, round(255 * (k / 5) ** 0.5))       # Eclipse: light = colour * 5 * alpha squared
        # without a shader: how much of the texture's own brightness is left in the dark
        want = SEEN[rich] / (sum(sum(im.getpixel(p)[:3]) / 765 for p in ore) / len(ore))
        shown = round(min(max(want, DIMMEST), BRIGHTEST[rich]), 3)
        mask = Image.new("RGBA", im.size, (0, 0, 0, 0))
        for p in ore:
            mask.putpixel(p, (0, 0, 0, a))
        to = os.path.join(OUT, *full(t, "textures", "_s.png").split("/")[1:])
        os.makedirs(os.path.dirname(to), exist_ok=True)
        mask.save(to)
        if im.size[1] != im.size[0]:                  # animated: the mask runs along with the texture
            anim = json.loads(files[f + ".mcmeta"]())["animation"]
            json.dump({"animation": anim}, open(to + ".mcmeta", "w", encoding="utf-8", newline="\n"))
        index[t] = shown
        sheet.append((t, im.crop((0, 0, 16, 16)), mask.crop((0, 0, 16, 16)), a, shown, len([p for p in ore if p[1] < 16])))
    os.makedirs(os.path.join(OUT, "packpolish"), exist_ok=True)
    json.dump({"blocks": blocks, "textures": index}, open(os.path.join(OUT, "packpolish", "ore_glow.json"), "w", encoding="utf-8", newline="\n"), indent=1)
    print(f"{len(blocks)} ore blocks, {len(index)} textures")
    for t, _, _, a, l, n in sheet:
        print(f"{t:60} shader {a:3}  shown {l:5}  pixels {n}")
    if "--sheet" in sys.argv:
        z, cols = 4, 10
        s = Image.new("RGB", (cols * 34 * z, (len(sheet) + cols - 1) // cols * 18 * z), (40, 0, 60))
        for i, (t, im, mask, *_) in enumerate(sheet):
            x, y = i % cols * 34 * z, i // cols * 18 * z
            only = Image.new("RGBA", (16, 16)); only.paste(im, (0, 0), mask.getchannel("A").point(lambda v: 255 if v else 0))
            for dx, p in ((0, im), (16, only)):
                p = p.resize((16 * z, 16 * z), 0); s.paste(p, (x + dx * z, y), p)
        s.save(sys.argv[sys.argv.index("--sheet") + 1])


if __name__ == "__main__":
    main()
