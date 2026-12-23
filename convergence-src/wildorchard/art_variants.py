"""Art for the variants of a fruit: golden, enchanted and honeyed apples, carrots, root fruit, everything dried, and their dishes.
art.py calls main(lang) after art_guests, whose shapes and colours are used here too."""
import art as A
import art_guests as G
from art import new, shade, ball, dots, ramp, rgb, store, flat, save, model, blocks, NS, LEAF, CREAM
from art_guests import GOLD, HUSK, MILK

ORANGE = ramp("7c3206 b9510c e8781a f99a3c ffc98a")
ROOT = ramp("1f1510 3b2a20 594234 7a5e4a a68a70")
AMBER = ramp("6e2a0a a8480f d9761c f2a640 ffdf9a")
YOLK = ramp("b07a1e e3b548 f7d980 fdeeb4 fffbe2")
GREENS = ramp("16301a 2f6429 4c8a36 78b04a a9d272")
A.FRUIT.update({
    "golden_apple": dict(skin=GOLD, leaf=ramp("7a4a10 a86a18 d8962c f3bd4c fde08a"), flesh=YOLK, like="apple"),
    "honeyed_apple": dict(skin=AMBER, leaf=LEAF, flesh=ramp("a8661c dc9c3c f3c567 fbdf98 fff4cf"), like="apple"),
    "carrot": dict(skin=ORANGE, leaf=GREENS, flesh=ramp("b9510c e8781a f99a3c ffbd6b ffdca8")),
    "golden_carrot": dict(skin=GOLD, leaf=ramp("5a6a14 8a9a24 b8c43c dce06a f6f4b0"), flesh=YOLK),
    "root_fruit": dict(skin=ROOT, leaf=LEAF, flesh=ramp("8f6b4c c9a57c e4c9a2 f3e2c4 fdf6e6")),
    "golden_root_fruit": dict(skin=GOLD, leaf=LEAF, flesh=YOLK),
})
A.FRUIT["enchanted_golden_apple"] = A.FRUIT["golden_apple"]
for n in ("golden_apple", "honeyed_apple", "enchanted_golden_apple"):
    A.SHAPE[n] = A.SHAPE["apple"]
    A.FILL[n] = A.FRUIT[n]["skin"]
A.FILL.update(carrot=ORANGE, golden_carrot=GOLD, root_fruit=ramp("4a2a1a 7c4a30 a86a48 c98f6a e8c0a0"), golden_root_fruit=GOLD)
A.FILL["enchanted_golden_apple"] = ramp("7a2a5c b8568a e89a5c fbcf57 fff3b4")
CARROT = [(.5, 1), (1.5, 1.75), (2, 1.75), (2, 1.5), (2, 1.25), (1.5, 1), (1, .5)]
POD = [(.75, 1.25), (1, 2), (1.5, 2.75), (3, 3), (1.5, 2.75), (1, 2), (.75, 1.25)]
LYING = {"carrot": CARROT, "golden_carrot": CARROT, "root_fruit": POD, "golden_root_fruit": POD}


def side(name):
    """32x32 sheet for something that lies on its side: length runs to the right, the upper half is the flank, the lower half the top."""
    img, c, rng = new(32), A.FRUIT[name]["skin"], A.random.Random(name + "side")
    pod = name.endswith("root_fruit")
    for y in range(32):
        for x in range(32):
            v = (y % 16 + .5) / 16
            l = (.8 - .6 * v if y < 16 else .72 - abs(v - .4) * .5) + (rng.random() - .5) * .14
            if pod: l += .2 * A.math.sin(v * 25)  # ribs along the pod
            elif rng.random() < .16 and x % 5 == 2: l -= .3  # growth rings of a carrot
            img.putpixel((x, y), c[min(4, max(1, 1 + int(max(0, min(.99, l)) * 4)))])
    return img


def disc(name):
    """The round cut of something that lies on its side."""
    img, c, s, rng = new(32), A.FRUIT[name]["flesh"], A.FRUIT[name]["skin"], A.random.Random(name + "disc")
    pod = name.endswith("root_fruit")
    for y in range(32):
        for x in range(32):
            u, v = x + .5 - 16, y + .5 - 16
            d, a = A.math.hypot(u, v) / 14, A.math.atan2(v, u)
            col = c[3] if rng.random() < .6 else c[2]
            if pod:
                if .38 < d < .58 and A.math.cos(a * 5) > .55: col = s[1]  # five seeds
                elif d < .2: col = c[4]
            else:
                if d < .4: col = c[4] if d < .28 else c[1]
                elif abs(A.math.sin(a * 6)) < .16: col = c[1]
            if d > .84: col = s[2]
            img.putpixel((x, y), col)
    return img


def lying_on_board(name, cuts):
    shape, scale = LYING[name], 1.25
    bs, tall = blocks(shape, scale)
    R = max(b[3] for b, _ in bs)
    edge = [tall * i / (cuts + 1) for i in range(cuts + 2)]
    e, ends = [], ("west", "east")
    for i in range(cuts + 1):
        gap = (i - cuts / 2) * 1.1
        for (x0, y0, z0, x1, y1, z1), hide in bs:
            a, b = max(-y1, edge[i]), min(-y0, edge[i + 1])
            if b - a < .01: continue
            cut = dict(west=a > -y1 + 1e-6, east=b < -y0 - 1e-6)
            u0, u1 = 16 * a / tall, 16 * b / tall
            flank = [8 * (1 - (x + R) / (2 * R)) for x in (x1, x0)]
            top = [8 + 8 * (z + R) / (2 * R) for z in (z0, z1)]
            f = {"south": dict(uv=[u0, flank[0], u1, flank[1]]), "north": dict(uv=[u1, flank[0], u0, flank[1]]), "up": dict(uv=[u0, top[0], u1, top[1]]), "down": dict(uv=[u0, top[1], u1, top[0]])}
            for d in ("north", "south"):
                if d in hide: del f[d]
            for v in f.values(): v["texture"] = "#skin"
            for d, old in zip(ends, ("up", "down")):
                lo, hi = [8 + 7 * z / R for z in (z0, z1)], [8 - 7 * x / R for x in (x1, x0)]
                if cut[d]: f[d] = dict(uv=[lo[0], hi[0], lo[1], hi[1]] if d == "west" else [lo[1], hi[0], lo[0], hi[1]], texture="#flesh")
                elif old not in hide: f[d] = dict(uv=[u0, 2, min(16, u0 + 1), 4], texture="#skin")
            for v in f.values(): v["uv"] = [A.num(max(0, min(16, q))) for q in v["uv"]]
            X = 8 - tall / 2 + gap
            e.append(A.el((X + a, R + x0, 8 + z0, X + b, R + x1, 8 + z1), f))
    if name.endswith("carrot") and not cuts:  # what is left of the greens
        x = 8 - tall / 2
        for dy, dz, w in ((0, 0, 1.75), (.75, -.75, 1.25), (-.5, .75, 1.25)):
            f = {d: {"uv": [0, 0, 4, 2], "texture": "#leaf"} for d in ("up", "down", "north", "south", "west")}
            e.append(A.el((x - w, R + dy - .25, 7.75 + dz, x, R + dy + .25, 8.25 + dz), f))
    b = NS + "block/" + name
    return model(e, {"skin": b, "flesh": b + "_flesh", "particle": b, **({"leaf": b + "_greens"} if name.endswith("carrot") else {})})


def greens(name):
    img, rng = new(), A.random.Random(name + "g")
    for y in range(16):
        for x in range(16): img.putpixel((x, y), A.FRUIT[name]["leaf"][1 + rng.randrange(3)])
    return img


def like(name, base, draw):
    """Draw with the shape of one fruit and the colours of another."""
    keep = A.FRUIT[base]
    A.FRUIT[base] = A.FRUIT[name]
    try: return draw(base)
    finally: A.FRUIT[base] = keep


def coin(img, cx, cy, r, c, s, seeds=False):
    """A round slice seen a little from above, with its rim below."""
    shade(img, ball(cx, cy + 1.2, r, r * .86)[0], lambda x, y: .6 - (x - cx) * .06, s)
    shade(img, ball(cx, cy, r, r * .86)[0], lambda x, y: .85 - (x - cx + y - cy) * .05, [s[1], s[2]] + c[2:])
    shade(img, ball(cx, cy, r - 1.1, (r - 1.1) * .86)[0], lambda x, y: .85 - (x - cx + y - cy) * .07, c, outline=False)
    n = 5 if seeds else 6
    for k in range(n):
        a = k * A.math.tau / n - A.math.pi / 2
        x, y = int(cx + A.math.cos(a) * r * .5), int(cy + A.math.sin(a) * r * .43)
        img.putpixel((x, y), s[0] if seeds else c[1])
    img.putpixel((int(cx), int(cy)), c[4])


def coins(name):
    img, c, s = new(), A.FRUIT[name]["flesh"], A.FRUIT[name]["skin"]
    if name.endswith("root_fruit"): coin(img, 8, 7.4, 6.6, c, s, True)
    else:
        coin(img, 10.6, 5, 4.2, c, s); coin(img, 5.6, 9.6, 4.6, c, s)
    return img


def dry(c, much=.38):
    """Colours after a long time in the sun."""
    return [tuple(int(p * (1 - much) + q * much) for p, q in zip(x[:3], (112, 58, 20))) + (255,) for x in c]


def dried(name):
    img, f, rng = new(), A.FRUIT[name], A.random.Random(name + "dry")
    gold = "golden" in name or name == "gildfruit"
    c, s = dry(f["flesh"], .14 if gold else .34), dry(f["skin"], .1 if gold else .25)
    base = f.get("like", {"black_apple": "apple", "gildfruit": "pear"}.get(name, name))
    if name.endswith("carrot") or name.endswith("root_fruit"):
        for cx, cy, r in ((11, 4.6, 3.5), (4.8, 6.4, 3.7), (9.4, 11.2, 3.7)):
            shade(img, ball(cx, cy, r, r * .8)[0], lambda x, y: .85 - (x - cx + y - cy) * .09, [s[0], s[1]] + c[2:], noise=.35, rng=rng)
            for dx, dy in ((0, 0), (-1, 1), (1, -1)): img.putpixel((int(cx) + dx, int(cy) + dy), c[1])
    elif name == "enchanted_golden_apple" or base == "apple":
        for cx, cy in ((10.4, 5.4), (5.6, 10)):
            ring = lambda x, y: A.math.hypot(x - cx, y - cy) <= 4.9 + .35 * A.math.sin(A.math.atan2(y - cy, x - cx) * 5)
            shade(img, ring, lambda x, y: .85 - (x - cx + y - cy) * .06, [s[1], s[2]] + c[2:], noise=.3, rng=rng)
            for dx in (-1, 0):
                for dy in (-1, 0): img.putpixel((int(cx) + dx, int(cy) + dy), s[0] if dy < 0 else (0, 0, 0, 0))
    elif base == "pear":
        for cx, cy in ((10.6, 4.2), (5, 7.6)):
            i, _ = A.union(ball(cx, cy + 3, 3.7, 3.6), ball(cx + .4, cy - .8, 2.1, 2.9))
            shade(img, i, lambda x, y: .85 - (x - cx + y - cy) * .07, [s[1], s[2]] + c[2:], noise=.35, rng=rng)
            for dx, dy in ((0, 3), (-1, 3), (0, 4), (0, 0)): img.putpixel((int(cx) + dx, int(cy) + dy), c[1])
    elif base in ("orange", "lemon"):
        r = 6.6 if base == "orange" else 6
        pith = dry(CREAM, .2)
        for y in range(16):
            for x in range(16):
                u, v = x + .5 - 8, (y + .5 - 8) * 1.06
                d, a = A.math.hypot(u, v), A.math.degrees(A.math.atan2(v, u)) % 45
                if d > r: continue
                col = c[3] if (x * 7 + y * 3) % 5 == 0 else c[2]
                if min(a, 45 - a) < 26 / max(d, 1) or d < 1.2: col = pith[2]
                if d > r - 1.7: col = pith[3 if u + v < 0 else 1]
                if d > r - 1: col = s[2] if u + v < 0 else s[0]
                img.putpixel((x, y), col)
    elif base in ("plum", "cherry"):
        spots = ((5, 5.4, 4.1), (11, 6.8, 3.9), (7, 11.4, 3.8)) if base == "cherry" else ((10.2, 5.4, 4.9), (5.6, 10, 5))
        for cx, cy, r in spots:
            shade(img, *ball(cx, cy, r, r * .86), dry(f["skin"], .22))
            for k in range(-2, 2):  # wrinkles
                img.putpixel((int(cx) + k, int(cy + k * .5)), dry(f["skin"], .22)[1])
                img.putpixel((int(cx) + k + 1, int(cy - 2 + k * .4)), dry(f["skin"], .22)[4 if k < 0 else 1])
    else:  # coconut chips
        for x0, y0, bend in ((2, 3, 1), (6, 6, -1), (1, 9, 1)):
            for x in range(9):
                y = y0 + round(bend * A.math.sin(x / 8 * A.math.pi) * 2)
                for k, col in enumerate((HUSK[3], MILK[4], MILK[3 if x % 3 else 2], MILK[1])): img.putpixel((x0 + x, y + k), rgb("f0d8a8") if col == MILK[4] and x > 6 else col)
    return img


def bowl(fill, seed):
    """A wooden bowl with something in it."""
    img, rng = new(), A.random.Random(seed)
    shade(img, lambda x, y: ((x - 8) / 7) ** 2 + ((y - 8) / 6.4) ** 2 <= 1 and y > 7.5, lambda x, y: .85 - (x - 2) * .045 - (y - 8) * .05, ramp("3a2415 5f3d22 84582f a8753f c99a5c"))
    shade(img, ball(8, 7, 6.6, 3.8)[0], lambda x, y: .35 + rng.random() * .6, fill)
    return img


def bits(img, spots, c):
    for x, y in spots:
        dots(img, "32\n21", (x, y), {str(i): v for i, v in enumerate(c)}); img.putpixel((x, y), c[4])


def dishes():
    glazed = bowl(ramp("7a3a08 b8661a dc8f2c f3b850 ffe39a"), "glaze"); bits(glazed, ((3, 6), (6, 4), (10, 4), (8, 7), (11, 7), (5, 8)), ORANGE)
    crumble = bowl(ramp("7a4a1c b07c3a d6a75c ecc985 fbe8bd"), "crumble"); bits(crumble, ((4, 6), (9, 4), (8, 8), (11, 6)), G.FLESHY["black_apple"])
    stew = bowl(ramp("3c2010 683a1e 8e5530 b0754a d0a074"), "stew"); bits(stew, ((4, 5), (9, 5), (7, 8)), A.FRUIT["root_fruit"]["flesh"]); bits(stew, ((6, 4), (11, 7)), ORANGE)
    for x, y in ((8, 6), (5, 8), (12, 5)): stew.putpixel((x, y), LEAF[4])
    salad = bowl(ramp("8a5a10 c8901c ecbc3e fad968 fff3b4"), "gold"); bits(salad, ((4, 5), (10, 4), (7, 8)), YOLK); bits(salad, ((7, 4), (11, 7)), A.FRUIT["apple"]["skin"]); bits(salad, ((4, 8),), A.FRUIT["pear"]["skin"])
    return {"honey_glazed_carrots": glazed, "black_apple_crumble": crumble, "root_fruit_stew": stew, "golden_fruit_salad": salad}


def main(lang):
    things = dishes()
    for n in ("golden_apple", "enchanted_golden_apple", "honeyed_apple"):
        store(like(n, "apple", lambda b, n=n: A.skin(n, A.FRUIT[n]["skin"])), "block/" + n); store(like(n, "apple", A.flesh), f"block/{n}_flesh")
        things[n + "_slice"] = like(n, "apple", A.item_slice)
        for i in range(4): save(f"models/chopping_board/{n}/{i}.json", A.on_board(n, i))
    for n in LYING:
        store(side(n), "block/" + n); store(disc(n), f"block/{n}_flesh")
        if n.endswith("carrot"): store(greens(n), f"block/{n}_greens")
        things[n + "_slice"] = coins(n)
        for i in range(4): save(f"models/chopping_board/{n}/{i}.json", lying_on_board(n, i))
    for n in ("golden_apple", "enchanted_golden_apple", "honeyed_apple", *LYING): things[n + "_jam"] = A.item_jam(n)
    for n in ("black_apple", "gildfruit", "enchanted_golden_apple", "root_fruit", "golden_root_fruit"): things[n + "_juice"] = A.item_juice(n)
    for n in ("apple", "pear", "plum", "orange", "lemon", "cherry", "coconut", "black_apple", "gildfruit", "golden_apple", "enchanted_golden_apple", "honeyed_apple", *LYING):
        things["dried_" + ("cherries" if n == "cherry" else n)] = dried(n)
    for n, img in things.items():
        store(img, "item/" + n); flat(n); lang["item.wildorchard." + n] = n.replace("_", " ").title()
    for n in ("dried_plum",): lang["item.wildorchard." + n] = "Prunes"
