#!/usr/bin/env python3
"""Armor, tools and tool heads of Alloy Gear, BetterEnd and BetterNether, drawn as one collection.
    python3 convergence-src/tools/gear_art.py
Alloy Gear's pictures go into its own res folder, the others into the pack "Convergence Fixes".

Every metal has a ramp, a second material (straps, inlay, gem) and a make: the more a tier is worth, the more is worked into it.
A tool is a head on a handle: the loose head is the same head, so a player recognises it. Worn armor is painted with the same ramp,
accents and make as the item. All drawn here, nothing is taken from the mods.
o outline  1..5 dark to light  a b c second material  k hollow"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import Sprite, ramp, write, mix

HERE = os.path.dirname(os.path.abspath(__file__))
PACK = os.path.join(HERE, "..", "..", "minecraft", "resourcepacks", "Convergence Fixes")
RES = os.path.join(HERE, "..", "alloygear", "res")
WOOD, BLUE, PALE, DARK = ramp("2a1c12 4a3320 6e4f2f 8d6b42"), ramp("1b1a33 2c2b52 403f70 5b5a90"), ramp("2c2a26 55503f 7d765a a29a78"), ramp("2a1712 4b2c20 70432f 916148")

# outline and five tones; a b c; handle; make of the armor, the blade and the heads
M = {
    "bronze": ("2e1a10 57341d 7f4f2b a87040 c9955c e3bf8a", "2b1f18 4b3626 6d5138", WOOD, "plain", "leaf", ""),
    "brass": ("33240f 63491d 907030 b8944a d6b86c eedd9f", "4a2419 7d4430 b3705a", WOOD, "gear", "straight", "rivet"),
    "constantan": ("2b1917 553430 80544c a67a6e c7a294 e2cabb", "23272c 434b52 6c767d", WOOD, "band", "broad", "band"),
    "thallasium": ("182b38 2c4a5d 446f83 6598a5 93bfc0 cbe0d4", "2a2a3c 49496a 72739a", PALE, "scale", "crystal", "notch"),
    "terminite": ("0d2a2a 15484a 1f7070 3d9c92 7cc7b8 cfe9da", "2c1c36 58336a 9563a6", PALE, "horn", "barbed", "vein"),
    "aeternium": ("0c1414 1c2c2c 344746 5b6e6b 8c9b96 c2cbc4", "0f3d3a 1f7a6c 5fc2a4", DARK, "crown", "greatsword", "core"),
    "cincinnasite": ("2f200d 5c401a 8a6429 b38840 cfab68 e6d2a0", "191a30 303158 53548a", BLUE, "inlay", "carved", "inlay"),
    "nether_ruby": ("260b12 4b141d 78212c a33a42 c4686a e5b0a8", "1f1519 3b2a30 5d464c", BLUE, "facet", "facet", "facet"),
    "flaming_ruby": ("1a0f14 351c24 572a30 84393a b0533f d98a55", "7a2a16 cf6a2a f5c569", BLUE, "flame", "flame", "ember"),
}
METAL = {k: (ramp(v[0]), ramp(v[1]), *v[2:]) for k, v in M.items()}
# metals that only need heads here: their finished tools belong to other mods
HEADS = {
    "silver": ("2c3038 4d545f 7a8490 a5afb5 cdd3d2 eef0ea", "4d545f a5afb5 ffffff", ""),
    "electrum": ("382a17 6b5328 9c8142 c4ab63 dfcf90 f3ebc4", "6d7a74 a9b8ae e3ece0", "band"),
    "wolfram": ("1a1917 34322d 514e45 716d61 938f80 b7b4a3", "2b2925 4a463c 86806c", "grain"),
    "thaumium": ("17142a 2c2648 473d6c 685b92 9184b4 c1b6d6", "3b2a78 7a5fd0 c8b6ff", "rune"),
    "void_metal": ("07060c 130f1e 221a36 372a55 574479 8a74a8", "2a0f4a 6a2fa8 b684e0", "core"),
    "black_steel": ("0b0c0f 1b1e24 2c313a 424956 616b7a 929cab", "16181c 32373f 5a626e", "band"),
    "bostrox": ("221a20 43343d 67525e 8c7480 ae99a2 d2c4c8", "4a1a22 8a3038 c46a62", "vein"),
    "nimbusite": ("20323d 3b5765 5d8291 8aafb8 b9d2d2 e6efe6", "8c7f52 c7ba84 f0e8c0", "inlay"),
    "levitite": ("1d2f45 34567a 5d86ae 93b3cf c8d9e2 f4f3e6", "5a3d2c 9c7048 dcb27c", "vein"),
    "netherite_iron": ("16131a 2d2830 473f49 685e68 928892 c9c2c6", "5a5a5c 9a9896 dcdad4", "inlay"),
    "netherite_gold": ("16131a 2d2830 473f49 685e68 857a82 a89ea4", "7a5418 c2933a f0d27c", "inlay"),
    "netherite_emerald": ("16131a 2d2830 473f49 685e68 857a82 a89ea4", "14502c 3a9455 92d69a", "inlay"),
    "netherite_diamond": ("16131a 2d2830 473f49 685e68 857a82 a89ea4", "1d5a68 4ba3ad b4e6e0", "inlay"),
}

# ------------------------------------------------------------------ armor items: the left half, the right one is its mirror, one shade darker
ARMOR = {
"plain": dict(helmet="""
....oooo
...o3445
..o34455
..o34445
..o23345
..o23334
..ooaaaa
..o22kkk
..o23kkk
..o22kkk
..oo1kkk
...oo...
""", chestplate="""
..ooo...
.o344oo.
o34443ok
o233445o
oo12b344
.oo2b445
..o2b445
..o23445
..o12334
..oaaabb
..o12234
..oo1223
....oooo
""", leggings="""
..oooooo
..oaabbc
..o34433
..o34432
..o3442o
..o2331o
..o233o.
..obabo.
..o344o.
..o233o.
..o122o.
..oooo..
""", boots="""
...ooo..
..o344o.
..o343o.
..obabo.
..o233o.
..o233o.
.o3433o.
o34332o.
o11111o.
oooooo..
"""),
"gear": dict(helmet="""
.....ooo
....o4c5
..ooo445
..o34455
.oo34445
.o233445
.ooaabbc
..o22kkk
.o33kkkk
.o234okk
..o23okk
...ooo..
""", chestplate="""
.oo.oo..
o45o4oo.
o3444o1k
o23344oo
oo1234c4
.oo23455
..o1234b
..o233bc
..o1234b
..oo2345
..o1a2a3
..oo1212
....oooo
""", leggings="""
..oooooo
..o4b44c
..o34332
.oo3443o
.o3c332o
.oo332o.
..o332o.
.oo44oo.
.o4bc4o.
.oo33oo.
..o22o..
..oooo..
""", boots="""
..oo.oo.
..o4o4o.
..o3443o
..o3c42o
..oo332o
..o2332o
.o34432o
o4b4332o
o121211o
oooooooo
"""),
"band": dict(helmet="""
...ooooo
..o34455
.o344455
.o344445
.oaabbab
.o233344
.o23334o
.o2okkkk
.o233okk
.o2333ok
.oo122ok
...oooo.
""", chestplate="""
.oooo...
o3444oo.
o34443ok
o233333o
ooaaaaab
.oo23445
..o23445
..oabaab
..o23344
..o22334
..oabaab
..o12233
..oooooo
""", leggings="""
.ooooooo
.oaabbab
.o344433
.o34443o
.o23332o
.oabbao.
.o3443o.
.o2333o.
.oabbao.
.o2332o.
.o1221o.
.oooooo.
""", boots="""
..oooo..
..o344o.
..oabao.
..o233o.
..o233o.
..oabao.
.o3443o.
o34443o.
oabaaao.
ooooooo.
"""),
"scale": dict(helmet="""
......oo
....oo45
...o3445
..o34545
..o34455
.o243445
.o232334
.obbbccc
.o23kkkk
.o32kkkk
.oo2okkk
...oo...
""", chestplate="""
.oo.....
o4ooo...
o344ook.
o2344boo
oo2335bc
.oo34445
..o24354
..o33445
..o23243
..o22334
..oo1212
...oo121
.....ooo
""", leggings="""
..oooooo
..obbbcc
..o34443
..o23343
..o3443o
.o4332o.
.oo233o.
..o343o.
..o232o.
..ob3bo.
..o131o.
..oooo..
""", boots="""
.....oo.
...oo4o.
..o345o.
..o243o.
..obbbo.
..o243o.
.oo324o.
o434232o
o131211o
oooooooo
"""),
"horn": dict(helmet="""
.o......
o4o..ooo
o34oo345
.o334455
.oo23445
..o23344
..o2aab4
..o3bcka
..o23okk
..o32okk
..oo3okk
....oo..
""", chestplate="""
oo......
o4o.....
o54ooo..
o3444ook
oo23344o
.oo1a345
..o2ba34
..o23bab
..oo234c
..o1a23b
..oo1a23
...oo122
.....ooo
""", leggings="""
..oooooo
..o3445b
..o2334c
..o3432o
..o3ab3o
..o2b2o.
.oo333o.
o4453ao.
.oo32bo.
..o233o.
..o122o.
..oooo..
""", boots="""
.o...o..
.oo.o4o.
..oo34o.
..o344o.
..o2a3o.
.oo3b3o.
o4433co.
oo34332o
o221111o
oooooooo
"""),
"crown": dict(helmet="""
o.......
o4o..o.o
o43oo4o5
.o34o4c4
.o234345
..o2345b
..oabbbc
..o3okka
..o34okk
..o23okk
..oo2okk
....oo..
""", chestplate="""
ooo.....
o54oo...
o4543oo.
o23454ok
oo12334o
.oa1345b
..ob34bc
..o2b3cb
..oa2b4b
..o1a233
..o2b1a2
..oo12b1
...ooooo
""", leggings="""
..oooooo
..o4bccb
..o2344b
.oo33432
.o4533o.
.oob33o.
..o2b3o.
.oo34bo.
.o4c43o.
.oo23o..
..oa2o..
..oooo..
""", boots="""
.oo.oo..
.o4o54o.
..o344o.
..obcbo.
..o234o.
.oo2b3o.
o4b334o.
o54bb32o
oababaao
oooooooo
"""),
"inlay": dict(helmet="""
....oooo
...o3444
..o34aab
..o3ab44
.oo3b445
.o33b445
.o222233
.obabbab
.o23kkkk
.o23okkk
.oo2okkk
...ooo..
""", chestplate="""
.oooo...
o3444oo.
o3bb43ok
o23b344o
oo123445
.oo23aab
..o3ab5c
..o3b45c
..o23bab
..o12344
..obabab
..o11222
..oooooo
""", leggings="""
..oooooo
..o344b5
..obabab
..o3443o
..o3bb3o
..o3b43o
..o2332o
..obabo.
..o344o.
..o2b3o.
..o122o.
..oooo..
""", boots="""
..ooooo.
..o3444o
..obabbo
..o2333o
..o2b33o
..o2332o
.o3443o.
o34b43o.
obababo.
ooooooo.
"""),
"facet": dict(helmet="""
......oo
...ooo45
..ob3455
..ob2345
.oob2234
.oabbabb
.oa345bb
.ob23kkk
.oa22kkk
.ob2okkk
.ooaokkk
...oo...
""", chestplate="""
..oo....
.o45ooo.
o4552aok
o3422bbo
ooaabb35
.oob3455
..ob3455
..oa2345
..obb234
..o3ab23
..oa2ab2
..oobaab
....oooo
""", leggings="""
..oooooo
..oabbac
..ob3455
..oa2234
..ob455o
..oa234o
..ob22ao
..o45bo.
..o34ao.
..oa2bo.
..obbao.
..oooo..
""", boots="""
...oooo.
..ob45bo
..oa34ao
..ob22bo
..oabbao
..ob45bo
.ob455ao
ob4532bo
oaababao
oooooooo
"""),
"flame": dict(helmet="""
...o..oo
..obooa5
..oabbbc
..o3a4bb
.oo23a4b
.o334334
.oabbbbc
.o34kkkk
.o33akkk
.o3abkkk
.oobokkk
...oo...
""", chestplate="""
.o.o....
obob oo.
oc5b34ok
o4b4333o
oob3344a
.oo334ab
..o34abc
..o3abcc
..o33abc
..o3a3ab
..oab3ba
..oobbab
....oooo
""", leggings="""
..oooooo
..oabbcc
..o34454
..o3343a
..o344bo
..o33abo
..o23bo.
..o4b3o.
..o34ao.
..oa3bo.
..obcbo.
..oooo..
""", boots="""
...o.o..
..obob o
..ob4c4o
..o3b43o
..o343ao
..o33abo
.o3443bo
o344abco
oabbbcbo
oooooooo
"""),
}
TOP = dict(helmet=2, chestplate=2, leggings=2, boots=4)


def key(metal, down=0):
    r, s = METAL[metal][:2]
    k = {"o": r[0], "k": mix(r[0], (12, 10, 12), .55)}
    for i in range(1, 6): k[str(i)] = r[max(1, i - down)] if not down else mix(r[i], r[i - 1], .7)
    for c, v in zip("abc", s): k[c] = v if not down else mix(v, r[0], .22)
    return k


def armor(metal, piece):
    text = ARMOR[METAL[metal][3]][piece].strip("\n").split("\n")
    sp = Sprite()
    for y, row in enumerate(text):
        row = row.ljust(8, ".")
        for x, ch in enumerate(row):
            if ch in ". ": continue
            sp.put(x, y + TOP[piece], key(metal)[ch])
            sp.put(15 - x, y + TOP[piece], key(metal, 1)[ch])
    return sp


# ------------------------------------------------------------------ tools
HEAD = dict(pickaxe="""
................
.....oooooo.....
....o5544433o...
.....ooo33442o..
........oo344o..
..........o344o.
...........o33o.
...........o43o.
............o3o.
............o2o.
............o2o.
.............o..
""", axe="""
................
......ooo.......
.....o554o......
....o55443oo....
....o5544333o...
....o54433332o..
....o443oo322o..
.....o43o.oo....
......oo........
""", shovel="""
................
..........oooo..
.........o5543o.
........o55433o.
.......o554332o.
........o4332o..
.........o22o...
..........oo....
""", hoe="""
................
......ooooo.....
.....o554433o...
......oooo333o..
..........o33o..
..........o22o..
...........oo...
""", hammer="""
................
.......oo.......
......o54oo.....
.....o55443oo...
....o5544333o...
.....o4433322o..
......oo3322o1o.
........o22o11o.
.........oo11o..
...........oo...
""")
# what each make adds: a piece of the head in the second material or another shade
ADD = {
    "": {},
    "rivet": dict(pickaxe={(10, 3): "a", (11, 4): "b"}, axe={(8, 4): "b", (9, 5): "a"}, shovel={(10, 5): "b"}, hoe={(10, 3): "b"}, hammer={(8, 4): "b", (9, 5): "a"}),
    "band": dict(pickaxe={(10, 2): "b", (10, 3): "a", (11, 4): "b", (12, 4): "a"}, axe={(9, 3): "b", (9, 4): "b", (10, 5): "a", (10, 6): "a"}, shovel={(8, 4): "b", (9, 5): "b", (10, 5): "a", (10, 6): "a"},
                 hoe={(10, 2): "b", (10, 3): "a", (11, 3): "b"}, hammer={(8, 2): "b", (7, 3): "b", (6, 4): "a", (10, 5): "b", (9, 6): "a"}),
    "notch": dict(pickaxe={(6, 1): ".", (6, 2): "o", (13, 9): ".", (12, 9): "o", (8, 1): "c"}, axe={(4, 4): ".", (5, 4): "o", (6, 4): "c"}, shovel={(13, 1): ".", (13, 2): "o", (12, 1): "o", (12, 2): "c"}, hoe={(7, 1): ".", (7, 2): "o"},
                  hammer={(5, 3): "b", (7, 1): "b", (6, 2): "c"}),
    "vein": dict(pickaxe={(7, 2): "b", (9, 3): "c", (12, 5): "b", (12, 7): "a"}, axe={(6, 4): "b", (7, 3): "c", (8, 5): "b", (9, 6): "a"}, shovel={(10, 3): "c", (10, 4): "b", (11, 5): "a"},
                 hoe={(7, 2): "b", (9, 2): "c", (11, 4): "a"}, hammer={(6, 3): "c", (7, 4): "b", (9, 4): "b", (9, 5): "a"}),
    "core": dict(pickaxe={(10, 3): "c", (11, 3): "b", (11, 4): "b", (10, 2): "a"}, axe={(8, 4): "c", (9, 4): "b", (8, 5): "b", (9, 5): "a"}, shovel={(10, 4): "c", (11, 4): "b", (10, 5): "b"},
                 hoe={(10, 3): "c", (11, 3): "b"}, hammer={(8, 4): "c", (9, 4): "b", (8, 5): "b", (9, 5): "a"}),
    "inlay": dict(pickaxe={(6, 2): "c", (8, 2): "b", (10, 3): "c", (12, 5): "b", (13, 7): "b", (13, 9): "a"}, axe={(5, 4): "c", (6, 3): "b", (7, 2): "b", (5, 5): "b", (9, 5): "b"}, shovel={(9, 3): "c", (10, 2): "b", (12, 4): "b", (12, 5): "a", (10, 4): "b"},
                  hoe={(6, 2): "c", (8, 2): "b", (11, 3): "b", (12, 5): "a"}, hammer={(5, 4): "c", (6, 3): "b", (7, 2): "b", (10, 6): "b", (11, 5): "a"}),
    "facet": dict(pickaxe={(7, 2): "3", (8, 2): "5", (10, 3): "b", (11, 3): "5", (11, 4): "a", (12, 6): "5", (13, 8): "4"}, axe={(6, 4): "3", (7, 4): "5", (8, 3): "2", (9, 4): "b", (9, 5): "a", (6, 5): "5"},
                  shovel={(10, 3): "3", (11, 3): "5", (10, 5): "b", (11, 4): "2", (9, 6): "a"}, hoe={(7, 2): "3", (8, 2): "5", (10, 3): "b", (11, 3): "a"}, hammer={(7, 3): "3", (7, 4): "2", (8, 4): "5", (8, 5): "b", (9, 5): "a"}),
    "ember": dict(pickaxe={(5, 2): "c", (6, 2): "b", (8, 2): "a", (10, 3): "c", (11, 4): "b", (13, 8): "b", (13, 9): "c", (5, 1): "b"}, axe={(5, 3): "b", (5, 4): "c", (5, 5): "b", (6, 4): "a", (6, 7): "b", (9, 5): "c", (6, 2): "b"},
                  shovel={(11, 2): "b", (12, 2): "c", (13, 2): "b", (13, 3): "b", (12, 1): "b", (9, 4): "a", (9, 5): "b"}, hoe={(6, 2): "c", (7, 2): "b", (6, 3): "b", (11, 3): "c", (9, 2): "a"}, hammer={(5, 4): "c", (6, 4): "b", (6, 3): "b", (8, 4): "a", (9, 5): "c", (12, 7): "b"}),
    "rune": dict(pickaxe={(7, 2): "b", (10, 3): "c", (12, 5): "b", (12, 7): "c"}, axe={(7, 3): "c", (6, 5): "b", (8, 4): "b", (9, 5): "c"}, shovel={(10, 3): "b", (11, 4): "c", (10, 5): "b"}, hoe={(7, 2): "b", (9, 2): "c", (11, 4): "b"}, hammer={}),
    "grain": dict(pickaxe={(7, 2): "2", (9, 2): "5", (11, 3): "1", (12, 5): "5", (12, 7): "1"}, axe={(6, 4): "2", (7, 3): "5", (8, 5): "1", (9, 4): "5"}, shovel={(10, 3): "2", (11, 5): "4", (10, 5): "1"}, hoe={(7, 2): "2", (9, 2): "5", (11, 3): "1"}, hammer={}),
}


def handle(metal, first=1, last=11, pommel=True):
    """The shaft from the grip at the lower left; the better tiers end in a cap of their metal."""
    r, s, w = METAL[metal][:3]
    sp = Sprite()
    for x in range(first, last + 1):
        y = 15 - x
        sp.put(x, y - 1, w[1]); sp.put(x + 1, y, w[0]); sp.put(x, y, w[3] if x % 3 == 0 else w[2])
    if METAL[metal][3] != "plain":
        for x in (4, 6) if METAL[metal][3] in ("gear", "crown", "inlay") else (5,): sp.put(x, 15 - x, s[1])
    if pommel and METAL[metal][3] not in ("plain", "band"):
        for x, y, i in ((1, 13, 4), (2, 13, 3), (1, 14, 3), (2, 14, 2), (0, 13, 0), (1, 12, 0), (2, 12, 0), (3, 13, 0), (3, 14, 0), (0, 14, 0), (1, 15, 0), (2, 15, 0)): sp.put(x, y, r[i])
        if METAL[metal][3] in ("crown", "flame", "facet"): sp.put(1, 14, s[2])
    return sp


def paint(text, r, s, sp, add=()):
    k = {"o": r[0], **{str(i): r[i] for i in range(1, 6)}, **dict(zip("abc", s))}
    for y, row in enumerate(text.strip("\n").split("\n")):
        for x, ch in enumerate(row):
            if ch in k: sp.put(x, y, k[ch])
    for (x, y), ch in dict(add).items(): sp.put(x, y, k.get(ch))
    return sp


# how far a blade reaches on both sides of its middle line; s runs along it from the guard (0) to the tip (1), p counts pixels
BLADES = {
    "leaf": lambda s, p: 2 + (.3 < s < .75) if s < .93 else 1,
    "straight": lambda s, p: 2,
    "broad": lambda s, p: 3 if s < .86 else 2,
    "crystal": lambda s, p: 3 - (p % 5 in (0, 4)) if s < .9 else 1,
    "barbed": lambda s, p: 4 - p % 4 // 2 if .12 < s < .3 else 2,
    "greatsword": lambda s, p: 3 if s < .9 else 2,
    "carved": lambda s, p: 3 if .1 < s < .45 else 2,
    "facet": lambda s, p: 2 + (.15 < s < .6) if s < .92 else 1,
    "flame": lambda s, p: 2 + (p % 6 in (1, 2, 3)),
}


def blade(kind, r, s, a=11, b=28, make=""):
    """Across the blade: light edge at the upper left, the fuller, the shaded side."""
    sp = Sprite()
    for y in range(16):
        for x in range(16):
            p, d = x - y + 15, x + y - 15
            if not a <= p <= b + 1: continue
            t = (p - a) / (b - a)
            w = BLADES[kind](t, p - a)
            if abs(d) > w or p + abs(d) > b + 2: continue
            c = r[5] if d < 0 else r[4] if d == 0 else r[2]
            if w == 3 and abs(d) == 2: c = r[4] if d < 0 else r[1]
            if kind in ("straight", "greatsword", "broad") and d == 0 and t < .72: c = r[2]
            if kind == "crystal" and (p // 2) % 3 == 0: c = mix(c, r[2], .5)
            if kind == "facet": c = {-2: r[3], -1: r[5] if p % 6 < 3 else r[4], 0: r[3] if p % 6 < 3 else r[5], 1: r[2], 2: r[1]}.get(d, c)
            if kind == "barbed" and d == 0 and t < .8: c = s[1] if p % 4 < 2 else s[2]
            if kind == "greatsword" and d == 0 and t < .72: c = s[2] if p % 6 == 0 else s[1]
            if kind == "carved" and d == 0 and t < .7 and p % 4 < 2: c = s[1]
            if kind == "flame": c = {-1: s[1], 0: s[2] if t < .6 else s[1], 1: s[0]}.get(d, r[3]) if t < .85 else s[1]
            sp.put(x, y, c)
    edge = [(x, y) for y in range(16) for x in range(16) if sp.on(x, y) and not all(sp.on(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    for x, y in edge: sp.put(x, y, r[0] if x + y >= 15 or x - y > b - 16 else r[1])
    return sp


GUARD = {
    "leaf": "..........|...ooo.....|...o43o....|....o3o...|.....o32o.|......oo".split("|"),
}


def hilt(metal):
    """Guard, grip and pommel; the guard says which make it is."""
    r, s, w, make = METAL[metal][:4]
    sp = Sprite()
    for x, y, c in ((2, 12, w[1]), (3, 12, w[3]), (3, 13, w[0]), (2, 13, w[2]), (3, 11, w[1]), (4, 11, w[2]), (4, 12, w[0]), (1, 13, r[0]), (1, 14, r[4]), (2, 14, r[2]), (0, 14, r[0]), (1, 15, r[0]), (2, 15, r[0]), (0, 13, r[0]), (3, 14, r[0]), (0, 15, r[0])): sp.put(x, y, c)
    arm = 4 if make in ("horn", "crown", "flame", "inlay") else 3
    for d in range(-arm, arm + 1):            # across the blade, from upper left to lower right
        x, y = 5 + (d + 0) // 1 * 1, 10 + d
        x = 5 + d
        c = r[4] if d < -1 else r[3] if d < 1 else r[2]
        if make == "gear" and d % 2: c = s[1]
        if make == "band" and abs(d) == 2: c = s[1]
        if make in ("facet", "crown", "flame", "horn") and d == 0: c = s[2]
        if make == "inlay" and abs(d) in (1, 3): c = s[1]
        for px, py in ((x, y - 1), (x + 1, y), (x, y + 1), (x - 1, y)):
            if not sp.on(px, py) or (px, py) in ((3, 11), (4, 12)): sp.put(px, py, r[0])
        sp.put(x, y, c)
    for d in range(-arm, arm + 1):            # the middle line again, over the outlines
        x, y = 5 + d, 10 + d
        c = r[5] if d < -1 else r[4] if d < 1 else r[2]
        if make == "gear" and d % 2: c = s[1]
        if make == "band" and abs(d) == 2: c = s[1]
        if make in ("facet", "crown", "flame", "horn") and d == 0: c = s[2]
        if make == "inlay" and abs(d) in (1, 3): c = s[1]
        sp.put(x, y, c)
    if make in ("horn", "crown", "flame"):    # tips that turn towards the blade
        for x, y, c in ((2, 5, r[0]), (1, 5, r[0]), (2, 6, r[4]), (3, 5, r[0]), (9, 13, r[3]), (10, 13, r[0]), (10, 12, r[0]), (9, 12, r[3]), (3, 6, r[0]), (2, 7, r[0])): sp.put(x, y, c)
    return sp


def head(kind, r, s, make): return paint(HEAD[kind], r, s, Sprite(), ADD[make].get(kind, {}))
def sword(metal, r=None, s=None):
    m = METAL[metal]
    return hilt(metal).under(blade(m[4], r or m[0], s or m[1]))


def tool(metal, kind, tip=None):
    r, s = METAL[metal][:2]
    if kind == "sword":
        sp = sword(metal)
    else:
        sp = head(kind, r, s, METAL[metal][5]).under(handle(metal, last={"pickaxe": 11, "axe": 11, "shovel": 8, "hoe": 11, "hammer": 10}[kind]))
    if tip:                                   # diamond on the working edge
        d = ramp(tip)
        for x, y in {"sword": [(x, y) for y in range(16) for x in range(16) if x + y == 14 and x > 6] + [(13, 2), (12, 3), (11, 4), (10, 5)], "axe": [(5, 3), (5, 4), (5, 5), (6, 3), (7, 2), (5, 6), (6, 4)],
                     "pickaxe": [(5, 2), (6, 2), (7, 2), (13, 7), (13, 8), (13, 9), (13, 10)], "hammer": [(5, 4), (6, 3), (7, 2), (6, 4), (7, 3), (8, 2)]}[kind]:
            if sp.on(x, y) and sp.get(x, y) not in (r[0], r[1]): sp.put(x, y, d[2] if (x + y) % 3 else d[1])
    return sp


def cast(kind, r, s, make):
    """A loose head fresh from the mould, in the outline that Create Weaponry's heads have too, so the cracks and the pattern fit."""
    sp = Sprite()
    paint({"sword": """
................
............oo..
...........o54o.
..........o554o.
.........o5543o.
........o55432o.
.......o55433o..
......o55433o...
.....o55433o....
....o55433o.....
...o54433o......
..o54433o.......
..o4433o........
..o1o3o.........
..oooo..........
""", "pickaxe": """
................
................
...ooooooooo....
...o55544443oo..
....ooo33344433o
.....o.oo33o443o
...........o343o
............o43o
............o43o
............o33o
............o32o
............o32o
............o2o.
.............o..
""", "axe": """
................
................
......ooooooo...
.....o5544433oo.
....o555444333oo
...o5544433333o.
...o54443333322o
...o4433oo3322o.
...o332o..o222o.
...o22o....ooo..
....oo..........
""", "shovel": """
................
................
.......oooooo...
......o554443o..
.....o55444332o.
.....o54444332o.
.....o54443332o.
.....o44433322o.
.....o4433322o..
......o33322o...
......o3o2oo....
.......o.o......
""", "hoe": """
................
................
................
................
.....oooooooo...
...oo5554444333o
..o5554443333332
..o44433333322oo
...ooooooo.o332o
............o32o
.............oo.
"""}[kind], r, s, sp)
    marks = {
        "band": {"sword": {(8, 6): "b", (9, 7): "a", (7, 7): "b", (8, 8): "a"}, "pickaxe": {(9, 3): "b", (9, 4): "a", (12, 6): "b", (13, 6): "a"}, "axe": {(8, 3): "b", (8, 4): "b", (9, 5): "a", (9, 6): "a"}, "shovel": {(6, 8): "b", (7, 8): "b", (8, 8): "a", (9, 8): "a", (10, 8): "a"}, "hoe": {(9, 5): "b", (9, 6): "a", (10, 7): "a"}},
        "vein": {"sword": {(12, 3): "b", (11, 4): "c", (10, 5): "b", (8, 7): "b", (7, 8): "c", (5, 10): "b"}, "pickaxe": {(6, 3): "b", (8, 3): "c", (11, 4): "b", (14, 6): "b", (13, 8): "c"}, "axe": {(6, 4): "c", (7, 5): "b", (9, 5): "c", (10, 6): "b"}, "shovel": {(8, 4): "c", (8, 5): "b", (9, 6): "b", (9, 7): "a"}, "hoe": {(5, 6): "c", (7, 6): "b", (10, 6): "b", (13, 8): "a"}},
        "grain": {"sword": {(12, 4): "2", (9, 5): "3", (9, 7): "5", (6, 8): "3", (6, 10): "1", (4, 11): "3"}, "pickaxe": {(6, 3): "3", (8, 4): "1", (10, 4): "5", (13, 6): "2", (13, 9): "2"}, "axe": {(7, 4): "2", (9, 4): "5", (6, 6): "2", (10, 5): "1"}, "shovel": {(8, 4): "3", (7, 6): "2", (10, 6): "1", (9, 5): "5"}, "hoe": {(6, 5): "3", (8, 6): "1", (10, 5): "2", (6, 7): "2"}},
        "rune": {"sword": {(11, 4): "b", (9, 6): "c", (8, 7): "b", (6, 9): "c", (5, 10): "b"}, "pickaxe": {(6, 3): "b", (9, 4): "c", (12, 4): "b", (13, 7): "c", (13, 9): "b"}, "axe": {(7, 4): "c", (8, 5): "b", (10, 4): "b", (6, 6): "b"}, "shovel": {(8, 4): "b", (8, 6): "c", (9, 7): "b", (9, 5): "b"}, "hoe": {(6, 6): "b", (8, 6): "c", (11, 6): "b"}},
        "core": {"sword": {(10, 5): "b", (9, 6): "c", (8, 7): "c", (7, 8): "b", (6, 9): "a"}, "pickaxe": {(11, 4): "b", (12, 4): "c", (13, 4): "b", (13, 5): "b"}, "axe": {(8, 4): "b", (9, 4): "c", (8, 5): "c", (9, 5): "b", (10, 5): "a"}, "shovel": {(8, 5): "b", (9, 5): "c", (8, 6): "c", (9, 6): "b"}, "hoe": {(11, 5): "b", (11, 6): "c", (12, 6): "b"}},
        "inlay": {"sword": {(13, 2): "c", (12, 2): "c", (11, 3): "c", (10, 4): "c", (9, 5): "b", (8, 6): "b", (7, 7): "b", (6, 8): "b", (5, 9): "a", (4, 10): "a"}, "pickaxe": {(4, 3): "c", (5, 3): "c", (6, 3): "b", (7, 3): "b", (13, 12): "b", (13, 11): "b", (13, 10): "c", (13, 9): "b", (12, 4): "c"}, "axe": {(5, 4): "c", (4, 6): "c", (5, 5): "c", (4, 7): "b", (4, 8): "b", (6, 4): "b", (9, 5): "b"}, "shovel": {(7, 3): "c", (6, 4): "c", (6, 5): "b", (8, 3): "b", (6, 6): "b", (9, 3): "b", (9, 6): "b"}, "hoe": {(5, 5): "c", (3, 6): "c", (4, 6): "b", (6, 5): "b", (3, 7): "b", (11, 6): "b"}},
        "rivet": {}, "": {},
    }
    k = {**{str(i): r[i] for i in range(1, 6)}, **dict(zip("abc", s))}
    for (x, y), ch in marks[make].get(kind, {}).items():
        if sp.on(x, y): sp.put(x, y, k[ch])
    return sp


# ------------------------------------------------------------------ worn armor
BOX = {"head": (0, 0, 8, 8, 8), "body": (16, 16, 8, 12, 4), "arm": (40, 16, 4, 12, 4), "leg": (0, 16, 4, 12, 4)}


def faces(part, dy=0):
    x, y, w, h, d = BOX[part]
    y += dy
    return dict(top=(x + d, y, w, d), bottom=(x + d + w, y, w, d), right=(x, y + d, d, h), front=(x + d, y + d, w, h), left=(x + d + w, y + d, d, h), back=(x + 2 * d + w, y + d, w, h))


def shade(r, v): return r[max(1, min(5, int(round(v))))]


def pattern(make, r, s, part, face, x, y, w, h, lo, hi):
    """The surface between the rows lo and hi of one face: light from above, darker sides, and the make's own work."""
    ex = min(x, w - 1 - x)
    v = 4.1 - 2.0 * (y - lo) / max(1, hi - lo) - (ex == 0) * .8 + (ex == w // 2 - 1 and face in ("front", "back")) * .5 - (face in ("left",)) * .5 - (face == "back") * .4
    edge = y in (lo, hi)
    mid = x in ((w - 1) // 2, w // 2)
    c = shade(r, v)
    if y == hi: c = r[1]
    if make == "plain":
        if part == "body" and y == lo + 8: c = s[1] if x % 3 else s[2]
        if part in ("leg", "arm") and y == lo + 3: c = s[1]
    elif make == "gear":
        if y == hi: c = r[2] if x % 2 else r[0]
        if part == "body" and face in ("front", "back") and mid and lo + 4 <= y <= lo + 5: c = s[2] if y == lo + 4 else s[1]
        elif part == "body" and face in ("front", "back") and abs(x - (w - 1) / 2) + abs(y - lo - 4.5) == 2: c = r[5]
        if part != "body" and y == lo + 1 and x in (1, 2): c = s[2] if x == 1 else s[1]
        if edge and y == lo: c = r[4] if x % 2 else r[2]
    elif make == "band":
        if (y - lo) % 4 == 3: c = s[1] if x % 4 else s[2]
        if (y - lo) % 4 == 0: c = shade(r, v + .9)
    elif make == "scale":
        k = (x + 2 * ((y - lo) // 2 % 2)) % 4
        if (y - lo) % 2 == 1 and k in (0,): c = shade(r, v - 1)
        elif (y - lo) % 2 == 0 and k == 1: c = shade(r, v + .6)
        else: c = shade(r, v)
        if y == lo: c = s[1] if x % 2 else s[2]
    elif make == "horn":
        if face in ("front", "back") and part == "body" and abs(ex - (y - lo) * .5) < .6: c = s[1]
        if ex == 1 and part != "body" and (y - lo) % 3 != 2: c = shade(r, v + 1)
        if part != "body" and y == lo + 2 and x in (1, 2): c = s[2] if x == 1 else s[1]
        if y == hi and x % 3 == 1: c = r[3]
    elif make == "crown":
        if part == "body" and face in ("front", "back") and (ex == (y - lo) // 2 or y == lo + 7): c = s[1]
        if part == "body" and face == "front" and mid and lo + 3 <= y <= lo + 4: c = s[2]
        if part != "body" and y == hi - 1: c = s[1] if x % 2 else s[0]
        if part != "body" and y == lo + 1 and x in (1, 2): c = s[2]
        if y == lo: c = shade(r, 5)
    elif make == "inlay":
        if part == "body" and face in ("front", "back") and ((ex == 1 and lo + 2 <= y <= lo + 6) or (y in (lo + 2, lo + 6) and ex > 0)): c = s[1] if (x + y) % 3 else s[2]
        if part != "body" and y in (lo + 1, hi - 1) and hi - lo > 2: c = s[1] if x % 2 else s[2]
        if part == "arm" and lo + 4 <= y <= lo + 6: c = s[x % 2]
        if part == "body" and face in ("left", "right") and y > lo + 3: c = s[(x + y) % 2]
    elif make == "facet":
        k = (x + (y - lo) * 1) % 4
        if (ex == 0 if w > 4 else x == 0) or y == lo or (part != "body" and (y - lo) % 4 == 0): c = s[2] if y == lo and x % 4 == 1 else s[1]
        else: c = shade(r, v + (1.3 if (x + y - lo) % 5 < 2 else -.6 if (x - y + lo) % 5 == 0 else 0))
        if y == hi: c = s[0]
    elif make == "flame":
        f = hi - y - (2, 0, 3, 1, 2, 4, 0, 1)[(x * 3 + len(face)) % 8]
        if f < 0: c = s[2] if y == hi else s[1]
        elif f == 0: c = s[1]
        elif f == 1: c = s[0]
        if part == "body" and face == "front" and mid and lo + 3 <= y <= lo + 4: c = s[2] if y == lo + 3 else s[1]
    return c


def worn(metal, layer):
    r, s, _, make = METAL[metal][:4]
    crystal = metal == "crystalite"
    sp = Sprite(64, 32)

    def cover(part, rows, skip=lambda f, x, y: False, caps=("top",)):
        for f, (fx, fy, w, h) in faces(part).items():
            for y in range(h):
                for x in range(w):
                    if f in ("top", "bottom"):
                        if f in caps:
                            e = min(x, w - 1 - x, y, h - 1 - y)
                            c = r[2] if e == 0 else r[4] if e == 1 else r[3]
                            if make in ("facet",) and e == 0: c = s[1]
                            if make in ("crown", "gear", "horn") and x in (w // 2 - 1, w // 2): c = r[5] if x < w // 2 else r[4]
                            if make == "flame" and e > 1: c = s[0]
                            if make == "inlay" and e == 1: c = s[1]
                            sp.put(fx + x, fy + y, c)
                    elif rows[0] <= y <= rows[1] and not skip(f, x, y):
                        sp.put(fx + x, fy + y, pattern(make, r, s, part, f, x, y, w, h, *rows))
    if layer == 1:
        def open_face(f, x, y):
            if f == "front": return y > 3 and 1 < x < 6 and not (y == 4 and make in ("band", "crown") and x in (2, 5)) and not (y < 6 and x in (3, 4) and make in ("plain", "gear", "crown", "horn")) or y > 6
            return y > (6 if f == "back" else 5 + (x < 4 if f == "left" else x > 3))
        cover("head", (0, 7), open_face)
        for f, (fx, fy, w, h) in faces("head").items():     # the rim over the eyes and round the head
            if f in ("top", "bottom"): continue
            for x in range(w): sp.put(fx + x, fy + 3, (s[2] if x % 3 == 0 else s[1]) if make not in ("plain", "scale") else r[2] if make == "scale" else s[1])
        cover("body", (0, 9 if make == "plain" else 10), lambda f, x, y: f == "front" and y == 0 and 2 <= x <= 5 or f in ("front", "back") and y == 10 and (x in (0, 7)), caps=())
        for x in range(8):                                   # shoulders
            for y in range(4):
                if x in (0, 1, 6, 7): sp.put(20 + x, 16 + y, r[3] if x in (1, 6) else r[2])
        n = {"plain": 4, "gear": 5, "band": 7, "scale": 6, "horn": 5, "crown": 6, "inlay": 8, "facet": 6, "flame": 6}[make]
        cover("arm", (0, n))
        cover("leg", (7 if make != "plain" else 8, 11), caps=("bottom",))
    else:
        cover("body", (7, 11), caps=())
        cover("leg", (0, {"plain": 6}.get(make, 8)), caps=())
    if layer == 2:
        for f, (fx, fy, w, h) in faces("body").items():
            if f not in ("top", "bottom"):
                for x in range(w): sp.put(fx + x, fy + 8, s[1] if x % 4 else s[2])
    return sp


TOOLS, PIECES = ("sword", "pickaxe", "axe", "shovel", "hoe"), ("helmet", "chestplate", "leggings", "boots")


def moved(sp, dx, dy):
    out = Sprite()
    for y in range(16):
        for x in range(16):
            if sp.on(x, y): out.put(x + dx, y + dy, sp.get(x, y))
    return out


def everything():
    """{texture: Sprite}"""
    out = {}
    for m, own in (("bronze", True), ("brass", True), ("constantan", True), ("thallasium", False), ("terminite", False), ("aeternium", False), ("cincinnasite", False), ("nether_ruby", False), ("flaming_ruby", False)):
        ns = "alloygear" if own else "betterend" if m in ("thallasium", "terminite", "aeternium") else "betternether"
        r, s, w, _, _, make = METAL[m]
        for t in TOOLS + (() if own else ("hammer",)): out[f"{ns}:item/{m}_{t}"] = tool(m, t)
        for p in PIECES: out[f"{ns}:item/{m}_{p}"] = armor(m, p)
        for l in (1, 2): out[f"{ns}:models/armor/{m}_layer_{l}"] = worn(m, l)
        if ns == "betterend":
            for t in ("pickaxe", "axe", "shovel", "hoe", "hammer"): out[f"{ns}:item/{m}_{t}_head"] = moved(head(t, r, s, make), -1, 2)
            out[f"{ns}:item/{m}_sword_blade"], out[f"{ns}:item/{m}_sword_handle"] = blade(METAL[m][4], r, s, 7), hilt(m)
    for t in ("sword", "axe", "pickaxe", "hammer"): out[f"betternether:item/cincinnasite_{t}_diamond"] = tool("cincinnasite", t, "235a68 58adb4 bfe8e0")
    for m in ("bronze", "constantan"):
        for t in TOOLS: out[f"alloygear:item/{m}_{t}_head"] = cast(t, *METAL[m][:2], METAL[m][5])
    for t in TOOLS: out[f"alloygear:item/cincinnasite_{t}_head"] = cast(t, *METAL["cincinnasite"][:2], "inlay")
    for m, (r, s, make) in HEADS.items():
        for t in TOOLS if m != "bostrox" else ("sword",): out[f"alloygear:item/{m}_{t}_head"] = cast(t, ramp(r), ramp(s), make)
    return out


def main():
    n = 0
    for name, sp in everything().items():
        if name.startswith("alloygear:"): sp.save(os.path.join(RES, "assets", "alloygear", "textures", *f"{name.split(':')[1]}.png".split("/")))
        else: write(PACK, name, sp)
        n += 1
    print(f"{n} pictures of armor, tools and heads")


if __name__ == "__main__": main()
