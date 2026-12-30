"""Draws the two open books of the tomes, our own art in the colours of the Ashen icons: python tomes/art.py
Layout is the game's enchanting-table book (64x32), whose top is the bottom of the picture."""
import os
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "res/assets/tomes/textures/entity")
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
LOOK = {  # outline, dark, middle, light of the cover; dark and light page; dark, middle, light glow
    "soul_tome": ("19160f", "211a1a", "41322e", "665449", "7e776d", "949495", "328195", "55a8a8", "8bcdcd"),
    "tidal_tome": ("141332", "1d1b51", "2d3474", "465292", "9da170", "c1c1a8", "4c6698", "6690ae", "a3c4cf"),
}
EMBLEM = {"soul_tome": [".##.", "#oo#", "o..o", "#oo#", ".##."],  # an eye of soul fire
          "tidal_tome": [".o..", "o#o.", "#..o", "o##.", ".oo#"]}  # a breaking wave
WRITING = {"soul_tome": ["##.#", ".#..", "#.##", "....", "o#.#", "#.o.", ".##."], "tidal_tome": [".##.", "#..#", "....", "##.o", "..##", "o#..", ".#.#"]}
def main():
    os.makedirs(OUT, exist_ok=True)
    for n, look in LOOK.items():
        edge, dark, mid, light, page, paper, g0, g1, g2 = map(rgb, look)
        im, glow = Image.new("RGBA", (64, 32)), Image.new("RGBA", (64, 32))
        def put(x, y, c, g=False): (glow if g else im).putpixel((x, y), c)
        for at in (0, 6, 16, 22):  # both sides of both lids: 6x10
            for x in range(6):
                for y in range(10):
                    rim = x in (0, 5) or y in (0, 9)
                    put(at + x, y, edge if (x in (0, 5) and y in (0, 9)) else dark if rim else light if (x + 2 * y) % 7 == 0 else mid)
            for cy in (1, 8):
                for cx in (1, 4): put(at + cx, cy, g0)  # studs
            for r, row in enumerate(EMBLEM[n]):
                for k, c in enumerate(row):
                    if c == ".": continue
                    y = 7 - r
                    put(at + 1 + k, y, g0 if c == "#" else g1); put(at + 1 + k, y, g1 if c == "#" else g2, True)
        for x in range(12, 16):  # spine
            for y in range(10): put(x, y, light if y in (2, 7) else dark)
        def leaf(u, v, w, h, side):
            for x in range(w):
                for y in range(h): put(u + x, v + y, paper if not side else (page if (x + y) % 2 else paper))
        for u in (0, 12):  # a block of pages: 5x8x1
            leaf(u + 1, 10, 10, 1, True); leaf(u, 11, 1, 8, True); leaf(u + 6, 11, 1, 8, True)
            for v in (u + 1, u + 7): sheet(im, glow, v, 11, n, page, paper, g0, g1, g2)
        for v in (24, 29): sheet(im, glow, v, 10, n, page, paper, g0, g1, g2)
        im.save(f"{OUT}/{n}.png"); glow.save(f"{OUT}/{n}_glow.png")
def sheet(im, glow, u, v, n, page, paper, g0, g1, g2):
    for x in range(5):
        for y in range(8): im.putpixel((u + x, v + y), page if x in (0,) or y in (0, 7) else paper)
    for r, row in enumerate(WRITING[n]):
        for k, c in enumerate(row):
            if c != ".":
                p = (u + 1 + k, v + 7 - r) if k < 4 else None
                if p and p[1] < v + 8: im.putpixel(p, g0); glow.putpixel(p, g1 if c == "#" else g2)
if __name__ == "__main__": main()
