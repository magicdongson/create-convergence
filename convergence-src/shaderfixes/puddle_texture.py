#!/usr/bin/env python3
"""Draws the two textures of the puddle surface, see PuddleModel.java. Left is dry, right is the middle of a puddle: the model puts the
field of a puddle on u. The alpha rises steeply at the shore and slowly behind it, so the shader pack can read the depth from it."""
import os
from PIL import Image
HERE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "res/assets/shaderfixes/textures/block")
N, SHORE = 64, 0.5
for name, dark, light, top in (("puddle", (132, 140, 148), (168, 174, 180), 150), ("puddle_ice", (150, 164, 176), (192, 204, 212), 190)):
    im = Image.new("RGBA", (N, N))
    for x in range(N):
        f = (x + .5) / N
        a = 0 if f < SHORE else (f - SHORE) / .12 * .6 if f < SHORE + .12 else .6 + .4 * (f - SHORE - .12) / (.38)
        t = min(1, max(0, (f - SHORE) / .3))
        for y in range(N):
            im.putpixel((x, y), tuple(round(l + (d - l) * t) for d, l in zip(dark, light)) + (round(a * top),))
    im.save(os.path.join(HERE, name + ".png"))
