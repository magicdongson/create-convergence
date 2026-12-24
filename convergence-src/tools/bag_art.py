"""Textures for the Comforts sleeping bags and hammocks, drawn to go with Ashen's beds.
The six cloth shades of every colour are read from Ashen's own bed of that colour, the straps and pillow use the shades of
its frame and pillow; all shapes are drawn here. The files go into build-data/assets/comforts, so package.py ships them.
Run after changing the Ashen bundle:  python3 -I convergence-src/tools/bag_art.py [preview.png]"""
import collections, io, os, sys, zipfile
from PIL import Image

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, SRC)
PACK = os.path.join(os.path.dirname(SRC), "minecraft", "resourcepacks", "Ashen Bundle (dino magic).zip")
OUT = os.path.join(SRC, "build-data", "assets", "comforts", "textures")
COLOURS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()
# Ashen's bed frame, dark to light, and its pillow
WOOD = [(46, 31, 25), (59, 43, 35), (74, 57, 45), (92, 76, 62), (112, 94, 76)]
PILLOW = [(179, 175, 171), (189, 189, 189), (217, 217, 217), (227, 226, 225), (235, 235, 234)]
ROPE = [(92, 76, 62), (122, 103, 80), (150, 130, 101)]


def ramp(bed):
    """The six shades of the blanket, dark to light."""
    count = collections.Counter(bed.crop((6, 28, 22, 42)).convert("RGB").tobytes()[i:i + 3] for i in range(0, 16 * 14 * 3, 3))
    c = sorted((tuple(k) for k, _ in count.most_common(6)), key=lambda p: p[0] * .299 + p[1] * .587 + p[2] * .114)
    assert len(c) == 6, c
    return c


def quilt(x, y, w):
    """Shade of the padded cloth: rolls of 4 rows, stitched down in columns that shift from roll to roll."""
    row, roll = y % 4, y // 4
    if row == 3:
        return 1
    s = (3, 5, 4)[row] if row != 2 else 3
    if (x + 3 * (roll % 2)) % 6 == 0:
        s -= 1
    if x in (0, w - 1):
        s = 1 if x else 2
    return s


def bag(c):
    im = Image.new("RGBA", (64, 64))
    put = lambda x, y, p: im.putpixel((x, y), p + (255,))
    for head, v in ((True, 0), (False, 19)):
        # each half is a 16x16x3 box: top face at (3, v+3), underside at (22, v+3), sides around them
        for y in range(16):
            yy = y if head else y + 16
            for x in range(16):
                p = c[quilt(x, yy + 2, 16)]
                if head:
                    if y == 0 or (y < 10 and x in (0, 15)):
                        p = c[1]                                      # the hood behind the pillow
                    elif y < 7 and 2 <= x <= 13:                      # pillow
                        edge = y in (1, 6) or x in (2, 13)
                        p = PILLOW[1 if y == 6 or x == 13 else 3] if edge else PILLOW[4 if y < 4 and 4 <= x <= 10 else 3 if y < 5 else 2]
                        if (x, y) in ((2, 1), (13, 1), (2, 6), (13, 6)):
                            p = c[0]
                    elif y < 9:
                        p = c[0] if y < 7 or x in (0, 15) else c[1]   # the opening
                    elif y < 11:
                        p = PILLOW[4 if y == 9 else 2]                # lining, folded over
                    elif y == 11:
                        p = c[0]
                elif y == 15:
                    p = c[0]
                if not head and x == 12 and y < 14:
                    p = WOOD[3 if y % 2 else 1]                       # toggles down one side
                put(3 + x, v + 3 + y, p)
                # underside: plain ground cloth in the leather of the straps
                put(22 + x, v + 3 + y, WOOD[1] if x in (0, 15) or y == (0 if head else 15) else WOOD[2 if (x + y) % 5 else 3])
            for d in range(3):                                        # long sides: ground cloth below, padding above
                n = 1 if yy % 4 == 1 else 3
                put(d, v + 3 + y, (WOOD[1], c[max(0, n - 1)], c[n])[d])
                put(19 + d, v + 3 + y, (c[n], c[max(0, n - 1)], WOOD[1])[d])
        for x in range(16):                                           # short sides
            for d in range(3):
                put(3 + x, v + d, (WOOD[1], c[1], c[2])[d])
                put(19 + x, v + d, (WOOD[1], c[1], c[2])[d])
    return im


def roll(c):
    """Rolled up and strapped: the end of the roll on the left, with the lining wound into it."""
    im = Image.new("RGBA", (16, 16))
    put = lambda x, y, p: im.putpixel((x, y), p + (255,))
    shade = (0, 3, 5, 4, 4, 3, 3, 2, 1, 0)                            # top to bottom of the roll
    for y in range(10):
        for x in range(4, 16):
            if x == 15 and y in (0, 1, 8, 9):
                continue
            s = 1 if x == 15 else shade[y]
            p = c[s]
            if x in (9, 10, 13):                                      # leather straps, one with a buckle
                p = WOOD[(1, 4, 4, 3, 3, 3, 2, 2, 1, 0)[y]] if x != 10 else WOOD[(0, 3, 3, 2, 2, 2, 1, 1, 0, 0)[y]]
                if y == 4 and x < 11:
                    p = ROPE[2 if x == 9 else 1]
            put(x, y + 3, p)
    end = ("..0000..", ".034430.", "03411430", "04133130", "0313oo30", "0313oo30", "03133310", "03111130", ".033330.", "..0000..")
    for y, line in enumerate(end):
        for x, k in enumerate(line):
            if k != ".":
                put(x, y + 3, PILLOW[1] if k == "o" else c[int(k)])
    return im


def recolour(c, mod, kind, name):
    """A hammock texture of the mod: its light and dark, in our cloth and rope. Rope is what has the hue of the mod's rope."""
    im = Image.open(io.BytesIO(mod.read(f"assets/comforts/textures/{kind}{name}.png"))).convert("RGBA")
    px = im.load()
    lum = lambda p: p[0] * .299 + p[1] * .587 + p[2] * .114
    # the same pixels in every colour are rope and wood; everything else is cloth
    other = [Image.open(io.BytesIO(mod.read(f"assets/comforts/textures/{kind}{o}.png"))).convert("RGBA").load()
             for o in ("cyan", "pink", "lime")]
    spots = [(x, y) for y in range(im.height) for x in range(im.width) if px[x, y][3]]
    fixed = {s for s in spots if len({o[s] for o in other}) == 1}
    for group, shades in ((set(spots) - fixed, c), (fixed, WOOD + ROPE[1:])):
        if group:
            lo, hi = min(lum(px[s]) for s in group), max(lum(px[s]) for s in group)
            for s in group:
                px[s] = shades[min(len(shades) - 1, int((lum(px[s]) - lo) / max(1, hi - lo) * len(shades)))] + (255,)
    return im


def comforts():
    from pack_paths import MODS
    return zipfile.ZipFile(next(os.path.join(MODS, f) for f in sorted(os.listdir(MODS)) if f.startswith("comforts-")))


def main():
    z, mod = zipfile.ZipFile(PACK), comforts()
    done = []
    for name in COLOURS:
        c = ramp(Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/entity/bed/{name}.png"))))
        for rel, im in ((f"entity/sleeping_bag/{name}", bag(c)), (f"item/sleeping_bag_{name}", roll(c)),
                        *((k + name, recolour(c, mod, k, name)) for k in ("entity/hammock/", "item/hammock_"))):
            p = os.path.join(OUT, rel + ".png")
            os.makedirs(os.path.dirname(p), exist_ok=True)
            im.save(p, optimize=True)
            done.append(im)
    if len(sys.argv) > 1:
        s = Image.new("RGBA", (16 * 100, 660), (96, 104, 88, 255))
        for i in range(16):
            e, r, h, hi = done[4 * i:4 * i + 4]
            top = Image.new("RGBA", (16, 32))
            top.paste(e.crop((3, 3, 19, 19)), (0, 0))
            top.paste(e.crop((3, 22, 19, 38)), (0, 16))
            for t, k, y in ((top, 5, 10), (r, 6, 180), (e.crop((0, 0, 40, 40)), 2, 290), (h, 3 / 2, 390), (hi, 6, 520)):
                t = t.resize((int(t.width * k), int(t.height * k)), 0)
                s.paste(t, (i * 100 + 2, y), t)
        s.save(sys.argv[1])
    print(f"{len(done)} textures -> {OUT}")


if __name__ == "__main__":
    main()
