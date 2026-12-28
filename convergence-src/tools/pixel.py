"""Small drawing kit for 16x16 sprites in Ashen's manner: few tones, an outline in the material's own darkest shade, light from the
upper left, no half transparent pixels. Used by slice_art.py, knife_art.py, gear_art.py, board_art.py and wildorchard/art_slices.py. Everything drawn with it is our own."""
import math, os
import numpy as np
from PIL import Image


def ramp(s):
    """'1b1823 332f36 ...' dark to light -> list of colours"""
    return [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in s.split()]


def hexes(r): return " ".join("%02x%02x%02x" % tuple(c[:3]) for c in r)


def mix(a, b, t): return tuple(int(round(x + (y - x) * t)) for x, y in zip(a[:3], b[:3]))


class Sprite:
    def __init__(self, w=16, h=16):
        self.a = np.zeros((h, w, 4), np.uint8)

    def __contains__(self, p): return 0 <= p[0] < self.a.shape[1] and 0 <= p[1] < self.a.shape[0]
    def on(self, x, y): return (x, y) in self and self.a[y, x, 3] > 0
    def get(self, x, y): return tuple(int(v) for v in self.a[y, x, :3]) if self.on(x, y) else None

    def put(self, x, y, c):
        if (x, y) in self: self.a[y, x] = (*c[:3], 255) if c is not None else (0, 0, 0, 0)

    def dots(self, pts, c):
        for x, y in pts:
            if self.on(x, y): self.put(x, y, c)

    def grid(self, text, key, x0=0, y0=0):
        """One character a pixel; characters missing in key stay as they are."""
        for y, row in enumerate(text.strip("\n").split("\n")):
            for x, ch in enumerate(row):
                if ch in key: self.put(x0 + x, y0 + y, key[ch])
        return self

    def fill(self, inside, colour, over=True):
        """colour(x, y) for every pixel whose middle lies inside"""
        for y in range(self.a.shape[0]):
            for x in range(self.a.shape[1]):
                if inside(x + .5, y + .5) and (over or not self.on(x, y)):
                    c = colour(x + .5, y + .5)
                    if c is not None: self.put(x, y, c)
        return self

    def under(self, other):
        """other lies behind this one"""
        m = self.a[..., 3] == 0
        self.a[m] = other.a[m]
        return self

    def image(self): return Image.fromarray(self.a, "RGBA")

    def save(self, path):
        path = os.path.abspath(path)
        if os.name == "nt" and not path.startswith("\\\\?\\"): path = "\\\\?\\" + path     # longer than 260 characters
        os.makedirs(os.path.dirname(path), exist_ok=True)
        self.image().save(path, optimize=True)


def step(r, v):
    """Shade v (0 dark .. 1 light) of a ramp."""
    return r[max(0, min(len(r) - 1, int(v * len(r))))]


def turned(cx, cy, deg):
    """(x, y) -> (u along the axis, v across it, down and right being positive); deg 45 = from lower left to upper right"""
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return lambda x, y: ((x - cx) * c - (y - cy) * s, (x - cx) * s + (y - cy) * c)


def outline(sp, dark, soft=None):
    """The outermost pixels take the outline: dark at the lower right, soft (or dark) at the upper left. dark may be a function of the pixel's colour."""
    a = sp.a.copy()
    h, w = a.shape[:2]
    on = lambda x, y: 0 <= x < w and 0 <= y < h and a[y, x, 3] > 0
    for y in range(h):
        for x in range(w):
            if not on(x, y): continue
            ul, lr = not on(x - 1, y) or not on(x, y - 1), not on(x + 1, y) or not on(x, y + 1)
            if ul or lr:
                c = dark if lr or soft is None else soft
                c = c(tuple(a[y, x, :3])) if callable(c) else c
                if c is not None: sp.put(x, y, c)
    return sp


def write(folder, name, sp):
    """folder = a resource pack; name = 'mod:item/thing'"""
    ns, p = name.split(":")
    sp.save(os.path.join(folder, "assets", ns, "textures", *f"{p}.png".split("/")))
