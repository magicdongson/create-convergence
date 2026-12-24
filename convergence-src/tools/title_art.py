#!/usr/bin/env python3
"""Paints the title screen: python3 tools/title_art.py [preview.png]   (needs Pillow and numpy)
Every layer is 920 x 240 art pixels; TitleArt.java moves them against each other. All of it is drawn here, nothing comes from another mod or pack."""
import os, sys, math
import numpy as np
from PIL import Image, ImageDraw
W, H = 920, 240
CX, PX, PY = 460, 516, 112   # middle of the art, middle of the portal: keep in step with TitleArt.java
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "titlescreen", "res", "assets", "convergencetitle", "textures", "gui")
rng = np.random.default_rng(7)
BAYER = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16 - .47
def hx(s): return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))
def new(w=W, h=H): return Image.new("RGBA", (w, h), (0, 0, 0, 0))
def ramp(v, cols):
    """0..1 to a palette, with dithering between neighbours."""
    h, w = v.shape; b = np.tile(BAYER, (h // 4 + 1, w // 4 + 1))[:h, :w]
    i = np.clip(np.round(v * (len(cols) - 1) + b), 0, len(cols) - 1).astype(int)
    return np.array([hx(c) for c in cols], np.uint8)[i]
def noise(n, step, seed):
    r = np.random.default_rng(seed); k = r.random(n // step + 3); x = np.arange(n) / step; i = x.astype(int); f = x - i; f = f * f * (3 - 2 * f)
    return k[i] * (1 - f) + k[i + 1] * f
def noise2(w, h, sx, sy, seed):
    r = np.random.default_rng(seed); k = r.random((h // sy + 3, w // sx + 3)); x = np.arange(w) / sx; y = np.arange(h) / sy
    i, j = x.astype(int), y.astype(int); f = x - i; g = (y - j)[:, None]; f = f * f * (3 - 2 * f); g = g * g * (3 - 2 * g)
    a = k[j][:, i] * (1 - f) + k[j][:, i + 1] * f; b = k[j + 1][:, i] * (1 - f) + k[j + 1][:, i + 1] * f
    return a * (1 - g) + b * g
def ridge(base, amp, seed, steps=(120, 47, 17, 5), w=(1, .5, .22, .08)):
    return base - amp * (sum(a * noise(W, s, seed + s) for s, a in zip(steps, w)) / sum(w) - .5) * 2
def land(top, cols, seed, light=PX, depth=70, tex=.35):
    """Ground below a ridge line, lit from the portal."""
    y = np.arange(H)[:, None]; x = np.arange(W)[None]; d = y - top[None]
    slope = np.gradient(np.convolve(np.pad(top, 4, "edge"), np.ones(9) / 9, "valid")); s = np.where(x < light, slope, -slope) * -1
    v = .55 - d / depth + .5 * s + tex * (noise2(W, H, 9, 3, seed) - .5) + .28 * np.exp(-((x - light) / 150.) ** 2)
    a = np.zeros((H, W, 4), np.uint8); a[..., :3] = ramp(np.clip(v, 0, 1), cols); a[..., 3] = np.where(d >= 0, 255, 0)
    return Image.fromarray(a, "RGBA")
def px(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height: im.putpixel((int(x), int(y)), hx(c) + (255,))
def rect(im, x, y, w, h, c): ImageDraw.Draw(im).rectangle((x, y, x + w - 1, y + h - 1), fill=hx(c) + (255,))

def sky():
    y, x = np.mgrid[0:H, 0:W].astype(float)
    glow = np.exp(-(((x - PX) / 330) ** 2 + ((y - 150) / 74) ** 2))
    cl = noise2(W, H, 90, 11, 3) * .6 + noise2(W, H, 34, 5, 4) * .4
    v = .02 + .56 * (y / 175) ** 1.5 + .42 * glow + np.where(cl > .56, (cl - .56) * 1.1, 0) * (.2 + y / 170)
    im = Image.fromarray(ramp(np.clip(v, 0, 1), ["0d0b1e", "15102b", "1f1638", "2d1c47", "412353", "5c2c5c", "7d385e", "a1495a", "c66353", "e2854f", "f3ad5a", "fbd27d"]), "RGB").convert("RGBA")
    for _ in range(420):
        sx, sy = rng.integers(0, W), int(rng.random() ** 1.6 * 125)
        if v[sy, sx] < .36: px(im, sx, sy, ["5b5480", "8a83ad", "c9c3e6", "fff6dc"][rng.choice(4, p=[.4, .33, .2, .07])])
    d = ImageDraw.Draw(im); mx, my = 434, 27   # moon with a missing bite, on the town's side
    d.ellipse((mx - 13, my - 13, mx + 13, my + 13), fill=hx("e9dcc0")); d.ellipse((mx - 13, my - 13, mx + 10, my + 10), fill=hx("fff3d6"))
    for a, b, r in ((-5, -4, 3), (4, 3, 2), (-3, 6, 1), (6, -5, 1)): d.ellipse((mx + a - r, my + b - r, mx + a + r, my + b + r), fill=hx("d8c6a4"))
    return im

def far():
    im = land(ridge(146, 44, 21), ["2a1b45", "36224f", "472b5a", "5d3664", "7b456b", "9a5a70"], 5, depth=90, tex=.5)
    a = np.array(im); top = ridge(146, 44, 21)                # snow on what is high
    for x in range(W):
        for y in range(int(top[x]), min(H, int(top[x]) + int(max(0, 128 - top[x]) * .5 + 2 * math.sin(x * 1.3)))):
            if a[y, x, 3]: a[y, x, :3] = hx("c79aa6") if (x < PX) == (np.gradient(top)[x] < 0) else hx("8a6488")
    im = Image.fromarray(a, "RGBA")
    for cx, cy, r in ((606, 50, 15), (690, 70, 26), (770, 42, 17), (846, 80, 21)): island(im, cx, cy, r)
    return im
def island(im, cx, cy, r):
    """Floating islands on the magic side."""
    n = noise(2 * r + 3, 4, cx); q = noise(2 * r + 3, 3, cy)
    for i in range(-r, r + 1):
        f = 1 - (i / r) ** 2
        top = cy - int(2 * f + 2 * n[i + r]); bot = cy + int(r * .95 * f ** 1.4 * (.6 + .7 * q[i + r]))
        for y in range(top, bot + 1):
            k = y - top; px(im, cx + i, y, ("8fd0a0" if i < 0 else "5fa58c") if k == 0 else "3f7a72" if k == 1 else ("6d4a7c" if i + (y - cy) * .4 < -r * .15 else "4c3365" if (i * 7 + y * 3) % 5 else "3c2856"))
    if r > 12:
        for t in (-r // 3, r // 4):
            for k in range(7): px(im, cx + t, cy - 3 - k, "3a2748")
            for yy in range(-5, 3):
                for xx in range(-4, 5):
                    if xx * xx + yy * yy * 1.6 < 17: px(im, cx + t + xx, cy - 11 + yy, "e0a2d8" if xx + yy < -2 else "b06fc0" if xx + yy < 2 else "7d4a9c")

def house(im, x, y, w, h, wall, lit, roof=("8c4a3a", "6b3334", "4d2530")):
    rect(im, x, y - h, w, h, wall[0]); rect(im, x + w - max(1, w // 4), y - h, max(1, w // 4), h, wall[1])
    for k in range(0, h, 4): rect(im, x, y - k - 1, w, 1, wall[1])
    o = w // 2 + 2
    for k in range(o):
        rect(im, x - 2 + k, y - h - 1 - k, w + 4 - 2 * k, 1, roof[k % 2 if k < o - 1 else 0]); px(im, x + w + 1 - k, y - h - 1 - k, roof[2])
    for wx, wy in lit: rect(im, x + wx, y - wy, 3, 4, "ffd27a"); px(im, x + wx + 1, y - wy, "fff2c0"); rect(im, x + wx, y - wy + 4, 3, 1, wall[1])
def stack(im, x, y, w, h, c=("9b6a4a", "6e4538", "4c2f30")):
    rect(im, x, y - h, w, h, c[1]); rect(im, x, y - h, max(1, w // 3), h, c[0]); rect(im, x + w - 1, y - h, 1, h, c[2])
    for k in range(3, h, 6): rect(im, x, y - k, w, 1, c[2])
    rect(im, x - 1, y - h - 2, w + 2, 3, "c99a4a"); rect(im, x - 1, y - h, w + 2, 1, "8a5f2c")
WALL = ("a58a74", "715a5c"); BRICK = ("8a5148", "5e353d")
MILL, STACKS = (322, 104), ((257, 104), (268, 113), (368, 121))    # used by TitleArt.java for the sails and the smoke
def town(im, top):
    g = lambda x: int(top[x]) + 3
    stack(im, 254, g(256), 7, g(256) - 106); stack(im, 266, g(268), 5, g(268) - 115); stack(im, 366, g(368), 5, g(368) - 123)
    house(im, 214, g(222), 17, 15, WALL, ((3, 11), (10, 11))); house(im, 238, g(250), 30, 21, BRICK, ((4, 16), (12, 16), (20, 16), (12, 8)), ("5f7f7a", "456464", "2d474d"))
    house(im, 346, g(354), 20, 17, WALL, ((4, 12), (12, 12))); house(im, 376, g(382), 15, 13, BRICK, ((6, 10),)); house(im, 280, g(286), 16, 13, WALL, ((6, 10),))
    x, y = MILL; b = g(x)                                     # windmill
    for yy in range(y - 6, b):
        w = 7 + (yy - y + 6) * 5 // (b - y + 6); rect(im, x - w, yy, 2 * w + 1, 1, "b9a48a" if yy % 5 else "8d7768"); rect(im, x + w - w // 2, yy, w // 2 + 1, 1, "84707a" if yy % 5 else "665560")
    for k in range(9): rect(im, x - 9 + k, y - 7 - k, 19 - 2 * k, 1, "8c4a3a" if k % 2 else "a05a40")
    rect(im, x - 2, b - 9, 5, 9, "4a2f2c"); rect(im, x - 4, y + 17, 3, 4, "ffd27a"); rect(im, x + 3, y + 28, 3, 4, "ffd27a")
def spire(im, x, b, w, h, lit):
    c = ("7f72a6", "5b4d86", "40346a")
    for yy in range(b - h, b):
        ww = w + (1 if yy > b - 5 else 0); rect(im, x - ww, yy, 2 * ww + 1, 1, c[1] if (yy + x) % 6 else c[2]); rect(im, x - ww, yy, max(1, ww // 2), 1, c[0]); rect(im, x + ww, yy, 1, 1, c[2])
    rect(im, x - w - 2, b - h - 1, 2 * w + 5, 2, "c99a4a")
    r = int(w * 3.2)
    for k in range(r): ww = int((w + 2) * (1 - k / r) ** 1.15); rect(im, x - ww, b - h - 2 - k, 2 * ww + 1, 1, "3f6f8f"); rect(im, x, b - h - 2 - k, ww + 1, 1, "2c4a72")
    px(im, x, b - h - 3 - r, "ffe08a"); px(im, x, b - h - 4 - r, "ffe08a")
    for wy in lit: rect(im, x - 1, b - wy, 2, 4, "9ff3e6"); px(im, x - 1, b - wy, "e6fffa")
def crystal(im, x, b, h, w, c=("f0b8ff", "c06ae8", "7a3fb8")):
    for k in range(h):
        ww = w if k < h * .6 else max(0, int(w * (h - k) / (h * .4))); xx = x + k // 5
        rect(im, xx - ww, b - k, 2 * ww + 1, 1, c[1]); rect(im, xx - ww, b - k, max(1, ww), 1, c[0]); px(im, xx + ww, b - k, c[2])
def tree(im, x, b, r, c):
    for k in range(r + 4): rect(im, x - 1, b - k, 3 if k < 4 else 2, 1, "3d2836")
    for yy in range(-r, r + 1):
        for xx in range(-int(r * 1.2), int(r * 1.2) + 1):
            e = (xx / 1.2) ** 2 + yy * yy; n = ((xx * 13 + yy * 7 + x) % 11) / 11
            if e < r * r * (.72 + .35 * n): px(im, x + xx, b - r - 4 + yy, c[0] if xx * .5 + yy + 3 * n < -r * .4 else c[1] if xx * .5 + yy + 3 * n < r * .35 else c[2])
GREEN = ("7fae62", "4b7d50", "2f5548"); PINK = ("f2a7dc", "c066bd", "81409a"); TEAL = ("7fe0cc", "3f9c9c", "286a7c"); AMBER = ("f0b056", "c4743c", "8a4a3a")
def mid():
    top = ridge(168, 20, 57); x = np.arange(W)
    top += 10 * np.exp(-((x - 300) / 60.) ** 2) * -1 + -9 * np.exp(-((x - 640) / 50.) ** 2)
    im = new(); t = [int(v) + 3 for v in top]
    town(im, top)
    spire(im, 636, t[636], 8, 52, (44, 28, 14)); spire(im, 620, t[620], 5, 32, (24,)); spire(im, 653, t[653], 5, 40, (32, 16)); spire(im, 772, t[772], 6, 34, (24,)); spire(im, 784, t[784], 4, 22, (14,))
    for q, h, w in ((602, 20, 3), (596, 12, 2), (690, 26, 3), (698, 16, 2), (684, 12, 2), (830, 22, 3), (838, 13, 2)): crystal(im, q, t[q], h, w)
    for q, r in ((588, 7), (670, 9), (716, 11), (734, 8), (752, 9), (806, 9), (856, 11), (874, 8), (900, 10)): tree(im, q, t[q], r, PINK if q % 3 else TEAL)
    for q, r in ((20, 11), (46, 8), (78, 12), (104, 9), (140, 11), (166, 8), (196, 9), (302, 7), (402, 9), (422, 7)): tree(im, q, t[q], r, AMBER if q % 4 == 0 else GREEN)
    im.alpha_composite(land(top, ["1c1c33", "25283f", "30384a", "3f4d52", "566755", "7d845a", "ac9c62"], 9, depth=60))
    return im

def hill():
    """The near hill with the frame of the portal and the path to it."""
    x = np.arange(W); top = ridge(206, 9, 88) - 21 * np.exp(-((x - PX) / 95.) ** 4)
    flat = np.exp(-((x - PX) / 46.) ** 8); top = top * (1 - flat) + 178 * flat
    im = new(); d = ImageDraw.Draw(im)
    for s in (-1, 1):                                          # two stone piers with brass bands
        for k, (w, c0, c1) in enumerate(((13, "6f6a72", "4b4754"), (11, "7d7780", "55505d"))):
            a = PX + s * 57 - w // 2; rect(im, a, 118 + k * 0, w, 64, c1); rect(im, a, 118, w // 2, 64, c0)
        for yy in range(122, 180, 8): rect(im, PX + s * 57 - 5, yy, 11, 1, "3b3745"); px(im, PX + s * 57 - 2 + (yy // 8 % 2) * 4, yy + 4, "3b3745")
        for yy in (116, 146, 174): rect(im, PX + s * 57 - 7, yy, 15, 4, "c99a4a"); rect(im, PX + s * 57 - 7, yy, 15, 1, "ffe39a"); rect(im, PX + s * 57 - 7, yy + 3, 15, 1, "7d5325")
        rect(im, PX + s * 57 - 2, 107, 5, 9, "3b3745"); rect(im, PX + s * 57 - 1, 108, 3, 6, "ffcf6a"); rect(im, PX + s * 57 - 3, 105, 7, 2, "c99a4a")
    g = land(top, ["10101f", "181a2b", "212838", "2d3a41", "3f5146", "5d6b4b", "8a8752", "b9a562"], 14, depth=58)
    im.alpha_composite(g)
    for yy in range(179, H):                                   # path
        k = yy - 179; c = PX - k * 1.15 + 5 * math.sin(k / 13); w = 13 + k * .33
        for xx in range(int(c - w), int(c + w)):
            n = int(rng.integers(0, 13))
            if abs(xx - c) < w - (n % 4) and yy >= top[min(W - 1, max(0, xx))]: px(im, xx, yy, "a8895e" if n < 3 and k < 30 else "846a58" if n < 7 else "664f50" if k < 40 else "4a3a45")
    for _ in range(150):
        q = int(rng.integers(0, W)); yy = int(top[q] + rng.random() * 40)
        if abs(q - PX) > 62 and yy < H: px(im, q, yy, ["e0b84f", "d86a8c", "8fd0a0", "9a7be0"][rng.integers(0, 4)])
    return im

def front():
    im = new(); x = np.arange(W); top = 234 - 16 * (noise(W, 60, 301) * .7 + noise(W, 13, 302) * .3) - 20 * np.exp(-((x - 90) / 120.) ** 2) - 18 * np.exp(-((x - 850) / 100.) ** 2) - 10 * np.exp(-((x - 300) / 60.) ** 2)
    for q in range(W):
        rect(im, q, int(top[q]), 1, H - int(top[q]), "0a0914")
        if q % 2 == 0:
            h = int(3 + 7 * rng.random() ** 2); lean = rng.choice([-1, 0, 1])
            for k in range(h): px(im, q + lean * (k // 3), int(top[q]) - k, "0a0914" if k < h - 1 else "1b1a2e")
    for q, s, h in ((64, 1, 34), (118, -1, 26), (170, 1, 22), (338, -1, 20), (760, 1, 22), (814, -1, 30), (868, 1, 36), (902, -1, 24)):   # ferns
        b = int(top[q])
        for a in range(-3, 4):
            for k in range(h):
                f = k / h; xx = q + a * 5.2 * f ** 1.1 * (h / 24); yy = b - h * (f - .45 * f * f * abs(a) / 2.2) * (1 - .06 * abs(a))
                px(im, xx, yy, "0a0914")
                if k % 2 and .15 < f < .95:
                    for l in range(int(1 + 4 * (1 - f))): px(im, xx + l, yy + l * .5, "0a0914"); px(im, xx - l, yy + l * .5, "0a0914")
    return im

def gear():
    """The turning ring, twelve steps from one tooth to the next, and the light in it."""
    S, N, T, k = 128, 12, 24, 4; sheet = Image.new("RGBA", (S * 4, S * 3)); c = S / 2 - .5
    y, x = (np.mgrid[0:S * k, 0:S * k] + .5) / k - S / 2; r = np.hypot(x, y); t = np.arctan2(y, x)
    for n in range(N):
        a = (t - 2 * math.pi / T * n / N) % (2 * math.pi); f = (a * T / (2 * math.pi)) % 1
        tooth = np.abs(f - .5) < .25 - .018 * np.maximum(0, r - 54); solid = ((r < 54) | ((r < 61) & tooth)) & (r > 40)
        v = .5 - .32 * (x + 1.5 * y) / r * np.where(r > 48, 1, .4); v = np.where((r > 52.2) & (r < 54), v + .2, v); v = np.where((r > 40) & (r < 42), .16 - .1 * y / r, v)
        groove = (np.abs(r - 47.5) < 3.4) & (np.abs(((a * 12 / (2 * math.pi)) % 1) - .5) > .16); v = np.where(groove, .1 + .05 * (x + y) / r, v)
        rivet = (np.abs(((a * 12 / (2 * math.pi)) % 1) - .5) < .055) & (np.abs(r - 47.5) < 1.6); v = np.where(rivet, .98, v)
        ka = lambda m: m.reshape(S, k, S, k).mean((1, 3)); al = ka(solid.astype(float)); vv = ka(np.where(solid, v, 0)) / np.maximum(al, .01)
        im = np.zeros((S, S, 4), np.uint8); im[..., :3] = ramp(np.clip(vv, 0, 1), ["2c1a1c", "4d2c20", "754723", "9c682b", "c48c3a", "e2b354", "f6d780", "fff3c4"]); im[..., 3] = np.where(al > .5, 255, 0)
        o = im[..., 3] > 0; e = np.zeros_like(o); e[1:] |= o[:-1]; e[:-1] |= o[1:]; e[:, 1:] |= o[:, :-1]; e[:, :-1] |= o[:, 1:]; im[e & ~o] = hx("170f18") + (255,)
        sheet.paste(Image.fromarray(im, "RGBA"), (n % 4 * S, n // 4 * S))
    return sheet
def vortex():
    """Four colours running into one point, sixteen steps."""
    S, N = 84, 16; sheet = Image.new("RGBA", (S * 4, S * 4)); y, x = np.mgrid[0:S, 0:S] - S / 2 + .5; r = np.hypot(x, y); t = np.arctan2(y, x); R = 41.5
    base = [("2a1420", "7a3f22", "dd9a3e", "ffe08a"), ("1c1236", "54309a", "a86cf0", "e6c6ff"), ("10242a", "24685a", "5fc88a", "c8ffc8"), ("2c1420", "8a3436", "f07a4e", "ffd0a0")]
    for n in range(N):
        im = np.zeros((S, S, 4), np.uint8); u = (t / (2 * math.pi) + .62 * np.log(np.maximum(r, 1.5) / R) - n / N / 4 * 1) % 1
        arm = (u * 4).astype(int) % 4; f = (u * 4) % 1; v = np.sin(math.pi * f) ** 1.3 * (.55 + .3 * np.sin(r * .55 + n / N * 2 * math.pi)) + .1
        for q in range(4): m = arm == q; im[m, :3] = ramp(np.clip(v, 0, 1), base[(q + 0) % 4])[m]
        core = np.clip(1.25 - r / 15, 0, 1); b = np.tile(BAYER, (S // 4 + 1, S // 4 + 1))[:S, :S]
        for lim, c in ((.12, "ff9fe0"), (.4, "ffd2f0"), (.66, "fffaf0")): im[core + b * .3 > lim, :3] = hx(c)
        im[..., 3] = np.where(r < R, 255, 0); sheet.paste(Image.fromarray(im, "RGBA"), (n % 4 * S, n // 4 * S))
    return sheet
def sails():
    S, N = 64, 12; sheet = Image.new("RGBA", (S * 4, S * 3))
    for n in range(N):
        im = new(S, S); c = S // 2
        for q in range(4):
            a = math.pi / 2 * (q + n / N); ux, uy = math.cos(a), math.sin(a)
            for k in np.arange(0, 28, .4):
                for l in np.arange(0, 7.5, .4):
                    if k > 6 or l < 1: px(im, c + ux * k - uy * l, c + uy * k + ux * l, "5d3b33" if l < 1 else "f1e2c4" if (int(k) % 6 and l < 6.4) else "a98a70")
        rect(im, c - 2, c - 2, 4, 4, "c99a4a"); rect(im, c - 1, c - 1, 2, 2, "ffe39a"); sheet.paste(im, (n % 4 * S, n // 4 * S))
    return sheet
def cog():
    """The small cog on the big buttons, eight steps."""
    S, k = 16, 6; sheet = Image.new("RGBA", (S * 4, S * 2)); y, x = (np.mgrid[0:S * k, 0:S * k] + .5) / k - S / 2; r = np.hypot(x, y); t = np.arctan2(y, x)
    for n in range(8):
        f = (t * 8 / (2 * math.pi) - n / 8) % 1; solid = ((r < 5.2) | ((r < 7.4) & (np.abs(f - .5) < .27))) & (r > 2)
        ka = lambda m: m.reshape(S, k, S, k).mean((1, 3)); al = ka(solid.astype(float)) > .5; v = .55 - .4 * ka((x + 1.5 * y) / 8) - .25 * (ka(r) < 3.4)
        im = np.zeros((S, S, 4), np.uint8); im[..., :3] = ramp(np.clip(v, 0, 1), ["754723", "9c682b", "c48c3a", "e2b354", "f6d780"]); im[..., 3] = np.where(al, 255, 0)
        sheet.paste(Image.fromarray(im, "RGBA"), (n % 4 * S, n // 4 * S))
    return sheet
def airship():
    im = new(74, 46); d = ImageDraw.Draw(im)
    for yy in range(0, 26):
        w = 35 * math.sqrt(max(0, 1 - ((yy - 12.5) / 12.7) ** 2))
        for xx in range(int(36 - w), int(36 + w) + 1):
            s = (yy - 12.5) / 12.7; stripe = int((xx - 36) / max(w, 1) * 4.5 + 20) % 2
            px(im, xx, yy, (("f0dcc0", "d9b596", "a67f78", "775568") if stripe else ("d97a56", "b95548", "8b3c48", "5d2c42"))[0 if s < -.45 else 1 if s < .1 else 2 if s < .62 else 3])
    for q in (20, 28, 44, 52): d.line((q, 24, 24 + (q - 20) * 24 // 32, 33), fill=hx("4a3038"))
    rect(im, 20, 33, 32, 7, "8a5a3c"); rect(im, 20, 33, 32, 1, "c99a4a"); rect(im, 22, 40, 28, 2, "5a3830"); rect(im, 25, 42, 22, 1, "3d2628")
    for q in (25, 32, 39, 45): rect(im, q, 35, 3, 3, "ffd27a")
    rect(im, 14, 34, 6, 3, "6b4a3a"); rect(im, 1, 8, 4, 10, "b95548"); rect(im, 0, 6, 3, 14, "8b3c48")
    return im
def glow():
    """One soft round light, tinted in the game."""
    S = 128; y, x = np.mgrid[0:S, 0:S] - S / 2 + .5; v = np.clip(1 - np.hypot(x, y) / (S / 2), 0, 1) ** 2
    v = np.floor(v * 14 + np.tile(BAYER, (32, 32)) + .5) / 14; a = np.full((S, S, 4), 255, np.uint8); a[..., 3] = np.clip(v, 0, 1) * 255
    return Image.fromarray(a, "RGBA")

GLYPH = {
"C": ["..#######", ".########", "####.....", "###......", "###......", "###......", "###......", "###......", "####.....", ".########", "..#######"],
"O": ["..#####..", ".#######.", "####.####", "###...###", "###...###", "###...###", "###...###", "###...###", "####.####", ".#######.", "..#####.."],
"N": ["###...###", "####..###", "####..###", "#####.###", "#####.###", "#########", "###.#####", "###.#####", "###..####", "###..####", "###...###"],
"V": ["###...###", "###...###", "###...###", "###...###", "###...###", "###...###", "####.####", ".###.###.", ".#######.", "..#####..", "...###..."],
"E": ["#########", "#########", "###......", "###......", "#######..", "#######..", "###......", "###......", "###......", "#########", "#########"],
"R": ["#######..", "########.", "###..####", "###...###", "###..####", "########.", "#######..", "###.###..", "###.####.", "###..####", "###...###"],
"G": ["..#######", ".########", "####.....", "###......", "###......", "###..####", "###..####", "###...###", "####..###", ".########", "..######."],
"A": ["...###...", "..#####..", ".#######.", "####.####", "###...###", "###...###", "#########", "#########", "###...###", "###...###", "###...###"],
"T": ["#########", "#########", "...###...", "...###...", "...###...", "...###...", "...###...", "...###...", "...###...", "...###...", "...###..."],
}
def logo():
    word = "CONVERGENCE"; k = 9 + 2; w = len(word) * k + 8; h = 34; im = new(w, h); m = np.zeros((h, w), bool); X, Y = 3, 14
    for i, ch in enumerate(word):
        for yy, row in enumerate(GLYPH[ch]):
            for xx, c in enumerate(row): m[Y + yy, X + i * k + xx] = c == "#"
    a = np.zeros((h, w, 4), np.uint8); at = lambda dx, dy: np.roll(np.roll(m, dx, 1), dy, 0)
    out = np.zeros_like(m)
    for dx in (-1, 0, 1):
        for dy in range(-1, 5): out |= at(dx, dy)
    a[out] = hx("120b18") + (255,)
    lerp = lambda p, q, f: tuple(int(p[i] + (q[i] - p[i]) * f) for i in range(3))
    L = [[hx(c) for c in s] for s in (("fff0b8", "f3c860", "d39a3e", "a56c2b", "5f3a22"), ("ffe0f0", "f29ac8", "cf62a4", "963d86", "552552"), ("f0dcff", "c594f8", "9560dc", "6638a8", "38206a"))]
    for yy in range(h):
        for xx in range(w):
            f = np.clip((xx / w - .12) / .76, 0, 1) * 2; s, g = L[int(min(f, 1.999))], f - int(min(f, 1.999)); c = [lerp(s[i], L[int(min(f, 1.999)) + 1][i], g) for i in range(5)]
            if m[yy, xx]:
                up = not m[yy - 1, xx]; lf = not m[yy, xx - 1]; dn = not m[yy + 1, xx]
                a[yy, xx] = (c[0] if up else c[1] if lf or yy - Y < 4 else c[3] if dn else c[2]) + (255,)
            elif m[yy - 1, xx] or m[yy - 2, xx]: a[yy, xx] = c[4] + (255,)
    im = Image.fromarray(a, "RGBA")
    small = {"C": "###..#..#..###", "R": "", "E": "", "A": "", "T": ""}
    G5 = {"C": [".###", "#...", "#...", "#...", ".###"], "R": ["###.", "#..#", "###.", "#.#.", "#..#"], "E": ["####", "#...", "###.", "#...", "####"], "A": [".##.", "#..#", "####", "#..#", "#..#"], "T": ["###", ".#.", ".#.", ".#.", ".#."], ":": [".", "#", ".", "#", "."]}
    x = 4
    for ch in "CREATE:":
        for yy, row in enumerate(G5[ch]):
            for xx, c in enumerate(row):
                if c == "#":
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1), (0, 2), (1, 1), (-1, 1)):
                        if im.getpixel((x + xx + dx, 4 + yy + dy))[3] == 0: px(im, x + xx + dx, 4 + yy + dy, "120b18")
        for yy, row in enumerate(G5[ch]):
            for xx, c in enumerate(row):
                if c == "#": px(im, x + xx, 4 + yy, "f6e4c0" if yy < 3 else "d9b98a")
        x += len(G5[ch][0]) + 2
    return im

def preview(s, path, w=427, t=3, sc=3):
    o = Image.new("RGBA", (W, H)); o.alpha_composite(s["sky"]); o.alpha_composite(s["far"]); o.alpha_composite(s["airship"], (420, 40)); o.alpha_composite(s["mid"])
    o.alpha_composite(s["sails"].crop((64 * 1, 0, 128, 64)), (MILL[0] - 32, MILL[1] - 32))
    gl = s["glow"].resize((260, 260), 0); gl = Image.merge("RGBA", [Image.new("L", gl.size, c) for c in (255, 170, 120)] + [gl.getchannel("A").point(lambda v: v * 6 // 10)]); o.alpha_composite(gl, (PX - 130, 0) if PY < 130 else (PX - 130, PY - 130))
    o.alpha_composite(s["vortex"].crop((84 * 1, 0, 168, 84)), (PX - 42, PY - 42)); o.alpha_composite(s["hill"]); o.alpha_composite(s["gear"].crop((0, 0, 128, 128)), (PX - 64, PY - 64)); o.alpha_composite(s["front"])
    o = o.crop((CX - w // 2, 0, CX - w // 2 + w, H)); o.alpha_composite(s["logo"], (22, 34)); o.resize((w * sc, H * sc), 0).convert("RGB").save(path)
if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    s = {f.__name__: f() for f in (sky, far, mid, hill, front, gear, cog, vortex, sails, airship, glow, logo)}
    for n, im in s.items(): im.save(f"{OUT}/{n}.png", optimize=True)
    print({n: im.size for n, im in s.items()}, sum(os.path.getsize(f"{OUT}/{n}.png") for n in s) // 1024, "KB")
    if len(sys.argv) > 1: preview(s, sys.argv[1]); preview(s, sys.argv[1].replace(".png", "_wide.png"), 854, 3, 2)
