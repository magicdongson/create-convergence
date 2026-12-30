"""Thaumaturge aspects for boss trophies and drops that have no recipe, so they can be scanned, melted and infused."""
REQUIRES = ["thaumaturge"]

A = {
    "betterend:thallasium_raw": dict(metallum=15, alienis=5), "betterend:ender_shard": dict(alienis=10, motus=5), "betterend:raw_amber": dict(vinculum=5, vitreus=5),
    "betterend:crystal_shards": dict(vitreus=10, lux=5), "betterend:silk_fiber": dict(bestia=5, alienis=5), "betterend:gelatine": dict(aqua=5, bestia=5),
    "betternether:cincinnasite": dict(metallum=10, ignis=5), "betternether:nether_ruby": dict(vitreus=15, ignis=10), "betternether:black_apple": dict(herba=5, tenebrae=5),
    "upfall:raw_nimbusite": dict(metallum=15, aer=10), "upfall:levitite_shard": dict(vitreus=10, volatus=10), "upfall:kairite_dust": dict(machina=5, potentia=5),
    "upfall:lumen_shard": dict(vitreus=5, lux=10), "upfall:cloud_pearl": dict(aer=10, vitreus=5), "upfall:mist_gel": dict(aer=5, aqua=5), "upfall:duskwing_plume": dict(volatus=10, tenebrae=5),
    "upfall:cragmaw_fang": dict(bestia=5, aversio=10), "upfall:down_tuft": dict(bestia=5, aer=5), "upfall:cloudberry": dict(herba=5, aer=5), "upfall:fold_shard": dict(vacuos=15, alienis=15),
    "upfall:fold_heart": dict(vacuos=30, alienis=30, potentia=20), "upfall:raw_skygrazer_meat": dict(bestia=5, victus=5), "upfall:flicker_shard": dict(vitreus=5, sensus=10),
    "arsdelight:wilden_meat": dict(bestia=5, praecantatio=5), "arsdelight:chimera_meat": dict(bestia=15, praecantatio=10), "arsdelight:chimera_horn": dict(bestia=10, praecantatio=15),
    "farmers_spell:foodgeist_seasoning": dict(spiritus=5, victus=10), "farmers_spell:icy_egg": dict(gelum=10, bestia=5), "farmers_spell:amethyst_beetroot": dict(herba=5, vitreus=5),
    "farmers_spell:goodberry": dict(herba=5, victus=5), "farmers_spell:vex_ginger": dict(herba=5, spiritus=5),
    "naturalist:hide": dict(bestia=5, praemunio=5), "naturalist:fur": dict(bestia=5), "naturalist:fat": dict(bestia=5, ignis=5), "naturalist:antler": dict(bestia=5, aversio=5),
    "naturalist:tooth": dict(bestia=5, aversio=5), "naturalist:venison": dict(bestia=5, victus=5), "naturalist:bushmeat": dict(bestia=5, victus=5), "naturalist:mammoth_meat": dict(bestia=10, victus=10),
    "naturalist:scorpion_poison_gland": dict(bestia=5, aversio=10), "naturalist:snail_shell": dict(bestia=5, praemunio=5), "naturalist:crab_meat": dict(bestia=5, aqua=5), "naturalist:glow_goop": dict(lux=10),
    "ars_nouveau:wilden_horn": dict(bestia=10, praecantatio=5), "ars_nouveau:wilden_spike": dict(bestia=5, aversio=10),
    "ars_nouveau:wilden_wing": dict(bestia=5, volatus=10),
    "cataclysm:amethyst_crab_meat": dict(bestia=5, victus=10, vitreus=5), "cataclysm:amethyst_crab_shell": dict(vitreus=15, praemunio=15),
    "cataclysm:athame": dict(aversio=10, aqua=10, metallum=5), "cataclysm:chitin_claw": dict(bestia=5, praemunio=10, aqua=5),
    "cataclysm:coral_chunk": dict(aqua=10, terra=5), "cataclysm:crystallized_coral_fragments": dict(aqua=10, vitreus=10),
    "cataclysm:dying_ember": dict(ignis=15, spiritus=5), "cataclysm:burning_ashes": dict(ignis=15, mortuus=5),
    "cataclysm:essence_of_the_storm": dict(potentia=30, aer=30, aqua=20), "cataclysm:gauntlet_of_guard": dict(praemunio=30, alienis=20, vacuos=20),
    "cataclysm:infernal_forge": dict(ignis=30, instrumentum=30, metallum=20), "cataclysm:kobolediator_skull": dict(mortuus=15, terra=10),
    "cataclysm:koboleton_bone": dict(mortuus=5, terra=5), "cataclysm:lacrima": dict(aqua=10, spiritus=10),
    "cataclysm:lava_power_cell": dict(ignis=20, potentia=20, machina=10), "cataclysm:lionfish": dict(bestia=5, aqua=5, aversio=5),
    "cataclysm:monstrous_horn": dict(bestia=20, ignis=20, aversio=10), "cataclysm:remnant_skull": dict(mortuus=20, terra=20),
    "cataclysm:sandstorm_in_a_bottle": dict(aer=25, terra=25, motus=15), "cataclysm:tidal_claws": dict(aqua=30, aversio=20, instrumentum=10),
    "cataclysm:void_core": dict(vacuos=30, alienis=20, praecantatio=20), "cataclysm:void_jaw": dict(vacuos=10, bestia=5, alienis=5),
    "cataclysm:ignitium_ingot": dict(metallum=20, ignis=30), "cataclysm:witherite_ingot": dict(metallum=20, mortuus=20, machina=10),
    "cataclysm:cursium_ingot": dict(metallum=20, spiritus=20, tenebrae=10), "cataclysm:ancient_metal_ingot": dict(metallum=15, terra=10),
    "cataclysm:black_steel_ingot": dict(metallum=15, gelum=5), "cataclysm:abyssal_egg": dict(aqua=20, alienis=20, victus=10),
    "ec_ad:sculk_toxin": dict(tenebrae=10, aversio=10), "ec_ad:raptor_talon": dict(bestia=10, aversio=10),
    "ec_ad:chorus_fossil": dict(alienis=15, bestia=10), "ec_ad:lush_core": dict(herba=20, victus=15),
    "ec_ad:coral_rib": dict(aqua=15, bestia=10), "ec_ad:obsidian_horn": dict(ignis=10, terra=15, bestia=10),
    "ec_ad:mossy_claw": dict(herba=10, bestia=10), "irons_spellbooks:divine_soulshard": dict(spiritus=30, lux=20, praecantatio=20),
    "irons_spellbooks:arcane_essence": dict(praecantatio=5, spiritus=2),
    "subterrous:raw_wolfram": dict(metallum=15, ordo=5), "subterrous:wolfram_ingot": dict(metallum=15, ordo=5),
    "undead_revamp2:acidsack": dict(aversio=5, aqua=5, perditio=5), "undead_revamp2:cloogerribs": dict(mortuus=5, bestia=5),
    "undead_revamp2:heavytooth": dict(mortuus=5, aversio=5), "undead_revamp2:huntereye": dict(sensus=15, tenebrae=5),
    "undead_revamp2:rawbostrox": dict(metallum=10, exanimis=5), "undead_revamp2:suckermemebrane": dict(bestia=5, victus=5),
    "undead_revamp2:the_somnolenceextract": dict(spiritus=15, tenebrae=15), "undead_revamp2:devilurchin": dict(aqua=5, aversio=10),
    "undead_revamp2:beespheromones": dict(sensus=10, bestia=5),
    "wan_ancient_beasts:toxlacanth": dict(bestia=5, aqua=5, aversio=5), "wan_ancient_beasts:raw_ancient_meat": dict(bestia=5, victus=5),
    "wan_ancient_beasts:glider_feather": dict(volatus=10, bestia=5), "wan_ancient_beasts:crusher_spike": dict(terra=5, aversio=10),
    "wan_ancient_beasts:eater_tooth": dict(bestia=10, aversio=5),
    # materials of the magic mods and Cataclysm that no recipe makes (Thaumaturge works the rest out from recipes)
    "ars_nouveau:magebloom": dict(herba=5, praecantatio=5), "ars_nouveau:drygmy_shard": dict(terra=5, bestia=5, praecantatio=5),
    "ars_nouveau:starbuncle_shards": dict(motus=5, desiderium=5, praecantatio=5), "ars_nouveau:whirlisprig_shards": dict(herba=5, aer=5, praecantatio=5),
    "ars_nouveau:wixie_shards": dict(alkimia=5, sensus=5, praecantatio=5), "ars_nouveau:bombegranate_pod": dict(herba=5, ignis=5),
    "ars_nouveau:frostaya_pod": dict(herba=5, gelum=5), "ars_nouveau:mendosteen_pod": dict(herba=5, victus=5), "ars_nouveau:bastion_pod": dict(herba=5, praemunio=5),
    "ars_nouveau:fire_essence": dict(ignis=10, praecantatio=4), "ars_nouveau:water_essence": dict(aqua=10, praecantatio=4),
    "ars_nouveau:air_essence": dict(aer=10, praecantatio=4), "ars_nouveau:earth_essence": dict(terra=10, praecantatio=4),
    "ars_nouveau:abjuration_essence": dict(praemunio=10, praecantatio=4), "ars_nouveau:conjuration_essence": dict(permutatio=10, praecantatio=4),
    "ars_nouveau:manipulation_essence": dict(motus=10, praecantatio=4),
    "irons_spellbooks:raw_mithril": dict(metallum=10, praecantatio=10), "irons_spellbooks:mithril_ore": dict(terra=5, metallum=10, praecantatio=10),
    "irons_spellbooks:deepslate_mithril_ore": dict(terra=5, metallum=10, praecantatio=10), "irons_spellbooks:pyrium_ingot": dict(metallum=20, ignis=25),
    "irons_spellbooks:cinder_essence": dict(ignis=10, praecantatio=5),
    "irons_spellbooks:frozen_bone": dict(mortuus=5, gelum=10), "irons_spellbooks:permafrost_shard": dict(gelum=15, vitreus=5), "irons_spellbooks:icy_fang": dict(gelum=10, aversio=5),
    "irons_spellbooks:hogskin": dict(bestia=5, praemunio=5), "irons_spellbooks:dragonskin": dict(bestia=15, praemunio=15, alienis=10),
    "irons_spellbooks:ice_spider_egg": dict(bestia=5, gelum=5, victus=5), "irons_spellbooks:lightning_bottle": dict(potentia=15, aer=5),
    "irons_spellbooks:bloody_vellum": dict(victus=5, cognitio=5), "irons_spellbooks:ancient_knowledge_fragment": dict(cognitio=15, alienis=5),
    "irons_spellbooks:dead_king_phylactery_shard": dict(mortuus=15, spiritus=15), "irons_spellbooks:cinderous_soul_rune": dict(ignis=15, spiritus=15, praecantatio=10),
    "cataclysm:azure_seastone": dict(terra=5, aqua=5), "cataclysm:void_stone": dict(terra=5, vacuos=10), "cataclysm:void_crystal": dict(vitreus=10, vacuos=10),
    "cataclysm:void_shard": dict(vitreus=5, vacuos=5), "cataclysm:void_infused_end_stone_bricks": dict(terra=5, alienis=5, vacuos=5),
    "cataclysm:enderite_ingot": dict(metallum=20, alienis=20, vacuos=10), "cataclysm:lionfish_spike": dict(aqua=5, aversio=5),
    "cataclysm:pointed_icicle": dict(gelum=10, aversio=2), "cataclysm:strange_key": dict(alienis=10, instrumentum=10),
    "legendary_monsters:frozen_rune": dict(gelum=25, praecantatio=10), "legendary_monsters:primal_ice_shard": dict(gelum=15, vitreus=5), "legendary_monsters:air_rune": dict(aer=25, praecantatio=10),
    "legendary_monsters:cloud_rod": dict(aer=10, volatus=10), "legendary_monsters:nature_crystal": dict(herba=20, vitreus=10, victus=10), "legendary_monsters:anchor_handle": dict(metallum=20, vinculum=10),
    "legendary_monsters:corrupted_soul": dict(spiritus=25, vitium=5), "legendary_monsters:crystal_of_sandstorm": dict(terra=15, aer=10, vitreus=10), "legendary_monsters:ancient_sandstone_shard": dict(terra=5, ordo=2),
    "legendary_monsters:dinosaur_bone": dict(mortuus=10, bestia=10), "legendary_monsters:lava_eaters_skin": dict(ignis=10, bestia=5, praemunio=5), "legendary_monsters:withered_bone": dict(mortuus=15, exanimis=10),
    "legendary_monsters:withered_horn": dict(mortuus=15, aversio=15), "legendary_monsters:warped_mushroom_cap_part": dict(herba=5, motus=10, alienis=5), "legendary_monsters:chorus_crystal": dict(alienis=20, motus=15, vitreus=5),
    "legendary_monsters:infected_chorus_fruit": dict(herba=5, alienis=5, vitium=2), "legendary_monsters:large_shulker_shell": dict(alienis=15, praemunio=20), "legendary_monsters:portal_shard": dict(alienis=30, vacuos=20, motus=20),
    "legendary_monsters:eye_crystal": dict(sensus=20, alienis=15), "legendary_monsters:enderitium_gem": dict(alienis=15, vitreus=10), "legendary_monsters:metal_debris": dict(metallum=5, mortuus=2),
    "legendary_monsters:knights_sword_blade_half": dict(metallum=10, aversio=5), "legendary_monsters:long_stick_half": dict(herba=5, instrumentum=2), "legendary_monsters:ancient_spike": dict(terra=5, aversio=5),
    "the_ravenous:screecher_echolocation_organ": dict(bestia=10, sensus=20), "yagm:ghost_pearl": dict(spiritus=15, alienis=5),
    # Throwback: what no recipe makes
    "throwback:blood_of_the_devourer": dict(victus=15, bestia=10, vitium=5), "throwback:redstone_geode": dict(potentia=15, vitreus=5), "throwback:frigid_scraps": dict(gelum=10, bestia=5),
    "throwback:desert_fossil": dict(mortuus=5, terra=5, bestia=5), "throwback:thunderstone": dict(potentia=10, vitreus=5, aer=5), "throwback:ice_shard": dict(gelum=5, vitreus=5),
    "throwback:life_crystal_item": dict(victus=30, vitreus=15), "throwback:bug_meat": dict(bestia=5, victus=5), "throwback:spiketail_leg": dict(bestia=5, victus=5, gelum=5),
    "throwback:mantis_eye": dict(sensus=10, bestia=5), "throwback:boulder_rod": dict(terra=15, praecantatio=5), "throwback:billow_rod": dict(aqua=15, praecantatio=5),
    "throwback:jungle_spores": dict(herba=5, aversio=5), "throwback:frigid_pear": dict(gelum=5, herba=5), "throwback:limestone": dict(terra=5), "throwback:niveus": dict(terra=5, gelum=2),
    "throwback:ferralsol": dict(terra=5), "throwback:mudstones": dict(terra=5, aqua=2),
}


def build(g):
    vals = {}
    for item, asp in A.items():
        if not g.has(item.split(":")[0]):
            continue
        g.need(item)
        for a in asp:
            if f"thaumaturge:{a}" not in g.aspects:
                raise SystemExit(f"{item}: no such aspect {a}")
        vals[item] = {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": item.split(":")[0]}],
                      "value": [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in asp.items()]}
    g.file("data/thaumaturge/data_maps/item/base_aspects.json", {"values": vals})
