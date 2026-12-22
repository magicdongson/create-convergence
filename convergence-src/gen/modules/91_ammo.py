"""One ammo line through three gun mods. Create presses Iron's Artifice bullets (32_irons_artifice), Immersive Engineering
loads them into casings, better rounds start from those, and Protection Pixel's cannon shell is built around the best one."""
REQUIRES = ["irons_artifice", "immersiveengineering", "undead_revamp2"]
IA, IE, UR = "irons_artifice:", "immersiveengineering:", "undead_revamp2:"


def build(g):
    many = lambda x, n: {"basePredicate": g.I(x), "count": n}
    shot, casing, shell, lead_round = IA + "bullet", IE + "empty_casing", IE + "empty_shell", IE + "bullet_casull"
    g.need(shot, casing, shell, lead_round, UR + "huntereye", UR + "acidsack", IE + "bullet_armor_piercing")
    for name, inputs in {  # four rounds each; the powder is already in the bullet
        "bullet_casull": [many(casing, 4), many(shot, 4), g.I("#c:nuggets/lead")],
        "bullet_buckshot": [many(shell, 4), many(shot, 8), g.I("#c:dusts/steel")],
        "bullet_silver": [many(lead_round, 4), g.I("#c:nuggets/silver")],
        "bullet_armorpiercing": [many(lead_round, 4), g.I("#c:nuggets/steel"), many("#c:nuggets/constantan", 2)],
        "bullet_armorpiercing_netherite": [many(lead_round, 4), many("#c:nuggets/netherite", 3)],
        "bullet_explosive": [many(lead_round, 4), g.I("minecraft:tnt")],
        "bullet_homing": [many(lead_round, 4), g.I(UR + "huntereye")],  # the Hunter always finds you, and so does its eye
    }.items():
        r = g.orig(f"{IE}blueprint/{name}")
        r["inputs"] = inputs
        g.write(f"{IE}blueprint/{name}", r)
    # Artifice's modifiers use the metals they are named after, and real venom
    for name, key, new in (("lead_core", "I", "#c:ingots/lead"), ("steel_core", "I", "#c:ingots/steel"), ("venom_capsule", "E", UR + "acidsack")):
        g.replace_key(f"{IA}{name}_modifier", key, new)
    if g.has("protection_pixel"):
        P = "protection_pixel:"
        g.written.pop(P + "cannonshellloot", None)
        g.replace_key(P + "cannonshellloot", "b", IE + "bullet_armor_piercing")
        g.replace_key(P + "grenadeloot", "b", IA + "blackpowder")
