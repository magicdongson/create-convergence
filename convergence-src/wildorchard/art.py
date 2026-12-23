#!/usr/bin/env python3
"""Draws every texture and builds every model of Wild Orchard into res/assets. Run it after changing a fruit: python3 art.py
All art is made here from scratch; nothing is taken from another mod. Needs Pillow."""
import json, math, os, random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "res", "assets", "wildorchard")
NS = "wildorchard:"


def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def ramp(s): return [rgb(x) for x in s.split()]  # outline, dark, mid, light, shine


WOOD = ramp("2b1c14 4a3121 6b4a30 8a6542 a88058")
LEAF = ramp("16301a 25502a 3a7434 5a963f 86b857")
CREAM = ramp("a8854e d9bd80 efdca6 f9efc9 fffbe8")
CRUST = ramp("6d4420 a06f35 c4934e ddb26c efcf92")
GLASS = ramp("5b7690 8fabbf b9d0dd dcebf2 ffffff")
FRUIT = {
    "apple": dict(item="apple", slice="apple_slice", skin=ramp("5a0f16 951a22 c82d2c e4543d f9a27c"), raw=ramp("2f4a17 4f7a26 77a437 9cc452 cfe58a"), petal=ramp("c98a9c e8b4c0 f7dbe0 fff3f4 ffffff"),
                  leaf=ramp("1b3a1c 2a5626 3d7431 56913f 7aae56"), flesh=CREAM),
    "pear": dict(item="pear", slice="pear_slice", skin=ramp("5c5a16 8c9127 b7bb3d d6d65f f3efa2"), raw=ramp("2c4a1b 48742a 6a983a 8cb653 bcd886"), petal=ramp("b9bfae dde2d2 f2f5ea fdfefa ffffff"),
                 leaf=ramp("1d3f22 2d5f2f 447f3b 61a04b 8abf67"), flesh=ramp("9d9a4e d3cd88 e9e4ab f5f1cb fefce8")),
    "plum": dict(item="plum", slice="plum_slice", skin=ramp("241034 43205c 663581 8854a3 bd94d2"), raw=ramp("34481f 57702f 7d9445 a2b25e d0d793"), petal=ramp("b98aa8 dcb4cc f0d6e4 fbeef4 ffffff"),
                 leaf=ramp("1f3326 304d36 456b45 5f8756 83a570"), flesh=ramp("8a3a35 c9683d e59a4c f3bd69 fbdf9c")),
    "orange": dict(item="orange", slice="orange_slice", skin=ramp("8a3a08 c4590c ea7f1a f9a236 ffd080"), raw=ramp("26481a 3f7024 5f9632 86b647 b9d97c"), petal=ramp("bdbf9f e3e4cb f7f7ea ffffff ffffff"),
                   leaf=ramp("12331b 1c4f27 2b6d32 41893f 68a958"), flesh=ramp("d06a10 ee8d1f fbab3c ffc96b ffe6ad")),
    "lemon": dict(item="lemon", slice="lemon_slice", skin=ramp("8f6c0c c79d17 ecc72c f9e152 fff6ad"), raw=ramp("30501a 4f7a26 78a035 a0bf4d d0dd87"), petal=ramp("b39cbd dccbe0 f4ecf4 ffffff ffffff"),
                  leaf=ramp("1b4020 2b602a 418135 5e9f45 88bd62"), flesh=ramp("c9a81c e8cf3f f7e56a fdf29b fffcd6")),
    "cherry": dict(item="cherries", slice="pitted_cherries", skin=ramp("3f0713 74101f a81b2b cf3b41 f58f86"), raw=ramp("3c4f1c 647a2c 93a03f bdbb5b e6db96"), petal=ramp("c4708f e79db6 f6c4d3 fde4ea ffffff"),
                   leaf=ramp("243a1f 37562b 4f753a 6d934c 95b268"), flesh=ramp("74101f a92638 cf4650 e97475 fbb0a4")),
}
FILL = {f: v["skin"] for f, v in FRUIT.items()}
FILL["pear"] = ramp("8a6a20 bd9a3a dcbf5c edd98a faf0bd")

# ---------------------------------------------------------------- models

# height and radius of each layer from the stem down, in pixels
SHAPE = {
    "apple": [(.5, 1.75), (1, 2.5), (2, 3), (1, 2.5), (.5, 1.75)],
    "pear": [(.5, .75), (1.25, 1.25), (1, 1.75), (1, 2.5), (1.75, 3), (1, 2.5), (.5, 1.5)],
    "plum": [(.5, 1.25), (1, 2), (2.25, 2.5), (1, 2), (.5, 1.25)],
    "orange": [(.5, 1.75), (1, 2.5), (2.5, 3), (1, 2.5), (.5, 1.75)],
    "lemon": [(.5, .75), (.75, 1.5), (1, 2.25), (1.75, 2.5), (1, 2.25), (.75, 1.5), (.75, .75)],
    "cherry": [(.25, .75), (.5, 1.25), (1.5, 1.75), (.5, 1.25), (.25, .75)],
}
OPP = dict(up="down", down="up", north="south", south="north", east="west", west="east")
AX = dict(west=(0, 0), east=(0, 1), down=(1, 0), up=(1, 1), north=(2, 0), south=(2, 1))


def r4(v): return round(v * 4) / 4
def num(v): v = round(v, 4); return int(v) if v == int(v) else v


def blocks(shape, scale=1.0):
    """Rounded solid around the y axis, top at 0. Every layer is a circle of up to five boxes. -> (box, hidden faces)"""
    out, y = [], 0
    rad = [(max(.25, r4(h * scale)), max(.5, r4(r * scale))) for h, r in shape]
    for i, (h, r) in enumerate(rad):
        a = max(.25, r4(r * .45))
        b = max(a, r4(r * .8))
        hide = set()
        if i and rad[i - 1][1] >= r: hide.add("up")
        if i + 1 < len(rad) and rad[i + 1][1] >= r: hide.add("down")
        out.append(((-r, y - h, -a, r, y, a), hide))
        for z0, z1, x in ((a, b, b), (b, r, a)):
            if z1 - z0 < .01: continue
            out.append(((-x, y - h, z0, x, y, z1), hide | {"north"}))
            out.append(((-x, y - h, -z1, x, y, -z0), hide | {"south"}))
        y -= h
    return out, -y


def el(box, faces, rot=None, shade=True):
    e = {"from": [num(v) for v in box[:3]], "to": [num(v) for v in box[3:]]}
    if rot: e["rotation"] = rot
    if not shade: e["shade"] = False
    e["faces"] = faces
    return e


def clampuv(uv, lo=(0, 0), hi=(16, 16)):
    return [num(min(max(v, lo[i % 2]), hi[i % 2])) for i, v in enumerate(uv)]


def solid(shape, at, scale=1.0, tex="#skin", clip=None, shift=0, cut="#flesh"):
    """Skin sheet: side view in 0..8 x 0..8, seen from above in 8..16 x 0..8, from below in 8..16 x 8..16; one unit is one pixel.
    clip=(x0, x1) keeps a slab between two knife cuts."""
    out = []
    bs, tall = blocks(shape, scale)
    X, Y, Z = at
    for (x0, y0, z0, x1, y1, z1), hide in bs:
        cl = cr = False
        if clip:
            a, b = max(x0, clip[0]), min(x1, clip[1])
            if b - a <= 0.01: continue
            cl, cr = a > x0, b < x1
            x0, x1 = a, b
        s = 1 / scale
        f = {}
        side = lambda u0, u1: clampuv([4 + u0 * s, -y1 * s, 4 + u1 * s, -y0 * s], (0, 0), (8, 8))
        for d in ("north", "south", "west", "east", "up", "down"):
            if d in hide: continue
            t = tex
            if d == "north": uv = side(-x1, -x0)
            elif d == "south": uv = side(x0, x1)
            elif d == "west": uv = side(z0, z1)
            elif d == "east": uv = side(-z1, -z0)
            elif d == "up": uv = clampuv([12 + x0 * s, 4 + z0 * s, 12 + x1 * s, 4 + z1 * s], (8, 0), (16, 8))
            else: uv = clampuv([12 + x0 * s, 12 - z1 * s, 12 + x1 * s, 12 - z0 * s], (8, 8), (16, 16))
            if (d == "west" and cl) or (d == "east" and cr):
                t = cut
                uv = clampuv([8 + 2 * z0 * s, -2 * y1 * s, 8 + 2 * z1 * s, -2 * y0 * s])
            f[d] = {"uv": uv, "texture": t}
        out.append(el((X + x0 + shift, Y + y0, Z + z0, X + x1 + shift, Y + y1, Z + z1), f))
    return out, tall


def plane(box, uv, tex, rot):
    """A thin sheet lying in x/z with the same picture on both sides."""
    return el(box, {"up": {"uv": uv, "texture": tex}, "down": {"uv": [uv[0], uv[3], uv[2], uv[1]], "texture": tex}}, rot)


def stem(x, z, y0, y1, w=.5, rot=None):
    h = w / 2
    f = {d: {"uv": [6, 8, 7, num(min(16, 8 + (y1 - y0)))], "texture": "#skin"} for d in ("north", "south", "east", "west")}
    f["down"] = {"uv": [6, 8, 7, 9], "texture": "#skin"}
    return el((x - h, y0, z - h, x + h, y1, z + h), f, rot)


def leaf(x, y, z, angle, axis="z", flip=False, size=(4, 2.5)):
    w, d = size
    box = (x - w, y, z - d / 2, x, y, z + d / 2) if flip else (x, y, z - d / 2, x + w, y, z + d / 2)
    uv = [4, 8, 0, 10.5] if flip else [0, 8, 4, 10.5]
    return plane(box, uv, "#skin", {"origin": [x, y, z], "axis": axis, "angle": angle})


def model(elements, textures, **more):
    m = {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "ambientocclusion": False, "textures": textures, "elements": elements}
    m.update(more)
    return m


def save(path, data):
    p = os.path.join(OUT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w") as f: json.dump(data, f, separators=(",", ":"))


def hanging(name, sheet, scale):
    tex = {"skin": NS + "block/" + sheet, "particle": NS + "block/" + sheet}
    if name == "cherry":
        e = []
        # two stalks from one point, a longer and a shorter one
        for side, z, length, ang in ((-1, 7.6, 4.0, -22.5), (1, 8.4, 3.0, 22.5)):
            length = r4(length * (.6 + .4 * scale))
            top = 15.5
            reach = length * math.sin(math.radians(22.5))
            drop = length * math.cos(math.radians(22.5))
            e.append(stem(8, z, top - length, top, .5, {"origin": [8, top, z], "axis": "z", "angle": ang}))
            e += solid(SHAPE[name], (r4(8 + side * (reach + .25)), r4(top - drop + .25), z), scale)[0]
        e.append(stem(8, 8, 15.25, 16, 1))
        e.append(leaf(8.25, 15.6, 8, -22.5, size=(4, 2.5)))
        e.append(leaf(7.75, 15.6, 7.5, 22.5, flip=True, size=(3, 2)))
        return model(e, tex)
    top = 13.75 if name != "pear" else 14
    body, _ = solid(SHAPE[name], (8, top, 8), scale)
    e = body + [stem(8, 8, top - .5, 16)]
    e.append(leaf(8, 15.25, 8, -22.5))
    if name in ("orange", "lemon"): e.append(leaf(8, 15.4, 8, 22.5, flip=True))
    return model(e, tex)


def blossom(name):
    tex = {"skin": NS + "block/" + name, "b": NS + "block/" + name + "_blossom", "particle": NS + "block/" + name + "_blossom"}
    e = []
    # open cups that look down: four petals hinged at the heart, a green cup and a stalk that meets the others in the leaf
    spots = {"apple": 0, "pear": 1, "plum": 2, "orange": 0, "lemon": 1, "cherry": 2}[name]
    spots = [((5.25, 12.5, 6.25), (10.5, 13.25, 7), (7.75, 11.75, 10.5)), ((5.5, 13, 9.75), (8.25, 11.75, 5.5), (11, 13, 10)),
             ((5, 13, 8.5), (9, 12, 11), (10.25, 13, 5.75))][spots]
    for n, (x, y, z) in enumerate(spots):
        for d, ax, ang, box, uv in (("e", "z", 22.5, (x, y, z - 1.5, x + 3, y, z + 1.5), [0, 0, 3, 3]), ("w", "z", -22.5, (x - 3, y, z - 1.5, x, y, z + 1.5), [3, 0, 0, 3]),
                                    ("s", "x", -22.5, (x - 1.5, y, z, x + 1.5, y, z + 3), [4, 0, 7, 3]), ("n", "x", 22.5, (x - 1.5, y, z - 3, x + 1.5, y, z), [4, 3, 7, 0])):
            petal = plane(box, uv, "#b", {"origin": [x, y, z], "axis": ax, "angle": ang})
            petal["shade"] = False
            e.append(petal)
        f = {d: {"uv": [11, 0, 13, 2], "texture": "#b"} for d in ("north", "south", "east", "west", "down")}
        e.append(el((x - .5, y - .75, z - .5, x + .5, y + .1, z + .5), f))
        f = {d: {"uv": [11, 4, 13, 6], "texture": "#b"} for d in ("north", "south", "east", "west", "up")}
        e.append(el((x - .5, y + .1, z - .5, x + .5, y + .85, z + .5), f))
        e.append(stem(x, z, y + .75, 16))
    e.append(leaf(8, 15.25, 8, -22.5))
    e.append(leaf(8, 15.25, 8.5, 22.5, flip=True))
    return model(e, tex)


def on_board(name, cuts):
    """The fruit lying on the chopping board, cut into cuts + 1 slabs that move apart."""
    tex = {"skin": NS + "block/" + name, "flesh": NS + "block/" + name + "_flesh", "particle": NS + "block/" + name}
    shape, e = SHAPE[name], []
    scale = 1.25
    for cx, cz in (((6, 6.75), (10, 9.25)) if name == "cherry" else ((8, 8),)):
        r = max(b[0][3] for b in blocks(shape, scale)[0])
        edge = [-r + 2 * r * i / (cuts + 1) for i in range(cuts + 2)]
        if name == "cherry" and cuts: edge = [-r, 0, r]  # a cherry is only halved
        n = len(edge) - 1
        for i in range(n):
            gap = (i - (n - 1) / 2) * (1.1 if name != "cherry" else 1)
            part, tall = solid(shape, (cx, blocks(shape, scale)[1], cz), scale, clip=(edge[i], edge[i + 1]) if n > 1 else None, shift=gap)
            e += part
        if not cuts: e.append(stem(cx, cz, tall - .5, tall + 1.25))
    return model(e, tex)


def pie(name, bites):
    """Crust with a raised rim, filling and a woven lattice, cut by quarters."""
    whole = [((2, 0, 2, 14, 3, 14), "#crust", "#fill"), ((2, 3, 2, 14, 4, 3), "#crust", "#crust"), ((2, 3, 13, 14, 4, 14), "#crust", "#crust"),
             ((2, 3, 3, 3, 4, 13), "#crust", "#crust"), ((13, 3, 3, 14, 4, 13), "#crust", "#crust")]
    for p in (4.5, 7.5, 10.5):
        whole.append(((p, 3, 3, p + 1, 3.5, 13), "#crust", "#crust"))
        whole.append(((3, 3, p, 13, 3.75, p + 1), "#crust", "#crust"))
    left = {0: [(2, 2, 14, 14)], 1: [(2, 8, 8, 14), (2, 2, 14, 8)], 2: [(2, 2, 14, 8)], 3: [(8, 2, 14, 8)]}[bites]
    e = []
    for (x0, y0, z0, x1, y1, z1), side, top in whole:
        for (a, b, c, d) in left:
            X0, X1, Z0, Z1 = max(x0, a), min(x1, c), max(z0, b), min(z1, d)
            if X1 - X0 <= 0 or Z1 - Z0 <= 0: continue
            f = {}
            for dr, u0, u1, cutface in (("north", 16 - X1, 16 - X0, Z0 > z0), ("south", X0, X1, Z1 < z1), ("west", Z0, Z1, X0 > x0), ("east", 16 - Z1, 16 - Z0, X1 < x1)):
                if bites == 1 and a == 2 and b == 8 and dr == "north": continue  # joins the other half
                f[dr] = {"uv": clampuv([u0, 16 - y1, u1, 16 - y0]), "texture": "#inner" if cutface and y0 == 0 else side}
            f["up"] = {"uv": clampuv([X0, Z0, X1, Z1]), "texture": top}
            if y0 == 0: f["down"] = {"uv": clampuv([X0, 16 - Z1, X1, 16 - Z0]), "texture": "#crust", "cullface": "down"}
            e.append(el((X0, y0, Z0, X1, y1, Z1), f))
    t = {"crust": NS + "block/pie_crust", "fill": NS + f"block/{name}_pie_filling", "inner": NS + f"block/{name}_pie_inner", "particle": NS + f"block/{name}_pie_filling"}
    m = model(e, t)
    del m["ambientocclusion"]
    return m


# ---------------------------------------------------------------- painting

def new(w=16, h=None): return Image.new("RGBA", (w, h or w), (0, 0, 0, 0))


def shade(img, inside, light, colours, outline=True, noise=0.0, rng=None):
    """Fill a shape with a colour ramp. inside(x, y) -> bool and light(x, y) -> 0..1 take pixel centres."""
    w, h = img.size
    mask = [[inside(x + .5, y + .5) for x in range(w)] for y in range(h)]
    for y in range(h):
        for x in range(w):
            if not mask[y][x]: continue
            edge = outline and any(not (0 <= x + i < w and 0 <= y + j < h) or not mask[y + j][x + i] for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            v = light(x + .5, y + .5)
            if rng and noise: v += (rng.random() - .5) * noise
            k = min(4, max(1, 1 + int(max(0, min(.999, v)) * 4)))
            img.putpixel((x, y), colours[0] if edge and v < .72 else colours[1 if edge else k])


def ball(cx, cy, rx, ry):
    inside = lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1

    def light(x, y):
        u, v = (x - cx) / rx, (y - cy) / ry
        z = math.sqrt(max(0, 1 - u * u - v * v))
        n = max(0, (-.5 * u - .6 * v + .62 * z))
        return n * 1.02
    return inside, light


def union(*parts):
    def light(x, y): return max([l(x, y) for i, l in parts if i(x, y)] or [0])
    return (lambda x, y: any(i(x, y) for i, _ in parts)), light


def dots(img, text, at, pal):
    """Pixel art from letters; '.' is empty."""
    for j, row in enumerate(text.strip("\n").split("\n")):
        for i, ch in enumerate(row):
            if ch not in ". ":
                x, y = at[0] + i, at[1] + j
                if 0 <= x < img.width and 0 <= y < img.height: img.putpixel((x, y), pal[ch])


def store(img, path):
    p = os.path.join(OUT, "textures", path + ".png")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)


def pal(c, **more):
    d = {str(i): v for i, v in enumerate(c)}
    d.update({"a": LEAF[0], "b": LEAF[1], "c": LEAF[2], "d": LEAF[3], "e": LEAF[4], "w": WOOD[0], "x": WOOD[1], "y": WOOD[2], "z": WOOD[3]})
    d.update(more)
    return d


def skin(name, colours, unripe=False):
    """32x32 sheet for the 3D fruit; see solid()."""
    img, rng = new(32), random.Random(name + str(unripe))
    tall = sum(h for h, _ in SHAPE[name]) * 2
    wide = max(r for _, r in SHAPE[name]) * 2
    freckle = {"pear": .13, "orange": .16, "lemon": .12, "apple": .08}.get(name, .04)
    for y in range(16):
        for x in range(16):
            u, v = (x + .5 - 8) / wide, (y + .5) / tall
            l = .74 - .62 * max(0, v - .12) - .16 * abs(u + .15)
            if v < .1: l -= .12
            if ((u + .35) / .3) ** 2 + ((v - .27) / .13) ** 2 < 1: l = .97 if ((u + .38) / .17) ** 2 + ((v - .25) / .08) ** 2 < 1 else .8
            l += (rng.random() - .5) * .16
            k = min(4, max(1, 1 + int(max(0, min(.99, l)) * 4)))
            c = colours[k]
            if rng.random() < freckle: c = colours[max(1, k - 1)] if rng.random() < .6 else colours[min(4, k + 1)]
            if not unripe and name == "apple" and v < .3 and rng.random() < .75 - v * 2.6: c = (226, 128, 58, 255)   # golden shoulder
            if not unripe and name == "apple" and rng.random() < .05 and v > .3: c = colours[3]
            if not unripe and name == "pear" and u > .25 and .4 < v < .85 and rng.random() < .55: c = (205, 140, 62, 255)  # sun-blushed cheek
            if name == "plum" and not unripe and .3 < v < .8 and rng.random() < .1: c = (150, 128, 186, 255)  # bloom
            img.putpixel((x, y), c)
            # from above and below
            for ox, oy, base in ((16, 0, .68), (16, 16, .3)):
                d = math.hypot(x + .5 - 8, y + .5 - 8) / wide
                l = base - .3 * d + (rng.random() - .5) * .18
                if oy == 0 and d < .32: l -= .35
                k = min(4, max(1, 1 + int(max(0, min(.99, l)) * 4)))
                c = colours[k]
                if oy == 0 and d < .22: c = LEAF[2] if name in ("orange", "lemon") else colours[0]
                if oy == 0 and name == "apple" and not unripe and .3 < d < .75 and rng.random() < .5: c = (226, 128, 58, 255)
                if oy == 16 and d < .2: c = WOOD[1] if name in ("apple", "pear") else colours[0]
                img.putpixel((ox + x, oy + y), c)
    # stem and leaf corner
    g = FRUIT[name]["leaf"]
    dots(img, """
.111111.
12333321
23444432
12222222
.1111111""".replace(".", "."), (0, 16), {str(i): g[i] for i in range(5)})
    for y in range(16):
        for x in range(2): img.putpixel((12 + x, 16 + y), WOOD[2 + (x == 0) - (y % 5 == 3)] if name != "cherry" else (LEAF[3] if x == 0 else LEAF[2]))
    return img


def flower(c, name):
    img, rng = new(32), random.Random(name)
    # one petal twice, six by six, growing to the right and downwards: narrow and coloured at the heart, broad and light at the rim
    art = ("...23.", ".1233.", "112334", "112334", ".1233.", "...23.")
    for y, row in enumerate(art):
        for x, k in enumerate(row):
            if k != ".":
                k = max(1, int(k) - (rng.random() < .12))
                img.putpixel((x, y), c[k]); img.putpixel((8 + y, x), c[k])
    for y in range(4):
        for x in range(4):
            img.putpixel((22 + x, y), rgb("f2cc55") if (x + y) % 2 else rgb("d99a2b"))
            img.putpixel((22 + x, 8 + y), LEAF[2 + (x + y) % 2])
    return img


def flesh(name):
    """Cross-section, 32x32, two pixels per texel: x is depth, y runs down from the stem."""
    c, s = FRUIT[name]["flesh"], FRUIT[name]["skin"]
    img, rng = new(32), random.Random(name + "f")
    layers, y = [], 0
    for h, r in SHAPE[name]:
        layers.append((y * 4, (y + h) * 4, r * 4)); y += h
    tall = y * 4
    for py in range(32):
        r = next((q for a, b, q in layers if a <= py + .5 < b), layers[-1][2])
        for px in range(32):
            u = px + .5 - 16
            l = .62 + (rng.random() - .5) * .22
            col = c[1 + int(max(0, min(.99, l)) * 4)]
            v = py + .5 - tall / 2
            if name in ("orange", "lemon"):
                d = math.hypot(u / (3 if name == "orange" else 2.5) / 4, v / (tall / 2))
                a = (math.atan2(v, u) / math.tau * 8) % 1
                col = c[2] if rng.random() < .6 else c[3]
                if a < .13 or d < .13: col = CREAM[3]
                if d > .78: col = CREAM[4]
            elif name in ("plum", "cherry"):
                d = math.hypot(u / layers[2][2], v / (tall / 2))
                if d < .42: col = WOOD[3] if rng.random() < .7 else WOOD[2]
                elif d < .52: col = c[1]
                elif d > .8: col = c[1]
            else:
                core = 0 if name == "apple" else 5
                d = math.hypot(u / 5, (v - core) / 5)
                if .85 < d < 1.05: col = c[1]
                if abs(abs(u) - 2) < 1.1 and abs(v - core) < 2: col = WOOD[1]
            if abs(u) > r - 1.4 or py < 1 or py > tall - 2: col = s[2]
            img.putpixel((px, py), col)
    return img


def item_fruit(name):
    img, c = new(), FRUIT[name]["skin"]
    P = pal(c)
    if name == "pear":
        i, l = union(ball(7.5, 10.4, 5, 4.7), ball(8.5, 6, 2.9, 3.6))
        shade(img, i, l, c)
        for x, y in ((10, 11), (10, 10), (11, 9), (9, 12)): img.putpixel((x, y), (205, 140, 62, 255))
        for x, y in ((6, 12), (8, 9), (5, 9)): img.putpixel((x, y), c[1])
        dots(img, "..x\n.xy\n.x.", (8, 0), P)
        dots(img, ".bbb.\nbcddb\n.bcb.", (10, 1), P)
    elif name == "plum":
        shade(img, *ball(7.5, 9, 5.4, 5.6), c)
        for y in range(5, 14): img.putpixel((9 + (1 if 6 < y < 12 else 0), y), c[1])
        for x, y in ((5, 6), (4, 7), (5, 7)): img.putpixel((x, y), c[4])
        dots(img, "..x\n.xy\n.x.", (7, 1), P)
        dots(img, ".bbb.\nbdecb\n.bbb.", (9, 1), P)
    elif name == "orange":
        shade(img, *ball(7.8, 9, 5.9, 5.8), c)
        for x, y in ((8, 7), (6, 11), (10, 10), (4, 9), (9, 13), (11, 7)): img.putpixel((x, y), c[1])
        dots(img, ".b.b.\nbcxcb\n.bcb.", (6, 2), P)
        dots(img, ".bbb.\nbdecb\n.bbb.", (9, 0), P)
    elif name == "lemon":
        def ins(x, y):
            u, v = ((x - 7.7) + (y - 8.6)) / 1.414, ((y - 8.6) - (x - 7.7)) / 1.414
            return (u / 5.4) ** 2 + (v / 4.6) ** 2 <= 1 or (abs(v) < 1.5 and abs(u) < 7.2)
        shade(img, ins, ball(7.7, 8.6, 6, 6)[1], c)
        for x, y in ((8, 6), (6, 9), (10, 9), (9, 12)): img.putpixel((x, y), c[1])
        dots(img, ".bbb.\nbdecb\n.bbb.", (3, 1), P)
        dots(img, "w", (2, 2), P)
    elif name == "cherry":
        dots(img, """
.......cb.......
......cbdbbbb...
.....cb.cdeddb..
....cb..cbdccb..
....c....cbbb...
...cb....cb.....
...c......c.....
...c......c.....""", (0, 0), P)
        shade(img, *ball(4.5, 11, 3.6, 3.6), c)
        shade(img, *ball(11, 11.5, 3.6, 3.6), c)
        for x, y in ((3, 9), (10, 10)): img.putpixel((x, y), c[4])
    return img


def item_slice(name):
    img, c, s = new(), FRUIT[name]["flesh"], FRUIT[name]["skin"]
    P = pal(c)
    if name in ("orange", "lemon"):
        # half a wheel, flat side up
        cx, cy, R = 8, 4.2, 7.6
        for y in range(16):
            for x in range(16):
                u, v = x + .5 - cx, y + .5 - cy
                d = math.hypot(u, v)
                if v < 0 or d > R: continue
                a = math.degrees(math.atan2(v, u))
                col = c[3] if (d < 4 and a > 90) else c[2]
                if min(abs(a - q) for q in (45, 90, 135)) < 5.5 + 9 / max(d, 1) * .5: col = CREAM[4]
                if v < 1: col = CREAM[3]
                if d > R - 2: col = CREAM[4]
                if d > R - 1.1: col = s[2] if a > 60 else s[1]
                if d < 1.2: col = CREAM[4]
                img.putpixel((x, y), col)
        for x in range(16):  # shadow under the rind
            ys = [y for y in range(16) if img.getpixel((x, y))[3]]
            if ys and max(ys) < 15: img.putpixel((x, max(ys) + 1), s[0])
        for q in ((5, 7), (11, 7), (7, 9)): img.putpixel(q, c[4])
    elif name == "apple":
        i, l = (lambda x, y: math.hypot(x - 8, y - 3.5) <= 8.2 and y > 4 + abs(x - 8) * .05), (lambda x, y: .95 - math.hypot(x - 7, y - 4) * .055)
        shade(img, i, l, c)
        for y in range(16):
            for x in range(16):
                d = math.hypot(x + .5 - 8, y + .5 - 3.5)
                if img.getpixel((x, y))[3] and d > 6.7: img.putpixel((x, y), s[2] if x < 9 else s[1])
                if img.getpixel((x, y))[3] and d > 7.6: img.putpixel((x, y), s[0])
        dots(img, "x.x\nw.w", (7, 6), P)
        dots(img, "1111", (6, 4), P)
    elif name == "pear":
        i, l = union(ball(7.5, 10, 5.2, 5), ball(8, 5, 2.9, 3.9))
        shade(img, i, lambda x, y: l(x, y) * .5 + .5, [s[1]] + c[1:])
        for y in range(16):
            for x in range(16):
                if img.getpixel((x, y)) == c[1]: img.putpixel((x, y), s[2])
        dots(img, ".1.\n1x1\n1w1\n.1.", (5, 8), P); dots(img, ".1.\n1x1\n1w1\n.1.", (8, 8), P)
        dots(img, ".x\nxy", (8, 0), P)
    elif name == "plum":
        shade(img, *ball(7.8, 8.4, 6.4, 5.8), s)
        i, _ = ball(7.5, 7.8, 5.2, 4.6)
        shade(img, i, lambda x, y: .9 - abs(y - 5) * .08, c, outline=False)
        shade(img, *ball(7.6, 8.2, 2.5, 2.2), ramp("5e1f1e 7d302a 9c4632 b9603c c97a4a"))
    elif name == "cherry":
        for cx, cy in ((4.8, 6), (10.8, 9.8)):
            shade(img, *ball(cx, cy, 4.2, 4), s)
            shade(img, ball(cx, cy, 3, 2.8)[0], lambda x, y: .75 - (y - cy) * .1, c, outline=False)
            dots(img, ".0.\n000\n.0." if cx > 8 else ".0.\n000\n.0.", (int(cx) - 1, int(cy) - 1), P)
    return img


def item_seeds(name):
    img = new()
    if name in ("plum", "cherry"):
        c = ramp("4a2c18 7a4e2c a87546 cb9a63 e8c48e")
        r = (5.6, 4.7) if name == "plum" else (3, 2.8)
        for cx, cy in (((8, 8),) if name == "plum" else ((5, 6), (10.6, 10.2))):
            shade(img, *ball(cx, cy, *r), c)
            for k in range(-int(r[0]) + 2, int(r[0]) - 1): img.putpixel((int(cx) + k, int(cy) + (1 if abs(k) < 2 else 0)), c[1])
        return img
    c = {"apple": ramp("26120b 4a2413 733a1e 9a5530 c98556"), "pear": ramp("17110d 33261b 52402d 77603f a88d61"),
         "orange": ramp("7d6a3b b9a468 dccb93 f0e4ba fffbe4"), "lemon": ramp("8a7a3e c4b56c e4d998 f5eec2 fffdea")}[name]
    P = {str(i): v for i, v in enumerate(c)}
    a = "..00\n.0340\n03420\n02210\n.000."
    b = "00..\n0430.\n02430\n01220\n.000."
    for t, at in ((a, (2, 2)), (b, (9, 1)), (b, (3, 9)), (a, (9, 8))): dots(img, t, at, P)
    return img


def item_jam(name):
    img, c = new(), FILL[name]
    P = pal(c, g=GLASS[0], h=GLASS[1], i=GLASS[2], j=GLASS[3], k=GLASS[4], r=FRUIT[name]["leaf"][1], s=FRUIT[name]["leaf"][3], t=FRUIT[name]["leaf"][2], q=CREAM[0], u=CREAM[2], v=CREAM[4])
    dots(img, """
....rrrrrrr....
...rsstsstsr...
..rstsstsstsr..
...rrtrrrtrr...
....qvuvuvq....
...ghiiiiihg...
..g3k3333322g..
..g4k3333222g..
..g3k3qqqq22g..
..g3k2qvvu21g..
..g3k2qvuu21g..
..g332qqqq11g..
..g2222221110g.
...g11111100g..
....ggggggg....""".replace("0g.\n", "0g.\n"), (0, 0), P)
    img.putpixel((13, 12), (0, 0, 0, 0)); img.putpixel((12, 12), GLASS[0]); img.putpixel((12, 13), (0, 0, 0, 0)); img.putpixel((11, 13), GLASS[0])
    # the fruit on the label
    for x, y in ((7, 10), (8, 10), (9, 10)): img.putpixel((x, y), FRUIT[name]["skin"][3 if x == 7 else 2])
    img.putpixel((8, 9), FRUIT[name]["leaf"][2])
    return img


def item_juice(name):
    img, c = new(), FILL[name]
    if name == "pear": c = ramp("8a7c2c c4b750 e2d980 f2edb0 fdfbe0")
    P = pal(c, g=GLASS[0], h=GLASS[1], i=GLASS[2], j=GLASS[3], k=GLASS[4], m=rgb("d8504a"), n=rgb("f6f2ea"))
    dots(img, """
.........mn....
........nm.....
........mn.....
..ghhhhhnhhg...
..gjiiiimiig...
..gk4444m43g...
..gk3333n32g...
...gk333m2g....
...gk333321g...
...gk33222g....
...gk32221g....
...g332211g....
....g22111g....
....ghhhhg.....
....gggggg.....""", (1, 0), P)
    img.putpixel((12, 8), (0, 0, 0, 0)); img.putpixel((11, 8), GLASS[0]); img.putpixel((11, 12), (0, 0, 0, 0)); img.putpixel((10, 12), GLASS[0])
    # a slice on the rim
    s, f = FRUIT[name]["skin"], FRUIT[name]["flesh"]
    dots(img, ".00.\n0230\n0220\n.00.", (1, 1), {"0": s[2], "2": f[2], "3": f[4]})
    return img


def pie_tiles(name):
    c = FILL[name]
    rng = random.Random(name + "pie")
    top, inner = new(), new()
    for y in range(16):
        for x in range(16):
            top.putpixel((x, y), c[2 if rng.random() < .55 else 3 if rng.random() < .55 else 1])
            if y == 15 or y < 12: k = CRUST[2 if rng.random() < .6 else 1]
            else: k = c[((3, 4, 2, 3), (2, 3, 1, 2), (1, 2, 1, 2))[min(y - 12, 2)][x % 4 if y % 2 else (x + 2) % 4]]
            inner.putpixel((x, y), k)
    for _ in range(9):  # glossy pieces of fruit
        x, y = rng.randrange(3, 12), rng.randrange(3, 12)
        for dx, dy, k in ((0, 0, 4), (1, 0, 3), (0, 1, 3), (1, 1, 1)): top.putpixel((x + dx, y + dy), c[k])
    return top, inner


def pie_crust():
    img, rng = new(), random.Random("crust")
    for y in range(16):
        for x in range(16):
            k = 3 if rng.random() < .82 else 2
            if y >= 13: k = (3, 2, 1)[y - 13] if rng.random() < .8 else 2
            if x in (2, 13) or y == 2: k = 3 if (x + y) % 3 else 4
            img.putpixel((x, y), CRUST[k])
    return img


def item_pie(name):
    img, c, rng = new(), FILL[name], random.Random(name + "ip")
    i, _ = ball(8, 8.4, 7.4, 5.4)
    shade(img, lambda x, y: i(x, y) or i(x, y - 2), lambda x, y: .35 if not i(x, y) else .9 - (x + y) * .018, CRUST)
    j, _ = ball(8, 7.9, 5.6, 3.7)
    for y in range(16):
        for x in range(16):
            if j(x + .5, y + .5):
                strip = (x + y) % 4 == 0 or (x - y) % 5 == 0
                img.putpixel((x, y), CRUST[3] if strip else c[2 if rng.random() < .6 else 3 if rng.random() < .5 else 1])
    return img


def item_pie_slice(name):
    img, c = new(), FILL[name]
    P = pal(c, g=CRUST[0], h=CRUST[1], i=CRUST[2], j=CRUST[3], k=CRUST[4])
    dots(img, """
..........ggg..
........ggjkjg.
......gg3ikjhg.
.....gj234ijhg.
...gg34j32iihg.
..gj2332j3ihg..
.g3234j332ihg..
gjj3323ji2hhg..
g2122332i2hg...
ghh12221122hg..
.gghhh121122g..
...ggghhhhhg...
......ggggg....""", (1, 2), P)
    return img


def item_toast():
    img = new()
    c = ramp("6d4420 a8733a d19c58 e8bf7e f7dba6")
    dots(img, """
...0000..000...
..034430034300.
.03jkkjjjkkj30.
.03kljjkjjjj20.
.03jjjjjlkjj20.
..03jkjjjjj20..
..03jjjkjjj20..
..03jljjjjj20..
..03jjjjkjm20..
..03kjjjjmm20..
..03jjjmmmm20..
..0322222222 0..""".replace(" ", ""), (0, 1), {"0": c[0], "2": c[2], "3": c[3], "4": c[4], "j": rgb("b32638"), "k": rgb("dc5358"), "l": rgb("f7a8a0"), "m": rgb("7d1526")})
    for x in range(2, 13):
        if img.getpixel((x, 12))[3]: img.putpixel((x, 13), c[0])
    return img


def item_dried():
    img = new()
    for cx, cy, c in ((5, 5.4, ramp("7a4418 b06c2a d2934a e6b571 f5d6a0")), (11, 6.4, ramp("8a5a10 c08a24 dcb04a eccb77 faeab4")), (7.6, 11, ramp("5c2320 8c3d33 b05f4a cc866a e8b598"))):
        shade(img, *ball(cx, cy, 4.3, 3.8), c)
        for x, y in ((0, 0), (-1, 0), (0, -1), (-1, -1)): img.putpixel((int(cx) + x, int(cy) + y), c[0])
        img.putpixel((int(cx) - 2, int(cy) + 1), c[4])
    return img


# ---------------------------------------------------------------- everything

def flat(name): save(f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": NS + "item/" + name}})


def main():
    lang = {"itemGroup.wildorchard": "Wild Orchard", "item.wildorchard.dried_fruit": "Dried Fruit", "item.wildorchard.jam_toast": "Jam Toast"}
    for name, f in FRUIT.items():
        Name, item = name.capitalize(), f["item"]
        store(skin(name, f["skin"]), "block/" + name)
        store(skin(name, f["raw"], True), f"block/{name}_unripe")
        store(flower(f["petal"], name), f"block/{name}_blossom")
        store(flesh(name), f"block/{name}_flesh")
        save(f"models/block/{name}_blossom.json", blossom(name))
        save(f"models/block/{name}_fruitlet.json", hanging(name, name + "_unripe", .5))
        save(f"models/block/{name}_unripe.json", hanging(name, name + "_unripe", .8))
        save(f"models/block/{name}_ripe.json", hanging(name, name, 1))
        turned = lambda m: [{"model": NS + "block/" + m, "y": y} if y else {"model": NS + "block/" + m} for y in (0, 90, 180, 270)]
        save(f"blockstates/hanging_{item}.json", {"variants": {f"age={i}": turned(f"{name}_{s}") for i, s in enumerate(("blossom", "fruitlet", "unripe", "ripe"))}})
        for i in range(4): save(f"models/chopping_board/{name}/{i}.json", on_board(name, i))
        seeds = name + ("_pit" if name in ("plum", "cherry") else "_seeds")
        things = {f["slice"]: item_slice(name), seeds: item_seeds(name), name + "_jam": item_jam(name)}
        lang[f"item.wildorchard.{f['slice']}"] = "Pitted Cherries" if name == "cherry" else Name + " Slice"
        lang[f"item.wildorchard.{seeds}"] = Name + (" Pit" if seeds.endswith("pit") else " Seeds")
        lang[f"item.wildorchard.{name}_jam"] = Name + " Jam"
        lang[f"block.wildorchard.hanging_{item}"] = item.capitalize()
        lang[f"block.wildorchard.{name}_tree_leaves"] = Name + " Tree Leaves"
        lang[f"block.wildorchard.{name}_sapling"] = Name + " Tree Sapling"
        if name != "apple":
            juice = "lemonade" if name == "lemon" else name + "_juice"
            things.update({item: item_fruit(name), juice: item_juice(name), name + "_pie": item_pie(name), name + "_pie_slice": item_pie_slice(name)})
            lang[f"item.wildorchard.{item}"] = item.capitalize()
            lang[f"item.wildorchard.{juice}"] = "Lemonade" if name == "lemon" else Name + " Juice"
            lang[f"block.wildorchard.{name}_pie"] = Name + " Pie"
            lang[f"item.wildorchard.{name}_pie_slice"] = "Slice of " + Name + " Pie"
            top, inner = pie_tiles(name)
            store(top, f"block/{name}_pie_filling"); store(inner, f"block/{name}_pie_inner")
            v = {}
            for b in range(4):
                save(f"models/block/{name}_pie_{b}.json", pie(name, b))
                for d, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)): v[f"bites={b},facing={d}"] = {"model": NS + f"block/{name}_pie_{b}", "y": y}
            save(f"blockstates/{name}_pie.json", {"variants": v})
        for n, img in things.items(): store(img, "item/" + n); flat(n)
    store(pie_crust(), "block/pie_crust")
    for n, img in (("dried_fruit", item_dried()), ("jam_toast", item_toast())): store(img, "item/" + n); flat(n)
    import art_foliage, art_guests
    art_foliage.main(lang)
    art_guests.main(lang)
    save("lang/en_us.json", dict(sorted(lang.items())))


if __name__ == "__main__":
    import art  # art_guests adds its shapes to this very module
    art.main()
