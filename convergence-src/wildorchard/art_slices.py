"""Slices of fruit and pie, drawn as Ashen draws food: tilted, light from the upper left, a dark outline of their own colour, few tones.
All wedges share one size and one angle, so a row of slices in the inventory reads as one family:
  wedge   apple, pear and the like: a quarter with the core side up and the skin below      citrus  half a wheel with its segments
  half    stone fruit with the hollow of the stone                                           coins   carrots and root fruit
  shard   a broken piece of coconut in its shell                                             pie     a triangle of pie on its crust
art.py, art_guests.py and art_variants.py call slice_of(name)."""
import math, os, sys
sys.path.insert(1, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
import art as A
from pixel import Sprite, turned, outline, step, mix

SEED = A.ramp("20130d 43291a 7a5232")


APPLE = """
................
...........eo...
.........eehho..
.......eeggh32o.
......efgggh32o.
.....efsfghh321o
....efsSfghh321o
...eefSffghh321o
..egffffgghh321o
..eggfggghhh321o
.egghgggghh321o.
.oghhhhhhh3321o.
.o2hhhhh333211o.
..o1333332211o..
...oo1122 1oo...
.....ooooo......
""".replace("2 1", "221")
PEAR = """
.............t..
...........eet..
..........eh3o..
.........egh3o..
.........egh3o..
.......eefgh32o.
.....eefggh332o.
....efffggh321o.
...efsSfgghh321o
..egfSsfgghh321o
..eggffggghh321o
..eghgggghhh321o
..oghhhghhh321o.
...o3hhhhh3211o.
....oo33322 1o..
......oooooo....
""".replace("2 1", "21")


def wedge(flesh, skin, shape):
    """A quarter: the core side to the upper left, the peel below. flesh, skin: five colours each, dark to light"""
    edge = mix(flesh[0], flesh[1], .35)
    return Sprite().grid(shape, {"o": skin[0], "1": skin[1], "2": skin[2], "3": skin[3], "e": edge, "f": flesh[1], "g": flesh[2], "h": flesh[3], "s": SEED[1], "S": SEED[0], "t": SEED[1]})


def citrus(flesh, skin):
    """Half a wheel, the cut towards the upper left."""
    s, at = Sprite(), turned(6.2, 6.2, 45)
    pith, R = A.ramp("c9b98a e6dcb4 f3ecd2"), 8.9

    def colour(x, y):
        u, v = at(x, y)
        d = math.hypot(u, v)
        a = math.degrees(math.atan2(v, u))
        if d > R - 1.3: return skin[1] if a > 100 or a < 35 else skin[2]
        if d > R - 2.3: return skin[3] if 45 < a < 120 else skin[2]
        if d > R - 3.3: return pith[2] if a > 90 else pith[1]
        if min(abs(a - q) for q in (45, 90, 135)) * d < 30 or d < 1.2: return pith[1]
        return flesh[3] if d > 4 and a > 45 else flesh[2] if d > 2.6 else flesh[1]
    s.fill(lambda x, y: math.hypot(*at(x, y)) <= R and at(x, y)[1] > -1.1, colour)
    outline(s, lambda c: skin[0], pith[0])
    return s


def half(flesh, skin):
    """Half a plum: the cut face with the hollow of the stone, and the skin below it."""
    s = Sprite()
    top, low = turned(7.4, 7.0, 25), turned(8.4, 9.0, 25)
    inside = lambda f, a, b: lambda x, y: (f(x, y)[0] / a) ** 2 + (f(x, y)[1] / b) ** 2 <= 1
    s.fill(inside(low, 6.6, 5.4), lambda x, y: skin[1] if x + y > 18.5 else skin[2])
    s.fill(inside(top, 6.4, 5.0), lambda x, y: skin[3])
    s.fill(inside(top, 5.5, 4.1), lambda x, y: flesh[3] if x + y < 14 else flesh[2])
    s.fill(inside(top, 2.9, 2.2), lambda x, y: flesh[1])
    s.fill(inside(turned(7.7, 7.3, 25), 1.9, 1.3), lambda x, y: flesh[0])
    outline(s, skin[0], skin[1])
    s.dots([(4, 6), (5, 5)], flesh[4])
    return s


def coins(flesh, skin, seeds=False):
    s = Sprite()
    for cx, cy, r in ((9.7, 5.2, 4.6), (6.6, 10.0, 5.0)) if not seeds else ((9.9, 5.6, 5.1), (6.4, 9.4, 5.6)):
        c = Sprite()
        q = .84
        c.fill(lambda x, y: math.hypot(x - cx, (y - cy - 1.3) / q) <= r, lambda x, y: skin[1] if x > cx else skin[2])
        c.fill(lambda x, y: math.hypot(x - cx, (y - cy) / q) <= r - .3, lambda x, y: skin[3] if x + y < cx + cy else skin[2])
        c.fill(lambda x, y: math.hypot(x - cx, (y - cy) / q) <= r - 1.2, lambda x, y: flesh[3] if x + y < cx + cy + .5 else flesh[2])
        outline(c, skin[0])
        ix, iy = int(cx), int(cy)
        if seeds: c.dots([(ix - 2, iy), (ix, iy - 2), (ix + 2, iy), (ix + 1, iy + 2), (ix - 1, iy + 2)], SEED[1]); c.dots([(ix, iy)], flesh[4])
        else:
            c.dots([(ix, iy), (ix - 1, iy), (ix, iy - 1), (ix - 1, iy - 1)], flesh[1])
            c.dots([(ix - 1, iy - 1)], flesh[4])
            c.dots([(ix - 3, iy), (ix + 1, iy - 2), (ix + 1, iy + 1)], flesh[1])
        c.under(s); s = c
    return s


COCO = """
................
............w1..
...........whh1o
..........wmhh1o
.........wmmhb1o
........wwmhh21o
.......wwmmhh21o
......wwmmhhb21o
....wwwmmhhh21o.
..wwwmmmhhhb21o.
.wmmmmmhhhb321o.
.whhhhhhhb321o..
.o1bbhhbb3211o..
..o113332211o...
...oo11111oo....
.....ooooo......
"""


def shard(meat, husk):
    """A broken piece of coconut: white flesh in a curved shell."""
    return Sprite().grid(COCO, {"o": husk[0], "1": husk[1], "2": husk[2], "3": husk[3], "w": meat[0], "m": meat[1], "h": meat[3], "b": meat[2]})


PIE = """
...........oo...
..........oeeo..
........ooyhedo.
.......oxyyhedco
.....ooxzxyhedco
....oyxxxyxxhdco
...oxxyxzxxyhdco
..oxzxxxxyxxhdco
.oxxxyxzxxxyhdco
oyxxyxxxxyxxhdco
oxyxxxzxyxxyhco.
.oyyyxxyyyhhdco.
.obgyyyyghhdcbo.
..obbggghddccbo.
...oobbbccbboo..
.....ooooooo....
"""


def pie(fill):
    crust = A.ramp("64401f 8f6234 b98a4f d6ab6e efd09a")
    f = [fill[1], mix(fill[1], fill[2], .6), mix(fill[2], fill[3], .45), mix(fill[3], fill[4], .35)]
    return Sprite().grid(PIE, {"o": crust[0], "b": crust[1], "c": crust[2], "d": crust[3], "e": crust[4], "g": crust[2], "h": crust[3], "x": f[2], "y": f[1], "z": f[3]})


def slice_of(name, base=None):
    f = A.FRUIT[name]
    base = base or f.get("like") or {"black_apple": "apple", "gildfruit": "pear"}.get(name, name)
    fl, sk = f["flesh"], f["skin"]
    if base == "apple":
        s = wedge(fl, sk, APPLE)
    elif base == "pear":
        s = wedge(fl, sk, PEAR)
    elif base in ("orange", "lemon"): s = citrus(fl, sk)
    elif base == "plum": s = half(fl, sk)
    elif base == "coconut": s = shard(fl, sk)
    else: s = coins(fl, sk, base.endswith("root_fruit"))
    return s.image()


def pie_slice(name): return pie(A.FILL[name]).image()


if __name__ == "__main__":     # python3 art_slices.py SHEET.png : a look at all of them
    import art_guests, art_variants
    names = ["apple", "golden_apple", "honeyed_apple", "black_apple", "pear", "gildfruit", "orange", "lemon", "plum", "coconut", "carrot", "golden_carrot", "root_fruit", "golden_root_fruit"]
    ims = [slice_of(n) for n in names] + [pie_slice(n) for n in ("pear", "plum", "orange", "lemon", "cherry")]
    sh = A.Image.new("RGBA", (len(ims) * 17 // 2 + 17, 34), (139, 139, 139, 255))
    k = (len(ims) + 1) // 2
    for i, im in enumerate(ims): sh.paste(im, (i % k * 17, i // k * 17), im)
    sh.resize((sh.width * 9, sh.height * 9), A.Image.NEAREST).convert("RGB").save(sys.argv[1])
