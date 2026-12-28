# Renewables audit

Owner: Recipe Engineer. How the pack gave its materials **before the rework** ("today" below means that). What has changed since is in `RECIPE-EXPORT.md`. Decisions are in `RENEWABLES-MATRIX.md`, Ultimate Factory in `ULTIMATE-FACTORY.md`.

**How it was read:** all data files of the installed jars and of our own generator (50,311 files, 18,233 recipes, 15,935 of them active under their conditions), loot tables, configs, and class files where a rule lives in code. Nothing was seen in game.
**Not checked:** villager trade lists (they are code), which mobs Ars' drygmies refuse, how fast coral spreads, drops that mods make in code.

Of 112 materials looked at, **59 are renewable, 40 only through a narrow door, 13 finite.**

## 1. The doors that already exist

### Create and Ultimate Factory
- **Endless base:** cobblestone (lava and water), limestone (lava and honey), scoria (lava and chocolate, or smelted soul sand), basalt (lava on soul soil by blue ice). Lava drips from dripstone, and a hose pulley in 10,000 blocks of it never runs dry.
- **From there:** cobblestone to gravel to sand by crushing; sand to clay by washing; sand to soul sand, brick to nether brick, cobblestone to blackstone by haunting. This feeds 34 active Ultimate Factory recipes.
- **Metals that multiply:** iron (crimsite), copper (veridium), zinc (asurine), gold (ochrum), and lead through `oreganized:crushing/glance`. Not wolfram, silver, nickel, aluminium, uranium, mithril.
- **Dragons Plus fans:** *ending* (dragon breath or a dragon head) gives end stone from cobblestone, chorus from apples, membranes from leather. *Freezing* gives breeze rods from blaze rods and blue ice. The ending fan is the pack's natural gate for End goods.

### Occultism (Age IV on)
Miners run for ever as long as their spirits are replaced. Weights from `occultism:miner/*`:

| Miner | Total weight | What matters |
|---|---|---|
| Basic | 45,030 | stone, granite, diorite, andesite, deepslate; `end_stone` 30, about 1 in 1,500 |
| Ores (djinni) | 9,194 with installed mods | lead 500, aluminium 422, silver 381, glowstone 234, nickel 232, diamond 218, wolfram 192, cinnabar 190, zinc 186, amber 184, emerald 156, uranium 140, crying obsidian 50 |
| Deeps (afrit) | 4,258 | deepslate ores, diamond 218, silver 381 |
| Master (marid) | 201 | ancient debris 100, iesnium 100 |
| Eldritch | 2,161 | blocks of raw metals |

Mithril and ruby ore were taken out by us (`88_occultism.py`: "worth a trip of your own"). The eldritch miner still lists ruby blocks (90); that is a way around it, noted and left alone. Possessed mobs repeat echo shards, shulker shells, ghast tears, nautilus shells, hearts of the sea, sponges, netherite scrap, heavy cores and totems. The crystallizer makes crying obsidian and budding amethyst.

### Thaumaturge, Ars, Iron's Spells
- **Crucible:** glowstone, gunpowder, slime, nuggets, arcane essence, source gems, thaumium, paid in essentia.
- **Ars:** source gems from lapis or amethyst; budding amethyst; drygmies give mob drops without killing; an Alakarkinos sifts sand and gravel for archaeology loot. Wilden give horns and wings.
- **Iron's:** arcane essence from lapis and amethyst, cinder essence from netherite scrap, dragonskin on an assembly line. **Mithril has no renewable source at all.**

### Immersive Engineering
31 excavator veins, 38,400 pieces each (config), then empty. Large, but finite. Our own: deep mithril (weight 5), wolfram lode, wolframite, crystal seam, fossil amber, cincinnasite, thallasium.

### Mobs, trades, growth
Ordinary farms cover bones, string, gunpowder, slime, pearls, blaze rods, tears, membranes, ink, leather, wither skulls and totems. The trading floor lets machines trade emeralds. Amethyst and citrine grow on budding blocks. Fishing nets bring nautilus shells.

## 2. Renewable today (59)

- `minecraft:diamond` (Vanilla): Djinni ore miner (weight 218 of 9,194), eldritch miner blocks, gambler trades. Create: `create:crushing/deepslate_diamond_ore`, `create:crushing/diamond_horse_armor`, `create:crushing/diamond_ore`, `create_ultimate_factory:compacting_coalblock` and 3 more
- `minecraft:emerald` (Vanilla): Raids, villager trades, ore miner (156), possessed ritual input. Create: `create:crushing/emerald_ore`, `create:crushing/deepslate_emerald_ore`, `convergence:crushing/chert_emerald_ore`
- `minecraft:lapis_lazuli` (Vanilla): Cleric gift, ore miner, excavator. Create: `create:crushing/lapis_ore`, `create:crushing/deepslate_lapis_ore`, `create_ultimate_factory:crushing_limestone`, `convergence:crushing/chert_lapis_ore`
- `minecraft:redstone` (Vanilla): Witches, cleric, washing crushed iron. Create: `create:splashing/crushed_raw_iron`, `create:filling/redstone`, `create:crushing/redstone_ore`, `create:crushing/deepslate_redstone_ore` and 3 more
- `minecraft:coal` (Vanilla): Ore miner, wither skeletons. Create: `create:crushing/deepslate_coal_ore`, `create:crushing/coal_ore`, `create_ultimate_factory:haunting_charcoal`, `convergence:crushing/chert_coal_ore` and 2 more
- `minecraft:iron_ingot` (Vanilla): Iron golems, ore miner, excavator. Create: `create:sequenced_assembly/precision_mechanism`, `create:crushing/iron_horse_armor`, `create_wt:filling/ingots/iron`
- `minecraft:copper_ingot` (Vanilla): Drowned, ore miner, excavator. Create: `create_wt:filling/ingots/copper`
- `minecraft:gold_ingot` (Vanilla): Piglins, ore miner, excavator. Create: `create:crushing/golden_horse_armor`, `create_wt:filling/ingots/gold`
- `create:zinc_ingot` (Create): Ore miner (186), excavator. Create: `create_wt:filling/ingots/zinc`
- `minecraft:amethyst_shard` (Vanilla): Budding amethyst by Ars conversion or an Occultism ritual, geodes. Create: `create:crushing/amethyst_cluster`, `create_ultimate_factory:crushing_cryingobsidian`, `irons_spellbooks:sequenced_assembly/hither_thither_wand`, `convergence:crushing/amethyst_block_source` and 1 more
- `minecraft:budding_amethyst` (Vanilla): Ars budding conversion, Occultism ritual and crystallizer
- `minecraft:nautilus_shell` (Vanilla): Fishing, deeplings, possessed elder guardian. Create: `create_ultimate_factory:crushing_redsandstone`
- `minecraft:totem_of_undying` (Vanilla): Evokers in raids, possessed evoker
- `minecraft:slime_ball` (Vanilla): Slimes, dough with lime dye, `splashing_magma_cream`. Create: `create_ultimate_factory:splashing_magma_cream`, `convergence:milling/snail_shell`, `convergence:splashing/acidsack`, `convergence:splashing/suckermemebrane`
- `minecraft:gunpowder` (Vanilla): Creepers, washing crushed zinc, crucible. Create: `create:splashing/crushed_raw_zinc`, `create:filling/gunpowder`, `create_ultimate_factory:mixing_gunpowder`
- `minecraft:blue_ice` (Vanilla): `create_dragons_plus:freezing/blue_ice_from_packed_ice`. Create: `create_dragons_plus:freezing/blue_ice_from_packed_ice`, `create_ultimate_factory:splashing_packed_ice`
- `minecraft:terracotta` (Vanilla): none. Create: `create_ultimate_factory:splashing_terracotta`, `convergence:qol/splashing/terracotta`
- `minecraft:glowstone_dust` (Nether): Witches, eldritch miner, ore miner (234), crucible. Create: `create:filling/glowstone`, `create:crushing/prismarine_crystals`, `create:crushing/glowstone`, `create_ultimate_factory:crushing_soulsand`
- `minecraft:quartz` (Nether): Piglin barter, ore miner (560), excavator. Create: `create:splashing/crushed_raw_gold`, `create:splashing/soul_sand`, `create:crushing/nether_quartz_ore`, `create:crushing/prismarine_crystals` and 9 more
- `minecraft:blaze_powder` (Nether): Blazes, cinderpearl, possessed blaze. Create: `create:crushing/blaze_rod`, `create_thaumaturgy:milling/cinderpearl`, `create_ultimate_factory:crushing_scoria`
- `minecraft:netherite_scrap` (Nether): Possessed hoglin (3), possessed blaze, arc furnace doubles debris, pyrium blasting. Create: `create_ultimate_factory:crushing_netherite`, `irons_spellbooks:sequenced_assembly/blaze_spell_book`
- `minecraft:netherite_upgrade_smithing_template` (Nether): Bastion, copying with 7 diamonds, star dust, possessed hoglin
- `minecraft:wither_skeleton_skull` (Nether): Wither skeletons, skull (betternether), wild hunt ritual, hive chests. Create: `create_ultimate_factory:crushing_blackstone`
- `minecraft:wither_rose` (Nether): The Wither, wild hunt skeleton (0.3). Create: `create_ultimate_factory:haunting_witherrose`
- `minecraft:ghast_tear` (Nether): Ghasts, possessed ghast
- `minecraft:breeze_rod` (Nether): Breezes, `create_dragons_plus:freezing/breeze_rod_from_blaze_rod`. Create: `create_dragons_plus:freezing/breeze_rod_from_blaze_rod`
- `minecraft:ender_pearl` (End): Endermen, piglin barter, washing hunter eyes, crystallizer, possessed enderman. Create: `create_ultimate_factory:compat/aeronautics_crushing_endstone`, `irons_spellbooks:sequenced_assembly/hither_thither_wand`, `convergence:splashing/huntereye`
- `minecraft:chorus_fruit` (End): Chorus farming, `create_dragons_plus:ending/chorus_fruit_from_apple`. Create: `create_dragons_plus:ending/chorus_fruit_from_apple`, `create_ultimate_factory:haunting_apple`, `convergence:splashing/infected_chorus_fruit`
- `minecraft:shulker_shell` (End): Shulkers duplicate, weak and normal possessed shulker. Create: `convergence:cutting/large_shulker_shell`
- `minecraft:phantom_membrane` (End): Phantoms, possessed phantom, leather in the ending fan. Create: `create_dragons_plus:ending/phantom_membrane_from_leathers`, `irons_spellbooks:sequenced_assembly/dragonskin`
- `betterend:terminite_ingot` (End): Alloy smelter. Create: `convergence:mixing/terminite_from_iron`, `convergence:mixing/terminite_from_thallasium`
- `betterend:aeternium_ingot` (End): Alloy smelter. Create: `convergence:mixing/aeternium`
- `immersiveengineering:ingot_lead` (Metals): Djinni miner (500), excavator
- `immersiveengineering:ingot_steel` (Metals): Blast furnace, arc furnace. Create: `create_wt:filling/ingots/steel_immersiveengineering`
- `createaddition:electrum_ingot` (Metals): IE alloying, tuff and ochrum crushing (0.1 and 0.2 nugget). Create: `createaddition:mixing/electrum`, `convergence:mixing/electrum_from_mithril`
- `create:brass_ingot` (Metals): Alloying. Create: `create:mixing/brass_ingot`, `create_wt:filling/ingots/brass`
- `alloyed:bronze_ingot` (Metals): Alloying. Create: `alloyed:mixing/bronze_ingot`, `alloyed:mixing/bronze_ingot_x3`
- `thaumaturge:ingot_thaumium` (Metals): Crucible
- `undead_revamp2:bostroxingot` (Metals): Drops of theheavy, slaveman and thewolf, ore. Create: `convergence:crushing/raw_bostrox`
- `advancednetherite:netherite_iron_ingot` (Metals): Alloying. Create: `convergence:mixing/netherite_iron_ingot`
- `create:sturdy_sheet` (Create): Dragonskin leftovers. Create: `create:sequenced_assembly/sturdy_sheet`, `irons_spellbooks:sequenced_assembly/dragonskin`, `protection_pixel:heatoverlockmechanismloot`
- `irons_spellbooks:arcane_essence` (Magic): Mage mobs, crucible, imbuing salis mundus. Create: `create_wizardry:splashing/crushed_mithril`, `irons_spellbooks:mixing/arcane_essence`, `irons_spellbooks:filling/arcane_essence`, `irons_spellbooks:sequenced_assembly/blank_rune`
- `irons_spellbooks:cinder_essence` (Magic): Citadel, fire boss. Create: `irons_spellbooks:mixing/cinder_essence`, `irons_spellbooks:mixing/cinder_essence_mana_recipe`
- `ars_nouveau:source_gem` (Magic): Imbuing amethyst or lapis. Create: `convergence:crushing/amethyst_block_source`, `convergence:crushing/wilden_horn`
- `thaumaturge:salis_mundus` (Magic): Made in code from redstone and crystals
- `thaumaturge:quicksilver` (Magic): Shimmerleaf milling, cinnabar, djinni miner (190). Create: `create_thaumaturgy:milling/shimmerleaf`, `convergence:mixing/quicksilver`
- `subterrous:citrine_shard` (Magic): Clusters on budding citrine (`BuddingCitrineBlock` has a grow chance)
- `irons_spellbooks:energized_core` (Create): Crafting. Create: `irons_spellbooks:filling/energized_core`
- `irons_spellbooks:dragonskin` (Magic): Dragon. Create: `irons_spellbooks:sequenced_assembly/dragonskin`
- `minecraft:nether_star` (Boss): The Wither, battlefield, loot bags and Thaumaturge bosses
- `cataclysm:black_steel_ingot` (Boss): Draugr in the frosted prison
- `cataclysm:ancient_metal_ingot` (Boss): Koboletons, crushing koboleton bone (0.25 nugget)
- `immersiveengineering:dust_sulfur` (Create): IE crusher on blaze powder, nine excavator veins. Create: `create:crushing/magma_block`
- `create:rose_quartz` (Create): Crafting
- `minecraft:obsidian` (Vanilla): Ore miner, piglin barter, lava and water. Create: `create:crushing/obsidian`, `irons_spellbooks:sequenced_assembly/dragonskin`
- `minecraft:prismarine_shard` (Vanilla): Guardians, wild horde drowned. Create: `create:haunting/lapis_recycling`, `convergence:crushing/chitin_claw`, `convergence:crushing/crystallized_coral_fragments`
- `irons_spellbooks:frozen_bone` (Magic): Strays, chests. Create: `irons_spellbooks:filling/frozen_bone`, `convergence:freezing/frozen_bone`
- `irons_spellbooks:permafrost_shard` (Magic): One chest. Create: `irons_spellbooks:sequenced_assembly/permafrost_shard`
- `ars_nouveau:wilden_horn` (Magic): Wilden hunters

## 3. Only through a narrow door (40)

One boss, one ritual, a spirit of Age IV, or a part that is itself narrow.

- `minecraft:echo_shard` (Vanilla): Possessed warden (6 to 9), Archie's talon trade. Create: `irons_spellbooks:sequenced_assembly/ruined_book`, `irons_spellbooks:sequenced_assembly/eldritch_manuscript`
- `minecraft:heart_of_the_sea` (Vanilla): Possessed elder guardian, dead coral archaeology, buried treasure. Create: `create_ultimate_factory:crushing_coral`
- `minecraft:sponge` (Vanilla): Possessed elder guardian, ocean monuments
- `minecraft:trident` (Vanilla): Drowned, trial chambers, wild horde drowned
- `minecraft:heavy_core` (Vanilla): Possessed strong breeze, ominous vaults
- `minecraft:enchanted_golden_apple` (Vanilla): `kaleidoscope_nether:star_dust/golden_apple` (star dust from a nether star)
- `minecraft:sculk_catalyst` (Vanilla): Possessed warden
- `minecraft:ancient_debris` (Nether): Master miner (100 of 201), eldritch miner, excavator vein
- `minecraft:end_stone` (End): Basic miner (weight 30), Dragons Plus "ending" fan from cobblestone. Create: `create_dragons_plus:ending/end_stone_from_cobblestone`, `aeronautics:crushing/end_stone_powder`, `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder`, `convergence:crushing/ender_ore` and 2 more
- `aeronautics:end_stone_powder` (End): none. Create: `aeronautics:crushing/end_stone_powder`, `create_ultimate_factory:compat/aeronautics_crushing_endstone`, `convergence:crushing/enderstone`
- `minecraft:dragon_breath` (End): Dragon, battlefield loot, mob jar. Create: `create_dragons_plus:filling/dragon_breath`
- `subterrous:wolfram_nugget` (Metals): Djinni miner (192 of 9,194), excavator vein. Create: `convergence:crushing/raw_wolfram`
- `thaumaturge:amber` (Magic): Djinni miner (184 of 9,194), fossil amber vein, three ores. Create: `create_thaumaturgy:crushing/deepslate_ore_amber`, `create_thaumaturgy:crushing/ore_amber`
- `immersiveengineering:nugget_silver` (Metals): Djinni miner (381), excavator (galena, 38,400 a vein). Create: `create:splashing/immersiveengineering/crushed_raw_silver`
- `immersiveengineering:ingot_nickel` (Metals): Djinni miner (232), excavator (pentlandite)
- `immersiveengineering:ingot_aluminum` (Metals): Djinni miner (422), excavator (laterite)
- `immersiveengineering:ingot_uranium` (Metals): Djinni miner (140), excavator (uraninite)
- `immersiveengineering:ingot_constantan` (Metals): Alloying. Create: `createaddition:compat/immersiveengineering/constantan`
- `occultism:iesnium_ingot` (Metals): Master miner (100 of 201), eldritch miner, ritual ore
- `thaumaturge:ingot_void` (Metals): Crucible from void seeds
- `legendary_monsters:enderitium_ingot` (Metals): End ore, legendary mobs
- `aeronautics:levitite` (Create): Sky shard, legendary station chest. Create: `convergence:compacting/levitite`, `convergence:mixing/levitite_from_sky_shard`
- `create:precision_mechanism` (Create): Sequenced assembly only. Create: `create:sequenced_assembly/precision_mechanism`, `protection_pixel:heatoverlockmechanismloot`
- `thaumaturge:primordial_pearl` (Boss): Thaumaturge bosses, labyrinth
- `cataclysm:ignitium_ingot` (Boss): Ignis only
- `cataclysm:cursium_ingot` (Boss): Maledictus only
- `cataclysm:witherite_ingot` (Boss): No loot table names it; its drop is made in code (not checked)
- `cataclysm:void_core` (Boss): Ender Golem only
- `cataclysm:essence_of_the_storm` (Boss): Scylla only
- `cataclysm:lacrima` (Boss): Mobs of the sunken Acropolis and Scylla
- `irons_spellbooks:divine_soulshard` (Boss): Fire boss of Iron's Spells only
- `ars_nouveau:wilden_tribute` (Boss): Wilden chimera
- `legendary_monsters:anchor_handle` (Boss): Ancient Guardian only
- `legendary_monsters:portal_shard` (Boss): The Obliterator only
- `legendary_monsters:soul_great_sword` (Boss): Possessed Paladin only
- `cataclysm:abyssal_egg` (Boss): Leviathan and its young
- `cataclysm:amethyst_crab_shell` (Boss): Amethyst Crab, one chest
- `cataclysm:infernal_forge` (Boss): Netherite Monstrosity only
- `cataclysm:gauntlet_of_guard` (Boss): Ender Guardian only
- `irons_spellbooks:decrepit_scythe` (Boss): Fire boss of Iron's Spells only

## 4. Finite (13)

- `betternether:cincinnasite_ingot` (Nether): Excavator vein (Nether)
- `betternether:nether_ruby` (Nether): Excavator (cincinnasite vein, 0.1), eldritch miner. Create: `convergence:crushing/nether_ruby_ore`
- `minecraft:elytra` (End): End ship chests, End village chest
- `minecraft:dragon_egg` (End): `liquid_dragon_egg` chain of the pack
- `betterend:thallasium_ingot` (End): Excavator vein (End, 38,400 ore)
- `betterend:ender_shard` (End): End ore, chests. Create: `convergence:crushing/ender_ore`
- `betterend:crystal_shards` (End): Aurora crystals, lake crystals
- `irons_spellbooks:mithril_scrap` (Metals): Excavator vein (deep mithril), citadel vault. Miners were left out on purpose (`88_occultism.py`)
- `irons_spellbooks:pyrium_ingot` (Metals): Citadel vault only
- `upfall:nimbusite_ingot` (Metals): Ore in the Upfall
- `upfall:levitite_shard` (Metals): Upfall. Create: `convergence:crushing/upfall_levitite_ore`
- `upfall:kairite_dust` (Metals): Upfall ore. Create: `convergence:crushing/upfall_kairite_ore`
- `upfall:levitite_ingot` (Metals): Four chests. Create: `convergence:mixing/sky_levitite`

## 5. Gaps worth closing

1. **Mithril:** the gate of Age IV, used by 35 recipes, nothing renews it.
2. **Wolfram:** 5 nuggets in every precision mechanism; endless only through an Age IV spirit.
3. **Amber:** 2 per levitite block, 2% of the ore miner.
4. **Silver:** lenses, lamps and electrum, with no Create route.

## 6. Problems found on the way

- **A growing circle exists today:** 1 amethyst, imbued to a source gem and then a fire essence, makes 8 magma blocks, washed to 8 obsidian, crystallized to 8 crying obsidian, crushed to 3 amethyst (`create_ultimate_factory:crushing_cryingobsidian`). It costs only source.
- **End stone grows** 1.5 for 1 (`aeronautics:crushing/end_stone_powder` with `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder`).
- **Two recipes show in JEI but never run:** end stone crushing and terracotta washing of Ultimate Factory.
- **`create_ultimate_factory:crushing_soulsand` has no time,** so a stack is crushed at once.
- **`irons_spellbooks:ancient_debris_from_pyrium`** turns one pyrium ingot into 5 ancient debris. Pyrium lies only in the citadel vault, so it is finite; it is one more reason never to renew pyrium.
