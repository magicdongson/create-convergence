"""Draws the Storage Link and the Storage Pipe of brassterminal and writes their models and blockstates. Everything is our own art in Ashen's shades
(ASHEN-REFERENCE.md, section 3), brass and green as on the terminals. Usage, from anywhere: python3 tools/pipes_art.py

The Link: a wooden box in an andesite frame. On each of its six sides lies a round of brass with the green eye, and from there a pipe to every
neighbour the network goes to. Towards another link or a flat storage the frame opens and the pipe runs over the edge ("through"), else it ends in the
frame ("port"). Each side is put together from parts, so every one of the 729 states is right without a picture of its own.
The Pipe: arms with a ring at the end and a middle piece whose green line follows the open arms. A side shut with the wrench gets an iron plug.
An arm reaches one pixel into its neighbour: that closes the gap to a chest, and inside a full block or the next pipe's ring nobody sees it."""
import itertools, json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from pixel import Sprite, ramp
ROOT = os.path.join(HERE, "..", "brassterminal", "res", "assets", "brassterminal")
NS = "brassterminal:block/"
B = ramp("3a2c1e 6b5333 97784a b99c63 cdb980")               # brass of the old port, dark to light
G = ramp("17201d 2f5f4c 4f8f72 82b89a")                      # its green eye
LIT = ramp("17201d 3a9c6c 62d89a 9bf0c0")                    # the terminal's green: the eye of a link that has a connection
A = ramp("353b39 494c4a 505351 60635f 707570 828784 9aa49d")  # andesite casing, metal
W = ramp("3b2b23 553a1f 614b2e 70522e 7a5a34")               # its wood, behind a line of shadow
I = ramp("303738 4b4f4f 646464 858281")                      # iron

DIRS = "down up north south west east".split()
AXIS = {"down": (1, -1), "up": (1, 1), "north": (2, -1), "south": (2, 1), "west": (0, -1), "east": (0, 1)}
# what lies left, right, above and below on the picture of each side, as the game turns it
EDGE = {"up": "west east north south", "down": "west east south north", "north": "east west up down", "south": "west east up down",
        "west": "north south up down", "east": "south north up down"}
EDGE = {k: dict(zip(("l", "r", "t", "b"), v.split())) for k, v in EDGE.items()}
ACROSS = [B[4], B[3], G[2], G[1], B[2], B[1]]                 # a pipe from its lit edge to its dark one


def box(face, u0, v0, u1, v1, depth):
    """A flat piece on one side of the block: picture coordinates, depth below the surface (may be negative)."""
    lo, hi = [0, 0, 0], [0, 0, 0]
    ax, s = AXIS[face]
    lo[ax] = hi[ax] = depth if s < 0 else 16 - depth
    for a, b, lowside, highside in ((u0, u1, "l", "r"), (v0, v1, "t", "b")):
        x, sg = AXIS[EDGE[face][highside]]
        lo[x], hi[x] = (a, b) if sg > 0 else (16 - b, 16 - a)
    return lo, hi


def quad(face, u0, v0, u1, v1, depth, tex, uv=None, cull=None, rot=0):
    lo, hi = box(face, u0, v0, u1, v1, depth)
    f = {"uv": uv or [u0, v0, u1, v1], "texture": "#" + tex}
    if rot: f["rotation"] = rot
    if cull: f["cullface"] = cull
    return {"from": lo, "to": hi, "faces": {face: f}}


def solid(lo, hi, faces):
    return {"from": lo, "to": hi, "faces": faces}


def write(path, data):
    p = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8", newline="\n") as f: json.dump(data, f, separators=(",", ":")); f.write("\n")


def model(name, tex, elements):
    write(f"models/block/{name}.json", {"parent": "minecraft:block/block", "textures": {k: NS + v for k, v in tex.items()}, "elements": elements})
    return {"model": NS + name}


# ---------------------------------------------------------------- pictures
def frame():
    """The frame: two pixels, lit from the upper left. The inside is the planks, two pixels deeper."""
    s = Sprite()
    for y in range(16):
        for x in range(16):
            e = min(x, y, 15 - x, 15 - y)
            if e > 1:
                board = (y - 2) // 4
                c = W[(3, 2, 3)[board]] if (y - 2) % 4 else W[4]
                if (y - 2) % 4 == 3: c = W[0]
                elif (x * 5 + board * 7) % 11 == 0 or (x + board * 3) % 9 == 4 and (y - 2) % 4 == 2: c = W[1]
                if x == 2 or y == 2: c = W[0]                 # the frame's shadow
            else:
                light = x + y < 15
                c = (A[5] if light else A[2]) if e == 0 else (A[4] if light else A[1])
                if e == 0 and (x * 3 + y) % 7 == 0: c = A[6] if light else A[3]
            s.put(x, y, c)
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15)): s.put(x, y, A[0])
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)): s.put(x, y, A[6])   # rivets
    return s


def runs():
    """Upper left 16x16: a pipe from left to right (rows 5 to 10). Beside it the same from top to bottom. Below: the two rounds with their eyes."""
    s = Sprite(32, 32)
    for i in range(16):
        for k in range(6):
            c = ACROSS[k]
            if i in (0, 15): c = (B[4], B[4], B[3], B[3], B[2], B[1])[k]       # the ring where two boxes meet
            s.put(i, 5 + k, c); s.put(16 + 5 + k, i, c)
    for n, eye in enumerate((G, LIT)):
        for y in range(8):
            for x in range(8):
                e = min(x, y, 7 - x, 7 - y)
                c = B[0]
                if e == 0: c = B[0] if (x in (0, 7) and y in (0, 7)) else (B[4] if x + y < 7 else B[1])
                elif e == 1: c = B[3] if x + y < 7 else B[2]
                elif e == 3: c = {(3, 3): eye[2], (4, 3): eye[1], (3, 4): eye[1], (4, 4): eye[3]}[x, y]
                elif (x in (2, 5)) != (y in (2, 5)): c = eye[0]
                s.put(n * 8 + x, 16 + y, c)
    for i in range(16):                                        # the round's and the pipe's flanks, two pixels high
        for k in range(2): s.put(i, 24 + k, B[1 - k])
    return s


def pipe_sheet():
    """32x32. Upper left: sixteen middle pieces of 6x6, one for each set of open edges (l=1 r=2 t=4 b=8). Then the arms, the ring, the plug."""
    s = Sprite(32, 32)
    for m in range(16):
        ox, oy = m % 4 * 6, m // 4 * 6
        l, r, t, b = (m >> i & 1 for i in range(4))
        for y in range(6):
            for x in range(6):
                c = B[2] if x + y > 5 else B[3]
                if y == 0 and not t or x == 0 and not l: c = B[4]
                if y == 5 and not b or x == 5 and not r: c = B[1]
                # an arm brings its own edges along, up to where the middle begins
                if (x == 0 and l or x == 5 and r) and y in (0, 5): c = ACROSS[y]
                if (y == 0 and t or y == 5 and b) and x in (0, 5): c = ACROSS[x]
                # beside the green line the pipe is as light and as dark as in an arm
                if y in (1, 4) and (x < 2 and l or x > 3 and r or x in (2, 3) and l and r): c = ACROSS[y]
                if x in (1, 4) and (y < 2 and t or y > 3 and b or y in (2, 3) and t and b): c = ACROSS[x]
                mid = x in (2, 3) and y in (2, 3)
                if mid or x < 2 and l and y in (2, 3) or x > 3 and r and y in (2, 3): c = G[2] if y == 2 else G[1]
                if y < 2 and t and x in (2, 3) or y > 3 and b and x in (2, 3): c = G[2] if x == 2 else G[1]
                if mid and not (m in (3, 12)): c = {(2, 2): G[2], (3, 2): G[1], (2, 3): G[1], (3, 3): G[3]}[x, y]
                if mid and m == 12: c = G[2] if x == 2 else G[1]
                s.put(ox + x, oy + y, c)
    for i in range(5):
        for k in range(6):
            s.put(24 + i, k, ACROSS[k])                          # arm, left to right: 5x6 at 24,0
            s.put(24 + k, 6 + i, ACROSS[k])                      # arm, top to bottom: 6x5 at 24,6
    for k in range(8):                                         # the ring's rim: 1x8 at 31,0 and 8x1 at 24,11
        c = (B[3], B[4], B[4], B[3], B[2], B[2], B[1], B[0])[k]
        s.put(31, k, c); s.put(24 + k, 11, c)
    for y in range(8):                                         # the ring from the front: 8x8 at 24,12
        for x in range(8):
            e = min(x, y, 7 - x, 7 - y)
            c = (B[4] if x + y < 7 else B[1]) if e == 0 else B[2] if e == 1 else B[1]
            if e == 0 and x in (0, 7) and y in (0, 7): c = B[0]
            s.put(24 + x, 12 + y, c)
    for y in range(4):                                         # the plug: 4x4 at 24,20, its rim 4x1 at 24,24
        for x in range(4): s.put(24 + x, 20 + y, I[3] if x + y < 2 else I[1] if x + y > 4 else I[2])
    for x in range(4): s.put(24 + x, 24, I[1])
    return s


# ---------------------------------------------------------------- the link
LINK = {"particle": "storage_link", "box": "storage_link", "run": "storage_link_pipe"}
half = lambda *v: [x / 2 for x in v]                             # pixels of a 32x32 sheet -> uv


def run_uv(flat, u0, v0, u1, v1): return half(u0, v0, u1, v1) if flat else half(16 + u0, v0, 16 + u1, v1)


def flank(face, u0, v0, u1, v1, toward, high=0, cull=None):
    """The side of something raised two pixels on this face: the strip between surface and planks at one edge, looking 'toward' (l r t b)."""
    d = EDGE[face][toward]
    e = {"l": (u0, v0, u0, v1), "r": (u1, v0, u1, v1), "t": (u0, v0, u1, v0), "b": (u0, v1, u1, v1)}[toward]
    lo, hi = box(face, *e, 0); lo2, hi2 = box(face, *e, 2)
    lo = [min(a, b) for a, b in zip(lo, lo2)]; hi = [max(a, b) for a, b in zip(hi, hi2)]
    return lo, hi, d


def link():
    side = lambda f: f"{f}"
    parts = []
    def part(m, when=None): parts.append({**({"when": when} if when else {}), "apply": m})
    item = []
    for f in DIRS:
        base = [quad(f, 2, 2, 14, 14, 2, "box", cull=f)]
        # the inner flanks of the frame look at the middle
        for t, (e, uv) in {"r": ((2, 2, 2, 14), [1, 2, 2, 14]), "l": ((14, 2, 14, 14), [14, 2, 15, 14]), "b": ((2, 2, 14, 2), [2, 1, 14, 2]), "t": ((2, 14, 14, 14), [2, 14, 14, 15])}.items():
            lo, hi = (box(f, *e, 0), box(f, *e, 2))
            a = [min(p, q) for p, q in zip(lo[0], hi[0])]; b = [max(p, q) for p, q in zip(lo[1], hi[1])]
            base.append(solid(a, b, {EDGE[f][t]: {"uv": uv, "texture": "#box", "cullface": f}}))
        # the round
        rim = []
        for t in "lrtb":
            a, b, d = flank(f, 4, 4, 12, 12, t)
            rim.append(solid(a, b, {d: {"uv": half(4, 24, 12, 26), "texture": "#run", "cullface": f}}))
        eye = lambda lit: [quad(f, 4, 4, 12, 12, 0, "run", half(8 * lit, 16, 8 * lit + 8, 24), f)] + rim
        closed = {t: quad(f, *{"l": (0, 2, 2, 14), "r": (14, 2, 16, 14), "t": (0, 0, 16, 2), "b": (0, 14, 16, 16)}[t], 0, "box", cull=f) for t in "lrtb"}
        part(model(f"storage_link/{f}", LINK, base))
        part(model(f"storage_link/{f}_eye", LINK, eye(0)), {x: "none" for x in DIRS})
        part(model(f"storage_link/{f}_eye_lit", LINK, eye(1)), {"OR": [{x: "port|through"} for x in DIRS]})
        item += base + eye(0) + list(closed.values())
        for t in "lrtb":
            d, flat = EDGE[f][t], t in "lr"
            lo, hi = {"l": (0, 5), "r": (11, 16), "t": (0, 5), "b": (11, 16)}[t]
            inner = {"l": (2, 4), "r": (12, 14), "t": (2, 4), "b": (12, 14)}[t]
            outer = {"l": (0, 2), "r": (14, 16), "t": (0, 2), "b": (14, 16)}[t]
            at = lambda r: (r[0], 5, r[1], 11) if flat else (5, r[0], 11, r[1])
            arm = [quad(f, *at(inner), 0, "run", run_uv(flat, *at(inner)), f)]
            for s in ("tb" if flat else "lr"):
                a, b, w = flank(f, *at(inner), s)
                arm.append(solid(a, b, {w: {"uv": half(0, 24, 2, 26), "texture": "#run", "cullface": f}}))
            part(model(f"storage_link/{f}_{d}", LINK, arm), {d: "port|through"})
            part(model(f"storage_link/{f}_{d}_frame", LINK, [closed[t]]), {d: "none|port"})
            rest = [(0, 2, 2, 5), (0, 11, 2, 14)] if t == "l" else [(14, 2, 16, 5), (14, 11, 16, 14)] if t == "r" else [(0, 0, 5, 2), (11, 0, 16, 2)] if t == "t" else [(0, 14, 5, 16), (11, 14, 16, 16)]
            part(model(f"storage_link/{f}_{d}_through", LINK, [quad(f, *r, 0, "box", cull=f) for r in rest] + [quad(f, *at(outer), 0, "run", run_uv(flat, *at(outer)), f)]), {d: "through"})
    model("storage_link", LINK, item)
    write("blockstates/storage_link.json", {"multipart": parts})


# ---------------------------------------------------------------- the pipe
PIPE = {"particle": "storage_pipe", "p": "storage_pipe"}


def middle(f, m): return quad(f, 5, 5, 11, 11, 5, "p", half(m % 4 * 6, m // 4 * 6, m % 4 * 6 + 6, m // 4 * 6 + 6))


def arm(d, cull=True):
    """From the middle piece to the edge, with the ring, and one pixel over the edge."""
    ax, s = AXIS[d]
    def span(a, b, lo, hi):                                    # a..b along the axis counted from the middle outwards, lo..hi across
        x, y = [lo] * 3, [hi] * 3
        x[ax], y[ax] = (8 + a, 8 + b) if s > 0 else (8 - b, 8 - a)
        return x, y
    long, over, ring = {}, {}, {}
    for f in DIRS:
        if AXIS[f][0] == ax: continue
        t = next(k for k, v in EDGE[f].items() if v == d)
        flat = t in "lr"
        long[f] = {"uv": half(24, 0, 28, 6) if flat else half(24, 6, 30, 10), "texture": "#p"}
        over[f] = {"uv": half(24, 0, 25, 6) if flat else half(24, 6, 30, 7), "texture": "#p"}
        ring[f] = {"uv": half(31, 0, 32, 8) if flat else half(24, 11, 32, 12), "texture": "#p"}
    front = {"uv": half(24, 12, 32, 20), "texture": "#p"}
    return [solid(*span(3, 7, 5, 11), long), solid(*span(8, 9, 5, 11), over),
            solid(*span(7, 8, 4, 12), {**ring, d: {**front, **({"cullface": d} if cull else {})}, DIRS[DIRS.index(d) ^ 1]: front})]


def plug(d):
    ax, s = AXIS[d]
    lo, hi = [6] * 3, [10] * 3
    lo[ax], hi[ax] = (11, 12) if s > 0 else (4, 5)
    faces = {f: {"uv": half(24, 24, 28, 25), "texture": "#p"} for f in DIRS if AXIS[f][0] != ax}
    return [solid(lo, hi, {**faces, d: {"uv": half(24, 20, 28, 24), "texture": "#p"}})]


def pipe():
    parts = []
    for f in DIRS:
        for m in range(16):
            when = {f: "none|closed"}
            for i, t in enumerate("lrtb"): when[EDGE[f][t]] = "open" if m >> i & 1 else "none|closed"
            parts.append({"when": when, "apply": model(f"storage_pipe/{f}_{m}", PIPE, [middle(f, m)])})
        parts.append({"when": {f: "open"}, "apply": model(f"storage_pipe/{f}_arm", PIPE, arm(f))})
        parts.append({"when": {f: "closed"}, "apply": model(f"storage_pipe/{f}_plug", PIPE, plug(f))})
    write("blockstates/storage_pipe.json", {"multipart": parts})
    ends = {"west", "east"}
    model("storage_pipe", PIPE, [e for d in sorted(ends) for e in arm(d, False) if e["from"][0] >= 0 and e["to"][0] <= 16]
          + [middle(f, sum(1 << i for i, t in enumerate("lrtb") if EDGE[f][t] in ends)) for f in DIRS if f not in ends])
    write("models/item/storage_pipe.json", {"parent": NS + "storage_pipe", "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [.8, .8, .8]}}})


if __name__ == "__main__":
    for d in ("storage_link", "storage_pipe"): shutil.rmtree(os.path.join(ROOT, "models", "block", d), ignore_errors=True)
    tex = os.path.join(ROOT, "textures", "block")
    frame().save(tex + "/storage_link.png"); runs().save(tex + "/storage_link_pipe.png"); pipe_sheet().save(tex + "/storage_pipe.png")
    old = tex + "/storage_link_port.png"
    if os.path.exists(old): os.remove(old)
    link(); pipe()
    n = sum(len(f) for _, _, f in os.walk(os.path.join(ROOT, "models", "block")))
    print("block models:", n)
