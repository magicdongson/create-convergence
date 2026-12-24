"""Builds the "Convergence Fixes" resource pack: hand-made pixel-art overrides for textures and models that look wrong.

It sits above the Ashen bundle in options.txt, so whatever it ships wins. Re-run after rebuilding the bundle (palettes
come from the textures that win in game: the Ashen bundle first, then the mod jars, then vanilla):
    python3 -I convergence-src/tools/fix_art.py [--sheet DIR]
--sheet writes before/after contact sheets (PNG) to DIR.

What it fixes:
  * Thaumaturge crystals (all 7 aspects): the soft radial-gradient texture on a bulging 8-shard mesh looked like
    smooth, high-res blobs. The mesh (models/mesh/crystal.ttmesh, read by the mod's own crystal model loader, which
    still orients shards toward every supporting face) is rewritten as amethyst-style crossed planes, and crystal.png
    becomes a sheet of small grey pixel-art shards, one per mesh shard, drawn at vanilla texel size. The mod's block
    tint keeps each aspect's colour.
  * Thaumaturge obsidian: Obsidian Tile (also the ends of Obsidian Totems), the totem faces, and the obelisk/capstone
    cap (entity/obelisk_cap.png, drawn by the Eldritch Capstone and the obelisk's caps). Ashen's hue shift left noisy
    blue and purple speckle, and the tile read as plain obsidian. Redrawn in the palette of the obsidian that wins in
    game, with tile seams, totem frames and carvings, and a cap trim.
  * Thaumaturge Eldritch Obelisk: the sides were a frame around a starfield drawn by the mod's own shader, which shader
    packs break. The sides (obelisk_side.png / _2 for the Outer Lands) are now opaque, 16x48 so a texel is square, with a
    painted starry inlay and faint runes. The shaderfixes mod stops the obelisk from drawing the starfield.
  * Thaumaturge Eldritch Altar: its cap (entity/obelisk_cap_altar.png and its mesh) was plain purple speckle beside the
    redrawn obelisk. Now it has the same stone, inlay and trim band, and a plate of its own on top.
  * Archie's Dinosaurs Amber Ore: drawn as red on purple stone, which Ashen turned pink. Now amber (orange to yellow)
    in the stone that wins in game. Only the amber is ours, so only that is stored (tools/packs/art/amber_ore.png);
    tools/build_packs.py paints it on the player's own stone, inside the Ashen bundle. If it changed, remake the patch:
    python tools/make_pack_patch.py "Ashen Bundle"
"""
import io, json, math, os, sys, zipfile
import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import pack_paths  # noqa: E402

INST = pack_paths.INST
MODS = pack_paths.MODS
PACKS = os.path.join(INST, "minecraft", "resourcepacks")
BUNDLE = os.path.join(PACKS, "Ashen Bundle (dino magic).zip")
OUT = os.path.join(PACKS, "Convergence Fixes")
ART = os.path.join(INST, "tools", "packs", "art")
THAUM = "thaumaturge-1.21.1-NeoForge-1.1.1.jar"
ECAD = "ec_ad-neoforge-1.21.1-1.0.10.jar"

_zips = {}


def _zip(path):
    if path not in _zips:
        _zips[path] = zipfile.ZipFile(path)
    return _zips[path]


def _mod(name):
    path = os.path.join(MODS, name)
    if not os.path.exists(path):
        raise SystemExit(f"mod jar not found: {path}")
    return path


def read(entry, sources):
    for src in sources:
        z = _zip(src)
        if entry in z.namelist():
            return z.read(entry)
    raise SystemExit(f"{entry} not found in {[os.path.basename(s) for s in sources]}")


def winning(entry, jar=None):
    """The texture the game shows: Ashen bundle, then the owning mod jar, then vanilla."""
    srcs = [BUNDLE] + ([_mod(jar)] if jar else []) + [pack_paths.need_vanilla()]
    return Image.open(io.BytesIO(read(entry, srcs))).convert("RGBA")


def original(entry, jar):
    return Image.open(io.BytesIO(read(entry, [_mod(jar)]))).convert("RGBA")


def hexc(s):
    return np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)] + [255], np.uint8)


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def scale(c, f):
    return np.array([min(255, round(c[0] * f)), min(255, round(c[1] * f)), min(255, round(c[2] * f)), 255], np.uint8)


def palette_of(im, n=None):
    """Distinct opaque colours of a texture, darkest first."""
    a = np.asarray(im.convert("RGBA")).reshape(-1, 4)
    cols = {tuple(c) for c in a if c[3] > 128}
    cols = sorted(cols, key=luma)
    if n and len(cols) > n:  # pick n evenly spaced by luma rank
        cols = [cols[round(i * (len(cols) - 1) / (n - 1))] for i in range(n)]
    return [np.array(c, np.uint8) for c in cols]


def index_map(im, pal):
    """Each pixel's index in pal by nearest luma."""
    a = np.asarray(im.convert("RGBA")).astype(float)
    lum = 0.299 * a[..., 0] + 0.587 * a[..., 1] + 0.114 * a[..., 2]
    pl = np.array([luma(c) for c in pal])
    return np.abs(lum[..., None] - pl[None, None, :]).argmin(-1)


def img(arr):
    return Image.fromarray(np.ascontiguousarray(arr, np.uint8), "RGBA")


# ---------------------------------------------------------------- palettes
def obsidian_palette():
    obs = winning("assets/minecraft/textures/block/obsidian.png")
    base = palette_of(obs, 5)
    while len(base) < 4:
        base.append(scale(base[-1], 1.25))
    p = {
        "deep": scale(base[0], 0.55),
        "o0": base[0], "o1": base[1], "o2": base[-2], "o3": base[-1],
        "hi": scale(base[-1], 1.45),
        # faint purple for runes and the starry inlay (vanilla obsidian's own purple, kept dark)
        "rune_dim": hexc("2a2248"), "rune": hexc("3e3170"), "star": hexc("7c6fc4"), "star_hi": hexc("b8b0ee"),
    }
    return obs, p


# ---------------------------------------------------------------- obsidian family
def obsidian_tile(obs, p):
    """Obsidian cut into a 2x2 grid of 8 px tiles: lit top/left bevel, dark seam bottom/right."""
    pal = [p["o0"], p["o1"], p["o2"], p["o3"]]
    idx = index_map(obs, palette_of(obs, 4))
    out = np.zeros((16, 16, 4), np.uint8)
    for n, (ty, tx) in enumerate(((0, 0), (0, 8), (8, 0), (8, 8))):
        # each tile is a different quadrant of obsidian, turned, so the four do not repeat
        qy, qx = ((8, 8), (0, 8), (8, 0), (0, 0))[n]
        win = np.rot90(idx[qy:qy + 8, qx:qx + 8], n)
        for y in range(8):
            for x in range(8):
                out[ty + y, tx + x] = pal[min(win[y, x], 2)]  # calmer face: drop the brightest streak level
        for k in range(8):
            out[ty, tx + k] = p["hi"]
            out[ty + k, tx] = p["o3"]
            out[ty + 7, tx + k] = p["deep"]
            out[ty + k, tx + 7] = p["deep"]
        out[ty + 7, tx] = p["o1"]
        out[ty, tx + 7] = p["o1"]
    return img(out)


GLYPHS = {
    1: ["..........", "...####...", "..#....#..", ".#..##..#.", "#..#**#..#",
        "#..#**#..#", ".#..##..#.", "..#....#..", "...####...", ".........."],
    2: [".########.", "#........#", "#.##..##.#", "#.#*..*#.#", "#........#",
        "#...##...#", "#........#", "#.######.#", "#........#", ".########."],
    3: ["..######..", ".#......#.", "#..####..#", "#.#....#.#", "#.#.**.#.#",
        "#.#.#..#.#", "#.#..##..#", "#..#.....#", ".#..####..", "..#......."],
    4: ["#...##...#", "#...##...#", "#.#.##.#.#", "#.#.**.#.#", ".##.##.##.",
        "..######..", "....##....", "....##....", "...####...", "..######.."],
}


def stone_field(obs, p, seed):
    pal = [p["o0"], p["o1"], p["o2"]]
    idx = index_map(obs, palette_of(obs, 4))
    rng = np.random.default_rng(seed)
    ox, oy = rng.integers(0, 16, 2)
    out = np.zeros((16, 16, 4), np.uint8)
    for y in range(16):
        for x in range(16):
            out[y, x] = pal[min(idx[(y + oy) % 16, (x + ox) % 16], 2)]
    return out


def totem_face(obs, p, top, bottom, glyph=None, seed=0):
    """Totem side: dressed obsidian with a frame. top/bottom say whether that edge is closed (end of the stack)."""
    out = stone_field(obs, p, seed)
    for y in range(16):
        out[y, 0] = p["o3"]
        out[y, 1] = p["o1"]
        out[y, 14] = p["o0"]
        out[y, 15] = p["deep"]
    if top:
        out[0, :] = p["o3"]
        out[1, 1:15] = p["o1"]
        out[0, 15] = p["o1"]
    if bottom:
        out[15, :] = p["deep"]
        out[14, 1:15] = p["o0"]
        out[15, 0] = p["o1"]
    if glyph:
        g = GLYPHS[glyph]
        gy = 3 if top else 2
        for y, row in enumerate(g):
            for x, ch in enumerate(row):
                if ch == "#":
                    out[gy + y, 3 + x] = p["deep"]
                    # lit lower lip of the carving
                    if gy + y + 1 < 15 and (y + 1 >= len(g) or g[y + 1][x] == "."):
                        out[gy + y + 1, 3 + x] = p["o2"]
                elif ch == "*":
                    out[gy + y, 3 + x] = p["rune"]
    return img(out)


def obelisk_cap(obs, p, orig):
    """32x32 cap texture (obelisk caps and the Eldritch Capstone). Regions, as the cap mesh uses them:
    TL 8x8 flat top, TR 16x16 sloped face (rows 0-7 upper slope, 8-15 lower slope), BL 16x16 underside,
    BR unused (the mesh's knob maps there and stays transparent, as in the original)."""
    out = np.array(orig)  # keeps the original's alpha in BR
    # underside: one obsidian tile
    out[16:32, 0:16] = np.asarray(obsidian_tile(obs, p))
    # flat top: polished plate with a small purple gem
    top = np.zeros((8, 8, 4), np.uint8)
    top[:, :] = p["o2"]
    top[0, :] = p["hi"]; top[:, 0] = p["o3"]
    top[7, :] = p["deep"]; top[:, 7] = p["o0"]
    top[3:5, 3:5] = p["rune"]; top[3, 3] = p["star"]
    out[0:8, 0:8] = top
    # sloped face: upper slope plain stone with a centre inlay, lower slope a trim band
    face = stone_field(obs, p, 7)
    face[0, :] = p["o3"]
    face[1:7, 7:9] = p["rune_dim"]
    face[2, 7] = p["rune"]; face[5, 8] = p["rune"]
    face[7, :] = p["deep"]
    face[8, :] = p["hi"]
    face[9, :] = p["o3"]
    face[10:14, :] = p["o1"]
    for x in range(1, 16, 4):
        face[11:13, x:x + 2] = p["rune"]
        face[11, x] = p["star"]
    face[14, :] = p["o0"]
    face[15, :] = p["deep"]
    out[0:16, 16:32] = face
    return img(out)


def altar_cap(obs, p):
    """32x32 texture for the Eldritch Altar, the low obelisk stump: the lower half is used (v counts from the bottom): left the sloped face, right the
    plate on top. In the jar one 16x16 noise served both; altar_mesh() gives the plate its own pixels."""
    out = np.zeros((32, 32, 4), np.uint8)
    out[:, :] = p["o1"]
    # the face, drawn upright: a rim, plain stone with the obelisk's tall inlay, the cap's trim band at the foot
    face = stone_field(obs, p, 11)
    face[0, :] = p["hi"]; face[1, :] = p["o3"]
    face[2, :] = p["deep"]
    face[3:10, 6:10] = p["deep"]
    face[3:10, 5] = p["o0"]; face[3:10, 10] = p["o3"]
    for y, x, c in ((4, 7, "rune"), (5, 8, "star"), (7, 7, "rune"), (8, 8, "rune"), (6, 6, "rune_dim"), (9, 7, "star")): face[y, x] = p[c]
    for x in (2, 13):
        face[4:9, x] = p["rune_dim"]; face[5, x] = p["rune"]
    face[10, :] = p["deep"]
    face[11, :] = p["hi"]
    face[12:15, :] = p["o1"]
    for x in range(1, 16, 4):
        face[12:14, x:x + 2] = p["rune"]
        face[12, x] = p["star"]
    face[15, :] = p["deep"]
    out[16:32, 0:16] = face
    # the plate: a polished slab with a ring of runes around the socket
    top = np.zeros((16, 16, 4), np.uint8)
    top[:, :] = p["o2"]
    top[0, :] = p["hi"]; top[:, 0] = p["o3"]; top[15, :] = p["deep"]; top[:, 15] = p["o0"]
    top[2:14, 2:14] = p["o0"]; top[3:13, 3:13] = p["o1"]
    for k in range(5, 11):
        for y, x in ((4, k), (11, k), (k, 4), (k, 11)): top[y, x] = p["rune"] if k % 2 else p["rune_dim"]
    top[6:10, 6:10] = p["deep"]; top[7:9, 7:9] = p["rune"]; top[7, 7] = p["star"]
    out[16:32, 16:32] = top
    return img(out)


def altar_mesh(mesh):
    """The altar's mesh with its top and underside moved to the right half of the bigger texture."""
    for part in mesh["parts"]:
        for quad in part["quads"]:
            flat = abs(quad[7]) > .99
            for i in range(3, len(quad), 8):
                # the flat faces used the first 8 of 16 pixels
                quad[i], quad[i + 1] = (.5 + quad[i], quad[i + 1]) if flat else (quad[i] / 2, quad[i + 1] / 2)
    return mesh


def obelisk_side(stone, p, seed):
    """16x48 side of the 3-block obelisk (texel square). stone: a 16x16 RGBA tile for the frame.
    Drawn upright; the renderer maps v=0 to the bottom of the column, so the result is flipped."""
    rng = np.random.default_rng(seed)
    out = np.zeros((48, 16, 4), np.uint8)
    for b in range(3):
        t = np.asarray(stone)
        if b == 1:
            t = t[:, ::-1]
        if b == 2:
            t = t[::-1]
        out[b * 16:(b + 1) * 16] = t
    # bevelled edges
    out[:, 0] = p["o3"]; out[:, 1] = p["o2"]; out[:, 14] = p["o0"]; out[:, 15] = p["deep"]
    for r0, r1, r2 in ((0, 1, 2), (47, 46, 45)):
        out[r0, :] = p["o3"] if r0 == 0 else p["deep"]
        out[r1, 1:15] = p["o1"]
        out[r2, 1:15] = p["deep"] if r0 == 0 else p["o3"]
        out[r1, 3:13:3] = p["rune"]
    # recessed starry inlay
    x0, x1, y0, y1 = 5, 10, 5, 42
    out[y0:y1 + 1, x0:x1 + 1] = p["deep"]
    out[y0, x0:x1 + 1] = p["deep"]
    out[y0:y1 + 1, x1] = p["o2"]
    out[y1, x0:x1 + 1] = p["o2"]
    inner = [(y, x) for y in range(y0 + 1, y1) for x in range(x0 + 1, x1)]
    picks = rng.choice(len(inner), 14, replace=False)
    for k, i in enumerate(picks):
        y, x = inner[i]
        out[y, x] = p["star_hi"] if k < 2 else p["star"] if k < 6 else p["rune"]
    # faint runes on the frame either side of the inlay
    for y in range(8, 40, 8):
        for x in (3, 12):
            out[y, x] = p["rune_dim"]; out[y + 1, x] = p["rune"]; out[y + 2, x] = p["rune_dim"]
    return img(out[::-1])


# ---------------------------------------------------------------- crystals
ASPECTS = ["aer", "aqua", "ignis", "ordo", "perditio", "terra", "vitium"]


def crystal_sheet_and_mesh(orig_mesh):
    """One small shard per mesh part, drawn at vanilla texel size (1 px = 1/16 block) in its own 4x8 cell,
    and crossed double-sided planes along each shard's axis."""
    parts = orig_mesh["parts"]
    sheet = np.zeros((16, 16, 4), np.uint8)
    new_parts = []
    for i, part in enumerate(parts):
        V = np.array([q[k * 8:k * 8 + 3] for q in part["quads"] for k in range(4)])
        base = V[V[:, 1] < 1e-4]
        B = base.mean(0)
        A = V[V[:, 1].argmax()]
        d = A - B
        hgt = float(np.linalg.norm(d))
        dn = d / hgt
        ext = (V[:, [0, 2]].max(0) - V[:, [0, 2]].min(0)).mean()
        w_px = int(min(4, max(3, round(ext * 16))))
        h_px = int(min(8, max(3, round(hgt * 16))))
        cx, cy = (i % 4) * 4, (i // 4) * 8
        draw_shard(sheet, cx, cy + 8 - h_px, w_px, h_px)
        u0, u1 = cx / 16, (cx + w_px) / 16
        vt, vb = (cy + 8 - h_px) / 16, (cy + 8) / 16
        # v is top-down here: the crystal baker calls TTMeshQuadBaker with flipV=false (cap meshes flip, this does not)
        w = w_px / 16
        ang = math.radians(45 + (i * 37) % 30 - 15)
        hv = np.array([math.cos(ang), 0.0, math.sin(ang)])
        e1 = hv - hv.dot(dn) * dn
        e1 /= np.linalg.norm(e1)
        e2 = np.cross(dn, e1)
        quads = []
        for e in (e1, e2):
            tl, bl, br, tr = A - e * w / 2, B - e * w / 2, B + e * w / 2, A + e * w / 2
            n = np.cross(e, dn)
            n /= np.linalg.norm(n)
            front = [(tl, u0, vt), (bl, u0, vb), (br, u1, vb), (tr, u1, vt)]
            for verts, nn in ((front, n), (front[::-1], -n)):
                q = []
                for pos, u, v in verts:
                    q += [float(pos[0]), float(pos[1]), float(pos[2]), u, v, float(nn[0]), float(nn[1]), float(nn[2])]
                quads.append(q)
        new_parts.append({"name": part["name"], "texture_slot": part.get("texture_slot", "crystal"),
                          "attributes": ["position", "uv", "normal"], "quads": quads})
    mesh = {"format": orig_mesh["format"], "version": orig_mesh["version"], "parts": new_parts}
    return img(sheet), mesh


def draw_shard(sheet, x, y, w, h):
    """Grey shard (tinted per aspect by the mod): lit left facet, dark right facet, pointed tip."""
    G = lambda v: np.array([v, v, v, 255], np.uint8)
    cols = [G(236), G(196), G(150), G(112)] if w == 4 else [G(230), G(170), G(118)]
    for r in range(h):
        for c in range(w):
            sheet[y + r, x + c] = cols[c]
    # tip
    if w == 4:
        sheet[y, x] = sheet[y, x + 3] = 0
        sheet[y, x + 1] = G(255)
        if h >= 6:
            sheet[y + 1, x] = G(220)
    else:
        sheet[y, x] = sheet[y, x + 2] = 0
        sheet[y, x + 1] = G(255)
    # highlight glint and base shadow
    sheet[y + max(2, h // 2), x] = G(255)
    sheet[y + h - 1, x + w - 1] = G(88)
    sheet[y + h - 1, x + w - 2] = G(128) if w == 4 else sheet[y + h - 1, x + w - 2]


# ---------------------------------------------------------------- amber ore
def amber_ore():
    """The amber alone, on nothing."""
    out = np.zeros((16, 16, 4), np.uint8)
    amber = [hexc("6e3608"), hexc("a8560e"), hexc("d4801c"), hexc("eeaa36"), hexc("fad672")]
    # blobs, vanilla-ore style: dark rim below/right, light core, one highlight
    blobs = [
        ["..121..", ".23332.", "1344431", "1344320", ".13320.", "..110.."],
        [".121.", "13431", "23320", ".110."],
        [".12.", "1341", "1320", ".0.."],
        ["121", "342", "10."],
    ]
    spots = [(0, 1, 1), (1, 9, 8), (2, 10, 1), (3, 2, 11), (3, 12, 13)]
    for b, x0, y0 in spots:
        for y, row in enumerate(blobs[b]):
            for x, ch in enumerate(row):
                if ch != ".":
                    out[(y0 + y) % 16, (x0 + x) % 16] = amber[int(ch)]
    return img(out)


# ---------------------------------------------------------------- pack
def write_png(rel, im):
    path = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path)


def write_json(rel, obj, compact=False):
    path = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, separators=(",", ":") if compact else None, indent=None if compact else 2)


def main():
    sheet_dir = sys.argv[sys.argv.index("--sheet") + 1] if "--sheet" in sys.argv else None
    T = "assets/thaumaturge/textures/"
    obs, p = obsidian_palette()
    made = {}

    made[T + "block/obsidian_tile.png"] = obsidian_tile(obs, p)
    made[T + "block/obsidian_totem_base.png"] = totem_face(obs, p, True, True, seed=1)
    made[T + "block/obsidian_totem_base_shaded.png"] = totem_face(obs, p, False, False, seed=2)
    for k in range(1, 5):
        made[T + f"block/obsidian_totem_{k}.png"] = totem_face(obs, p, True, False, glyph=k, seed=10 + k)
    made[T + "entity/obelisk_cap.png"] = obelisk_cap(obs, p, original(T + "entity/obelisk_cap.png", THAUM))
    made[T + "entity/obelisk_side.png"] = obelisk_side(obsidian_tile(obs, p).crop((0, 0, 16, 16)), p, 3)
    made[T + "entity/obelisk_cap_altar.png"] = altar_cap(obs, p)
    altar_entry = "assets/thaumaturge/models/mesh/obelisk_cap_altar.ttmesh"
    altar = altar_mesh(json.loads(read(altar_entry, [_mod(THAUM)])))
    # Outer Lands variant: same build in the eldritch stone of obelisk_cap_2 (what the cap there uses)
    cap2 = winning(T + "entity/obelisk_cap_2.png", THAUM)
    stone2 = cap2.crop((0, 16, 16, 32))
    e = palette_of(stone2, 5)
    p2 = dict(p, deep=scale(e[0], 0.6), o0=e[0], o1=e[1], o2=e[3], o3=e[4], hi=scale(e[4], 1.3))
    made[T + "entity/obelisk_side_2.png"] = obelisk_side(stone2, p2, 4)

    mesh_entry = "assets/thaumaturge/models/mesh/crystal.ttmesh"
    sheet, mesh = crystal_sheet_and_mesh(json.loads(read(mesh_entry, [_mod(THAUM)])))
    made[T + "block/crystal.png"] = sheet

    os.makedirs(OUT, exist_ok=True)  # the pack also holds files made by hand (names of stats, glass panes): never empty it
    write_json("pack.mcmeta", {"pack": {"pack_format": 34, "description":
                                        "Convergence Fixes: pixel-art repairs above the Ashen bundle (tools/fix_art.py)"}})
    for rel, im in made.items():
        write_png(rel, im)
    amber = amber_ore()
    os.makedirs(ART, exist_ok=True)
    amber.save(os.path.join(ART, "amber_ore.png"))
    stone = winning("assets/minecraft/textures/block/stone.png")
    made["assets/ec_ad/textures/block/amber_ore.png"] = Image.alpha_composite(stone, amber)  # for the contact sheet
    write_json(mesh_entry, mesh, compact=True)
    write_json(altar_entry, altar, compact=True)
    print(f"wrote {len(made) - 1} textures + crystal mesh to {OUT}")

    if sheet_dir:
        contact_sheets(sheet_dir, made, mesh)


# ---------------------------------------------------------------- contact sheets
TINTS = {"aer": 0xFFFF7E, "ignis": 0xFF5A01, "aqua": 0x3CD4FC, "terra": 0x56C000,
         "ordo": 0xD5D4EC, "perditio": 0x404040, "vitium": 0x800080}


def contact_sheets(d, made, mesh):
    from PIL import ImageDraw
    os.makedirs(d, exist_ok=True)

    def before(rel):
        jar = ECAD if rel.startswith("assets/ec_ad") else THAUM
        return winning(rel, jar)

    def sheet(name, rows, scale_px=8):
        cell = 48 * scale_px // 2
        W = 10 + len(rows[0]) * (cell + 10)
        H = 10 + len(rows) * (cell + 24)
        sh = Image.new("RGBA", (W, H), (58, 58, 58, 255))
        dr = ImageDraw.Draw(sh)
        for r, row in enumerate(rows):
            for c, (label, im) in enumerate(row):
                if im is None:
                    continue
                s = max(1, cell // max(im.size))
                big = im.resize((im.width * s, im.height * s), Image.NEAREST)
                bg = Image.new("RGBA", big.size, (36, 36, 36, 255))
                bg.alpha_composite(big)
                x, y = 10 + c * (cell + 10), 10 + r * (cell + 24)
                sh.paste(bg, (x, y))
                dr.text((x, y + cell + 6), label, fill=(240, 240, 240, 255))
        sh.save(os.path.join(d, name))

    def tint(im, rgb):
        a = np.asarray(im).astype(float)
        t = np.array([(rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255]) / 255
        a[..., :3] *= t
        return img(a.round())

    T = "assets/thaumaturge/textures/"
    keys = [k for k in made if "crystal" not in k]
    rows = []
    for k in keys:
        rows.append([("before " + os.path.basename(k), before(k)), ("after " + os.path.basename(k), made[k])])
    # two pairs per line
    lines = [rows[i] + (rows[i + 1] if i + 1 < len(rows) else []) for i in range(0, len(rows), 2)]
    w = max(len(l) for l in lines)
    lines = [l + [("", None)] * (w - len(l)) for l in lines]
    sheet("blocks_before_after.png", lines, 6)

    # crystals: old texture tinted vs new sheet tinted, plus a crude side view of the new mesh
    crow_b = [("before " + a, tint(before(T + "block/crystal.png"), TINTS[a])) for a in ASPECTS]
    crow_a = [("after " + a, tint(made[T + "block/crystal.png"], TINTS[a])) for a in ASPECTS]
    crow_m = [("mesh view " + a, render_mesh(mesh, tint(made[T + "block/crystal.png"], TINTS[a]))) for a in ASPECTS]
    sheet("crystals_before_after.png", [crow_b, crow_a, crow_m], 6)


def render_mesh(mesh, tex, size=96):
    """Painter's-algorithm preview of the crystal mesh on a floor, seen from the side at an angle."""
    from PIL import ImageDraw
    canvas = Image.new("RGBA", (size, size), (36, 36, 36, 255))
    t = np.asarray(tex)
    yaw, pitch = math.radians(30), math.radians(20)
    R = np.array([[math.cos(yaw), 0, -math.sin(yaw)], [0, 1, 0], [math.sin(yaw), 0, math.cos(yaw)]])
    P = np.array([[1, 0, 0], [0, math.cos(pitch), -math.sin(pitch)], [0, math.sin(pitch), math.cos(pitch)]])
    M = P @ R
    tris = []
    for part in mesh["parts"]:
        for q in part["quads"]:
            V = np.array([q[k * 8:k * 8 + 8] for k in range(4)])
            pos = (V[:, :3] - [0.5, 0, 0.5]) @ M.T
            tris.append((pos[:, 2].mean(), pos, V[:, 3:5]))
    tris.sort(key=lambda x: -x[0])
    px = canvas.load()
    for _, pos, uv in tris:
        # rasterise the quad by sampling a grid over it
        for a in np.linspace(0, 1, 40):
            for b in np.linspace(0, 1, 40):
                p_ = (1 - a) * ((1 - b) * pos[0] + b * pos[3]) + a * ((1 - b) * pos[1] + b * pos[2])
                u_ = (1 - a) * ((1 - b) * uv[0] + b * uv[3]) + a * ((1 - b) * uv[1] + b * uv[2])
                tx = min(15, int(u_[0] * 16))
                ty = min(15, int(u_[1] * 16))
                c = t[ty, tx]
                if c[3] < 128:
                    continue
                sx = int(size / 2 + p_[0] * size * 1.1)
                sy = int(size * 0.8 - p_[1] * size * 1.1)
                if 0 <= sx < size and 0 <= sy < size:
                    px[sx, sy] = tuple(int(v) for v in c)
    return canvas


if __name__ == "__main__":
    main()
