# Boss Bags (`bossbags`)

`BRIEF-2.md` section 4.6. Owner: loot agent. A boss no longer leaves its loot for whoever is quickest: every player who hurt it gets a bag of their own.

## What a player sees
- When a boss falls, each player who hurt it gets one bag, at the place where it fell. The bag glows, and in a group it says whose it is.
- Only the owner can pick it up and open it (use it in the hand). The loot goes into the inventory and the chat lists it. What does not fit stays in the bag.
- Nothing destroys a bag. Lava, fire, explosions and cactus leave it alone; out of the void it comes to its owner, and after five minutes on the ground as well.
- Who is dead, far away, in another world or offline gets the bag later: after the respawn, at once into the inventory, or at the next login. A full inventory is no problem either, the bag waits for a free slot.
- `/bossbags` lists the unopened bags, `/bossbags recall` brings all of them, also one that was left in a chest or a grave. For operators: `/bossbags of <player>`.

## How it works
| Part | Class | What it does |
|---|---|---|
| Which mob is a boss | `Kinds` | the tag `bossbags:has_bag`, which holds `#c:bosses`, and the files below |
| Who fought it | `Fights` | each hit is written into the boss's own saved data, so it is there again after a restart |
| The loot | `Fights` | catches what the boss drops, makes a share for each of the others |
| The bags | `Ledger` | everything unopened, with its contents, in `data/bossbags.dat` of the world |
| The item | `BagItem` | only a **claim** on a bag of the ledger |
| Bringing them | `Delivery` | places, hands over, takes out of the void and out of graves |

**The item is only a claim.** The loot lies in the world's save. So a copied bag is worth nothing: the first opening empties the ledger, and the copies fall to dust. A lost one can be given again: each issue has a number, and only the newest counts.

**Who counts.** Every player who took at least some health from the boss: with a weapon, a projectile, a spell, a pet, or a summon of Iron's Spells or Ars Nouveau. A machine that acts as a player (Deployer, turret) does not. Healing or standing near does not. A boss that is at full health again and was left alone for five minutes forgets.

**Whose bag is the killer's.** The player with the last blow. If lava, a fall or a machine finished the boss, the player who hurt it most gets the credit, also for world tiers.

**Three ways a boss gives loot, all caught:**
1. Through the game's drop event, at the very end, after all other mods have added, changed or removed items.
2. Put into the world by the boss's code while it dies (Dead King).
3. Put into the world by the boss's code while its death still plays (Tyros after 8 seconds, Hierophant after 3).

**The shares of the others** (`roll` in the boss's file):
| `roll` | Does | For |
|---|---|---|
| `death` (normal) | everything the game does at a kill once more, for that player: loot table, drops from code, then all other mods | nearly all |
| `table` | the loot table only | Hierophant |
| `irons` | the handler of Iron's Spells with its extra tables for each player and for ominous fights | Dead King, Tyros |

**What stays as it was:** a boss that no player hurt drops its loot into the world, so farms run by machines work as before. Experience, blocks and chests the boss leaves, the Reliquary of the mazes (it already gives each player their own pearl) and the crates of the Crimson Portal are not touched. With `doMobLoot` off there are no bags.

## Adding a boss
A mob in the convention tag `c:bosses` needs nothing: it gets the plain sack in a colour of its own. For more, add one file `data/<mod>/bossbags/<mob>.json` in any data pack; `/reload` reads it:

```json
{"look": "flame", "color": "ff9a30"}
```

| Field | Meaning |
|---|---|
| `look` | `plain`, `flame`, `sea`, `void`, `undead`, `machine`, `sand`, `eldritch`, `wild`, `frost`, `sky`, `sculk` |
| `color` | cord, seal and particles, as RRGGBB |
| `name` | only if the bag shall not use the mob's own name |
| `roll` | see above |
| `loot` | list of loot tables that every fighter gets on top, for bosses whose own code gives the reward |
| `replaces` | list of items the boss's code hands out at its death. They no longer appear, on the ground or in a pocket |
| `bag` | `false`: this mob gets no bag, although a tag calls it a boss |
| `mark` | `{"key": ..., "value": ...}`: only mobs with this word in their saved data (`NeoForgeData`), as the elites. The file's name is then free |

Ours are written by `convergence-src/bossbags/data.py` (one line for each boss), the pictures and models by `tools/bossbag_art.py`. After that: `tools/build.sh bossbags` and the test `LootBags` with `--part <mod>`.

If the friend's bag stays empty in that test, the boss gives its loot late: try `"roll": "table"`. If something lies beside the bags, its code drops it in a way of its own: see `Fights.join`.

## Throwback
Its three bosses give treasure bags of their own to every player within 128 blocks, fighter or not. Its code does the same for the **Wither**, with the golem's bag. The files of these four name the bag's loot table in `loot` and the bag in `replaces`: same contents, one bag, only for who fought. If nobody fought, the contents lie on the ground once. The tables are Throwback's own and read at the kill, so a data pack that changes them changes our bags, too. Without Throwback those fields do nothing. A treasure bag somebody already has still opens. The worm takes damage on its body as well; Throwback passes that to the head with the attacker's name, so it counts.

## Settings
`config/bossbags-common.toml`: `enabled`, `keep_credit`, `near` (64 blocks), `ground_seconds` (300), `forget_seconds` (300).

## The bosses, and how each really gives its loot
| Boss | Look | Its loot comes from | In the test: killer / friend |
|---|---|---|---|
| `minecraft:ender_dragon` | void | no table; Iron's Spells adds loot in the drop event | 2 ends_delight:dragon_leg, 4 ends_delight:dragon_tooth, 6 ends_delight:raw_dragon_meat, 1 immersiveengineering:shader_bag_epic, 35 irons_spellbooks:arcane_essence, 8 irons_spellbooks:dragonskin / 2 ends_delight:dragon_leg, 4 ends_delight:dragon_tooth, 5 ends_delight:raw_dragon_meat, 1 immersiveengineering:shader_bag_epic, 30 irons_spellbooks:arcane_essence, 9 irons_spellbooks:dragonskin |
| `minecraft:wither` | undead | code; with Throwback also the golem's treasure bag, replaced by `loot` | 4 kaleidoscope_nether:wither_rib, 1 minecraft:blast_furnace, 3 minecraft:emerald, 1 minecraft:enchanted_golden_apple, 1 minecraft:nether_star, 8 minecraft:redstone, 1 throwback:cement_shoes, 1 throwback:phage, 29 throwback:redstone_geode / 4 kaleidoscope_nether:wither_rib, 1 minecraft:blast_furnace, 2 minecraft:emerald, 1 minecraft:enchanted_golden_apple, 1 minecraft:nether_star, 15 minecraft:redstone, 1 throwback:cement_shoes, 1 throwback:hewer, 20 throwback:redstone_geode |
| `minecraft:elder_guardian` | sea | table | 2 minecraft:cod, 2 minecraft:prismarine_shard, 1 minecraft:tide_armor_trim_smithing_template, 1 minecraft:wet_sponge / 1 minecraft:prismarine_crystals, 1 minecraft:prismarine_shard, 1 minecraft:wet_sponge |
| `minecraft:warden` | sculk | table | 1 minecraft:sculk_catalyst / 1 minecraft:sculk_catalyst |
| `ars_nouveau:wilden_boss` | wild | code | 1 ars_nouveau:wilden_tribute, 1 immersiveengineering:shader_bag_epic / 1 ars_nouveau:wilden_tribute, 1 immersiveengineering:shader_bag_epic |
| `cataclysm:ancient_remnant` | sand | table | 1 cataclysm:ancient_metal_block, 1 cataclysm:remnant_skull, 1 cataclysm:sandstorm_in_a_bottle, 1 immersiveengineering:shader_bag_epic / 1 cataclysm:ancient_metal_block, 1 cataclysm:remnant_skull, 1 cataclysm:sandstorm_in_a_bottle, 1 immersiveengineering:shader_bag_epic |
| `cataclysm:ender_guardian` | void | table | 1 cataclysm:gauntlet_of_guard, 1 immersiveengineering:shader_bag_epic, 1 lendersdelight:ender_guardian_crystal / 1 cataclysm:gauntlet_of_guard, 1 immersiveengineering:shader_bag_epic, 1 lendersdelight:ender_guardian_crystal |
| `cataclysm:ignis` | flame | table | 3 cataclysm:ignitium_ingot / 3 cataclysm:ignitium_ingot |
| `cataclysm:maledictus` | undead | table | 4 cataclysm:cursium_ingot, 1 cataclysm:music_disc_maledictus, 1 immersiveengineering:shader_bag_epic, 2 lendersdelight:maledictus_heart / 4 cataclysm:cursium_ingot, 1 immersiveengineering:shader_bag_epic, 2 lendersdelight:maledictus_heart |
| `cataclysm:netherite_monstrosity` | flame | table | 1 cataclysm:infernal_forge, 21 cataclysm:lava_power_cell, 1 cataclysm:monstrous_horn, 1 immersiveengineering:shader_bag_epic, 4 lendersdelight:netherite_monstrosity_meat / 1 cataclysm:infernal_forge, 20 cataclysm:lava_power_cell, 1 cataclysm:monstrous_horn, 1 cataclysm:music_disc_netherite_monstrosity, 1 immersiveengineering:shader_bag_epic, 6 lendersdelight:netherite_monstrosity_meat |
| `cataclysm:scylla` | sea | table | 4 cataclysm:essence_of_the_storm, 10 cataclysm:lacrima, 1 immersiveengineering:shader_bag_epic, 3 lendersdelight:scylla_snake / 4 cataclysm:essence_of_the_storm, 16 cataclysm:lacrima, 1 immersiveengineering:shader_bag_epic, 6 lendersdelight:scylla_snake |
| `cataclysm:the_harbinger` | machine | table | 1 cataclysm:witherite_block / 1 cataclysm:witherite_block |
| `cataclysm:the_leviathan` | sea | table | 1 cataclysm:abyssal_egg, 1 cataclysm:tidal_claws / 1 cataclysm:abyssal_egg, 1 cataclysm:tidal_claws |
| `cataclysm:amethyst_crab` | wild | table | 4 cataclysm:amethyst_crab_meat, 5 cataclysm:amethyst_crab_shell, 4 lendersdelight:crab_legs / 8 cataclysm:amethyst_crab_meat, 5 cataclysm:amethyst_crab_shell, 3 lendersdelight:crab_legs |
| `cataclysm:aptrgangr` | undead | table and code | 2 cataclysm:black_steel_ingot, 4 cataclysm:black_steel_nugget, 1 cataclysm:strange_key, 4 minecraft:bone, 2 minecraft:rotten_flesh / 1 cataclysm:black_steel_ingot, 2 cataclysm:black_steel_nugget, 1 cataclysm:strange_key, 4 minecraft:bone, 2 minecraft:rotten_flesh |
| `cataclysm:clawdian` | sea | table | 1 cataclysm:chitin_claw, 8 cataclysm:lacrima, 2 lendersdelight:crab_legs / 1 cataclysm:chitin_claw, 6 cataclysm:lacrima, 1 lendersdelight:crab_legs |
| `cataclysm:coral_golem` | sea | table | 1 cataclysm:crystallized_coral_fragments, 2 lendersdelight:coral_golem_meat / 1 cataclysm:crystallized_coral_fragments, 2 lendersdelight:coral_golem_meat |
| `cataclysm:coralssus` | sea | table | 1 cataclysm:coral_chunk / 1 cataclysm:coral_chunk |
| `cataclysm:ender_golem` | void | table | 1 cataclysm:void_core, 5 lendersdelight:ender_golem_meat / 1 cataclysm:void_core, 3 lendersdelight:ender_golem_meat |
| `cataclysm:hippocamtus` | sea | table | 3 cataclysm:lacrima, 2 lendersdelight:hippocamtus / 3 cataclysm:lacrima, 2 lendersdelight:hippocamtus |
| `cataclysm:ignited_revenant` | flame | table | 1 cataclysm:dying_ember / 1 cataclysm:dying_ember |
| `cataclysm:kobolediator` | sand | table | 1 cataclysm:ancient_metal_ingot, 1 cataclysm:kobolediator_skull, 3 cataclysm:koboleton_bone, 1 lendersdelight:koboleton_meat / 1 cataclysm:ancient_metal_ingot, 1 cataclysm:kobolediator_skull, 4 cataclysm:koboleton_bone, 1 lendersdelight:koboleton_meat |
| `cataclysm:the_prowler` | machine | table | 5 minecraft:iron_ingot, 7 minecraft:redstone / 6 minecraft:iron_ingot, 9 minecraft:redstone |
| `cataclysm:wadjet` | sand | table | 4 cataclysm:ancient_metal_ingot / 4 cataclysm:ancient_metal_ingot |
| `create_thaumaturgy:brass_colossus` | machine | table | 26 create:brass_ingot, 8 create:precision_mechanism, 1 create_thaumaturgy:colossus_heart, 2 create_thaumaturgy:engineering_curio, 2 create_thaumaturgy:thaumic_mechanism, 1 immersiveengineering:shader_bag_epic, 8 thaumaturge:ingot_thaumium / 27 create:brass_ingot, 7 create:precision_mechanism, 1 create_thaumaturgy:colossus_heart, 2 create_thaumaturgy:engineering_curio, 3 create_thaumaturgy:thaumic_mechanism, 1 immersiveengineering:shader_bag_epic, 11 thaumaturge:ingot_thaumium |
| `ec_ad:sculksaur` | sculk | table | 5 ec_ad:sculk_toxin, 1 immersiveengineering:shader_bag_epic, 5 minecraft:echo_shard, 1 minecraft:saddle / 5 ec_ad:sculk_toxin, 1 immersiveengineering:shader_bag_epic, 1 minecraft:disc_fragment_5, 3 minecraft:echo_shard, 15 minecraft:gold_ingot |
| `irons_spellbooks:dead_king` | undead | handler of Iron's Spells, straight into the world at death | 1 immersiveengineering:shader_bag_epic, 28 irons_spellbooks:arcane_essence, 1 irons_spellbooks:bone_key / 37 irons_spellbooks:arcane_essence, 1 irons_spellbooks:bone_key |
| `irons_spellbooks:fire_boss` | flame | handler of Iron's Spells, 8 s after death, no drop event | 79 irons_spellbooks:arcane_essence, 1 irons_spellbooks:betrayer_signet, 9 irons_spellbooks:cinder_essence, 1 irons_spellbooks:decrepit_key, 1 irons_spellbooks:divine_soulshard / 63 irons_spellbooks:arcane_essence, 9 irons_spellbooks:cinder_essence, 1 irons_spellbooks:decrepit_key, 1 irons_spellbooks:decrepit_scythe, 1 irons_spellbooks:divine_soulshard |
| `irons_spellbooks:ice_spider` | frost | table | 1 farmers_spell:icy_egg, 5 irons_spellbooks:arcane_essence, 3 minecraft:string / 1 farmers_spell:icy_egg, 8 irons_spellbooks:arcane_essence, 4 minecraft:string |
| `legendary_monsters:cloud_golem` | sky | table | 1 legendary_monsters:air_rune, 1 legendary_monsters:atmospheric_boots / 1 legendary_monsters:air_rune, 1 legendary_monsters:atmospheric_boots |
| `legendary_monsters:posessed_paladin` | undead | table | 1 legendary_monsters:corrupted_soul, 1 legendary_monsters:soul_great_sword / 1 legendary_monsters:corrupted_soul, 1 legendary_monsters:soul_great_sword |
| `legendary_monsters:the_obliterator` | machine | table | 4 legendary_monsters:portal_shard / 4 legendary_monsters:portal_shard |
| `legendary_monsters:ancient_guardian` | sea | table | 1 legendary_monsters:anchor_handle / 1 legendary_monsters:anchor_handle |
| `legendary_monsters:annihilation_pursuer` | void | table | 6 legendary_monsters:enderitium_gem, 1 legendary_monsters:eye_crystal / 7 legendary_monsters:enderitium_gem, 1 legendary_monsters:eye_crystal |
| `legendary_monsters:beheaded_knight` | undead | table | 1 legendary_monsters:metal_debris, 1 legendary_monsters:somber_key_blade / 1 legendary_monsters:metal_debris, 1 legendary_monsters:somber_key_blade |
| `legendary_monsters:dune_sentinel` | sand | table | 1 legendary_monsters:crystal_of_sandstorm / 1 legendary_monsters:crystal_of_sandstorm |
| `legendary_monsters:endersent` | void | table | 1 legendary_monsters:chorus_crystal / 1 legendary_monsters:chorus_crystal |
| `legendary_monsters:frostbitten_golem` | frost | table | 1 legendary_monsters:frozen_rune, 1 legendary_monsters:primal_ice_shard / 1 legendary_monsters:frozen_rune |
| `legendary_monsters:lava_eater` | flame | table | 3 legendary_monsters:lava_eaters_skin / 3 legendary_monsters:lava_eaters_skin |
| `legendary_monsters:overgrown_colossus` | wild | table | 1 legendary_monsters:nature_crystal / 1 legendary_monsters:nature_crystal |
| `legendary_monsters:resurrected_knight` | undead | table | 1 legendary_monsters:metal_debris, 1 legendary_monsters:somber_key_ring / 1 legendary_monsters:metal_debris, 1 legendary_monsters:somber_key_ring |
| `legendary_monsters:shulker_mimic` | void | table | 1 legendary_monsters:large_shulker_shell, 8 minecraft:shulker_shell / 1 legendary_monsters:large_shulker_shell, 5 minecraft:shulker_shell |
| `legendary_monsters:skeletosaurus` | sand | table | 2 legendary_monsters:dinosaur_bone / 2 legendary_monsters:dinosaur_bone |
| `legendary_monsters:warped_fungussus` | wild | table | 1 legendary_monsters:warped_mushroom_cap_part / 1 legendary_monsters:warped_mushroom_cap_part |
| `legendary_monsters:withered_abomination` | undead | table | 2 legendary_monsters:withered_bone, 1 legendary_monsters:withered_horn / 2 legendary_monsters:withered_bone |
| `occultism:afrit_wild` | flame | table | 1 occultism:afrit_essence / 1 occultism:afrit_essence |
| `occultism:marid_unbound` | sea | table | 1 occultism:marid_essence / 1 occultism:marid_essence |
| `throwback:frightener` | eldritch | the same | 4 minecraft:enchanted_book, 1 minecraft:enchanted_golden_apple, 12 minecraft:experience_bottle, 1 throwback:djinns_belt, 1 throwback:eviscerator / 3 minecraft:enchanted_book, 1 minecraft:enchanted_golden_apple, 9 minecraft:experience_bottle, 1 throwback:djinns_belt, 1 throwback:eviscerator |
| `throwback:hellmuncher_head` | flame | the same, straight into inventories | 1 minecraft:enchanted_golden_apple, 12 minecraft:experience_bottle, 17 throwback:blood_of_the_devourer, 1 throwback:monster_heart, 1 throwback:spinebreaker / 1 minecraft:enchanted_golden_apple, 8 minecraft:experience_bottle, 28 throwback:blood_of_the_devourer, 1 throwback:monster_heart, 1 throwback:serpents_fang |
| `throwback:redstone_golem` | machine | its own code, a treasure bag for everybody within 128 blocks; replaced by `loot` | 1 minecraft:blast_furnace, 4 minecraft:emerald, 1 minecraft:enchanted_golden_apple, 5 minecraft:redstone, 1 throwback:cement_shoes, 1 throwback:hewer, 25 throwback:redstone_geode / 1 minecraft:blast_furnace, 12 minecraft:emerald, 1 minecraft:enchanted_golden_apple, 2 minecraft:redstone, 1 throwback:cement_shoes, 1 throwback:phage, 24 throwback:redstone_geode |
| `thaumaturge:cultist_leader` | eldritch | table | 1 thaumaturge:loot_bag_common, 1 thaumaturge:loot_bag_rare / 1 thaumaturge:crimson_praetor_chest, 1 thaumaturge:crimson_praetor_legs, 1 thaumaturge:loot_bag_common, 1 thaumaturge:loot_bag_rare |
| `thaumaturge:cultist_portal_greater` | eldritch | table | 1 thaumaturge:primordial_pearl / 1 thaumaturge:primordial_pearl |
| `thaumaturge:eldritch_golem` | eldritch | table | 1 thaumaturge:loot_bag_common, 1 thaumaturge:loot_bag_rare, 1 thaumaturge:primordial_pearl / 1 thaumaturge:loot_bag_common, 1 thaumaturge:loot_bag_rare, 1 thaumaturge:primordial_pearl |
| `thaumaturge:eldritch_hierophant` | eldritch | nothing: its table is empty, the reward comes from the Reliquary | nothing / nothing |
| `thaumaturge:eldritch_warden` | eldritch | table | 1 thaumaturge:loot_bag_rare, 1 thaumaturge:loot_bag_uncommon, 1 thaumaturge:primordial_pearl / 1 thaumaturge:loot_bag_common, 1 thaumaturge:loot_bag_rare, 1 thaumaturge:primordial_pearl |
| `thaumaturge:taintacle_giant` | eldritch | table | 1 thaumaturge:loot_bag_common, 1 thaumaturge:primordial_pearl / 1 thaumaturge:loot_bag_common, 1 thaumaturge:primordial_pearl |
| `undead_revamp2:clogger` | undead | nothing itself: it leaves a corpse | 24 minecraft:bone, 60 minecraft:leather, 24 minecraft:rotten_flesh, 13 minecraft:slime_ball, 1 undead_revamp2:cloggerupgrade, 36 undead_revamp2:cloogerribs / 15 minecraft:bone, 1 minecraft:gold_block, 50 minecraft:leather, 30 minecraft:rotten_flesh, 14 minecraft:slime_ball, 45 undead_revamp2:cloogerribs |
| `undead_revamp2:deadclogger` | undead | table, when the corpse is broken up | 24 minecraft:bone, 60 minecraft:leather, 24 minecraft:rotten_flesh, 13 minecraft:slime_ball, 1 undead_revamp2:cloggerupgrade, 36 undead_revamp2:cloogerribs / 15 minecraft:bone, 1 minecraft:gold_block, 50 minecraft:leather, 30 minecraft:rotten_flesh, 14 minecraft:slime_ball, 45 undead_revamp2:cloogerribs |
| `undead_revamp2:thedungeon` | undead | table | 3 minecraft:bone, 1 minecraft:quartz, 1 undead_revamp2:nullifymask_helmet / 3 minecraft:bone, 1 minecraft:quartz, 1 undead_revamp2:witherchargemask_helmet |
| `upfall:fold_warden` | void | table | 1 upfall:fold_anchor, 1 upfall:fold_heart, 1 upfall:fold_shard / 1 upfall:fold_anchor, 1 upfall:fold_heart, 2 upfall:fold_shard |
| `worldtiers:cinder_herald` | by its mob | table, added in the drop event | 2 irons_spellbooks:cinder_essence, 1 kaleidoscope_nether:blaze_heart, 1 thaumaturge:loot_bag_common / 2 irons_spellbooks:cinder_essence, 1 kaleidoscope_nether:blaze_heart, 1 thaumaturge:loot_bag_common |
| `worldtiers:gale_tyrant` | by its mob | table, added in the drop event | 1 minecraft:feather, 1 thaumaturge:loot_bag_common, 5 upfall:duskwing_plume / 2 minecraft:feather, 1 thaumaturge:loot_bag_uncommon, 6 upfall:duskwing_plume |
| `worldtiers:hexbound_cantor` | by its mob | table, added in the drop event | 2 irons_spellbooks:arcane_essence, 1 irons_spellbooks:blank_rune, 1 irons_spellbooks:scroll, 1 irons_spellbooks:tarnished_helmet, 1 thaumaturge:loot_bag_common / 1 irons_spellbooks:arcane_essence, 1 irons_spellbooks:blank_rune, 1 irons_spellbooks:scroll, 1 thaumaturge:loot_bag_uncommon |
| `worldtiers:hollow_marshal` | by its mob | table, added in the drop event | 2 cataclysm:black_steel_ingot, 1 kaleidoscope_nether:wither_rib, 1 minecraft:bone, 1 thaumaturge:loot_bag_common / 2 cataclysm:black_steel_ingot, 1 kaleidoscope_nether:wither_rib, 1 thaumaturge:loot_bag_common |
| `worldtiers:packleader` | by its mob | table, added in the drop event | 1 minecraft:rotten_flesh, 4 minecraft:string, 1 thaumaturge:loot_bag_uncommon, 2 undead_revamp2:bostroxingot, 1 undead_revamp2:huntereye / 1 minecraft:rotten_flesh, 3 minecraft:string, 1 thaumaturge:loot_bag_uncommon, 3 undead_revamp2:bostroxingot, 1 undead_revamp2:huntereye |
| `worldtiers:rift_stalker` | by its mob | table, added in the drop event | 2 legendary_monsters:enderitium_gem, 7 legendary_monsters:infected_chorus_fruit, 1 thaumaturge:loot_bag_common / 2 legendary_monsters:enderitium_gem, 6 legendary_monsters:infected_chorus_fruit, 1 thaumaturge:loot_bag_common |
| `worldtiers:slagback` | by its mob | table, added in the drop event | 7 minecraft:cobblestone, 4 minecraft:rotten_flesh, 1 thaumaturge:loot_bag_uncommon, 3 undead_revamp2:heavytooth, 1 undead_revamp2:heavyupgrade / 4 minecraft:cobblestone, 3 minecraft:rotten_flesh, 1 thaumaturge:loot_bag_common, 1 undead_revamp2:heavytooth, 1 undead_revamp2:heavyupgrade, 3 undead_revamp2:rawbostrox |
| `worldtiers:tide_reaver` | by its mob | table, added in the drop event | 2 cataclysm:lacrima, 4 lendersdelight:raw_brute_deepling_meat, 1 thaumaturge:loot_bag_uncommon / 2 cataclysm:lacrima, 3 lendersdelight:raw_brute_deepling_meat, 1 thaumaturge:loot_bag_common |
| `worldtiers:unblinking_guardian` | by its mob | table, added in the drop event | 1 thaumaturge:eldritch_eye, 1 thaumaturge:loot_bag_uncommon / 1 thaumaturge:eldritch_eye, 1 thaumaturge:loot_bag_uncommon |

The numbers are from real kills by two players, in the whole pack where it says shader bag or Lender's Delight, else in small games.

## Not a boss for the bags
Lechery, Immortal, Cindaria, Ignited Berserker and Citadel Keeper are called mini-bosses in `combat/mobs.tsv`, but have 30 to 65 health or come in groups as guards. They drop as before. To change it, add a line to `data.py`.

## What meets boss loot elsewhere
| Who | Today | With bags |
|---|---|---|
| `worldtiers` deeds | count the death, not the drop | unchanged; lava and machines now count for who fought |
| `worldtiers` elites | their loot comes in the drop event, only for the killer | each fighter gets it |
| Quests | "kill" tasks count for the killer and their team; "item" tasks look into the inventory | item tasks are done when the bag is opened. A kill still counts only for the killer's team |
| Curios, backpacks, graves | keep what a dead player wore | bags in the main inventory do not go into the grave but wait. One inside a backpack stays there; `/bossbags recall` brings it |
| Thaumaturge champions, Occultism, looting, luck | change the drop event or the table | work for each share, with that player's weapon and luck |
| Hoppers, chutes, funnels | take items from the ground | may take a bag, but nobody else can open it; after `/bossbags recall` that item is void |
| Dimensional battlefield (Occultism) and other machines that only roll a loot table | no boss dies | unchanged |

## Tests
`LootBags` in `nexustest`: `--part rules` (38 checks on ownership, hazards, copies, death, logging off, restart), `--part bosses` (every boss in the table), or the start of ids, several with commas: `--part cataclysm,upfall`. Each boss leaves a picture `loot_boss_*.png`. Small game:
`bash agent.sh small loot-x LootBags 2 --only nexustest,nexus,curios,questitems,ftbquests,cataclysm --jar convergence-src/bossbags/bossbags.jar --part cataclysm --timeout 1100`

## Known limits
- Only damage to the boss itself counts. Who only breaks the Fold Warden's satellites, heals or holds the boss's attention gets no bag.
- For the Dead King and Tyros other mods' additions to the drops (Immersive Engineering's shader bag) go to the killer only.
- Damage that a mod does without the game's damage event (setting the health directly) is not seen. If nobody else hurt the boss, it drops its loot as before.
- If the server crashes, bags and players go back to the last save together, but the piece of land with the boss may be older or newer than that by minutes, as with every item in the game.
- A block broken by the boss's own dying is left alone, but an item that some code throws within 8 blocks from inside the boss's own dying counts as its loot.
