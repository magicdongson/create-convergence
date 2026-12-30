"""Pictures and models of the boss bags, all drawn here: twelve looks, three shapes (sack, coffer, urn), few tones, dark outline, light from the upper left, as Ashen does.
The second layer (cord, seal, gem) is grey and gets the boss's own colour in the game.   python convergence-src/tools/bossbag_art.py [preview.png]"""
import json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from PIL import Image
from pixel import Sprite, ramp
OUT = os.path.join(HERE, "..", "bossbags", "res", "assets", "bossbags")
# o outline, 1 to 5 the material from dark to light, a b c the grey of the tinted layer, x y the mark's two tones
SACK = """
................
.....o...oo.....
....o3o.o42o....
....o43o432o....
.....o4432o.....
.....abbcba.....
.....o3322o.....
....o443322o....
...o44433322o...
..o4444333221o..
..o4543333221o..
..o4443333221o..
..o4433332211o..
..o3333322211o..
...o32222111o...
....oooooooo....
"""
COFFER = """
................
................
................
...oooooooooo...
..o4554444332o..
.o455444433322o.
.o444333322211o.
.oooooabbaooooo.
.o3333bccb2221o.
.o4433abba3221o.
.o4333333322o1o.
.o4333333222o1o.
.o3333322222o1o.
.o2222221111o1o.
.oooooooooooooo.
................
"""
URN = """
................
.....oooooo.....
....o443322o....
.....abbcba.....
......o32o......
....oo4322oo....
...o44433322o...
..o4454333221o..
..o4543333221o..
..o4443333221o..
..o4433332211o..
...o43332211o...
....o332211o....
.....o3221o.....
....o433221o....
....oooooooo....
"""
GREY = {"a": (112, 112, 112), "b": (176, 176, 176), "c": (236, 236, 236)}
# look: shape, outline and five tones, mark (x, y tones), mark's pixels below the cord or lid
MARKS = {
    "sack": {"flame": ["...x....", "..xx....", "..xyx...", ".xyyx...", ".xyyyx..", "..xyx..."], "sea": ["........", ".xx..xx.", "x..xx..x", "........", ".yy..yy.", "y..yy..y"],
             "sand": ["...x....", "..xyx...", ".xyyyx..", "xyyyyyx.", ".......", "xxxxxxx."], "wild": ["....xx..", "..xxyx..", ".xyyxx..", ".xyxx...", ".xx.....", "x......."],
             "sky": ["........", "..xx....", ".xyyxx..", "xyyyyyx.", ".xxxxx..", "........"], "plain": ["........", "...xx...", "..x..x..", "..x..x..", "...xx...", "........"]},
    "coffer": {"machine": ["x.......x", ".........", "x.......x"], "frost": ["..y...y..", ".xyx.xyx.", "..y...y.."], "void": [".x.....x.", "xyx...xyx", ".x.....x."]},
    "urn": {"undead": [".xxxx..", "xyxyxx.", "xyxyxx.", ".xxxx..", ".x.xx.."], "eldritch": ["..xxx..", ".xyyyx.", "xyy.yyx", ".xyyyx.", "..xxx.."], "sculk": ["x..y..x", ".xx.xx.", "..xyx..", ".xx.xx.", "x..y..x"]},
}
TONES = {  # outline, 1..5, mark dark, mark light
    "plain": "241d1a 4a382c 5f4a39 77604a 8f7760 a68f76 3a2c24 3a2c24", "flame": "1e1214 3a2222 4d2c2a 633a34 7a4a40 925c4e d8662a f6c04e",
    "sea": "101c24 1e3a48 2a4e5c 386472 4a7c88 66969e 8fc4c4 2c5260", "sand": "2a2016 6a5030 836540 9c7c50 b59564 ccae7e 5a4226 e6d2a0",
    "wild": "161c12 2c3a22 3c4d2c 4f6338 657a48 7e935e 9cb85c 26321c", "sky": "242a34 5c6878 748292 8e9cac aab6c2 c4ced8 e8eef2 f8fafa",
    "machine": "1a1614 45352a 5c4835 78603f 977c4c b69a62 2c241e 2c241e", "frost": "1a2630 3e5a6c 527488 6a90a4 88aebe aaccd6 d8eef4 f4fcfc",
    "void": "120e1c 241c36 32284a 42365f 554876 6c5e90 c890e8 f0d8fc", "undead": "17191c 33383c 464c50 5c6366 757c7c 90968f d8d6c4 17191c",
    "eldritch": "160f18 30202f 432d40 583c52 705066 8a677e d0a040 f4e490", "sculk": "08141a 0e2630 15353f 1e4650 2a5a62 3a7074 38b8b4 a0f0e4",
}
LOOKS = "plain flame sea void undead machine sand eldritch wild frost sky sculk".split()  # the order Looks.java knows


def draw(look):
    shape = next(s for s, m in MARKS.items() if look in m)
    t = ramp(TONES[look]); key = {"o": t[0], **{str(i + 1): t[i + 1] for i in range(5)}, "x": t[6], "y": t[7]}
    grid = {"sack": SACK, "coffer": COFFER, "urn": URN}[shape].strip("\n")
    a = Sprite().grid(grid, key); b = Sprite().grid(grid, GREY)
    x, y = {"sack": (4, 8), "coffer": (3, 10), "urn": (4, 7)}[shape]
    a.grid("\n".join(MARKS[shape][look]), key, x, y)
    # under the tinted layer the picture is closed, so nothing shines through at the edge
    for i in range(16):
        for j in range(16):
            if b.on(i, j): a.put(i, j, t[0])
    return a.image(), b.image()


def main():
    tex = os.path.join(OUT, "textures", "item"); mod = os.path.join(OUT, "models", "item")
    os.makedirs(tex, exist_ok=True); os.makedirs(mod, exist_ok=True)
    sheet = Image.new("RGBA", (12 * 100, 110), (60, 60, 64, 255)); tints = [0xC8A860, 0xFF9A30, 0x58B8FF, 0xC060FF, 0x58E0A8, 0xE8B850, 0xE0B050, 0xC070F0, 0x78B850, 0x78C8F0, 0xD8ECFF, 0x30D8D0]
    for n, look in enumerate(LOOKS):
        a, b = draw(look)
        a.save(f"{tex}/{look}.png"); b.save(f"{tex}/{look}_seal.png")
        json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"bossbags:item/{look}", "layer1": f"bossbags:item/{look}_seal"}}, open(f"{mod}/{look}.json", "w", newline="\n"), indent=1)
        c = tints[n]; tinted = b.copy()
        tinted.putdata([(p[0] * (c >> 16) // 255, p[1] * (c >> 8 & 255) // 255, p[2] * (c & 255) // 255, p[3]) for p in b.getdata()])
        a.alpha_composite(tinted); a = a.resize((96, 96), 0); sheet.alpha_composite(a, (n * 100 + 2, 7))
    json.dump({"parent": "bossbags:item/plain", "overrides": [{"predicate": {"bossbags:look": n / 100}, "model": f"bossbags:item/{l}"} for n, l in enumerate(LOOKS)]}, open(f"{mod}/boss_bag.json", "w", newline="\n"), indent=1)
    if len(sys.argv) > 1: sheet.save(sys.argv[1])


main()
