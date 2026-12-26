#!/usr/bin/env python3
"""Convergence armor: writes the worn model (geometry + gray textures), the item icons and the item models.
usage: python3 tools/supergear_art.py [preview.png [scale]]   (from convergence-src)
The geometry lives here once: the game reads it from shape/convergence.json, the preview below draws the same data."""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "supergear/res/assets/supergear")
TEX = (256, 128)
PLATE, TRIM, GLOW = 1, 2, 3
MAT = {"plate": PLATE, "trim": TRIM, "glow": GLOW}

# ---------------------------------------------------------------- geometry
# Model space: 1 unit = 1 skin pixel, y points down, the front is -z, the wearer's right is -x.
BONES = {"head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0)}
FACES = ("top", "bottom", "west", "north", "east", "south")
CUBES = []

class Cube:
    def __init__(s, piece, bone, at, size, mat="plate", rot=(0, 0, 0), piv=None, trim="", art=None, style="panel", lum=0):
        s.piece, s.bone, s.at, s.size, s.mat = piece, bone, tuple(map(float, at)), tuple(size), mat
        s.rot = tuple(map(float, rot)); s.trim, s.art, s.style, s.lum = trim, art or {}, style, lum
        s.piv = tuple(map(float, piv)) if piv else (tuple(a + b / 2 for a, b in zip(s.at, s.size)) if any(rot) else (0., 0., 0.))
        s.mirror, s.src, s.uv, s.mask = False, None, None, 0
    def flipped(s, bone):
        """The same cube on the other side of the body. It shares the texture, mirrored."""
        lift = .02 if "leg" in bone else 0  # the legs meet in the middle: keep their fronts out of one plane
        c = Cube(s.piece, bone, (-s.at[0] - s.size[0], s.at[1] + lift, s.at[2] + lift), s.size, s.mat, (s.rot[0], -s.rot[1], -s.rot[2]), (-s.piv[0], s.piv[1] + lift * any(s.rot), s.piv[2] + lift * any(s.rot)), s.trim, s.art, s.style, s.lum)
        c.mirror, c.src = True, s
        return c
    def matrix(s):
        x, y, z = (math.radians(a) for a in s.rot)
        cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
        return np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])

def one(piece, bone, at, size, *a, **k): c = Cube(piece, bone, at, size, *a, **k); CUBES.append(c); return c
def two(piece, bone, *a, **k):
    """A cube on the right side and its mirror image on the left."""
    c = one(piece, bone, *a, **k); CUBES.append(c.flipped(bone.replace("right", "left")))

def helmet():
    H = lambda *a, **k: one("head", "head", *a, **k)
    S = lambda *a, **k: two("head", "head", *a, **k)
    # shell, with the visor slit on its face
    H((-5, -9, -5), (10, 8, 10), style="dark", art={"north": ["..........", "..........", "..........", "..........", "#gg....gg#", "##gG##Gg##", "##########", "##########"]})
    # skull plates: two sides, a gap in the middle that carries the crest
    S((-5.5, -10, -4.5), (4, 2, 10), art={"top": ["....", ".--.", "....", "....", ".--.", ".--.", "....", "....", ".--.", "...."]})
    S((-5.75, -8, 0.5), (1, 5, 4), art={"west": ["....", ".##.", "....", ".##.", "tttt"]})
    H((-1.5, -10.75, -5.5), (3, 2, 11), style="dark")
    # crest: a gold blade that steps down to the back
    H((-0.5, -13.5, -6.75), (1, 5, 3), "trim", lum=14)
    H((-0.5, -12.5, -3.75), (1, 3, 4), "trim")
    H((-0.5, -11.5, 0.25), (1, 2, 4), "trim")
    H((-1, -11.25, 3.25), (2, 5, 2), trim="b")
    # brow: high outside, low in the middle
    S((-6, -9.25, -6), (3, 3, 2), lum=8)
    S((-3.5, -8.25, -6.5), (3, 3, 2), trim="b", lum=8)
    H((-1, -9.75, -7.25), (2, 7, 2), "trim")
    H((-1, -9.25, -7.75), (2, 2, 1), "glow", rot=(0, 0, 45))
    # face: cheek guards, a stepped muzzle with breathing slits
    S((-6.1, -5.25, -5.5), (2, 5, 6), trim="b", art={"west": ["......", ".####.", "......", ".####.", "tttttt"]})
    S((-4.25, -3, -6.25), (2, 3, 2), lum=8)
    H((-2.5, -3.5, -7), (5, 3, 3), lum=8, art={"north": [".....", "#.#.#", "#.#.#"]})
    H((-1.5, -0.75, -6.75), (3, 1, 2), "trim")
    # ear discs with a light
    S((-6.5, -7.25, -1.5), (1, 3, 3), "trim", art={"west": ["...", ".g.", "..."]})
    # horns: out of the temple, then up
    S((-8.5, -10.25, -2), (4, 3, 3), "trim")
    S((-10.5, -10.75, -1.75), (3, 3, 3), lum=8)
    S((-12, -13.25, -2.5), (2, 5, 3), lum=16)
    S((-12.5, -16, -3.75), (2, 4, 2), rot=(16, 0, 12), lum=24)
    S((-11.75, -18, -4.25), (1, 3, 1), "trim", rot=(24, 0, 16), lum=20)
    # back of the head
    H((-3, -8.75, 4.5), (6, 5, 2), art={"south": ["......", ".g..g.", ".g..g.", ".g..g.", "tttttt"]})
    H((-5.5, -4, 4), (11, 3, 2), trim="b", rot=(12, 0, 0))

def chest():
    B = lambda *a, **k: one("chest", "body", *a, **k)
    S = lambda *a, **k: two("chest", "body", *a, **k)
    B((-4.5, 0, -2.5), (9, 12, 5), style="ribs")
    # front: base plate, breast plates, core, belly plates
    B((-5, -0.5, -4), (10, 7, 3), style="dark")
    S((-5.25, 0, -5.25), (4, 4, 2), rot=(0, 9, 0), lum=14, art={"north": ["....", "+..-", "...-", "tttt"]})
    S((-4.5, 4.4, -4.75), (3, 2, 2), rot=(0, 9, 0), lum=4)
    B((-1.5, 0.3, -5.25), (3, 6, 2), "trim")
    S((-2.5, 1.5, -5.75), (1, 4, 2), "trim", lum=12)
    B((-1.5, 2, -6.25), (3, 3, 1), "glow", rot=(0, 0, 45))
    B((-3, 6.25, -3.75), (6, 2, 2), lum=10, art={"north": ["..--..", "..--.."]})
    B((-2.5, 8, -3.5), (5, 2, 2), lum=4)
    S((-5.25, 6.25, -2.75), (2, 3, 5), trim="b")
    # collar
    S((-4.75, -2, -4.75), (3, 2, 3), trim="t", rot=(0, 0, 14))
    S((-6, -2.25, -3), (1, 3, 8), trim="t")
    B((-5, -3, 5), (10, 4, 1), trim="t")
    # back plate and flight pack
    B((-5, -0.5, 1), (10, 8, 3), style="dark")
    B((-1.5, 0.25, 4), (3, 9, 3), "trim", art={"south": ["...", ".g.", ".g.", "...", "###", "ttt", "###", "ttt", "..."]})
    S((-4.75, 1.25, 3.5), (3, 6, 4), lum=10, art={"south": ["...", ".#.", ".#.", ".#.", "...", "..."], "west": ["....", ".--.", ".--.", ".--.", "....", "...."]})
    S((-4.25, 0.25, 4.25), (2, 2, 3), "trim")
    S((-4.25, 7, 4), (2, 2, 3), "trim")
    S((-4.25, 9, 4.5), (2, 1, 2), "glow")
    # folded wings: three blades that open like a fan
    for i, (n, a) in enumerate(((11, -16), (9, -38), (7, -60))):
        S((-5.5, 5 - n, 5.2 + i * .75), (2, n, 1), rot=(0, 0, a), piv=(-4.5, 5, 5.7 + i * .75), lum=18 - i * 5, art={f: ["tt"] + (["g." if f == "south" else ".g"] * (n - 4)) for f in ("north", "south")})

    A = lambda *a, **k: two("chest", "right_arm", *a, **k)
    A((-3.5, -2.3, -2.55), (5, 13, 5), style="ribs")
    # pauldron: steps down from the neck, with an outer shield on top
    A((-6, -5.25, -3), (4, 2, 6), lum=10, trim="t")
    A((-7, -4, -4), (6, 3, 8), lum=10, art={"north": ["......", ".-gg-.", "......"], "south": ["......", ".-gg-.", "......"]})
    A((-7.5, -1, -3.3), (5, 2, 7), trim="b")
    A((-6.75, 1, -3), (4, 2, 6), lum=-10)
    A((-8.5, -5.5, -3.5), (3, 5, 7), trim="b", rot=(0, 0, 16), lum=18, art={"west": [".......", ".--g--.", ".--g--.", ".......", "ttttttt"]})
    A((-7.5, -7, -2.5), (1, 3, 5), "trim", rot=(0, 0, 16), lum=16)
    A((-7.5, -8.75, -1.5), (1, 3, 3), "trim", rot=(0, 0, 16), lum=24)
    # forearm guard with a side blade
    A((-4, 4, -3), (6, 1, 6), "trim")
    A((-4.5, 5, -3.6), (5, 4, 7), lum=8, art={"north": [".....", ".gg..", ".g...", "....."], "west": [".......", ".-----.", ".-----.", "......."], "south": [".....", "..gg.", "...g.", "....."]})
    A((-5.5, 3.5, -1.5), (1, 7, 3), lum=20, art={"west": ["ttt", "...", ".g.", ".g.", ".g.", "...", "ttt"]})
    A((-3.75, 8.9, -3), (6, 1, 6), "trim")
    A((-4.25, 10, -2.25), (2, 1, 5), lum=12)

def legs():
    B = lambda *a, **k: one("legs", "body", *a, **k)
    B((-5, 9.75, -3.25), (10, 2, 6), style="dark", trim="t")
    B((-2, 9.25, -4.25), (4, 3, 2), "trim", art={"north": ["....", ".gg.", "...."]})
    B((-1.5, 12, -4), (3, 2, 1), lum=10, trim="b")
    B((-2, 9.25, 1.75), (4, 3, 2), lum=10, trim="b")
    L = lambda *a, **k: two("legs", "right_leg", *a, **k)
    L((-2.95, -1, -2.6), (5, 10, 5), style="ribs")
    # hip and thigh
    L((-4.75, -1.75, -3.5), (2, 4, 7), lum=12, trim="b", art={"west": [".......", ".-----.", ".......", "ttttttt"]})
    L((-4.25, 2.25, -3), (2, 2, 6), lum=-6)
    L((-2.75, 0.5, -3.75), (4, 4, 2), lum=10, art={"north": ["....", ".--.", ".--.", "...."]})
    L((-2.75, 0.5, 1.5), (4, 5, 2), lum=4, art={"south": ["....", ".--.", ".--.", ".--.", "...."]})
    # knee
    L((-2.5, 4.5, -4.25), (3, 3, 3), "trim", lum=8, art={"north": ["...", ".g.", "..."]})
    L((-3.75, 5, -1.5), (1, 2, 3), "trim")

def boots():
    L = lambda *a, **k: two("feet", "right_leg", *a, **k)
    L((-2.85, 7, -3), (5, 4, 6), style="dark")
    L((-4.05, 6.25, -3.5), (6, 1, 7), "trim")
    L((-2.75, 7.25, -4), (4, 3, 2), lum=12, art={"north": ["....", ".gg.", ".gg."]})
    L((-4.5, 7.75, -2.25), (2, 3, 4), lum=12, art={"west": ["....", ".tt.", "...."]})
    L((-3.25, 9.25, -5), (4, 2, 3), lum=12)
    L((-3.1, 10.3, -6), (4, 1, 2), "trim")
    L((-2.8, 11.1, -6.25), (5, 1, 10), style="dark", lum=14)
    L((-4.75, 10.8, -4), (3, 1, 6), lum=10)
    L((-2.75, 7.5, 2.5), (4, 3, 2), lum=8, art={"south": ["....", ".gg.", "tttt"]})
    L((-2.25, 10, 3), (3, 1, 2), "trim")

# ---------------------------------------------------------------- painting
def shape(c, f):
    w, h, d = c.size
    return {"top": (d, w), "bottom": (d, w), "west": (h, d), "east": (h, d), "north": (h, w), "south": (h, w)}[f]

def origin(c, f):
    w, h, d = c.size; u, v = c.uv
    return {"top": (u + d, v), "bottom": (u + d + w, v), "west": (u, v + d), "north": (u + d, v + d), "east": (u + d + w, v + d), "south": (u + 2 * d + w, v + d)}[f]

def points(c, f):
    """Middle of every texel of a face in cube coordinates (not turned yet), and the face normal. Matches ModelPart.Cube."""
    n, m = shape(c, f); w, h, d = c.size; V, U = np.mgrid[0:n, 0:m] + .5; O = np.zeros_like(U)
    p, nrm = {"top": ((U, O, d - V), (0, -1, 0)), "bottom": ((U, O + h, d - V), (0, 1, 0)), "west": ((O, V, d - U), (-1, 0, 0)), "east": ((O + w, V, U), (1, 0, 0)),
              "north": ((U, V, O), (0, 0, -1)), "south": ((w - U, V, O + d), (0, 0, 1))}[f]
    return np.stack(p, -1) + np.array(c.at), np.array(nrm, float)

def rays(n=40):
    i = np.arange(n) + .5; r = np.sqrt(i / n); a = i * 2.399963
    return np.stack([r * np.cos(a), r * np.sin(a), np.sqrt(1 - r * r)], -1)
RAYS = rays()

def occlusion(c, f, others, reach=4.):
    """How much light reaches each texel past the neighbouring cubes, 0..1."""
    p, n = points(c, f); R, piv = c.matrix(), np.array(c.piv)
    p = (p - piv) @ R.T + piv; n = R @ n
    t = np.cross(n, (0, 0, 1) if abs(n[2]) < .9 else (1, 0, 0)); t /= np.linalg.norm(t); b = np.cross(n, t)
    D = RAYS @ np.stack([t, b, n]); P = (p + n * .02).reshape(-1, 3); near = np.full((len(P), len(D)), reach)
    for o in others:
        if o is c: continue
        Ro, po = o.matrix(), np.array(o.piv); q = (P - po) @ Ro + po - np.array(o.at); dd = D @ Ro; dd = np.where(abs(dd) < 1e-6, 1e-6, dd)
        a = (0 - q[:, None]) / dd; e = (np.array(o.size) - q[:, None]) / dd
        lo, hi = np.minimum(a, e).max(-1), np.maximum(a, e).min(-1)
        near = np.where((hi > np.maximum(lo, 0)), np.minimum(near, np.maximum(lo, 0)), near)
    return (near / reach).mean(1).reshape(p.shape[:2])

def paint(c, others):
    """Every face as (material, gray). Gray 128 is the chosen color itself."""
    out = {}
    for f in FACES:
        n, m = shape(c, f); mat = np.full((n, m), MAT[c.mat]); g = np.full((n, m), 128. + c.lum)
        side = f not in ("top", "bottom")
        if c.mat == "glow": g[:] = 150; g[n // 2, m // 2] = 215 if min(n, m) > 2 else 165
        elif c.style in ("dark", "ribs"):
            g -= 58
            if side: g[0] += 16
            if c.style == "ribs" and side: g[1::3] -= 22; g[2::3] += 10
        elif side:
            if n > 2: g += np.linspace(12, -14, n)[:, None]
            if m > 2: g[:, 0] -= 10; g[:, -1] -= 10
            g[0] += 46 if n > 1 else 22
            if n > 1: g[-1] -= 26
        elif f == "top":
            g += 30
            if min(n, m) > 2: g[0] += 22; g[-1] += 22; g[:, 0] += 22; g[:, -1] += 22; g[1:-1, 1:-1] -= 6
        else: g -= 55
        T = c.trim
        def rim(sel): mat[sel] = TRIM; g[sel] = 146
        if "b" in T:
            if side: rim(np.s_[-1, :])
            if f == "bottom": rim(np.s_[:, :]); g[:] = 80
        if "t" in T:
            if side: rim(np.s_[0, :]); g[0] = 160
            if f == "top" and c.mat != "trim":
                for s in (np.s_[0, :], np.s_[-1, :], np.s_[:, 0], np.s_[:, -1]): rim(s); g[s] = 158
        if "E" in T:
            if f == "west":
                for s in (np.s_[:, 0], np.s_[:, -1], np.s_[-1, :], np.s_[0, :]): rim(s)
                g[0] = 165; g[-1] = 108
            elif f != "east": mat[:] = TRIM; g[:] = {"top": 165, "bottom": 80}.get(f, 128)
        for y, row in enumerate(c.art.get(f, [])):
            for x, ch in enumerate(row):
                if ch == ".": continue
                if ch == "#": mat[y, x] = PLATE; g[y, x] = 34
                elif ch == "-": g[y, x] -= 34
                elif ch == "+": g[y, x] += 34
                else: mat[y, x] = {"g": GLOW, "G": GLOW, "t": TRIM, "p": PLATE}[ch]; g[y, x] = {"g": 150, "G": 225, "t": 140, "p": 128}[ch]
        ao = occlusion(c, f, others); lit = mat != GLOW
        g = np.where(lit, g * (.62 + .48 * ao ** .8), g)
        g = np.where(lit, np.round(g / 7) * 7, g)
        out[f] = (mat, np.clip(g, 8, 255).astype(int))
    return out

def layout():
    todo = sorted((c for c in CUBES if not c.src), key=lambda c: (-(c.size[2] + c.size[1]), -(c.size[0] + c.size[2])))
    used = np.zeros((TEX[1], TEX[0]), bool)
    for c in todo:
        W, H = 2 * (c.size[0] + c.size[2]), c.size[1] + c.size[2]
        for y in range(TEX[1] - H + 1):
            x = next((x for x in range(TEX[0] - W + 1) if not used[y:y + H, x:x + W].any()), None)
            if x is not None: break
        else: raise SystemExit("the texture is full")
        used[y:y + H, x:x + W] = True; c.uv = (x, y)
    for c in CUBES:
        if c.src: c.uv = c.src.uv

def build():
    helmet(); chest(); legs(); boots(); layout()
    mat, gray = np.zeros((TEX[1], TEX[0]), int), np.zeros((TEX[1], TEX[0]), int)
    for c in CUBES:
        if c.src: continue
        near = [o for o in CUBES if o.piece == c.piece and o.bone == c.bone]
        for f, (m, g) in paint(c, near).items():
            u, v = origin(c, f); mat[v:v + m.shape[0], u:u + m.shape[1]] = m; gray[v:v + m.shape[0], u:u + m.shape[1]] = g
            if (m != GLOW).any(): c.mask |= 1
            if (m == GLOW).any(): c.mask |= 2
    for c in CUBES:
        if c.src: c.mask = c.src.mask
    return mat, gray

# ---------------------------------------------------------------- checks
def check():
    """Flags faces that lie in one plane and would flicker, and cubes that touch nothing."""
    place = lambda c: tuple(p + b for p, b in zip(c.at, BONES[c.bone]))
    bad = 0; name = lambda c: f"{c.piece}/{c.bone} at {c.at} size {c.size}"
    for i, a in enumerate(CUBES):
        same = [o for o in CUBES if o.bone == a.bone and o is not a]
        if not a.mirror:
            grow = lambda c, e: (np.array(c.at) - e, np.array(c.at) + c.size + e)
            if not any(any(o.rot) or any(a.rot) or ((grow(a, .01)[0] < grow(o, 0)[1]) & (grow(a, .01)[1] > grow(o, 0)[0])).all() for o in same if o.piece == a.piece) and same:
                print("loose:", name(a)); bad += 1
        for b in CUBES[i + 1:]:
            if a.mirror and b.mirror: continue
            # turned cubes: only the faces across the axis they turn on can share a plane with others
            turned = a.rot != b.rot or (any(a.rot) and (a.piv != b.piv or a.bone != b.bone))
            for ax in range(3):
                if turned and any(c.rot[k] for c in (a, b) for k in range(3) if k != ax): continue
                for lo in (True, False):
                    pa, pb = (place(c)[ax] + (0 if lo else c.size[ax]) for c in (a, b))
                    if abs(pa - pb) > 1e-3: continue
                    o = [k for k in range(3) if k != ax]; r = [(max(place(a)[k], place(b)[k]), min(place(a)[k] + a.size[k], place(b)[k] + b.size[k])) for k in o]
                    if any(h - l < 1e-3 for l, h in r): continue
                    # fine when a third cube covers all of it
                    if any(not any(q.rot) and q is not a and q is not b and place(q)[ax] < pa - 1e-3 < place(q)[ax] + q.size[ax] - 2e-3 and all(place(q)[k] <= l + 1e-3 and place(q)[k] + q.size[k] >= h - 1e-3 for k, (l, h) in zip(o, r)) for q in CUBES if q.piece in (a.piece, b.piece)): continue
                    print("same plane:", "xyz"[ax], pa, name(a), "|", name(b)); bad += 1
    return bad

# ---------------------------------------------------------------- color, the same sums as client/Paint.java
def ramp(c, g):
    """Gray to color: 128 is the color, below goes dark, above goes to a bright tint of it."""
    c = np.array([c >> 16 & 255, c >> 8 & 255, c & 255], float); g = np.asarray(g, float)[..., None]
    dark, light = c * (.18 + .82 * g / 128), c + (np.minimum(255, c * 2.6 + 40) - c) * (g - 128) / 127
    return np.where(g <= 128, dark, light)

SETS = {"default": (0x2B2438, 0xD9A441, 0x5FE3E0), "crimson": (0xE4E0D8, 0x9A2430, 0xFFB03A), "emerald": (0x1F4A3A, 0xC9CED6, 0xB6FF4A)}

def write(mat, gray):
    save = lambda p, im: (os.makedirs(os.path.dirname(os.path.join(ROOT, p)), exist_ok=True), im.save(os.path.join(ROOT, p)))
    for i, n in ((PLATE, "plate"), (TRIM, "trim"), (GLOW, "glow")):
        a = np.zeros((TEX[1], TEX[0], 4), np.uint8); s = mat == i; a[s] = np.stack([gray[s]] * 3 + [np.full(s.sum(), 255)], -1); save(f"textures/models/armor/convergence_{n}.png", Image.fromarray(a))
    for i in (1, 2): save(f"textures/models/armor/convergence_layer_{i}.png", Image.new("RGBA", (64, 32), (0, 0, 0, 0)))
    for n, layers in icons().items():
        names = [f"convergence_{n}_{k}" for k in ("plate", "trim", "glow", "shine")]
        for k, l in zip(names, layers): save(f"textures/item/{k}.png", Image.fromarray(l))
        p = os.path.join(ROOT, f"models/item/convergence_{n}.json"); os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "w", newline="\n") as f: json.dump({"parent": "minecraft:item/generated", "textures": {f"layer{i}": f"supergear:item/{k}" for i, k in enumerate(names)}}, f, indent=2); f.write("\n")
    for n, art in PARTS.items():
        save(f"textures/item/{n}.png", part_icon(art))
        with open(os.path.join(ROOT, f"models/item/{n}.json"), "w", newline="\n") as f: json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"supergear:item/{n}"}}, f, indent=2); f.write("\n")
    effect = Image.new("RGBA", (18, 18)); effect.paste(part_icon(PARTS["convergence_core"]), (1, 1)); save("textures/mob_effect/convergence.png", effect)
    for n, art in ICONS.items():
        save(f"textures/item/convergence_{n}_frame.png", frame_icon(art))
        with open(os.path.join(ROOT, f"models/item/convergence_{n}_frame.json"), "w", newline="\n") as f: json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"supergear:item/convergence_{n}_frame"}}, f, indent=2); f.write("\n")
    r = lambda v: [round(float(x), 4) + 0. for x in v]
    data = {"texture": list(TEX), "cubes": [dict(piece=c.piece, bone=c.bone, **{"from": r(c.at), "size": list(c.size), "uv": list(c.uv), "layers": c.mask}, **({"mirror": True} if c.mirror else {}), **({"pivot": r(c.piv), "rotation": r(c.rot)} if any(c.rot) else {})) for c in CUBES]}
    p = os.path.join(ROOT, "shape/convergence.json"); os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", newline="\n").write('{"texture": %s, "cubes": [\n%s\n]}\n' % (json.dumps(data["texture"]), ",\n".join(json.dumps(c) for c in data["cubes"])))

# ---------------------------------------------------------------- icons
# Left halves, mirrored. 0-4 plate from dark to bright, a-c trim, x y glow.
ICONS = {"helmet": """
.c......
.cb.....
.44....c
.33..00c
.0321043
..0bb443
....b43x
....032x
....011b
....xx0b
....0xyb
....320b
....3320
....b310
.....b00
........""", "chestplate": """
........
..cc..b.
.c44b.4c
.4332b43
043320bb
b33204bx
0bb203by
010.03bx
.0..02ab
....0a43
....0322
....01aa
....0433
....bbbx
.....0ab
........""", "leggings": """
........
...ccccb
..0433bx
..b432ab
..b43201
..04320.
..03320.
..bbba0.
...0cb0.
...0xb0.
...0ba0.
...0320.
...0320.
...0210.
...bba..
........""", "boots": """
........
........
........
..ccbb..
..0432..
..0432..
..04x2..
.b03x2..
.bb322..
.b0321..
.04432..
044332..
cbbba1..
000000..
........
........"""}
# The two materials keep their colors, so they are painted here in full, with the default set.
PARTS = {"convergent_alloy": """
................
................
................
......0000......
....0044430.....
...0444cb430....
..04444cbx330...
.0c444cby33320..
.0bc4cbx333210..
.0xbcbx3332110..
.0bxbx3332110...
.02bx3322110....
..0023221100....
....0021100.....
......000.......
................""", "convergence_core": """
................
......0cc0......
.....0cbbb0.....
...00c4bb3b00...
..0cc443233ba0..
..0c43xxxx23a0..
.0c44xyyxxx3b20.
0cb3xyyyxxxx2ba0
0cb3xyyxxxxx2ba0
.0b3xxxxxxxx2a0.
..0b33xxxx22a0..
..0bb322211aa0..
...00a2aa1a00...
.....0baaa0.....
......0aa0......
................"""}
PART_TONE = {"0": (1, 40), "1": (1, 95), "2": (1, 130), "3": (1, 170), "4": (1, 215), "a": (2, 90), "b": (2, 132), "c": (2, 205), "x": (3, 125), "y": (3, 235)}

def part_icon(art):
    im = np.zeros((16, 16, 4), np.uint8); rows = art.strip("\n").split("\n"); assert len(rows) == 16 and all(len(r) == 16 for r in rows)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".": m, g = PART_TONE[ch]; im[y, x] = (*np.clip(ramp(SETS["default"][m - 1], g), 0, 255).astype(int), 255)
    return Image.fromarray(im)

def frame_icon(art):
    """The piece before its plates are on: bare struts, gold where the trim will sit, no light yet."""
    rows = [r + r[::-1] for r in art.strip("\n").split("\n")]; im = np.zeros((16, 16, 4), np.uint8)
    at = lambda x, y: rows[y][x] if 0 <= x < 16 and 0 <= y < 16 else "."
    for y in range(16):
        for x in range(16):
            ch = at(x, y)
            if ch == ".": continue
            edge = "." in (at(x - 1, y), at(x + 1, y), at(x, y - 1), at(x, y + 1)); strut = (min(x, 15 - x) + y) % 4 == 0
            if ch in "abc": c = ramp(0xA8804A, {"a": 90, "b": 135, "c": 200}[ch])
            else: c = ramp(0x7A7F92, 205 if edge and y < 8 else 150 if edge else 120 if strut else 28)
            im[y, x] = (*np.clip(c, 0, 255).astype(int), 255)
    return Image.fromarray(im)

TONE = {"0": 45, "1": 90, "2": 130, "3": 175, "4": 205, "a": 120, "b": 180, "c": 225, "x": 190, "y": 235}
SHINE = {"3": 14, "4": 60, "c": 70, "y": 150, "x": 20}

def icons():
    """Three gray layers that the game tints, and a faint white one on top so that dark colors keep their edges."""
    out = {}
    for n, art in ICONS.items():
        rows = [r + r[::-1] for r in art.strip("\n").split("\n")]; assert len(rows) == 16 and all(len(r) == 16 for r in rows), n
        L = [np.zeros((16, 16, 4), np.uint8) for _ in range(4)]
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == ".": continue
                L[0 if ch in "01234" else 1 if ch in "abc" else 2][y, x] = (TONE[ch],) * 3 + (255,)
                if ch in SHINE: L[3][y, x] = (255, 255, 255, SHINE[ch])
        out[n] = L
    return out

def icon(layers, colors):
    im = np.zeros((16, 16, 4))
    for l, c in zip(layers, (*colors, None)):
        k = np.full(3, 255.) if c is None else np.minimum(255, np.array([c >> 16 & 255, c >> 8 & 255, c & 255]) * 1.4)
        a = l[..., 3:] / 255.; im[..., :3] = im[..., :3] * (1 - a) + l[..., :3] / 255. * k * a; im[..., 3:] = np.maximum(im[..., 3:], np.where(a > 0, 255, 0) if c is not None else 0)
    return Image.fromarray(im.astype(np.uint8), "RGBA")

# ---------------------------------------------------------------- preview
SKIN = [("head", (-4, -8, -4), (8, 8, 8), 0xC68E6A), ("body", (-4, 0, -2), (8, 12, 4), 0x2FA0A0), ("right_arm", (-3, -2, -2), (4, 12, 4), 0xC68E6A), ("left_arm", (-1, -2, -2), (4, 12, 4), 0xC68E6A), ("right_leg", (-2, 0, -2), (4, 12, 4), 0x40409A), ("left_leg", (-2, 0, -2), (4, 12, 4), 0x40409A)]
POSES = {"stand": {"right_arm": (0, 0, 4), "left_arm": (0, 0, -4)}, "walk": {"right_arm": (32, 0, 4), "left_arm": (-32, 0, -4), "right_leg": (-32, 0, 0), "left_leg": (32, 0, 0), "head": (5, 20, 0)}}

def draw(colors, mat, gray, yaw, pitch, scale, pose="stand", size=(44, 46), pieces=("head", "chest", "legs", "feet"), centre=6.5):
    W, H = size[0] * scale, size[1] * scale
    tex = np.zeros((TEX[1], TEX[0], 3))
    for i, c in enumerate(colors, 1): s = mat == i; tex[s] = ramp(c, gray[s])
    ya, pi = math.radians(yaw), math.radians(pitch)
    cam = np.array([[1, 0, 0], [0, math.cos(pi), -math.sin(pi)], [0, math.sin(pi), math.cos(pi)]]) @ np.array([[math.cos(ya), 0, math.sin(ya)], [0, 1, 0], [-math.sin(ya), 0, math.cos(ya)]])
    img = np.zeros((H, W, 4)); depth = np.full((H, W), 1e9)
    L = [np.array(v) / np.linalg.norm(v) for v in ((.2, -1, -.7), (-.2, -1, .7))]
    def put(bone, at, sz, R, piv, shade, mirror=False):
        r = Cube("", "", (0, 0, 0), (1, 1, 1), rot=POSES[pose].get(bone, (0, 0, 0))).matrix(); b = np.array(BONES[bone], float)
        M = cam @ r @ R; off = cam @ (b + r @ np.array(piv)); lo = np.array(at) - piv; hi = lo + sz
        q = np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])]) @ M.T + off
        sx = q[:, 0] * scale + W / 2; sy = (q[:, 1] - centre) * scale + H / 2
        x0, x1, y0, y1 = max(int(sx.min()), 0), min(int(sx.max()) + 2, W), max(int(sy.min()), 0), min(int(sy.max()) + 2, H)
        if x0 >= x1 or y0 >= y1: return
        Y, X = np.mgrid[y0:y1, x0:x1]
        o = np.stack([(X + .5 - W / 2) / scale, (Y + .5 - H / 2) / scale + centre, np.full(X.shape, -100.)], -1); o = (o - off) @ M; d = M[2].copy(); d[abs(d) < 1e-9] = 1e-9
        a, e = (lo - o) / d, (hi - o) / d; near, far = np.minimum(a, e), np.maximum(a, e); t = near.max(-1); ax = near.argmax(-1); hit = (t < far.min(-1)) & (t < depth[y0:y1, x0:x1])
        if not hit.any(): return
        p = (o + d * t[..., None])[hit] - lo; ax = ax[hit]; pos = d[ax] < 0  # looks at the far side of that axis
        wh = np.array(sz, float); 
        N = np.zeros((len(ax), 3)); N[np.arange(len(ax)), ax] = np.where(pos, 1, -1); N = N @ (r @ R).T
        light = np.minimum(1, sum(np.maximum(0, N @ l) for l in L) * .6 + .4)[:, None]
        if mirror: p[:, 0] = wh[0] - p[:, 0]; pos = np.where(ax == 0, ~pos, pos)
        c = shade(p, ax, pos, light); s = img[y0:y1, x0:x1]; s[hit] = np.concatenate([c, np.full((len(c), 1), 255)], 1); depth[y0:y1, x0:x1][hit] = t[hit]
    for bone, at, sz, col in SKIN: put(bone, at, sz, np.eye(3), (0, 0, 0), lambda p, ax, pos, l: np.array([col >> 16 & 255, col >> 8 & 255, col & 255]) * l)
    for c in CUBES:
        if c.piece not in pieces: continue
        def shade(p, ax, pos, light, c=c):
            w, h, d = c.size; i = lambda v, n: np.clip(np.floor(v).astype(int), 0, n - 1); x, y, z = i(p[:, 0], w), i(p[:, 1], h), i(p[:, 2], d); u, v = c.uv
            U = np.select([(ax == 1) & ~pos, (ax == 1) & pos, (ax == 0) & ~pos, (ax == 0) & pos, (ax == 2) & ~pos], [u + d + x, u + d + w + x, u + d - 1 - z, u + d + w + z, u + d + x], u + 2 * d + 2 * w - 1 - x)
            V = np.where(ax == 1, v + d - 1 - z, v + d + y); k = tex[V, U]
            return np.where((mat[V, U] == GLOW)[:, None], np.minimum(k * 1.25, 255), k * light)
        put(c.bone, c.at, c.size, c.matrix(), c.piv, shade, c.mirror)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA")

def preview(path, mat, gray, scale=9):
    """One row per color set: front, front side, side, back, back side, walking, and the four icons."""
    views = [(0, 6, "stand"), (32, 14, "stand"), (90, 6, "stand"), (180, 6, "stand"), (212, 14, "stand"), (-35, 12, "walk")]; w, h = 42 * scale, 48 * scale; k = max(1, scale * 48 // 4 // 20)
    sheet = Image.new("RGBA", (w * len(views) + 24 * k, h * len(SETS)), (98, 101, 112, 255)); ico = icons()
    for r, col in enumerate(SETS.values()):
        for i, (y, p, pose) in enumerate(views):
            im = draw(col, mat, gray, y, p, scale, pose, size=(42, 48), centre=5); sheet.paste(im, (i * w, r * h), im)
        for i, l in enumerate(ico.values()):
            im = icon(l, col).resize((16 * k, 16 * k), 0); sheet.paste(im, (w * len(views), r * h + (h - 76 * k) // 2 + i * 20 * k), im)
    sheet.convert("RGB").save(path)

if __name__ == "__main__":
    mat, gray = build(); bad = check(); write(mat, gray)
    print({p: sum(c.piece == p for c in CUBES) for p in ("head", "chest", "legs", "feet")}, "cubes,", bad, "warnings")
    if len(sys.argv) > 1: preview(sys.argv[1], mat, gray, int(sys.argv[2]) if len(sys.argv) > 2 else 9)
