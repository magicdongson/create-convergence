#!/usr/bin/env python3
"""The pack's icon: python3 tools/app_icon.py     (needs Pillow and numpy; after a change of the title screen's gear or portal)
A brass gear with the portal of the title screen in it. Writes the window icons of the title mod and the picture Prism shows
(tools/icons/create_convergence.png). The big sizes are the title's own art; the small ones are drawn with fewer, thicker teeth."""
import math, os
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, "..", "titlescreen", "res", "assets", "convergencetitle")
PRISM = os.path.join(HERE, "..", "..", "tools", "icons", "create_convergence.png")


def big():
    """128 x 128, the title's pixels, with a dark disc behind the portal so it reads on any background."""
    gear = Image.open(f"{ART}/textures/gui/gear.png").convert("RGBA").crop((0, 0, 128, 128))
    vortex = Image.open(f"{ART}/textures/gui/vortex.png").convert("RGBA").crop((0, 0, 84, 84))
    y, x = np.mgrid[0:128, 0:128] - 63.5
    disc = np.zeros((128, 128, 4), np.uint8)
    disc[np.hypot(x, y) < 43] = (24, 14, 38, 255)
    im = Image.fromarray(disc, "RGBA")
    im.alpha_composite(vortex, (22, 22))
    im.alpha_composite(gear)
    return im


def small(size, teeth, k=16):
    n = size * k
    y, x = (np.mgrid[0:n, 0:n] - (n - 1) / 2) / (n / 2)
    r, a = np.hypot(x, y), np.arctan2(y, x)
    lit = np.clip(.5 - (x + y) * .42, 0, 1)[..., None]                 # light from the top left, like the gear's
    brass = np.array([74, 45, 34]) * (1 - lit) + np.array([255, 214, 120]) * lit
    edge = .80 + .19 * np.clip(np.cos(a * teeth) * 3 + .4, 0, 1)
    out = np.zeros((n, n, 4))
    gear = r < edge
    out[gear] = np.concatenate([brass, np.full((n, n, 1), 255.)], 2)[gear]
    rim = (r > .60) & (r < .66)
    out[rim, :3] *= .55
    # the portal: four arms that wind into a bright middle
    inside = r < .60
    turn = (a + 5.2 * (r / .6) ** .7) / (2 * math.pi) * 4 % 4
    arms = np.array([[236, 106, 84], [246, 164, 74], [120, 82, 214], [66, 178, 134]], float)
    c = arms[np.minimum(turn.astype(int), 3)] * (.55 + .55 * np.sin((turn % 1) * math.pi))[..., None]
    core = np.clip(1.25 - r / .30, 0, 1)[..., None] ** .8
    c = c * (1 - core) + np.array([255, 232, 250]) * core
    out[inside] = np.concatenate([np.clip(c, 0, 255), np.full((n, n, 1), 255.)], 2)[inside]
    al = out[..., 3:] / 255
    s = lambda v: v.reshape(size, k, size, k, -1).mean((1, 3))
    am = s(al)
    rgb = s(out[..., :3] * al) / np.maximum(am, 1e-6)
    return Image.fromarray(np.concatenate([rgb, am * 255], 2).round().clip(0, 255).astype(np.uint8), "RGBA")


def main():
    b = big()
    icons = {16: small(16, 8), 32: small(32, 10), 48: small(48, 12), 128: b, 256: b.resize((256, 256), 0)}
    os.makedirs(f"{ART}/icons", exist_ok=True)
    os.makedirs(os.path.dirname(PRISM), exist_ok=True)
    for n, im in icons.items():
        im.save(f"{ART}/icons/icon_{n}x{n}.png", optimize=True)
    icons[256].save(PRISM, optimize=True)


if __name__ == "__main__":
    main()
