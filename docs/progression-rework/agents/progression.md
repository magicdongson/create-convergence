# Report: Progression Architect
Status: Awaiting integration. Branch `claude/rework-progression-345c48`. Until the night of 2026-12-29 documents and model only; the night work below changes Nexus, adds the mod `wrenchmore` and three skill files.

**Night work, 2026-12-29:** the scroll wheel (034), three magic skills (035), the wrench on addon blocks (036, `WRENCH.md`). Tests `Wheel`, `SpellSkills`, `WrenchAll`; `NightProgression` runs all three in one game.

**Looked at:** the fourth merged build (`a5c6716`): recipes, loot tables, worldgen, structures, pech trades, wake items of the bosses.

**Delivered**
- `PROGRESSION.md`: ages, 69 gate verdicts, graph, bypasses (section 7), the changes with the rulings, all built (section 8), questions (section 9).
- `ROUTE.md` and `route.json`: the way through every age, its proof and its bottleneck, checked by `tools/route.py`.
- The small steps of Ages II and III, every part counted. They now stand in the QA Engineer's `route.tsv`.
- `DELIVERABLES.md`: the 16 deliverables against the files, gaps with owners.
- `decisions/progression.md`: my decision log, 36 entries.
- `MATERIALS.md`, `MOD-AUDIT.md`, `dependency-graph.json`.
- `tools/`: `packdata.py`, `ages.py` and `ways.py` read the pack; `gate_check.py`, `chain.py`, `uses.py`, `materials.py`, `dependency_graph.py` and `what_if.py` answer questions. Each takes the folder that `gen/run.py` writes.

**Tested**
- Every id in my documents was looked up in the build's data.
- The merged build in the model: sound. Every age takes a part of an earlier one (the burner before brass is the one loose link, by ruling), nothing is impossible or circular, no new shortcut. With LEAD-050 the cake needs the Upfall.
- `static_check.py` on the fourth build: all nine checks pass. Ages 0 to III work on paper with the QA Engineer's `route_check.py` (`5a866b4`).
- **Not tested:** ages, gates and route in game.

**Limits of the model**
- It knows what can be had, not how long it takes.
- Dimensions of worldgen come from name patterns. Three were wrong and are fixed (mineral veins, enderstone, nether bricks), and haunting now asks for soul fire. No gate verdict changed. Others may be wrong.
- Recipes behind a config switch: read from `<mod>-common.toml` since 033, before that all counted as on.
- Until this build it handed out every block of the world as an item. Fixed (030); no gate changed.
- Tag removals now also reach included tags. The 69 gate verdicts, the closer matrix and `MATERIALS.md` came out the same.
- Salis mundus and the Nether Star are made by code; I entered their needs by hand.
- Villager and wandering trades, pickpocketing, Block XP on contraptions and mining spells were not checked.

**Needs from others**
- Combat: does Tyz's Skills change when a player can win a boss?
- Lead: one low question in section 9.

**Notes on user choices, left alone:** Iron's original recipes open the Energized Core, Arcane Anvil and Scroll Forge early (`irons_spellbooks:energized_core`, `convergence:irons_original/*`). Change 2 gates the coil instead of the core.

## Renewables matrix: my verdict per row (2026-12-27)
Sent to the Recipe Engineer the same day. I agree with every ruling of the lead; silver gets a limit, and the End needs one more closing.

| Row | Matrix | Verdict | Age and note |
|---|---|---|---|
| `minecraft:amethyst_shard` | Modify | **Approve** | II. The loop numbers are the Recipe Engineer's; I did not recompute them |
| `minecraft:terracotta` | Modify | **Approve** | I |
| `minecraft:glowstone_dust` | Modify | **Approve** | II. Haunting needs soul fire, so the Nether comes first |
| `minecraft:wither_rose` | Modify | **Approve** | 1%. A rose opens no gate |
| `minecraft:end_stone` | Modify | **Approve** | V. Fully gated only with change 52 (pech trader sells dragon breath) |
| `aeronautics:end_stone_powder` | Modify | **Approve** | V. Occultism's crystallizer takes only `occultism:crushed_end_stone`, so no loop |
| `minecraft:ender_pearl` | Modify | **Approve** | V, 4% |
| `irons_spellbooks:mithril_scrap` | Implement | **Approve the seed form** | IV. The user allowed it. `convergence:mixing/mithril_scrap`: nugget in and out, 5% scrap per 8 sourcestone |
| `subterrous:wolfram_nugget` | Implement | **Approve the new form** | The deepslate crushing recipe is rejected. Approved: `convergence:compacting/wolfram_nugget`, which takes a nugget in. Condition: change 17 puts no wolfram into the vaults |
| `thaumaturge:amber` | Implement | **Approve** | II by recipe; levitite stays behind the End through its powder |
| `immersiveengineering:nugget_silver` | Modify | **Approve with a limit** | Only on `oreganized:crushing/glance`. The twin `oreganized:crushing/glance_recycling` takes slabs, two per glance, and would pay twice |
| `immersiveengineering:ingot_aluminum` | Defer | **Defer stands** | The ruled changes add one aluminium wire per advanced component (29), nothing more |

**Switched off with rejected rows:** `create_ultimate_factory:crushing_blackstone` and `create_ultimate_factory:haunting_apple`: approve.

**The 100 rejections:** approve all. I read the reason of each. None closes an age, and none is needed by a ruled change. Text to correct:
- `minecraft:blaze_powder`: `create_ultimate_factory:crushing_scoria` ends with change 14. `create_ultimate_factory:mixing_gunpowder` and `create_dragons_plus:freezing/breeze_rod_from_blaze_rod` then live on blaze farms.
- `betterend:terminite_ingot`, `betterend:thallasium_ingot`: `convergence:mixing/terminite_from_iron` ends with change 7, so thallasium matters.
- `minecraft:nether_star`: the loot bag ends with change 12. The Dimensional Battlefield is an open question.

Rejected rows: `minecraft:diamond`, `minecraft:emerald`, `minecraft:lapis_lazuli`, `minecraft:redstone`, `minecraft:coal`, `minecraft:iron_ingot`, `minecraft:copper_ingot`, `minecraft:gold_ingot`, `create:zinc_ingot`, `minecraft:budding_amethyst`, `minecraft:echo_shard`, `minecraft:heart_of_the_sea`, `minecraft:nautilus_shell`, `minecraft:sponge`, `minecraft:trident`, `minecraft:totem_of_undying`, `minecraft:heavy_core`, `minecraft:enchanted_golden_apple`, `minecraft:sculk_catalyst`, `minecraft:slime_ball`, `minecraft:gunpowder`, `minecraft:blue_ice`, `minecraft:quartz`, `minecraft:blaze_powder`, `minecraft:netherite_scrap`, `minecraft:ancient_debris`, `minecraft:netherite_upgrade_smithing_template`, `minecraft:wither_skeleton_skull`, `minecraft:ghast_tear`, `minecraft:breeze_rod`, `betternether:cincinnasite_ingot`, `betternether:nether_ruby`, `minecraft:chorus_fruit`, `minecraft:shulker_shell`, `minecraft:phantom_membrane`, `minecraft:dragon_breath`, `minecraft:elytra`, `minecraft:dragon_egg`, `betterend:thallasium_ingot`, `betterend:terminite_ingot`, `betterend:aeternium_ingot`, `betterend:ender_shard`, `betterend:crystal_shards`, `immersiveengineering:ingot_lead`, `immersiveengineering:ingot_nickel`, `immersiveengineering:ingot_uranium`, `immersiveengineering:ingot_steel`, `createaddition:electrum_ingot`, `create:brass_ingot`, `alloyed:bronze_ingot`, `immersiveengineering:ingot_constantan`, `occultism:iesnium_ingot`, `thaumaturge:ingot_thaumium`, `thaumaturge:ingot_void`, `undead_revamp2:bostroxingot`, `irons_spellbooks:pyrium_ingot`, `legendary_monsters:enderitium_ingot`, `upfall:nimbusite_ingot`, `upfall:levitite_shard`, `upfall:kairite_dust`, `advancednetherite:netherite_iron_ingot`, `aeronautics:levitite`, `create:precision_mechanism`, `create:sturdy_sheet`, `irons_spellbooks:arcane_essence`, `irons_spellbooks:cinder_essence`, `ars_nouveau:source_gem`, `thaumaturge:salis_mundus`, `thaumaturge:quicksilver`, `subterrous:citrine_shard`, `irons_spellbooks:energized_core`, `irons_spellbooks:dragonskin`, `minecraft:nether_star`, `thaumaturge:primordial_pearl`, `cataclysm:black_steel_ingot`, `cataclysm:ancient_metal_ingot`, `cataclysm:ignitium_ingot`, `cataclysm:cursium_ingot`, `cataclysm:witherite_ingot`, `cataclysm:void_core`, `cataclysm:essence_of_the_storm`, `cataclysm:lacrima`, `irons_spellbooks:divine_soulshard`, `ars_nouveau:wilden_tribute`, `legendary_monsters:anchor_handle`, `upfall:levitite_ingot`, `immersiveengineering:dust_sulfur`, `create:rose_quartz`, `minecraft:obsidian`, `minecraft:prismarine_shard`, `irons_spellbooks:frozen_bone`, `irons_spellbooks:permafrost_shard`, `ars_nouveau:wilden_horn`, `legendary_monsters:portal_shard`, `legendary_monsters:soul_great_sword`, `cataclysm:abyssal_egg`, `cataclysm:amethyst_crab_shell`, `cataclysm:infernal_forge`, `cataclysm:gauntlet_of_guard`, `irons_spellbooks:decrepit_scythe`.
