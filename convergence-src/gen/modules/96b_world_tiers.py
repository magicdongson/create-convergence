"""World tiers, read by the mod in ../worldtiers: which deed opens a tier, which mobs wait for it, who comes with it, and the elites.
Design and reasons: docs/progression-rework/COMBAT.md section 3 and decisions/combat.md. Checked by worldtiers/test/check_data.py.
A mob, deed or place of a mod that is not installed is left out; a wrong mob name stops the build."""
import json, os, re, zipfile
REQUIRES = []
UR, CA, IS, LM, TH, UP, AN = "undead_revamp2:", "cataclysm:", "irons_spellbooks:", "legendary_monsters:", "thaumaturge:", "upfall:", "ars_nouveau:"

# the bosses that end a maze of the Outer Lands: labyrinth/eldritch.json and its labyrinth_encounter files; check_data.py compares
MAZE = [TH + m for m in ("eldritch_hierophant", "eldritch_warden", "eldritch_golem", "cultist_portal_greater", "taintacle_giant")]
SWARMS = {TH + "taintacle_giant"}  # three or more fight together: the last one counts

# name, line under the title, icon, deeds: beating any one opens the tier
TIERS = [
    ("Quiet Nights", "The nights are as you know them.", "minecraft:white_bed", []),
    ("The Dead Wake", "Heavier steps in the dark. Keep your home lit.", "minecraft:rotten_flesh", [UR + "thedungeon", UR + "clogger"]),
    ("Embers", "The Nether gathers its soldiers.", "minecraft:blaze_powder", [LM + "posessed_paladin", LM + "cloud_golem"]),
    ("The Watched Hour", "Someone walks the night with guards, and the Outer Lands look back.", "minecraft:ender_eye", [LM + "withered_abomination"]),
    ("Thin Sky", "The End and the Upfall are no longer empty.", "minecraft:chorus_fruit", MAZE + [AN + "wilden_boss", IS + "dead_king"]),
    ("The Gauntlet", "Old soldiers leave their ruins: in snow, in sand, in deep water.", "minecraft:iron_sword", [LM + "the_obliterator", UP + "fold_warden"]),
    ("Convergence", "Nothing is held back any more.", "minecraft:nether_star", [CA + "netherite_monstrosity"]),
]

# file: (first tier, needs vanilla's own rule because its mod registers none, mobs). All need block light 0 in the wild.
GATES = {
    "undead_early": (0, False, [UR + m for m in ("thespitter", "thesmoker", "thegliter", "theordure", "thesomnolence", "theskeeper", "sucker", "therod",
                                                 "the_moonflower", "thespectre", "theswarmer", "thebidy", "invisiblebidy", "neocrorines")]),
    # invisiimmortal is the seed the Immortal rises from
    "undead_wake": (1, False, [UR + m for m in ("theheavy", "thehunter", "bomber", "thebeartamer", "thewolf", "thehorrors", "thehorrorsdecoys", "thepregnant",
                                                "bigsucker", "invisiimmortal", "slaveman")]),
    "wake": (1, False, [IS + "necromancer", CA + "amethyst_crab"]),
    "embers": (2, True, [IS + "citadel_keeper"]),
    "watched_hour": (3, True, [IS + "cultist"]),
    "deeplings": (0, False, [CA + m for m in ("deepling", "deepling_brute", "deepling_angler", "deepling_priest", "deepling_warlock")]),
    "gauntlet": (5, True, [CA + "draugr"]),
}

# Patrols another mod sends to players: first day, how many of them come at tier 0, 1, 2... Thaumaturge rolls first: 15% about every ten minutes of the
# day (crimsonPatrolChance), so this makes none, none, 5%, 10%, 15%. A captain opens a portal, which is too much for iron gear.
PATROLS = {
    "crimson": (20, [0, 0, 0.3333, 0.6667, 1], [TH + "cultist_ranger_captain", TH + "cultist_ranger"]),
}

SOUL = ["minecraft:soul_sand_valley", "betternether:soul_plain", "betternether:bone_reef"]  # BetterNether makes the vanilla valley rare
# file: tier, mob, weight, group, biomes, more. Weights are beside about 540 of a surface biome and 17 to 180 of a Nether biome.
GUESTS = {
    "fortress_blazes": (2, "minecraft:blaze", 6, (3, 5), ["#minecraft:is_nether"], {"structure": "minecraft:fortress"}),
    "soul_skeletons": (2, "minecraft:skeleton", 25, (4, 6), SOUL, {}),
    # his table holds the way to netherite, so a walker leaves both kinds of scrap behind
    "walking_keeper": (2, IS + "citadel_keeper", 1, (1, 1), SOUL, {"no_drops": ["farmers_spell:decrepit_scrap", "minecraft:netherite_scrap"]}),
    # a Cultist looks for players only, and skeletons leave villagers alone
    "night_cultist": (3, IS + "cultist", 4, (1, 1), ["#minecraft:is_overworld"], {"sky": True, "escort": {"entity": "minecraft:skeleton", "count": 2}}),
    "outer_guardians": (3, TH + "eldritch_guardian", 1, (1, 2), [TH + "eldritch"], {}),
    "chorusling_groups": (4, LM + "chorusling", 5, (2, 3), ["#convergence:legends/chorusling"], {}),
    "cragmaw_packs": (4, UP + "cragmaw", 5, (2, 3), [UP + b for b in ("drifting_archipelago", "rustworks", "gilded_ridge", "hanging_roots")], {}),
    "duskwings": (4, UP + "duskwing", 3, (1, 2), [UP + b for b in ("drifting_archipelago", "rustworks", "gilded_ridge", "hanging_roots", "mistsea")], {}),
    "snow_draugr": (5, CA + "draugr", 30, (2, 3), ["#c:is_snowy"], {"sky": True}),
    "desert_koboletons": (5, CA + "koboleton", 30, (2, 4), ["#c:is_desert"], {"sky": True}),
    # Cataclysm lets only 1 in 30 of these through, so 30 here counts as 1
    "deep_deeplings": (5, CA + "deepling", 30, (1, 2), ["#minecraft:is_deep_ocean"], {}),
}

# a random spell, no better than what the plain Necromancer gives
SPELL = {"function": IS + "randomize_spell", "quality": {"type": "minecraft:uniform", "min": 0.0, "max": 0.3}}
BAG = "thaumaturge:gameplay/champion_bag"  # what Thaumaturge's champions dropped; they are off (thaumaturge-common.toml), so the elites carry it
# Times in ticks. hit replaces the damage of the mob's own hits (EQUIPMENT-007). A wind-up under 20 is refused by check_data.py.
ELITES = {
    # Heavies are 2 of 682 parts of the surface weight, so a small chance would mean never
    "slagback": dict(name="Slagback", base=UR + "theheavy", min_tier=1, chance=0.3, biomes=["#minecraft:is_overworld"], health=160, hit=13, notice="minecraft:entity.ravager.roar",
                     # by the model of the Heavy, which is drawn 1.45 times as large: the back of the body is at 0.8 blocks at rest
                     # and further in when it runs, so the block is thick and half inside
                     sign={"closed": "minecraft:polished_blackstone", "open": "minecraft:magma_block", "size": [0.8, 0.8, 0.8], "height": 1.35, "behind": 0.55},
                     moves=[{"id": "closed_plates", "front": 0.2},
                            {"id": "pour", "windup": 30, "ticks": 80, "rest": 160, "length": 5, "damage": 4, "open": 100}],
                     loot=[(UR + "heavyupgrade", 1, 1), (UR + "heavytooth", 1, 2)]),
    # only fortresses have Wither Skeletons
    "hollow_marshal": dict(name="Hollow Marshal", base="minecraft:wither_skeleton", min_tier=2, chance=0.03, biomes=["#minecraft:is_nether"], health=100, hit=13, scale=1.15,
                           notice="minecraft:entity.wither_skeleton.ambient", equipment={"head": "minecraft:light_blue_banner", "offhand": "minecraft:shield"}, guards={"entity": "minecraft:skeleton", "count": 3},
                           moves=[{"id": "shield_line", "within": 10},
                                  {"id": "mark", "windup": 30, "ticks": 10, "rest": 120, "range": 20, "arrow": 7}],
                           loot=[(CA + "black_steel_ingot", 2, 2)]),
    # trial: they come only when the config says trial_elites = true
    "packleader": dict(name="Packleader", base=UR + "thebeartamer", min_tier=1, chance=0.3, biomes=["#minecraft:is_forest", "#minecraft:is_taiga"], health=90, hit=13, notice="minecraft:entity.wolf.growl",
                       sign={"closed": "minecraft:red_banner", "open": "minecraft:red_banner", "size": [0.9, 0.9, 0.9], "height": 1.2, "behind": 0.6}, equipment={"mainhand": "minecraft:goat_horn"}, guards={"entity": UR + "thewolf", "count": 2},
                       moves=[{"id": "horn", "windup": 30, "ticks": 15, "rest": 160, "range": 16, "damage": 7},
                              {"id": "grief", "windup": 25, "ticks": 25, "rest": 0, "speed": 0.6}],
                       loot=[(UR + "bostroxingot", 2, 3), (UR + "huntereye", 1, 1)]),
    # Blazes live only in fortresses, so out in the open it takes the place of another mob now and then
    "cinder_herald": dict(name="Cinder Herald", base="minecraft:blaze", min_tier=2, chance=0.03, instead_of={"minecraft:zombified_piglin": 0.01, "minecraft:magma_cube": 0.01},
                          biomes=["#minecraft:is_nether"], health=80, hit=13, scale=1.5, notice="minecraft:entity.blaze.ambient",
                          sign={"closed": "minecraft:polished_basalt", "open": "minecraft:air", "ring": 4, "size": [0.25, 1.2, 0.25], "height": 1.3, "behind": 1.3, "shine": "closed"},
                          moves=[{"id": "rod_ring", "open": 120},
                                 {"id": "fall", "windup": 30, "ticks": 80, "rest": 160, "range": 16, "height": 6, "wide": 2.5}],
                          loot=[(IS + "cinder_essence", 2, 2)]),
    # hit: 14 in Age IV, 21 in V and VI (EQUIPMENT-007)
    "hexbound_cantor": dict(name="Hexbound Cantor", base=IS + "necromancer", min_tier=3, chance=0.03, biomes=["#minecraft:is_overworld"], health=90, hit=14, scale=1.15,
                            notice="minecraft:entity.evoker.ambient", guards={"entity": "minecraft:zombie", "count": 2},
                            sign={"closed": "minecraft:bone_block", "open": "minecraft:air", "ring": 3, "size": [0.25, 0.7, 0.25], "height": 1.2, "behind": 1.25, "shine": "closed"},
                            moves=[{"id": "wards", "count": 3, "back": 160},
                                   {"id": "exchange", "windup": 30, "ticks": 1, "rest": 140, "range": 24}],
                            loot=[(IS + "blank_rune", 1, 1), (IS + "scroll", 1, 1, SPELL)]),
    "unblinking_guardian": dict(name="Unblinking Guardian", base=TH + "eldritch_guardian", min_tier=3, chance=0.03, biomes=[TH + "eldritch"], health=140, hit=14, scale=1.3,
                                notice="minecraft:entity.elder_guardian.ambient",
                                # the pupil is on the underside of the block, so it is tipped to look outward
                                sign={"closed": "betternether:eyeball", "open": "betternether:eyeball", "ring": 3, "size": [0.35, 0.35, 0.35], "height": 2.9, "behind": 1.15, "turn": 90, "shine": "closed"},
                                # 2 2 4 4 6 6 8 8 10 10: who never breaks the line takes 60
                                moves=[{"id": "gaze", "windup": 30, "ticks": 100, "rest": 160, "range": 20, "damage": 2},
                                       {"id": "second_mouth", "windup": 30, "ticks": 5, "rest": 120, "range": 24, "damage": 10}],
                                loot=[(TH + "eldritch_eye", 1, 1)]),
    "rift_stalker": dict(name="Rift Stalker", base=LM + "chorusling", min_tier=4, chance=0.03, biomes=["#convergence:legends/chorusling"], health=140, hit=21, scale=1.15,
                         notice="minecraft:entity.enderman.scream",
                         sign={"closed": "minecraft:chorus_flower", "open": "minecraft:air", "ring": 2, "size": [0.4, 0.4, 0.4], "height": 3.8, "behind": 0.6, "shine": "closed"},
                         moves=[{"id": "anchors", "away": 7, "heal": 2, "block": "minecraft:chorus_flower"},
                                {"id": "leap", "windup": 25, "ticks": 1, "rest": 140},
                                {"id": "trade", "rest": 160}],
                         loot=[(LM + "infected_chorus_fruit", 4, 4), (LM + "enderitium_gem", 2, 2)]),
    # wing, folded: where the wind trails start, to the side, above the feet and forward, for this scale
    "gale_tyrant": dict(name="Gale Tyrant", base=UP + "duskwing", min_tier=4, chance=0.03, biomes=[UP + b for b in ("drifting_archipelago", "rustworks", "gilded_ridge", "hanging_roots", "mistsea")] + ["#minecraft:is_end"],
                        health=120, hit=21, scale=2.2, notice="minecraft:entity.phantom.swoop",
                        moves=[{"id": "hunt", "range": 32, "wing": [2.2, 1.1, 0.2], "folded": [1.35, 1.45, -0.25]},
                               {"id": "slipstream", "windup": 30, "ticks": 30, "rest": 180, "range": 20, "speed": 0.9},
                               {"id": "plume_ring", "windup": 30, "ticks": 40, "rest": 160, "range": 20, "inner": 2, "outer": 6, "damage": 8}],
                        loot=[(UP + "duskwing_plume", 4, 4)]),
    # Brutes come by Cataclysm's own rules and rarely, so it also takes the place of a Deepling
    "tide_reaver": dict(name="Tide Reaver", base=CA + "deepling_brute", min_tier=5, chance=0.1, instead_of={CA + "deepling": 0.03}, biomes=["#minecraft:is_deep_ocean"], health=180, hit=21, scale=1.2,
                        notice="minecraft:entity.drowned.ambient_water",
                        # around the body, for it lies flat when it swims and a crown would hang in the water
                        sign={"closed": "minecraft:horn_coral_block", "open": "minecraft:horn_coral_block", "ring": 4, "size": [0.3, 0.5, 0.3], "height": 1.1, "behind": 1.75, "shine": "closed"},
                        moves=[{"id": "beached", "takes": 1.5, "gives": 0.5},
                               {"id": "undertow", "windup": 30, "ticks": 60, "rest": 180, "range": 14, "pull": 0.15},
                               {"id": "harpoon", "windup": 30, "ticks": 5, "rest": 140, "range": 16, "damage": 14}],
                        loot=[(CA + "lacrima", 2, 2)]),
}


def _mobs(g, mods):
    """Mob names of the mods, by their English names: every mob we use has one."""
    found = set()
    for f in sorted(os.listdir(g.mods_dir)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            with zipfile.ZipFile(os.path.join(g.mods_dir, f)) as z:
                names = set(z.namelist())
                for m in mods:
                    if f"assets/{m}/lang/en_us.json" in names:
                        found |= {f"{m}:{x}" for x in re.findall(r'"entity\.' + m + r'\.([a-z0-9_]+)"\s*:', z.read(f"assets/{m}/lang/en_us.json").decode("utf-8", "replace"))}
    return found


def build(g):
    here = lambda i: i.lstrip("#").split(":")[0] in ("minecraft", "c", "convergence") or g.has(i.lstrip("#").split(":")[0])
    used = [d for t in TIERS for d in t[3]] + [m for v in GATES.values() for m in v[2]] + [m for v in PATROLS.values() for m in v[2]] + [v[1] for v in GUESTS.values()] + [e["base"] for e in ELITES.values()] + [e["guards"]["entity"] for e in ELITES.values() if "guards" in e]
    known = _mobs(g, {i.split(":")[0] for i in used if not i.startswith("minecraft:")})
    bad = sorted({i for i in used if not i.startswith("minecraft:") and here(i) and i not in known})
    if bad:
        raise SystemExit(f"96b_world_tiers: no such mob: {', '.join(bad)}")
    out = "data/worldtiers/worldtiers/"
    for n, (name, line, icon, deeds) in enumerate(TIERS):
        g.file(f"{out}tiers/{n}.json", {"tier": n, "name": name, "line": line, "deeds": [{"kill": d, **({"last": True} if d in SWARMS else {})} for d in deeds if here(d)]})
        if n:  # given by the mod; the quest book reads them. The mod announces the tier itself, so no toast and no chat line
            adv = {"display": {"icon": {"id": icon}, "title": name, "description": line, "show_toast": False, "announce_to_chat": False},
                   "criteria": {"tier": {"trigger": "minecraft:impossible"}}}
            if n > 1:
                adv["parent"] = f"worldtiers:tier_{n - 1}"
            else:
                adv["display"]["background"] = "minecraft:textures/block/deepslate_tiles.png"
            g.file(f"data/worldtiers/advancement/tier_{n}.json", adv)
    for name, (tier, plain, mobs) in GATES.items():
        mobs = [m for m in mobs if here(m)]
        if mobs:
            g.file(f"{out}gates/{name}.json", {"entities": mobs, "min_tier": tier, "max_block_light": 0, "vanilla_rule": plain})
    for name, (day, share, mobs) in PATROLS.items():
        mobs = [m for m in mobs if here(m)]
        if mobs:
            g.file(f"{out}patrols/{name}.json", {"entities": mobs, "first_day": day, "share": share})
    for name, (tier, mob, weight, (lo, hi), biomes, more) in GUESTS.items():
        biomes = [b for b in biomes if here(b)]
        if here(mob) and biomes:
            g.file(f"{out}guests/{name}.json", {"min_tier": tier, "entity": mob, "weight": weight, "min": lo, "max": hi, "biomes": biomes, **more})
    for name, e in ELITES.items():
        if not here(e["base"]):
            continue
        drops = [d for d in e["loot"] if here(d[0])]
        g.need(*[d[0] for d in drops])
        pools = [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": i, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}, *more]}]} for i, lo, hi, *more in drops]
        if g.has("thaumaturge"):
            pools.append({"rolls": 1, "entries": [{"type": "minecraft:loot_table", "value": BAG}]})
        g.file(f"data/worldtiers/loot_table/elites/{name}.json", {"type": "minecraft:entity", "pools": pools})
        g.file(f"{out}elites/{name}.json", {**e, "loot": f"worldtiers:elites/{name}"})
