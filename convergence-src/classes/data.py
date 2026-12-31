"""Writes everything the mod Classes reads: which armor belongs to which class, the numbers of Throwback's weapons and bosses, how its weapons are swung,
and the tags. Run it after a change, then build the mod.
usage: python convergence-src/classes/data.py [folder with the pack's mods]   With the folder it stops at a wrong item name."""
import json, os, re, shutil, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); RES = os.path.join(HERE, "res"); OUT = os.path.join(RES, "data")
T = "throwback:"
ALL = "helmet chestplate leggings boots"

# ---- armor: one line for each class and age. Every number is per piece. Sets that already have the numbers of their class are named in DONE and get nothing.
def four(name, slots=ALL): return [f"{name}_{s}" for s in slots.split()]
ATTACK, RANGED, MAGIC = "minecraft:generic.attack_damage", T + "ranged_damage", T + "magic_damage"
SETS = [
    # age, class, items, each piece
    (0, "fighter", four("minecraft:iron"), {ATTACK: 0.01}),
    (1, "fighter", four("alloygear:bronze"), {ATTACK: 0.01}),
    (2, "fighter", four("alloyed:steel"), {ATTACK: 0.015}),
    (3, "fighter", four("minecraft:netherite"), {ATTACK: 0.02}),
    (3, "fighter", four("betternether:nether_ruby"), {ATTACK: 0.04}),  # Throwback's ruby set is merged into it; less armor than netherite
    (4, "fighter", four("advancednetherite:netherite_emerald"), {ATTACK: 0.025}),
    (5, "fighter", four("betterend:aeternium"), {ATTACK: 0.03}),
    (6, "fighter", four("cataclysm:ignitium"), {ATTACK: 0.035}),
    (0, "ranger", four("minecraft:leather"), {RANGED: 0.02}),
    (1, "ranger", four("alloygear:constantan"), {RANGED: 0.025}),
    (2, "ranger", four("alloygear:brass"), {RANGED: 0.03}),
    (3, "ranger", four("betternether:cincinnasite"), {RANGED: 0.035}),
    (4, "ranger", four("advancednetherite:netherite_gold"), {RANGED: 0.04}),
    (5, "ranger", four("betterend:terminite"), {RANGED: 0.045}),
    (6, "ranger", four("cataclysm:cursium"), {RANGED: 0.05}),
    (1, "mage", four("thaumaturge:cloth", "chest legs boots"), {MAGIC: 0.02}),
    (5, "mage", four("betterend:crystalite"), {MAGIC: 0.05, "+irons_spellbooks:max_mana": 50}),
]
# what each class wears in ages where the armor's own mod, or Throwback, already gives the numbers. For the docs and the test
DONE = {"mage": {0: "irons_spellbooks:wandering_magician", 2: "throwback:redstone, Iron's school robes", 3: "irons_spellbooks:netherite_mage", 4: "ars_nouveau robes, thaumaturge:void_robe, throwback:blood_gold_helmet", 6: "irons_spellbooks:infernal_sorcerer"},
        "ranger": {2: "throwback:fossil", 4: "throwback:blood_gold_headgear"}, "fighter": {4: "throwback:blood_gold_mask"}}

# ---- Throwback's melee weapons: age, damage and hits a second as the tooltip shows them, way of Better Combat. No numbers: its own stay
WEAPONS = {
    "polish_handshake": (0, 5.5, 1.6, "sword"), "sandman": (0, 4.5, 1.6, "mace"), "icicle": (0, 6, 1.6, "sword"),
    "glintblade": (1, 6.5, 1.6, "sword"), "billhook": (1, 5.5, 2.0, "axe"), "morgenstern": (1, 12, 0.8, "mace"), "enchanted_sword": (1, 5, 1.6, "sword"),
    "holy_mackarel": (1, 8, 1.2, "claymore"), "hewer": (2, 9, 1.2, "double_axe"), "phage": (2, 5, 1.2, "pickaxe"), "seismic_blade": (2, 7, 1.6, "claymore"),
    "feuerstern": (2, 12, 0.8, "mace"), "storm_spear": (2, 9, 1.1, "spear"), "bewitched_hammer": (2, 9, 1.2, "hammer"),
    "dark_blade": (3, 6.5, 1.6, "sword"), "eviscerator": (3, 11, 1.2, "claymore"), "homewrecker": (3, 11, 1.2, "hammer"),
    "serpents_fang": (4, 6.5, 2.5, "dagger"), "spinebreaker": (4, 18, 0.8, "hammer"), "black_cleaver": (4, 26, 0.5, "double_axe"),
    "blood_gold_sword": (4, 10, 1.6, "sword"), "blood_gold_axe": (4, 14, 1.1, "axe"), "blood_gold_spear": (4, 13, 1.1, "spear"),
    **{f"{m}_{t}": (a, None, None, w) for m, a in (("ruby_tool", 3), ("blood_gold", 4)) for t, w in (("sword", "sword"), ("axe", "axe"), ("pickaxe", "pickaxe"), ("shovel", "axe"), ("hoe", "sickle")) if (m, t) not in (("blood_gold", "sword"), ("blood_gold", "axe"))},
}
SPEARS = ["storm_spear"]  # they may charge
THROWN = ["blood_gold_spear"]  # they may charge, and holding the use key throws them (Fight Club's own spear in the air, with this item's look and damage)
LONGSWORDS = ["eviscerator", "seismic_blade"]  # two-handed, without a right click: they spin
# damage of one shot. The Soul Tome shot 4.5 every 0.16 seconds, and every shot counts: 28 a second, more than anything before Age VI
SHOTS = {}  # the tomes: mod `tomes`

# ---- claws: weapons worn on the hand like claws. Accessories (Feral Claws, Reaver's Grips, Blazing Grips) and gauntlets are none.
# age, chance that a full blow makes the foe bleed, how long (ticks), up to which strength, more damage against a foe that bleeds
CLAWS = {
    "ec_ad:theri_claw_gold": (1, 0.10, 80, 1, 0.08), "ec_ad:theri_claw_copper": (1, 0.12, 80, 1, 0.08), "ec_ad:theri_claw_iron": (1, 0.15, 80, 2, 0.10),
    "ec_ad:theri_claw_diamond": (2, 0.20, 100, 2, 0.12), "ec_ad:theri_claw_netherite": (3, 0.25, 100, 3, 0.15), "cataclysm:tidal_claws": (6, 0.30, 120, 4, 0.18),
}

# ---- bosses: health, armor and damage of a hit, by the ages of ROUTE.md
A = "minecraft:generic."
BOSSES = {
    "redstone_golem": {A + "max_health": 300, A + "armor": 10, A + "attack_damage": 13, A + "attack_knockback": 2},   # Age II, beside the Paladin (400, armor 12, hit 15)
    "frightener": {A + "max_health": 450, A + "armor": 12, A + "attack_damage": 14},                                  # Age III, which had no boss
    "hellmuncher_head": {A + "max_health": 650, A + "armor": 14, A + "attack_damage": 18},                            # Age IV, between the Dead King (500) and the Chimera (1000)
    "hellmuncher_body": {A + "max_health": 650, A + "armor": 0, A + "attack_damage": 5},
}

WANDS = "wooden_wand copper_wand golden_wand emerald_wand ruby_wand blood_gold_wand enchanted_staff ice_staff magic_bell redstone_coil shadow_rose soul_tome sporecaster the_looter the_seer thunder_zapper tidal_tome wand_of_sparking".split()
SHOOTERS = "wooden_slingshot copper_slingshot iron_slingshot diamond_slingshot bone_slingshot thunderbow shellshocker netherite_repeater blood_gold_repeater".split()  # its three guns are retired: throwbackfit/Retired.java
IRONS = "blood_magic dragon_breath_pool eldritch_magic ender_magic evocation_magic fire_field fire_magic heartstop holy_magic ice_magic lightning_magic nature_magic poison_cloud".split()
IE = "railgun revolver_armorpiercing revolver_buckshot revolver_casull revolver_dragonsbreath revolver_homing revolver_potion revolver_silver revolver_wolfpack".split()
TAGS = {
    "item/claws": list(CLAWS),
    "item/uses_mana": [T + w for w in WANDS],
    "item/own_ranged": [T + w for w in SHOOTERS + WANDS],
    "item/swing_beam": [T + "dark_blade", T + "enchanted_sword"],
    "item/hitscan": ["combine:horizon", "combine:fusillade"],
    "entity_type/wand_shots": [T + e for e in ("magic_missile", "spark_missile", "magic_bell_missile", "shadow_rose_missile", "sporecaster_missile")],
    "damage_type/magic": ["thaumaturge:" + d for d in ("focus_fire", "focus_frost", "eldritch_spell")],
    "damage_type/spells": ["irons_spellbooks:" + d for d in IRONS] + ["ars_nouveau:" + d for d in ("spell", "crush", "flare", "windshear", "frost")] + ["farmers_spell:gluttony_magic"]
                          + ["aces_spell_utils:" + d for d in ("hydro_magic", "ritual_magic", "technomancy_magic")] + ["minecraft:magic", "minecraft:indirect_magic", "irons_artifice:soul"],
    "damage_type/ranged": ["ntgl:" + d for d in ("bullet", "energy", "explosive", "fire")] + ["immersiveengineering:" + d for d in IE] + ["create:potato_cannon", "irons_artifice:bullet"],
}


def put(path, o):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f: json.dump(o, f, indent=2); f.write("\n")


def main():
    shutil.rmtree(OUT, ignore_errors=True)
    if len(sys.argv) > 1:
        have, ns = set(), set()
        for j in os.listdir(sys.argv[1]):
            if j.endswith(".jar"):
                for n in zipfile.ZipFile(os.path.join(sys.argv[1], j)).namelist():
                    m = re.match(r"(?:assets/([^/]+)/models/item/(.+)\.json)$", n)
                    if m: have.add(f"{m[1]}:{m[2]}"); ns.add(m[1])
        used = [i for _, _, items, _ in SETS for i in items] + [T + w for w in WEAPONS] + TAGS["item/uses_mana"] + TAGS["item/own_ranged"] + TAGS["item/hitscan"] + list(CLAWS)
        bad = [i for i in used if not i.startswith("minecraft:") and i not in have]
        if bad: sys.exit("no such item: " + ", ".join(bad))
    put(f"{RES}/classes_gear.json", {"sets": [{"age": a, "class": c, "items": i, "each_piece": e} for a, c, i, e in SETS],
                                     "weapons": {T + w: [d, s] for w, (_, d, s, _) in WEAPONS.items() if d}, "shots": {T + w: d for w, d in SHOTS.items()},
                                     "claws": {c: dict(zip(("age", "chance", "ticks", "strength", "bonus"), n)) for c, n in CLAWS.items()}})
    put(f"{RES}/classes_bosses.json", {"bosses": {T + b: n for b, n in BOSSES.items()}})
    for w, (_, _, _, way) in WEAPONS.items(): put(f"{OUT}/throwback/weapon_attributes/{w}.json", {"parent": "bettercombat:" + way})
    for n, kind, items, use in (("spears", "spear", SPEARS, False), ("thrown_spears", "spear", THROWN, True), ("longswords", "longsword", LONGSWORDS, True)):
        put(f"{OUT}/fight_club/weapon_items/throwback/{n}.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "fight_club"}], "weapon": kind, "material": "iron", "items": [T + i for i in items], "match_held_model": False, **({} if use else {"right_click": False})})
    put(f"{OUT}/fight_club/tags/item/enchantable/throwing.json", {"values": [{"id": T + i, "required": False} for i in THROWN]})  # Loyalty and the like
    # what bleeding does: through armor like Wither, no push, and no word about who did it (World Rules remembers that)
    put(f"{OUT}/classes/damage_type/bleeding.json", {"message_id": "classes.bleeding", "exhaustion": 0.0, "scaling": "never"})
    for t in ("bypasses_armor", "no_knockback"): put(f"{OUT}/minecraft/tags/damage_type/{t}.json", {"values": ["classes:bleeding"]})
    put(f"{OUT}/throwback/curios/slots/accessory.json", {"replace": True, "size": 1, "operation": "SET", "render_toggle": True, "icon": "curios:slot/slot"})
    for t, v in TAGS.items(): put(f"{OUT}/classes/tags/{t}.json", {"values": [{"id": x, "required": False} for x in v]})
    # the Big Iron names a particle texture that its mod does not have: the name now stands for the picture of its model
    put(f"{RES}/assets/minecraft/atlases/blocks.json", {"sources": [{"type": "minecraft:single", "resource": T + "block/revolver", "sprite": T + "item/revolver"}]})
    print(sum(len(f) for _, _, f in os.walk(OUT)), "files")


if __name__ == "__main__": main()
