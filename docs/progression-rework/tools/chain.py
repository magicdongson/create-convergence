"""Is each age's closing item needed for the closing items after it? Prints a matrix (H holds, c chests only, - no)."""
import sys
from packdata import load
from ways import build, reach
from gate_check import made

CLOSERS = ["create:andesite_alloy", "create:brass_casing", "create:blaze_burner", "create:precision_mechanism", "createaddition:electric_motor", "createaddition:tesla_coil", "irons_spellbooks:arcane_ingot", "ars_nouveau:enchanting_apparatus",
           "simulated:gyroscopic_mechanism", "aeronautics:levitite", "minecraft:nether_star", "upfall:skyward_key", "create:creative_blaze_cake", "supergear:convergence_chestplate"]

if __name__ == "__main__":
    w = build(load(sys.argv[1]))
    rows = []
    for g in CLOSERS:
        a, b = reach(w, made, ban={g}), reach(w, ban={g})
        rows.append((g, "".join("." if t == g else "H" if t not in b else "c" if t not in a else "-" for t in CLOSERS)))
    print("columns:", " ".join(f"{i}={c.split(':')[1]}" for i, c in enumerate(CLOSERS)))
    for i, (g, r) in enumerate(rows): print(f"{i:2} {g:38} {' '.join(r)}")
