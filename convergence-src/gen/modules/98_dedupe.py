"""Recipe clutter (audit 2026-12-22): extra routes that repeat another route for the same item, and exact duplicates.
Each item keeps its native recipe and 2-4 ways at most. Plus one upstream fix (Cataclysm's azure seastone wall
stonecutting recipe made stairs). Ids that no longer exist are skipped."""
REQUIRES = []
DISABLE = [
    ("create_thaumaturgy:milling/grown_crystal", "upstream bug: no results; crashed Kaleidoscope Cookery's JEI plugin (it converts Create milling recipes)"),
    ("occultism:crushing/bone_meal_from_bone", "Same input (bones) and same job as IE crusher/bone_meal (x6) and Create milling/"),
    ("occultism:crushing/blaze_powder_from_rod", "Blaze rod crushing already done by Create crushing and IE crusher (x4); vanilla "),
    ("occultism:crystallize/quartz_from_block", "quartz_block->4 quartz duplicates IE crusher/quartz; keep ore smelting, IE crush"),
    ("occultism:crystallize/amethyst_from_block", "amethyst_block->4 shards duplicates IE crusher/amethyst and convergence:crushing"),
    ("occultism:crafting/gray_paste/blue_ice", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/packed_ice", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/end_stone", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/otherrock", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/blackstone", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/ice", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/calcite", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/obsidian", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("occultism:crafting/gray_paste/otherstone", "Table version of the same dust->block step already done by occultism:crystallize"),
    ("farmersdelight:paper_from_tree_bark", "Strict subset of arsdelight:paper_from_barks (#farmersdelight:barks); keep the t"),
    ("bclib:tag_compass", "Vanilla compass with #c:ingots/iron instead of iron_ingot; effectively a duplica"),
    ("create:crafting/curiosities/cake", "Third hand-craft of cake; keep naturalist/vanilla cake, farmersdelight slices, c"),
    ("irons_spellbooks:filling/arcane_essence_flour_filling", "Four near-identical Create filling variants (dust/cinder flour/sugar/flour); kee"),
    ("irons_spellbooks:filling/arcane_essence_sugar_filling", "See above."),
    ("irons_spellbooks:filling/arcane_essence_cinder_flour_filling", "See above."),
    ("create_dragons_plus:freezing/packed_ice_from_ice", "Same input (ice) as create:splashing/ice; two Create fan routes for one job. Kee"),
    ("create_dragons_plus:freezing/slime_ball_from_magma_cream", "Reverses magma cream (a slime ball + blaze powder recipe); loops. Keep vanilla b"),
    ("betterend:additional_netherite", "2 ancient debris -> 3 scrap (1.5x yield over smelting) is a progression bypass; "),
    ("irons_spellbooks:mithril_scrap_from_ingot", "Blasting an ingot into 4 scrap is a reverse of the nugget/ingot path; keep ore, "),
    ("create_wizardry:arcane_pipe_vertical", "Same recipe as arcane_pipe in a vertical layout (SIS vs SCS); redundant clutter,"),
    ("betternether:blue_obsidian_bricks_slab_stonecutting", "exact duplicate of betternether:blue_obsidian_bricks_slab_from_bricks_stonecutter"),
    ("betternether:blue_obsidian_bricks_stairs_stonecutting", "exact duplicate of betternether:blue_obsidian_bricks_stairs_from_bricks_stonecutter"),
    ("betternether:nether_brick_wall_stonecutting", "exact duplicate of betternether:nether_brick_wall_from_large_stonecutting"),
    ("betternether:obsidian_bricks_slab_stonecutting", "exact duplicate of betternether:obsidian_bricks_slab_from_bricks_stonecutter"),
    ("betternether:obsidian_bricks_stairs_stonecutting", "exact duplicate of betternether:obsidian_bricks_stairs_from_bricks_stonecutter"),
    ("betternether:stalagnate_log_stem", "exact duplicate of betternether:stalagnate_log"),
    ("minecraft:food_serving", "exact duplicate of farmersdelight:food_serving"),
    ("irons_spellbooks:emptying/rare_ink", "exact duplicate of irons_spellbooks:create_compat/create_empty_rare_ink"),
    ("irons_spellbooks:emptying/epic_ink", "exact duplicate of irons_spellbooks:create_compat/create_empty_epic_ink"),
    ("irons_spellbooks:emptying/invisibility_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_invisibility_elixir"),
    ("irons_spellbooks:emptying/legendary_ink", "exact duplicate of irons_spellbooks:create_compat/create_empty_legendary_ink"),
    ("irons_spellbooks:emptying/greater_invisibility_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_greater_invisibility_elixir"),
    ("irons_spellbooks:emptying/greater_evasion_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_greater_evasion_elixir"),
    ("irons_spellbooks:emptying/common_ink", "exact duplicate of irons_spellbooks:create_compat/create_empty_common_ink"),
    ("irons_spellbooks:emptying/evasion_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_evasion_elixir"),
    ("irons_spellbooks:emptying/timeless_slurry", "exact duplicate of irons_spellbooks:create_compat/create_empty_timeless_slurry"),
    ("irons_spellbooks:emptying/uncommon_ink", "exact duplicate of irons_spellbooks:create_compat/create_empty_uncommon_ink"),
    ("irons_spellbooks:emptying/blood_vial", "exact duplicate of irons_spellbooks:create_compat/create_empty_blood_vial"),
    ("irons_spellbooks:emptying/ice_venom_vial", "exact duplicate of irons_spellbooks:create_compat/create_empty_ice_venom_vial"),
    ("irons_spellbooks:emptying/oakskin_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_oakskin_elixir"),
    ("irons_spellbooks:emptying/greater_healing_potion", "exact duplicate of irons_spellbooks:create_compat/create_empty_greater_healing_potion"),
    ("irons_spellbooks:emptying/greater_oakskin_elixir", "exact duplicate of irons_spellbooks:create_compat/create_empty_greater_oakskin_elixir"),
    ("irons_spellbooks:filling/rare_ink", "exact duplicate of irons_spellbooks:create_compat/create_fill_rare_ink"),
    ("irons_spellbooks:filling/epic_ink", "exact duplicate of irons_spellbooks:create_compat/create_fill_epic_ink"),
    ("irons_spellbooks:filling/invisibility_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_invisibility_elixir"),
    ("irons_spellbooks:filling/legendary_ink", "exact duplicate of irons_spellbooks:create_compat/create_fill_legendary_ink"),
    ("irons_spellbooks:filling/greater_invisibility_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_greater_invisibility_elixir"),
    ("irons_spellbooks:filling/greater_evasion_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_greater_evasion_elixir"),
    ("irons_spellbooks:filling/common_ink", "exact duplicate of irons_spellbooks:create_compat/create_fill_common_ink"),
    ("irons_spellbooks:filling/evasion_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_evasion_elixir"),
    ("irons_spellbooks:filling/timeless_slurry", "exact duplicate of irons_spellbooks:create_compat/create_fill_timeless_slurry"),
    ("irons_spellbooks:filling/uncommon_ink", "exact duplicate of irons_spellbooks:create_compat/create_fill_uncommon_ink"),
    ("irons_spellbooks:filling/blood_vial", "exact duplicate of irons_spellbooks:create_compat/create_fill_blood_vial"),
    ("irons_spellbooks:filling/ice_venom_vial", "exact duplicate of irons_spellbooks:create_compat/create_fill_ice_venom_vial"),
    ("irons_spellbooks:filling/oakskin_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_oakskin_elixir"),
    ("irons_spellbooks:filling/greater_healing_potion", "exact duplicate of irons_spellbooks:create_compat/create_fill_greater_healing_potion"),
    ("irons_spellbooks:filling/greater_oakskin_elixir", "exact duplicate of irons_spellbooks:create_compat/create_fill_greater_oakskin_elixir"),
]


def build(g):
    for rid, _why in DISABLE:
        if g.exists(rid) and rid not in g.written:
            g.disable(rid)
    fix = "cataclysm:stonecutting/azure_seastone_wall_from_stonecutting"
    if g.exists(fix):
        r = g.orig(fix)
        r["result"] = {"count": 1, "id": "cataclysm:azure_seastone_wall"}
        g.need("cataclysm:azure_seastone_wall")
        g.write(fix, r)
