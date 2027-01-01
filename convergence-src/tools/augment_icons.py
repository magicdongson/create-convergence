#!/usr/bin/env python3
"""Draws the icons of all backpack augments, 12x12, our own drawings. Usage: augment_icons.py [sheet.png]
One look for all: a dark outline and light from the upper left. The colour of the outline and of the main part says what kind an augment is:
amber gathers, green farms, red keeps you alive, violet is magic and the way back, blue is tools."""
import os, sys
from PIL import Image
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "packpolish", "res", "assets")
h = lambda s: tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
KIND = {k: dict(zip("k1234", map(h, v.split()))) for k, v in {
    "gather": "3a2412 7a4a1c a86c28 d29a44 f2cd7e", "farm": "17301c 2f5a2c 4a8238 74ad4c aad878", "live": "3c1418 7a2426 a83a30 d2624a f2a07a",
    "magic": "26183f 4a3078 6d4cac 9878d6 cdb4f6", "tool": "16263a 2c4a6a 446f98 6c9cc4 a8d0ea"}.items()}
ALL = {".": (0, 0, 0, 0), **{c: h(v) for c, v in dict(s="4a4c54", m="767a84", M="a8acb4", w="e8e8e0", o="5f4128", O="9a7044", r="d8482c", y="ffc94e", b="3f86d8", B="9ad0f8").items()}}
ICONS = {
 "backpacked/funnelling": ("gather", "kkkkkkkkkkkk k3444444332k k2222222211k .k33333221k. ..k332221k.. ...k3221k... ....k32k.... ....k32k.... ....kkkk.... .....yy..... ....yyyy.... .....yy....."),
 "backpacked/lootbound": ("gather", "....kkkk.... ...k4332k... ....k22k.... ...krrrrk... ..k433322k.. .k43333222k. k4333yy3222k k333yyyy222k k333yyyy221k k3333yy2221k .k33322211k. ..kkkkkkkk.."),
 "backpacked/hopper_bridge": ("gather", "kkkkkkkkkkkk kMkkkkkkkkmk kMmmmmmmmmsk .kMmmmmmmsk. ..kMmmmmsk.. ...kMmmsk... ....kmsk.... ....kkkk.... ..3......3.. .344444443.. 34444444443. .3........3."),
 "augmented/crafting": ("gather", "......33.... .....3443... ....344443.. ...33344333. ......34.... ......34.... kkkkkk34.... kOOOok3..... kOooosk..... kOoossk..... kooossk..... kkkkkkk....."),
 "backpacked/seedflow": ("farm", "......kkk... ..kk.k43k... .k43kk3k.... .k432k2k.... ..kk32k..... ....k2k..... ....k2k..... ..oooooooo.. .oOOoOOOoOo. .oOoOOOoOOo. ..oooooooo.. ............"),
 "backpacked/farmhand": ("farm", "....kkkkk... ...kwMMMMk.. ...kkkkMOk.. ......kOok.. .y...kOok... yyy.kOok.... yyykOok..... yyykok...... .3.kk....... .3.3........ .33......... .3.........."),
 "augmented/feeding": ("live", "......kkkk.. .....k4332k. ....k433322k ....k333221k ....k33221k. ....k2221k.. ...kwkkkk... ..kwwk...... .kwwk....... kwwk........ kwk......... .k.........."),
 "augmented/cooking": ("live", ".....k...... ....k3k..... ...k33k.k... ..k3343k3k.. ..k344433k.. .k3444443k.. .k344y443k.. .k34yyy43k.. kkkkkkkkkkkk kMmmmmmmmmsk .kMmmmmmmsk. ..kkkkkkkk.."),
 "augmented/stealing": ("live", "......kk.... .....kook... .....krrk... ....kOOok... ...kOOOook.. ..kOOObook.. ..kOOBbook.. .kOOBbbbook. .kOObbbbook. .kOOObbOook. ..kOOOoook.. ...kkkkkk..."),
 "backpacked/imbued_hide": ("live", ".kk......kk. k32k.kk.k32k k332k32k332k .k33333322k. ..k333332k.. ..k343322k.. .k34433322k. k3333333322k k332333k222k k22k232kk22k .kk.k22k.kk. .....kk....."),
 "backpacked/giant": ("live", "....kkkk.... ...k4kk2k... ...k3kk2k... ..kkkkkkkk.. ..k433322k.. .k43333222k. .k43333222k. .k33333222k. k43333332222 k33333322211 k22222211111 kkkkkkkkkkkk"),
 "augmented/experience": ("magic", "....kkkk.... ..kk3333kk.. .k33kkkk32k. .k3k.4..k2k. k3k..44..k2k k3k.4B44.k2k k3k4Bw444k2k k3k4B444.k2k .k3k444.k2k. .k32kkkk21k. ..kk2211kk.. ....kkkk...."),
 "backpacked/immortal": ("magic", "..kkk..kkk.. .k344kk332k. k3444333332k k34w4333332k k34443y3332k k3443yyy322k k33333y3222k .k33333222k. ..k333222k.. ...k3222k... ....k22k.... .....kk....."),
 "augmented/recovery": ("magic", "...kkkkk.... ...k433k.... ...k433k.... 4..k333k.... ...k332k.... .4.k3322kk.. ...k333322k. 4..k3333322k ...k2222222k .4.kkkkkkkkk ............ 4.4.4.4.4.4."),
 "backpacked/recall": ("magic", ".....kk..... ....k43k.... ...k4332k... ..k433332k.. .k43333332k. kkkkkkkkkkkk .kwwwwwwwMk. .kwwkkkwwMk. .kwwk4kwwMk. .kwwk3kwwMk. .kkkkkkkkkk. ............"),
 "backpacked/reforge": ("tool", "..kkkkk..... .kwMMmsk.... .kMMmmsk.... ..kkOkk..... ...kOk..y... ...kOk.yyy.. ...kok..y... kkkkkkkkkkk. k433333322kk .kk33322kk.. ...k322k.... ..kkkkkkkk.."),
 "augmented/swapping": ("tool", "..kkkkkk.... .kwMMMMmk... ..kkkkOMmk.. .....kOkMmk. ....kOk.kmk. ...kOk..kmk. ..kOk....k.. .kok...3.... .kk....44... ...3444444.. .......44... .......3...."),
 "backpacked/lightweaver": ("tool", "....y..y.... ..y..yy..y.. ....ywwy.... ...ywwwwy... ....ywwy.... ....kOOk.... ....k43k.... ....kOok.... ....k32k.... ....kOok.... ....kOok.... .....kk....."),
 "backpacked/quiverlink": ("tool", ".rw.rw.rw... .rw.rw.rw... ..O..O..O... .kkkkkkkkk.. .k4433322k.. .kkkkkkkkk.. .k3333222k.. .k3433222k.. .k3433222k.. .k3333222k.. .k2222111k.. ..kkkkkkk..."),
 "augmented/trash": ("tool", "...r..y..... ....ryr..... ...ryyyr.... .kkkkkkkkk.. .k4333322k.. ..kkkkkkk... ..k33322k... ..k3r3r2k... ..k3r3r2k... ..k3r3r2k... ..k22211k... ...kkkkk...."),
 "backpacked/empty": ("tool", "............ .mm.mmmm.mm. .m........m. ............ .m...mm...m. .m...mm...m. .m.mmmmmm.m. .m.mmmmmm.m. ............ .m........m. .mm.mmmm.mm. ............"),
}
ICONS["backpacked/empty"] = ("tool", "............ .ss.ssss.ss. .s........s. .....mm..... .s...mm...s. .s.mmmmmm.s. .s.mmmmmm.s. .s...mm...s. .....mm..... .s........s. .ss.ssss.ss. ............")
sheet = Image.new("RGBA", (7 * 104, 3 * 104), h("2b2b30"))
for n, (name, (kind, rows)) in enumerate(ICONS.items()):
    rows = rows.split(); key = {**ALL, **KIND[kind]}
    assert len(rows) == 12 and all(len(r) == 12 for r in rows), (name, [len(r) for r in rows])
    im = Image.new("RGBA", (12, 12)); im.putdata([key[c] for r in rows for c in r])
    space, icon = name.split("/"); out = os.path.join(HERE, space, "textures", "gui", "sprites", "augment"); os.makedirs(out, exist_ok=True)
    im.save(os.path.join(out, icon + ".png"))
    sheet.alpha_composite(im.resize((96, 96), 0), (n % 7 * 104 + 4, n // 7 * 104 + 4))
if len(sys.argv) > 1: sheet.save(sys.argv[1])
