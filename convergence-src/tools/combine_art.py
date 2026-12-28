#!/usr/bin/env python3
"""The combine mod's looks: draws every texture and turns each weapon picture into a model with real thickness.
usage: python tools/combine_art.py [preview folder]   (from convergence-src)
A weapon is drawn along its diagonal: u runs from the grip (0) to the tip, v across it, positive towards the upper left.
Each part has a material (a ramp of a few shades), a shade and a thickness; the thickness becomes the model."""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "combine/res/assets/combine")
DATA = json.load(open(os.path.join(ROOT, "combine/res/combine_fusions.json"), encoding="utf-8"))
R2 = math.sqrt(2)

# ---------------------------------------------------------------- shades, dark to light (Ashen's own where it has the material)
RAMP = {k: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in v.split()] for k, v in {
    "steel": "2a292c 444343 5a5858 747472 8f948e b0b7ae d2d6cb",
    "dark": "0d0d14 1f1d29 2d2836 3c3340 51464f 6b6166 8d8385",
    "bone": "3b3026 65563f 8a7755 ab9870 c9b98f e2d6b2 f2ebd2",
    "gold": "57290f 8f5724 b88440 cfa85b e6d687 f5f2d0",
    "brass": "51322b 7c5543 926d4f ab8c5d cbae70 e2d8a8",
    "copper": "682a19 8e4929 a25c36 bc7f4c ca965b e2bd86",
    "wood": "261f1c 332722 45352a 664e38 805f41 a07c55",
    "leather": "2a1714 42241d 5c3428 784835 946048",
    "void": "150e24 2a1d47 432e73 6549a3 8f6fca bb9ce6 e4d3fa",
    "ember": "3f0f0a 74200f ab4117 d56c28 efa04a fad68c fff3cf",
    "frost": "22384a 44667a 6897a8 94bdc6 bcdbdb e2f0ee",
    "blood": "24070c 47060f 74101a a22830 c8504c e8948a",
    "soul": "0f2c2c 1c5350 2f7f78 57ae9f 90d6c4 d4f3e6",
    "green": "1c2814 33481f 4f6b2c 749142 a0b868 d3dea0",
    "stone": "27211d 40362f 5c5046 7a6c60 998b7d b9ad9f",
    "sea": "101d2b 203a50 325c78 4c859f 7ab0c2 bcdfe4",
    "storm": "26313a 465a6c 6f8ea4 a0c3d3 d2e8ee f6fcfb",
    "light": "5c4c2e 927b48 c8ae70 e8d796 f7eec6 fffbe9",
    "pearl": "4a4658 77718c a49dbb cdc6df ebe5f5 ffffff",
}.items()}


class Art:
    """One picture. Later parts lie over earlier ones."""
    def __init__(s, size=32, flat=False, zoom=1):
        s.n = size
        y, x = np.mgrid[0:size, 0:size]
        x, y = x + .5, size - y - .5
        s.x, s.y = x, y
        k = size / 32 * zoom  # everything is given for a 32 picture; zoom < 1 makes room at the tip
        s.u, s.v = (x / k, (y - size / 2) / k) if flat else ((x + y) / R2 / k, (y - x) / R2 / k)
        s.mat = np.full((size, size), "", dtype=object)
        s.shade, s.thick, s.part = np.zeros((size, size)), np.zeros((size, size)), np.zeros((size, size), int)
        s.lit, s.count = np.zeros((size, size), bool), 0

    def put(s, mask, mat, shade, thick, lit=False):
        s.count += 1
        s.mat[mask] = mat; s.lit[mask] = lit; s.part[mask] = s.count; s.thick[mask] = thick
        s.shade[mask] = np.broadcast_to(shade, mask.shape)[mask]

    # ---- parts
    def blade(s, pts, mat, thick=1.2, bend=lambda u: 0 * u, teeth=None, core=None, corew=.8, edge=.92, lit=False, lo=.36, hi=.66, notch=None):
        """pts: (u, upper half width, lower half width). core: material of the groove down the middle, or "" for a shadow."""
        u, v = s.u, s.v - bend(s.u)
        us, a, b = zip(*pts)
        up, dn = np.interp(u, us, a), np.interp(u, us, b)
        if teeth: up = up - teeth[0] * ((u / teeth[1]) % 1); dn = dn - (teeth[2] if len(teeth) > 2 else 0) * ((u / teeth[1]) % 1)
        inside = (u >= us[0]) & (u <= us[-1]) & (v <= up) & (v >= -dn)
        if notch is not None: inside &= ~notch(u, v)
        sh = np.where(v >= 0, hi, lo) + .10 * (u - us[0]) / (us[-1] - us[0])
        sh = np.where((v > up - 1.15) & (up > 1.4), edge, sh); sh = np.where((v < -dn + 1.05) & (dn > 1.4), min(1, lo + .3), sh)
        s.put(inside, mat, sh, thick, lit)
        if core is not None:
            g = inside & (np.abs(v) < corew) & (u < us[-1] - 5) & (np.minimum(up, dn) > corew + .9)
            if core == "": s.shade[g] = .12
            else: s.put(g, core, np.where(v > 0, .95, .68), thick + .5, True)
        return s

    def rod(s, u0, u1, w, mat, thick=1.8, bend=lambda u: 0 * u, wrap=None, lit=False, v0=0):
        u, v = s.u, s.v - bend(s.u) - v0
        m = (u >= u0) & (u <= u1) & (np.abs(v) <= w)
        sh = .5 + .32 * v / max(w, .1)
        s.put(m, mat, sh, thick, lit)
        if wrap:
            w1 = m & (((u + v * .8) % 2.9) < 1.3)
            s.put(w1, wrap, sh[...] + .1, thick + .3)
        return s

    def poly(s, pts, mat, shade=.5, thick=2, lit=False, light=True):
        """pts: corners in (u, v)."""
        u, v = s.u, s.v
        inside = np.zeros(u.shape, bool)
        for (ax, ay), (bx, by) in zip(pts, pts[1:] + pts[:1]):
            c = (ay > v) != (by > v)
            with np.errstate(divide="ignore", invalid="ignore"): inside ^= c & (u < (bx - ax) * (v - ay) / ((by - ay) or 1e-9) + ax)
        vs = [p[1] for p in pts]; us = [p[0] for p in pts]
        g = ((v - min(vs)) / (max(vs) - min(vs)) - .5) * .36 + ((u - min(us)) / (max(us) - min(us)) - .5) * .12 if light else 0
        s.put(inside, mat, shade + g, thick, lit)
        return s

    def disc(s, u, v, r, mat, shade=.55, thick=2.4, lit=False, hole=0, ry=None):
        d = np.hypot(s.u - u, (s.v - v) * (r / ry if ry else 1))
        s.put((d <= r) & (d >= hole), mat, shade + .34 * (s.v - v) / r + .10 * (s.u - u) / r, thick, lit)
        return s

    def gem(s, u, v, r, mat, thick=3.2):
        a, b = np.abs(s.u - u), np.abs(s.v - v)
        s.put(a + b <= r, mat, np.where(s.v - v > 0, .95, .62) - np.where(s.u - u < 0, .16, 0), thick, True)
        return s

    def arc(s, cu, cv, r, w, a0, a1, mat, thick=1.6, taper=True, shade=.5, lit=False, edge=True, blunt=0):
        """A sickle: center, radius of the outer edge, width in the middle, angles in degrees (0 = towards the tip, 90 = upper left)."""
        du, dv = s.u - cu, s.v - cv
        d, ang = np.hypot(du, dv), np.degrees(np.arctan2(dv, du))
        for _ in range(2): ang = np.where(ang < min(a0, a1), ang + 360, ang)
        t = (ang - a0) / (a1 - a0)
        ok = (t >= 0) & (t <= 1)
        tt = np.clip(t, 0, 1)
        ww = w * (np.sqrt(np.clip(1 - np.maximum(0, tt - blunt) / (1 - blunt), 0, 1)) if taper == "end" else np.sin(np.pi * tt) ** .7 if taper else 1)
        m = ok & (d <= r) & (d >= r - ww)
        sh = shade + .22 * (d - (r - ww / 2)) / max(w, .1) + .14 * np.sign(dv)
        if edge: sh = np.where(d < r - ww + 1.1, .95, sh)
        s.put(m, mat, sh, thick, lit)
        return s

    # ---- finish
    def image(s):
        n, out = s.n, np.zeros((s.n, s.n, 4), np.uint8)
        full = s.mat != ""
        pad = np.pad(full, 1)
        rim = full & ~(pad[:-2, 1:-1] & pad[2:, 1:-1] & pad[1:-1, :-2] & pad[1:-1, 2:])
        pt = np.pad(s.thick, 1)
        def run(axis):  # how many pixels in a row the picture is wide here
            f = full if axis else full.T
            o = np.zeros(f.shape, int)
            for j, line in enumerate(f):
                i = 0
                while i < len(line):
                    k = i
                    while k < len(line) and line[k]: k += 1
                    o[j, i:k] = k - i; i = max(k, i + 1)
            return o if axis else o.T
        slim = np.minimum(run(1), run(0)) <= 3  # a thin horn or rod would be nothing but outline
        for y, x in zip(*np.nonzero(full)):
            ramp = RAMP[s.mat[y, x]]
            k = len(ramp) - 1
            i = 1 + int(round(min(1, max(0, s.shade[y, x])) * (k - 1)))
            if rim[y, x] and slim[y, x] and not s.lit[y, x]: i = max(1, i - 1) if not pad[y, x + 1] or not pad[y + 1, x] else min(1, i - 1)
            elif rim[y, x]: i = max(1, i - 2) if s.lit[y, x] else (1 if s.shade[y, x] > .85 and (not pad[y, x + 1] or not pad[y + 1, x]) else 0)
            elif not s.lit[y, x]:
                over = max(pt[y, x + 1], pt[y + 1, x])   # something thicker above or to the left throws a shadow
                if over > s.thick[y, x] + .25: i = max(0, i - 2)
            out[y, x] = (*ramp[i], 255)
        return out


# ---------------------------------------------------------------- the weapons
def grip(a, u0, u1, mat="leather", wrap="wood", w=1.25): return a.rod(u0, u1, w, mat, 2.0, wrap=wrap)

def gravewarden(a):
    grip(a, 3, 12, "dark", "leather")
    a.disc(3.6, 0, 2.6, "bone", .6, 3)
    a.blade([(13, 2.6, 2.6), (20, 2.2, 2.2), (24, 2.8, 2.8), (36, 2.3, 2.3), (43.5, 0, 0)], "steel", 1.3, core="soul", corew=.75)
    for i, w in enumerate((8.2, 6.2, 4.2)):  # ribs
        for k in (1, -1): a.arc(10.5 + i * 2.6, 0, w, 1.7, 90 * k, 12 * k, "bone", 1.9, "end", .55, edge=False)
    a.disc(12.6, 0, 2.5, "bone", .62, 3.2).gem(12.6, 0, 1.5, "soul")

def marrowmaw(a):
    a.rod(1.5, 38, 1.35, "bone", 2.2); a.rod(4, 13, 1.45, "leather", 2.5, wrap="dark")
    a.disc(2.8, 0, 2.2, "bone", .6, 3)
    a.arc(29.5, -3.5, 16.2, 12.4, 122, 54, "steel", 1.5, False, .4, edge=False)
    for i in range(7):  # teeth along the edge
        t = math.radians(124 - i * 12); c, d = math.cos(t), math.sin(t)
        p = lambda r, o: (29.5 + c * r - d * o, -3.5 + d * r + c * o)
        a.poly([p(14.6, -1.7), p(18.6, .6), p(14.6, 1.7)], "bone", .8, 2)
    a.arc(29.5, -3.5, 13.4, 1.5, 116, 60, "blood", 2.2, False, .85, True, False)
    a.poly([(27, -1), (34.5, -1), (37, -8), (32, -5), (26, -8)], "bone", .55, 1.8)
    a.disc(31, 0, 3.3, "dark", .5, 3.4).gem(31, 0, 2.3, "blood", 3.9)
    a.poly([(37, -1.6), (43, 0), (37, 1.6)], "bone", .7, 1.6)

def cinderjaw(a):
    grip(a, 3, 11.5)
    a.gem(3.4, 0, 2.3, "ember", 2.6)
    b = lambda u: .055 * np.maximum(0, u - 14) ** 1.55 * .5
    a.blade([(13, 2.4, 3.0), (22, 3.0, 3.8), (33, 3.6, 4.6), (38, 2.6, 3.2), (43, 0, 0)], "dark", 1.4, b, (0, 3.6, 1.9), "ember", .9, edge=.8)
    a.poly([(11, 5.5), (15.5, 7.5), (14.5, 2), (14.5, -2), (15.5, -7.5), (11, -5.5), (12, 0)], "copper", .55, 2.6)
    a.gem(13, 0, 2, "ember")

def rimefang(a):
    grip(a, 2.5, 12, "dark", "sea")
    a.disc(3, 0, 2.2, "steel", .5, 2.8)
    a.blade([(13, 3.2, 3.2), (17, 4.4, 3.8), (21, 3.2, 3.2), (28, 4.6, 4.2), (36, 3.2, 3.0), (44, 0, 0)], "frost", 1.5, core="", corew=.7)
    a.poly([(20, .6), (32, .4), (26, 2.6)], "frost", .95, 1.9, light=False); a.poly([(26, -.6), (38, -.4), (31, -2.4)], "frost", .15, 1.7, light=False)
    for k in (1, -1): a.arc(19.5, 0, 9.6, 3.2, 180 * k, 112 * k, "steel", 2.6, "end", .55, edge=False, blunt=.2)
    a.gem(13, 0, 1.9, "frost")

def bloodrite(a):
    grip(a, 4, 12.5, "leather", "blood")
    a.gem(3.4, 0, 1.9, "blood", 2.6)
    wave = lambda u: .95 * np.sin((u - 14) * .55)
    a.blade([(13, 2.4, 2.4), (18, 3.2, 3.2), (34, 2.5, 2.5), (43, 0, 0)], "steel", 1.2, wave, core="blood", corew=.65)
    for k in (1, -1): a.arc(15.6, 4.6 * k, 4.4, 1.9, 200 if k > 0 else 160, 20 if k > 0 else 340, "gold", 2, "end", .55, edge=False)
    a.disc(13, 0, 2.5, "gold", .55, 3).gem(13, 0, 1.7, "blood")

def spellrender(a):
    grip(a, 3, 12, "dark", "void", 1.1)
    a.disc(3, 0, 1.9, "gold", .55, 2.6)
    a.blade([(14, 1.5, 1.5), (19, 2.2, 2.2), (37, 1.5, 1.5), (44, 0, 0)], "pearl", 1.1, core="void", corew=.62)
    for k in (1, -1):
        a.blade([(16, .9, .9), (24, 1.2, 1.2), (31, 0, 0)], "void", 1.0, lambda u, k=k: k * (4.4 - .012 * (u - 22) ** 2), lit=True)
        a.poly([(11.5, 0), (15, 5.8 * k), (18.5, 5.4 * k), (14.5, 1 * k)], "gold", .55, 2.2)
    a.gem(13, 0, 2.3, "void")

def galepiercer(a):
    a.rod(1.5, 33, 1.0, "wood", 1.8); a.rod(10, 17, 1.15, "leather", 2.1, wrap="gold")
    a.gem(2, 0, 1.6, "storm", 2.2)
    a.blade([(31, 1.4, 1.4), (34.5, 3.3, 3.3), (44.5, 0, 0)], "brass", 1.4, core="storm", corew=.7)
    for k in (1, -1):
        a.arc(30, 0, 7.4, 1.8, 100 * k, 8 * k, "gold", 1.7, "end", .6, edge=False)
        a.arc(26.5, 0, 5.2, 1.5, 104 * k, 20 * k, "bone", 1.6, "end", .6, edge=False)
    a.disc(30.5, 0, 2, "gold", .6, 2.8).gem(30.5, 0, 1.4, "storm")

def worldroot(a):
    bend = lambda u: .6 * np.sin(u * .34)
    a.rod(2, 40, 1.5, "wood", 2.4, bend); a.rod(5, 12, 1.65, "leather", 2.8, bend, "green")
    a.poly([(27, 11.5), (36, 12.5), (39, 9), (39, -9), (36, -12.5), (27, -11.5), (25.5, -8), (25.5, 8)], "stone", .5, 5)
    a.poly([(27.5, 8.4), (37.4, 8.4), (37.4, 6.2), (27.5, 6.2)], "wood", .6, 5.8); a.poly([(27.5, -8.4), (37.4, -8.4), (37.4, -6.2), (27.5, -6.2)], "wood", .45, 5.8)
    for c, d, r, q in ((26, 3, 5, 1), (37, -2, 5, -1)): a.arc(c, d, r, 1.3, 170 * q, 10 * q, "green", 5.6, True, .7, edge=False)
    a.gem(32.4, 0, 3.4, "green", 6.4)
    a.poly([(39, 2), (43.5, 0), (39, -2)], "wood", .55, 2.6)
    a.disc(2.6, .4, 2, "wood", .5, 3)

def riftreaper(a):
    bend = lambda u: .9 * np.sin((u - 4) * .16)
    a.rod(1.5, 39, 1.1, "dark", 1.9, bend); a.rod(9, 15, 1.25, "leather", 2.2, bend, "void"); a.rod(22, 26, 1.25, "leather", 2.2, bend, "void")
    a.arc(24, -2, 19, 7.6, 14, 122, "void", 1.4, "end", .4, blunt=.2)
    a.arc(24, -2, 19.6, 1.7, 16, 108, "dark", 2.0, "end", .7, edge=False)
    a.poly([(37, -1.8), (43.5, -5.4), (41.4, 0), (45, 4.6), (37, 4.6)], "dark", .6, 2.4)
    a.gem(39.4, 1, 2.3, "void", 3)
    a.poly([(1, 0), (4, 1.8), (5.5, 0), (4, -1.8)], "steel", .6, 2.2)

def undertow(a, metal="steel", trim="copper", glow="sea", big=0):
    a.rod(4, 36, 1.45, metal, 2.4); a.rod(7, 15, 1.6, "leather", 2.7, wrap=trim)
    a.disc(3.6, 0, 3.4, trim, .55, 2, hole=1.7)
    for k in (1, -1):
        a.arc(25.5 - big, 0, 14.6 + big, 4.2, 4 * k, 92 * k, metal, 2.6, False, .5, edge=False)
        t = 14 + big
        a.poly([(21, (t + 2.6) * k), (28.6, (t - .4) * k), (27.4, (t - 7.2) * k), (23.6, (t - 4) * k)], trim, .55, 3)
    a.poly([(35, 3.4), (43.5, 0), (35, -3.4)], metal, .6, 3)
    a.poly([(20.5, 6), (23.3, 6), (23.3, -6), (20.5, -6)], trim, .55, 3)
    a.gem(36.4, 0, 2.7, glow, 3.8)

def echostring(a, limb="wood", trim="soul", metal="bone", n=0):
    pass  # see bow()

# ---- second step
def pyre_sovereign(a):
    grip(a, 2, 11.5, "leather", "gold", 1.4)
    a.gem(2.8, 0, 2.6, "ember", 3)
    a.blade([(12, 3.2, 3.2), (18, 3.2, 3.2), (25, 4.4, 4.4), (33, 3.6, 3.6), (44.5, 0, 0)], "ember", 1.3, lambda u: .5 * np.sin(u * .8), (1.6, 4.4, 1.6), None, lit=True, lo=.42, hi=.6)
    a.blade([(12, 2.2, 2.2), (30, 1.9, 1.9), (41, 0, 0)], "dark", 2.2, core="gold", corew=.6, edge=.75)
    for k in (1, -1):
        a.poly([(10, 0), (11, 5.5 * k), (17.6, 11 * k), (15.4, 5.4 * k), (18, 3.4 * k), (14.4, 0)], "gold", .6, 2.8)
        a.gem(14, 5.2 * k, 1.2, "ember", 3.2)
    a.gem(13, 0, 2.6, "ember", 3.8)

def tempest_crown(a):
    a.rod(1, 34, 1.15, "dark", 2); a.rod(10, 18, 1.3, "leather", 2.3, wrap="storm")
    a.poly([(0.6, 0), (3, 1.9), (5, 0), (3, -1.9)], "gold", .6, 2.4)
    a.blade([(30, 1.6, 1.6), (34, 3.8, 3.8), (36.5, 2.6, 2.6), (45, 0, 0)], "storm", 1.6, core="light", corew=.7)
    for k in (1, -1):
        a.blade([(27, 1.1, 1.1), (33, 1.7, 1.7), (40.5, 0, 0)], "storm", 1.3, lambda u, k=k: k * (6.6 - .035 * (u - 31) ** 2))
        a.arc(27.6, 0, 8.2, 2.1, 96 * k, 6 * k, "gold", 2, "end", .6, edge=False)
        a.poly([(22, 1 * k), (24.6, 1 * k), (28, 5.4 * k), (22.6, 3.4 * k)], "gold", .5, 2)
    a.disc(28.4, 0, 2.7, "gold", .55, 3).gem(28.4, 0, 1.9, "storm", 3.5)

def leviathans_due(a):
    undertow(a, "sea", "gold", "soul", 1.2)
    for k in (1, -1):
        a.arc(26, 0, 18.4, 1.7, 84 * k, 34 * k, "soul", 1.4, True, .8, True, False)
        for i in range(3): a.poly([(37.6 - i * 3.6, (7.4 + i * 3.4) * k), (39.6 - i * 3.6, (11.4 + i * 2.6) * k), (34.6 - i * 3.4, (10 + i * 2.6) * k)], "gold", .6, 1.8)

def soulwinter(a):
    grip(a, 2, 11.5, "dark", "soul", 1.4)
    a.disc(3, 0, 2.7, "bone", .6, 3.2).gem(3, 0, 1.4, "soul", 3.7)
    a.blade([(12.5, 3.6, 3.6), (17, 5.0, 4.4), (20, 3.6, 3.6), (27, 5.4, 5.0), (31, 3.8, 3.8), (36, 3.9, 3.7), (45, 0, 0)], "frost", 1.5, core="soul", corew=.95)
    for i, w in enumerate((10.4, 7.6)):
        for k in (1, -1): a.arc(9.8 + i * 3.4, 0, w, 2, 92 * k, 14 * k, "bone", 2.2, "end", .6, edge=False)
    a.disc(12.6, 0, 3.4, "bone", .6, 3.6)
    for k in (1, -1): a.disc(13.4, 1.35 * k, .95, "soul", .9, 4, True)
    a.poly([(10.4, .7), (11.6, 0), (10.4, -.7)], "dark", .3, 3.8)

def nightfall(a):
    bend = lambda u: 1.0 * np.sin((u - 4) * .16)
    a.rod(1, 40, 1.2, "dark", 2, bend); a.rod(8, 16, 1.35, "leather", 2.3, bend, "blood")
    a.arc(24, -2, 20, 9.2, 12, 130, "dark", 1.5, "end", .45, blunt=.25)
    a.arc(24, -2, 15.6, 1.6, 22, 92, "blood", 2, True, .85, True, False)
    a.arc(24, -2, 20.8, 2, 16, 116, "void", 2, "end", .8, True, False)
    a.arc(30, 2, 14.5, 5.4, -8, -84, "dark", 1.5, "end", .5, blunt=.1)
    a.poly([(36, -3.6), (45.6, -4.4), (42, .6), (45.6, 5.4), (36, 5)], "void", .5, 2.8)
    a.disc(39, .7, 3.1, "dark", .6, 3.2).gem(39, .7, 2.2, "blood", 3.8)
    a.gem(2, 0, 2, "void", 2.6)

def worldbreaker(a):
    a.rod(1.5, 41, 1.7, "dark", 2.6); a.rod(4, 14, 1.85, "leather", 2.9, wrap="bone")
    a.poly([(25, 13.5), (37, 14.5), (40.5, 10), (40.5, -10), (37, -14.5), (25, -13.5), (23, -9), (23, 9)], "stone", .5, 5.6)
    for p in ([(26, 13), (30, 8), (28, 5), (33, 2)], [(38, -12), (34, -8), (36, -5), (32, -2)], [(38, 9), (35, 6), (36, 3)], [(25, -7), (29, -5), (30, -2)]):
        for (x0, y0), (x1, y1) in zip(p, p[1:]):
            d = math.hypot(x1 - x0, y1 - y0); nx, ny = (y1 - y0) / d * .75, -(x1 - x0) / d * .75
            a.poly([(x0 + nx, y0 + ny), (x1 + nx, y1 + ny), (x1 - nx, y1 - ny), (x0 - nx, y0 - ny)], "ember", .75, 5.9, True, False)
    for k in (1, -1):
        for i in range(4): a.poly([(25.4 + i * 3.6, 13.6 * k), (27.2 + i * 3.6, 18 * k), (28.8 + i * 3.6, 13.6 * k)], "bone", .65, 3)
    a.disc(31.8, 0, 4.4, "dark", .5, 6.4).gem(31.8, 0, 3.2, "ember", 7)
    a.poly([(40, 2.6), (45, 0), (40, -2.6)], "bone", .6, 3)
    a.disc(2.4, 0, 2.4, "bone", .6, 3.4)

def confluence(a):
    grip(a, 2, 10.5, "dark", "gold", 1.2)
    a.gem(2.4, 0, 2.2, "pearl", 3)
    pts = [(12, 3.0, 3.0), (16, 3.8, 3.8), (22, 3.0, 3.0), (30, 4.2, 4.2), (36, 3.4, 3.4), (45, 0, 0)]
    a.blade(pts, "pearl", 1.8, core="void", corew=.7, lo=.45, hi=.75)
    # its edges are what the blades it swallowed were made of, one after the other
    us, w, _ = zip(*pts)
    hw = np.interp(a.u, us, w)
    for i, m in enumerate(("ember", "storm", "sea", "frost", "void", "green")):
        lo = 13 + i * 5
        for k in (1, -1):
            band = (a.v * k > hw - 1.7) & (a.v * k <= hw) & (a.u + a.v * k * .8 >= lo) & (a.u + a.v * k * .8 < lo + 5) & (a.u < 45)
            a.put(band, m if k > 0 else ("blood", "sea", "gold", "ember", "frost", "void")[i], np.where(a.v * k > hw - .9, .95, .6), 1.4, True)
    for k in (1, -1):
        a.arc(20.5, 0, 12.4, 3.2, 176 * k, 96 * k, "gold", 2.6, "end", .6, edge=False, blunt=.2)
        a.arc(16.5, 0, 7.4, 2, 170 * k, 84 * k, "dark", 2.4, "end", .7, edge=False)
        a.gem(12, 6.8 * k, 1.5, "storm" if k > 0 else "blood", 3.4)
    a.disc(11.6, 0, 3.6, "gold", .6, 3.4).gem(11.6, 0, 2.7, "void", 4)

# ---------------------------------------------------------------- bows: pull 0 (at rest) to 3
def bow(a, pull, step):
    one = step == 1
    limb, tip, glow, deep = ("wood", "bone", "soul", 9.6) if one else ("pearl", "gold", "light", 11)
    mid, half = 22.6, 18.4 - pull * .7
    deep += pull * .7
    base = -5.4
    f = lambda u: base + deep * (1 - (np.abs(u - mid) / half) ** 1.9)
    nock = [base + .6, base - 2.2, base - 5, base - 7.4][pull]
    for k in (1, -1):  # the string
        x0, y0, x1, y1 = mid + k * (half - .4), base + .4, mid, nock
        d = math.hypot(x1 - x0, y1 - y0); nx, ny = (y1 - y0) / d * .5, -(x1 - x0) / d * .5
        a.poly([(x0 + nx, y0 + ny), (x1 + nx, y1 + ny), (x1 - nx, y1 - ny), (x0 - nx, y0 - ny)], glow, .85, .7, True, False)
    w = np.interp(np.abs(a.u - mid), [0, 5, 12, half], [1.9, 1.5, 1.9, .9])
    v = a.v - f(a.u)
    a.put((np.abs(a.u - mid) <= half) & (np.abs(v) <= w), limb, .55 + .3 * v / w, 1.9)
    for k in (1, -1):
        e = mid + k * half
        a.arc(e - k * 1.6, base + 1.2, 3.4, 1.7, -20 if k > 0 else 200, 120 if k > 0 else 60, tip, 2, "end", .65, edge=False)
        b = mid + k * 9.4; y = float(f(np.array(b)))
        a.poly([(b - k * 2.6, y + 1.4), (b + k * 2.4, y + 4.6 if one else y + 6.2), (b + k * 1.8, y + .4)], tip, .6, 2)
        a.gem(b, y, 1.4 if one else 1.7, glow, 2.8)
    top = float(f(np.array(mid)))
    a.poly([(mid - 3, top + 1.9), (mid + 3, top + 1.9), (mid + 3, top - 1.9), (mid - 3, top - 1.9)], "leather" if one else "gold", .5, 2.6)
    if not one: a.arc(mid, top - 5, 8.6, 1.3, 40, 140, "gold", 2, True, .7, edge=False); a.gem(mid, top + 3.8, 1.5, "light", 3)
    if pull:
        a.poly([(mid + .5, nock), (mid + .5, top + 5.5), (mid - .5, top + 5.5), (mid - .5, nock)], glow, .8, .9, True, False)
        a.poly([(mid + 1.7, top + 4.6), (mid, top + 8), (mid - 1.7, top + 4.6)], tip, .7, 1.2)

# ---------------------------------------------------------------- guns: flat pictures, muzzle to the right. u = x, v = height over the middle
def fusillade(a):
    a.poly([(3, 1.5), (9, 3.6), (9, -1), (6.5, -8.6), (2, -7.4)], "wood", .55, 2.8)
    a.poly([(8, 4.4), (17, 4.4), (17, -2.6), (8, -2.6)], "brass", .55, 4)
    a.poly([(10.5, -2.4), (14.5, -2.4), (13.4, -5), (11, -5)], "dark", .4, 1.4)
    for v in (3.2, .9, -1.4): a.rod(16, 30.4, 1.15, "steel", 2.6, v0=v)
    for u in (19, 26): a.poly([(u, 5.2), (u + 2, 5.2), (u + 2, -3.4), (u, -3.4)], "copper", .55, 4.4)
    a.disc(12.4, 1, 2.9, "copper", .55, 5).gem(12.4, 1, 1.7, "ember", 5.6)
    a.rod(9, 15, .9, "copper", 2, v0=6)
    a.poly([(14, 5), (15.6, 8.6), (17, 8.6), (16.6, 5)], "steel", .6, 1.4)

def doomspeaker(a):
    a.poly([(1.5, 2.8), (8, 4.6), (8, -1.6), (6, -9.4), (1.6, -8.2), (3, -2)], "dark", .5, 3.2)
    a.poly([(7, 6), (19, 6), (21, 3), (19, -4), (7, -4)], "dark", .55, 5)
    a.poly([(8.5, 6), (17, 6), (15, 9), (10.5, 9)], "blood", .5, 3)
    a.rod(18, 31, 1.7, "steel", 3.2, v0=3.2); a.rod(18, 29.4, 2, "dark", 3.8, v0=-1.2)
    for u in (20.6, 24.4, 28): a.rod(u, u + 1.4, 2.2, "gold", 4.2, v0=-1.2)
    a.poly([(28.8, 5.8), (31.4, 6.6), (31.4, -.2), (28.8, .6)], "gold", .6, 3.8)
    a.poly([(10, 4), (18, 4), (18, -2.4), (10, -2.4)], "steel", .35, 5.4)
    for i in range(3): a.poly([(11 + i * 2.5, 3), (12.5 + i * 2.5, 3), (12.5 + i * 2.5, -1.4), (11 + i * 2.5, -1.4)], "ember", .75, 5.8, True, False)
    a.poly([(10.4, -4), (14.4, -4), (14.4, -10), (11.4, -9)], "steel", .5, 2.6)
    a.poly([(19, -3.4), (22.4, -3.4), (20.8, -8)], "blood", .6, 2)

def horizon(a):
    a.poly([(1, 3.6), (8.6, 4.6), (8.4, -1.4), (6, -9.6), (2, -8.4), (3.6, -1.6)], "pearl", .55, 3)
    a.poly([(7, 5.4), (18, 6.4), (22, 2.8), (20, -3), (7, -3)], "pearl", .6, 4.6)
    a.rod(18, 31.6, .95, "gold", 2.8, v0=5); a.rod(18, 31.6, .95, "gold", 2.8, v0=-1.6)
    a.rod(17, 31, 1.35, "light", 1.8, lit=True, v0=1.7)
    for u in (21.5, 26): a.poly([(u, 6.6), (u + 1.5, 6.6), (u + 1.5, -3.2), (u, -3.2)], "gold", .55, 3.6)
    a.arc(19, 1.7, 10.6, 2.3, 60, 152, "pearl", 2.2, "end", .65, edge=False); a.arc(19, 1.7, 8.4, 2, -66, -140, "pearl", 2.2, "end", .5, edge=False)
    a.disc(12.6, 1.6, 3.9, "gold", .6, 5.4).gem(12.6, 1.6, 2.9, "void", 6)
    a.poly([(30, 6.6), (32, 8), (32, 3.6), (30, 4)], "gold", .7, 3.2); a.poly([(30, -3.2), (32, -4.6), (32, -.2), (30, -.6)], "gold", .5, 3.2)

# ---------------------------------------------------------------- accessories: drawn by hand, 16 x 16. A letter is a material, a digit its shade
CURIO = {}
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "combine_curios.py"), encoding="utf-8").read())

# ---------------------------------------------------------------- picture -> model
def boxes(thick, lit):
    """Rectangles of equal thickness, largest first come first served."""
    n = thick.shape[0]
    key = np.round(thick * 10).astype(int) * 2 + lit
    key[thick == 0] = -1
    free, out = key >= 0, []
    for y in range(n):
        x = 0
        while x < n:
            if not free[y, x]: x += 1; continue
            k, best = key[y, x], None
            w = 0
            hmax = n - y
            while x + w < n and free[y, x + w] and key[y, x + w] == k:
                h = 0
                while h < hmax and free[y + h, x + w] and key[y + h, x + w] == k: h += 1
                hmax = h; w += 1
                if best is None or w * hmax > best[0]: best = (w * hmax, w, hmax)
            _, w, h = best
            free[y:y + h, x:x + w] = False
            out.append((x, y, w, h, thick[y, x], bool(lit[y, x])))
            x += w
    return out

def model(art, tex, display, parent=None):
    n, el = art.n, []
    k = 16 / n
    t = np.pad(np.where(art.mat != "", art.thick, 0), 1)
    for x, y, w, h, z, lit in boxes(np.where(art.mat != "", art.thick, 0), art.lit):
        a, b, c, d = x * k, 16 - (y + h) * k, (x + w) * k, 16 - y * k
        uv = lambda *q: [round(i * k, 4) for i in q]
        f = {"north": {"uv": uv(x + w, y, x, y + h), "texture": "#t"}, "south": {"uv": uv(x, y, x + w, y + h), "texture": "#t"}}
        nb = lambda part: part.size and part.min() < z  # hidden behind something at least as thick: no face
        if nb(t[y, x + 1:x + w + 1]): f["up"] = {"uv": uv(x, y, x + w, y + 1), "texture": "#t"}
        if nb(t[y + h + 1, x + 1:x + w + 1]): f["down"] = {"uv": uv(x, y + h - 1, x + w, y + h), "texture": "#t"}
        if nb(t[y + 1:y + h + 1, x]): f["west"] = {"uv": uv(x, y, x + 1, y + h), "texture": "#t"}
        if nb(t[y + 1:y + h + 1, x + w + 1]): f["east"] = {"uv": uv(x + w - 1, y, x + w, y + h), "texture": "#t"}
        e = {"from": [round(a, 4), round(b, 4), round(8 - z / 2 * .75, 4)], "to": [round(c, 4), round(d, 4), round(8 + z / 2 * .75, 4)], "faces": f}
        if lit: e["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        el.append(e)
    return {"textures": {"t": tex, "particle": tex}, "gui_light": "front", "elements": el, "display": display}

ZOOM = {"marrowmaw": .94, "riftreaper": .92, "nightfall": .9, "undertow": .93, "leviathans_due": .9, "worldbreaker": .9, "worldroot": .96, "fusillade": .99, "doomspeaker": .99, "horizon": .98}

def T(r, t, s): return {"rotation": list(r), "translation": list(t), "scale": [s] * 3 if isinstance(s, (int, float)) else list(s)}

def display(kind, big):
    """How it is held. big: size against a vanilla sword."""
    if kind == "bow":
        return {"thirdperson_righthand": T((-80, 260, -40), (-1, -2, 2.5), .9 * big), "thirdperson_lefthand": T((-80, -280, 40), (-1, -2, 2.5), .9 * big),
                "firstperson_righthand": T((0, -90, 25), (1.13, 3.2, 1.13), round(.6 * big, 3)), "firstperson_lefthand": T((0, 90, -25), (1.13, 3.2, 1.13), round(.6 * big, 3)),
                "ground": T((0, 0, 0), (0, 2, 0), .6), "fixed": T((0, 180, 0), (0, 0, 0), 1), "gui": T((0, 0, 0), (0, 0, 0), 1), "head": T((0, 180, 0), (0, 13, 7), 1)}
    if kind == "gun":
        return {"thirdperson_righthand": T((90, 180, -90), (0, -1.5, -2.5), .85 * big), "thirdperson_lefthand": T((90, 180, 90), (0, -1.5, -2.5), .85 * big),
                "firstperson_righthand": T((0, 90, 0), (-1.5, 2.6, -1.5), .8 * big), "firstperson_lefthand": T((0, 90, 0), (-1.5, 2.6, -1.5), .8 * big),
                "ground": T((0, 0, 0), (0, 2, 0), .6), "fixed": T((0, 180, 0), (0, 0, 0), 1), "gui": T((0, 0, 18), (0, 0, 0), .98), "head": T((0, 180, 0), (0, 13, 7), 1)}
    long = {"spear": 1.45, "scythe": 1.35, "anchor": 1.25, "hammer": 1.25, "axe": 1.1}.get(kind, 1.2) * big
    up = {"spear": 3.4, "scythe": 5.4, "anchor": 5, "hammer": 5, "axe": 4.6}.get(kind, 5.4)
    return {"thirdperson_righthand": T((0, -90, 55), (0, up, .6), round(.85 * long, 3)), "thirdperson_lefthand": T((0, 90, -55), (0, up, .6), round(.85 * long, 3)),
            "firstperson_righthand": T((0, -90, 25), (1.13, 3.6, 1.13), round(.6 * long, 3)), "firstperson_lefthand": T((0, 90, -25), (1.13, 3.6, 1.13), round(.6 * long, 3)),
            "ground": T((0, 0, 0), (0, 2, 0), .6), "fixed": T((0, 180, 0), (0, 0, 0), 1), "gui": T((0, 0, 0), (0, 0, 0), 1), "head": T((0, 180, 0), (0, 13, 7), 1)}


def save(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    if isinstance(obj, dict): open(path, "w", encoding="utf-8", newline="\n").write(json.dumps(obj, separators=(",", ":")))
    else: Image.fromarray(obj).save(path, optimize=True)

def main():
    shots, sizes = {}, {}
    for w in DATA["weapons"]:
        i, kind, step = w["id"], w["kind"], w["step"]
        size = 48 if step == 3 else 32
        disp = display(kind, {1: 1.0, 2: 1.12, 3: 1.2}[step])
        frames = range(4) if kind == "bow" else (0,)
        for f in frames:
            a = Art(size, kind == "gun", ZOOM.get(i, 1))
            if kind == "bow": bow(a, f, step)
            else: globals()[i](a)
            name = i if f == 0 else f"{i}_pull_{f}"
            img = a.image()
            save(f"{RES}/textures/item/{name}.png", img)
            m = model(a, f"combine:item/{name}", disp)
            if kind == "bow" and f == 0:
                m["overrides"] = [{"predicate": p, "model": f"combine:item/{i}_pull_{n}"} for n, p in ((1, {"pulling": 1}), (2, {"pulling": 1, "pull": .65}), (3, {"pulling": 1, "pull": .9}))]
            save(f"{RES}/models/item/{name}.json", m)
            shots[name] = img; sizes[name] = len(m["elements"])
    for c in DATA["curios"]:
        i, img = c["id"], np.zeros((16, 16, 4), np.uint8)
        rows, key = CURIO[i]
        rows = [r for r in rows.strip("\n").split("\n")]
        assert len(rows) == 16 and all(len(r) == 32 for r in rows), (i, [len(r) for r in rows])
        for y, r in enumerate(rows):
            for x in range(16):
                q = r[2 * x:2 * x + 2]
                if q != "..": ramp = RAMP[key[q[0]]]; img[y, x] = (*ramp[min(len(ramp) - 1, int(q[1]))], 255)
        save(f"{RES}/textures/item/{i}.png", img)
        save(f"{RES}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"combine:item/{i}"}})
        shots[i] = img
    # the crystal of shock waves: four gray facets, tinted by the game
    sp = np.zeros((16, 16, 4), np.uint8); sp[..., 3] = 255
    for y in range(16):
        for x in range(16):
            v = (232, 168, 128, 196)[x // 4] + (22 if y < 4 else 0) - (34 if y > 11 else 0) - (26 if x % 4 == 3 else 0)
            sp[y, x, :3] = max(0, min(255, v))
    save(f"{RES}/textures/entity/spike.png", sp)
    if len(sys.argv) > 1: sheet(shots, sys.argv[1])
    print(len(shots), "pictures; boxes per model:", max(sizes.values()), "at most,", sum(sizes.values()) // len(sizes), "on average")

def sheet(shots, out, cell=220):
    os.makedirs(out, exist_ok=True)
    names = list(shots)
    for part in range(0, len(names), 20):
        some = names[part:part + 20]
        s = Image.new("RGB", (5 * cell, 4 * cell), (96, 92, 88))
        d = ImageDraw.Draw(s)
        for i, n in enumerate(some):
            x, y = i % 5 * cell, i // 5 * cell
            d.rectangle([x, y, x + cell - 2, y + cell - 2], fill=(122, 118, 112) if (i + i // 5) % 2 else (70, 68, 66))
            im = Image.fromarray(shots[n]); k = 192 // im.width
            im = im.resize((im.width * k, im.width * k), Image.NEAREST); s.paste(im, (x + 14, y + 8), im)
            sm = Image.fromarray(shots[n]).resize((16, 16), Image.BOX) if shots[n].shape[0] == 48 else Image.fromarray(shots[n])
            d.text((x + 6, y + cell - 16), n, fill=(235, 230, 220))
        s.save(os.path.join(out, f"sheet_{part // 20}.png"))

if __name__ == "__main__":
    main()
