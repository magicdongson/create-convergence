# Recipe export

Owner: Recipe Engineer. Every recipe, loot table and trade that the rework has changed, old form and new form. Old is what the pack loaded before the rework (a mod's jar, or our own generated file on top of it); new is what `gen/run.py` writes now. Mod conditions, the recipe-book category and notification flags are left out.

**Changes 24 and up and the EQUIPMENT rows are not tested in game.** The ids resolve, no circle grows and all rulings are met (`static_check.py`).

Changes 50 and 51 are lines in `CONVERGENCE-README.md` and are done. Change 55 is a tag: `irons_spellbooks:fire_focus` no longer lists `cataclysm:burning_ashes`. W1 to W7 are the rulings in `DESIGN.md` section 11. EQUIPMENT numbers are in `decisions/equipment.md`. Change 16 keeps the recipe as it is.

## Overview

| Change | Recipe, loot table or trade | What | Old one from |
|---|---|---|---|
| 1 | `immersiveengineering:alloysmelter/brass` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| 2 | `createaddition:mechanical_crafting/tesla_coil` | Changed | ours, over the mod's own |
| 3 | `simulated:sequenced_assembly/gyroscopic_mechanism` | Changed | ours, over the mod's own |
| 4 | `ars_nouveau:enchanting_apparatus` | Changed | ours, over the mod's own |
| 5 | `upfall:skyward_key` | Changed | ours, over the mod's own |
| 6 | `createaddition:crafting/modular_accumulator` | Changed | ours, over the mod's own |
| 7 | `convergence:mixing/terminite_from_iron` | Switched off | ours |
| 8 | `ars_nouveau:conjuration_essence_to_end_stone` | Switched off | the mod's own (`ars_nouveau-1.21.1-5.14.0.jar`) |
| 9 | `occultism:miner/basic_resources/end_stone` | Switched off | the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`) |
| 10 | `occultism:entities/possessed_endermite` | Changed | the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`) |
| 11 | `create_ultimate_factory:crushing_blackstone` | Switched off | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| 12 | `thaumaturge:gameplay/loot_bag_rare` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 13 | `thaumaturge:blaze_powder_from_cinderpearl` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 13 | `create_thaumaturgy:milling/cinderpearl` | Changed | the mod's own (`create_thaumaturgy-1.21.1-1.0.0.jar`) |
| 14 | `create_ultimate_factory:crushing_scoria` | Changed | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| 15 | `ec_ad:entities/sculksaur` | Changed | the mod's own (`ec_ad-neoforge-1.21.1-1.0.10.jar`) |
| 17 | `create_thaumaturgy:chests/engineers_vault` | Changed | the mod's own (`create_thaumaturgy-1.21.1-1.0.0.jar`) |
| 17 | `create_thaumaturgy:chests/foundry_vault` | Changed | ours, over the mod's own |
| 17, LEAD-028 | `create_thaumaturgy:chests/foundry_hall` | Changed | ours, over the mod's own |
| 17, LEAD-028 | `create_thaumaturgy:chests/silent_engine` | Changed | ours, over the mod's own |
| 18 | `aeronautics:crushing/end_stone_powder` | Changed | the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`) |
| 18 | `create_ultimate_factory:compat/aeronautics_crushing_endstone` | Switched off | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| 19 | `create_ultimate_factory:haunting_apple` | Switched off | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| 20 | `betternether:flaming_ruby_pickaxe` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| 21 | `betternether:flaming_ruby_shovel` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| 22 | `betternether:flaming_ruby_hoe` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| 23 | `convergence:mixing/electrum_from_mithril` | Switched off | ours |
| 52, W2 | `thaumaturge:pech_trade/forager` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W2 | `thaumaturge:pech_trade/stalker` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W1 | `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies` | Changed | the mod's own (`irons_spellbooks-1.21.1-3.16.5.jar`) |
| W4 | `thaumaturge:infusion/eldritch_eye` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 8 to 10 | `occultism:crafting/chalk_purple_impure` | Changed | the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`) |
| W6 | `thaumaturge:labyrinth/reward/warden` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W6 | `thaumaturge:labyrinth/reward/golem` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W6 | `thaumaturge:labyrinth/reward/hierophant` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W6 | `thaumaturge:labyrinth/reward/taint_swarm` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| W6 | `thaumaturge:labyrinth/reward/crimson_portal` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:gameplay/loot_bag_common` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:gameplay/loot_bag_uncommon` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_urn_common` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_urn_uncommon` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_urn_rare` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_crate_common` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_crate_uncommon` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 54, W7 | `thaumaturge:blocks/loot_crate_rare` | Changed | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| Renewable | `convergence:compacting/amber_from_bark` | New | none |
| Renewable | `convergence:mixing/mithril_scrap` | New | none |
| Renewable | `convergence:compacting/wolfram_nugget` | New | none |
| Renewable | `oreganized:crushing/glance` | Changed | ours, over the mod's own |
| LEAD-030 | `oreganized:crushing/glance_recycling` | Changed | ours, over the mod's own |
| LEAD-030 | `convergence:crushing/glance_slab` | New | none |
| Renewable | `create_ultimate_factory:crushing_soulsand` | Changed | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| Renewable | `create_ultimate_factory:crushing_cryingobsidian` | Changed | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| Renewable | `create_ultimate_factory:haunting_witherrose` | Changed | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| Renewable | `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder` | Switched off | the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`) |
| Renewable | `convergence:qol/splashing/terracotta` | Switched off | ours |
| 24 | `create_wizardry:arcane_casing` | Changed | the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`) |
| 24 | `create_wizardry:deploying/arcane_casing` | Changed | the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`) |
| 24 | `create_wizardry:item_application/arcane_casing` | Changed | the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`) |
| 25 | `aeronautics:gyroscopic_propeller_bearing` | Changed | the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`) |
| 26 | `aeronautics:smart_propeller` | Changed | the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`) |
| 27 | `simulated:gimbal_sensor` | Changed | the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`) |
| 28 | `cataclysm:mechanical_fusion_anvil` | Changed | ours, over the mod's own |
| 29 | `cataclysm:laser_gatling` | Changed | ours, over the mod's own |
| 30 | `cataclysm:void_eye` | Changed | ours, over the mod's own |
| 31 | `legendary_monsters:annihilator_upgrade` | Changed | ours, over the mod's own |
| 32 | `undead_revamp2:clogup` | Changed | the mod's own (`theundeadrevamped-1.8f-1.21.1-neoforge.jar`) |
| 33 | `cgs:mechanical_crafting/launcher` | Changed | ours, over the mod's own |
| 34 | `irons_artifice:clockwork_rifle` | Changed | ours, over the mod's own |
| 35 | `cataclysm:cursed_eye` | Changed | ours, over the mod's own |
| 36 | `cataclysm:desert_eye` | Changed | ours, over the mod's own |
| 37 | `irons_spellbooks:scroll_forge` | Changed | ours, over the mod's own |
| 38 | `createaddition:mechanical_crafting/alternator` | Changed | ours, over the mod's own |
| 39 | `upfall:updraft_compass` | Changed | the mod's own (`upfall-1.4.0+1.21.1.jar`) |
| 40 | `convergence:creative_fluid_tank` | Changed | ours |
| 41 | `convergence:creative_energy` | Changed | ours |
| 42 | `convergence:charging/lightning_bottle` | New | none |
| 43 | `irons_spellbooks:filling/arcane_ingot` | Changed | the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`) |
| 44 | `create_wizardry:filling/arcane_sheet` | Changed | the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`) |
| 45 | `thaumaturge:arcane_workbench/mechanism_complex` | Switched off | the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`) |
| 47 | `occultism:spirit_trade/gambler_iesnium` | Changed | the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`) |
| 48 | `cataclysm:abyssal_sacrifice` | Changed | the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`) |
| 53 | `cataclysm:abyssal_sacrifice2` | Changed | the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`) |
| 49 | `cataclysm:burning_ashes` | Changed | the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`) |
| 49 | `cataclysm:entities/ignited_revenant` | Changed | the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`) |
| EQUIPMENT-010 | `create_enchantment_industry:pressing/super_enchanting_template` | Switched off | the mod's own (`create-enchantment-industry-2.5.4b.jar`) |
| EQUIPMENT-010 | `convergence:deploying/super_enchanting_template` | New | none |
| EQUIPMENT-012 | `convergence:mixing/netherite_gold_ingot` | Changed | ours |
| EQUIPMENT-012 | `convergence:arc_furnace/netherite_gold_ingot` | Changed | ours |
| EQUIPMENT-012 | `convergence:mixing/netherite_emerald_ingot` | Changed | ours |
| EQUIPMENT-012 | `convergence:arc_furnace/netherite_emerald_ingot` | Changed | ours |
| EQUIPMENT-012 | `convergence:mixing/netherite_diamond_ingot` | Changed | ours |
| EQUIPMENT-012 | `convergence:arc_furnace/netherite_diamond_ingot` | Changed | ours |
| EQUIPMENT-017 | `immersiveengineering:crafting/armor_steel_helmet` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/armor_steel_chestplate` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/armor_steel_leggings` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/armor_steel_boots` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/sword_steel` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/axe_steel` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/pickaxe_steel` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/shovel_steel` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `immersiveengineering:crafting/hoe_steel` | Switched off | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `convergence:tool_assembly/immersiveengineering/sword_steel` | Switched off | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/alloyed/steel_sword` | Changed | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/immersiveengineering/axe_steel` | Switched off | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/alloyed/steel_axe` | Changed | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/immersiveengineering/pickaxe_steel` | Switched off | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/alloyed/steel_pickaxe` | Changed | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/immersiveengineering/shovel_steel` | Switched off | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/alloyed/steel_shovel` | Changed | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/immersiveengineering/hoe_steel` | Switched off | ours |
| EQUIPMENT-017 | `convergence:tool_assembly/alloyed/steel_hoe` | Changed | ours |
| EQUIPMENT-017 | `protection_pixel:bloodprisonerloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:closedloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:hammerloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:hunterloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:lancerloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:nightdemonloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:plagueloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:tosakihelmetloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:chestplatelingingloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `protection_pixel:leggingsliningloot` | Changed | ours, over the mod's own |
| EQUIPMENT-017 | `immersiveengineering:crafting/toolupgrade_revolver_bayonet` | Changed | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |
| EQUIPMENT-017 | `irons_artifice:bayonet_attachment_modifier` | Changed | ours, over the mod's own |
| EQUIPMENT-018 | `alloyed:mixing/bronze_ingot` | Changed | the mod's own (`alloyed-3.0.12+1.21.1-neoforge.jar`) |
| EQUIPMENT-018 | `alloyed:mixing/bronze_ingot_x3` | Changed | the mod's own (`alloyed-3.0.12+1.21.1-neoforge.jar`) |
| W8 | `convergence:crafting/speed_controller_from_kairite` | New | none |
| W8 | `convergence:crushing/dragon_bone_block` | New | none |
| LEAD-050 | `convergence:mechanical_crafting/creative_blaze_cake` | Changed | ours |
| LEAD-034 | `betternether:chests/city_surprise` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| LEAD-042 | `betternether:chests/library` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| LEAD-042 | `betternether:chests/wither_tower_bonus` | Changed | the mod's own (`BetterNether-21.0.35.jar`) |
| LEAD-055 | `irons_spellbooks:chests/battleground/burial_loot` | Changed | the mod's own (`irons_spellbooks-1.21.1-3.16.5.jar`) |
| Elites | `worldtiers:elites/slagback` | New | none |
| Elites | `worldtiers:elites/hollow_marshal` | New | none |
| Elites | `worldtiers:elites/packleader` | New | none |
| Elites | `worldtiers:elites/cinder_herald` | New | none |
| Elites | `worldtiers:elites/hexbound_cantor` | New | none |
| Elites | `worldtiers:elites/unblinking_guardian` | New | none |
| Elites | `worldtiers:elites/rift_stalker` | New | none |
| Elites | `worldtiers:elites/gale_tyrant` | New | none |
| Elites | `worldtiers:elites/tide_reaver` | New | none |
| B21 | `convergence:qol/crafting/flint` | Changed | ours |
| B22 | `farmersdelight:rice_bale` | Switched off | ours, over the mod's own |
| B22 | `farmersdelight:horse_feed` | Changed | the mod's own (`FarmersDelight-1.21.1-1.3.4.jar`) |
| B22 | `farmersdelight:blocks/rice_bale` | Changed | the mod's own (`FarmersDelight-1.21.1-1.3.4.jar`) |
| B23 | `immersiveengineering:crusher/ore_gold` | Changed | ours, over the mod's own |
| B23 | `immersiveengineering:crusher/ore_quartz` | Changed | the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`) |

## Ultimate Factory at a glance

37 recipes in the jar; the jar itself is never touched.

- **Changed by us, same id:** `create_ultimate_factory:crushing_scoria`, `create_ultimate_factory:crushing_soulsand`, `create_ultimate_factory:crushing_cryingobsidian`, `create_ultimate_factory:haunting_witherrose`.
- **Switched off:** `create_ultimate_factory:crushing_blackstone`, `create_ultimate_factory:compat/aeronautics_crushing_endstone`, `create_ultimate_factory:haunting_apple`, `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder`.
- **Unchanged:** the other 29, listed in `ULTIMATE-FACTORY.md`.

## Old and new

### Change 1: `immersiveengineering:alloysmelter/brass`

**Switched off.** Brass needs heat; the Mixer, the crucible and the arc furnace stay. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "immersiveengineering:alloy", "input0": {"tag": "c:ingots/copper"}, "input1": {"tag": "c:ingots/zinc"}, "result": {"basePredicate": {"tag": "c:ingots/brass"}, "count": 2}}
new: off
```

### Change 2: `createaddition:mechanical_crafting/tesla_coil`

**Changed.** `P` was a brass plate. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:andesite_alloy"}, "B": {"item": "create:brass_casing"}, "C": {"item": "createaddition:capacitor"}, "E": {"item": "irons_spellbooks:energized_core"}, "P": {"tag": "c:plates/brass"}, "S": {"item": "createaddition:copper_spool"}}, "pattern": ["SSS", " A ", "CBC", "PEP"], "result": {"count": 1, "id": "createaddition:tesla_coil"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:andesite_alloy"}, "B": {"item": "create:brass_casing"}, "C": {"item": "createaddition:capacitor"}, "E": {"item": "irons_spellbooks:energized_core"}, "P": {"item": "create:precision_mechanism"}, "S": {"item": "createaddition:copper_spool"}}, "pattern": ["SSS", " A ", "CBC", "PEP"], "result": {"count": 1, "id": "createaddition:tesla_coil"}}
```

### Change 3: `simulated:sequenced_assembly/gyroscopic_mechanism`

**Changed.** Starts from a mithril ingot. The by-products of a failed run are unchanged, so a failure can still give an iron sheet but never mithril. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:sequenced_assembly", "ingredient": {"tag": "c:plates/iron"}, "loops": 5, "results": [{"chance": 200.0, "id": "simulated:gyroscopic_mechanism"}, {"chance": 8.0, "id": "create:iron_sheet"}, {"chance": 8.0, "id": "create:andesite_alloy"}, {"chance": 3.0, "id": "create:brass_nugget"}, {"chance": 2.0, "id": "create:crushed_raw_iron"}, {"id": "minecraft:compass"}], "sequence": [{"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "create:cogwheel"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}, {"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "create:shaft"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}, {"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "irons_spellbooks:arcane_essence"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}], "transitional_item": {"id": "simulated:incomplete_gyroscopic_mechanism"}}
new: {"type": "create:sequenced_assembly", "ingredient": {"item": "irons_spellbooks:mithril_ingot"}, "loops": 5, "results": [{"chance": 200.0, "id": "simulated:gyroscopic_mechanism"}, {"chance": 8.0, "id": "create:iron_sheet"}, {"chance": 8.0, "id": "create:andesite_alloy"}, {"chance": 3.0, "id": "create:brass_nugget"}, {"chance": 2.0, "id": "create:crushed_raw_iron"}, {"id": "minecraft:compass"}], "sequence": [{"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "create:cogwheel"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}, {"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "create:shaft"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}, {"type": "create:deploying", "ingredients": [{"item": "simulated:incomplete_gyroscopic_mechanism"}, {"item": "irons_spellbooks:arcane_essence"}], "results": [{"id": "simulated:incomplete_gyroscopic_mechanism"}]}], "transitional_item": {"id": "simulated:incomplete_gyroscopic_mechanism"}}
```

### Change 4: `ars_nouveau:enchanting_apparatus`

**Changed.** `g` was gold; `n` was a gold nugget (mithril opens the age, the apparatus closes it). Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "key": {"d": {"item": "create:precision_mechanism"}, "g": {"tag": "c:ingots/gold"}, "n": {"tag": "c:nuggets/gold"}, "s": {"item": "ars_nouveau:sourcestone"}}, "pattern": ["nsn", "gdg", "nsn"], "result": {"count": 1, "id": "ars_nouveau:enchanting_apparatus"}}
new: {"type": "minecraft:crafting_shaped", "key": {"d": {"item": "create:precision_mechanism"}, "g": {"tag": "c:ingots/electrum"}, "n": {"item": "create_wizardry:mithril_nugget"}, "s": {"item": "ars_nouveau:sourcestone"}}, "pattern": ["nsn", "gdg", "nsn"], "result": {"count": 1, "id": "ars_nouveau:enchanting_apparatus"}}
```

### Change 5: `upfall:skyward_key`

**Changed.** Two of the four feathers became gyroscopes. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "key": {"E": {"item": "minecraft:elytra"}, "F": {"item": "minecraft:feather"}, "S": {"item": "minecraft:nether_star"}, "L": {"item": "aeronautics:levitite"}}, "pattern": ["FSF", "FEF", " L "], "result": {"count": 1, "id": "upfall:skyward_key"}}
new: {"type": "minecraft:crafting_shaped", "key": {"E": {"item": "minecraft:elytra"}, "F": {"item": "minecraft:feather"}, "S": {"item": "minecraft:nether_star"}, "L": {"item": "aeronautics:levitite"}, "G": {"item": "simulated:gyroscopic_mechanism"}}, "pattern": ["FSF", "GEG", " L "], "result": {"count": 1, "id": "upfall:skyward_key"}}
```

### Change 6: `createaddition:crafting/modular_accumulator`

**Changed.** `C` was a capacitor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["SRS", "CBC", "LWL"], "key": {"B": {"item": "create:brass_casing"}, "C": {"item": "createaddition:capacitor"}, "R": {"tag": "c:rods/copper"}, "W": {"tag": "c:wires/electrum"}, "S": {"tag": "c:plates/steel"}, "L": {"tag": "c:plates/lead"}}, "result": {"count": 1, "id": "createaddition:modular_accumulator"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["SRS", "CBC", "LWL"], "key": {"B": {"item": "create:brass_casing"}, "C": {"item": "immersiveengineering:component_electronic"}, "R": {"tag": "c:rods/copper"}, "W": {"tag": "c:wires/electrum"}, "S": {"tag": "c:plates/steel"}, "L": {"tag": "c:plates/lead"}}, "result": {"count": 1, "id": "createaddition:modular_accumulator"}}
```

### Change 7: `convergence:mixing/terminite_from_iron`

**Switched off.** `convergence:mixing/terminite_from_thallasium` stays. Old recipe from: ours.

```json
old: {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"tag": "c:ingots/iron"}, {"tag": "c:dusts/ender_pearl"}], "results": [{"id": "betterend:terminite_ingot"}]}
new: off
```

### Change 8: `ars_nouveau:conjuration_essence_to_end_stone`

**Switched off.** End stone comes from the End. Old recipe from: the mod's own (`ars_nouveau-1.21.1-5.14.0.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"x": {"tag": "c:stones"}, "y": {"item": "ars_nouveau:conjuration_essence"}}, "pattern": ["xxx", "xyx", "xxx"], "result": {"count": 8, "id": "minecraft:end_stone"}}
new: off
```

### Change 9: `occultism:miner/basic_resources/end_stone`

**Switched off.** Row removed, not moved. Old recipe from: the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`).

```json
old: {"type": "occultism:miner", "ingredient": {"tag": "occultism:miners/basic_resources"}, "result": {"type": "occultism:weighted_item", "stack": {"count": 1, "id": "minecraft:end_stone"}, "weight": 30}}
new: off
```

### Change 10: `occultism:entities/possessed_endermite`

**Changed.** `minecraft:end_stone` became `minecraft:ender_pearl`, same weight and count. W3: no ender eye. Our own addition: no end stone bricks. Old recipe from: the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`).

Out:
- pool 1: `minecraft:end_stone` x 1 to 2, weight 99 of 100
- pool 1: `minecraft:end_stone_bricks` x 1 to 2, weight 1 of 100
- pool 2: `minecraft:ender_eye` x 1, weight 1 of 5

In:
- pool 1: `minecraft:ender_pearl` x 1 to 2, weight 99 of 99

### Change 11: `create_ultimate_factory:crushing_blackstone`

**Switched off.** No gold nugget either. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "minecraft:blackstone"}], "results": [{"chance": 0.01, "id": "minecraft:wither_skeleton_skull"}, {"chance": 0.25, "id": "minecraft:blackstone"}], "processing_time": 350}
new: off
```

### Change 12: `thaumaturge:gameplay/loot_bag_rare`

**Changed.** Nether Star and Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 9 of 2453
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 3 of 2453
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 1 of 2453
- pool 1: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- nothing

### Change 13: `thaumaturge:blaze_powder_from_cinderpearl`

**Changed.** Cinder flour. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "thaumaturge:cinderpearl"}], "result": {"count": 1, "id": "minecraft:blaze_powder"}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "thaumaturge:cinderpearl"}], "result": {"count": 1, "id": "create:cinder_flour"}}
```

### Change 13: `create_thaumaturgy:milling/cinderpearl`

**Changed.** Cinder flour. Old recipe from: the mod's own (`create_thaumaturgy-1.21.1-1.0.0.jar`).

```json
old: {"type": "create:milling", "ingredients": [{"item": "thaumaturge:cinderpearl"}], "processing_time": 100, "results": [{"id": "minecraft:blaze_powder"}, {"id": "minecraft:blaze_powder", "chance": 0.25}]}
new: {"type": "create:milling", "ingredients": [{"item": "thaumaturge:cinderpearl"}], "processing_time": 100, "results": [{"id": "create:cinder_flour"}, {"id": "create:cinder_flour", "chance": 0.25}]}
```

### Change 14: `create_ultimate_factory:crushing_scoria`

**Changed.** Cinder flour. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "create:scoria"}], "results": [{"chance": 0.125, "id": "minecraft:blaze_powder"}], "processing_time": 125}
new: {"type": "create:crushing", "ingredients": [{"item": "create:scoria"}], "results": [{"chance": 0.125, "id": "create:cinder_flour"}], "processing_time": 125}
```

### Change 15: `ec_ad:entities/sculksaur`

**Changed.** Netherite scrap became an echo shard. Old recipe from: the mod's own (`ec_ad-neoforge-1.21.1-1.0.10.jar`).

Out:
- pool 3: `minecraft:netherite_scrap` x 1 to 2, weight 2 of 15

In:
- pool 3: `minecraft:echo_shard` x 1 to 2, weight 2 of 15

### Change 17: `create_thaumaturgy:chests/engineers_vault`

**Changed.** The finished mechanism became golden sheets, 2 to 4. No wolfram, as the Progression Architect amended. Old recipe from: the mod's own (`create_thaumaturgy-1.21.1-1.0.0.jar`).

Out:
- pool 2: `create:precision_mechanism` x 1 to 2, weight 2 of 16

In:
- pool 2: `create:golden_sheet` x 2 to 4, weight 2 of 16

### Change 17: `create_thaumaturgy:chests/foundry_vault`

**Changed.** The same. Old recipe from: ours, over the mod's own.

Out:
- pool 2: `create:precision_mechanism` x 1 to 3, weight 2 of 15

In:
- pool 2: `create:golden_sheet` x 2 to 4, weight 2 of 15

### Change 17, LEAD-028: `create_thaumaturgy:chests/foundry_hall`

**Changed.** The same. Old recipe from: ours, over the mod's own.

Out:
- pool 2: `create:precision_mechanism` x 1 to 2, weight 2 of 17

In:
- pool 2: `create:golden_sheet` x 2 to 4, weight 2 of 17

### Change 17, LEAD-028: `create_thaumaturgy:chests/silent_engine`

**Changed.** The same. Old recipe from: ours, over the mod's own.

Out:
- pool 2: `create:precision_mechanism` x 1 to 2, weight 1 of 16

In:
- pool 2: `create:golden_sheet` x 2 to 4, weight 1 of 16

### Change 18: `aeronautics:crushing/end_stone_powder`

**Changed.** The one end stone recipe; it holds the pearl now. Also the renewable for powder and pearls. Old recipe from: the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "minecraft:end_stone"}], "processing_time": 250, "results": [{"chance": 0.5, "id": "minecraft:end_stone"}, {"id": "aeronautics:end_stone_powder"}]}
new: {"type": "create:crushing", "ingredients": [{"item": "minecraft:end_stone"}], "processing_time": 450, "results": [{"chance": 0.5, "id": "minecraft:end_stone"}, {"id": "aeronautics:end_stone_powder"}, {"id": "minecraft:ender_pearl", "chance": 0.04}]}
```

### Change 18: `create_ultimate_factory:compat/aeronautics_crushing_endstone`

**Switched off.** Never ran, because Aeronautics wins by name. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "minecraft:end_stone"}], "results": [{"id": "aeronautics:end_stone_powder"}, {"chance": 0.5, "id": "aeronautics:end_stone_powder"}, {"chance": 0.08, "id": "minecraft:ender_pearl"}], "processing_time": 450}
new: off
```

### Change 19: `create_ultimate_factory:haunting_apple`

**Switched off.** The ending fan does it after the dragon. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:haunting", "ingredients": [{"item": "minecraft:apple"}], "results": [{"chance": 0.3, "id": "minecraft:chorus_fruit"}]}
new: off
```

### Change 20: `betternether:flaming_ruby_pickaxe`

**Changed.** Sculk catalyst became a netherite ingot, like our axe and sword. Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

```json
old: {"type": "minecraft:smithing_transform", "addition": {"item": "minecraft:sculk_catalyst"}, "base": {"item": "betternether:nether_ruby_pickaxe"}, "result": {"count": 1, "id": "betternether:flaming_ruby_pickaxe"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
new: {"type": "minecraft:smithing_transform", "addition": {"tag": "c:ingots/netherite"}, "base": {"item": "betternether:nether_ruby_pickaxe"}, "result": {"count": 1, "id": "betternether:flaming_ruby_pickaxe"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
```

### Change 21: `betternether:flaming_ruby_shovel`

**Changed.** Sculk catalyst became a netherite ingot, like our axe and sword. Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

```json
old: {"type": "minecraft:smithing_transform", "addition": {"item": "minecraft:sculk_catalyst"}, "base": {"item": "betternether:nether_ruby_shovel"}, "result": {"count": 1, "id": "betternether:flaming_ruby_shovel"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
new: {"type": "minecraft:smithing_transform", "addition": {"tag": "c:ingots/netherite"}, "base": {"item": "betternether:nether_ruby_shovel"}, "result": {"count": 1, "id": "betternether:flaming_ruby_shovel"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
```

### Change 22: `betternether:flaming_ruby_hoe`

**Changed.** Sculk catalyst became a netherite ingot, like our axe and sword. Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

```json
old: {"type": "minecraft:smithing_transform", "addition": {"item": "minecraft:sculk_catalyst"}, "base": {"item": "betternether:nether_ruby_hoe"}, "result": {"count": 1, "id": "betternether:flaming_ruby_hoe"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
new: {"type": "minecraft:smithing_transform", "addition": {"tag": "c:ingots/netherite"}, "base": {"item": "betternether:nether_ruby_hoe"}, "result": {"count": 1, "id": "betternether:flaming_ruby_hoe"}, "template": {"item": "betternether:flaming_ruby_upgrade_smithing_template"}}
```

### Change 23: `convergence:mixing/electrum_from_mithril`

**Switched off.** Electrum stays gold and silver. Old recipe from: ours.

```json
old: {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"tag": "c:ingots/gold"}, {"tag": "c:ingots/gold"}, {"item": "create_wizardry:crushed_mithril"}], "results": [{"id": "createaddition:electrum_ingot", "count": 3}]}
new: off
```

### Change 52, W2: `thaumaturge:pech_trade/forager`

**Changed.** No blaze rod and no dragon breath any more. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- `minecraft:blaze_rod (tier 2)`
- `minecraft:dragon_breath (tier 2)`

In:
- `create:cinder_flour (tier 2)`
- `thaumaturge:quicksilver (tier 2)`

### Change W2: `thaumaturge:pech_trade/stalker`

**Changed.** No eldritch eye any more. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- `thaumaturge:eldritch_eye (tier 4)`

In:
- `minecraft:ender_pearl (tier 4)`

### Change W1: `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies`

**Changed.** Blaze rod became cinder flour. Old recipe from: the mod's own (`irons_spellbooks-1.21.1-3.16.5.jar`).

Out:
- pool 1: `minecraft:blaze_rod` x 1, weight 8 of 28

In:
- pool 1: `create:cinder_flour` x 1, weight 8 of 28

### Change W4: `thaumaturge:infusion/eldritch_eye`

**Changed.** Gold became a mithril ingot. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

```json
old: {"type": "thaumaturge:infusion", "aspects": [{"amount": 64, "aspect": "thaumaturge:alienis"}, {"amount": 16, "aspect": "thaumaturge:vacuos"}, {"amount": 16, "aspect": "thaumaturge:tenebrae"}, {"amount": 16, "aspect": "thaumaturge:motus"}], "catalyst": {"item": "minecraft:ender_eye"}, "components": [{"item": "thaumaturge:void_seed"}, {"tag": "c:ingots/gold"}], "instability": 5, "research": {"entry": "thaumaturge:oculus"}, "result": {"count": 1, "id": "thaumaturge:eldritch_eye"}}
new: {"type": "thaumaturge:infusion", "aspects": [{"amount": 64, "aspect": "thaumaturge:alienis"}, {"amount": 16, "aspect": "thaumaturge:vacuos"}, {"amount": 16, "aspect": "thaumaturge:tenebrae"}, {"amount": 16, "aspect": "thaumaturge:motus"}], "catalyst": {"item": "minecraft:ender_eye"}, "components": [{"item": "thaumaturge:void_seed"}, {"item": "irons_spellbooks:mithril_ingot"}], "instability": 5, "research": {"entry": "thaumaturge:oculus"}, "result": {"count": 1, "id": "thaumaturge:eldritch_eye"}}
```

### Change 8 to 10: `occultism:crafting/chalk_purple_impure`

**Changed.** End stone dust became ender dust, so spirit storage does not wait for the End. Old recipe from: the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "occultism:chalk_white_impure"}, {"tag": "c:dusts/end_stone"}, {"tag": "c:dusts/obsidian"}, {"tag": "c:dusts/obsidian"}], "result": {"count": 1, "id": "occultism:chalk_purple_impure"}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "occultism:chalk_white_impure"}, {"tag": "c:dusts/ender_pearl"}, {"tag": "c:dusts/obsidian"}, {"tag": "c:dusts/obsidian"}], "result": {"count": 1, "id": "occultism:chalk_purple_impure"}}
```

### Change W6: `thaumaturge:labyrinth/reward/warden`

**Changed.** Nether Star out, the pearl stays. An Upgrade Orb and better loot in (LEAD-054). Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- pool 4: `irons_spellbooks:upgrade_orb` x 1, weight 1 of 1
- pool 5: `irons_spellbooks:arcane_ingot` x 2 to 4, weight 4 of 12
- pool 5: `irons_spellbooks:ancient_knowledge_fragment` x 1 to 2, weight 3 of 12
- pool 5: `irons_spellbooks:mithril_scrap` x 2 to 4, weight 3 of 12
- pool 5: `thaumaturge:void_seed` x 1 to 2, weight 2 of 12

### Change W6: `thaumaturge:labyrinth/reward/golem`

**Changed.** Nether Star out, the pearl stays. An Upgrade Orb and better loot in (LEAD-054). Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- pool 4: `irons_spellbooks:upgrade_orb` x 1, weight 1 of 1
- pool 5: `irons_spellbooks:arcane_ingot` x 2 to 4, weight 4 of 12
- pool 5: `irons_spellbooks:ancient_knowledge_fragment` x 1 to 2, weight 3 of 12
- pool 5: `irons_spellbooks:mithril_scrap` x 2 to 4, weight 3 of 12
- pool 5: `thaumaturge:void_seed` x 1 to 2, weight 2 of 12

### Change W6: `thaumaturge:labyrinth/reward/hierophant`

**Changed.** Nether Star out, the pearl stays. An Upgrade Orb and better loot in (LEAD-054). Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- pool 4: `irons_spellbooks:upgrade_orb` x 1, weight 1 of 1
- pool 5: `irons_spellbooks:arcane_ingot` x 2 to 4, weight 4 of 12
- pool 5: `irons_spellbooks:ancient_knowledge_fragment` x 1 to 2, weight 3 of 12
- pool 5: `irons_spellbooks:mithril_scrap` x 2 to 4, weight 3 of 12
- pool 5: `thaumaturge:void_seed` x 1 to 2, weight 2 of 12

### Change W6: `thaumaturge:labyrinth/reward/taint_swarm`

**Changed.** Nether Star out, the pearl stays. An Upgrade Orb and better loot in (LEAD-054). Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- pool 4: `irons_spellbooks:upgrade_orb` x 1, weight 1 of 1
- pool 5: `irons_spellbooks:arcane_ingot` x 2 to 4, weight 4 of 12
- pool 5: `irons_spellbooks:ancient_knowledge_fragment` x 1 to 2, weight 3 of 12
- pool 5: `irons_spellbooks:mithril_scrap` x 2 to 4, weight 3 of 12
- pool 5: `thaumaturge:void_seed` x 1 to 2, weight 2 of 12

### Change W6: `thaumaturge:labyrinth/reward/crimson_portal`

**Changed.** Nether Star out, the pearl stays. An Upgrade Orb and better loot in (LEAD-054). Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- pool 4: `irons_spellbooks:upgrade_orb` x 1, weight 1 of 1
- pool 5: `irons_spellbooks:arcane_ingot` x 2 to 4, weight 4 of 12
- pool 5: `irons_spellbooks:ancient_knowledge_fragment` x 1 to 2, weight 3 of 12
- pool 5: `irons_spellbooks:mithril_scrap` x 2 to 4, weight 3 of 12
- pool 5: `thaumaturge:void_seed` x 1 to 2, weight 2 of 12

### Change 54, W7: `thaumaturge:gameplay/loot_bag_common`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 1 of 2795

In:
- nothing

### Change 54, W7: `thaumaturge:gameplay/loot_bag_uncommon`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 3 of 2676
- pool 1: `thaumaturge:primordial_pearl` x 1, weight 1 of 2676

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_urn_common`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2795

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_urn_uncommon`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 3 of 2676
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2676

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_urn_rare`

**Changed.** Primordial Pearl out and Nether Star out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 9 of 2453
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 3 of 2453
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2453
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_crate_common`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2795

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_crate_uncommon`

**Changed.** Primordial Pearl out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 3 of 2676
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2676

In:
- nothing

### Change 54, W7: `thaumaturge:blocks/loot_crate_rare`

**Changed.** Primordial Pearl out and Nether Star out. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

Out:
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 9 of 2453
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 3 of 2453
- pool 2: `thaumaturge:primordial_pearl` x 1, weight 1 of 2453
- pool 2: `minecraft:nether_star` x 1.0, weight 1 of 2453

In:
- nothing

### Renewable: `convergence:compacting/amber_from_bark`

**New.** Amber. Old recipe from: none.

```json
old: none
new: {"type": "create:compacting", "heat_requirement": "heated", "ingredients": [{"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"item": "farmersdelight:tree_bark"}, {"type": "fluid_stack", "amount": 100, "fluid": "create:honey"}], "results": [{"id": "thaumaturge:amber", "chance": 0.3}]}
```

### Renewable: `convergence:mixing/mithril_scrap`

**New.** Mithril, allowed by the user on 2026-12-27. Takes a mithril nugget as a seed and gives it back. The lead (LEAD-027) and the Progression Architect approved the exact form. Old recipe from: none.

```json
old: none
new: {"type": "create:mixing", "heat_requirement": "heated", "processing_time": 400, "ingredients": [{"item": "create_wizardry:mithril_nugget"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"item": "ars_nouveau:sourcestone"}, {"type": "fluid_stack", "amount": 250, "fluid": "create_wizardry:mana"}], "results": [{"id": "create_wizardry:mithril_nugget"}, {"id": "irons_spellbooks:mithril_scrap", "chance": 0.05}]}
```

### Renewable: `convergence:compacting/wolfram_nugget`

**New.** Wolfram: takes a nugget in, gives 1.5 back on average. In the mixer (LEAD-048). Old recipe from: none.

```json
old: none
new: {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"item": "subterrous:wolfram_nugget"}, {"item": "minecraft:deepslate"}, {"item": "minecraft:deepslate"}, {"item": "minecraft:deepslate"}, {"item": "minecraft:deepslate"}, {"type": "fluid_stack", "amount": 100, "fluid": "minecraft:lava"}], "results": [{"id": "subterrous:wolfram_nugget"}, {"id": "subterrous:wolfram_nugget", "chance": 0.5}]}
```

### Renewable: `oreganized:crushing/glance`

**Changed.** Silver, a third output at 30%. The cut forms give none. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:crushing", "ingredients": [{"item": "oreganized:glance"}], "processing_time": 250, "results": [{"chance": 0.8, "id": "create:crushed_raw_lead"}, {"chance": 0.8, "id": "immersiveengineering:nugget_lead"}]}
new: {"type": "create:crushing", "ingredients": [{"item": "oreganized:glance"}], "processing_time": 250, "results": [{"chance": 0.8, "id": "create:crushed_raw_lead"}, {"chance": 0.8, "id": "immersiveengineering:nugget_lead"}, {"id": "immersiveengineering:nugget_silver", "chance": 0.3}]}
```

### Change LEAD-030: `oreganized:crushing/glance_recycling`

**Changed.** Now only whole blocks, stairs and walls (`convergence:glance/whole`), at the old amounts. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:crushing", "ingredients": [{"tag": "oreganized:stone_types/glance"}], "processing_time": 250, "results": [{"chance": 0.8, "id": "create:crushed_raw_lead"}, {"chance": 0.8, "id": "immersiveengineering:nugget_lead"}]}
new: {"type": "create:crushing", "ingredients": [{"tag": "convergence:glance/whole"}], "processing_time": 250, "results": [{"chance": 0.8, "id": "create:crushed_raw_lead"}, {"chance": 0.8, "id": "immersiveengineering:nugget_lead"}]}
```

### Change LEAD-030: `convergence:crushing/glance_slab`

**New.** Slabs (`convergence:glance/slabs`): half of what a block gives. Old recipe from: none.

```json
old: none
new: {"type": "create:crushing", "processing_time": 250, "ingredients": [{"tag": "convergence:glance/slabs"}], "results": [{"chance": 0.4, "id": "create:crushed_raw_lead"}, {"chance": 0.4, "id": "immersiveengineering:nugget_lead"}]}
```

### Renewable: `create_ultimate_factory:crushing_soulsand`

**Changed.** Glowstone: the chance is the same. The jar writes `processingTime`, which is not the name Create reads, so the time never applied. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "minecraft:soul_sand"}], "results": [{"chance": 0.125, "id": "minecraft:glowstone_dust"}], "processingTime": 125}
new: {"type": "create:crushing", "ingredients": [{"item": "minecraft:soul_sand"}], "results": [{"chance": 0.125, "id": "minecraft:glowstone_dust"}], "processing_time": 250}
```

### Renewable: `create_ultimate_factory:crushing_cryingobsidian`

**Changed.** Amethyst 10% instead of 37.5%. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:crushing", "ingredients": [{"item": "minecraft:crying_obsidian"}], "results": [{"id": "create:powdered_obsidian"}, {"chance": 0.5, "id": "create:powdered_obsidian"}, {"chance": 0.375, "id": "minecraft:amethyst_shard"}], "processing_time": 500}
new: {"type": "create:crushing", "ingredients": [{"item": "minecraft:crying_obsidian"}], "results": [{"id": "create:powdered_obsidian"}, {"chance": 0.5, "id": "create:powdered_obsidian"}, {"chance": 0.1, "id": "minecraft:amethyst_shard"}], "processing_time": 500}
```

### Renewable: `create_ultimate_factory:haunting_witherrose`

**Changed.** 1% instead of 100%. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:haunting", "ingredients": [{"item": "minecraft:poppy"}], "results": [{"id": "minecraft:wither_rose"}]}
new: {"type": "create:haunting", "ingredients": [{"item": "minecraft:poppy"}], "results": [{"id": "minecraft:wither_rose", "chance": 0.01}]}
```

### Renewable: `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder`

**Switched off.** It grew 1.5 end stone out of 1. Old recipe from: the mod's own (`create_ultimate_factory-2.2.4-neoforge-1.21.1.jar`).

```json
old: {"type": "create:mixing", "ingredients": [{"tag": "c:cobblestones"}, {"item": "aeronautics:end_stone_powder"}, {"type": "fluid_stack", "amount": 25, "fluid": "minecraft:water"}], "results": [{"id": "minecraft:end_stone"}]}
new: off
```

### Renewable: `convergence:qol/splashing/terracotta`

**Switched off.** Our twin of `create_ultimate_factory:splashing_terracotta`, which now runs. Old recipe from: ours.

```json
old: {"type": "create:splashing", "ingredients": [{"tag": "convergence:dyed/terracotta"}], "results": [{"id": "minecraft:terracotta"}]}
new: off
```

### Change 24: `create_wizardry:arcane_casing`

**Changed.** Lapis block became a brass casing. Old recipe from: the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:lapis_block"}, {"item": "irons_spellbooks:arcane_ingot"}], "result": {"count": 1, "id": "create_wizardry:arcane_casing"}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "create:brass_casing"}, {"item": "irons_spellbooks:arcane_ingot"}], "result": {"count": 1, "id": "create_wizardry:arcane_casing"}}
```

### Change 24: `create_wizardry:deploying/arcane_casing`

**Changed.** Lapis block became a brass casing. Old recipe from: the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`).

```json
old: {"type": "create:deploying", "ingredients": [{"item": "minecraft:lapis_block"}, {"item": "irons_spellbooks:arcane_ingot"}], "results": [{"id": "create_wizardry:arcane_casing"}]}
new: {"type": "create:deploying", "ingredients": [{"item": "create:brass_casing"}, {"item": "irons_spellbooks:arcane_ingot"}], "results": [{"id": "create_wizardry:arcane_casing"}]}
```

### Change 24: `create_wizardry:item_application/arcane_casing`

**Changed.** Lapis block became a brass casing. Old recipe from: the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`).

```json
old: {"type": "create:item_application", "ingredients": [{"item": "minecraft:lapis_block"}, {"item": "irons_spellbooks:arcane_ingot"}], "results": [{"id": "create_wizardry:arcane_casing"}]}
new: {"type": "create:item_application", "ingredients": [{"item": "create:brass_casing"}, {"item": "irons_spellbooks:arcane_ingot"}], "results": [{"id": "create_wizardry:arcane_casing"}]}
```

### Change 25: `aeronautics:gyroscopic_propeller_bearing`

**Changed.** Brass casing became the arcane casing. Old recipe from: the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"A": {"tag": "minecraft:wooden_slabs"}, "B": {"item": "create:brass_casing"}, "G": {"item": "simulated:gyroscopic_mechanism"}}, "pattern": [" A ", " G ", " B "], "result": {"count": 1, "id": "aeronautics:gyroscopic_propeller_bearing"}}
new: {"type": "minecraft:crafting_shaped", "key": {"A": {"tag": "minecraft:wooden_slabs"}, "B": {"item": "create_wizardry:arcane_casing"}, "G": {"item": "simulated:gyroscopic_mechanism"}}, "pattern": [" A ", " G ", " B "], "result": {"count": 1, "id": "aeronautics:gyroscopic_propeller_bearing"}}
```

### Change 26: `aeronautics:smart_propeller`

**Changed.** The same. Old recipe from: the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"B": {"item": "create:brass_casing"}, "G": {"item": "simulated:gyroscopic_mechanism"}, "P": {"item": "create:propeller"}}, "pattern": ["P", "G", "B"], "result": {"count": 2, "id": "aeronautics:smart_propeller"}}
new: {"type": "minecraft:crafting_shaped", "key": {"B": {"item": "create_wizardry:arcane_casing"}, "G": {"item": "simulated:gyroscopic_mechanism"}, "P": {"item": "create:propeller"}}, "pattern": ["P", "G", "B"], "result": {"count": 2, "id": "aeronautics:smart_propeller"}}
```

### Change 27: `simulated:gimbal_sensor`

**Changed.** The same. Old recipe from: the mod's own (`create-aeronautics-bundled-1.21.1-1.3.3.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"B": {"item": "create:brass_casing"}, "C": {"item": "minecraft:compass"}, "G": {"item": "simulated:gyroscopic_mechanism"}}, "pattern": ["C", "G", "B"], "result": {"count": 1, "id": "simulated:gimbal_sensor"}}
new: {"type": "minecraft:crafting_shaped", "key": {"B": {"item": "create_wizardry:arcane_casing"}, "C": {"item": "minecraft:compass"}, "G": {"item": "simulated:gyroscopic_mechanism"}}, "pattern": ["C", "G", "B"], "result": {"count": 1, "id": "simulated:gimbal_sensor"}}
```

### Change 28: `cataclysm:mechanical_fusion_anvil`

**Changed.** Plain anvil became the Arcane Anvil. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["###", "RAR", "###"], "key": {"#": {"item": "cataclysm:witherite_ingot"}, "R": {"tag": "c:ingots/uranium"}, "A": {"item": "minecraft:anvil"}}, "result": {"id": "cataclysm:mechanical_fusion_anvil", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["###", "RAR", "###"], "key": {"#": {"item": "cataclysm:witherite_ingot"}, "R": {"tag": "c:ingots/uranium"}, "A": {"item": "irons_spellbooks:arcane_anvil"}}, "result": {"id": "cataclysm:mechanical_fusion_anvil", "count": 1}}
```

### Change 29: `cataclysm:laser_gatling`

**Changed.** Capacitor became the advanced electronic component. The recipe holds one, not two as the change list says. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["#i ", "iRn", " ni"], "key": {"#": {"item": "createaddition:capacitor"}, "i": {"item": "minecraft:iron_ingot"}, "R": {"item": "minecraft:redstone_block"}, "n": {"item": "cataclysm:witherite_ingot"}}, "result": {"id": "cataclysm:laser_gatling", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["#i ", "iRn", " ni"], "key": {"#": {"item": "immersiveengineering:component_electronic_adv"}, "i": {"item": "minecraft:iron_ingot"}, "R": {"item": "minecraft:redstone_block"}, "n": {"item": "cataclysm:witherite_ingot"}}, "result": {"id": "cataclysm:laser_gatling", "count": 1}}
```

### Change 30: `cataclysm:void_eye`

**Changed.** Terminite became void metal, two ingots. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["PSP", "CEC", "TLT"], "key": {"T": {"item": "betterend:terminite_ingot"}, "P": {"item": "minecraft:purpur_block"}, "S": {"item": "minecraft:shulker_shell"}, "C": {"item": "ec_ad:chorus_fossil"}, "E": {"item": "minecraft:ender_eye"}, "L": {"item": "aeronautics:levitite"}}, "result": {"count": 1, "id": "cataclysm:void_eye"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["PSP", "CEC", "TLT"], "key": {"T": {"item": "thaumaturge:ingot_void"}, "P": {"item": "minecraft:purpur_block"}, "S": {"item": "minecraft:shulker_shell"}, "C": {"item": "ec_ad:chorus_fossil"}, "E": {"item": "minecraft:ender_eye"}, "L": {"item": "aeronautics:levitite"}}, "result": {"count": 1, "id": "cataclysm:void_eye"}}
```

### Change 31: `legendary_monsters:annihilator_upgrade`

**Changed.** End stone became levitite, four blocks. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["#E#", "EGE", "#E#"], "key": {"#": {"item": "legendary_monsters:enderitium_ingot"}, "E": {"item": "minecraft:end_stone"}, "G": {"item": "legendary_monsters:bottle_of_annihilation"}}, "result": {"id": "legendary_monsters:annihilator_upgrade_smithing_template", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["#E#", "EGE", "#E#"], "key": {"#": {"item": "legendary_monsters:enderitium_ingot"}, "E": {"item": "aeronautics:levitite"}, "G": {"item": "legendary_monsters:bottle_of_annihilation"}}, "result": {"id": "legendary_monsters:annihilator_upgrade_smithing_template", "count": 1}}
```

### Change 32: `undead_revamp2:clogup`

**Changed.** Gold block became bostrox. This is the recipe that doubles the upgrade template. Old recipe from: the mod's own (`theundeadrevamped-1.8f-1.21.1-neoforge.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "pattern": ["aba", "aca", "aaa"], "key": {"a": {"item": "undead_revamp2:cloogerribs"}, "b": {"item": "undead_revamp2:cloggerupgrade"}, "c": {"item": "minecraft:gold_block"}}, "result": {"id": "undead_revamp2:cloggerupgrade", "count": 2}}
new: {"type": "minecraft:crafting_shaped", "pattern": ["aba", "aca", "aaa"], "key": {"a": {"item": "undead_revamp2:cloogerribs"}, "b": {"item": "undead_revamp2:cloggerupgrade"}, "c": {"item": "undead_revamp2:bostroxingot"}}, "result": {"id": "undead_revamp2:cloggerupgrade", "count": 2}}
```

### Change 33: `cgs:mechanical_crafting/launcher`

**Changed.** Two of four andesite alloys became Precision Mechanisms. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "key": {"A": {"item": "create:andesite_alloy"}, "C": {"item": "create:chute"}, "I": {"item": "immersiveengineering:component_steel"}, "L": {"tag": "c:plates/brass"}, "P": {"item": "create:fluid_pipe"}, "W": {"tag": "c:stripped_logs"}}, "pattern": ["APLLPA", "ICCCCI", "WAWWA ", " WW   "], "result": {"count": 1, "id": "cgs:launcher"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "key": {"A": {"item": "create:andesite_alloy"}, "C": {"item": "create:chute"}, "I": {"item": "immersiveengineering:component_steel"}, "L": {"tag": "c:plates/brass"}, "P": {"item": "create:fluid_pipe"}, "W": {"tag": "c:stripped_logs"}, "M": {"item": "create:precision_mechanism"}}, "pattern": ["APLLPA", "ICCCCI", "WMWWM ", " WW   "], "result": {"count": 1, "id": "cgs:launcher"}}
```

### Change 34: `irons_artifice:clockwork_rifle`

**Changed.** Repeater became an electron tube. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["IS ", "SHR", " LM"], "key": {"H": {"item": "minecraft:hopper"}, "I": {"tag": "c:ingots/netherite"}, "L": {"tag": "minecraft:logs"}, "M": {"item": "irons_artifice:clockwork_components"}, "R": {"item": "minecraft:repeater"}, "S": {"tag": "c:ingots/steel"}}, "result": {"count": 1, "id": "irons_artifice:clockwork_rifle"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "pattern": ["IS ", "SHR", " LM"], "key": {"H": {"item": "minecraft:hopper"}, "I": {"tag": "c:ingots/netherite"}, "L": {"tag": "minecraft:logs"}, "M": {"item": "irons_artifice:clockwork_components"}, "R": {"item": "create:electron_tube"}, "S": {"tag": "c:ingots/steel"}}, "result": {"count": 1, "id": "irons_artifice:clockwork_rifle"}}
```

### Change 35: `cataclysm:cursed_eye`

**Changed.** Arcane essence became an arcane ingot. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["GBG", "TET", "GAG"], "key": {"G": {"tag": "c:ingots/gold"}, "B": {"item": "cataclysm:black_steel_ingot"}, "T": {"item": "ec_ad:raptor_talon"}, "E": {"item": "minecraft:ender_eye"}, "A": {"item": "irons_spellbooks:arcane_essence"}}, "result": {"count": 1, "id": "cataclysm:cursed_eye"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["GBG", "TET", "GAG"], "key": {"G": {"tag": "c:ingots/gold"}, "B": {"item": "cataclysm:black_steel_ingot"}, "T": {"item": "ec_ad:raptor_talon"}, "E": {"item": "minecraft:ender_eye"}, "A": {"item": "irons_spellbooks:arcane_ingot"}}, "result": {"count": 1, "id": "cataclysm:cursed_eye"}}
```

### Change 36: `cataclysm:desert_eye`

**Changed.** Gold became electrum, two ingots. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["SAS", "GEG", "SPS"], "key": {"S": {"item": "minecraft:chiseled_sandstone"}, "A": {"tag": "c:gems/amber"}, "G": {"tag": "c:ingots/gold"}, "E": {"item": "minecraft:ender_eye"}, "P": {"item": "create:precision_mechanism"}}, "result": {"count": 1, "id": "cataclysm:desert_eye"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["SAS", "GEG", "SPS"], "key": {"S": {"item": "minecraft:chiseled_sandstone"}, "A": {"tag": "c:gems/amber"}, "G": {"tag": "c:ingots/electrum"}, "E": {"item": "minecraft:ender_eye"}, "P": {"item": "create:precision_mechanism"}}, "result": {"count": 1, "id": "cataclysm:desert_eye"}}
```

### Change 37: `irons_spellbooks:scroll_forge`

**Changed.** Brass casing became the arcane casing. Iron's own recipe stays beside it. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "key": {"D": {"item": "minecraft:polished_deepslate"}, "O": {"item": "minecraft:crying_obsidian"}, "B": {"item": "create:brass_casing"}}, "pattern": ["DDD", " B ", "OOO"], "result": {"count": 1, "id": "irons_spellbooks:scroll_forge"}}
new: {"type": "minecraft:crafting_shaped", "key": {"D": {"item": "minecraft:polished_deepslate"}, "O": {"item": "minecraft:crying_obsidian"}, "B": {"item": "create_wizardry:arcane_casing"}}, "pattern": ["DDD", " B ", "OOO"], "result": {"count": 1, "id": "irons_spellbooks:scroll_forge"}}
```

### Change 38: `createaddition:mechanical_crafting/alternator`

**Changed.** Iron sheets became cincinnasite ingots, six. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:andesite_alloy"}, "I": {"tag": "c:plates/iron"}, "R": {"item": "subterrous:wolfram_rod"}, "S": {"item": "createaddition:copper_spool"}}, "pattern": ["  A  ", " ISI ", "ISRSI", " ISI ", "  A  "], "result": {"count": 1, "id": "createaddition:alternator"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:andesite_alloy"}, "I": {"item": "betternether:cincinnasite_ingot"}, "R": {"item": "subterrous:wolfram_rod"}, "S": {"item": "createaddition:copper_spool"}}, "pattern": ["  A  ", " ISI ", "ISRSI", " ISI ", "  A  "], "result": {"count": 1, "id": "createaddition:alternator"}}
```

### Change 39: `upfall:updraft_compass`

**Changed.** Compass became a gimbal sensor. Old recipe from: the mod's own (`upfall-1.4.0+1.21.1.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"C": {"item": "upfall:dense_cloud"}, "N": {"item": "upfall:nimbusite_ingot"}, "X": {"item": "minecraft:compass"}}, "pattern": [" C ", "CXC", " N "], "result": {"count": 1, "id": "upfall:updraft_compass"}}
new: {"type": "minecraft:crafting_shaped", "key": {"C": {"item": "upfall:dense_cloud"}, "N": {"item": "upfall:nimbusite_ingot"}, "X": {"item": "simulated:gimbal_sensor"}}, "pattern": [" C ", "CXC", " N "], "result": {"count": 1, "id": "upfall:updraft_compass"}}
```

### Change 40: `convergence:creative_fluid_tank`

**Changed.** Spouts became mana siphons. Old recipe from: ours.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["TST", "SCS", "TST"], "key": {"T": {"item": "create:fluid_tank"}, "S": {"item": "create:spout"}, "C": {"item": "create:creative_blaze_cake"}}, "result": {"count": 1, "id": "create:creative_fluid_tank"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["TST", "SCS", "TST"], "key": {"T": {"item": "create:fluid_tank"}, "S": {"item": "create_wizardry:mana_siphon"}, "C": {"item": "create:creative_blaze_cake"}}, "result": {"count": 1, "id": "create:creative_fluid_tank"}}
```

### Change 41: `convergence:creative_energy`

**Changed.** Alternators became Tesla Coils. Old recipe from: ours.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["AXA", "XCX", "AXA"], "key": {"A": {"item": "createaddition:modular_accumulator"}, "X": {"item": "createaddition:alternator"}, "C": {"item": "create:creative_blaze_cake"}}, "result": {"count": 1, "id": "createaddition:creative_energy"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["AXA", "XCX", "AXA"], "key": {"A": {"item": "createaddition:modular_accumulator"}, "X": {"item": "createaddition:tesla_coil"}, "C": {"item": "create:creative_blaze_cake"}}, "result": {"count": 1, "id": "createaddition:creative_energy"}}
```

### Change 42: `convergence:charging/lightning_bottle`

**New.** New: a Tesla Coil charges a glass bottle for 200,000 FE. Old recipe from: none.

```json
old: none
new: {"type": "createaddition:charging", "energy": 200000, "max_charge_rate": 2000, "ingredients": [{"item": "minecraft:glass_bottle"}], "results": [{"id": "irons_spellbooks:lightning_bottle"}]}
```

### Change 43: `irons_spellbooks:filling/arcane_ingot`

**Changed.** Any ingot became iron, copper or gold. Old recipe from: the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`).

```json
old: {"type": "create:filling", "ingredients": [{"tag": "c:ingots"}, {"type": "neoforge:single", "amount": 500, "fluid": "create_wizardry:mana"}], "results": [{"id": "irons_spellbooks:arcane_ingot"}]}
new: {"type": "create:filling", "ingredients": [{"tag": "irons_spellbooks:arcane_ingot_base"}, {"type": "neoforge:single", "amount": 500, "fluid": "create_wizardry:mana"}], "results": [{"id": "irons_spellbooks:arcane_ingot"}]}
```

### Change 44: `create_wizardry:filling/arcane_sheet`

**Changed.** Its tag also held three filled buckets. `convergence:arcane_sheet_base` holds the same five sheets and no bucket. Old recipe from: the mod's own (`create_wizardry-1.21.1-0.5.1-pre1.jar`).

```json
old: {"type": "create:filling", "ingredients": [{"tag": "create_wizardry:create_wizardry_buckets"}, {"type": "neoforge:single", "amount": 500, "fluid": "create_wizardry:mana"}], "results": [{"id": "create_wizardry:arcane_sheet"}]}
new: {"type": "create:filling", "ingredients": [{"tag": "convergence:arcane_sheet_base"}, {"type": "neoforge:single", "amount": 500, "fluid": "create_wizardry:mana"}], "results": [{"id": "create_wizardry:arcane_sheet"}]}
```

### Change 45: `thaumaturge:arcane_workbench/mechanism_complex`

**Switched off.** The recipe with a Precision Mechanism stays. Old recipe from: the mod's own (`thaumaturge-1.21.1-NeoForge-1.1.1.jar`).

```json
old: {"type": "thaumaturge:arcane_workbench_shaped", "crystals": [{"aspect": "thaumaturge:ignis"}, {"aspect": "thaumaturge:aqua"}], "key": {"M": {"item": "thaumaturge:mechanism_simple"}, "Q": {"item": "minecraft:piston"}, "T": {"tag": "c:plates/thaumium"}}, "pattern": [" M ", "TQT", " M "], "research": {"entry": "thaumaturge:base_artifice"}, "result": {"count": 1, "id": "thaumaturge:mechanism_complex"}, "vis": 50}
new: off
```

### Change 47: `occultism:spirit_trade/gambler_iesnium`

**Changed.** Any gem became a diamond. Old recipe from: the mod's own (`occultism-1.21.1-neoforge-1.228.0.jar`).

```json
old: {"type": "occultism:spirit_trade", "ingredient": {"tag": "c:gems"}, "result": {"type": "occultism:weighted_item", "stack": {"count": 1, "id": "occultism:iesnium_nugget"}, "weight": 1}, "trader_id": "occultism:gambler"}
new: {"type": "occultism:spirit_trade", "ingredient": {"tag": "c:gems/diamond"}, "result": {"type": "occultism:weighted_item", "stack": {"count": 1, "id": "occultism:iesnium_nugget"}, "weight": 1}, "trader_id": "occultism:gambler"}
```

### Change 48: `cataclysm:abyssal_sacrifice`

**Changed.** Iron block became the Abyss Eye. Old recipe from: the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:nautilus_shell"}, {"item": "cataclysm:athame"}, {"item": "cataclysm:crystallized_coral"}, {"item": "minecraft:diamond_block"}, {"item": "minecraft:heart_of_the_sea"}, {"item": "minecraft:emerald_block"}, {"item": "minecraft:iron_block"}, {"item": "minecraft:amethyst_block"}, {"item": "minecraft:gold_block"}], "result": {"id": "cataclysm:abyssal_sacrifice", "count": 1}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:nautilus_shell"}, {"item": "cataclysm:athame"}, {"item": "cataclysm:crystallized_coral"}, {"item": "minecraft:diamond_block"}, {"item": "minecraft:heart_of_the_sea"}, {"item": "minecraft:emerald_block"}, {"item": "cataclysm:abyss_eye"}, {"item": "minecraft:amethyst_block"}, {"item": "minecraft:gold_block"}], "result": {"id": "cataclysm:abyssal_sacrifice", "count": 1}}
```

### Change 53: `cataclysm:abyssal_sacrifice2`

**Changed.** The same. Old recipe from: the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:nautilus_shell"}, {"item": "cataclysm:athame"}, {"item": "cataclysm:coral_chunk"}, {"item": "minecraft:diamond_block"}, {"item": "minecraft:heart_of_the_sea"}, {"item": "minecraft:emerald_block"}, {"item": "minecraft:iron_block"}, {"item": "minecraft:amethyst_block"}, {"item": "minecraft:gold_block"}], "result": {"id": "cataclysm:abyssal_sacrifice", "count": 1}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:nautilus_shell"}, {"item": "cataclysm:athame"}, {"item": "cataclysm:coral_chunk"}, {"item": "minecraft:diamond_block"}, {"item": "minecraft:heart_of_the_sea"}, {"item": "minecraft:emerald_block"}, {"item": "cataclysm:abyss_eye"}, {"item": "minecraft:amethyst_block"}, {"item": "minecraft:gold_block"}], "result": {"id": "cataclysm:abyssal_sacrifice", "count": 1}}
```

### Change 49: `cataclysm:burning_ashes`

**Changed.** One of four embers became the Flame Eye. Old recipe from: the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "pattern": ["##", "##"], "key": {"#": {"item": "cataclysm:dying_ember"}}, "result": {"id": "cataclysm:burning_ashes", "count": 1}}
new: {"type": "minecraft:crafting_shaped", "pattern": ["##", "#E"], "key": {"#": {"item": "cataclysm:dying_ember"}, "E": {"item": "cataclysm:flame_eye"}}, "result": {"id": "cataclysm:burning_ashes", "count": 1}}
```

### Change 49: `cataclysm:entities/ignited_revenant`

**Changed.** Drops an ember, no finished ashes. Old recipe from: the mod's own (`L_Ender's Cataclysm 1.21.1-3.33.jar`).

Out:
- pool 1: `cataclysm:burning_ashes` x 1, weight 1 of 1

In:
- pool 1: `cataclysm:dying_ember` x 1, weight 1 of 1

### EQUIPMENT-010: `create_enchantment_industry:pressing/super_enchanting_template`

**Switched off.** Replaced by the next one. Old recipe from: the mod's own (`create-enchantment-industry-2.5.4b.jar`).

```json
old: {"type": "create:pressing", "ingredients": [{"item": "create_enchantment_industry:super_experience_block"}], "results": [{"id": "create_enchantment_industry:super_enchanting_template"}]}
new: off
```

### EQUIPMENT-010: `convergence:deploying/super_enchanting_template`

**New.** New: a Deployer puts a witherite ingot on the block. Old recipe from: none.

```json
old: none
new: {"type": "create:deploying", "ingredients": [{"item": "create_enchantment_industry:super_experience_block"}, {"item": "cataclysm:witherite_ingot"}], "results": [{"id": "create_enchantment_industry:super_enchanting_template"}]}
```

### EQUIPMENT-012: `convergence:mixing/netherite_gold_ingot`

**Changed.** One of the four added parts became mithril. Old recipe from: ours.

```json
old: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_gold"}, {"tag": "c:plates/gold"}, {"tag": "c:plates/gold"}, {"tag": "c:plates/gold"}, {"tag": "c:plates/gold"}], "results": [{"id": "advancednetherite:netherite_gold_ingot"}]}
new: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_gold"}, {"tag": "c:plates/gold"}, {"tag": "c:plates/gold"}, {"tag": "c:plates/gold"}, {"item": "irons_spellbooks:mithril_ingot"}], "results": [{"id": "advancednetherite:netherite_gold_ingot"}]}
```

### EQUIPMENT-012: `convergence:arc_furnace/netherite_gold_ingot`

**Changed.** One of the four added parts became mithril. Old recipe from: ours.

```json
old: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_gold"}, "additives": [{"basePredicate": {"tag": "c:ingots/gold"}, "count": 4}], "results": [{"id": "advancednetherite:netherite_gold_ingot"}], "time": 400, "energy": 409600}
new: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_gold"}, "additives": [{"basePredicate": {"tag": "c:ingots/gold"}, "count": 3}, {"item": "irons_spellbooks:mithril_ingot"}], "results": [{"id": "advancednetherite:netherite_gold_ingot"}], "time": 400, "energy": 409600}
```

### EQUIPMENT-012: `convergence:mixing/netherite_emerald_ingot`

**Changed.** One of the four added parts became iesnium. Old recipe from: ours.

```json
old: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_emerald"}, {"tag": "c:gems/emerald"}, {"tag": "c:gems/emerald"}, {"tag": "c:gems/emerald"}, {"tag": "c:gems/emerald"}], "results": [{"id": "advancednetherite:netherite_emerald_ingot"}]}
new: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_emerald"}, {"tag": "c:gems/emerald"}, {"tag": "c:gems/emerald"}, {"tag": "c:gems/emerald"}, {"item": "occultism:iesnium_ingot"}], "results": [{"id": "advancednetherite:netherite_emerald_ingot"}]}
```

### EQUIPMENT-012: `convergence:arc_furnace/netherite_emerald_ingot`

**Changed.** One of the four added parts became iesnium. Old recipe from: ours.

```json
old: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_emerald"}, "additives": [{"basePredicate": {"tag": "c:gems/emerald"}, "count": 4}], "results": [{"id": "advancednetherite:netherite_emerald_ingot"}], "time": 400, "energy": 409600}
new: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_emerald"}, "additives": [{"basePredicate": {"tag": "c:gems/emerald"}, "count": 3}, {"item": "occultism:iesnium_ingot"}], "results": [{"id": "advancednetherite:netherite_emerald_ingot"}], "time": 400, "energy": 409600}
```

### EQUIPMENT-012: `convergence:mixing/netherite_diamond_ingot`

**Changed.** One of the four added parts became nimbusite. Old recipe from: ours.

```json
old: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_diamond"}, {"tag": "c:gems/diamond"}, {"tag": "c:gems/diamond"}, {"tag": "c:gems/diamond"}, {"tag": "c:gems/diamond"}], "results": [{"id": "advancednetherite:netherite_diamond_ingot"}]}
new: {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"tag": "advancednetherite:ingot/upgrade_to_netherite_diamond"}, {"tag": "c:gems/diamond"}, {"tag": "c:gems/diamond"}, {"tag": "c:gems/diamond"}, {"item": "upfall:nimbusite_ingot"}], "results": [{"id": "advancednetherite:netherite_diamond_ingot"}]}
```

### EQUIPMENT-012: `convergence:arc_furnace/netherite_diamond_ingot`

**Changed.** One of the four added parts became nimbusite. Old recipe from: ours.

```json
old: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_diamond"}, "additives": [{"basePredicate": {"tag": "c:gems/diamond"}, "count": 4}], "results": [{"id": "advancednetherite:netherite_diamond_ingot"}], "time": 400, "energy": 409600}
new: {"type": "immersiveengineering:arc_furnace", "input": {"tag": "advancednetherite:ingot/upgrade_to_netherite_diamond"}, "additives": [{"basePredicate": {"tag": "c:gems/diamond"}, "count": 3}, {"item": "upfall:nimbusite_ingot"}], "results": [{"id": "advancednetherite:netherite_diamond_ingot"}], "time": 400, "energy": 409600}
```

### EQUIPMENT-017: `immersiveengineering:crafting/armor_steel_helmet`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"x": {"tag": "c:plates/steel"}}, "pattern": ["xxx", "x x"], "result": {"count": 1, "id": "immersiveengineering:armor_steel_helmet"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/armor_steel_chestplate`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"x": {"tag": "c:plates/steel"}}, "pattern": ["x x", "xxx", "xxx"], "result": {"count": 1, "id": "immersiveengineering:armor_steel_chestplate"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/armor_steel_leggings`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"x": {"tag": "c:plates/steel"}}, "pattern": ["xxx", "x x", "x x"], "result": {"count": 1, "id": "immersiveengineering:armor_steel_leggings"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/armor_steel_boots`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"x": {"tag": "c:plates/steel"}}, "pattern": ["x x", "x x"], "result": {"count": 1, "id": "immersiveengineering:armor_steel_boots"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/sword_steel`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"tag": "c:rods/treated_wood"}}, "pattern": ["i", "i", "s"], "result": {"count": 1, "id": "immersiveengineering:sword_steel"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/axe_steel`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"tag": "c:rods/treated_wood"}}, "pattern": ["ii", "is", " s"], "result": {"count": 1, "id": "immersiveengineering:axe_steel"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/pickaxe_steel`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"tag": "c:rods/treated_wood"}}, "pattern": ["iii", " s ", " s "], "result": {"count": 1, "id": "immersiveengineering:pickaxe_steel"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/shovel_steel`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"tag": "c:rods/treated_wood"}}, "pattern": ["i", "s", "s"], "result": {"count": 1, "id": "immersiveengineering:shovel_steel"}}
new: off
```

### EQUIPMENT-017: `immersiveengineering:crafting/hoe_steel`

**Switched off.** Create Alloyed's piece stays. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"tag": "c:rods/treated_wood"}}, "pattern": ["ii", " s", " s"], "result": {"count": 1, "id": "immersiveengineering:hoe_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/immersiveengineering/sword_steel`

**Switched off.** Taken out. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_sword_head"}, "handle": [{"item": "alloygear:treated_handle"}], "result": {"id": "immersiveengineering:sword_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/alloyed/steel_sword`

**Changed.** Also takes the treated handle, which only fitted the other set. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_sword_head"}, "handle": [{"item": "create_wt:handle"}, {"item": "alloygear:bamboo_handle"}, {"item": "alloygear:copper_handle"}, {"item": "alloygear:brass_handle"}, {"item": "alloygear:steel_handle"}, {"item": "alloygear:arcane_handle"}], "result": {"id": "alloyed:steel_sword"}}
new: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_sword_head"}, "handle": {"tag": "alloygear:handles"}, "result": {"id": "alloyed:steel_sword"}}
```

### EQUIPMENT-017: `convergence:tool_assembly/immersiveengineering/axe_steel`

**Switched off.** Taken out. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_axe_head"}, "handle": [{"item": "alloygear:treated_handle"}], "result": {"id": "immersiveengineering:axe_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/alloyed/steel_axe`

**Changed.** Also takes the treated handle, which only fitted the other set. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_axe_head"}, "handle": [{"item": "create_wt:handle"}, {"item": "alloygear:bamboo_handle"}, {"item": "alloygear:copper_handle"}, {"item": "alloygear:brass_handle"}, {"item": "alloygear:steel_handle"}, {"item": "alloygear:arcane_handle"}], "result": {"id": "alloyed:steel_axe"}}
new: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_axe_head"}, "handle": {"tag": "alloygear:handles"}, "result": {"id": "alloyed:steel_axe"}}
```

### EQUIPMENT-017: `convergence:tool_assembly/immersiveengineering/pickaxe_steel`

**Switched off.** Taken out. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_pickaxe_head"}, "handle": [{"item": "alloygear:treated_handle"}], "result": {"id": "immersiveengineering:pickaxe_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/alloyed/steel_pickaxe`

**Changed.** Also takes the treated handle, which only fitted the other set. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_pickaxe_head"}, "handle": [{"item": "create_wt:handle"}, {"item": "alloygear:bamboo_handle"}, {"item": "alloygear:copper_handle"}, {"item": "alloygear:brass_handle"}, {"item": "alloygear:steel_handle"}, {"item": "alloygear:arcane_handle"}], "result": {"id": "alloyed:steel_pickaxe"}}
new: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_pickaxe_head"}, "handle": {"tag": "alloygear:handles"}, "result": {"id": "alloyed:steel_pickaxe"}}
```

### EQUIPMENT-017: `convergence:tool_assembly/immersiveengineering/shovel_steel`

**Switched off.** Taken out. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_shovel_head"}, "handle": [{"item": "alloygear:treated_handle"}], "result": {"id": "immersiveengineering:shovel_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/alloyed/steel_shovel`

**Changed.** Also takes the treated handle, which only fitted the other set. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_shovel_head"}, "handle": [{"item": "create_wt:handle"}, {"item": "alloygear:bamboo_handle"}, {"item": "alloygear:copper_handle"}, {"item": "alloygear:brass_handle"}, {"item": "alloygear:steel_handle"}, {"item": "alloygear:arcane_handle"}], "result": {"id": "alloyed:steel_shovel"}}
new: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_shovel_head"}, "handle": {"tag": "alloygear:handles"}, "result": {"id": "alloyed:steel_shovel"}}
```

### EQUIPMENT-017: `convergence:tool_assembly/immersiveengineering/hoe_steel`

**Switched off.** Taken out. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_hoe_head"}, "handle": [{"item": "alloygear:treated_handle"}], "result": {"id": "immersiveengineering:hoe_steel"}}
new: off
```

### EQUIPMENT-017: `convergence:tool_assembly/alloyed/steel_hoe`

**Changed.** Also takes the treated handle, which only fitted the other set. Old recipe from: ours.

```json
old: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_hoe_head"}, "handle": [{"item": "create_wt:handle"}, {"item": "alloygear:bamboo_handle"}, {"item": "alloygear:copper_handle"}, {"item": "alloygear:brass_handle"}, {"item": "alloygear:steel_handle"}, {"item": "alloygear:arcane_handle"}], "result": {"id": "alloyed:steel_hoe"}}
new: {"type": "alloygear:tool_assembly", "head": {"item": "create_wt:steel_hoe_head"}, "handle": {"tag": "alloygear:handles"}, "result": {"id": "alloyed:steel_hoe"}}
```

### EQUIPMENT-017: `protection_pixel:bloodprisonerloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"C": {"tag": "c:ingots/brass"}, "B": {"item": "undead_revamp2:suckermemebrane"}, "D": {"item": "immersiveengineering:armor_steel_helmet"}, "A": {"item": "minecraft:iron_ingot"}, "E": {"item": "create:fluid_pipe"}, "F": {"item": "create:iron_sheet"}, "G": {"item": "create:fluid_valve"}}, "pattern": [" ABA ", "ACDCA", "EFGFE"], "result": {"id": "protection_pixel:bloodprisoner_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"C": {"tag": "c:ingots/brass"}, "B": {"item": "undead_revamp2:suckermemebrane"}, "D": {"item": "alloyed:steel_helmet"}, "A": {"item": "minecraft:iron_ingot"}, "E": {"item": "create:fluid_pipe"}, "F": {"item": "create:iron_sheet"}, "G": {"item": "create:fluid_valve"}}, "pattern": [" ABA ", "ACDCA", "EFGFE"], "result": {"id": "protection_pixel:bloodprisoner_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:closedloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:iron_sheet"}, "B": {"item": "minecraft:glass_pane"}, "C": {"item": "minecraft:iron_ingot"}, "D": {"item": "immersiveengineering:armor_steel_helmet"}, "E": {"tag": "c:ingots/brass"}, "F": {"item": "create:brass_sheet"}}, "pattern": [" A A ", " BBB ", "CBDBC", " EFE "], "result": {"id": "protection_pixel:closed_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:iron_sheet"}, "B": {"item": "minecraft:glass_pane"}, "C": {"item": "minecraft:iron_ingot"}, "D": {"item": "alloyed:steel_helmet"}, "E": {"tag": "c:ingots/brass"}, "F": {"item": "create:brass_sheet"}}, "pattern": [" A A ", " BBB ", "CBDBC", " EFE "], "result": {"id": "protection_pixel:closed_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:hammerloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:brass_sheet"}, "B": {"tag": "c:ingots/brass"}, "C": {"item": "create:iron_sheet"}, "D": {"item": "immersiveengineering:armor_steel_helmet"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "wan_ancient_beasts:crusher_spike"}}, "pattern": [" AEA ", "BFEFB", "ACDCA", "BCCCB"], "result": {"id": "protection_pixel:hammer_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:brass_sheet"}, "B": {"tag": "c:ingots/brass"}, "C": {"item": "create:iron_sheet"}, "D": {"item": "alloyed:steel_helmet"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "wan_ancient_beasts:crusher_spike"}}, "pattern": [" AEA ", "BFEFB", "ACDCA", "BCCCB"], "result": {"id": "protection_pixel:hammer_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:hunterloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"tag": "c:ingots/brass"}, "B": {"item": "undead_revamp2:huntereye"}, "C": {"item": "create:brass_sheet"}, "D": {"item": "create:electron_tube"}, "E": {"item": "immersiveengineering:armor_steel_helmet"}, "F": {"item": "create:iron_sheet"}}, "pattern": ["AB BA", " ACA ", " DEC ", " FAF "], "result": {"id": "protection_pixel:hunter_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"tag": "c:ingots/brass"}, "B": {"item": "undead_revamp2:huntereye"}, "C": {"item": "create:brass_sheet"}, "D": {"item": "create:electron_tube"}, "E": {"item": "alloyed:steel_helmet"}, "F": {"item": "create:iron_sheet"}}, "pattern": ["AB BA", " ACA ", " DEC ", " FAF "], "result": {"id": "protection_pixel:hunter_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:lancerloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"tag": "c:ingots/brass"}, "B": {"item": "create:brass_sheet"}, "C": {"item": "create:cogwheel"}, "D": {"item": "minecraft:iron_ingot"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "immersiveengineering:armor_steel_helmet"}, "G": {"item": "create:iron_sheet"}}, "pattern": ["  A  ", " BCB ", "DEFED", " AGA "], "result": {"id": "protection_pixel:lancer_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"tag": "c:ingots/brass"}, "B": {"item": "create:brass_sheet"}, "C": {"item": "create:cogwheel"}, "D": {"item": "minecraft:iron_ingot"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "alloyed:steel_helmet"}, "G": {"item": "create:iron_sheet"}}, "pattern": ["  A  ", " BCB ", "DEFED", " AGA "], "result": {"id": "protection_pixel:lancer_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:nightdemonloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:iron_sheet"}, "B": {"item": "undead_revamp2:heavytooth"}, "C": {"item": "create:electron_tube"}, "D": {"item": "create:brass_sheet"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "immersiveengineering:armor_steel_helmet"}, "G": {"tag": "c:ingots/brass"}}, "pattern": ["ABCBA", "DEFED", " AGA "], "result": {"id": "protection_pixel:nightdemon_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:iron_sheet"}, "B": {"item": "undead_revamp2:heavytooth"}, "C": {"item": "create:electron_tube"}, "D": {"item": "create:brass_sheet"}, "E": {"item": "minecraft:glass_pane"}, "F": {"item": "alloyed:steel_helmet"}, "G": {"tag": "c:ingots/brass"}}, "pattern": ["ABCBA", "DEFED", " AGA "], "result": {"id": "protection_pixel:nightdemon_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:plagueloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:brass_sheet"}, "B": {"item": "protection_pixel:emptywatertank"}, "C": {"item": "minecraft:iron_ingot"}, "D": {"item": "create:propeller"}, "E": {"item": "immersiveengineering:armor_steel_helmet"}, "F": {"item": "minecraft:iron_nugget"}, "G": {"item": "minecraft:glass_pane"}, "H": {"item": "undead_revamp2:acidsack"}}, "pattern": [" ABA ", "CDEDC", " FGF ", "  H  "], "result": {"id": "protection_pixel:plague_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "create:brass_sheet"}, "B": {"item": "protection_pixel:emptywatertank"}, "C": {"item": "minecraft:iron_ingot"}, "D": {"item": "create:propeller"}, "E": {"item": "alloyed:steel_helmet"}, "F": {"item": "minecraft:iron_nugget"}, "G": {"item": "minecraft:glass_pane"}, "H": {"item": "undead_revamp2:acidsack"}}, "pattern": [" ABA ", "CDEDC", " FGF ", "  H  "], "result": {"id": "protection_pixel:plague_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:tosakihelmetloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "protection_pixel:heatresistantceramicsheet"}, "B": {"item": "protection_pixel:smallnetheritesheet"}, "C": {"item": "minecraft:tinted_glass"}, "D": {"item": "create:precision_mechanism"}, "E": {"item": "immersiveengineering:armor_steel_helmet"}}, "pattern": ["AABAA", "ACEDA", "AA AA"], "result": {"id": "protection_pixel:tosaki_helmet", "count": 1}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": true, "key": {"A": {"item": "protection_pixel:heatresistantceramicsheet"}, "B": {"item": "protection_pixel:smallnetheritesheet"}, "C": {"item": "minecraft:tinted_glass"}, "D": {"item": "create:precision_mechanism"}, "E": {"item": "alloyed:steel_helmet"}}, "pattern": ["AABAA", "ACEDA", "AA AA"], "result": {"id": "protection_pixel:tosaki_helmet", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:chestplatelingingloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "pattern": [" a ", "bcb", "ded"], "key": {"a": {"item": "create:precision_mechanism"}, "b": {"item": "minecraft:iron_ingot"}, "c": {"item": "immersiveengineering:armor_steel_chestplate"}, "d": {"item": "minecraft:iron_nugget"}, "e": {"item": "minecraft:blaze_powder"}}, "result": {"id": "protection_pixel:chestplatelining", "count": 1}}
new: {"type": "minecraft:crafting_shaped", "pattern": [" a ", "bcb", "ded"], "key": {"a": {"item": "create:precision_mechanism"}, "b": {"item": "minecraft:iron_ingot"}, "c": {"item": "alloyed:steel_chestplate"}, "d": {"item": "minecraft:iron_nugget"}, "e": {"item": "minecraft:blaze_powder"}}, "result": {"id": "protection_pixel:chestplatelining", "count": 1}}
```

### EQUIPMENT-017: `protection_pixel:leggingsliningloot`

**Changed.** Asks for Create Alloyed's steel armor. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "pattern": [" a ", "bcb", "ded"], "key": {"a": {"item": "create:precision_mechanism"}, "b": {"item": "minecraft:iron_nugget"}, "c": {"item": "immersiveengineering:armor_steel_leggings"}, "d": {"item": "minecraft:iron_ingot"}, "e": {"item": "minecraft:blaze_powder"}}, "result": {"id": "protection_pixel:leggingslining", "count": 1}}
new: {"type": "minecraft:crafting_shaped", "pattern": [" a ", "bcb", "ded"], "key": {"a": {"item": "create:precision_mechanism"}, "b": {"item": "minecraft:iron_nugget"}, "c": {"item": "alloyed:steel_leggings"}, "d": {"item": "minecraft:iron_ingot"}, "e": {"item": "minecraft:blaze_powder"}}, "result": {"id": "protection_pixel:leggingslining", "count": 1}}
```

### EQUIPMENT-017: `immersiveengineering:crafting/toolupgrade_revolver_bayonet`

**Changed.** Asks for Create Alloyed's steel sword. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"item": "immersiveengineering:sword_steel"}, "w": {"tag": "c:wires/copper"}}, "pattern": ["ws", "iw"], "result": {"count": 1, "id": "immersiveengineering:toolupgrade_revolver_bayonet"}}
new: {"type": "minecraft:crafting_shaped", "key": {"i": {"tag": "c:ingots/steel"}, "s": {"item": "alloyed:steel_sword"}, "w": {"tag": "c:wires/copper"}}, "pattern": ["ws", "iw"], "result": {"count": 1, "id": "immersiveengineering:toolupgrade_revolver_bayonet"}}
```

### EQUIPMENT-017: `irons_artifice:bayonet_attachment_modifier`

**Changed.** The same. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "key": {"#": {"item": "immersiveengineering:sword_steel"}, "*": {"item": "irons_artifice:simple_mechanical_components"}}, "pattern": ["*", "#"], "result": {"count": 1, "id": "irons_artifice:bayonet_attachment_modifier"}}
new: {"type": "minecraft:crafting_shaped", "key": {"#": {"item": "alloyed:steel_sword"}, "*": {"item": "irons_artifice:simple_mechanical_components"}}, "pattern": ["*", "#"], "result": {"count": 1, "id": "irons_artifice:bayonet_attachment_modifier"}}
```

### EQUIPMENT-018: `alloyed:mixing/bronze_ingot`

**Changed.** Needs no heat. Old recipe from: the mod's own (`alloyed-3.0.12+1.21.1-neoforge.jar`).

```json
old: {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"item": "minecraft:copper_ingot"}, {"tag": "c:nuggets/zinc"}, {"tag": "c:nuggets/zinc"}, {"tag": "c:nuggets/zinc"}, {"item": "create:cinder_flour"}], "results": [{"id": "alloyed:bronze_ingot"}], "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["create"]}]}
new: {"type": "create:mixing", "ingredients": [{"item": "minecraft:copper_ingot"}, {"tag": "c:nuggets/zinc"}, {"tag": "c:nuggets/zinc"}, {"tag": "c:nuggets/zinc"}, {"item": "create:cinder_flour"}], "results": [{"id": "alloyed:bronze_ingot"}], "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["create"]}]}
```

### EQUIPMENT-018: `alloyed:mixing/bronze_ingot_x3`

**Changed.** The same. Old recipe from: the mod's own (`alloyed-3.0.12+1.21.1-neoforge.jar`).

```json
old: {"type": "create:mixing", "heat_requirement": "heated", "ingredients": [{"item": "minecraft:copper_ingot"}, {"item": "minecraft:copper_ingot"}, {"item": "minecraft:copper_ingot"}, {"tag": "c:ingots/zinc"}, {"item": "create:cinder_flour"}, {"item": "create:cinder_flour"}, {"item": "create:cinder_flour"}], "results": [{"count": 3, "id": "alloyed:bronze_ingot"}], "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["create"]}]}
new: {"type": "create:mixing", "ingredients": [{"item": "minecraft:copper_ingot"}, {"item": "minecraft:copper_ingot"}, {"item": "minecraft:copper_ingot"}, {"tag": "c:ingots/zinc"}, {"item": "create:cinder_flour"}, {"item": "create:cinder_flour"}, {"item": "create:cinder_flour"}], "results": [{"count": 3, "id": "alloyed:bronze_ingot"}], "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["create"]}]}
```

### Change W8: `convergence:crafting/speed_controller_from_kairite`

**New.** Second way, proposed (RECIPES-043). Old recipe from: none.

```json
old: none
new: {"type": "minecraft:crafting_shaped", "pattern": ["G", "C"], "key": {"G": {"item": "upfall:kairite_gear"}, "C": {"item": "create:brass_casing"}}, "result": {"count": 1, "id": "create:rotation_speed_controller"}}
```

### Change W8: `convergence:crushing/dragon_bone_block`

**New.** Proposed (RECIPES-043). Old recipe from: none.

```json
old: none
new: {"type": "create:crushing", "processing_time": 250, "ingredients": [{"item": "betterend:dragon_bone_block"}], "results": [{"id": "minecraft:bone_meal", "count": 6}, {"id": "minecraft:bone_meal", "count": 3, "chance": 0.5}, {"id": "betterend:ender_dust", "chance": 0.25}]}
```

### Change LEAD-050: `convergence:mechanical_crafting/creative_blaze_cake`

**Changed.** One Kairite Gear in place of one of the two Precision Mechanisms. Old recipe from: ours.

```json
old: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["AIWCB", "SLGFV", "TPKPO", "RMDEU", "HNYXZ"], "key": {"A": {"item": "cataclysm:ancient_metal_ingot"}, "I": {"item": "cataclysm:ignitium_ingot"}, "W": {"item": "cataclysm:witherite_ingot"}, "C": {"item": "cataclysm:cursium_ingot"}, "B": {"item": "cataclysm:black_steel_ingot"}, "S": {"item": "cataclysm:essence_of_the_storm"}, "L": {"item": "cataclysm:abyssal_egg"}, "G": {"item": "cataclysm:gauntlet_of_guard"}, "F": {"item": "cataclysm:monstrous_horn"}, "V": {"item": "cataclysm:void_core"}, "T": {"item": "ec_ad:raptor_talon"}, "P": {"item": "create:precision_mechanism"}, "K": {"item": "create:blaze_cake"}, "O": {"item": "ec_ad:obsidian_horn"}, "R": {"item": "ec_ad:coral_rib"}, "M": {"item": "irons_spellbooks:divine_soulshard"}, "D": {"item": "irons_spellbooks:upgrade_orb"}, "E": {"item": "irons_spellbooks:energized_core"}, "U": {"item": "ec_ad:chorus_fossil"}, "H": {"item": "ec_ad:lush_core"}, "N": {"item": "createaddition:electrum_ingot"}, "Y": {"item": "simulated:gyroscopic_mechanism"}, "X": {"item": "aeronautics:levitite"}, "Z": {"item": "subterrous:wolfram_block"}}, "result": {"count": 1, "id": "create:creative_blaze_cake"}}
new: {"type": "create:mechanical_crafting", "accept_mirrored": false, "pattern": ["AIWCB", "SLGFV", "TPKJO", "RMDEU", "HNYXZ"], "key": {"A": {"item": "cataclysm:ancient_metal_ingot"}, "I": {"item": "cataclysm:ignitium_ingot"}, "W": {"item": "cataclysm:witherite_ingot"}, "C": {"item": "cataclysm:cursium_ingot"}, "B": {"item": "cataclysm:black_steel_ingot"}, "S": {"item": "cataclysm:essence_of_the_storm"}, "L": {"item": "cataclysm:abyssal_egg"}, "G": {"item": "cataclysm:gauntlet_of_guard"}, "F": {"item": "cataclysm:monstrous_horn"}, "V": {"item": "cataclysm:void_core"}, "T": {"item": "ec_ad:raptor_talon"}, "P": {"item": "create:precision_mechanism"}, "J": {"item": "upfall:kairite_gear"}, "K": {"item": "create:blaze_cake"}, "O": {"item": "ec_ad:obsidian_horn"}, "R": {"item": "ec_ad:coral_rib"}, "M": {"item": "irons_spellbooks:divine_soulshard"}, "D": {"item": "irons_spellbooks:upgrade_orb"}, "E": {"item": "irons_spellbooks:energized_core"}, "U": {"item": "ec_ad:chorus_fossil"}, "H": {"item": "ec_ad:lush_core"}, "N": {"item": "createaddition:electrum_ingot"}, "Y": {"item": "simulated:gyroscopic_mechanism"}, "X": {"item": "aeronautics:levitite"}, "Z": {"item": "subterrous:wolfram_block"}}, "result": {"count": 1, "id": "create:creative_blaze_cake"}}
```

### Change LEAD-034: `betternether:chests/city_surprise`

**Changed.** No finished flaming ruby chestplate (WORLD-029). Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

Out:
- pool 5: `betternether:flaming_ruby_chestplate` x 1, weight 29 of 1000

In:
- nothing

### Change LEAD-042: `betternether:chests/library`

**Changed.** Materials instead of finished gear (WORLD-032). Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

Out:
- pool 2: `betternether:flaming_ruby_pickaxe` x 1, weight 4 of 86
- pool 2: `minecraft:netherite_pickaxe` x 1, weight 2 of 86

In:
- pool 2: `irons_spellbooks:cinder_essence` x 1 to 3, weight 4 of 86
- pool 2: `minecraft:netherite_scrap` x 1 to 1, weight 2 of 86

### Change LEAD-042: `betternether:chests/wither_tower_bonus`

**Changed.** Materials instead of finished gear (WORLD-032). Old recipe from: the mod's own (`BetterNether-21.0.35.jar`).

Out:
- pool 2: `betternether:flaming_ruby_sword` x 1, weight 1 of 1
- pool 5: `betternether:flaming_ruby_helmet` x 1, weight 3 of 11
- pool 5: `betternether:flaming_ruby_chestplate` x 1, weight 3 of 11
- pool 5: `betternether:flaming_ruby_leggings` x 1, weight 3 of 11
- pool 5: `betternether:flaming_ruby_boots` x 1, weight 2 of 11

In:
- pool 2: `irons_spellbooks:cinder_essence` x 2 to 4, weight 1 of 1
- pool 5: `betternether:nether_ruby_block` x 1 to 1, weight 3 of 11
- pool 5: `betternether:nether_ruby_block` x 1 to 1, weight 3 of 11
- pool 5: `betternether:nether_ruby_block` x 1 to 1, weight 3 of 11
- pool 5: `betternether:nether_ruby_block` x 1 to 1, weight 2 of 11

### Change LEAD-055: `irons_spellbooks:chests/battleground/burial_loot`

**Changed.** Netherite scrap instead of a finished netherite sword (WORLD-035). Old recipe from: the mod's own (`irons_spellbooks-1.21.1-3.16.5.jar`).

Out:
- pool 4: `minecraft:netherite_sword` x 1, weight 1 of 21

In:
- pool 4: `minecraft:netherite_scrap` x 1, weight 1 of 21

### Change Elites: `worldtiers:elites/slagback`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `undead_revamp2:heavyupgrade` x 1 to 1, weight 1 of 1
- pool 2: `undead_revamp2:heavytooth` x 1 to 2, weight 1 of 1
- pool 3: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/hollow_marshal`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `cataclysm:black_steel_ingot` x 2 to 2, weight 1 of 1
- pool 2: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/packleader`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `undead_revamp2:bostroxingot` x 2 to 3, weight 1 of 1
- pool 2: `undead_revamp2:huntereye` x 1 to 1, weight 1 of 1
- pool 3: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/cinder_herald`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `irons_spellbooks:cinder_essence` x 2 to 2, weight 1 of 1
- pool 2: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/hexbound_cantor`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `irons_spellbooks:blank_rune` x 1 to 1, weight 1 of 1
- pool 2: `irons_spellbooks:scroll` x 1 to 1, weight 1 of 1
- pool 3: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/unblinking_guardian`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `thaumaturge:eldritch_eye` x 1 to 1, weight 1 of 1
- pool 2: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/rift_stalker`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `legendary_monsters:infected_chorus_fruit` x 4 to 4, weight 1 of 1
- pool 2: `legendary_monsters:enderitium_gem` x 2 to 2, weight 1 of 1
- pool 3: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/gale_tyrant`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `upfall:duskwing_plume` x 4 to 4, weight 1 of 1
- pool 2: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change Elites: `worldtiers:elites/tide_reaver`

**New.** Loot of a new elite. Old recipe from: none.

Out:

In:
- pool 1: `cataclysm:lacrima` x 2 to 2, weight 1 of 1
- pool 2: `thaumaturge:gameplay/champion_bag` x 1, weight 1 of 1

### Change B21: `convergence:qol/crafting/flint`

**Changed.** Three gravel in an L, so gravel slabs can be made. Old recipe from: ours.

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:gravel"}, {"item": "minecraft:gravel"}, {"item": "minecraft:gravel"}], "result": {"id": "minecraft:flint", "count": 1}}
new: {"type": "minecraft:crafting_shaped", "pattern": ["GG", "G "], "key": {"G": {"item": "minecraft:gravel"}}, "result": {"count": 1, "id": "minecraft:flint"}}
```

### Change B22: `farmersdelight:rice_bale`

**Switched off.** Off: the straw block is the same nine panicles. Old recipe from: ours, over the mod's own.

```json
old: {"type": "minecraft:crafting_shaped", "key": {"#": {"item": "kaleidoscope_cookery:rice_panicle"}}, "pattern": ["###", "###", "###"], "result": {"count": 1, "id": "farmersdelight:rice_bale"}}
new: off
```

### Change B22: `farmersdelight:horse_feed`

**Changed.** Takes the straw block. Old recipe from: the mod's own (`FarmersDelight-1.21.1-1.3.4.jar`).

```json
old: {"type": "minecraft:crafting_shapeless", "ingredients": [[{"item": "minecraft:hay_block"}, {"item": "farmersdelight:rice_bale"}], {"item": "minecraft:apple"}, {"item": "minecraft:apple"}, {"item": "minecraft:golden_carrot"}], "result": {"count": 1, "id": "farmersdelight:horse_feed"}}
new: {"type": "minecraft:crafting_shapeless", "ingredients": [[{"item": "minecraft:hay_block"}, {"item": "kaleidoscope_cookery:straw_block"}], {"item": "minecraft:apple"}, {"item": "minecraft:apple"}, {"item": "minecraft:golden_carrot"}], "result": {"count": 1, "id": "farmersdelight:horse_feed"}}
```

### Change B22: `farmersdelight:blocks/rice_bale`

**Changed.** A placed bale drops a straw block. Old recipe from: the mod's own (`FarmersDelight-1.21.1-1.3.4.jar`).

Out:
- pool 1: `farmersdelight:rice_bale` x 1, weight 1 of 1

In:
- pool 1: `kaleidoscope_cookery:straw_block` x 1, weight 1 of 1

### Change B23: `immersiveengineering:crusher/ore_gold`

**Changed.** Leaves out Nether gold ore, which has its own recipe. Old recipe from: ours, over the mod's own.

```json
old: {"type": "immersiveengineering:crusher", "energy": 6000, "input": {"tag": "c:ores/gold"}, "result": {"count": 3, "id": "create:crushed_raw_gold"}, "secondaries": []}
new: {"type": "immersiveengineering:crusher", "energy": 6000, "input": {"type": "neoforge:difference", "base": {"tag": "c:ores/gold"}, "subtracted": [{"item": "minecraft:nether_gold_ore"}]}, "result": {"count": 3, "id": "create:crushed_raw_gold"}, "secondaries": []}
```

### Change B23: `immersiveengineering:crusher/ore_quartz`

**Changed.** Leaves out Thaumaturge's two quartz ores, which have their own recipes. Old recipe from: the mod's own (`ImmersiveEngineering-1.21.1-12.4.2-194.jar`).

```json
old: {"type": "immersiveengineering:crusher", "energy": 6000, "input": {"tag": "c:ores/quartz"}, "result": {"basePredicate": {"item": "minecraft:quartz"}, "count": 3}, "secondaries": [{"chance": 0.25, "conditions": [{"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:dusts/sulfur"}}], "output": {"tag": "c:dusts/sulfur"}}]}
new: {"type": "immersiveengineering:crusher", "energy": 6000, "input": {"type": "neoforge:difference", "base": {"tag": "c:ores/quartz"}, "subtracted": [{"item": "thaumaturge:ore_quartz"}, {"item": "thaumaturge:deepslate_ore_quartz"}]}, "result": {"basePredicate": {"item": "minecraft:quartz"}, "count": 3}, "secondaries": [{"chance": 0.25, "conditions": [{"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:dusts/sulfur"}}], "output": {"tag": "c:dusts/sulfur"}}]}
```
