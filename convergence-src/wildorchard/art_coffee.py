"""Art for coffee: the bush in five stages, cherries, beans and cups. art.py calls main(lang)."""
import art as A
from art import new, shade, ball, dots, ramp, rgb, store, flat, save, NS

# Muted like the Ashen pack, which is the measure for all art here: little contrast, warm darks, light only at the top.
LEAF = ramp("1a2f1b 27401f 395428 506b34 6c8745")
STEM = ramp("2a1e1a 3a2a22 523c2e 6b5140")
RED = ramp("45081c 6b1024 96202e b83a34 d0664c")
UNRIPE = ramp("33451f 4f642c 75883f 98a65a")
PETAL = ramp("a8a392 cfcaba e8e4d6 f6f3ea")
RAW = ramp("3b3d24 5a5c36 7b7d4c 979a66 b3b584")
ROAST = ramp("1f0f0d 331a15 4b2920 66402f 85604a")
CHOC = ramp("2a1212 421e1b 5e3029 7c4a3c a1725c")
BREW = ramp("22120e 361d16 4f2e20 6e4630 916a4c")
MILKY = ramp("6a4a36 8b684c ab8966 c6a985 dcc7a6")
FOAM = ramp("a08a70 c4b096 ddcfb8 efe6d6")
JUG = ramp("4f6a86 6a829b 8a9bae a9b5c1 d3dbe2")
CREMA = ramp("6e4524 95653a b98a58 d3ae7c")

# rows of each stage from the top down: how far the leaves reach left and right of the stem
STAGE = [(1, 2, 3, 3, 4, 3, 4, 3), (1, 3, 4, 5, 5, 6, 5, 5, 4, 3), (1, 3, 4, 5, 6, 6, 7, 6, 7, 7, 6, 5, 4)] + [(2, 3, 5, 5, 6, 6, 7, 7, 6, 7, 7, 6, 5, 4)] * 2
SHAPES = 2  # crowns drawn for each stage; each is also used mirrored


def bush(age, shape):
    """A ragged clump of small leaf dabs down to a short thick stem: light at the tips, dark inside and below."""
    rng, img, rows = A.random.Random(f"coffee{min(age, 3)}/{shape + 4}"), new(), STAGE[age]
    top = 15 - len(rows)
    for y in (13, 14, 15):
        for x in range(7, 9 + (y == 15)): img.putpixel((x, y), STEM[2 if x == 7 else 1 if x == 8 else 0])
    tone = {}
    for k, reach in enumerate(rows):
        for way in (-1, 1):
            n = max(1, reach + rng.choice((-1, 0, 0, 1)))
            for d in range(n):
                x = 7 - d if way < 0 else 8 + d
                if 0 <= x < 16 and not (k == len(rows) - 1 and x in (7, 8)): tone[x, top + k] = 0
    for (x, y) in tone:  # lit from above, and more so towards the rim
        rim, h = abs(x - 7.5) / 7, (y - top) / len(rows)
        tone[x, y] = 2.35 - h * 1.9 + rim * .9 + rng.uniform(-1.25, 1.25)
    done = set()
    for x, y in sorted(tone, key=lambda q: rng.random()):  # leaves: short dabs, slanting outwards
        if (x, y) in done: continue
        t = max(0, min(3, round(tone[x, y]))); way = -1 if x < 8 else 1
        for q in ((x, y), (x + way, y + rng.choice((0, 0, 1)))):
            if q in tone and q not in done:
                done.add(q); img.putpixel(q, LEAF[t])
    for x, y in tone:
        if (x, y - 1) not in tone and rng.random() < .4: img.putpixel((x, y), LEAF[4 if age < 3 else 3])
    inner = [q for q in tone if all((q[0] + a, q[1] + b) in tone for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    for q in rng.sample(inner, min(len(inner), (1, 3, 9, 7, 6)[age])):  # gaps, some with a twig in them
        img.putpixel(q, STEM[1] if rng.random() < .45 else (0, 0, 0, 0))
    if age > 2:  # coffee carries its flowers and cherries in tight bunches along the branches
        spots, rng = [], A.random.Random(f"bunches{shape}")
        for x, y in rng.sample(sorted(tone), len(tone)):
            if len(spots) < 8 and all((x + a, y + b) in tone for a, b in ((1, 0), (0, 1), (1, 1))) and all(max(abs(x - a), abs(y - b)) > 2 for a, b in spots): spots.append((x, y))
        for k, (x, y) in enumerate(spots):
            c = RED if age == 4 else UNRIPE if k > 5 else PETAL
            for dx, dy, t in ((0, 0, 3), (1, 0, 2), (0, 1, 1)) + (((1, 1, 0),) if k % 2 else ()): img.putpixel((x + dx, y + dy), c[t])
    return img


def cherries():
    img = new()
    for x, y in ((9, 1), (9, 2), (8, 3), (7, 4), (9, 4), (10, 5), (6, 5)): img.putpixel((x, y), STEM[2 if y < 4 else 1])
    dots(img, ".112.\n12332\n01221\n.001.", (10, 1), {str(i): v for i, v in enumerate(LEAF)})
    dots(img, ".12.\n1231\n0110", (3, 2), {str(i): v for i, v in enumerate(LEAF)})
    for cx, cy in ((4.8, 8.2), (11, 8.6), (7.8, 11.9)): shade(img, *ball(cx, cy, 3.3, 3.2), RED)
    return img


BEAN = "..1221.\n.134301\n1343021\n2430221\n1302210\n.01110."  # the 0s inside are the fold


def beans(c):
    """Three plump beans, each with the fold down its middle."""
    img, P = new(), {str(i): v for i, v in enumerate(c)}
    turned = "\n".join(row[::-1] for row in BEAN.replace("4", "3").split("\n"))
    dots(img, BEAN, (1, 2), P); dots(img, turned, (8, 4), P); dots(img, BEAN, (4, 9), P)
    return img


def heap(c):
    """A soft pile of powder with a lump rolled off, like Ashen's dusts."""
    img, rng = new(), A.random.Random("heap")
    lumps = [ball(*b) for b in ((9, 8, 4.4, 4.8), (9, 10.6, 6, 3.3), (3.2, 12.6, 1.9, 1.6))]
    shade(img, lambda x, y: any(i(x, y) for i, _ in lumps), lambda x, y: .95 - abs(x - 6.5) * .07 - (y - 4) * .06, c, noise=.45, rng=rng)
    for x, y in ((14, 13), (13, 14), (7, 14), (1, 10)): img.putpixel((x, y), c[1])
    return img


def jug(c, top=None, steam=True):
    """The glass jug Ashen uses for hot drinks: wide belly, short neck, handle on the right."""
    img = new()
    P = {str(i): v for i, v in enumerate(c)}
    P.update(a=JUG[0], b=JUG[1], c=JUG[2], d=JUG[3], e=JUG[4])
    dots(img, """
..bccccb....
.bdeedddb...
..b4333bbbb.
..b3322b..cb
.b333322b..b
b43332221b.b
be3322221bcb
bd3222211bb.
b32222111b..
.b221111b...
..abbbba....""", (2, 4), P)
    if top:
        for x in range(4, 10): img.putpixel((x + 1, 6), top[3 if x < 8 else 2])
        for x in range(5, 10): img.putpixel((x, 7), top[2 if x < 8 else 1])
    if steam:
        for x, y in ((7, 0), (6, 1), (7, 2), (8, 3)): img.putpixel((x, y), (168, 170, 174, 255) if y % 2 else (136, 138, 142, 255))
    return img


def espresso():
    """A small cup on a saucer."""
    china, img = ramp("6f6a68 948e8a b6b0a9 cfcac2 e4e0d8"), new()
    dots(img, """
...bcccb.....
..b777778b...
..d666655bbb.
..edddccb..b.
..eddccbabb..
..bdccbba....
...bbbaa.....
.bdddddccca..
..abbbbbaa...""", (1, 6), {"a": china[0], "b": china[1], "c": china[2], "d": china[3], "e": china[4], "5": CREMA[0], "6": CREMA[1], "7": CREMA[2], "8": CREMA[1]})
    for x, y in ((6, 2), (5, 3), (6, 4)): img.putpixel((x, y), (168, 170, 174, 255) if y % 2 else (136, 138, 142, 255))
    return img


def iced():
    img = jug(BREW, steam=False)
    ice = {"1": JUG[1], "2": JUG[2], "3": JUG[3], "4": JUG[4]}
    dots(img, "43\n32", (5, 7), ice); dots(img, "432\n321", (6, 10), ice)
    for k, (x, y) in enumerate(((10, 0), (9, 1), (9, 2), (8, 3), (8, 4), (7, 5), (7, 6))): img.putpixel((x, y), rgb("9c3a34") if k % 2 else rgb("cfc8bd"))
    return img


def coated():
    """Beans under a smooth coat: no fold, a soft shine."""
    img = new()
    for cx, cy in ((4.8, 5), (11.2, 6.8), (6.8, 11.4)): shade(img, *ball(cx, cy, 3.6, 3.1), CHOC)
    for x, y in ((6, 6), (12, 8), (8, 12), (7, 13), (5, 7)): img.putpixel((x, y), CHOC[1])
    return img


def tiramisu():
    """A square piece seen from the corner, cocoa on top."""
    sponge, cream, img = ramp("5e4028 84603c a98354 c9a673"), ramp("a38f72 c9b698 e2d5bb f1e8d5"), new()
    layers = (CHOC, cream, sponge, cream, sponge)
    for x in range(1, 15):
        d = abs(x + .5 - 8) / 2
        for y in range(16):
            if 2.2 + d <= y + .5 < 9.2 - d: img.putpixel((x, y), CHOC[2 if (x * 5 + y * 3) % 7 else 3])
        edge = int(9.2 - d)
        for k in range(6):
            c, y = layers[min(4, (k + 1) // 1 - (k > 3))], edge + k
            if y < 16: img.putpixel((x, y), c[(3 if c is not CHOC else 2) - (x > 7) - (k == 5)])
    for x, y in ((6, 5), (7, 5), (8, 6), (9, 6), (7, 7)): img.putpixel((x, y), CHOC[4])
    return img


SUN = ramp("4a1f0e 7a3a16 a8602a c98a48 e0b57c")
ICE = ramp("1f3a44 35606c 5a8c96 8ab4ba bcd8da")
GOLD = ramp("5a3c10 8f6a1e c49a36 e6c868 f6e8a8")


def tea(c, leaf=False, other=None):
    """A jug of fern tea; a gold leaf floats in the strong kinds, and the tea of both ferns is half and half."""
    img = jug(c)
    if other:
        right = jug(other)
        for x in range(7, 16):
            for y in range(16): img.putpixel((x, y), right.getpixel((x, y)))
    if leaf: dots(img, "..43\n.432\n321.\n1...", (5, 8), {str(i): v for i, v in enumerate(GOLD)})
    return img


def istikan():
    """Arabic chai: strong and red, in the small waisted glass, on its saucer with a spoon."""
    img, red = new(), ramp("2e0c08 5c1a0e 8e2e16 b84e22 d88a48")
    dots(img, """
...c.......
....c......
...c.......
.edddddc...
.e44332c...
.b43321b...
..b321b....
..b321b....
.b43321b...
.b44321b...
.b33211b...
..bcccb....
affddddeeb.
.abbbbbbba.""", (2, 1), {**{str(i): v for i, v in enumerate(red)}, "a": JUG[0], "b": JUG[1], "c": JUG[2], "d": JUG[3], "e": JUG[4], "f": GOLD[3]})
    for x, y in ((10, 12), (11, 11), (12, 10), (13, 9), (13, 8)): img.putpixel((x, y), GOLD[2])
    img.putpixel((14, 7), GOLD[4])
    return img


def main(lang):
    looks = {}
    for i in range(5):
        for k in range(SHAPES):
            for way, img in (("", bush(i, k)), ("_m", bush(i, k).transpose(A.Image.FLIP_LEFT_RIGHT))):
                n = f"block/coffee_bush_{i}_{k}{way}"
                store(img, n); looks.setdefault(f"age={i}", []).append({"model": NS + n})
                save(f"models/{n}.json", {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": NS + n}})
    save("blockstates/coffee_bush.json", {"variants": looks})  # the game picks one by position, as with Ashen's berry bushes
    things = {"coffee_cherries": cherries(), "coffee_beans": beans(RAW), "roasted_coffee_beans": beans(ROAST), "ground_coffee": heap(ROAST),
              "coffee": jug(BREW), "espresso": espresso(), "latte": jug(MILKY, FOAM), "mocha": jug(CHOC, FOAM), "iced_coffee": iced(), "chocolate_coffee_beans": coated(), "tiramisu": tiramisu(),
              "sun_fern_tea": tea(SUN), "ice_fern_tea": tea(ICE), "golden_sun_tea": tea(SUN, True), "golden_ice_tea": tea(ICE, True), "twin_fern_tea": tea(SUN, True, ICE), "iraqi_chai": istikan()}
    for n, img in things.items():
        store(img, "item/" + n); flat(n); lang["item.wildorchard." + n] = n.replace("_", " ").title()
    lang["item.wildorchard.iraqi_chai"] = "Arabic Chai"
    lang["item.wildorchard.coffee_beans"] = "Green Coffee Beans"
    lang["item.wildorchard.tiramisu"] = "Slice of Tiramisu"  # Farmer's Spell has a spell book called Tiramisu
    lang["block.wildorchard.coffee_bush"] = "Coffee Bush"
