# Combinations

Made by `convergence-src/tools/combine_table.py` from `convergence-src/combine/res/combine_fusions.json`. Do not edit it: change the file and run the script. It stops when a unique item is not covered.

The mod `combine` joins the pack's unique weapons and accessories into stronger ones, step by step. Everything is made in Create's **Mechanical Crafters**, so the recipe viewer shows it. The parts are used up. Decisions: `decisions/combine.md`.

## Rules
- A combined weapon keeps the enchantments of all its parts (the highest level of each, if they fit together), the best spell upgrade, the spells of the part that holds most, and a name.
- A combined accessory goes on doing what its parts did, and does one thing more. It cannot be worn with its own parts, whichever is put on first.
- First step weapons wear out and can be repaired. From the second step on they do not wear out.
- Waves, blades and abilities only hurt enemies, whatever hunts you and what you struck last. They follow the server's PvP rule and teams, and no ability changes a block.
- `config/combine-server.toml` has factors for damage, effects, waiting times and life steal, and switches for abilities, PvP and teleports.

## Weapons

| Step | Age | Weapon | Kind | Damage | Per second | By itself | Ability or trigger |
|--:|---|---|---|---|--:|---|---|
| 1 | II | **Gravewarden** | sword | 11 at 1.2 a second, reach +0.75 | 13 | Every third hit sends two ghostly javelins after your foes. | Oath of the Dead: six blades circle you for 5 seconds and take 30% off every hit. Waits 16 s. |
| 1 | II | **Marrowmaw** | axe | 9 at 1.5 a second, reach +0 | 14 | Five hits tear open a wound. The slain burst into bone shards. | Grind: the teeth run for 2 seconds and chew through all in front of you. Waits 10 s. |
| 1 | III | **Fusillade** | gun | 5 a shot, 4.0 shots a second | 20 | Fires without ammunition. Every eighth shot is a scatter blast. | Hold to fire. After 22 shots without a pause it must cool. |
| 1 | IV | **Cinderjaw** | sword | 11 at 1.6 a second, reach +0.25 | 18 | Sets foes alight; the fourth ember explodes. Every third swing throws a wave of fire. | Fissure: the ground splits and burns ten blocks ahead. Waits 9 s. |
| 1 | IV | **Rimefang** | sword | 15 at 1.15 a second, reach +0.5 | 17 | Each hit chills. The fourth freezes the target and shatters the ice over all around it. | Black Ice: spikes of frost break out of the ground around you. Waits 12 s. |
| 1 | IV | **Bloodrite** | sword | 9 at 2.2 a second, reach +0 | 20 | Heals you for a part of the damage and collects blood, up to 12 drops. | Rite: every drop becomes a lance that hunts your foes and heals you. Waits 6 s. |
| 1 | IV | **Spellrender** | sword | 9 at 2.1 a second, reach +0.25 | 19 | Every third hit arcs to three more foes and strips a good effect off the target. | Lunge: dash eight blocks and cut everything on the way. Waits 6 s. |
| 1 | IV | **Galepiercer** | spear | 11 at 1.5 a second, reach +1.5 | 16 | Every third hit jumps on as lightning. | Dust Devil: a whirlwind drags foes together, then bursts. Waits 14 s. |
| 1 | IV | **Worldroot** | hammer | 15 at 1 a second, reach +0.25 | 15 | Every third hit makes roots burst up and hold foes. Kills heal you. | Uproot: leap and come down with a shock wave. Waits 10 s. |
| 1 | IV | **Echostring** | bow | 9 an arrow, 2 echoes of 3.5, ray 10 | 18 a full shot | A full draw looses two echoes that find their own target. | Every fourth full shot is a sonic boom through all in its way. |
| 1 | V | **Riftreaper** | scythe | 12 at 1.5 a second, reach +0.75 | 18 | Every third swing cuts a rift through the air. A kill readies the next step. | Rift Step: appear behind the foe you look at and cut in a circle. Waits 9 s. |
| 1 | V | **Undertow** | anchor | 17 at 0.85 a second, reach +0.5 | 14 | Hits pull foes in. Every third hit breaks like a wave. | Cast Anchor: throw it, and all near the impact are dragged to you. Waits 8 s. |
| 2 | VI | **Pyre Sovereign** | sword | 16 at 1.5 a second, reach +0.75 | 24 | Every second swing throws a tall wave of fire. The fourth ember explodes. | Falling Suns: six burning stones rain on the place you look at. Waits 14 s. |
| 2 | VI | **Tempest Crown** | spear | 14 at 1.6 a second, reach +1.75 | 22 | Every second hit jumps to five more foes. Every fourth calls down a bolt. | Crown of Storms: for 6 seconds lightning strikes whatever comes near you. Waits 18 s. |
| 2 | VI | **Leviathan's Due** | anchor | 21 at 0.95 a second, reach +0.75 | 20 | Hits pull foes in. Every second swing rolls out a wave. | Maelstrom: a whirlpool swallows the place you look at and breaks at the end. Waits 16 s. |
| 2 | VI | **Soulwinter** | sword | 18 at 1.2 a second, reach +1.25 | 22 | The fourth hit freezes and shatters. Every third sends three ghost blades. | Procession: five rows of frozen souls rise in front of you. Waits 13 s. |
| 2 | VI | **Nightfall** | scythe | 14 at 1.9 a second, reach +0.75 | 27 | Drains life, withers, and cuts a rift every third swing. | Eclipse: step through the dark to six foes in turn and cut each one. Waits 15 s. |
| 2 | VI | **Worldbreaker** | hammer | 22 at 0.95 a second, reach +0.5 | 21 | Every second hit breaks the ground. Five hits tear open a wound. | Aftershock: leap and land with three shock waves, each wider than the last. Waits 13 s. |
| 2 | VI | **Last Light** | bow | 16.8 an arrow, 4 echoes of 4.5, ray 22 | 42 a full shot | A full draw looses four motes of light that hunt. | Every third full shot is a ray of light forty blocks long. It strips good effects. |
| 2 | VI | **Doomspeaker** | gun | 6.5 a shot, 5.0 shots a second | 32 | Fires without ammunition. Every tenth shot is a rocket that seeks its target. | Hold to fire. After 40 shots it vents its heat as a burst around you. |
| 3 | VII | **Confluence** | sword | 22 at 1.8 a second, reach +1.5 | 40 | Every swing calls the blades it was made of. Every fourth hit strikes with fire, frost, storm or void in turn. | All as One: every blade rises around the place you look at and falls inward. Waits 18 s. |
| 3 | VII | **Horizon** | gun | 8 a shot, 5.0 shots a second | 40 | Looses arrows of light that hunt, without ammunition. Every fifteenth is a ray through everything. | Hold to fire. After 60 shots it vents its light as a burst around you. |

"Per second" is the plain swing without effects, enchantments or armor.

## Accessories

| Step | Age | Accessory | Slot | What it does |
|--:|---|---|---|---|
| 1 | IV | **Warden's Band** | ring | No fire damage, freezing or poison. A hit answers with a gust, and once in 15 seconds with 2 extra hearts. |
| 1 | IV | **Archmage's Seal** | ring | More mana, faster casts, shorter cooldowns and cheaper Ars spells. A kill gives back 40 mana. |
| 1 | IV | **Resonant Torc** | necklace | Nothing breaks your long casts, and mana returns faster. Swallows one magic hit whole, once in 30 seconds. |
| 1 | IV | **Skystride Charms** | feet | Worn at the feet, under any boots. Jump again in the air. Faster steps, a full block at a time. No fall damage. |
| 1 | VI | **Reaver's Grips** | hands | Hits may brand foes with fire. Nobody steals from you. Every hit in a row makes you attack 4% faster, up to 20%. |
| 1 | IV | **All-Seeing Visor** | head | Shows stress, aura and otherworld blocks, all at once. Whatever you wound glows for 6 seconds. |
| 1 | V | **Phoenix Heart** | charm | Cures poison and wither within a second. Saves you from death once in 10 minutes and burns all around you. |
| 2 | VI | **Signet of Accord** | ring | Everything its rings did, on one finger. Below 30% health it gives Resistance II for 6 seconds, once a minute. |
| 2 | VI | **Reliquary of Echoes** | necklace | Everything its amulets did, on one chain. A teleport leaves an echo that bursts where you stood. |
| 2 | VI | **Worldwalkers** | feet | Everything the Skystride Charms did. Walk on water and lava; sneak to sink. Heat and cold bother you less, and sneaking in the air lets you rise. |

## Recipes

Letters a to g are the parts in the order of the list. "or" means one of them is enough.

| Result | Parts | Materials | Crafters |
|---|---|---|---|
| **Gravewarden** | Shattered Greatsword (legendary_monsters) + Knights Sword (legendary_monsters) or Somber Key (legendary_monsters) + Resurrected Javelin (legendary_monsters) | M `cataclysm:black_steel_ingot`, G `alloyed:steel_ingot`, X `create:precision_mechanism` | `MaM`<br>`bXc`<br>`MGM` |
| **Marrowmaw** | Toothmace (undead_revamp2) or Ancient Club (wan_ancient_beasts) or Dinosaur Bone Club (legendary_monsters) + Chainsword (undead_revamp2) or Bostroxsword (undead_revamp2) + Bonedagger (undead_revamp2) or Mossy Claw (ec_ad) | M `undead_revamp2:bostroxingot`, G `alloyed:steel_ingot`, X `create:precision_mechanism` | `MaM`<br>`bXc`<br>`MGM` |
| **Fusillade** | Gatling (cgs) or Nailgun (cgs) or Revolver (cgs) or Flintlock (cgs) + Shotgun (cgs) or Launcher (cgs) or Blazegun (cgs) or Potato Cannon (create) + Clockwork Rifle (irons_artifice) or Six Shooter (irons_artifice) or Blackpowder Revolver (irons_artifice) or Musket (irons_artifice) + Blunderbuss (irons_artifice) or Arquebus (irons_artifice) or Flintlock (irons_artifice) or Artificer Cane (irons_spellbooks) | M `createaddition:electrum_ingot`, G `alloyed:steel_ingot`, X `irons_spellbooks:energized_core` | `GaG`<br>`bXc`<br>`MdM` |
| **Cinderjaw** | Fiery Jaw (legendary_monsters) + Keeper Flamberge (irons_spellbooks) or Legionnaire Flamberge (irons_spellbooks) + Flaming Ruby Sword (betternether) or Hell Knife (farmers_spell) or Primitive Machete (kaleidoscope_nether) + Pyrium Staff (irons_spellbooks) or Blaze Caster (create_wizardry) | M `irons_spellbooks:arcane_ingot`, G `minecraft:netherite_ingot`, X `irons_spellbooks:cinder_essence` | `GaG`<br>`bXc`<br>`MdM` |
| **Rimefang** | Boreal Blade (irons_spellbooks) + Ice Staff (irons_spellbooks) + Boreal Knife (farmers_spell) | M `irons_spellbooks:arcane_ingot`, G `irons_spellbooks:frozen_bone`, X `irons_spellbooks:permafrost_shard` | `MaM`<br>`bXc`<br>`MGM` |
| **Bloodrite** | Crimson Blade (thaumaturge) + Athame (cataclysm) + Flux Syringe Blade (create_thaumaturgy) + Butcher Knife (occultism) or Iesnium Butcher Knife (occultism) or Echoing Knife (farmers_spell) | M `thaumaturge:ingot_thaumium`, G `occultism:iesnium_ingot`, X `irons_spellbooks:blood_vial` | `GaG`<br>`bXc`<br>`MdM` |
| **Spellrender** | Spellbreaker (irons_spellbooks) + Magehunter (irons_spellbooks) + Amethyst Rapier (irons_spellbooks) or Enchanters Sword (ars_nouveau) or Gospel (farmers_spell) | M `irons_spellbooks:arcane_ingot`, G `ars_nouveau:source_gem`, X `irons_spellbooks:arcane_rune` | `MaM`<br>`bXc`<br>`MGM` |
| **Galepiercer** | Ancient Spear (cataclysm) or Golden Halbert (legendary_monsters) + Twilight Gale (irons_spellbooks) or Twilight Blade (farmers_spell) + Lightning Rod (irons_spellbooks) or Wincallerfan (undead_revamp2) + Trident (minecraft) or Sand Cannon (legendary_monsters) | M `irons_spellbooks:arcane_ingot`, G `createaddition:electrum_ingot`, X `irons_spellbooks:lightning_bottle` | `GaG`<br>`bXc`<br>`MdM` |
| **Worldroot** | Primal Crusher (thaumaturge) + Elemental Axe (thaumaturge) or Elemental Sword (thaumaturge) + Lush Mace (ec_ad) or Grow Knife (farmers_spell) or Graybeard Staff (irons_spellbooks) or Iris Fork (farmers_spell) or Cherry Spoon (farmers_spell) | M `thaumaturge:ingot_thaumium`, G `irons_spellbooks:arcane_ingot`, X `irons_spellbooks:nature_rune` | `MaM`<br>`bXc`<br>`MGM` |
| **Echostring** | Rib Bow (ec_ad) or Sculk Bow (ec_ad) + Spell Bow (ars_nouveau) or Spell Crossbow (ars_nouveau) + Autoloader Crossbow (irons_spellbooks) or Blowgun (kaleidoscope_nether) | M `irons_spellbooks:arcane_ingot`, G `minecraft:echo_shard`, X `irons_spellbooks:arcane_rune` | `MaM`<br>`bXc`<br>`MGM` |
| **Riftreaper** | Chorus Scythe (ec_ad) + Chorus Blade (legendary_monsters) + Void Greatsword (legendary_monsters) or Chorus Cannon (legendary_monsters) | M `legendary_monsters:enderitium_ingot`, G `betterend:aeternium_ingot`, X `minecraft:dragon_breath` | `MaM`<br>`bXc`<br>`MGM` |
| **Undertow** | Monstrous Anchor (legendary_monsters) + Anchor Handle (legendary_monsters) + Trident (minecraft) or Hookcannon (protection_pixel) | M `legendary_monsters:enderitium_ingot`, G `upfall:levitite_ingot`, X `minecraft:heart_of_the_sea` | `MaM`<br>`bXc`<br>`MGM` |
| **Pyre Sovereign** | **Cinderjaw** + The Incinerator (cataclysm) + The Immolator (cataclysm) or Ignitium Sword (cataclysm_weaponery) or Ignitium Axe (cataclysm_weaponery) + Hellrazor (irons_spellbooks) or Decrepit Scythe (irons_spellbooks) | M `cataclysm:ignitium_ingot`, G `irons_spellbooks:cinder_essence`, X `cataclysm:burning_ashes` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Tempest Crown** | **Galepiercer** + Astrape (cataclysm) or Axe Of Lightning (legendary_monsters) + Brontes (cataclysm) + Wand Of Clouds (legendary_monsters) | M `cataclysm:cursium_ingot`, G `createaddition:electrum_ingot`, X `cataclysm:essence_of_the_storm` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Leviathan's Due** | **Undertow** + Ceraunus (cataclysm) + Tidal Claws (cataclysm) + Gauntlet Of Maelstrom (cataclysm) or Gauntlet Of Bulwark (cataclysm) | M `cataclysm:cursium_ingot`, G `cataclysm:lacrima`, X `minecraft:heart_of_the_sea` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Soulwinter** | **Rimefang** + **Gravewarden** + Soul Render (cataclysm) or Soul Great Sword (legendary_monsters) + The Great Frost (legendary_monsters) | M `cataclysm:cursium_ingot`, G `irons_spellbooks:permafrost_shard`, X `legendary_monsters:corrupted_soul` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Nightfall** | **Riftreaper** + **Bloodrite** + Withered Scythe (legendary_monsters) or Blood Staff (irons_spellbooks) + The Annihilator (cataclysm) or Gauntlet Of Guard (cataclysm) | M `cataclysm:witherite_ingot`, G `legendary_monsters:enderitium_ingot`, X `cataclysm:void_core` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Worldbreaker** | **Worldroot** + **Marrowmaw** + Infernal Forge (cataclysm) or Void Forge (cataclysm) + Mossy Hammer (legendary_monsters) or Mace (minecraft) or Hammer (cgs) + Meat Shredder (cataclysm) | M `cataclysm:witherite_ingot`, G `minecraft:netherite_ingot`, X `cataclysm:monstrous_horn` | `GMaMG`<br>`bMXMc`<br>`GdMeG` |
| **Last Light** | **Echostring** + **Spellrender** + Cursed Bow (cataclysm) + Wrath Of The Desert (cataclysm) | M `cataclysm:cursium_ingot`, G `ars_nouveau:source_gem_block`, X `minecraft:nether_star` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Doomspeaker** | **Fusillade** + Laser Gatling (cataclysm) + Wither Assault Shoulder Weapon (cataclysm) or Void Assault Shoulder Weapon (cataclysm) + Railgun (immersiveengineering) or Cannonarm (protection_pixel) | M `cataclysm:witherite_ingot`, G `createaddition:electrum_ingot`, X `minecraft:nether_star` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Confluence** | **Pyre Sovereign** + **Tempest Crown** + **Leviathan's Due** + **Soulwinter** + **Nightfall** + **Worldbreaker** + The Tesseract (legendary_monsters) | M `supergear:convergent_alloy`, G `minecraft:nether_star`, X `supergear:convergence_core` | `MGaGM`<br>`GbMcG`<br>`dMXMe`<br>`GfMgG`<br>`MGMGM` |
| **Horizon** | **Last Light** + **Doomspeaker** | M `supergear:convergent_alloy`, G `minecraft:nether_star`, X `supergear:convergence_core` | `.MGM.`<br>`MaXbM`<br>`.MGM.` |
| **Warden's Band** | Fireward Ring (irons_spellbooks) + Frostward Ring (irons_spellbooks) + Poisonward Ring (irons_spellbooks) + Expulsion Ring (irons_spellbooks) | M `irons_spellbooks:arcane_ingot`, G `irons_spellbooks:mithril_ingot`, X `irons_spellbooks:protection_rune` | `GaG`<br>`bXc`<br>`MdM` |
| **Archmage's Seal** | Mana Ring (irons_spellbooks) + Cooldown Ring (irons_spellbooks) + Cast Time Ring (irons_spellbooks) + Ring Of Greater Discount (ars_nouveau) | M `irons_spellbooks:arcane_ingot`, G `ars_nouveau:source_gem`, X `irons_spellbooks:arcane_rune` | `GaG`<br>`bXc`<br>`MdM` |
| **Resonant Torc** | Amethyst Resonance Charm (irons_spellbooks) + Concentration Amulet (irons_spellbooks) + Heavy Chain Necklace (irons_spellbooks) + Amulet Of Mana Boost (ars_nouveau) or Amulet Of Mana Regen (ars_nouveau) | M `irons_spellbooks:arcane_ingot`, G `ars_nouveau:source_gem`, X `irons_spellbooks:cooldown_rune` | `GaG`<br>`bXc`<br>`MdM` |
| **Skystride Charms** | Sturdy Boots (cataclysm) + Cloud Ring (thaumaturge) + Jump Ring (ars_nouveau) + Traveller Boots (thaumaturge) | M `thaumaturge:ingot_thaumium`, G `irons_spellbooks:mithril_ingot`, X `minecraft:wind_charge` | `GaG`<br>`bXc`<br>`MdM` |
| **Reaver's Grips** | Blazing Grips (cataclysm) + Chitin Claw (cataclysm) + Sticky Gloves (cataclysm) + Ring Of Grudged (cataclysm) | M `cataclysm:ignitium_ingot`, G `cataclysm:black_steel_ingot`, X `irons_spellbooks:blood_rune` | `GaG`<br>`bXc`<br>`MdM` |
| **All-Seeing Visor** | Goggles (create) + Goggles Revealing (thaumaturge) + Otherworld Goggles (occultism) | M `create:brass_sheet`, G `thaumaturge:ingot_thaumium`, X `create:precision_mechanism` | `MaM`<br>`bXc`<br>`MGM` |
| **Phoenix Heart** | Charm Undying (thaumaturge) + Verdant Charm (thaumaturge) + Totem Of Undying (minecraft) | M `thaumaturge:ingot_void`, G `minecraft:gold_ingot`, X `minecraft:nether_star` | `MaM`<br>`bXc`<br>`MGM` |
| **Signet of Accord** | **Warden's Band** + **Archmage's Seal** + Betrayer Signet (irons_spellbooks) or Wicked Bone Ring (irons_spellbooks) + Emerald Stoneplate Ring (irons_spellbooks) or Foodgeist Ring (farmers_spell) | M `cataclysm:cursium_ingot`, G `irons_spellbooks:mithril_ingot`, X `minecraft:nether_star` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Reliquary of Echoes** | **Resonant Torc** + Teleportation Amulet (irons_spellbooks) + Greater Conjurers Talisman (irons_spellbooks) + Berserker Soul Amulet (cataclysm) | M `cataclysm:witherite_ingot`, G `legendary_monsters:enderitium_ingot`, X `minecraft:nether_star` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |
| **Worldwalkers** | **Skystride Charms** + Belt Of Levitation (ars_nouveau) + Thermal Resistance Ring (legendarysurvivaloverhaul) + Netherite Diving Boots (create) | M `cataclysm:ignitium_ingot`, G `upfall:levitite_ingot`, X `minecraft:nether_star` | `GMaMG`<br>`bMXMc`<br>`GMdMG` |

## Coverage

97 of 103 unique weapons and 34 of 91 accessories are parts. Not counted: sets that exist once per metal (swords, axes, knives and so on).

| Item | Goes into |
|---|---|
| `ars_nouveau:amulet_of_mana_boost` | Resonant Torc |
| `ars_nouveau:amulet_of_mana_regen` | Resonant Torc |
| `ars_nouveau:belt_of_levitation` | Worldwalkers |
| `ars_nouveau:enchanters_sword` | Spellrender |
| `ars_nouveau:jump_ring` | Skystride Charms |
| `ars_nouveau:ring_of_greater_discount` | Archmage's Seal |
| `ars_nouveau:spell_bow` | Echostring |
| `ars_nouveau:spell_crossbow` | Echostring |
| `betternether:flaming_ruby_sword` | Cinderjaw |
| `cataclysm:ancient_spear` | Galepiercer |
| `cataclysm:astrape` | Tempest Crown |
| `cataclysm:athame` | Bloodrite |
| `cataclysm:berserker_soul_amulet` | Reliquary of Echoes |
| `cataclysm:blazing_grips` | Reaver's Grips |
| `cataclysm:brontes` | Tempest Crown |
| `cataclysm:ceraunus` | Leviathan's Due |
| `cataclysm:chitin_claw` | Reaver's Grips |
| `cataclysm:cursed_bow` | Last Light |
| `cataclysm:gauntlet_of_bulwark` | Leviathan's Due |
| `cataclysm:gauntlet_of_guard` | Nightfall |
| `cataclysm:gauntlet_of_maelstrom` | Leviathan's Due |
| `cataclysm:infernal_forge` | Worldbreaker |
| `cataclysm:laser_gatling` | Doomspeaker |
| `cataclysm:meat_shredder` | Worldbreaker |
| `cataclysm:ring_of_grudged` | Reaver's Grips |
| `cataclysm:soul_render` | Soulwinter |
| `cataclysm:sticky_gloves` | Reaver's Grips |
| `cataclysm:sturdy_boots` | Skystride Charms |
| `cataclysm:the_annihilator` | Nightfall |
| `cataclysm:the_immolator` | Pyre Sovereign |
| `cataclysm:the_incinerator` | Pyre Sovereign |
| `cataclysm:tidal_claws` | Leviathan's Due |
| `cataclysm:void_assault_shoulder_weapon` | Doomspeaker |
| `cataclysm:void_forge` | Worldbreaker |
| `cataclysm:wither_assault_shoulder_weapon` | Doomspeaker |
| `cataclysm:wrath_of_the_desert` | Last Light |
| `cataclysm_weaponery:ignitium_axe` | Pyre Sovereign |
| `cataclysm_weaponery:ignitium_sword` | Pyre Sovereign |
| `cgs:blazegun` | Fusillade |
| `cgs:flintlock` | Fusillade |
| `cgs:gatling` | Fusillade |
| `cgs:hammer` | Worldbreaker |
| `cgs:launcher` | Fusillade |
| `cgs:nailgun` | Fusillade |
| `cgs:revolver` | Fusillade |
| `cgs:shotgun` | Fusillade |
| `create:goggles` | All-Seeing Visor |
| `create:netherite_diving_boots` | Worldwalkers |
| `create:potato_cannon` | Fusillade |
| `create_thaumaturgy:flux_syringe_blade` | Bloodrite |
| `create_wizardry:blaze_caster` | Cinderjaw |
| `ec_ad:chorus_scythe` | Riftreaper |
| `ec_ad:lush_mace` | Worldroot |
| `ec_ad:mossy_claw` | Marrowmaw |
| `ec_ad:rib_bow` | Echostring |
| `ec_ad:sculk_bow` | Echostring |
| `farmers_spell:boreal_knife` | Rimefang |
| `farmers_spell:cherry_spoon` | Worldroot |
| `farmers_spell:echoing_knife` | Bloodrite |
| `farmers_spell:foodgeist_ring` | Signet of Accord |
| `farmers_spell:gospel` | Spellrender |
| `farmers_spell:grow_knife` | Worldroot |
| `farmers_spell:hell_knife` | Cinderjaw |
| `farmers_spell:iris_fork` | Worldroot |
| `farmers_spell:twilight_blade` | Galepiercer |
| `immersiveengineering:railgun` | Doomspeaker |
| `irons_artifice:arquebus` | Fusillade |
| `irons_artifice:blackpowder_revolver` | Fusillade |
| `irons_artifice:blunderbuss` | Fusillade |
| `irons_artifice:clockwork_rifle` | Fusillade |
| `irons_artifice:flintlock` | Fusillade |
| `irons_artifice:musket` | Fusillade |
| `irons_artifice:six_shooter` | Fusillade |
| `irons_spellbooks:amethyst_rapier` | Spellrender |
| `irons_spellbooks:amethyst_resonance_charm` | Resonant Torc |
| `irons_spellbooks:artificer_cane` | Fusillade |
| `irons_spellbooks:autoloader_crossbow` | Echostring |
| `irons_spellbooks:betrayer_signet` | Signet of Accord |
| `irons_spellbooks:blood_staff` | Nightfall |
| `irons_spellbooks:boreal_blade` | Rimefang |
| `irons_spellbooks:cast_time_ring` | Archmage's Seal |
| `irons_spellbooks:concentration_amulet` | Resonant Torc |
| `irons_spellbooks:cooldown_ring` | Archmage's Seal |
| `irons_spellbooks:decrepit_scythe` | Pyre Sovereign |
| `irons_spellbooks:emerald_stoneplate_ring` | Signet of Accord |
| `irons_spellbooks:expulsion_ring` | Warden's Band |
| `irons_spellbooks:fireward_ring` | Warden's Band |
| `irons_spellbooks:frostward_ring` | Warden's Band |
| `irons_spellbooks:graybeard_staff` | Worldroot |
| `irons_spellbooks:greater_conjurers_talisman` | Reliquary of Echoes |
| `irons_spellbooks:heavy_chain_necklace` | Resonant Torc |
| `irons_spellbooks:hellrazor` | Pyre Sovereign |
| `irons_spellbooks:ice_staff` | Rimefang |
| `irons_spellbooks:keeper_flamberge` | Cinderjaw |
| `irons_spellbooks:legionnaire_flamberge` | Cinderjaw |
| `irons_spellbooks:lightning_rod` | Galepiercer |
| `irons_spellbooks:magehunter` | Spellrender |
| `irons_spellbooks:mana_ring` | Archmage's Seal |
| `irons_spellbooks:poisonward_ring` | Warden's Band |
| `irons_spellbooks:pyrium_staff` | Cinderjaw |
| `irons_spellbooks:spellbreaker` | Spellrender |
| `irons_spellbooks:teleportation_amulet` | Reliquary of Echoes |
| `irons_spellbooks:twilight_gale` | Galepiercer |
| `irons_spellbooks:wicked_bone_ring` | Signet of Accord |
| `kaleidoscope_nether:blowgun` | Echostring |
| `kaleidoscope_nether:primitive_machete` | Cinderjaw |
| `legendary_monsters:anchor_handle` | Undertow |
| `legendary_monsters:axe_of_lightning` | Tempest Crown |
| `legendary_monsters:chorus_blade` | Riftreaper |
| `legendary_monsters:chorus_cannon` | Riftreaper |
| `legendary_monsters:dinosaur_bone_club` | Marrowmaw |
| `legendary_monsters:fiery_jaw` | Cinderjaw |
| `legendary_monsters:golden_halbert` | Galepiercer |
| `legendary_monsters:knights_sword` | Gravewarden |
| `legendary_monsters:monstrous_anchor` | Undertow |
| `legendary_monsters:mossy_hammer` | Worldbreaker |
| `legendary_monsters:resurrected_javelin` | Gravewarden |
| `legendary_monsters:sand_cannon` | Galepiercer |
| `legendary_monsters:shattered_greatsword` | Gravewarden |
| `legendary_monsters:somber_key` | Gravewarden |
| `legendary_monsters:soul_great_sword` | Soulwinter |
| `legendary_monsters:the_great_frost` | Soulwinter |
| `legendary_monsters:the_tesseract` | Confluence |
| `legendary_monsters:void_sword` | Riftreaper |
| `legendary_monsters:wand_of_clouds` | Tempest Crown |
| `legendary_monsters:withered_scythe` | Nightfall |
| `legendarysurvivaloverhaul:thermal_resistance_ring` | Worldwalkers |
| `minecraft:mace` | Worldbreaker |
| `minecraft:totem_of_undying` | Phoenix Heart |
| `minecraft:trident` | Galepiercer, Undertow |
| `occultism:butcher_knife` | Bloodrite |
| `occultism:iesnium_butcher_knife` | Bloodrite |
| `occultism:otherworld_goggles` | All-Seeing Visor |
| `protection_pixel:cannonarm` | Doomspeaker |
| `protection_pixel:hookcannon` | Undertow |
| `thaumaturge:charm_undying` | Phoenix Heart |
| `thaumaturge:cloud_ring` | Skystride Charms |
| `thaumaturge:crimson_blade` | Bloodrite |
| `thaumaturge:elemental_axe` | Worldroot |
| `thaumaturge:elemental_sword` | Worldroot |
| `thaumaturge:goggles_revealing` | All-Seeing Visor |
| `thaumaturge:primal_crusher` | Worldroot |
| `thaumaturge:traveller_boots` | Skystride Charms |
| `thaumaturge:verdant_charm` | Phoenix Heart |
| `undead_revamp2:bonedagger` | Marrowmaw |
| `undead_revamp2:bostroxsword` | Marrowmaw |
| `undead_revamp2:chainsword` | Marrowmaw |
| `undead_revamp2:toothmace` | Marrowmaw |
| `undead_revamp2:wincallerfan` | Galepiercer |
| `wan_ancient_beasts:ancient_club` | Marrowmaw |

Left out:

| Item | Why |
|---|---|
| `cataclysm:coral_bardiche` | nobody can get it in this pack |
| `cataclysm:coral_spear` | nobody can get it in this pack |
| `cataclysm:khopesh` | nobody can get it in this pack |
| `irons_spellbooks:claymore` | nobody can get it in this pack |
| `irons_spellbooks:misery` | nobody can get it in this pack |
| `immersiveengineering:revolver` | a frame for its own upgrades and ammunition, which would be lost |
| `aeronauticswinds:captains_hat` | looks only |
| `ars_nouveau:alchemists_crown` | a tool that holds potions |
| `ars_nouveau:belt_of_unstable_gifts` | random effects, which would work against the wearer's plan |
| `ars_nouveau:ring_of_lesser_discount` | a part of the Ring of Greater Discount |
| `ars_nouveau:shapers_focus` | changes how spells are built |
| `ars_nouveau:summon_focus` | changes how spells are built |
| `cataclysm:belt_of_beginner` | a starter piece |
| `cataclysm:draugr_head` | a head to put up |
| `cataclysm:kobolediator_skull` | a head to put up |
| `farmers_spell:lasagnowledge` | a spell book |
| `farmers_spell:tiramisu` | a spell book |
| `farmers_spell:wheat_book` | a spell book |
| `immersiveengineering:earmuffs` | a tool with a setting of its own |
| `immersiveengineering:powerpack` | a battery |
| `irons_spellbooks:affinity_ring` | one ring for each spell, chosen by the player |
| `irons_spellbooks:blaze_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:conjurers_talisman` | a part of the Greater Conjurer's Talisman |
| `irons_spellbooks:copper_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:cursed_doll_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:diamond_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:dragonskin_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:druidic_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:evoker_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:gold_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:ice_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:invisibility_ring` | switched by wearing it |
| `irons_spellbooks:iron_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:necronomicon_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:netherite_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:rotten_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:silver_ring` | a base material |
| `irons_spellbooks:villager_spell_book` | a spell book: it holds the player's own spells |
| `irons_spellbooks:visibility_ring` | switched by wearing it |
| `kaleidoscope_cookery:straw_hat` | looks only |
| `kaleidoscope_cookery:straw_hat_flower` | looks only |
| `legendarysurvivaloverhaul:cold_resistance_ring` | a part of the Thermal Resistance Ring |
| `legendarysurvivaloverhaul:first_aid_supplies` | used up |
| `legendarysurvivaloverhaul:heat_resistance_ring` | a part of the Thermal Resistance Ring |
| `legendarysurvivaloverhaul:nether_chalice` | a drinking vessel |
| `legendarysurvivaloverhaul:sponge` | a tool with a store |
| `legendarysurvivaloverhaul:water_purifier` | a tool with a store |
| `occultism:ender_satchel` | a bag |
| `occultism:familiar_ring` | holds a familiar |
| `occultism:satchel` | a bag |
| `occultism:storage_remote` | linked to a storage |
| `occultism:true_sight_staff` | a tool held in the hand |
| `thaumaturge:amulet_fancy` | a blank for infusions |
| `thaumaturge:amulet_mundane` | a blank for infusions |
| `thaumaturge:amulet_vis_crafted` | a battery for vis |
| `thaumaturge:curiosity_band` | for research |
| `thaumaturge:focus_pouch` | a bag |
| `thaumaturge:girdle_fancy` | a blank for infusions |
| `thaumaturge:girdle_mundane` | a blank for infusions |
| `thaumaturge:ring_fancy` | a blank for infusions |
| `thaumaturge:ring_mundane` | a blank for infusions |
| `thaumaturge:thaumostatic_harness` | flight, which belongs to the Convergence armor |
| `thaumaturge:voidseer_charm` | trades sanity for power, which must stay a choice |

Shields are no weapons here and stay as they are.
