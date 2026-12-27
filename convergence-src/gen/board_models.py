"""Models for the chopping board whose input is a block: a real block that is cut into slabs, one more with every cut.
Everything else lies on the board as a flat picture (97b, 97c)."""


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
    pieces = []
    for x, y, z in ((2.5, 0, 3), (6.5, 0.5, 5.5), (4, 1, 6.5)):
        f, e = {"uv": [0, 0, 16, 16], "texture": "#0"}, {"uv": [0, 0, 16, 1], "texture": "#0"}
        pieces.append({"from": [x, y, z], "to": [x + 7, y + 0.5, z + 7], "faces": {"up": f, "down": f, "north": e, "south": e, "east": e, "west": e}})
    out.append({"textures": {"0": result, "particle": result}, "elements": pieces})
    return out


def write(g, name, models):
    for i, m in enumerate(models):
        g.file(f"assets/convergence/models/chopping_board/{name}/{i}.json", m)
