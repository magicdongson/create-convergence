"""Art for the fruit of other mods (olives, coconuts, black apples, gildfruit); art.py calls main(lang)."""
import art as A
from art import new, shade, ball, union, dots, pal, ramp, rgb, store, flat, save, solid, stem, model, blocks, NS, WOOD, LEAF, CREAM, CRUST

OLIVE = ramp("2d3512 4f5e1d 748528 9cac42 cfd884")
DARK = ramp("24142a 42264c 623a6c 875a90 bd95c2")
PIT = ramp("4a2c18 7a4e2c a87546 cb9a63 e8c48e")
HUSK = ramp("2c1810 4a2a1b 6b4029 8a5a3a b08058")
MILK = ramp("9aa9ad cfdadb e9f0ef f8fbfa ffffff")
BLACK = ramp("0c0812 1c1428 32244a 503a78 8f74bf")
GOLD = ramp("8a3f0c c8701a f0a52c fbcf57 fff3b4")
FLESHY = {"black_apple": ramp("3a1f4d 6d4387 9a6bb4 c39bd6 ecd4f5"), "gildfruit": ramp("b8661a eab04a f9d578 fdeaa8 fffbe2")}
A.SHAPE["olive"] = [(.25, .5), (.5, 1), (1.25, 1.25), (.5, 1), (.25, .5)]
A.SHAPE["coconut"] = [(.5, 1.75), (1, 2.75), (1, 3.25), (2, 3.5), (1, 3.25), (1, 2.75), (.5, 1.75)]
A.SHAPE["black_apple"] = A.SHAPE["apple"]
A.SHAPE["gildfruit"] = A.SHAPE["pear"]
A.FRUIT["black_apple"] = dict(item="black_apple", slice="black_apple_slice", skin=BLACK, leaf=ramp("17131d 2b2436 443a55 63567a 8c7da6"), flesh=FLESHY["black_apple"])
A.FRUIT["gildfruit"] = dict(item="gildfruit", slice="gildfruit_slice", skin=GOLD, leaf=ramp("7a4a10 a86a18 d8962c f3bd4c fde08a"), flesh=FLESHY["gildfruit"])
A.FRUIT["olive"] = dict(skin=OLIVE, leaf=LEAF, flesh=ramp("5d6b24 8c9b3c b7c265 d6dd96 f0f2cb"))
A.FRUIT["coconut"] = dict(skin=HUSK, leaf=LEAF, flesh=MILK)
for n in ("black_apple", "gildfruit"): A.FILL[n] = A.FRUIT[n]["skin"]
A.FILL["black_apple"] = ramp("1c1028 3f2458 65398a 8d5cb5 c9a3e6")


def coconut_flesh():
    img, rng = new(32), A.random.Random("coco")
    for y in range(32):
        for x in range(32):
            d = A.math.hypot((x + .5 - 16) / 14, (y + .5 - 14) / 14)
            img.putpixel((x, y), HUSK[1] if d > .97 else HUSK[2] if d > .84 else MILK[4] if d > .74 else MILK[3 if rng.random() < .7 else 2] if d > .52 else MILK[1] if d > .46 else rgb("b9c9ce"))
    return img


def olives_on_board(cuts):
    """Six olives; with every cut two of them lose their stone, which rolls to the front."""
    e = []
    spots = ((5, 5), (8, 4.25), (11, 5.25), (5.5, 8.25), (8.5, 7.75), (11.25, 8.75))
    for i, (x, z) in enumerate(spots):
        body, tall = solid(A.SHAPE["olive"], (x, 2.75, z), 1, tex="#skin" if i % 2 else "#dark")
        done = i < cuts * 2
        e += body
        if done:  # the open end of a pitted olive
            f = {d: {"uv": [0, 0, 1, 1], "texture": "#hole"} for d in ("up", "north", "south", "east", "west")}
            e.append(A.el((x - .25, tall - .05, z - .25, x + .25, tall + .05, z + .25), f))
            px, pz = 4.5 + i * 1.4, 11.5 + (i % 2) * .9
            f = {d: {"uv": [2, 2, 4, 4], "texture": "#hole"} for d in ("up", "down", "north", "south", "east", "west")}
            e.append(A.el((px - .5, 0, pz - .25, px + .5, .5, pz + .25), f))
        else: e.append(stem(x, z, tall - .1, tall + .5, .25))
    return model(e, {"skin": NS + "block/olive", "dark": NS + "block/olive_dark", "hole": NS + "block/olive_pit", "particle": NS + "block/olive"})


def pit_tile():
    img, rng = new(), A.random.Random("pit")
    for y in range(16):
        for x in range(16): img.putpixel((x, y), OLIVE[0] if x < 2 and y < 2 else PIT[1 + rng.randrange(3)])
    return img


def pitted():
    img = new()
    for cx, cy, c in ((5, 5.5, OLIVE), (11, 6.5, DARK), (7.2, 11, OLIVE)):
        shade(img, *ball(cx, cy, 3.7, 3.3), c)
        for x, y, k in ((0, 0, 0), (-1, 0, 0), (0, -1, 0), (-1, -1, 0), (-2, -1, 4), (0, 1, 3), (-1, 1, 3)): img.putpixel((int(cx) + x, int(cy) + y), c[k])
    return img


def olive_pit():
    img = new()
    for cx, cy in ((5.2, 6), (10.6, 10)):
        shade(img, *ball(cx, cy, 3.6, 2.5), PIT)
        for k in range(-2, 2): img.putpixel((int(cx) + k, int(cy)), PIT[1])
    return img


def marinated():
    img = A.item_jam("lemon")
    glass = A.GLASS
    c = ramp("8f7a1c b89f2c d5c04a e6d877 f5eeb0")
    for y in range(5, 14):
        for x in range(3, 13):
            if img.getpixel((x, y)) in A.FILL["lemon"] or img.getpixel((x, y)) in A.CREAM: img.putpixel((x, y), c[3 if x < 7 else 2])
    for x, y, p in ((5, 7, OLIVE), (8, 6, DARK), (9, 9, OLIVE), (6, 10, DARK), (9, 11, OLIVE)):
        dots(img, "23\n12", (x, y), {str(i): v for i, v in enumerate(p)})
        img.putpixel((x + 1, y), p[4])
    return img


def focaccia():
    img = new()
    i, l = ball(8, 8.6, 7.4, 5.6)
    shade(img, lambda x, y: i(x, y) or i(x, y - 2), lambda x, y: .4 if not i(x, y) else .95 - (x + y) * .02, CRUST)
    for x, y, p in ((5, 6, OLIVE), (9, 5, DARK), (11, 8, OLIVE), (7, 9, DARK), (4, 9, OLIVE), (9, 11, OLIVE)):
        img.putpixel((x, y), p[3]); img.putpixel((x + 1, y), p[2]); img.putpixel((x, y + 1), p[2]); img.putpixel((x + 1, y + 1), p[1])
    for x, y in ((7, 7), (10, 10), (3, 7), (6, 11), (12, 6)): img.putpixel((x, y), rgb("c93b2a"))
    for x, y in ((8, 8), (6, 5), (12, 10), (5, 11)): img.putpixel((x, y), LEAF[3])
    return img


def salad():
    img = new()
    bowl = ramp("3a2415 5f3d22 84582f a8753f c99a5c")
    shade(img, lambda x, y: ((x - 8) / 7) ** 2 + ((y - 8) / 6.4) ** 2 <= 1 and y > 7.5, lambda x, y: .85 - (x - 2) * .045 - (y - 8) * .05, bowl)
    top, _ = ball(8, 7, 6.6, 3.8)
    rng = A.random.Random("salad")
    shade(img, top, lambda x, y: .35 + rng.random() * .6, ramp("2a5a20 3f7f2a 5fa038 86c04e b9dc7e"))
    for x, y, p in ((4, 6, OLIVE), (8, 4, DARK), (10, 7, DARK), (7, 8, OLIVE)):
        dots(img, "32\n21", (x, y), {str(i): v for i, v in enumerate(p)}); img.putpixel((x, y), p[4])
    for x, y in ((6, 5), (11, 5), (5, 8), (9, 9)): img.putpixel((x, y), rgb("d8402e")); img.putpixel((x + 1, y), rgb("ef7a5c"))
    for x, y in ((7, 6), (12, 7), (3, 7)): img.putpixel((x, y), rgb("f3e6f0"))
    return img


def coconut_slice():
    img = new()
    crescent = lambda x, y: A.math.hypot(x - 8, y - 2.6) <= 9.4 and A.math.hypot(x - 8, y + 2.2) > 9 and y > 3
    shade(img, crescent, lambda x, y: .9 - (x - 3) * .03, MILK)
    for y in range(16):
        for x in range(16):
            if img.getpixel((x, y))[3]:
                d = A.math.hypot(x + .5 - 8, y + .5 - 2.6)
                if d > 8.5: img.putpixel((x, y), HUSK[0])
                elif d > 7.5: img.putpixel((x, y), HUSK[3] if x < 7 else HUSK[2])
    return img


def macaroon():
    img, rng = new(), A.random.Random("mac")
    c = ramp("8a5a2a c99a58 eed9a8 f9efd2 ffffff")
    i, l = ball(8, 8.6, 6.2, 5.4)
    shade(img, lambda x, y: i(x, y) and y < 13, l, c, noise=.45, rng=rng)
    for x in range(3, 13):
        for y in (11, 12):
            if img.getpixel((x, y))[3]: img.putpixel((x, y), ramp("2a160e 43251a 5e3826")[0 if y == 12 else 1 + (x < 7)])
    return img


def main(lang):
    for n in ("black_apple", "gildfruit"):
        base = "apple" if n == "black_apple" else "pear"
        store(A.skin(n, A.FRUIT[n]["skin"]), "block/" + n)
        f = A.FRUIT[base]
        # the cross-section and slice of the fruit it is shaped like, in its own colours
        A.FRUIT[base] = A.FRUIT[n]
        fl, sl = A.flesh(base), A.item_slice(base)
        A.FRUIT[base] = f
        store(fl, f"block/{n}_flesh"); store(sl, f"item/{n}_slice"); store(A.item_jam(n), f"item/{n}_jam")
    store(A.skin("olive", OLIVE), "block/olive"); store(A.skin("olive", DARK), "block/olive_dark"); store(pit_tile(), "block/olive_pit")
    store(A.skin("coconut", HUSK), "block/coconut"); store(coconut_flesh(), "block/coconut_flesh")
    for i in range(4):
        for n in ("black_apple", "gildfruit", "coconut"): save(f"models/chopping_board/{n}/{i}.json", A.on_board(n, i))
        save(f"models/chopping_board/olive/{i}.json", olives_on_board(i))
    seeds = A.item_seeds("apple")
    old = ramp("26120b 4a2413 733a1e 9a5530 c98556")
    for y in range(16):
        for x in range(16):
            if seeds.getpixel((x, y)) in old: seeds.putpixel((x, y), GOLD[old.index(seeds.getpixel((x, y)))])
    water = A.item_juice("lemon")
    swap = dict(zip(A.FILL["lemon"], ramp("8fa5a8 c3d3d3 dde8e6 eef5f3 ffffff")))
    for y in range(16):
        for x in range(16):
            if water.getpixel((x, y)) in swap: water.putpixel((x, y), swap[water.getpixel((x, y))])
    dots(water, ".00.\n0230\n0330\n.00.", (1, 1), {"0": HUSK[2], "2": MILK[2], "3": MILK[4]})
    things = {"pitted_olives": pitted(), "olive_pit": olive_pit(), "marinated_olives": marinated(), "olive_focaccia": focaccia(), "olive_salad": salad(), "coconut_slice": coconut_slice(),
              "coconut_macaroon": macaroon(), "coconut_water": water, "gildfruit_seeds": seeds}
    for n, img in things.items(): store(img, "item/" + n)
    for n in [*things, "black_apple_slice", "black_apple_jam", "gildfruit_slice", "gildfruit_jam"]:
        flat(n); lang["item.wildorchard." + n] = n.replace("_", " ").title()
