"""Draws the handles and the cracks of broken heads into res/ (16x16, our own pixels), with their item models.
Run from convergence-src: python alloygear/art/handles.py"""
import json, os
from PIL import Image

RES = 'alloygear/res/assets/alloygear/'
WOOD = ((58, 40, 20), (112, 82, 42), (146, 110, 60))
# outline, body, light; then the metal of the bands
HANDLES = {
    'bamboo': (((70, 84, 28), (150, 164, 62), (198, 206, 104)), None),
    'treated': (((36, 22, 14), (84, 52, 32), (116, 76, 48)), None),
    'copper': (WOOD, ((122, 58, 38), (194, 107, 76), (240, 158, 124))),
    'brass': (WOOD, ((124, 84, 28), (206, 160, 66), (250, 220, 130))),
    'steel': (WOOD, ((62, 66, 74), (132, 138, 148), (196, 202, 210))),
    'arcane': (((34, 20, 52), (76, 50, 112), (112, 80, 158)), ((62, 48, 150), (120, 160, 240), (206, 236, 255))),
}
# pixels that every head of the shape covers
CRACKS = {
    'sword': [(7, 6), (8, 6), (8, 7), (9, 7), (9, 8), (5, 9), (5, 10), (6, 10)],
    'pickaxe': [(6, 5), (7, 5), (9, 7), (10, 8), (11, 12)],
    'axe': [(7, 4), (7, 5), (6, 6), (7, 6), (6, 7), (5, 8)],
    'shovel': [(9, 4), (9, 5), (8, 6), (9, 6), (8, 7), (7, 8)],
    'hoe': [(6, 5), (6, 6), (7, 7), (8, 7)],
    'hammer': [(7, 4), (7, 5), (8, 6), (8, 7), (7, 8), (8, 9), (11, 8), (11, 9)],
    'glaive': [(10, 5), (11, 6), (10, 7), (11, 7), (11, 8), (7, 8), (7, 9), (6, 10)],
    'katana': [(8, 5), (9, 5), (9, 6), (10, 7), (5, 9), (5, 10)],
    'mace': [(7, 2), (7, 3), (8, 4), (7, 5), (8, 6), (8, 7), (7, 8), (10, 5), (11, 6)],
}


def model(name, texture):
    with open(RES + f'models/item/{name}.json', 'w', newline='\n') as f:
        json.dump({'parent': 'minecraft:item/generated', 'textures': {'layer0': texture}}, f, indent=1)


def handle(name, wood, band):
    im = Image.new('RGBA', (16, 16))
    for i in range(11):  # along the shaft, from the grip at the bottom left
        x, y = 2 + i, 13 - i
        c = wood
        if band and i in ((1, 2, 5, 8, 9) if name != 'arcane' else (2, 5, 8)): c = band
        if name == 'bamboo' and i in (3, 7): c = (wood[0], wood[0], wood[1])
        for px, py, k in ((x, y - 1, 2), (x, y, 1), (x + 1, y, 1), (x + 1, y + 1, 0)):
            im.putpixel((px, py), c[k] + (255,))
    im.putpixel((2, 14), wood[0] + (255,))
    im.save(RES + f'textures/item/{name}_handle.png')
    model(f'{name}_handle', f'alloygear:item/{name}_handle')


for n, (w, b) in HANDLES.items(): handle(n, w, b)
for n, px in CRACKS.items():
    im = Image.new('RGBA', (16, 16))
    for i, p in enumerate(px): im.putpixel(p, (24, 18, 22, 255 if i % 3 != 2 else 190))
    im.save(RES + f'textures/item/crack_{n}.png')
    model(f'crack_{n}', f'alloygear:item/crack_{n}')
# drawn only when a head's tool is gone from the game
model('broken_tool_head', 'alloygear:item/bronze_pickaxe_head')
model('repaired_tool_head', 'alloygear:item/bronze_pickaxe_head')
