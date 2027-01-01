#!/usr/bin/env python3
"""Draws the chain and the padlock over a locked slot (assets/nexus/textures/gui/sprites/lock), 16x16, our own drawings. Usage: lock_art.py [sheet.png]
"slot" is the whole picture; the other files are its pieces, which fall apart when the slot opens."""
import os, sys
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "nexus", "res", "assets", "nexus", "textures", "gui", "sprites", "lock")
h = lambda s: tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
K, D, M, L = map(h, "141418 4c4e58 868a96 c4c8d0".split())
def chain():
    """links from the upper left to the lower right: one seen from the front, one from the side"""
    im = Image.new("RGBA", (16, 16)); ink = {}
    for c in range(0, 17, 4):
        for x, y, t in ((0, -1, L), (-1, 0, L), (1, 0, M), (0, 1, M), (-1, -1, L), (1, 1, D)): ink[c + x, c + y] = t
        ink[c + 2, c + 2] = L
    for (x, y) in list(ink):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (x + dx, y + dy) not in ink: ink.setdefault((x + dx, y + dy), K)
    for (x, y), t in ink.items():
        if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), t)
    return im
KEY = {".": (0, 0, 0, 0), "k": h("20140a"), "1": h("7a4e1c"), "2": h("b07a2c"), "3": h("dcaa48"), "4": h("f8dc8c"), "s": D, "m": M, "l": L, "x": h("141418")}
def part(rows, x, y):
    im = Image.new("RGBA", (16, 16))
    for j, r in enumerate(rows.split()):
        for i, c in enumerate(r):
            if c != ".": im.putpixel((x + i, y + j), KEY[c])
    return im
shackle = part("..xxxx.. .xllmmx. .xlxxmx. .xlx.xmx .xlx.xmx".replace(".xlx.xmx", ".xlxxmx."), 4, 2)
body = part("kkkkkkkk k443332k k43kk32k k43kk32k k33kk22k k322221k kkkkkkkk", 4, 7)
a = chain(); b = a.transpose(Image.FLIP_LEFT_RIGHT)
def quarter(im, x, y):
    o = Image.new("RGBA", (16, 16)); o.paste(im.crop((x, y, x + 8, y + 8)), (x, y)); return o
parts = {"tl": quarter(a, 0, 0), "br": quarter(a, 8, 8), "tr": quarter(b, 8, 0), "bl": quarter(b, 0, 8), "shackle": shackle, "body": body}
whole = Image.new("RGBA", (16, 16))
for p in (b, a, shackle, body): whole.alpha_composite(p)
os.makedirs(OUT, exist_ok=True)
for n, im in {**parts, "slot": whole}.items(): im.save(os.path.join(OUT, n + ".png"))
if len(sys.argv) > 1:
    s = Image.new("RGBA", (8 * 136, 136), h("2b2b30"))
    for i, im in enumerate([whole, *parts.values()]): s.alpha_composite(im.resize((128, 128), 0), (i * 136 + 4, 4))
    s.save(sys.argv[1])
