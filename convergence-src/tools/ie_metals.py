"""Immersive Engineering's metals: one drawing per kind of thing, one row of shades per metal, so that ingot, nugget, plate, dust, wire and
block of a metal belong together and all metals look like one set. Ingots lie like Ashen's, sheets like Create's. ie_style.draw() writes them.
Shades, dark to light: o outline, s deep shade, d dark, m middle, l light, h edge."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pixel import Sprite, ramp, outline, turned, mix, write

METAL = {
    "aluminum": "3c4446 596567 7b8786 9ba7a4 bac3be dbe1da",
    "constantan": "471c1a 6b322c 8f4d42 ad6a59 c98e78 e4bca6",
    "copper": "682a19 7e3a22 a25c36 b57144 ca965b e6c794",
    "electrum": "5e3f2e 876038 a98350 bf9f5e d3bd7c e8dfae",
    "gold": "783d13 8f5724 b88440 cfa85b e6d687 f5f2d0",
    "iron": "303738 4b4f4f 6c6b69 8b8783 a8a39c cbc6be",
    "lead": "1d202d 2b2f41 3c4157 51576f 6b7189 9297a9",
    "nickel": "383b2e 53574a 72765f 919579 b1b497 d3d4bd",
    "silver": "3b4450 5a6671 7e8c95 a3b0b6 c6d1d3 eaf0ee",
    "steel": "1b1a1d 2b2a2d 403f41 575555 777572 a8a49e",
    "uranium": "1c281b 2d3d29 43573b 5d7450 7c9462 a9bb84",
    "netherite": "0d0d14 1f1d29 2d2836 3c3340 4d414c 746a70",
    "graphite": "0e0d0f 171619 232225 302f32 434145 636065",
}
DUST = {**METAL, "sulfur": "5e4a12 8a6f1c b39430 ccb44a e0d073 f2eaa6", "saltpeter": "5b5a58 84827e a8a59f c4c1ba dbd8d0 f0eee7", "coke": "121113 1b1a1c 262527 353335 494648 656264",
        "wood": "4f3a20 73552f 96733f b39153 c9ab6e dfca98", "quartz": "6e5a5f 8a777a b39e9b d0c0ba e3dbd5 f7f5f2"}
RAW = {"aluminum": "4a211a 6b3426 8c4c38 a9664b c08769 d9ad8e", "lead": "1b1e2a 2a2d3e 3a3f54 4d5369 686e84 8b90a2", "nickel": "33362b 4d5143 696d59 898d75 aaad95 c8cab4",
       "silver": "3b4450 5d6973 818e96 a5b1b6 c8d1d2 e8eeec", "uranium": "1e2a1c 34462c 4a5f3c 667a3c 8f9a48 c0bf5c"}
KEYS = "osdmlh"

INGOT = """
................
...........oo...
.........oollo..
.......oollmho..
......olmmmhdso.
....oolmmmhddso.
...olmmmmhddsso.
..olmmmmhddsso..
..ohlmmhddsso...
..odhlhddsso....
..odmhddsso.....
..osdmdsso......
...osdsso.......
....oooo........
"""
NUGGET = """
................
................
................
................
......ooo.......
.....olhmo......
....olhmmdo.....
....olmmddo.....
....omlmdso.....
....osmddso.....
.....osdso......
......ooo.......
"""
PLATE = """
................
................
.........oo.....
.......oolho....
......olmmmho...
....oolmsmmmho..
...olmmmmmmmmho.
..olmmmmmmmsmmdo
.olmsmmmmmmmmdso
.ohmmmmmmmmmdso.
.oshmmmmmsmdso..
..oshmmmmmdso...
...oshmmmdso....
....oshhdso.....
.....ooooo......
"""
HEAP = """
................
................
................
................
.......ooo......
.....oolhmo.....
....olmhlmmo....
...olhmlmmlmo...
..olmmmmmhmmdo..
..omlmhmmmmddo..
.olmmmmmlmmmddo.
.ommhmdmmmdmddso
olmmmmmmmhmmddso
osdmmdmmdmdddsso
.oosddsddsssooo.
...oooooooooo...
"""
LUMP = """
................
.......ooo......
.....oolhlo.....
....olhlmmdo....
...ollmmmddooo..
...olmmddsolhlo.
..oomddssolhmmdo
.olloosooolmmmdo
olhlmmooloommdso
olmmmddolhosdso.
ommmddsohmmdoo..
osddddsommmdso..
.ossssoommddso..
..ooooosdddso...
.......ossso....
........ooo.....
"""
ROD = """
................
.............oo.
............ohlo
...........ohlmo
..........ohlmo.
.........ohlmo..
........ohlmo...
.......ohmdo....
......olmdo.....
.....olmdo......
....olmdo.......
...olmdo........
..olmdo.........
.osmdo..........
.osdo...........
..oo............
"""
def art(grid, shades): return Sprite().grid(grid, dict(zip(KEYS, ramp(shades))))


def coil(shades):
    """Wire wound into a ring that lies tilted, tied in two places."""
    s, c, at = Sprite(), ramp(shades), turned(8, 8, 38)

    def ring(x, y, k=0):
        u, v = at(x, y - k)
        return math.hypot(u / 7.7, v / 5.6), u, v
    s.fill(lambda x, y: .36 < ring(x, y, 1)[0] <= 1.04, lambda x, y: c[1])

    def colour(x, y):
        d, u, v = ring(x, y)
        turn = int((d - .36) / .16)
        return c[1] if turn % 2 else c[5 if v < -1 and u > -2 else 4 if v < 1.4 else 3]
    s.fill(lambda x, y: .36 < ring(x, y)[0] <= 1, colour)
    outline(s, c[0])
    s.dots([(3, 9), (4, 8), (4, 9), (5, 8), (11, 5), (12, 5), (11, 6), (12, 6)], ramp("5a4632")[0])
    s.dots([(4, 8), (11, 5)], ramp("8a7050")[0])
    return s


def spool(wire, wood="1f130d 3b271d 54382a 7d5a44 a07d61"):
    """Wire on a wooden reel. wire: six shades"""
    w, c = ramp(wood), ramp(wire)
    s = Sprite()
    for x in range(3, 12):                          # the wire, turn beside turn
        for y in range(3, 13):
            v = 5 if y == 4 else 4 if y < 7 else 3 if y < 9 else 2 if y < 11 else 1
            s.put(x, y, c[0] if y in (3, 12) else c[v] if x % 2 else mix(c[max(1, v - 1)], c[0], .35))
    ell = lambda cx, cy, a, b: (lambda x, y: ((x - cx) / a) ** 2 + ((y - cy) / b) ** 2 <= 1)
    for cx, a in ((2.5, 2.2), (12.8, 3.1)):         # the two ends of the reel
        d = Sprite()
        d.fill(ell(cx, 8, a, 6.9), lambda x, y: w[3] if (x - cx) * 1.4 + (y - 8) < -1.5 else w[2])
        outline(d, w[0])
        if a > 3:
            d.dots([(10, 6), (10, 5), (11, 3), (12, 2)], w[4])
            d.fill(ell(12.9, 8, 1.6, 3), lambda x, y: w[1]); d.fill(ell(13, 8.2, 1, 2), lambda x, y: w[0])
        d.under(s); s = d
    return s


WIRE = {"copper": METAL["copper"], "electrum": METAL["electrum"], "steel": METAL["steel"], "copper_ins": "2e2c26 47443b 625e52 7d786a 989383 b8b3a3", "electrum_ins": "1f1d1b 2e2b29 403c39 55504b 6c6660 8c857d",
        "redstone": "3a0a0e 59040a 7a1518 9c2a24 b84a35 d17a5c", "structure_rope": "3a2a1a 5a4329 7a5e3b 9a7a4f b5976a d1b88c", "structure_steel": "121214 1f1e21 2d2c2f 3f3e40 575555 777572"}


def rough(x, y, k):
    """A quiet, repeatable speckle, 0..1"""
    v = math.sin(x * 12.9898 + y * 78.233 + k * 37.719) * 43758.5453
    return v - math.floor(v)


def block(shades, k):
    """A storage block: a rim with light from the upper left, a groove, and a pressed plate with one broad gleam across it."""
    c, s = ramp(shades), Sprite()
    for y in range(16):
        for x in range(16):
            e, low, d = min(x, y, 15 - x, 15 - y), x + y > 15, x + y
            if e == 0: v = 2 if low else 4
            elif e == 1: v = 3 if low else 4 if rough(x, y, k) > .75 else 3
            elif e == 2: v = 4 if low else 1
            elif e == 3: v = 3
            else: v = 4 if d in (12, 13, 15) else 2 if rough(x // 2, y, k) > .9 else 3
            s.put(x, y, c[v])
    for x in (1, 14):
        for y in (1, 14): s.put(x, y, c[5]); s.put(x + (1 if x < 8 else 0), y + (1 if y < 8 else 0), c[1])
    return s


def sheetmetal(shades, k):
    """Pressed ribs, four pixels each, that run on into the next block, with rivets above and below."""
    c, s = ramp(shades), Sprite()
    for y in range(16):
        for x in range(16):
            v = (4, 3, 3, 2)[x % 4]
            if v == 3 and rough(x, y // 3, k) > .8: v = 2 if x % 4 == 2 else 4
            if y == 15 and v > 1: v -= 1
            s.put(x, y, c[v])
    for x in (1, 5, 9, 13):
        for y in (2, 13): s.put(x, y, c[5]); s.put(x, y + 1, c[1])
    return s


DYE = {"white": "9a9c9b", "orange": "a8612f", "magenta": "8a4a80", "light_blue": "4d8299", "yellow": "b3923f", "lime": "648040", "pink": "b07f88", "gray": "46484a", "light_gray": "7b7a76", "cyan": "31656a",
       "purple": "5f437c", "blue": "3f4577", "brown": "60462f", "green": "465230", "red": "7c3634", "black": "272729"}


def dyed(h):
    m = ramp(h)[0]
    m = mix(m, (sum(m) // 3,) * 3, .22)
    return " ".join("%02x%02x%02x" % c for c in (mix(m, (12, 12, 18), .62), mix(m, (16, 16, 22), .42), mix(m, (20, 20, 26), .22), m, mix(m, (214, 208, 196), .16), mix(m, (228, 224, 214), .38)))


def everything():
    """{texture: Sprite}"""
    out, I, B = {}, "immersiveengineering:item/", "immersiveengineering:block/metal/"
    out[I + "material_plate_duroplast"] = art(PLATE, "2a1a10 47301e 654730 846244 a58260 c9ab85")
    for n, c in METAL.items():
        if n == "graphite": out[I + "material_ingot_hop_graphite"] = art(INGOT, c); out[I + "material_plate_hop_graphite"] = art(PLATE, c); continue
        if n not in ("gold", "iron", "netherite"): out[I + "metal_ingot_" + n] = art(INGOT, c)
        if n != "gold": out[I + "metal_nugget_" + n] = art(NUGGET, c)
        if n != "netherite": out[I + "metal_plate_" + n] = art(PLATE, c)
        if n in ("aluminum", "iron", "netherite", "steel"): out[I + "material_stick_" + n] = art(ROD, c)
        if n in ("aluminum", "copper", "electrum", "lead", "steel"): out[I + "material_wire_" + n] = coil(c)
        if n not in ("gold", "iron", "netherite", "uranium", "copper"): out[B + "storage_" + n] = block(c, len(n))
        if n != "netherite": out[B + "sheetmetal_" + n] = sheetmetal(c, len(n))
    for n, c in DYE.items(): out[B + "sheetmetal_" + n] = sheetmetal(dyed(c), len(n))
    for n, c in DUST.items():
        if n == "netherite": continue
        out[I + {"graphite": "material_dust_hop_graphite", "sulfur": "material_dust_sulfur", "saltpeter": "material_dust_saltpeter", "coke": "material_dust_coke", "wood": "material_dust_wood"}.get(n, "metal_dust_" + n)] = art(HEAP, c)
    out[I + "fertilizer"] = art(HEAP, "54423c 755e56 96796e b39a8f cdbab0 e8ddd5")
    for n, c in RAW.items(): out[I + "metal_raw_" + n] = art(LUMP, c)
    for n, c in WIRE.items(): out[I + "wirecoil_" + n] = spool(c)
    out[I + "material_stick_treated"] = art(ROD, "221711 2e1e17 482f23 614232 7d5a44 a07d61")
    return out


def draw(pack):
    for n, s in everything().items(): write(pack, n, s)
