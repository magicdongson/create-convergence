"""Models for the chopping board. One rule for all: the food keeps its size, every cut parts it once more, the last cut shows what you get.
block()  a block that is cut into slabs
cake()   a pie, cake or loaf: the mod's own block model, cut into halves and quarters like Kaleidoscope's own pies
flat()   everything else: the item's picture lies on the board and is cut into strips"""


def _box(a, b, side, end, cut=None):
    """One cuboid. Textures keep the size of their pixels; `cut` faces (east and west) show the inside."""
    (x0, y0, z0), (x1, y1, z1) = a, b
    top = [x0, z0, x1, z1]
    ns, ew = [x0, 16 - y1, x1, 16 - y0], [z0, 16 - y1, z1, 16 - y0]
    return {"from": list(a), "to": list(b), "faces": {
        "up": {"uv": top, "texture": end}, "down": {"uv": top, "texture": end}, "north": {"uv": ns, "texture": side}, "south": {"uv": ns, "texture": side},
        "east": {"uv": ew, "texture": cut or side}, "west": {"uv": ew, "texture": cut or side}}}


def block(cuts, side, end, result, inside=None, height=10):
    """The models 0..cuts. The last one shows the result, a few pieces of it."""
    out, tex = [], {"side": side, "end": end, "in": inside or side, "particle": side}
    for i in range(cuts):
        n, gap = i + 1, 0.75
        width, h = (10 - gap * i) / n, max(height - i * 1.5, height * 0.5)
        parts = []
        for k in range(n):
            x = 3 + k * (width + gap)
            e = _box((round(x, 3), 0, 3), (round(x + width, 3), round(h, 3), 13), "#side", "#end")
            if k > 0: e["faces"]["west"]["texture"] = "#in"
            if k < n - 1: e["faces"]["east"]["texture"] = "#in"
            parts.append(e)
        out.append({"textures": tex, "elements": parts})
    out.append(flat_pieces(result))
    return out


def _lying(x0, z0, w, d, u0, u1, y=0.1):
    """A picture lying flat, as thick as an item in the hand. Thin sheets instead of a box: a box would have see-through edges."""
    top, out = {"uv": [u0, 0, u1, 16], "texture": "#0"}, []
    for i in range(4):
        h = round(y + i * 0.2, 3)
        f = {"up": top} if i else {"up": top, "down": {"uv": [u0, 16, u1, 0], "texture": "#0"}}
        out.append({"from": [round(x0, 3), h, z0], "to": [round(x0 + w, 3), h, z0 + d], "faces": f})
    return out


def flat_pieces(result, n=3):
    """What the last cut leaves: up to three of the result."""
    spots = {1: [(4, 0.1, 4, 8)], 2: [(2, 0.1, 3, 7), (7, 0.9, 6, 7)]}.get(n, [(2.5, 0.1, 2.5, 7), (6.5, 0.9, 5, 7), (3.5, 1.7, 6.5, 7)])
    return {"textures": {"0": result, "particle": result}, "elements": [e for x, y, z, s in spots for e in _lying(x, z, s, s, 0, 16, y)]}


def flat(cuts, picture, result, n=3):
    """The models 0..cuts of something that has only a picture."""
    out, size, gap = [], 11, 0.8
    for i in range(cuts):
        k, parts = i + 1, []
        left = 8 - (size + gap * i) / 2
        for j in range(k):
            parts += _lying(left + j * (size / k + gap), 2.5, size / k, size, round(16 * j / k, 3), round(16 * (j + 1) / k, 3))
        out.append({"textures": {"0": picture, "particle": picture}, "elements": parts})
    return out + [flat_pieces(result, n)]


# where a face starts and in which direction its picture runs: (axis across, reversed), (axis down, reversed)
FACE = {"up": ((0, 0), (2, 0)), "down": ((0, 0), (2, 1)), "south": ((0, 0), (1, 1)), "north": ((0, 1), (1, 1)), "west": ((2, 0), (1, 1)), "east": ((2, 1), (1, 1))}


def _part(e, lo, hi, inner):
    """The piece of an element between lo and hi (x and z), its pictures cut to match; None if nothing is left."""
    a, b = e["from"], e["to"]
    na, nb = [max(a[0], lo[0]), a[1], max(a[2], lo[1])], [min(b[0], hi[0]), b[1], min(b[2], hi[1])]
    if nb[0] - na[0] < .01 or nb[2] - na[2] < .01: return None
    faces = {}
    for d, f in e["faces"].items():
        uv = f.get("uv") or ([a[0], a[2], b[0], b[2]] if d in ("up", "down") else [a[2], 16 - b[1], b[2], 16 - a[1]] if d in ("east", "west") else [a[0], 16 - b[1], b[0], 16 - a[1]])
        r = []
        for ax, back in FACE[d]:
            n = b[ax] - a[ax] or 1
            p, q = (na[ax] - a[ax]) / n, (nb[ax] - a[ax]) / n
            r.append((1 - q, 1 - p) if back else (p, q))
        (s0, s1), (t0, t1) = r
        for _ in range(f.get("rotation", 0) // 90): (s0, s1), (t0, t1) = (t0, t1), (1 - s1, 1 - s0)
        u = lambda v: round(uv[0] + v * (uv[2] - uv[0]), 3)
        w = lambda v: round(uv[1] + v * (uv[3] - uv[1]), 3)
        faces[d] = {**{k: v for k, v in f.items() if k != "cullface"}, "uv": [u(s0), w(t0), u(s1), w(t1)]}
    for d, ax, cut in (("west", 0, na[0] > a[0]), ("east", 0, nb[0] < b[0]), ("north", 2, na[2] > a[2]), ("south", 2, nb[2] < b[2])):
        if not cut: continue
        if inner:
            o = 2 - ax
            faces[d] = {"uv": [round(v, 3) for v in (na[o], 16 - min(16, b[1]), nb[o], 16 - max(0, a[1]))], "texture": inner}
        elif d in e["faces"]: faces[d] = dict(e["faces"][d])
    return {"from": na, "to": nb, "faces": faces}


def cake(model, steps, inner=None, scale=0.8, gap=0.7):
    """steps = ((pieces along x, along z), ...), one for every stage; model = the whole block, parents resolved."""
    out, whole = [], [e for e in model["elements"] if e.get("faces")]
    low = min(min(e["from"][1], e["to"][1]) for e in whole)
    x0, x1 = min(e["from"][0] for e in whole if not (e.get("rotation") or {}).get("angle")), max(e["to"][0] for e in whole if not (e.get("rotation") or {}).get("angle"))
    z0, z1 = min(e["from"][2] for e in whole if not (e.get("rotation") or {}).get("angle")), max(e["to"][2] for e in whole if not (e.get("rotation") or {}).get("angle"))
    for nx, nz in steps:
        parts = []
        for i in range(nx):
            for j in range(nz):
                lo = [x0 + (x1 - x0) * i / nx, z0 + (z1 - z0) * j / nz]
                hi = [x0 + (x1 - x0) * (i + 1) / nx, z0 + (z1 - z0) * (j + 1) / nz]
                move = [(i - (nx - 1) / 2) * gap, (j - (nz - 1) / 2) * gap]
                put = lambda p: [round((p[0] - 8) * scale + 8 + move[0], 3), round((p[1] - low) * scale, 3), round((p[2] - 8) * scale + 8 + move[1], 3)]
                for e in whole:
                    r = e.get("rotation") or {}
                    if r.get("angle"):              # a turned piece of decoration goes with the part it stands on
                        c = [(e["from"][k] + e["to"][k]) / 2 for k in (0, 2)]
                        if abs(e["to"][0] - e["from"][0]) > (x1 - x0) * .6 or not (lo[0] <= c[0] < hi[0] and lo[1] <= c[1] < hi[1]): continue
                        parts.append({"from": put(e["from"]), "to": put(e["to"]), "rotation": {**r, "origin": put(r["origin"])}, "faces": {k: {a: b for a, b in f.items() if a != "cullface"} for k, f in e["faces"].items()}})
                        continue
                    if e["to"][0] < e["from"][0] or e["to"][2] < e["from"][2]: continue
                    p = _part(e, lo, hi, inner)
                    if p: parts.append({**p, "from": put(p["from"]), "to": put(p["to"])})
        out.append({"textures": model["textures"], "elements": parts, **({"render_type": model["render_type"]} if "render_type" in model else {})})
    return out


def write(g, name, models):
    for i, m in enumerate(models):
        g.file(f"assets/convergence/models/chopping_board/{name}/{i}.json", m)
