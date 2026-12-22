#!/usr/bin/env python3
"""Tyz's Skills -> passive, small-buff skill tree.
Writes config/tyzs_skills/custom/skills/<id>.json from default/ with buff values scaled by SCALE, and turns
active spells off in server_settings.cfg. Thresholds/cooldowns/durations keep their values; counts stay whole numbers.
Usage: tyz_passive.py <instance>/minecraft/config/tyzs_skills [scale]"""
import glob, json, os, re, sys
root = sys.argv[1]
SCALE = float(sys.argv[2]) if len(sys.argv) > 2 else 0.5
KEEP = re.compile(r"threshold|cooldown|duration|interval|delay|limit")
os.makedirs(os.path.join(root, "custom", "skills"), exist_ok=True)


def scale(vals, unit):
    out = []
    for v in vals:
        x = v * SCALE
        if re.search(r"slot|level|count|amount|block_radius|step", unit or ""):
            x = max(1.0, float(int(x + 0.5)))  # round half up
        out.append(round(x, 3))
    return out


n = 0
for f in sorted(glob.glob(os.path.join(root, "default", "skills", "*.json"))):
    d = json.load(open(f, encoding="utf-8"))
    for m in d.get("modifiers", []):
        m["values"] = scale(m["values"], m.get("unit"))
    for k, cv in d.get("customValues", {}).items():
        if not KEEP.search(k):
            cv["values"] = scale(cv["values"], cv.get("unit"))
    json.dump(d, open(os.path.join(root, "custom", "skills", os.path.basename(f)), "w", encoding="utf-8", newline="\n"), indent=2)
    n += 1
cfg = os.path.join(root, "server_settings.cfg")
s = open(cfg, encoding="utf-8").read()
s = re.sub(r"(?m)^use_spells = .*$", "use_spells = false", s)
s = re.sub(r"(?m)^base_spell_slots = .*$", "base_spell_slots = 0", s)
open(cfg, "w", encoding="utf-8", newline="\n").write(s)
print(f"{n} skills scaled x{SCALE}; spells disabled")
