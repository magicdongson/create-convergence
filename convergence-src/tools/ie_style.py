#!/usr/bin/env python3
"""Immersive Engineering in the materials of Create, as Ashen draws them.

restyle()  every pixel is sorted by what it is made of (steel, treated wood, copper, brass, cloth) and takes the nearest shade of that
           material: Create's steel with Ashen's warm light end, Ashen's brown for the wood, Ashen's orange copper, Create's brass.
           Fire, lamps, coloured in and out marks and red paint keep their colour. Shapes and shading stay the mod's.
           extend_ashen.py calls it, so the result is in the bundle.
draw()     our own pixels: the engineering blocks and crates as casings with a frame, and from ie_metals.py every ingot, nugget, plate, dust,
           raw ore, rod, wire, wire coil, storage block and sheetmetal, one drawing per kind and one row of shades per metal.
           python3 tools/ie_style.py     writes them into the "Convergence Fixes" pack.
"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image

RAMPS = {  # dark to light
    "steel": "17171a 212024 29282c 313033 3b3a3d 444343 4d4d4d 575555 625f5f 6f6d6d 7d7b79 8b8885 9a9691 aaa59f bdb8b1 d4cfc7",
    "wood": "17100d 221711 2e1e17 3b271d 482f23 54382a 614232 6e4d3a 7d5a44 8d6950 a07d61 b69679",
    "copper": "2f140d 4a1d12 682a19 793621 8e4929 a25c36 ae6a3d bc7f4c ca965b d8b27a e6cf9f",
    "aluminum": "1d2223 2b3233 3c4446 4a5557 596567 6a7776 7b8786 8b9795 9ba7a4 abb5b1 bac3be cbd2cc dbe1da",
    "belt": "17160f 1d1c1a 232220 2d2b28 312f2b 3d3931 49453d 545149 666259 7a766b",
    "cloth": "4d4235 655845 7f705a 99896f b3a287 c7b89c d7cab0 e4dac4",
    "brass": "3e2a1e 543a2e 6a4e38 795945 8f7050 a3895e b69d69 c7b379 d7ca92 e6dcb0",
}
RAMPS = {k: np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in v.split()], float) for k, v in RAMPS.items()}
W = np.array([.299, .587, .114])
COPPERY = re.compile(r"copper|coil_lv|electromagnet|constantan")   # brown is a shadow here, not wood
BELT = re.compile(r"block/conveyor/")
# things that are what they are: ores and other metals, bricks, dyes, plants, pictures and screens
KEEP = re.compile(r"ore_|/raw_|sheetmetal_(?!iron|steel|copper|gold)|storage_(?!steel|copper)|ge_uranium|brick|alloy_smelter|blast_furnace|coke_oven|furnace_advanced|stone_decoration|hemp|fluid/|shader|"
                  r"icon_|warning_sign|blueprint|balloon|glass|insulat|bannerpattern|manual|dust_|(ingot|nugget|plate|wire|stick|rod)_(?!steel|iron)|seed|fiber|fabric|cloth|slag|coke|coal|"
                  r"bucket|jerrycan|potion|bullet|casing|shell|mob_effect|entity/|gui/|villager|illager|wolf|misc/|festive|creative|siren|flare|toolbox|graphite|duroplast|cushion|_layer|item/white|fake_icon", re.I)


LIT = re.compile(r"_on$|fire|active|lantern|cagelamp|floodlight|heater|furnace|smelter|oven|preheater|electric|capacitor|turret|machine_interface|teslacoil|charging")
CLOTH = re.compile(r"balloon|windmill|glider|sail|banner_pattern|cushion|stripcurtain|hemp_fabric|survey|maintenance|paper|chunk_loader|logic_unit|timer|sawmill")
BRICKS = re.compile(r"multiblocks/(alloy_smelter|blast_furnace(?!_pre)|coke_oven)")
RAW = {"block/metal/raw_aluminum": "4a211a 6b3426 8c4c38 a9664b c08769", "block/metal/raw_lead": "1b1e2a 2a2d3e 3a3f54 4d5369 686e84",
       "block/metal/raw_nickel": "33362b 4d5143 696d59 898d75 aaad95", "block/metal/raw_silver": "3b4450 5d6973 818e96 a5b1b6 c8d1d2", "block/metal/raw_uranium": "1e2a1c 34462c 4a5f3c 667a3c 8f9a48"}


MASKED = re.compile(r"scaffolding$|quoin_overlay")     # their models name a tint that nothing uses, so the build took them for masks
MODELS = re.compile(r"assets/immersiveengineering/textures/models/(?!shaders/|armor/|white|earmuffs|blueprint|bullet)")      # windmill, water wheel, wall mounts, carts


def wants(rel):
    """Whether restyle() has something to say about this picture."""
    if rel.startswith(("gui/", "entity/")): return False
    return any(q.search(rel) for q in (BRICKS, CLOTH, MASKED)) or rel in RAW or not KEEP.search(rel)


def hsv(rgb):
    mx, mn = rgb.max(-1), rgb.min(-1)
    d = mx - mn
    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    dd = np.maximum(d, 1e-6)
    h = np.where(mx == r, (g - b) / dd % 6, np.where(mx == g, (b - r) / dd + 2, (r - g) / dd + 4)) * 60
    return h, d / np.maximum(mx, 1e-6), mx, d


def material(rgb):
    """0 leave, 1 steel, 2 wood, 3 copper, 4 brass; rgb is 0..1, from the mod's own picture."""
    h, s, mx, d = hsv(rgb)
    m = np.zeros(mx.shape, int)
    warm = (h < 58) | (h > 350)
    m[(s < .17) | (d < .05) | ((h > 150) & (h < 260) & (s < .30))] = 1
    left = (m == 0) & warm
    m[left & (h < 48) & (s < .80) & (mx < .56)] = 2
    m[left & (h < 28) & (s < .72) & (mx >= .56)] = 3
    m[left & (h >= 28) & (mx >= .5)] = 4
    m[left & (h < 12) & (s > .72)] = 0          # redstone and paint
    m[left & ((h < 7) | (h > 345)) & (s > .45) & (mx > .3)] = 0      # paint
    return m


def plain(rgb, colour=.7):
    L = (rgb @ W)[..., None]
    return np.clip(L * .77 + .05 + (rgb - L) * colour, 0, 1)


def restyle(a, rel):
    """The picture (RGBA array) in its new materials, or None if it should stay in Ashen's plain grading."""
    rgb = a[..., :3] / 255.0
    op = a[..., 3] > 5
    if not op.any():
        return None
    h, s, mx, _ = hsv(rgb)
    out = a.copy()
    put = lambda at, v: out.__setitem__((at, slice(0, 3)), (v[at] * 255 + .5).astype(np.uint8))
    glow = op & (s > .74) & (mx > .82) if LIT.search(rel) else np.zeros(op.shape, bool)
    if rel in RAW:                          # the block in the shades of its ore
        ramp = np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in RAW[rel].split()], float)
        L = rgb @ W
        lo, hi = np.percentile(L[op], (4, 96))
        out[op, :3] = ramp[np.clip(((L[op] - lo) / (hi - lo) * .78 + .16) * len(ramp), 0, len(ramp) - 1).astype(int)].astype(np.uint8)
        return out
    if BRICKS.search(rel) or "quoin" in rel:                  # lit and unlit in the same bricks, the fire stays fire
        fire = op & (s > .6) & (mx > .55) & (h < 60) & rel.endswith("_on")
        put(op, plain(rgb))
        put(fire, np.clip(rgb * .92 + .02, 0, 1))
        return out
    if KEEP.search(rel) and not CLOTH.search(rel):
        return None
    m = material(rgb) * op
    lum = (rgb @ W) * 255 * .80 + 12
    if COPPERY.search(rel):
        m[m == 2] = 3
    if CLOTH.search(rel):                   # canvas and paper are cream, not steel or brass
        m[op & (mx > .62) & (s < .36)] = 5
    m[glow] = 0
    belt = bool(BELT.search(rel))
    put(op, plain(rgb))
    put(glow, np.clip(rgb * .90 + .02, 0, 1))
    for i, k in enumerate(("steel", "wood", "copper", "brass", "cloth"), 1):
        at = m == i
        if at.any():
            ramp = RAMPS["belt" if belt and k in ("wood", "copper") else "aluminum" if k == "steel" and "alumin" in rel else k]
            out[at, :3] = ramp[np.abs(lum[at][:, None] - (ramp @ W)[None]).argmin(1)].astype(np.uint8)
    return out


# ------------------------------------------------------------------ our own blocks
def hexes(s):
    return [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in s.split()]


ANDESITE = hexes("3a3937 4b4a48 585654 6a6765 7d7b79 8e8b87 a39e98 b5b0a8")
IRON = hexes("242327 313033 3b3a3d 444343 525252 5e5a5a 6f6d6d 82807f")
BRASS = hexes("3e2a1e 5e4337 82624f a3895e c9b780")
DARKWOOD = hexes("221711 2e1e17 35231a 3f2a20 4b3226")
OCHRE = hexes("46321c 553a1f 614b2e 70522e 7a5a34 886539")
BEAM = hexes("33221a 482f23 54382a 654536 73513e 84604a")
COPPER = hexes("682a19 793621 a25c36 ae6a3d ca965b")
PIT = hexes("0e0d0f 17161a 201f22")
RED = hexes("4a1216 7a1a1f a8252a d8473f")


class Tile:
    def __init__(self, seed):
        self.p = np.zeros((16, 16, 4), np.uint8)
        self.r = np.random.default_rng(seed)

    def put(self, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            self.p[y, x] = (*c, 255)

    def box(self, x0, y0, x1, y1, cols):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, cols[self.r.integers(len(cols))] if isinstance(cols, list) else cols)

    def frame(self, c, dark, mid, lit, w=2):
        """A casing's rim: light from the top left, an edge outside and a shadow inside."""
        for y in range(16):
            for x in range(16):
                e = min(x, y, 15 - x, 15 - y)
                if e >= w:
                    continue
                low = x == 15 - e or y == 15 - e
                if e == 0:
                    v = dark if low else mid
                else:
                    v = mid if low else lit
                self.put(x, y, c[max(0, min(len(c) - 1, v + int(self.r.integers(-1, 2)) * (self.r.random() < .35)))])
        for x, y in ((0, 15), (15, 0)):
            self.put(x, y, c[mid - 1])

    def shade_in(self, c, w=2):
        for i in range(w, 16 - w):
            self.put(i, w, c)
            self.put(w, i, c)

    def rows(self, rows, key, x0=0, y0=0):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in key:
                    self.put(x0 + x, y0 + y, key[ch])

    def rivets(self, light, dark, at=2):
        for x in (at, 15 - at):
            for y in (at, 15 - at):
                self.put(x, y, light)
                self.put(x + 1 if x < 8 else x, y + 1 if y < 8 else y, dark) if at < 2 else None


# 12x12 insides. a..f: wheel, dark to light; s..u: shaft; . pit
LIGHT = """
..cb....b...
.cedc..cec..
bdeedbbdedb.
cee.edcd.dc.
bdeeddbdedb.
.bddbttcdc..
..cbssuutb..
.....bbssttu
..bdb.bccb..
.bdedbcdedc.
.cd.dcde.edc
.bdedbcdedc.""".split()
HEAVY = """
.bccb...bc..
bdeedb.cdd.b
cde.edccddc.
cd...dd.ddcb
cde.edccddc.
bdeedb.bcb..
.bccbttttttt
...sssuuuuuu
.bcb.sssssss
bdddb..bccb.
cd.dc.bde.db
bdddb.cd..dc""".split()
TRACE = """
............
.rrrrr.rrrr.
.r...r.r..r.
.r.gghhgg.r.
...ghiihg.rr
rr.hiwwih...
.r.hiwwih.r.
.r.ghiihg.r.
.r.gghhgg.r.
.r..r..r..r.
.rrrr..rrrr.
............""".split()


def inner(t, rows, wheel, shaft):
    t.box(2, 2, 13, 13, PIT[1:])
    t.rows(rows, {**dict(zip("abcde", wheel)), **dict(zip("stu", shaft))}, 2, 2)
    t.shade_in(PIT[0])


def light_engineering():
    t = Tile(1)
    t.frame(ANDESITE, 2, 4, 6)
    inner(t, LIGHT, OCHRE[:5], IRON[3:6:1])
    return t


def heavy_engineering():
    t = Tile(2)
    t.frame(IRON, 0, 2, 5)
    inner(t, HEAVY, IRON[1:6], [BRASS[1], BRASS[2], BRASS[4]])
    for x in (1, 14):
        for y in (1, 14):
            t.put(x, y, BRASS[3])
    return t


def rs_engineering():
    t = Tile(3)
    t.frame(IRON, 1, 3, 6)
    t.box(2, 2, 13, 13, PIT[1:])
    t.rows(TRACE, {"r": RED[1], "g": BRASS[1], "h": BRASS[3], "i": RED[1], "w": RED[3]}, 2, 2)
    t.shade_in(PIT[0])
    return t


def generator():
    t = Tile(4)
    t.frame(IRON, 0, 2, 5)
    t.box(2, 2, 13, 13, PIT[1])
    for y in range(3, 13):
        row = [COPPER[1], COPPER[3], COPPER[2]][(y - 3) % 3]
        for x in range(3, 13):
            t.put(x, y, COPPER[max(0, COPPER.index(row) - (x > 10) - (x == 3))])
    for x in (3, 12):
        for y in (3, 12):
            t.put(x, y, BRASS[4])
    t.shade_in(PIT[0])
    return t


def radiator():
    t = Tile(5)
    t.frame(IRON, 0, 2, 5)
    for x in range(2, 14):
        for y in range(2, 14):
            t.put(x, y, [IRON[5], IRON[2], PIT[0]][(x - 2) % 3])
    for y in (4, 11):
        for x in range(2, 14):
            t.put(x, y, COPPER[2] if (x - 2) % 3 < 2 else COPPER[0])
    t.shade_in(PIT[0])
    return t


def planks(t, x0, y0, x1, y1, cols, size=3):
    for y in range(y0, y1 + 1):
        seam = (y - y0) % size == size - 1
        for x in range(x0, x1 + 1):
            t.put(x, y, cols[0] if seam else cols[min(len(cols) - 1, 2 + (y - y0) % size + int(t.r.random() < .3))])


def basic_engineering():
    t = Tile(6)
    t.frame(ANDESITE, 2, 4, 6)
    planks(t, 2, 2, 13, 13, DARKWOOD, 4)
    t.shade_in(DARKWOOD[0])
    return t


def crate():
    t = Tile(7)
    t.frame(BEAM, 0, 2, 4)
    planks(t, 2, 2, 13, 13, DARKWOOD, 4)
    for i in range(2, 14):
        for d, c in ((0, BEAM[3]), (1, BEAM[1])):
            t.put(i, 15 - i + d if 2 <= 15 - i + d <= 13 else 15 - i, c)
    t.shade_in(DARKWOOD[0])
    return t


def reinforced_crate():
    t = Tile(8)
    t.frame(IRON, 0, 2, 5)
    planks(t, 2, 2, 13, 13, DARKWOOD, 4)
    for i in range(2, 14):
        t.put(i, 7, IRON[5]), t.put(i, 8, IRON[2])
        t.put(7, i, IRON[5]), t.put(8, i, IRON[2])
    t.box(6, 6, 9, 9, IRON[3])
    t.box(7, 7, 8, 8, BRASS[3])
    t.shade_in(DARKWOOD[0])
    for x in (1, 14):
        for y in (1, 14):
            t.put(x, y, IRON[7])
    return t


DRAWN = {"metal_decoration/light_engineering": light_engineering, "metal_decoration/heavy_engineering": heavy_engineering, "metal_decoration/redstone_engineering": rs_engineering,
         "metal_decoration/generator": generator, "metal_decoration/radiator": radiator, "wooden_decoration/basic_engineering": basic_engineering,
         "wooden_device/crate": crate, "wooden_device/reinforced_crate": reinforced_crate}


def draw(into):
    into = os.path.abspath(into)
    if os.name == "nt":
        into = "\\\\?\\" + into          # paths longer than 260 characters
    for name, f in DRAWN.items():
        p = os.path.join(into, "assets", "immersiveengineering", "textures", "block", *f"{name}.png".split("/"))
        os.makedirs(os.path.dirname(p), exist_ok=True)
        Image.fromarray(f().p, "RGBA").save(p, optimize=True)
    import ie_metals
    ie_metals.draw(into)


if __name__ == "__main__":
    draw(sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../minecraft/resourcepacks/Convergence Fixes"))
