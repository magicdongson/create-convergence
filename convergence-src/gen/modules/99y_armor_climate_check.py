"""Stops when a piece of armor has no temperature values, so a new mod cannot bring one in unnoticed. Give it a line in ARMOR or
SINGLE of 78_climate.py, or a reason in FREE. Armor is what an armor tag lists or what is named like a piece of armor."""
import os

REQUIRES = ["legendarysurvivaloverhaul"]
PIECES = {"helmet", "helm", "hood", "chestplate", "chest_plate", "leggings", "boots", "robes", "goggles", "crown"}
FREE = {  # no values, and why
    **dict.fromkeys(["alloyed:steel_horse_armor", "alloyed:steel_nautilus_armor"], "worn by animals"),
    **dict.fromkeys(["ars_nouveau:alchemists_crown", "cataclysm:sturdy_boots", "create_thaumaturgy:flux_hood", "kaleidoscope_chinesefood:doll_0_helmet",
                     "kaleidoscope_nether:doll_0_helmet", "legendary_monsters:dinosaur_bone_helmet", "legendary_monsters:sapphire_helmet",
                     "ntgl:t45_helmet"], "only a picture or model in its mod: no item that can be worn"),
    "handcrafted:kitchen_hood": "furniture over an oven",
    **dict.fromkeys(["combine:skystride_boots", "combine:tempest_crown"], "a Curios charm and a spear"),
}


def build(g):
    have = set(g.insulated)
    for ns in os.listdir(os.path.join(g.out, "data")):
        d = os.path.join(g.out, "data", ns, "legendarysurvivaloverhaul", "temperature", "items")
        if os.path.isdir(d):
            have |= {f"{ns}:{f[:-5]}" for f in os.listdir(d)}
    armor = {i for i in g.items if "/" not in i and any(i.endswith("_" + p) for p in PIECES)}
    armor |= {i for i in g.armor_tags if not i.startswith("#") and (i in g.items or i.startswith("minecraft:"))}
    bad = sorted(armor - have - set(FREE))
    if bad:
        raise SystemExit("armor without temperature values (78_climate.py):\n  " + "\n  ".join(bad))
    print(f"  armor climate: {len(armor)} pieces, all with values")
