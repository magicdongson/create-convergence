"""Better Combat: every melee weapon and tool of every mod gets a way to be swung.
A mod's own data stays. The rest is matched by name with the rules below, first match first; what must not be swung stands in NONE.
A weapon that no rule covers stops the build, so nothing new slips in without one. Better Combat's own guessing by name is off
(config/bettercombat/server.json5), because it would also hand swings to guns and tools with a use of their own."""
import csv, io, json, os, re, zipfile
REQUIRES = ["bettercombat"]
HERE = os.path.dirname(os.path.abspath(__file__))

# No swing: guns, casters, tools with their own use, and weapons with a fighting system of their own
NONE = [
    r"minecraft:(bow|crossbow|shears|brush|fishing_rod|flint_and_steel|shield)", r"(cgs|ntgl|irons_artifice|createbigcannons|subterrous_guns):.*",
    r"combine:.*",  # guns and bows; its melee weapons ship their own data
    r"ec_ad:(chorus_scythe|lush_mace|theri_claw_.*)",  # AstemirLib swings these itself, with its own area
    r"immersiveengineering:(hammer|bannerpattern_.*|gunpart_.*|shader.*|toolupgrade.*|screwdriver|wirecutter|drill.*|buzzsaw.*|revolver|railgun|chemthrower|skyhook|.*_manual|.*(head|blade|grip|stick|axe_head).*)",
    r"create:(wrench|potato_cannon|extendo_grip|wand_of_symmetry|sand_paper|red_sand_paper|handheld_worldshaper)",
    r"icys-better-horses:.*|framedblocks:.*|aeronauticswinds:.*|.*_sword_blade|.*:somber_key_blade|betterend:empty_slot_.*|irons_spellbooks:template_.*|occultism:ritual_dummy.*|legendary_monsters:swinging_axe|aces_spell_utils:example_.*",  # parts and blocks
    r".*:.*(crossbow|longbow|shortbow|fishing_rod|wrench|shears|_shield|spell_?book|scroll|sword_blank|_template|_pattern|_mold|_cast)$", r".*:.*(?<![a-z])bow$",
]
# name: way of Better Combat. Single weapons first, then words
RULES = [
    (r"cataclysm:gauntlet_of_.*|ars_nouveau:enchanters_gauntlet|thaumaturge:.*gauntlet", "fist"),
    (r"cataclysm:(the_annihilator|the_immolator)|cataclysm_weaponery:.*greataxe", "double_axe"),
    (r"cataclysm:soul_render", "halberd"), (r"cataclysm:(meat_shredder|khopesh)", "cutlass"), (r"cataclysm:brontes", "hammer"),
    (r"irons_spellbooks:(iris_fork)|.*:iris_fork|cataclysm:ancient_spear", "trident"),
    (r"legendary_monsters:(shattered_greatsword|chorus_blade)", "claymore"), (r"legendary_monsters:somber_key", "mace"), (r"legendary_monsters:void_sword", "claymore"),
    (r".*:(gospel|wan_ancient_beasts|ancient_club|.*_club)|undead_revamp2:toothmace", "mace"), (r"thaumaturge:primal_crusher", "hammer"),
    (r"undead_revamp2:chainsword|undead_revamp2:bostroxsword", "claymore"), (r"undead_revamp2:wincallerfan|.*:mossy_claw", "claw"),
    (r"create_wt:.*_hammer|.*:(bush|war|great)_?hammer", "hammer"), (r".*:kitchen_shovel|.*:cherry_spoon|.*:.*_?ladle", "mace"),
    (r"legendary_monsters:.*anchor.*|cataclysm_weaponery:.*anchor.*", "anchor"),
    (r".*(claymore|great_?sword|zweihander)", "claymore"), (r".*(double_?axe|great_?axe|battle_?axe|war_?axe)", "double_axe"),
    (r".*twin_?blade", "twin_blade"), (r".*halberd", "halberd"), (r".*(glaive|bardiche|naginata)", "glaive"), (r".*katana", "katana"), (r".*rapier", "rapier"),
    (r".*(cutlass|scimitar|machete|sabre|saber)", "cutlass"), (r".*(trident|javelin)", "trident"), (r".*(lance)$", "lance"), (r".*spear", "spear"),
    (r".*(dagger|knife|cleaver|athame)", "dagger"), (r".*sickle", "sickle"), (r".*scythe", "scythe"), (r".*anchor", "anchor"),
    (r".*(battle_?staff)", "battlestaff"), (r".*(mace|flail|morning_?star)", "mace"), (r".*pickaxe|.*paxel|.*mattock", "pickaxe"), (r".*_?hammer", "hammer"),
    (r".*axe", "axe"), (r".*(shovel|spade)", "axe"), (r".*hoe", "sickle"), (r".*(sword|blade)", "sword"), (r".*claws?", "claw"),
]
MORE = {"ars_nouveau:enchanters_gauntlet", "ec_ad:mossy_claw", "cataclysm:gauntlet_of_bulwark"}  # weapons whose names say little
WORDS = re.compile(r"(^|_)(sword|greatsword|claymore|katana|rapier|cutlass|scimitar|machete|blade|dagger|knife|cleaver|axe|greataxe|pickaxe|paxel|shovel|hoe|hammer|mace|club|spear|javelin|glaive|halberd|lance|trident|scythe|sickle|club)$")
TAGS = re.compile(r"data/(?:minecraft|c)/tags/item/((?:swords|axes|pickaxes|shovels|hoes|spears)|enchantable/(?:sword|sharp_weapon|weapon|mace|trident|fire_aspect)|tools/(?:knife|knives|melee_weapon|mace|spear|sickle|scythe)s?)\.json$")


def build(g):
    # Fight Club also ships ways for Minecraft's axes; ours stay
    shipped, wanted = {}, set()
    def scan(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                continue
            a, t = re.match(r"data/([^/]+)/weapon_attributes/(.+)\.json$", n), TAGS.match(n)
            if a: shipped[f"{a.group(1)}:{a.group(2)}"] = 1
            elif t:
                for v in json.loads(z.read(n).decode("utf-8-sig")).get("values", []):
                    v = v if isinstance(v, str) else v["id"]
                    if not v.startswith("#"): wanted.add(v)
    for f in sorted(os.listdir(g.mods_dir)):
        if f.endswith(".jar") and not f.startswith(("convergence", "fight_club")): scan(zipfile.ZipFile(os.path.join(g.mods_dir, f)))
    real = set(open(os.path.join(HERE, "..", "..", "registered_items.txt"), encoding="utf-8").read().split())
    mine = {l.split("\t")[0] for l in open(os.path.join(HERE, "..", "..", "..", "docs", "progression-rework", "equipment", "gear.tsv"), encoding="utf-8")
            if l.split("\t")[1:2] and l.split("\t")[1] in ("sword", "axe", "pickaxe", "shovel", "hoe", "mace", "spear", "weapon", "tool or weapon")}
    wanted |= mine | MORE | {i for i in real if WORDS.search(i.split(":")[1])}
    ways, lost = {}, []
    for i in sorted(wanted - shipped.keys()):
        if i.startswith("fight_club:") or i == "handcrafted:hammer": continue  # it ships the ways of its own weapons; a tool for furniture
        if not i.startswith("minecraft:") and i.split(":")[0] not in g.loaded or i not in real and i not in g.items or any(re.fullmatch(p, i) for p in NONE): continue
        bare = re.sub(r"_(diamond|steel)$", "", i)  # betternether and immersiveengineering put the metal last
        way = next((w for p, w in RULES if re.fullmatch(p, bare)), None)
        if way: ways[i] = way
        else: lost.append(i)
    if lost: raise SystemExit("no way to swing (add a rule or an exception in 99zy_better_combat.py): " + ", ".join(lost))
    for i, way in ways.items():
        if f"bettercombat:{way}" not in shipped: raise SystemExit(f"Better Combat has no way called {way}")
        ns, name = i.split(":")
        g.file(f"data/{ns}/weapon_attributes/{name}.json", {"parent": f"bettercombat:{way}"})
