"""Draws the zebra coats, foals, spawn egg and handbook portrait. usage: python3 art.py   (writes res/assets; own art, nothing copied)
The stripes are worked out in the space of the model and then put on the texture, so they run on over the edges of the boxes.
BOXES are the sizes and texture corners of the shapes Better Horses uses for its Przewalski's horse and its small foals:
part: (parent, pivot, [(texture corner, from, size)]). A second box over the first one carries spots or socks and stays empty here."""
import math, os, random
from PIL import Image

ADULT = {
    "body": (None, (0, 7, 0), [((0, 0), (-5, -5, -11), (10, 10, 20))]),
    "neck": ("body", (0, -4, -9), [((60, 0), (-2, -9, -3), (4, 12, 6))]),
    "head": ("neck", (0, -6, -1), [((26, 46), (-2.5, -5, -4), (5, 5, 7))]),
    "snout": ("head", (0, -3, -4), [((88, 46), (-1.5, -1, -5), (3, 4, 5))]),
    "ear_l": ("head", (1, -5, 3), [((120, 46), (-.45, -3, -1), (2, 3, 1))]),
    "ear_r": ("head", (-1, -5, 3), [((0, 59), (-1.55, -3, -1), (2, 3, 1))]),
    "mane_top": ("head", (0, -3, 3), [((112, 46), (-1, -3, 0), (2, 3, 2))]),
    "mane": ("neck", (0, 0, 3), [((16, 46), (-1, -9, -1), (2, 12, 3)), ((70, 30), (0, -9, 2), (0, 12, 4)), ((104, 46), (0, -12, 1), (0, 3, 4))]),
    "tail": ("body", (0, -3, 9), [((56, 30), (-1.5, 0, 0), (3, 10, 4)), ((74, 46), (-1.5, 10, 0), (3, 6, 4))]),
    "leg_fr": (None, (-3, 23, -8.9), [((96, 0), (-2, -11, -2), (4, 12, 4))]),
    "leg_fl": (None, (3, 23, -8.9), [((80, 0), (-2, -11, -2), (4, 12, 4))]),
    "leg_br": (None, (-3, 23, 8), [((36, 30), (-2, -16, -4), (4, 8, 6)), ((94, 30), (-2, -8, -2), (4, 9, 4))]),
    "leg_bl": (None, (3, 23, 8), [((16, 30), (-2, -16, -4), (4, 8, 6)), ((78, 30), (-2, -8, -2), (4, 9, 4))]),
}
FOAL = {
    "body": (None, (0, 13, 0), [((13, 39), (-3, -3, -4), (6, 5, 11))]),
    "neck": ("body", (0, -1, -2.5), [((18, 17), (-1, -7, -2), (2, 8, 4))]),
    "head": ("neck", (0, -5, -1.5), [((0, 17), (-2, -4, -2.5), (4, 4, 5)), ((34, 0), (-1, -4.5, -1.5), (2, 2, 4))]),
    "snout": ("head", (0, -2, -2.5), [((36, 27), (-1, -1, -3), (2, 3, 3))]),
    "ear_l": ("head", (1, -3.5, 2.5), [((34, 14), (-.25, -2, -1), (1, 2, 1))]),
    "ear_r": ("head", (-1, -3.5, 2.5), [((20, 37), (-.75, -2, -1), (1, 2, 1))]),
    "mane_top": ("head", (0, -1.5, 2.5), [((16, 37), (-.5, -3, 0), (1, 3, 1))]),
    "mane": ("neck", (0, -.5, 2), [((36, 33), (-.5, -7, 0), (1, 9, 1))]),
    "tail": ("body", (0, -1, 7), [((0, 26), (-1, -1, 0), (2, 7, 2)), ((0, 38), (-1, 6, 0), (2, 3, 2))]),
    "leg_fr": (None, (-2, 23, -3), [((30, 17), (-1, -8, -1), (2, 9, 2))]),
    "leg_fl": (None, (2, 23, -3), [((28, 29), (-1, -8, -1), (2, 9, 2))]),
    "leg_br": (None, (-2, 23, 7), [((8, 34), (-1, -5, -1), (2, 6, 2)), ((18, 29), (-1, -10, -2), (2, 5, 3))]),
    "leg_bl": (None, (2, 23, 7), [((34, 6), (-1, -5, -1), (2, 6, 2)), ((8, 26), (-1, -10, -2), (2, 5, 3))]),
}
# stripe width, white, black, brown between the stripes, white belly, stripes down the legs
COATS = {
    "plains": dict(step=4.6, white=(233, 229, 218), black=(33, 29, 30), shadow=(196, 178, 152), belly=False, legs=1.0),
    "mountain": dict(step=3.9, white=(240, 236, 226), black=(24, 22, 25), shadow=None, belly=True, legs=1.0),
    "grevy": dict(step=2.9, white=(236, 231, 222), black=(44, 36, 34), shadow=None, belly=True, legs=1.0),
}

VARIANTS = 24  # of every coat; Zebras.VARIANTS has the same number


def variant(c, i):
    """One zebra's own stripes. Number 0 is the coat as it was drawn first. What makes the kind (white belly, width of the stripes, brown between them) moves only a little,
    so that a mountain zebra stays one; where the stripes lie, how they bend, fork and break off is each animal's own."""
    c = dict(dict(seed=3, bend=.16, lean=1.4, phase=0, neck=.15, face=0, broken=0, fork=0, sock=0, grey=0), **c)
    if i == 0: return c
    r = random.Random(f"{c['step']} {i}")
    c.update(seed=100 + i * 7, step=c["step"] * r.uniform(.86, 1.16), bend=r.uniform(.12, .34), lean=r.uniform(.9, 2.1), phase=r.random(), neck=r.random(), face=r.random(),
             broken=r.choice((0, 0, .35, .6)), fork=r.choice((0, .3, .55)), legs=c["legs"] * r.uniform(.72, 1.25), sock=r.choice((0, 0, .5)), grey=r.uniform(-9, 9))
    warm = r.uniform(-6, 6); c["white"] = tuple(round(v + c["grey"] * .6 + w) for v, w in zip(c["white"], (warm * .3, 0, -warm)))
    c["black"] = tuple(round(v + max(0, c["grey"]) * .8 + w) for v, w in zip(c["black"], (abs(warm) * .6, 0, 0)))
    if c["shadow"] and r.random() < .35: c["shadow"] = None
    return c


def noise(x, y, z, seed=0):
    def h(i, j, k):
        n = (i * 374761393 + j * 668265263 + k * 2147483647 + seed * 1274126177) & 0xffffffff
        n = ((n ^ (n >> 13)) * 1274126177) & 0xffffffff
        return ((n ^ (n >> 16)) & 0xffff) / 65535
    i, j, k = math.floor(x), math.floor(y), math.floor(z); a, b, c = x - i, y - j, z - k
    f = lambda t: t * t * (3 - 2 * t)
    a, b, c = f(a), f(b), f(c)
    m = lambda p, q, t: p + (q - p) * t
    return m(m(m(h(i, j, k), h(i + 1, j, k), a), m(h(i, j + 1, k), h(i + 1, j + 1, k), a), b),
             m(m(h(i, j, k + 1), h(i + 1, j, k + 1), a), m(h(i, j + 1, k + 1), h(i + 1, j + 1, k + 1), a), b), c) * 2 - 1


def texels(shape):
    """Every texel of the skin: texture place, part, face, place inside the part, place in the model."""
    for part, (parent, pivot, boxes) in shape.items():
        at = list(pivot); up = parent
        while up: at = [a + b for a, b in zip(at, shape[up][1])]; up = shape[up][0]
        for (u, v), lo, (w, h, d) in boxes:
            for face, u0, v0, a, b in (("top", u + d, v, w, d), ("bottom", u + d + w, v, w, d), ("right", u, v + d, d, h),
                                       ("front", u + d, v + d, w, h), ("left", u + d + w, v + d, d, h), ("back", u + 2 * d + w, v + d, w, h)):
                for i in range(a):
                    for j in range(b):
                        s, t = i + .5, j + .5
                        p = {"top": (s, 0, d - t), "bottom": (s, h, d - t), "right": (0, t, d - s), "left": (w, t, s),
                             "front": (s, t, 0), "back": (w - s, t, d)}[face]
                        q = [m + n for m, n in zip(lo, p)]
                        yield (u0 + i, v0 + j), part, face, q, [m + n for m, n in zip(q, at)], (s, t, a, b)


def wave(x): return math.cos(2 * math.pi * x)


def draw(shape, size, c, small):
    im = Image.new("RGBA", (size, size)); k = .62 if small else 1.0
    body = shape["body"][2][0]; top = body[1][1]; tall = body[2][1]; back = body[1][2] + body[2][2]; long = body[2][2]
    for (x, y), part, face, q, m, (s, t, a, b) in texels(shape):
        step = c["step"] * k; wob = noise(m[0] * .33 / k, m[1] * .33 / k, m[2] * .33 / k, c["seed"]) * c["bend"]
        # a slow second wave pushes a stripe over by up to half of its width: there it forks
        wob += c["fork"] * max(0, noise(m[0] * .14 / k, m[1] * .2 / k, m[2] * .14 / k, c["seed"] + 1) - .15)
        dark, base = None, c["white"]
        low = (q[1] - top) / tall  # 0 on the back, 1 under the belly
        if part == "body":
            # upright on the shoulder, leaning over more and more towards the rump until they lie flat on the thigh
            r = max(0, (q[2] - (back - long * .5)) / (long * .5)); lean = r ** c["lean"]
            f = (q[2] * (1 - .55 * lean) + (q[1] - top) * 1.15 * lean) / step + wob + c["phase"]
            dark = wave(f) - .02 - c["broken"] * max(0, noise(m[0] * .4 / k, m[1] * .4 / k, m[2] * .4 / k, c["seed"] + 2) - .1) * 1.6
            if face == "top" and abs(q[0]) < .9 * max(k, .7): dark = 1  # the line along the back
            if face == "bottom": dark = -1 if c["belly"] or abs(q[0]) > 1 * k else .4
            elif c["belly"] and low > .8: dark = -1
            if c["step"] < 3.5 and low > .66 and face != "top": dark = -1
        elif part == "neck": dark = wave(q[1] / (step * .92) + wob + c["neck"])
        elif part == "mane" or part == "mane_top":
            f = q[1] + (0 if part == "mane" else -6 * k)
            dark = wave(f / (step * .92) + c["neck"]) + .1
            if face == "back" and small or not small and q[2] > 4.6: dark = 1  # dark tips
        elif part == "head":
            side = face in ("right", "left")
            dark = wave((q[2] * .75 + q[1] * .8) / (step * .74) + wob + c["face"]) if side else wave(q[0] / (step * .56) + .5) if face in ("front", "top") else wave(q[1] / (step * .7))
            if face == "bottom": dark = -1
        elif part == "snout":
            near = -q[2] / (5 * k)  # 1 at the nose
            dark = 1 if near > .5 or face == "front" else wave(q[1] / (step * .5) + .3) - .2
        elif part.startswith("ear"):
            h = (q[1] + 3 * (.67 if small else 1)) / (3 * (.67 if small else 1))
            dark = 1 if h < .4 else -1
            if face == "front" and h >= .4: base = (178, 158, 142)
        elif part == "tail":
            tuft = q[1] > 7 * (.62 if small else 1)
            dark = 1 if tuft else wave(q[1] / (step * .75) + .4) - .1
        else:  # legs, with the hoof at the bottom
            hoof = q[1] > (-1.0 if not small else -.5)
            if hoof or face == "bottom": im.putpixel((x, y), (*shade((56, 50, 50), x, y, 5), 255)); continue
            dark = wave(q[1] / (step * .74) + wob * .7 + c["phase"]) - (.1 if abs(m[0]) > 3 * k else .35) - (1 - c["legs"]) * 1.2 - c["sock"] * max(0, 1 + q[1] / (7 * k))
            if q[1] > -3 * k: dark = max(dark, .3)
        col = c["black"] if dark > .12 else mix(c["black"], base, .52) if dark > -.12 else base
        if c["shadow"] and part == "body" and dark < -.78 and .1 < low < .8 and q[2] > back - long * .55: col = c["shadow"]
        im.putpixel((x, y), (*shade(col, x, y, 7), 255))
    eyes(im, shape["head"][2][0], small)
    if not small: nostrils(im, shape["snout"][2][0])
    return im


def mix(p, q, t): return tuple(round(i + (j - i) * t) for i, j in zip(p, q))


def shade(c, x, y, n):
    d = round(noise(x * .9 + .3, y * .9 + .7, 1.5, 9) * n)
    return tuple(max(0, min(255, v + d)) for v in c)


def eyes(im, box, small):
    (u, v), _, (w, h, d) = box; row = v + d + 1
    for x, white in ((u + d - 2, u + d - 3), (u + d + w + 1, u + d + w + 2)):
        for i in (x, white): im.putpixel((i, row), (18, 15, 17, 255))
        im.putpixel((white, row), (226, 222, 214, 255))
        im.putpixel((x, row - 1), (30, 26, 28, 255)); im.putpixel((white, row - 1), (30, 26, 28, 255))


def nostrils(im, box):
    (u, v), _, (w, h, d) = box
    for x in (u + d, u + d + w - 1): im.putpixel((x, v + d + 1), (10, 9, 11, 255))
    for x in range(w): im.putpixel((u + d + x, v + d + h - 1), (62, 55, 57, 255))


HEAD = """
.kk.......kk....
kwwk.kkk.kwwk...
kwwkkwkwkkwwk...
.kwkwkwkwkwk....
..kwkwkwkwk.....
..kkwkwkwkk.....
.kwkkwkwkkwk....
.kwekwkwkewk....
.kkwkwkwkwkk....
.kwkwkwkwkwk....
..kkwwkwwkk.....
..kgggggggk.....
..kgnggngggk....
..kgggggggk.....
...kgggggk......
....kkkkk.......
"""


def icon(size):
    pal = {"k": (30, 27, 29), "w": (233, 229, 218), "e": (10, 9, 11), "g": (62, 56, 58), "n": (16, 14, 16)}
    rows = [r[:13] for r in HEAD.strip("\n").split("\n")]
    im = Image.new("RGBA", (size, size)); ox = (size - 13) // 2; oy = (size - 16) // 2
    for y, r in enumerate(rows):
        for x in range(13):
            ch = r[x] if x <= 6 else r[12 - x]  # both halves alike
            if ch != ".": im.putpixel((x + ox, y + oy), (*pal[ch], 255))
    return im


def main():
    here = os.path.dirname(os.path.abspath(__file__)); skins = here + "/res/assets/zebras/textures/entity/horse/zebra"
    for d in (skins + "/baby", here + "/res/assets/zebras/textures/item", here + "/res/assets/icys-better-horses/textures/gui/stable_handbook/portraits"): os.makedirs(d, exist_ok=True)
    for name, c in COATS.items():
        for i in range(VARIANTS):
            own = variant(c, i); n = f"{name}_{i}" if i else name
            draw(ADULT, 128, own, False).save(f"{skins}/{n}.png", optimize=True); draw(FOAL, 64, own, True).save(f"{skins}/baby/{n}.png", optimize=True)
    icon(16).save(here + "/res/assets/zebras/textures/item/zebra_horse_spawn_egg.png")
    icon(17).save(here + "/res/assets/icys-better-horses/textures/gui/stable_handbook/portraits/zebra.png")


if __name__ == "__main__": main()
