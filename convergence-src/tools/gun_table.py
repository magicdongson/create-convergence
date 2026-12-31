#!/usr/bin/env python3
"""What modifiers make of the three combined guns: every allowed set is worked out and the strongest is compared with the next gun.

    python tools/gun_table.py    (from convergence-src)

One foe, every shot hits, no armour, no enchantments. The same rules as Mods.java. Exit code 1 when a fitted gun reaches the bare next one."""
import itertools, json, math, sys
R = "combine/res/"
G = json.load(open(R + "gun_modifiers.json", encoding="utf-8")); W = {w["id"]: w for w in json.load(open(R + "combine_fusions.json", encoding="utf-8"))["weapons"]}
CAP, SPIN = G["caps"], 100


def numbers(gun, mods):
    b = W[gun]["gun"]; add = lambda k: sum(m.get(k, 0) for m in mods)
    rate = min(add("rate"), CAP["rate"]); spin = min(add("spin"), CAP["rate"] - rate)
    power = min(1 + add("damage"), (1 + CAP["power"]) / (1 + rate + spin))
    most = math.floor(b["heat"] * min(1 + add("heat"), 1 + CAP["heat"]) + .5); wait = int(60 * (1 - min(add("cool"), CAP["cool"])))
    every = next((m["special"] for m in mods if "special" in m), b.get("scatter_every") or b.get("rocket_every") or b.get("beam_every"))
    special = b["bolt"] * b["scatter_power"] * (b["scatter"] + add("pellets")) if "scatter" in b else b.get("rocket") or b.get("beam")
    free = max([m.get("free_every", 0) for m in mods] or [0])
    shots = lambda t: (t * (1 + rate) + (spin * (t * t / (2 * SPIN) if t < SPIN else t - SPIN / 2) if spin else 0)) / b["every"] + 1e-6
    heat = n = t = 0; dealt = 0.0
    while True:
        if t == 0 or math.floor(shots(t)) > math.floor(shots(t - 1)):
            n += 1; dealt += (special if n % every == 0 else b["bolt"]) * power
            heat += not (free and n % free == 0)
            if heat >= most: break
        t += 1
    return dealt * 20 / (t + 1), dealt * 20 / (t + wait), n


short = lambda m: m["id"].split(":")[1].replace("_modifier", "").replace("_attachment", "")
best = {}
print("| Gun | Slots | Bare: firing / with cooling | Strongest set | firing / with cooling |\n|---|---|---|---|---|")
for gun, g in G["guns"].items():
    fits = [m for m in G["modifiers"] if gun in m["guns"]]
    top = max((s for k in range(g["slots"] + 1) for s in itertools.combinations(fits, k) if len({m["group"] for m in s}) == k), key=lambda s: (round(numbers(gun, s)[1], 3), -len(s)))
    a, z = numbers(gun, []), numbers(gun, top)
    best[gun] = (a[1], z[1])
    print(f"| {W[gun]['name']} | {g['slots']} | {a[0]:.1f} / {a[1]:.1f} | {', '.join(map(short, top))} | {z[0]:.1f} / {z[1]:.1f} |")
print("\n| Modifier | Group | " + " | ".join(W[g]["name"] for g in G["guns"]) + " | What it does there |\n|" + "---|" * (len(G["guns"]) + 3))
for m in G["modifiers"]:
    cells = [f"{numbers(g, [m])[1]:.1f}" if g in m["guns"] else "" for g in G["guns"]]
    print(f"| {m['id']} | {m['group']} | {' | '.join(cells)} | {m['text']} |")
names = list(best)
bad = [f"{a} {best[a][1]:.1f} reaches {b} {best[b][0]:.1f}" for a, b in zip(names, names[1:]) if best[a][1] >= best[b][0]]
print("\n" + ("; ".join(bad) or "no fitted gun reaches the next one")); sys.exit(bool(bad))
