#!/usr/bin/env python3
"""All knives and cleavers of the pack, drawn as two families that belong together.
    python3 convergence-src/tools/knife_art.py
Writes into the pack "Convergence Fixes". Every knife has the same angle, the same length, the same handle and bolster in the same place
and light on the edge, not on the spine; every cleaver too. What makes each its own stays: the material, the shape of the blade
(fang, sickle, flame, anchor ...) and its accents. All drawn here, nothing is taken from the mods.
o outline  i spine  m middle  l light  h edge  a A accents  g G bolster  w v W handle  p P end of the handle"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import Sprite, ramp, write

PACK = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "minecraft", "resourcepacks", "Convergence Fixes")

HANDLE = """
................
................
................
................
................
................
................
................
................
................
....Gg..........
...wvGg.........
..wvWog.........
.pvWo...........
.Ppo............
................
"""
def clip(v, a=0.0, b=1.0): return max(a, min(b, v))
def swell(t): return math.sin(math.pi * clip(t))


# along the blade t runs from 0 at the bolster to 1 at the tip; every shape gives where spine and edge lie across it, in pixels/0.7
SHAPES = {
    "plain": lambda t, p: (-2.6 + 5 * clip((t - .7) / .3) ** 1.3, 3.6),
    "chef": lambda t, p: (-2.6, 5.6 - 6.4 * t ** 1.6),
    "chipped": lambda t, p: (-2.6 - (p % 8 in (3, 4)) * 1.1 + 5 * clip((t - .72) / .28), 4.6 - (p % 7 in (1, 2)) * 1.9 - 1.2 * clip((t - .8) / .2)),
    "narrow": lambda t, p: (-1.6 - 1.2 * t ** 2 + 1.5 * clip((t - .9) / .1), 3.1 - 1.4 * t ** 2 - 1.2 * clip((t - .75) / .25)),
    "broad": lambda t, p: (-3.6 + 6 * clip((t - .82) / .18), 4.6),
    "curved": lambda t, p: (-2.6 - 1.8 * t ** 2, 3.6 + 2.2 * swell(t * .95) - 5.5 * clip((t - .55) / .45) ** 1.6),
    "fang": lambda t, p: (-2.6 - .9 * swell(t) + 5.6 * t ** 2.2, 4.6 - .6 * swell(t * 1.2) + .4 * t),
    "serrated": lambda t, p: (-2.6 + 3 * clip((t - .85) / .15), 3.6 + (1.6 if p % 5 in (0, 1, 2) and t < .85 else -.4)),
    "leaf": lambda t, p: (-1.6 - 2.1 * swell(t * .8 + .12) + 2.6 * clip((t - .75) / .25), 1.7 + 2.9 * swell(t * .8 + .15) - 2.6 * clip((t - .7) / .3)),
    "flame": lambda t, p: (-2.6 - (p % 7 in (4, 5)) * 1.4 + 3 * clip((t - .85) / .15), 3.6 + (2.6 if p % 6 in (0, 1, 2) else -.6) - 2 * clip((t - .8) / .2)),
    "khopesh": lambda t, p: (.4, 4.6) if t < .16 else (-2.6 + 1.6 * (t < .34), 5.6 - 1.1 * (t > .28)) if t < .5 else (-3.6, 2.6 + 1.2 * swell((t - .5) * 2)) if t < .9 else (-2.6, 1),
    "split": lambda t, p: (-2 - 2.6 * swell(t * .9), 2.6 + 3 * swell(t * .9) - 1.5 * clip((t - .85) / .15)),
    "twin": lambda t, p: (-4.6 + 2.5 * (t < .1), 5.6 - 1.5 * (t < .1) if t < .72 else 1),
    "cleaver": lambda t, p: (-3.6, 6.6),
    "butcher": lambda t, p: (-4.6, 7.6 - (t > .85) * 2),
    "dented": lambda t, p: (-3.6 + (p % 9 == 4) * 1.5, 6.6 - (p % 6 == 1) * 2),
}
LONG = {"cleaver": 24.6, "butcher": 24.6, "dented": 24.6, "broad": 26.6, "narrow": 28.6, "curved": 27.6}
DRAWN = {   # two that no blade across a line can describe
"sickle": """
.........oooo...
.......oolllhoo.
......oimloolhho
......omo...olho
......oo.....oho
.............oho
............oiho
............omo.
......oo...oimo.
.....oimooomlo..
.....oimmmllo...
......omlloo....
.......ooo......
""",
"anchor": """
.........ooooooo
........ohlllmmo
.........oooimlo
.........oaiomlo
........oailoomo
.......oailo.olo
......oailo..oho
.....oailo...oo.
.....oilo.......
.....olo........
......o.........
""",
}


def blade(shape):
    """Sprite with letters for colours: {(x, y): letter}"""
    if shape in DRAWN:
        return {(x, y): c for y, row in enumerate(DRAWN[shape].strip("\n").split("\n")) for x, c in enumerate(row) if c != "."}
    vein = shape == "vein"
    f, end, at = SHAPES["plain" if vein else shape], LONG.get(shape, 27.0), {}
    for y in range(16):
        for x in range(16):
            p, q = x + 15 - y, x - 15 + y
            if not 10 <= p <= end or (p == 10 and q < 1): continue
            t = (p - 10) / (end - 10)
            s, e = f(t, p)
            if s <= q <= e: at[x, y] = (q - s) / max(1, e - s), t, q
    if shape == "chipped": at = {k: v for k, v in at.items() if sum((k[0] + i, k[1] + j) in at for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))) > 1}      # no loose pixels
    if shape == "twin": at = {k: v for k, v in at.items() if not (v[1] > .34 and v[2] in (1, 2))}
    edge = {k for k in at if any((k[0] + i, k[1] + j) not in at for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
    inside, out = {k: v for k, v in at.items() if k not in edge}, {k: "o" for k in edge}
    if not inside: return out
    rows = {}
    for (x, y) in inside: rows.setdefault(x + 15 - y, []).append(x)
    for (x, y), (_, t, q) in inside.items():
        r = sorted(rows[x + 15 - y]); k, n = r.index(x), len(r)
        c = "h" if k == n - 1 else "i" if k == 0 and n > 2 else "l" if k == n - 2 and n > 2 else "m"
        if n == 1: c = "l"
        if n == 2 and k == 0: c = "m"
        out[x, y] = c
        if vein and .12 < t < .8 and n > 1 and k == n - 2: out[x, y] = "a" if (x + y) % 3 else "A"
        if vein and n > 2 and k == n - 3: out[x, y] = "a" if t < .7 else "m"
    if shape == "split":
        for k, v in inside.items():
            if .38 < v[1] < .82 and v[2] in (0, 1): out[k] = "a"
    if shape in ("cleaver", "butcher", "dented"):
        out[11, 5] = "o"     # the hole to hang it up
        if shape == "dented":
            for k in inside:
                if (k[0] * 5 + k[1] * 3) % 7 == 0 and out[k] in "ml": out[k] = "i"
                elif (k[0] * 5 + k[1] * 3) % 7 == 3 and out[k] == "m": out[k] = "l"
    return out


WOOD = "261f1c 45352a 664e38 805f41"
DARKWOOD = "1a1310 332722 4b392c 614a3a"
PURPUR = "3e253e 523451 6a496a 8b728b"
IRON, GOLD, BRONZE, DARK = "4b4f4f 999491", "8f5724 cfa85b", "6b4229 a5794a", "212024 4d4d4d"
# name: shape, blade (outline, spine, middle, light, edge), bolster, handle (outline, three shades), more colours
K = {
    # Farmer's Delight, on the metals of Ashen's swords
    "farmersdelight:flint_knife": ("chipped", "1f1e1c 403d38 55534e 7d807b a5a8a3", "5b4a34 8f7a58", WOOD, {}),
    "farmersdelight:iron_knife": ("plain", "303738 4b4f4f 757472 999491 c4c0ba", IRON, WOOD, {}),
    "farmersdelight:golden_knife": ("plain", "783d13 8f5724 b88440 cfa85b f0e3a4", GOLD, WOOD, {}),
    "farmersdelight:diamond_knife": ("plain", "263b4d 456673 6897a1 93bcbf dcebe8", "303738 646464", WOOD, {}),
    "farmersdelight:netherite_knife": ("plain", "0d0d14 1f1d29 3c3340 4d414c 80797c", "8f5724 cfa85b", DARKWOOD, {}),
    "farmersdelight:wolfram_knife": ("chef", "2f2b27 4b463f 6b675e 818a86 b1b8b4", "423621 725d35", WOOD, {}),
    # metals of other mods
    "alloyed:steel_knife": ("chef", "17171a 313033 4d4d4d 6f6d6d b4bab7", DARK, "17171a 29282c 3b3a3d 5a5557", {"p": "7c7f7c"}),
    "oreganized:electrum_knife": ("narrow", "573d28 795d3d 9e9368 c2c298 ecead6", GOLD, WOOD, {"p": "cfa85b", "P": "8f5724"}),
    "upfall:nimbusite_knife": ("curved", "283940 446069 718c95 a0bcbe d6e2df", "858164 bcb596", "374a52 4e6f6f 718c95 8bacb1", {"p": "bcb596", "P": "716452"}),
    "upfall:levitite_knife": ("curved", "2d3457 4f6a94 7799bf a1bccd dfe4dc", "84744d d3d48e", "2d3457 3a5465 5f7fa8 8da4c5", {"p": "c7b172", "P": "634f41", "i": "c7b172"}),
    # BetterEnd and BetterNether: End ones are leaf shaped, Nether ones broad
    "betterend:thallasium_knife": ("leaf", "2c4c5a 406d7d 5c98a0 82b6b1 c4ddd2", "28414c 59929c", DARKWOOD, {}),
    "betterend:terminite_knife": ("leaf", "10383a 1f5a57 46a29b 75c5bf cfe3dd", "17534f 75c5bf", "1a1310 2e2a3a 453d55 5d5470", {}),
    "betterend:aeternium_knife": ("leaf", "0e1010 252b2b 4a5251 8c9292 dfe6e2", "24584f 63b59b", "120f18 241f30 3a3150 544a6c", {"p": "63b59b", "P": "24584f"}),
    "betternether:cincinnasite_knife": ("broad", "5e3f17 8b6428 b3883f cda869 ead6aa", "483420 a97c32", DARKWOOD, {}),
    "betternether:nether_ruby_knife": ("broad", "3e0f15 6a1a24 922934 af555d dda9a6", "483420 a97c32", "1f0f10 3b1c1c 562b28 6f3e36", {}),
    "betternether:flaming_ruby_knife": ("vein", "21161f 392b37 4c3947 6b5563 a08a94", "5e3f17 c08a3a", "1f0f10 3b1c1c 562b28 6f3e36", {"a": "8e2f34", "A": "d8763a"}),
    # Ender's Delight
    "ends_delight:end_stone_knife": ("chipped", "5f5b48 8a8567 aba789 c6c3a8 e2e0cc", "523451 8b728b", PURPUR, {}),
    "ends_delight:purpur_knife": ("plain", "3e253e 523451 7c5e7c 9d809c cdb3cb", "5f5b48 aba789", PURPUR, {}),
    "ends_delight:dragon_egg_shell_knife": ("vein", "131116 26232a 343137 4d4850 76707c", "2a152a 6a2c86", "17121c 2a152a 45284a 5d3a66", {"a": "55176a", "A": "a052bd"}),
    "ends_delight:dragon_tooth_knife": ("fang", "1a0f33 33264f 54406f 866f98 cdb9cd", "4f2a4f a074a2", "26182e 40253f 5d3a5d 825482", {}),
    # Farmer's Spell
    "farmers_spell:mithril_knife": ("narrow", "2b3f49 4a5f6e 6f959b a1c8c8 dceae8", "384a4f 8fb6ba", "1f1d1d 332c2c 4b4040 645957", {"p": "a1c8c8", "P": "4a5f6e"}),
    "farmers_spell:boreal_knife": ("serrated", "33395a 4d6289 7ea6bd b0d0d4 e6eeee", "3a415e 8fb6c8", "2a1c1c 442e2e 5d4342 7a5d5a", {"p": "8fb6c8", "P": "3a415e"}),
    "farmers_spell:echoing_knife": ("serrated", "2c2545 57477a 8b74ab b99cca ebe2d6", "2b2540 78629e", "1b192b 45405a 6a578e ad8ec1", {"p": "d5d4bd", "P": "78629e"}),
    "farmers_spell:grow_knife": ("sickle", "32144a 5b2f7a 8557a0 aa78c2 dcc0e2", "20323b 51809a", "0b2019 14382a 245440 3c7257", {"p": "51809a", "P": "20323b"}),
    "farmers_spell:hell_knife": ("flame", "4a1f12 7e4a24 a8742e d0ad52 f3ead0", "3b2622 8e4c1d", "1e0f0f 341a18 512b24 6d4032", {"p": "b2974a", "P": "8e4c1d"}),
    # Lender's Delight, after the bosses of Cataclysm
    "lendersdelight:ancient_knife": ("khopesh", "3a1d19 5a3020 8a6440 b08c56 e2d2a0", "56322a b39e6d", "201e1d 35302e 4a403a 665648", {"p": "aa925c", "P": "56322a"}),
    "lendersdelight:black_steel_knife": ("plain", "131417 24262c 343841 4a505c 8b909a", "1d1f21 595d68", "141315 27262a 38363c 4d4a51", {"p": "595d68", "P": "24262c"}),
    "lendersdelight:abyssal_knife": ("twin", "1f1238 3b1f6c 5a2fa0 7f55b8 c9b2dc", "1a161e 5315b3", "100c16 211a2b 33284a 4a3a6b", {"p": "7344bc", "P": "311956"}),
    "lendersdelight:cursium_knife": ("split", "18342d 275b50 2f8170 4aa995 a8dcc8", "56322a b39e6d", "2b1b15 4a3026 6b4a33 977a49", {"p": "79cebc", "P": "275b50", "a": "143028", "A": "5cc0a8"}),
    "lendersdelight:ignitium_knife": ("vein", "2a0f10 51191a 6d3020 93492a c98a4a", "3e1414 a15a1f", "1c0c0c 301211 4c1c18 6b2f20", {"p": "cdad5b", "P": "8a3f1c", "a": "c06a24", "A": "ecc766"}),
    "lendersdelight:lacrima_anchor_knife": ("anchor", "252345 403b69 505f8c 7393b2 b9d3d8", "342f48 617ea2", "1c1a2a 302c48 47426a 5f6190", {"p": "93b5be", "P": "403b69", "a": "322f58"}),
    "lendersdelight:witherite_knife": ("vein", "1b1d1f 2d3033 434851 5d646e 95a2a4", "232526 646973", "171516 2a2627 3d3738 554c4b", {"p": "c0683a", "P": "6e2a30", "a": "90343c", "A": "e09a50"}),
    # cleavers
    "kaleidoscope_cookery:iron_kitchen_knife": ("cleaver", "303738 4b4f4f 757472 999491 c4c0ba", IRON, WOOD, {}),
    "kaleidoscope_cookery:gold_kitchen_knife": ("cleaver", "783d13 8f5724 b88440 cfa85b f0e3a4", GOLD, WOOD, {}),
    "kaleidoscope_cookery:diamond_kitchen_knife": ("cleaver", "263b4d 456673 6897a1 93bcbf dcebe8", "303738 646464", WOOD, {}),
    "kaleidoscope_cookery:netherite_kitchen_knife": ("cleaver", "0d0d14 1f1d29 3c3340 4d414c 80797c", "8f5724 cfa85b", DARKWOOD, {}),
    "occultism:butcher_knife": ("butcher", "363636 555352 7f7c78 a5a19b d8d4cd", "4a2024 8a3b3e", "1f1512 3c241d 5a3529 754a38", {}),
    "occultism:iesnium_butcher_knife": ("butcher", "264350 3b6470 5a96a4 86b8c4 cde2e6", "4a2024 8a3b3e", "1f1512 3c241d 5a3529 754a38", {}),
    "dungeonsdelight:wolfram_cleaver": ("dented", "2f2b27 4b463f 6b675e 818a86 b1b8b4", "423621 725d35", WOOD, {}),
}


def knife(name):
    shape, metal, guard, handle, more = K[name]
    b, g, h = ramp(metal), ramp(guard), ramp(handle)
    key = {"o": b[0], "i": b[1], "m": b[2], "l": b[3], "h": b[4]}
    key.update({c: ramp(v)[0] for c, v in more.items() if c in "iaA"})
    s = Sprite()
    for (x, y), c in blade(shape).items(): s.put(x, y, key[c])
    grip = {"o": h[0], "w": h[0], "v": h[1], "W": h[2], "p": h[1], "P": h[0], "g": g[0], "G": g[1]}
    grip.update({c: ramp(v)[0] for c, v in more.items() if c in "pP"})
    return s.grid(HANDLE, grip)


def item(name): ns, n = name.split(":"); return f"{ns}:item/{n}"


if __name__ == "__main__":
    for n in K: write(PACK, item(n), knife(n))
    print(len(K), "knives drawn")
