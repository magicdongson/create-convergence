"""Pictures that mods name for their blasts but do not bring: without them the game shows its black and purple squares.
   legendary_monsters:annihilation_geyser_0..6 (the blast that shoots out of the ground), legendary_monsters:black_hole_5 and subterrous:citrine_glow.
   Drawn here from nothing, in the colours of the blasts they belong to."""
import math, os, random, sys
from PIL import Image
PACK = os.path.join(os.path.dirname(__file__), '..', '..', 'minecraft', 'resourcepacks', 'Convergence Fixes', 'assets')
HOT = [(255, 255, 255), (74, 249, 13), (64, 185, 120), (9, 140, 69), (5, 96, 56), (3, 58, 40)]

def put(im, x, y, c, a=255):
    if 0 <= x < im.width and 0 <= y < im.height and a > im.getpixel((x, y))[3] * 0.6: im.putpixel((x, y), (*c, a))

def geyser(k, n=7, s=64):
    """A column from the bottom of the picture: it breaks out, stands, tears and is gone."""
    im = Image.new('RGBA', (s, s)); r = random.Random(77)
    t = k / (n - 1); top = [20, 44, 60, 62, 60, 54, 44][k]; base = [0, 0, 0, 0, 8, 22, 36][k]; wide = [5, 8, 11, 12, 10, 7, 4][k]
    lobes = [(r.uniform(0, 6.3), r.uniform(.12, .3), r.uniform(1, 3)) for _ in range(4)]
    for y in range(base, top):
        h = y / s; up = (y - base) / max(1, top - base)
        w = wide * (1.25 - .55 * up + .5 * max(0, up - .75) * 4) * (1 if up < .94 else .55)
        w += sum(a * math.sin(p + y * f + k * 1.7) * 2.2 for p, f, a in lobes) * .16
        for x in range(s):
            d = abs(x - s / 2 + .5 + math.sin(y * .16 + k) * 2.2) / max(.5, w)
            if d > 1: continue
            hole = math.sin(x * .9 + y * .55 + k * 2.1) * math.cos(y * .43 - x * .3 + k)
            if t > .5 and hole > 1.25 - t: continue
            c = min(5, int(d * 4.2 + t * 1.9 + (hole > .55)))
            put(im, x, s - 1 - y, HOT[c], 255 if c < 5 else 200)
    for i in range(26):                                                     # torn-off pieces that fly up and out
        a = r.uniform(-1.25, 1.25); far = r.uniform(.4, 1) * (8 + 46 * t); x = s / 2 + math.sin(a) * far * .75; y = r.uniform(4, 22) + math.cos(a) * far * .9 - 22 * t * t
        q = 2 if r.random() < .5 and t < .7 else 1
        for dx in range(q):
            for dy in range(q): put(im, int(x) + dx, s - 1 - int(y) - dy, HOT[min(5, 1 + int(t * 3) + dx)], 255)
    for x in range(s):                                                      # the ring on the ground
        d = abs(x - s / 2 + .5); ring = 8 + 26 * t
        if d < ring and (d > ring - 9 or k < 2):
            for y in range(1 + int(3 * (1 - t)) + (x * 7 % 3 == 0)): put(im, x, s - 1 - y, HOT[min(5, 2 + int(t * 2.6) + (y > 1))], 255)
    return im

def hole(s=64):
    """The last picture of a flash that goes out: a few sparks around where it was."""
    im = Image.new('RGBA', (s, s))
    for x, y, c in ((31, 25, 1), (32, 38, 1), (25, 32, 1), (38, 31, 1), (32, 1, 0), (31, 62, 0), (1, 31, 0), (62, 32, 0)): im.putpixel((x, y), (*HOT[c], 255))
    return im

def glow(s=16):
    im = Image.new('RGBA', (s, s))
    for y in range(s):
        for x in range(s):
            d = math.hypot(x - 7.5, y - 7.5) / 7.5
            if d < 1: im.putpixel((x, y), ((255, 244, 190), (255, 214, 96), (238, 160, 40), (190, 104, 20))[min(3, int(d * 4))] + (int(235 * (1 - d) ** .8),))
    return im

if __name__ == '__main__':
    out = {f'legendary_monsters/textures/particle/annihilation_geyser_{k}': geyser(k) for k in range(7)}
    out['legendary_monsters/textures/particle/black_hole_5'] = hole(); out['subterrous/textures/particle/citrine_glow'] = glow()
    sheet = Image.new('RGBA', (9 * 66 * 2, 132), (70, 90, 70, 255))
    for i, (n, im) in enumerate(out.items()):
        p = os.path.join(PACK, n + '.png'); os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)
        b = im.resize((128, 128), 0); sheet.paste(b, (i * 132, 2), b)
    if len(sys.argv) > 1: sheet.convert('RGB').save(sys.argv[1])

# Archie's Dinos: the smoke of a waking Coralosaurus, ten pictures side by side, named in the mod but not shipped
def smoke():
    import random
    im = Image.new("RGBA", (160, 16)); r = random.Random(11)
    tones = [(214, 208, 198), (178, 171, 161), (140, 133, 125)]
    grain = [[r.random() for _ in range(6)] for _ in range(6)]
    puffs = [(r.uniform(-3, 3), r.uniform(-3, 3), r.uniform(2.2, 3.6)) for _ in range(7)]
    for f in range(10):
        t = f / 9
        for y in range(16):
            for x in range(16):
                deep = max((s * (1 + 0.5 * t) - (((x - 7.5) - a * (0.6 + t)) ** 2 + ((y - 7.5) - b * (0.6 + t)) ** 2) ** 0.5) for a, b, s in puffs)
                hole = grain[y // 3][x // 3] < (t - 0.3) * 1.2
                if deep > 0 and not hole:
                    im.putpixel((f * 16 + x, y), tones[0 if deep > 2 and y < 9 else 1 if deep > 0.8 else 2] + (int(235 - 110 * t),))
    to = os.path.join(PACK, "minecraft/textures/eternal/archies-dinos/particle/smoke.png"); os.makedirs(os.path.dirname(to), exist_ok=True); im.save(to)


smoke()
