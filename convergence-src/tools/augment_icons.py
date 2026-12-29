#!/usr/bin/env python3
"""Draws the icons of the two augments that packpolish gives a new effect. Usage: augment_icons.py"""
import os
from PIL import Image
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "packpolish", "res", "assets", "augmented", "textures", "gui", "sprites", "augment")
COLOURS = {".": (0, 0, 0, 0), "k": (52, 36, 26, 255), "b": (176, 124, 74, 255), "l": (214, 166, 108, 255), "g": (96, 176, 72, 255), "G": (150, 220, 112, 255),
           "n": (22, 44, 92, 255), "w": (58, 126, 214, 255), "W": (130, 190, 246, 255), "h": (228, 244, 255, 255)}
ICONS = {
    # a block, and an arrow that brings the next one
    "crafting": ["......gg....", ".....gGGg...", "....gGGGGg..", "...ggggGGgg.", "......gGg...", "......gGg...", "kkkkkk.g....", "klllbk.g....", "klbbbk......", "kbbbbk......", "kbbbbk......", "kkkkkk......"],
    # a drop of water
    "stealing": [".....nn.....", ".....nn.....", "....nWwn....", "....nWwn....", "...nWwwwn...", "..nWhwwwwn..", "..nWhwwwwn..", ".nWhwwwwwwn.", ".nWwwwwwwwn.", ".nwwwwwwwwn.", "..nwwwwwwn..", "...nnnnnn..."],
}
os.makedirs(OUT, exist_ok=True)
for name, rows in ICONS.items():
    im = Image.new("RGBA", (12, 12))
    im.putdata([COLOURS[c] for r in rows for c in r])
    im.save(os.path.join(OUT, name + ".png"))
