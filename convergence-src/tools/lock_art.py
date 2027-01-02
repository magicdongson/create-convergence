#!/usr/bin/env python3
"""Draws the chain and the padlock over a locked slot (assets/nexus/textures/gui/sprites/<theme>/lock) in the metal of each Nexus theme, 16x16, our own drawings. Usage: lock_art.py [sheet.png]
"slot" is the whole picture; the other files are its pieces, which fall apart when the slot opens."""
import os, sys
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "nexus", "res", "assets", "nexus", "textures", "gui", "sprites")
h = lambda s: tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (int(s[6:8] or "ff", 16),)
# outline and dark, middle and light metal of the chain; then outline and four tones of the padlock. With the lines and accents of nexus_art.py.
THEMES = {
    "dark": "050506 4d4943 8a8378 d8cfbf 050506 5c4520 a07f42 d9b56a f3ead8",
    "vanilla": "373737 555555 8b8b8b dcdcdc 373737 4a2d00 7a4a00 b07a2c e8c07a",
    "transparent": "ffffff00 ffffff60 ffffffa8 ffffffff 00000050 c79a4cd0 e6bf78e0 ffe2a0ff ffffffff",
    "dark_transparent": "08090cb0 555d67 a8b0ba e8edf2 08090cd0 6e5526 b38c42 ffcf73 fff0cc",
}
sheet = []
for theme, tones in THEMES.items():
    K, D, M, L, k, b1, b2, b3, b4 = map(h, tones.split())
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
    KEY = {".": (0, 0, 0, 0), "k": k, "1": b1, "2": b2, "3": b3, "4": b4, "s": D, "m": M, "l": L, "x": K}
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
    d = os.path.join(OUT, theme, "lock"); os.makedirs(d, exist_ok=True)
    for n, im in {**parts, "slot": whole}.items(): im.save(os.path.join(d, n + ".png"))
    sheet += [whole, *parts.values()]
if len(sys.argv) > 1:
    back = ["1c1c1f", "a0a0a0", "5a7a50", "3a4a38"]
    s = Image.new("RGBA", (7 * 104, 4 * 104))
    for i, im in enumerate(sheet):
        t = Image.new("RGBA", (104, 104), h(back[i // 7])); t.alpha_composite(im.resize((96, 96), 0), (4, 4)); s.paste(t, (i % 7 * 104, i // 7 * 104))
    s.save(sys.argv[1])
