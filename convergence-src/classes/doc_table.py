"""Prints the weapon and armor tables of docs/progression-rework/additions/tbclass.md from data.py."""
from data import *
print("| Weapon | Age | Damage | Hits a second | Damage a second | Swung as |\n|---|---|---|---|---|---|")
for w, (a, d, s, way) in WEAPONS.items(): print(f"| {w} | {a} | {d or 'own'} | {s or 'own'} | {round(d * s, 1) if d else '-'} | {way} |")
