"""Damage of two of Create: Gunsmithing's guns (EQUIPMENT-013). They hit without the short pause a mob has after a hit, so
their damage per second was far above every sword. The files are read from the mod's jar, so its updates come along."""
import glob, json, os, zipfile
REQUIRES = ["cgs", "ntgl"]
GUNS = {  # file: (ticks between shots, {round: damage}), each as (the mod's value, ours)
    "nailgun": ((2, 3), {"cgs:nail": (5, 3), "cgs:nail_steel": (8, 5)}),
    "gatling": ((5, 5), {"cgs:round_gatling": (8, 6), "cgs:round_gatling_piercing": (12, 8)}),
}


def build(g):
    with zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "create-gunsmithing-*.jar"))[0]) as z:
        for gun, (rate, rounds) in GUNS.items():
            path = f"data/cgs/weapons/{gun}.json"
            o = json.loads(z.read(path).decode("utf-8-sig"))

            def swap(d, key, old, new):
                if d[key] != old:
                    raise SystemExit(f"{path}: {key} is {d[key]} and not {old}. The mod changed it: look at equipment/changes.tsv again")
                d[key] = type(d[key])(new)

            swap(o["general"], "rate", *rate)
            for item, (old, new) in rounds.items():
                swap(o["ammoData"][item]["projectile"], "damage", old, new)
            g.file(path, o)
