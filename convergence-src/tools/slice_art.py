#!/usr/bin/env python3
"""New pictures for the sliced food of other mods and of Flavor Buffs, where the mod only shrank the whole piece to a blob.
    python3 convergence-src/tools/slice_art.py [--sheet FILE.png]
Writes into the pack "Convergence Fixes"; the fillets of Flavor Buffs go into its own resources (dish_art.py calls fillets() last).
Everything is drawn here. Shapes say what it is: two cuts of meat with a rim of fat, a fillet with flakes and skin, thin sashimi, a ham with
its bone, rings of tentacle, slices of bread. Fruit slices are in wildorchard/art_slices.py. Already good and left alone: Farmer's Delight's
slices (hand made for Ashen), the pies that follow them, the cut meats and lamb chops of Kaleidoscope Cookery."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import Sprite, ramp, turned, outline, mix, write

HERE = os.path.dirname(os.path.abspath(__file__))
PACK = os.path.join(HERE, "..", "..", "minecraft", "resourcepacks", "Convergence Fixes")


def cuts(meat, fat, marble=((-2, -1), (-1, -1), (1, 1), (2, 1), (3, 0)), sear=None):
    """Two thick slices, one leaning on the other. meat: outline, dark, mid, light, shine; fat: dark, light"""
    out = Sprite()
    for cx, cy, a, b in ((10.0, 5.3, 5.2, 3.7), (6.5, 9.4, 6.1, 4.3)):
        c, face, side = Sprite(), turned(cx, cy, 24), turned(cx + .2, cy + 1.7, 24)
        r = lambda f, x, y, k=0: math.hypot(f(x, y)[0] / (a - k), f(x, y)[1] / (b - k))
        c.fill(lambda x, y: r(side, x, y) <= 1, lambda x, y: meat[1])
        c.fill(lambda x, y: r(face, x, y) <= 1, lambda x, y: fat[1] if x + y < cx + cy + 2 else fat[0])
        c.fill(lambda x, y: r(face, x, y, 1.35) <= 1, lambda x, y: meat[3] if x + y < cx + cy - 1 else meat[2])
        outline(c, meat[0])
        ix, iy = int(cx), int(cy)
        c.dots([(ix + dx, iy + dy) for dx, dy in marble], fat[1] if not sear else sear)
        if not sear: c.dots([(ix - 1, iy + 1), (ix + 2, iy - 1)], meat[1])
        else: c.dots([(ix + dx - 1, iy + dy + 2) for dx, dy in marble], sear)
        c.under(out); out = c
    return out


FILLET = """
................
................
...........ooo..
.........oohhgo.
.......oohllgdso
......ohlhggdhso
....oohhlgdhhgso
...ohhlhgdhlggso
..ohlhhgdhhgdhso
.ohhhlgdhlggdss.
.ohhhgdhhgdhsso.
.olhgdhlggdhso..
.osgdhhhgdsso...
..ossdggsso.....
...ooossoo......
.....ooo........
"""


def fillet(flesh, skin, grill=None):
    """A fillet with its flakes, the skin below. flesh: outline, dark, mid, light, shine; skin: dark, light"""
    s = Sprite().grid(FILLET, {"o": flesh[0], "d": flesh[1], "g": flesh[2], "h": flesh[3], "l": flesh[4], "s": skin[1]})
    s.dots([(15, 7), (15, 8), (14, 9), (14, 10), (13, 11), (12, 12), (10, 13), (8, 14), (2, 13), (3, 14), (4, 14), (5, 14), (6, 15), (5, 15), (7, 15), (9, 14), (15, 4), (15, 5), (15, 6)], skin[0])
    if grill:
        for x0, y0 in ((4, 8), (8, 5)): s.dots([(x0 + k, y0 + k) for k in range(5)] + [(x0 + k + 1, y0 + k) for k in range(4)], grill)
    return s


def sashimi(flesh):
    """Three thin slices laid over one another. flesh: outline, dark, mid, light, shine"""
    out = Sprite()
    for cx, cy in ((10.8, 5.6), (8, 7.8), (5.2, 10)):
        c, at = Sprite(), turned(cx, cy, 58)
        c.fill(lambda x, y: (at(x, y)[0] / 5.6) ** 2 + (at(x, y)[1] / 2.9) ** 2 <= 1, lambda x, y: flesh[4] if at(x, y)[1] < -.9 else flesh[3] if at(x, y)[1] < .9 else flesh[2])
        outline(c, flesh[0], flesh[1])
        c.under(out); out = c
    return out


def ham(meat, fat, rind, bone):
    s, f, side = Sprite(), turned(7.8, 7.4, 20), turned(8.2, 9.2, 20)
    e = lambda g, x, y, a, b: math.hypot(g(x, y)[0] / a, g(x, y)[1] / b)
    s.fill(lambda x, y: e(side, x, y, 7.2, 5.6) <= 1, lambda x, y: rind[1])
    s.fill(lambda x, y: e(f, x, y, 7.0, 5.5) <= 1, lambda x, y: fat[1] if x + y < 16 else fat[0])
    s.fill(lambda x, y: e(f, x, y, 5.6, 4.1) <= 1, lambda x, y: meat[3] if x + y < 13 else meat[2])
    outline(s, rind[0])
    s.dots([(4, 9), (5, 10), (6, 10), (11, 6), (10, 5), (11, 7), (5, 6), (6, 5)], meat[1])
    s.dots([(8, 7), (9, 7), (8, 8), (9, 8), (7, 7), (8, 6)], bone[0]); s.dots([(8, 7)], bone[1])
    s.dots([(4, 7), (7, 10), (10, 9)], meat[4])
    return s


def rings(flesh, skin, heart=None, sprout=None):
    """Three pieces cut across: pale inside, skin around; with heart a stuffing in the middle."""
    out = Sprite()
    for cx, cy, r in (((10.6, 4.9, 4.2), (4.9, 6.2, 4.2), (8.8, 10.6, 4.6)) if not heart else ((10.2, 5.4, 4.9), (5.9, 9.6, 5.2))):
        c, q = Sprite(), .86
        d = lambda x, y, o=0: math.hypot(x - cx, (y - cy - o) / q)
        c.fill(lambda x, y: d(x, y, 1.3) <= r, lambda x, y: skin[1])
        c.fill(lambda x, y: d(x, y) <= r - .2, lambda x, y: skin[2])
        c.fill(lambda x, y: d(x, y) <= r - 1.1, lambda x, y: flesh[3] if x + y < cx + cy else flesh[2])
        if heart: c.fill(lambda x, y: d(x, y) <= r - 2.4, lambda x, y: heart[1] if x + y < cx + cy else heart[0])
        outline(c, skin[0])
        ix, iy = int(cx), int(cy)
        if heart: c.dots([(ix, iy), (ix - 1, iy + 1)], sprout[1]); c.dots([(ix + 1, iy), (ix, iy + 1)], sprout[0])
        else: c.dots([(ix, iy)], flesh[1]); c.dots([(ix - 1, iy - 1)], flesh[4]); c.dots([(ix + 1, iy + 1), (ix - 1, iy + 1)], flesh[1])
        c.under(out); out = c
    return out


BREAD = """
....ooooo.......
...occcccoo.....
..oclllllcco....
..ocllmllllcooo.
..ocmllllmlcccco
...ollmllllcllco
...oclllmlllcmlo
...oclmlllllclco
...ocllllmllclo.
..oclllmllllcmo.
..ocmllllllmclo.
..ocllmlllllcco.
..obccllmllccbo.
...obbcccccbbo..
....oobbbbboo...
......ooooo.....
"""


def bread():
    c = ramp("4a2a1c 7a5030 a37e56 bfa87c d4c49a")
    return Sprite().grid(BREAD, {"o": c[0], "b": c[1], "c": c[2], "l": c[3], "m": c[4]})


CRAB = """
................
.........ooo....
.......oollmo...
......olhlmdoo..
.....olllmmdaao.
....ollhmmdaAao.
...ollllmdoaaao.
..olhlmmdo.oao..
..ollmmdoo..o...
.oslmmdoggo.....
.osssdogGgGo....
..osssggGgSo....
...oossgggo.....
.....oooooo.....
................
................
"""


def crab(meat, crystal, green, shell):
    s = Sprite().grid(CRAB, {"o": shell[0], "s": shell[1], "S": shell[2], "d": meat[1], "m": meat[2], "l": meat[3], "h": meat[4], "a": crystal[1], "A": crystal[3], "g": green[1], "G": green[2]})
    return s


MEAT = {
    "arsdelight:item/meat/chimera_meat_slice": lambda: cuts(ramp("5e3c3c 8a5553 b57f74 c9988c dcb8ab"), ramp("c5ab9f e4d6cd")),
    "arsdelight:item/meat/grilled_chimera_meat_slice": lambda: cuts(ramp("452f27 6c4a3b 996d53 ae8362 c39b78"), ramp("aa826f c7a88c"), sear=(94, 60, 44)),
    "arsdelight:item/meat/wilden_meat_slice": lambda: cuts(ramp("301d20 552f33 844046 9c5453 b46f68"), ramp("96685f bf968a")),
    "arsdelight:item/meat/grilled_wilden_meat_slice": lambda: cuts(ramp("271618 442422 6b3b2e 824a3c 99604c"), ramp("7a5240 a27a5c"), sear=(58, 30, 26)),
    "ends_delight:item/raw_dragon_meat_cuts": lambda: cuts(ramp("17131c 2a2330 5a2f7c 74439b 9565b8"), ramp("332c3a 4a4152")),
    "ends_delight:item/roasted_dragon_meat_cuts": lambda: cuts(ramp("15111a 2b2028 4d2f58 624068 7d5a80"), ramp("30272e 4a3d42"), sear=(40, 26, 44)),
    "ends_delight:item/shulker_meat_slice": lambda: cuts(ramp("6f5c1e 8a7229 b6a75f c5be86 dcdcb4"), ramp("a18d44 cdd0a4")),
    "ends_delight:item/roasted_shulker_meat_slice": lambda: cuts(ramp("5a3516 7f4b1b af7d3b c0945a d0bf81"), ramp("906331 c7b070"), sear=(122, 74, 32)),
    "oceansdelight:item/elder_guardian_slice": lambda: fillet(ramp("5e604f 9a9780 b7b299 cbc7b1 dedbc8"), ramp("43564d 66806f")),
    "oceansdelight:item/cooked_elder_guardian_slice": lambda: fillet(ramp("554218 958252 b8a468 cbbd8a dfd6ad"), ramp("4c4a30 736f48"), grill=(134, 104, 52)),
    "oceansdelight:item/fugu_slice": lambda: sashimi(ramp("9a8468 cbb896 d9c8aa e4d8be f0e8d6")),
    "oceansdelight:item/cut_tentacles": lambda: rings(ramp("8f6f72 b98c8f d0a9aa e0c4c2 f0dedb"), ramp("152a3a 213a4c 334d60")),
    "oceansdelight:item/cut_cooked_stuffed_squid": lambda: rings(ramp("8f6f5c b99a7f d0b79a e3d2b8 f0e6d2"), ramp("4c2a24 7a4a38 9c6a50"), heart=ramp("b7a98c d8cfb4"), sprout=ramp("3d5a2c 5f8040")),
    "lendersdelight:item/lionfish_slice": lambda: fillet(ramp("27334d 436474 4c858a 65a4a9 93c9c6"), ramp("3a2f4a 6a4460")),
    "lendersdelight:item/maledictus_heart_slice": lambda: cuts(ramp("1f4541 2b7767 3a8f7c 4fae97 8fd0c2"), ramp("275b50 6fc4b2"), marble=((-2, 0), (-1, 0), (0, -1), (1, 0), (2, 1))),
    "lendersdelight:item/amethyst_crab_meat_slice": lambda: crab(ramp("4a4a5c 7c7a94 9c98b4 b8b2cc d3cbe0"), ramp("533a7f 7a61a7 9a7cc0 d3aec1"), ramp("2d3f21 55642d 748a40"), ramp("33303e 575d6a 87939b")),
    "lendersdelight:item/cooked_amethyst_crab_meat_slice": lambda: crab(ramp("5a4038 97695a b5866e c9a288 dcc0a6"), ramp("43305c 634a84 7a61a7 b390b4"), ramp("2a411b 3e541f 5e7c22"), ramp("332a2e 5a4a54 75666c")),
    "kaleidoscope_nether:item/ham_slice": lambda: ham(ramp("5e2c36 8a4650 a85f64 bb7674 cf9890"), ramp("c49a86 dec0a8"), ramp("472330 7a4436"), ramp("d8cfc0 8a5a50")),
    "mynethersdelight:item/slices_of_bread": bread,
}


def fillets():
    """Flavor Buffs' fish: a shark's grey hide, a razorback's scales of the sky"""
    out = {"flavorbuffs:item/raw_shark_fillet": fillet(ramp("5e4248 a3727a c0939a d3aeb2 e6cccc"), ramp("2c3f4c 567486")),
           "flavorbuffs:item/cooked_shark_fillet": fillet(ramp("54443a 96806a b49e84 cab899 ddd0b4"), ramp("2d3c46 516876"), grill=(112, 88, 68)),
           "flavorbuffs:item/raw_sky_fillet": fillet(ramp("454b78 8a90bd a6acd0 c0c5de dcdeea"), ramp("3b4c86 6d83bb")),
           "flavorbuffs:item/cooked_sky_fillet": fillet(ramp("5c4c4e a08a78 bda78c d2c1a0 e6dabd"), ramp("3b4a7c 64779f"), grill=(124, 98, 84))}
    for n, s in out.items(): write(os.path.join(HERE, "..", "flavorbuffs", "res"), n, s)
    return out


if __name__ == "__main__":
    done = {n: f() for n, f in MEAT.items()}
    for n, s in done.items(): write(PACK, n, s)
    fillets()
    print(len(done), "slices drawn")
