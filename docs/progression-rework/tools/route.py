"""The shortest route through the ages, checked against the build.

    python route.py <build folder> <route.json> <ROUTE.md>

The steps below are chosen by hand. The script checks them: the source exists and gives the item, everything it takes is open in that age,
a step never takes something a later step makes, and the proof of an age cannot be had without the proof items named beside it.
It says nothing about playing time, travel, fights or whether a machine runs: that is for the game.
"""
import json, math, sys
from packdata import load
from ways import build, reach
from gate_check import made
from dependency_graph import ages

# age: name, place, steps (item, count, source, note), proof (item, source, earlier items it must need), deed, bottleneck (item, amount, why, basis)
ROUTE = [
 (0, "Survival", "Overworld", [
   ("minecraft:iron_ingot", 1, "minecraft:iron_ingot_from_smelting_raw_iron", "any iron ore"),
   ("create:andesite_alloy", 1, "create:crafting/materials/andesite_alloy", "2 andesite and 2 iron nuggets, by hand")],
  ("create:andesite_alloy", "create:crafting/materials/andesite_alloy", []), None,
  ("minecraft:iron_ingot", "1 iron ingot for 4 alloy", "Nothing is scarce here. Iron is the first thing the next age eats", "guess")),
 (1, "Andesite", "Overworld, one trip to the Nether", [
   ("create:andesite_casing", 1, "create:item_application/andesite_casing_from_log", ""),
   ("create:water_wheel", 1, "create:crafting/kinetics/water_wheel", "first power"),
   ("create:mechanical_press", 1, "create:crafting/kinetics/mechanical_press", ""),
   ("create:iron_sheet", 4, "create:pressing/iron_ingot", ""),
   ("create:mechanical_mixer", 1, "create:crafting/kinetics/mechanical_mixer", ""),
   ("dim:nether", 1, "access:dim:nether", "obsidian portal"),
   ("create:empty_blaze_burner", 1, "create:crafting/kinetics/empty_blaze_burner", "4 iron sheets around netherrack"),
   ("create:blaze_burner", 1, "code:create:blaze_burner", "use the empty burner on a blaze")],
  ("create:blaze_burner", "code:create:blaze_burner", ["dim:nether"]), (["undead_revamp2:thedungeon", "undead_revamp2:clogger"], 1),
  ("create:blaze_burner", "1 blaze", "The first Nether fortress: finding it and living through it", "guess")),
 (2, "Brass", "Overworld, Nether", [
   ("create:brass_ingot", 2, "create:mixing/brass_ingot", "copper and zinc over the burner"),
   ("create:brass_casing", 1, "create:item_application/brass_casing_from_log", ""),
   ("create:electron_tube", 1, "create:crafting/materials/electron_tube", ""),
   ("create:deployer", 1, "create:crafting/kinetics/deployer", ""),
   ("create:golden_sheet", 1, "create:pressing/gold_ingot", ""),
   ("subterrous:raw_wolfram", 1, "world:subterrous:deepslate_wolfram_ore", "deep down"),
   ("subterrous:wolfram_ingot", 1, "subterrous:wolfram_ingot_from_smelting_raw_wolfram", ""),
   ("subterrous:wolfram_nugget", 5, "subterrous:wolfram_nugget", "9 from one ingot"),
   ("create:precision_mechanism", 1, "create:sequenced_assembly/precision_mechanism", "5 rounds, works 4 times in 5")],
  ("create:precision_mechanism", "create:sequenced_assembly/precision_mechanism", ["create:andesite_alloy", "subterrous:wolfram_nugget"]),
  (["legendary_monsters:posessed_paladin", "legendary_monsters:cloud_golem"], 2),
  ("subterrous:wolfram_nugget", "5 a try, 6.25 on average for one mechanism", "The first wolfram ore. All four last pieces, their cakes, the coil and the apparatus take about 37 mechanisms: some 231 nuggets or 26 ingots", "counted")),
 (3, "Electric", "Overworld, Nether", [
   ("create:mechanical_crafter", 13, "create:crafting/kinetics/mechanical_crafter", "the alternator fills 13 at once; 3 from one craft"),
   ("createaddition:rolling_mill", 1, "createaddition:crafting/rolling_mill", ""),
   ("subterrous:wolfram_rod", 1, "convergence:rolling/wolfram_rod", "4 from one ingot"),
   ("createaddition:capacitor", 2, "createaddition:crafting/capacitor_1", ""),
   ("createaddition:copper_spool", 3, "createaddition:crafting/copper_spool", ""),
   ("createaddition:electrum_ingot", 2, "createaddition:mixing/electrum", "gold and silver over the burner"),
   ("betternether:cincinnasite", 6, "world:betternether:cincinnasite_ore", "Nether"),
   ("betternether:cincinnasite_ingot", 6, "betternether:cincinnasite_ingot_from_shard_smelting", ""),
   ("createaddition:alternator", 1, "createaddition:mechanical_crafting/alternator", "first electricity"),
   ("subterrous:sparkgel", 8, "loot:subterrous:entities/sparkslime", "deep caves; any lightning focus will do"),
   ("irons_spellbooks:energized_core", 1, "irons_spellbooks:energized_core", "8 lightning focuses around a copper block"),
   ("create:precision_mechanism", 2, "create:sequenced_assembly/precision_mechanism", "beyond the first one"),
   ("createaddition:tesla_coil", 1, "createaddition:mechanical_crafting/tesla_coil", "")],
  ("createaddition:tesla_coil", "createaddition:mechanical_crafting/tesla_coil", ["create:andesite_alloy", "create:brass_casing", "create:precision_mechanism"]),
  (["legendary_monsters:withered_abomination"], 3),
  ("irons_spellbooks:lightning_focus", "8 for one core", "Sparkgel from Sparkslimes is the plain way. Air essence and a cloud rod count too. An Aer crystal breaks into an essentia crystal, which does not", "counted")),
 (4, "Arcane", "Nether, Overworld below y -38, Outer Lands", [
   ("minecraft:ancient_debris", 4, "world:minecraft:ancient_debris", "Nether"),
   ("minecraft:netherite_scrap", 4, "minecraft:netherite_scrap", ""),
   ("minecraft:netherite_ingot", 1, "minecraft:netherite_ingot", "4 scrap and 4 gold"),
   ("minecraft:netherite_upgrade_smithing_template", 1, "loot:minecraft:chests/bastion_treasure", "bastion"),
   ("minecraft:netherite_pickaxe", 1, "minecraft:netherite_pickaxe_smithing", "opens mithril"),
   ("irons_spellbooks:raw_mithril", 1, "world:irons_spellbooks:deepslate_mithril_ore", "y -63 to -38, veins of up to 3"),
   ("create:mechanical_crafter", 21, "create:crafting/kinetics/mechanical_crafter", "the wheels fill 21 at once"),
   ("create:crushing_wheel", 2, "create:mechanical_crafting/crushing_wheel", "one craft gives the pair"),
   ("create_wizardry:crushed_mithril", 1, "irons_spellbooks:crushing/raw_mithril", ""),
   ("create_wizardry:mithril_nugget", 4, "create_wizardry:splashing/crushed_mithril", "9 from one ore"),
   ("ars_nouveau:source_gem", 1, "ars_nouveau:imbuement_amethyst", ""),
   ("ars_nouveau:sourcestone", 2, "ars_nouveau:sourcestone", ""),
   ("createaddition:electrum_ingot", 2, "createaddition:mixing/electrum", ""),
   ("ars_nouveau:enchanting_apparatus", 1, "ars_nouveau:enchanting_apparatus", "")],
  ("ars_nouveau:enchanting_apparatus", "ars_nouveau:enchanting_apparatus", ["create:andesite_alloy", "create:precision_mechanism", "createaddition:electrum_ingot", "create_wizardry:mithril_nugget"]),
  (["thaumaturge:eldritch_hierophant", "thaumaturge:eldritch_warden", "thaumaturge:eldritch_golem", "thaumaturge:cultist_portal_greater", "thaumaturge:taintacle_giant", "ars_nouveau:wilden_boss", "irons_spellbooks:dead_king"], 4),
  ("irons_spellbooks:raw_mithril", "1 for the apparatus, 8 for the two gyros of the key", "Rare and deep: 7 tries a chunk, veins of up to 3, thrown away wherever they touch air. One raw ore is 9 nuggets, a quarter of an ingot", "counted")),
 (5, "Skyward", "End, Nether, Overworld above y 200, the Upfall", [
   ("minecraft:ender_eye", 12, "minecraft:ender_eye", "ender pearl and blaze powder; the portal takes up to 12"),
   ("dim:end", 1, "access:dim:end", "stronghold, then the dragon"),
   ("aeronautics:end_stone_powder", 8, "aeronautics:crushing/end_stone_powder", ""),
   ("thaumaturge:amber", 2, "thaumaturge:amber_from_ore", "any amber will do"),
   ("aeronautics:levitite", 1, "convergence:compacting/levitite", "1000 mB of blend, two mixes"),
   ("minecraft:elytra", 1, "loot:lootr:chests/elytra", "End ship"),
   ("irons_spellbooks:mithril_scrap", 8, "irons_spellbooks:mithril_scrap", "9 nuggets each"),
   ("irons_spellbooks:mithril_ingot", 2, "irons_spellbooks:mithril_ingot_from_scrap", "4 scrap each"),
   ("simulated:gyroscopic_mechanism", 2, "simulated:sequenced_assembly/gyroscopic_mechanism", "5 rounds, works 9 times in 10"),
   ("minecraft:wither_skeleton_skull", 3, "loot:minecraft:entities/wither_skeleton", "Nether fortress"),
   ("minecraft:nether_star", 1, "code:minecraft:nether_star", "the Wither"),
   ("upfall:skyward_key", 1, "upfall:skyward_key", ""),
   ("betterend:thallasium_ingot", 1, "betterend:thallasium_ingot_furnace_raw_smelting", "End"),
   ("betterend:terminite_ingot", 1, "convergence:mixing/terminite_from_thallasium", ""),
   ("create:blaze_cake", 1, "create:filling/blaze_cake", "for the superheat"),
   ("betterend:aeternium_ingot", 1, "convergence:mixing/aeternium", "terminite and netherite, superheated"),
   ("upfall:halo_frame", 8, "upfall:halo_frame", "one craft; how many the smallest ring takes: not checked"),
   ("dim:upfall", 1, "access:dim:upfall", "ring above y 200 in the Overworld, key on the ring")],
  ("dim:upfall", "access:dim:upfall", ["create:andesite_alloy", "dim:nether", "dim:end", "irons_spellbooks:mithril_ingot", "simulated:gyroscopic_mechanism", "minecraft:nether_star", "upfall:skyward_key"]),
  (["legendary_monsters:the_obliterator", "upfall:fold_warden"], 5),
  ("irons_spellbooks:mithril_ingot", "2 ingots, 8 raw ore", "Two gyros. The Wither and the elytra are one fight and one search; mithril is the only part that has to be dug in numbers", "counted")),
 (6, "Boss Gauntlet", "every dimension", [
   ("minecraft:nether_star", 1, "code:minecraft:nether_star", "a second Wither"),
   ("boss:the_harbinger", 1, "access:boss:the_harbinger", "the star wakes it"),
   ("cataclysm:witherite_ingot", 1, "cataclysm:witherite_ingot", "one kill gives a block, 9 ingots"),
   ("cataclysm:abyss_eye", 1, "cataclysm:abyss_eye", ""),
   ("cataclysm:abyssal_sacrifice", 1, "cataclysm:abyssal_sacrifice", "takes the Abyss Eye"),
   ("cataclysm:abyssal_egg", 1, "loot:cataclysm:entities/the_leviathan", "1 a kill"),
   ("cataclysm:flame_eye", 1, "cataclysm:flame_eye", ""),
   ("cataclysm:dying_ember", 3, "loot:cataclysm:entities/ignited_revenant", ""),
   ("cataclysm:burning_ashes", 1, "cataclysm:burning_ashes", "takes the Flame Eye"),
   ("cataclysm:ignitium_ingot", 1, "loot:cataclysm:entities/ignis", "3 a kill"),
   ("cataclysm:cursium_ingot", 1, "loot:cataclysm:entities/maledictus", "3 or 4 a kill"),
   ("cataclysm:essence_of_the_storm", 1, "loot:cataclysm:entities/scylla", "3 or 4 a kill"),
   ("cataclysm:gauntlet_of_guard", 1, "loot:cataclysm:entities/ender_guardian", "1 a kill"),
   ("cataclysm:void_core", 1, "loot:cataclysm:entities/ender_golem", "1 a kill"),
   ("cataclysm:ancient_metal_ingot", 1, "loot:cataclysm:entities/koboleton", "or the Ancient Remnant's block"),
   ("cataclysm:monstrous_horn", 1, "loot:cataclysm:entities/netherite_monstrosity", "1 a kill"),
   ("irons_spellbooks:divine_soulshard", 1, "loot:irons_spellbooks:entities/fire_boss", "1 a kill"),
   ("upfall:kairite_gear", 1, "upfall:kairite_gear_from_dust", "one in every cake; ore or dust from the Upfall"),
   ("create:mechanical_crafter", 25, "create:crafting/kinetics/mechanical_crafter", "five by five"),
   ("create:creative_blaze_cake", 1, "convergence:mechanical_crafting/creative_blaze_cake", "")],
  ("create:creative_blaze_cake", "convergence:mechanical_crafting/creative_blaze_cake", ["create:andesite_alloy", "dim:nether", "create:brass_casing", "create:precision_mechanism", "createaddition:electrum_ingot", "irons_spellbooks:mithril_ingot", "dim:end", "upfall:skyward_key", "dim:upfall", "upfall:kairite_gear", "simulated:gyroscopic_mechanism", "minecraft:nether_star"]),
  (["cataclysm:netherite_monstrosity"], 6),
  ("cataclysm:abyssal_egg", "nine fights for one cake", "Harbinger, Leviathan, Ignis, Maledictus, Scylla, Ender Guardian, Ender Golem, Netherite Monstrosity and the Fire Boss, one kill each", "counted")),
 (7, "Convergence", "every dimension", [
   ("create:creative_blaze_cake", 4, "convergence:mechanical_crafting/creative_blaze_cake", "one a core, used up; the one from Age VI counts"),
   ("advancednetherite:netherite_diamond_ingot", 4, "convergence:mixing/netherite_diamond_ingot", "4 for the alloy only; the netherite diamond armor takes its own"),
   ("supergear:convergent_alloy", 32, "convergence:supergear/convergent_alloy", "nine metals give 8, one batch a piece"),
   ("supergear:convergence_core", 4, "convergence:ritual/convergence_core", "ten trophies and a cake each"),
   ("supergear:convergence_helmet_frame", 1, "convergence:supergear/helmet_frame", ""),
   ("supergear:convergence_chestplate_frame", 1, "convergence:supergear/chestplate_frame", ""),
   ("supergear:convergence_leggings_frame", 1, "convergence:supergear/leggings_frame", "takes a gyro"),
   ("supergear:convergence_boots_frame", 1, "convergence:supergear/boots_frame", ""),
   ("supergear:convergence_helmet", 1, "convergence:apparatus/convergence_helmet", "10,000 source"),
   ("supergear:convergence_chestplate", 1, "convergence:apparatus/convergence_chestplate", "10,000 source"),
   ("supergear:convergence_leggings", 1, "convergence:apparatus/convergence_leggings", "10,000 source"),
   ("supergear:convergence_boots", 1, "convergence:apparatus/convergence_boots", "10,000 source")],
  ("supergear:convergence_chestplate", "convergence:apparatus/convergence_chestplate", ["ars_nouveau:enchanting_apparatus", "upfall:skyward_key", "create:creative_blaze_cake", "create_wizardry:mithril_nugget"]),
  None,
  ("create:creative_blaze_cake", "4 cakes", "Every trophy that drops once a kill is needed four times: see the table of kills", "counted")),
]

# boss, drop, drop per kill (least), needed for all four pieces, what a rematch costs (read in Cataclysm 3.33: the block it leaves takes this eye)
KILLS = [
 ("Ignis", "cataclysm:ignitium_ingot", 3, 12, "`cataclysm:burning_ashes` with a Flame Eye"),
 ("Maledictus", "cataclysm:cursium_ingot", 3, 12, "nothing: the Cursed Tombstone has a cooldown"),
 ("The Leviathan", "cataclysm:abyssal_egg", 1, 4, "`cataclysm:abyssal_sacrifice` with an Abyss Eye"),
 ("Ender Guardian", "cataclysm:gauntlet_of_guard", 1, 4, "`cataclysm:void_eye`"),
 ("Netherite Monstrosity", "cataclysm:monstrous_horn", 1, 4, "`cataclysm:monstrous_eye`"),
 ("Ancient Remnant", "cataclysm:sandstorm_in_a_bottle", 1, 4, "`cataclysm:desert_eye`"),
 ("Scylla", "cataclysm:essence_of_the_storm", 3, 4, "`cataclysm:storm_eye`"),
 ("The Harbinger", "cataclysm:witherite_ingot", 9, 8, "`cataclysm:mech_eye`"),
 ("Ender Golem", "cataclysm:void_core", 1, 4, "not checked"),
 ("Fire Boss", "irons_spellbooks:divine_soulshard", 1, 4, "not checked"),
 ("The Obliterator", "legendary_monsters:portal_shard", 2, 8, "another Eye Crystal; four of the shards go into the Annihilator Armor"),
 ("Possessed Paladin", "legendary_monsters:corrupted_soul", 1, 4, "one stands in each Collapsed Kingdom, so four of them"),
 ("Withered Abomination", "legendary_monsters:withered_bone", 2, 4, "one stands in each Soul Fortress Remains, so two of them"),
 ("Fold Warden", "upfall:fold_heart", 1, 4, "four Fold Shards; he drops 1 to 3 himself"),
 ("Ender Dragon", "irons_spellbooks:dragonskin", 6, 4, "four end crystals, as in the plain game"),
 ("The boss of a maze", "thaumaturge:primordial_pearl", 1, 4, "not checked"),
 ("Unbound Marid", "occultism:marid_essence", 1, 4, "the ritual that summons it"),
 ("Wilden Chimera", "ars_nouveau:wilden_tribute", 1, 4, "not checked"),
 ("The Wither", "minecraft:nether_star", 1, 6, "three skulls; one star is for the key, one for the Harbinger"),
]


def main(build_dir, js, md):
    # The model files a closing item under the age it opens, so the item that ends age N may carry N + 1.
    p = load(build_dir); w = build(p); age = ages(w, True)[0]
    ways = {}
    for way in w.all: ways.setdefault(way[0], []).append(way)
    bad, out, first = [], [], {}
    order = [(a, i, s[0]) for a, _, _, steps, *_ in ROUTE for i, s in enumerate(steps)]
    for a, i, item in order: first.setdefault(item, (a, i))
    for a, name, where, steps, proof, deed, neck in ROUTE:
        rows = []
        for i, (item, n, how, note) in enumerate(steps):
            hit = [x for x in ways.get(how, []) if item in x[3]]
            if not hit: bad.append(f"{a} {item}: {how} does not give it"); continue
            needs = []
            for alt in hit[0][2]:
                open_ = [x for x in alt if age.get(x, 9) <= a]
                if not open_: bad.append(f"{a} {item}: nothing open for {sorted(alt)[:4]}"); continue
                if all(first.get(x, (-1, 0)) > (a, i) for x in open_): bad.append(f"{a} {item}: takes {sorted(open_)[:3]} before it is made")
                needs.append(sorted(open_, key=lambda x: (x not in first, len(x), x))[0] if len(alt) > 1 else open_[0])
            if age.get(item, 9) > a + (item == proof[0]): bad.append(f"{a} {item}: opens in age {age.get(item)}")
            rows.append({"item": item, "count": n, "how": how, "needs": sorted(needs), "note": note})
        item, how, gate = proof
        always, crafted = [], []
        for g in gate:
            if item not in reach(w, ban={g}): always.append(g)
            elif item not in reach(w, made, ban={g}): crafted.append(g)
            else: bad.append(f"{a} proof {item}: can be made without {g}")
        out.append({"age": a, "name": name, "dimension": where, "steps": rows, "proof": {"item": item, "recipe": how, "gate": always, "gate_if_crafted": crafted},
                    "deed": {"entities": deed[0], "tier": deed[1]} if deed else None,
                    "bottleneck": dict(zip(("item", "amount", "why", "basis"), neck))})
    kills = []
    for boss, drop, per, need, again in KILLS:
        if drop not in age: bad.append(f"kill {drop}: unknown")
        kills.append({"boss": boss, "drop": drop, "per_kill": per, "needed": need, "kills": math.ceil(need / per) if per else None, "again": again})
    json.dump({"note": "Made by tools/route.py. Nothing here was tested in the game.", "ages": out, "kills": kills}, open(js, "w", encoding="utf8", newline="\n"), indent=1)
    text = open(md, encoding="utf8").read() if "<!-- table -->" in open(md, encoding="utf8").read() else None
    t = []
    for x in out:
        t += [f"### Age {['0','I','II','III','IV','V','VI','VII'][x['age']]}: {x['name']} ({x['dimension']})", "", "| | Step | Count | From | Note |", "|---|---|---|---|---|"]
        t += [f"| {i + 1} | `{s['item']}` | {s['count']} | `{s['how']}` | {s['note']} |" for i, s in enumerate(x["steps"])]
        g = x["proof"]["gate"]; b = x["bottleneck"]
        t += ["", f"- **Finished when:** `{x['proof']['item']}`" + (", which cannot be had without " + ", ".join(f"`{i}`" for i in g) if g else "")]
        c = x["proof"]["gate_if_crafted"]
        if c: t.append("- **Only a crafted one proves it:** " + ", ".join(f"`{i}`" for i in c) + " can be skipped by finding the item in a chest or on a Brass Colossus")
        if x["deed"]: t.append(f"- **Deed:** one of " + ", ".join(f"`{i}`" for i in x["deed"]["entities"]) + f"; opens world tier {x['deed']['tier']}")
        t += [f"- **Bottleneck** ({b['basis']}): `{b['item']}`, {b['amount']}. {b['why']}.", ""]
    t += ["### Kills for all four pieces", "", "| Boss | Drop | Least per kill | Needed | Kills | To fight it again |", "|---|---|---|---|---|---|"]
    t += [f"| {k['boss']} | `{k['drop']}` | {k['per_kill'] or 'not checked'} | {k['needed']} | {k['kills'] or 'not checked'} | {k['again']} |" for k in kills]
    if text is None: raise SystemExit("ROUTE.md needs the line <!-- table -->")
    open(md, "w", encoding="utf8", newline="\n").write(text.split("<!-- table -->")[0] + "<!-- table -->\n\n" + "\n".join(t) + "\n")
    print("\n".join(bad) or "no fault"); print(sum(len(x["steps"]) for x in out), "steps")


if __name__ == "__main__": main(*sys.argv[1:4])
