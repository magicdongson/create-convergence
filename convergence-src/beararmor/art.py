"""Draws the bear armors: what the bear wears and the item. usage: python3 art.py   (writes res/assets; own art, nothing copied)
Every box is painted face by face in its own space, so plates, rims and rivets sit where the box is and not where the texture happens to be."""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE + "/../tools")
from pixel import Sprite, ramp

LEATHER = ramp("2b1c16 43291d 5e3a27 7a4d33 96643f")
FUR = ramp("3a2a22 57402f 77593f 957453")
TIERS = {  # plate dark to light, rim, rivet
    "hide": (LEATHER, FUR[2], ramp("b08a4e")[0]),
    "iron": (ramp("3d3b3e 5f5d60 86848a a9a8ad cfcdd0"), (69, 48, 36), (222, 218, 212)),
    "steel": (ramp("24272e 3a3f49 545b67 717986 98a1ad"), (143, 106, 58), (196, 154, 86)),
    "netherite": (ramp("1a1618 2a2426 3b3335 4e4445 665a59"), (150, 104, 52), (206, 158, 84)),
}
# the boxes of BearArmorLayer: name -> texture corner, (width, height, depth)
BROWN = {"chest": ((0, 0), (17, 15, 10)), "back": ((0, 26), (15, 13, 14)), "head": ((60, 0), (11, 10, 7)), "leg": ((60, 20), (5, 9, 6))}
BLACK = {"whole": ((0, 0), (12, 12, 19)), "head": ((64, 0), (9, 7, 6)), "leg": ((64, 20), (4, 7, 4))}


def faces(corner, size):
    u, v = corner; w, h, d = size
    # face: corner on the sheet, its width and height; on the sides the first column is ... see turn()
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "rear": (u + 2 * d + w, v + d, w, h),
            "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}


def shade(r, light, x, y):
    """A tone of the ramp, with a little unrest so that plates are not flat."""
    n = ((x * 7349 ^ y * 9151) * 2654435761 >> 7) % 100
    return r[max(0, min(len(r) - 1, light + (n < 9) - (n > 91)))]


def paint(sheet, tier, box, corner, size):
    metal, rim, rivet = TIERS[tier]
    w, h, d = size
    plate = tier != "hide"
    for name, (u, v, fw, fh) in faces(corner, size).items():
        for y in range(fh):
            for x in range(fw):
                c = pixel(tier, box, name, x, y, fw, fh, size, metal, rim, rivet, plate)
                if c is not None: sheet.put(u + x, v + y, c)


def pixel(tier, box, face, x, y, w, h, size, metal, rim, rivet, plate):
    heavy = tier in ("steel", "netherite")
    side = face in ("left", "right")
    if box in ("chest", "back", "whole"):
        # along: 0 at the bear's front. The sheet runs back to front on its right side, front to back on its left; on top the front is at the bottom
        along = (w - 1 - x if face == "right" else x) if side else (h - 1 - y if face == "top" else None)
        if face == "bottom":  # two girths
            at = y
            return LEATHER[1 + (at % 5 == 2)] if at % 9 in (3, 4) else None
        if face == "rear":
            if box == "chest": return None
            edge = int(h * (.55 if heavy else .4))
            if y > edge: return None
            return rim if y == edge or x in (0, w - 1) else shade(metal, 2 - y * 2 // h, x, y)
        if face == "front":
            if box == "back": return None
            deep = int(h * (.8 if heavy else .62)) - abs(x - w // 2) // 3
            if y > deep: return None
            if y == deep or y == 0: return rim
            if plate and x == w // 2 and y < deep - 1: return metal[4]
            if plate and y == deep - 2 and x % 4 == 0: return rivet
            return shade(metal, 3 - y * 3 // h, x, y)
        length = size[2]
        lame = 5 if heavy else 7
        if face == "top":
            if along % lame == 0 and plate: return metal[0]
            if along % lame == 1 and plate: return metal[4]
            if not plate and x in (w // 2 - 1, w // 2): return FUR[1 + (along * 5 + x) % 3]
            if plate and x == w // 2: return metal[4]
            return shade(metal, 3, x, y)
        # flanks: long plates that end in points between the legs
        low = int(h * (.86 if heavy else .7 if plate else .74)) - (abs(along % lame - lame // 2) // 2 if plate else (along * 3 % 4 == 0))
        if y > low: return LEATHER[1] if along % 9 in (3, 4) else None
        if not plate:
            if y >= low - 1: return FUR[(along * 3 + y) % 4]
            if y == 3: return LEATHER[0] if along % 2 else LEATHER[4]     # a seam
            if along in (0, length - 1): return LEATHER[1]
            return shade(metal, 3 - y * 2 // h, x, y)
        if y == low: return rim
        if along % lame == 0: return metal[0]
        if along % lame == 1: return metal[4]
        if y == low - 2 and along % lame == lame // 2 + 1: return rivet
        if tier == "netherite" and y == 2: return rim
        return shade(metal, 3 - y * 3 // h, x, y)
    if box == "head":
        front = face == "front"
        if face in ("bottom", "rear"): return None
        if face == "top":
            if plate and x == w // 2: return metal[4]
            if x in (0, w - 1) and y < h - 2: return None   # the ears come out here
            return shade(metal, 3, x, y) if y else rim
        if front:  # open for eyes and snout: the snout's box starts below the middle
            brow = h // 2 - 2
            if y > brow + (abs(x - w // 2) < 2) * 1: return None if not heavy or x not in (0, w - 1) or y > h - 3 else metal[1]
            if y == brow and abs(x - w // 2) >= 2: return rim
            return metal[4] if plate and x == w // 2 else shade(metal, 3 - (y > 1), x, y)
        # cheeks. The bear looks to the front of the sheet's side as above
        along = w - 1 - x if face == "right" else x
        low = h - 2 if heavy else h // 2 if plate else h // 3
        if y > low: return LEATHER[1] if along == w // 2 else None
        if y == low or along == 0 and y > h // 2 - 2: return rim
        if plate and y == low - 2 and along == w // 2: return rivet
        return shade(metal, 3 - y * 2 // h, x, y)
    # forelegs: hide has a cuff, iron a plate in front, the others go around
    if face in ("top", "bottom"): return None
    top, low = 1, h - 4
    if tier == "hide": return FUR[(x * 3 + y) % 4] if y in (low - 1, low) else LEATHER[2 + (y == 1)] if 1 <= y < low - 1 else None
    if tier == "iron" and face != "front": return LEATHER[1] if y in (2, low - 1) else None
    if y < top or y > low + (heavy and face == "front"): return None
    if y in (top, low + (heavy and face == "front")): return rim
    if face == "front" and x == w // 2: return metal[4]
    return shade(metal, 3 - y * 3 // h, x, y)


# the item: a bear's barding from the side, looking left. 1-5 plate, r rim, v rivet, l leather, f fur or strap
ICON = """
................
................
..rr............
.r54r..rrrrr....
r5433rr55444rr..
r4332r554433332r
.r32r4434433332r
..rrr43344332221
...r3432v33v221r
...r3322r332r21r
...r322r.rrr.rr.
...ll.l...l..l..
...l..l...l..l..
...rlll...llll..
................
................"""


def icon(tier):
    metal, rim, rivet = TIERS[tier]
    dark = metal[0]
    s = Sprite()
    s.grid(ICON, {**{str(i + 1): metal[i] for i in range(5)}, "r": dark, "v": rivet, "l": LEATHER[1]})
    if tier == "hide":
        s.dots([(6, 9), (7, 8), (8, 9), (9, 9), (10, 8), (11, 9), (12, 9), (13, 8), (4, 9), (5, 9)], FUR[2]); s.dots([(7, 9), (10, 9), (13, 9)], FUR[3])
    elif tier != "iron":
        s.dots([(6, 9), (7, 8), (9, 9), (12, 9), (4, 9), (14, 8), (2, 3), (3, 4), (1, 6)], rim)
    return s


if __name__ == "__main__":
    out = HERE + "/res/assets/beararmor/textures/"
    for tier in TIERS:
        for name, boxes in (("", BROWN), ("_black", BLACK)):
            sheet = Sprite(128, 64)
            for box, (corner, size) in boxes.items(): paint(sheet, tier, box, corner, size)
            sheet.save(f"{out}entity/bear/{tier}{name}.png")
        icon(tier).save(f"{out}item/{tier}_bear_armor.png")
    print("drawn")
