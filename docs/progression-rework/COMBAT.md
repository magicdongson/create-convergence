# Combat: audit and design

Owner: Combat Designer. Status, 2026-12-27: the lead has ruled on section 7 (`DESIGN.md` section 10). Tiers, the gate, all nine elites and the boss configs are in the pack, and the elites are switched on. Kills, moves and boss values were tested in the game by the lead; results are in [agents/combat.md](agents/combat.md). Not built: new moves and phases for bosses, pairs of elites, scaling with players. Why each choice was made: [decisions/combat.md](decisions/combat.md).

Full list of mobs: [combat/mobs.tsv](combat/mobs.tsv), 243 entries with health, damage, armor, spawn or summon, abilities, drops, uses of the drops, and source.

**How the numbers were found.** Health, damage and armor come from the attribute methods in the installed jars, or from the config where a mod keeps them there. Spawns come from biome modifiers, biomes, structure files and Cataclysm's spawn config. Drops come from loot tables, with our generator's output on top. Uses come from every recipe in the jars and from our generator. The column "abilities" lists effects and actions found in the mob's own classes. It is a machine search: it can miss moves and it does not describe them. What was not found says "not checked".

## 1. Main findings

| # | Problem | Evidence | Way to fix |
|---|---|---|---|
| 1 | **Better weapons stop mattering against the Cataclysm bosses.** Each boss takes only about 13 to 20 damage per second before armor, shared by all attackers. | `damage_cap` and `dps_cap` in `cataclysm-common.toml`; `IABoss_monster.hurt` | config |
| 2 | **More friends do not kill a Cataclysm boss faster**, because the limit is on the boss and not on each player. | same class | code, optional |
| 3 | **Heavy hitters roam from the first night.** Undead Revamped's Heavy (120 health), Pregnant (100), Big Sucker (80, hits for 10) and Horrors (45, hits for 12) have no condition except darkness. | biome modifiers of `undead_revamp2` | `worldtiers` |
| 4 | **Dim light does not protect against Undead Revamped.** Its mobs spawn at light 7 or less. Vanilla monsters need block light 0. | its spawn conditions | `worldtiers` |
| 5 | **The gauntlet hardly climbs.** Harbinger 390 health, Ender Guardian 333 in sixth place, Ancient Remnant 450, Monstrosity 600. | `createAttributes` | config |
| 6 | **Bosses can be met out of order.** The eyes only show the way. Whoever finds the structure can fight at once, and the Void Altar starts as soon as a player comes near. | altar and entity classes | design, see 3.6 |
| 7 | **Two bosses sit in the wrong age.** `DESIGN.md` puts mage and ritual bosses in Age IV, but the quests ask for the Dead King and the Hierophant after Scylla. | `qc_main.py:335`, `qc_magic.py:114` | quests |
| 8 | **Sixteen Legendary Monsters fights have no place in the order.** They fit Ages II to V very well. | mod data, `qc_guides.py` | quests and tiers |
| 9 | **There already is an elite system.** Thaumaturge turns vanilla mobs into champions with random traits. Two systems would mix. | `allowChampionMobs = true` in `thaumaturge-common.toml` | config |
| 10 | **The Coral Golem quest may be impossible at first.** Cataclysm spawns that golem only after the Leviathan has died once. | `CMWorldData.isLeviathanDefeatedOnce`, `qc_world.py:202` | quests: depend on the Leviathan |
| 11 | **The Wither can skip the fortress.** Naga and Skull of BetterNether drop wither skulls at 5%. | their loot tables | recipes, if unwanted |

Smaller points:
- The Hunter of Undead Revamped breaks fences and doors (`Undead_mobs.toml:11`).
- `neocrorines` has weight 90 and mostly fails to spawn, because it needs a dungeon nearby. It uses up about 13% of monster picks on the surface. **Leave it.** Removing it would add mobs, and the user asked for fewer.
- The Amethyst Crab (200 health, hits for 13) spawns in lush caves at any light level.
- The Desert Eye is cheap, though it leads to the second last boss.

## 2. Bosses against the ages

### 2.1 Order today

The "sword" column is a Netherite sword with Sharpness V (11 damage, 1.6 hits per second), all hits landing, no critical hits. Real fights take two to four times as long, by estimate. "Limit" is the least time any weapon can reach.

| Boss | Health / hit / armor | How it starts | Sword | Limit | Fits age |
|---|---|---|---|---|---|
| Cloud Golem | 350 / own moves / 10 | stands in `cloudy_temple` | 24 s | 18 per hit | II |
| Possessed Paladin | 400 / 15 / 12 | stands in `collapsed_kingdom` | 33 s | 21 per hit | II, end |
| Brass Colossus | 500 / 14 / 0 | `colossus_foundry`, trigger not checked | 28 s | limit per attacker | III to IV |
| Dead King | 500 / 10 / 15 | corpse on the throne, catacombs | 46 s | none | IV |
| Eldritch Warden, Eldritch Golem | 400 / 10 / 4 and 6 | Outer Lands maze | not computed | not checked | IV |
| Hierophant | 480 / 10 / 8 | Outer Lands maze | 30 s | not checked | IV, end |
| Wilden Chimera | 1000 / 8 / 6 | ritual, four phases | 60 s | none | IV, end |
| Tyros | 1000 / 10 / 15 | not checked | 92 s | none | V to VI |
| Obliterator | 550 / 6 / 14 | Eye Crystal on the machine in `space_station` | 53 s | 20 per hit | V, end |
| Fold Warden | 400 / 11 / 10 | four Fold Shards in the sockets | 29 s | not checked | V, end |
| Sculksaur | 500 / 8 / 8 | hunts a Warden that lives 30 s or longer | 32 s | not checked | V, optional |
| 1 Harbinger | 390 / 9 / 12 | stands in `ancient_factory` | 38 s | 29 s | VI |
| 2 Leviathan | 400 / 15 / 10 | Abyssal Sacrifice on its altar | 33 s | 28 s | VI |
| 3 Ignis | 450 / 14 / 10 | Burning Ashes on its altar | 39 s | 34 s | VI |
| 3 Maledictus | 420 / 13 / 10 | Cursed Tombstone, again after 1 minute | 39 s | 34 s | VI |
| 5 Scylla | 390 / 18 / 12 | stands in `acropolis` | 41 s | 32 s | VI |
| 6 Ender Guardian | 333 / 16 / 20 | Void Altar wakes when a player is near | 61 s | 38 s | VI |
| 7 Ancient Remnant | 450 / 25 / 12 | Necklace of the Desert | 48 s | 39 s | VI |
| 8 Netherite Monstrosity | 600 / 25 / 12 | stands in `soul_black_smith` | 52 s | 35 s | VI, last |

Vanilla: the Wither has 300 health and the Dragon 200. The Warden has 500 and hits for 30. The Giant Taintacle and the Greater Crimson Portal (500 health) belong to Age IV; their triggers were not checked.

Many Cataclysm moves also take 3 to 15% of the victim's full health. Armor sets with more hearts therefore help less than they seem to.

### 2.2 Mini-bosses: the missing steps

| Age | Fights that are already in the pack | Drop leads to |
|---|---|---|
| I | The Dungeon (50 health, armor 7, dripstone caves), Clogger (210 health, hits for 10) | masks, Clogger armor |
| II | Overgrown Colossus 170, Skeletosaurus 200, Frostbitten Golem 220, Ancient Guardian 170, Dune Sentinel 170; then Beheaded and Resurrected Knight 195 and 190 | nature, evocation, ice and cooldown orbs or runes; Somber Key |
| III | Warped Fungussus 100, Lava Eater 170, Withered Abomination 190 | hand mirror, fire rune, blood rune |
| IV | mage towers (60 each), Citadel Keeper 60, Ice Spider 50, Cultist Leader 150 | arcane essence, ink, cinder essence |
| V | Endersent 200, Shulker Mimic 200, Annihilation Pursuer 210, Ender Golem 150 | teleport amulet, Enderitium, Void Core |
| VI | Kobolediator, Wadjet, Aptrgangr, Prowler, Clawdian, Coralssus, Hippocamtus, Revenant | parts on the way to each boss |

**Gap:** Age III has no real boss, only mini-bosses. The Withered Abomination should close the age (see tier 3).
**Spike:** Clogger and Pregnant in Age I, then the Paladin. Most mini-bosses of Age II hit for 13 to 20. Iron armor survives two hits of 14.
**Dip:** From the Chimera with 1000 health to the Harbinger with 390.

### 2.3 What can change each boss

| Mod | Hook | Config is enough? |
|---|---|---|
| Cataclysm | `cataclysm-common.toml`: health, damage, `damage_cap`, `dps_cap`, `range_cap`, healing, block breaking for each boss; also spawn weights | yes, except scaling with players |
| Legendary Monsters | `legendary_monsters-common.toml`: health and damage multiplier for each mob, damage limit | yes |
| Iron's Spells | `irons_spellbooks-server.toml`, "Boss Config": added damage. Health already grows by 40% for each further player within 60 blocks | damage yes, base health needs an attribute change in `worldtiers` |
| Archie's Dinosaurs | `ec_ad/server_config.json`: every number | yes |
| Thaumaturge | `thaumaturge-common.toml`: scaling with participants (already on), champions, patrols | partly |
| Ars Nouveau, Upfall, Brass Colossus, Undead Revamped | no health config found | attribute change in `worldtiers` |
| Any drop | loot table through our generator | yes, data |
| Any natural spawn | biome modifier through our generator, or the gate in `worldtiers` | yes |

### 2.4 The gauntlet

**The values are those of the Equipment Designer:** `EQUIPMENT.md` section 5 and `equipment/cataclysm-limits.tsv` (EQUIPMENT-011, LEAD-037). They stand in `minecraft/config/cataclysm-common.toml` and are not tested in a game. If a fight feels long, lower only `health_multiplier`. My first values are kept in COMBAT-007.

Later, optional: raise a boss's limit per second by 60% and its health by 40% for each further player nearby, as Iron's Spells does with health. This needs a mixin into Cataclysm.

## 3. World tiers

### 3.1 The tiers

A tier opens the danger of one age. The deed for it is the last fight of the age before.

| Tier | Name | Opens age | Deed (any one) | New in the world | Elites |
|---|---|---|---|---|---|
| 0 | Quiet Nights | 0, I | start | vanilla; light Undead Revamped mobs (Spitter, Smoker, Gliter, Ordure, Somnolence, Skeeper and similar) | none |
| 1 | The Dead Wake | II | The Dungeon or the Clogger | Heavy, Hunter, Bomber, Bear Tamer and wolves, Horrors, Pregnant, Big Sucker, Immortal, Slaveman, Necromancer; Amethyst Crab in lush caves | Slagback, Packleader |
| 2 | Embers | III | Possessed Paladin or Cloud Golem | Nether: larger groups in fortresses, soul sand valleys, `betternether:soul_plain` and `betternether:bone_reef`; Citadel Keeper as a rare walker in the last three, without scrap | Cinder Herald, Hollow Marshal |
| 3 | The Watched Hour | IV | Withered Abomination | Overworld: rare Cultist with two skeletons at night; Outer Lands: more Eldritch Guardians | Hexbound Cantor, Unblinking Guardian |
| 4 | Thin Sky | V | any boss that ends a maze of the Outer Lands (Hierophant, Eldritch Warden, Eldritch Golem, Greater Crimson Portal, the last Giant Taintacle), Wilden Chimera or Dead King | End and Upfall: Chorusling groups, more Duskwings and Cragmaws | Rift Stalker, Gale Tyrant |
| 5 | The Gauntlet | VI | Obliterator or Fold Warden | Cataclysm's lesser mobs outside their structures: Draugr in snow, Koboleton bands in deserts, Deeplings in deep oceans | Tide Reaver |
| 6 | Convergence | VII | Netherite Monstrosity | nothing more is held back. Rematches do not wait for this tier, see the notes | elites may come in pairs |

Notes:
- **Rematches come from Cataclysm itself**, from the first win on. Harbinger, Ancient Remnant, Scylla, Ender Guardian and Netherite Monstrosity leave a Boss Respawner at their home; it takes the Mech, Desert, Storm, Void or Monstrous Eye and is used up (`respawner = true` in `cataclysm-common.toml`). Leviathan and Ignis want their wake item again; Maledictus leaves the Cursed Tombstone, which has a waiting time. Read in the class files, not seen in a game (COMBAT-043).
- **Nothing gets more health because the tier rises.** New danger comes from new enemies and new moves.
- **A deed can be done early.** It is remembered, and it counts as soon as the tiers before it are done. One strong friend cannot push a young world from 1 to 5.
- Cataclysm keeps its own rule that three mobs wait for the Leviathan or for Ignis. We leave that alone.
- Tier 0 is a little calmer than today: the mobs held back make up about 63 of 682 parts of the surface spawn weight, or 9%. This matches the user's wish for slightly fewer mobs.

### 3.2 Where and how often

| | Rule |
|---|---|
| Place | New mobs appear only in the place of their age. The Overworld surface gets its last common additions at tier 1. After that it gets rare visitors only, until tier 5 adds Cataclysm's lesser mobs in snow, desert and deep ocean. |
| Total number | The gate only refuses. From tier 2 on some places have more mobs to choose from, so the limit is reached sooner there. The monster limit of the game stays as it is. |
| Elite chance | 3% of spawns of the base mob; Slagback 30%, because Heavies are so rare (COMBAT-030) |
| Elite limit | one living elite within 128 blocks, and 10 minutes between two elites near the same player |
| Goal | about one elite per player in 40 minutes of night or caving. This must be measured. |

### 3.3 Safe bases

1. A gated mob or elite needs **block light 0**. This closes the gap in finding 4 for every Undead Revamped mob, on all tiers.
2. An elite also needs block light 0 at four points six blocks away, so a small dark corner in a lit place does not count.
3. No elite within 64 blocks of any bed or respawn point, or within 128 blocks of the world spawn.
4. No elite breaks blocks or doors. The Hunter's door breaking goes off in its config, and no mob of Undead Revamped breaks doors (COMBAT-035). No move of ours places or removes a block.
5. The rules cover natural spawns only. Spawners, structures, summons and commands work as before, and so do mobs that a structure names as its own, so mob farms and lairs keep working. A farm for Undead Revamped mobs in dim light would stop.

### 3.4 How players learn about it

- Everyone online gets a title with the tier's name, a line in chat about who did the deed, and a sound. A player who was away sees the line at the next login.
- One advancement for each tier, so the quest book can use it. The quest book shows the next deed.
- `/worldtiers` tells anyone the tier and the next deed.
- An elite is recognised before it attacks: a sign on its body, a sound when it notices a player, and a wind-up of at least one second before each special move.

### 3.5 Special cases

| Case | Behaviour |
|---|---|
| Friends at different stages | Danger depends on the place, so a newcomer on the surface meets tier 1 mobs and rarely more. For the first hour of play, no elite spawns near a player. Shared fights count for the whole world. |
| Existing worlds | Start at tier 0. Bosses killed earlier do not count by themselves. An operator uses `/worldtiers set 3`. Mobs that are already loaded stay. |
| Peaceful | Nothing hostile spawns and elites vanish, as in vanilla. The tier stays and continues later. |
| Operator | `set`, `deed add`, `deed remove`, and a config switch for elites and for each rule. Only `set` can lower the tier. |
| Mod removed | The world loads. The tier is lost, and elites become normal mobs of their kind. |

### 3.6 Early bosses

Recommendation: **do not lock structures.** Walking into a lair too early is part of the fun, and the bosses are hard enough. Instead, no recipe before Age VI may be made much easier by a Cataclysm drop. That is a check for the Recipe Engineer. If the lead wants locks, a click event can hold back the altars of Ignis and the Leviathan, the tombstone, the necklace, the Dead King's corpse and the End machine. Harbinger, Scylla, Monstrosity and the Void Altar would need more work.

## 4. Elites

All use mobs of installed mods. Signs use what the game already sends to clients: size, equipment, particles and floating block or item displays. So no new model is needed. If one is wanted later, we make it ourselves. Health is a target for the first test. **For damage a hit see section 5**; for the first four the second number below is the older plan. All nine are built and switched on: exact values in `ELITES` of `96b_world_tiers.py`.

| Elite | Base | Tier, place | Sign | Health / hit |
|---|---|---|---|---|
| Slagback | `undead_revamp2:theheavy` | 1, Overworld at night and caves | glowing magma slab on its back, smoke | 160 / 8 |
| Packleader | `undead_revamp2:thebeartamer` with two `thewolf` | 1, forest and taiga | goat horn and banner | 90 / 7 |
| Cinder Herald | `minecraft:blaze` | 2, Nether wastes and basalt | one and a half times the size, ring of slow heavy rods | 80 / 8 |
| Hollow Marshal | `minecraft:wither_skeleton` with three skeletons | 2, fortress | tower shield and banner, lines of light to its guards | 100 / 10 |
| Hexbound Cantor | `irons_spellbooks:necromancer` | 3, Overworld at night | three bone wards circling it | 90 / 14 |
| Unblinking Guardian | `thaumaturge:eldritch_guardian` | 3, Outer Lands | larger, three floating eyes | 140 / 14 |
| Rift Stalker | `legendary_monsters:chorusling` | 4, End | two chorus anchors that glow | 140 / 21 |
| Gale Tyrant | `upfall:duskwing` | 4, Upfall and End sky | large wings with wind trails | 120 / 21 |
| Tide Reaver | `cataclysm:deepling_brute` | 5, deep ocean | ring of coral around the body, trail of bubbles | 180 / 21 |

| Elite | Move one | Move two | Drop | Use today |
|---|---|---|---|---|
| Slagback | **Closed plates:** hits from the front do almost nothing while the slab is dark. It opens after each pour. Walk around it or wait. | **Pour:** after 1.5 s, a line of heat five blocks long burns for 4 s. No blocks change. | Heavy Upgrade, Heavy Tooth | Primordial armor, Chain Sword |
| Packleader | **Horn:** both wolves leap at once. A hit during the wind-up stops the horn. | **Grief:** when a wolf dies, it charges the killer. The order of kills matters. | 2 to 3 Bostrox ingots, Hunter Eye | Bostrox set, homing bullets |
| Cinder Herald | **Rod ring:** arrows and bullets bounce off. A snowball, water bottle or melee hit breaks the ring for 6 s. | **Fall:** it rises, marks the ground and drops there, then lies stunned for 3 s. | 2 Cinder Essence | fire gear, Blaze Gun |
| Hollow Marshal | **Shield line:** it takes no damage while a linked guard stands within 10 blocks. | **Mark:** it marks a player's spot, and one second later all archers shoot at it. | 2 Black Steel ingots | Cursed Eye, black steel tools |
| Hexbound Cantor | **Wards:** the three bones swallow spells, but any weapon breaks them. | **Exchange:** it trades places with one of its dead. The dead one glows first. | Blank Rune, scroll | every rune of Iron's Spells |
| Unblinking Guardian | **Gaze:** a beam grows while it sees you. Break the line of sight to end it. | **Second mouth:** a rift opens behind you and repeats its next shot from there. | Eldritch Eye | Convergence armor infusions |
| Rift Stalker | **Anchors:** it heals and jumps between two anchors until both are broken. Arrows and tridents do nothing to it (its own mod, COMBAT-056). | **Trade:** its bite swaps you with an anchor. Never over the void. | 4 Infected Chorus Fruit, 2 Enderitium gems | chorus gear, Ender Rune |
| Gale Tyrant | **Slipstream:** its wake pulls players and gliders along, and a sharp turn frees you. | **Plume ring:** feathers rain in a ring. The middle is safe. It begins only 30 ticks after another move, so nobody is still being flung (LEAD-068). | 4 Duskwing Plumes | Dusk Glider, incantation |
| Tide Reaver | **Undertow:** it pulls swimmers in, and it is slow and weak out of water. | **Harpoon:** it throws and drags. A shield stops it. | 2 Lacrima | Abyss Eye, Holy Orb |

Rules for drops: every item already exists, none is the only drop of a boss, and each also has another source or gates optional gear only. The Recipe Engineer has checked the drops of the last five (COMBAT-050). Elites give no drop when a machine kills them (`killed by player` condition).

**Thaumaturge champions** are off (`allowChampionMobs = false`). An elite always has a name, a sign and known moves, and it drops the loot bag a champion had.

## 5. Hits to kill and hits to die

**See `EQUIPMENT.md` section 3.** Its goals replace the table that stood here (EQUIPMENT-006, LEAD-036), and elite damage follows EQUIPMENT-007: 13 a hit in Ages II and III, 14 in IV, 21 in V and VI.

## 6. Technical plan: `convergence-src/worldtiers/`

Server side and data driven, in the style of `worldrules`. It adds **no registry entries**, so an older copy of the pack can still join. Elite marks live in the entity's own saved data, and the tier in the world's saved data.

### Classes (`dev.convergence.worldtiers`)

| Class | Task |
|---|---|
| `WorldTiers` | entry point, registers config, events and command |
| `Tiers` | reads the JSON files on reload and checks every id. An unknown mob is logged and skipped. |
| `TierRules` | pure logic without Minecraft classes: deeds to tier, may this mob spawn, may an elite spawn |
| `TierData` | saved data of the Overworld: tier, deeds with date and player, elite cooldowns |
| `Deeds` | listens for kills and advancements, raises the tier, announces it |
| `SpawnGate` | refuses gated mobs, applies the light rule |
| `Elites` | picks, marks, dresses and equips an elite; adds its goals again when it loads |
| `moves/*` | one small goal for each move, chosen by name from the JSON |
| `TierCommand`, `Config` | `/worldtiers`; switches, distances, chances |

### Data (`data/worldtiers/worldtiers/...`, written by our generator)

```json
// tiers/2.json
{"name": "Embers", "deeds": [{"kill": "legendary_monsters:posessed_paladin"}, {"kill": "legendary_monsters:cloud_golem"}]}
// gates/undead_heavy.json
{"entities": ["undead_revamp2:theheavy"], "min_tier": 1, "max_block_light": 0}
// elites/slagback.json
{"base": "undead_revamp2:theheavy", "min_tier": 1, "dimensions": ["minecraft:overworld"], "chance": 0.03,
 "attributes": {"minecraft:generic.max_health": 160, "minecraft:generic.attack_damage": 8},
 "sign": {"display": "minecraft:magma_block", "particle": "minecraft:smoke"},
 "moves": [{"id": "closed_plates", "open_ticks": 100}, {"id": "pour", "windup": 30, "length": 5, "ticks": 80}],
 "loot": "worldtiers:elites/slagback"}
```

### Events (all present in the installed NeoForge 21.1.268)

| Event | Use |
|---|---|
| `MobSpawnEvent.SpawnPlacementCheck` | gate and light rule, for natural and chunk spawns only |
| `FinalizeSpawnEvent` | turn a base mob into an elite |
| `EntityJoinLevelEvent` | add the moves again after loading |
| `LivingDeathEvent` | deeds |
| `LivingIncomingDamageEvent` | plates, wards, shield line |
| `LivingDropsEvent` | elite loot |
| `AddReloadListenerEvent`, `RegisterCommandsEvent`, player login | data, command, message for those who were away |

**Network:** none in the first version. Titles, sounds, particles, equipment and displays are vanilla packets. If the quest book or a screen needs the tier later, one optional packet is enough, as `brassterminal` does it.
**Mixins:** none planned. Only the optional co-op scaling of Cataclysm bosses needs one.
**Open technical risks:** whether each base mob's renderer respects the size attribute and shows equipment; whether displays sit well on GeckoLib models; whether Undead Revamped's hidden spawner mobs pass through the spawn event. Each is a short check in the first test.

### Tests without a window

| Step | Tool | Checks | Needs a game |
|---|---|---|---|
| 1 | small Java main for `TierRules` | early deeds, order, limits, light, set by operator | no |
| 2 | Python check in the generator | every id exists in the installed mods, each deed can be reached, each drop has a use | no |
| 3 | `nexustest/server.py` with console commands | `/worldtiers status`, `set`, and a new `check <mob> <pos>` that prints why a spawn is refused; restart and compare the saved tier | dedicated server |
| 4 | classes `Tiers`, `Elites`, `TrialElites` and `Bosses` of `nexustest`, started by `run.py` on its hidden desktop | kill a deed boss, read the title, spawn each elite, time each wind-up, count hits | hidden game with all mods |
| 5 | a copy of an existing world | starts at tier 0, bases stay as they were | dedicated server |

Steps 3 to 5 wait until the PC has memory for a run. Spawn numbers need a player online, so the goal in 3.2 is measured in step 4.

### As built (steps 1 to 3 and 5)
- `gen/modules/96b_world_tiers.py` writes the data: 7 tiers, 7 gate files with 35 mobs, 11 guest files, 6 advancements. A wrong mob name stops the generator.
- **Guests** are the new mobs of a tier: `data/worldtiers/worldtiers/guests/*.json` with mob, weight, group, biomes, and if needed a structure, open sky, an escort and items it does not drop. They come through `LevelEvent.PotentialSpawns`, so they also work in old chunks.
- `vanilla_rule` in a gate gives a mob ground and darkness as conditions when its own mod has none.
- **Elites:** `elites/*.json`. `Elites` chooses and passes on events, `Elite` is one that is loaded, `Moves` holds the frame of a move and the moves of the first four, `CantorMoves`, `GuardianMoves`, `StalkerMoves`, `TyrantMoves` and `ReaverMoves` those of the others, `MoveClock` the timing. `/worldtiers elite <name> <pos>` calls one, with `check` behind it says why none may come there.
- All nine elites are switched on (COMBAT-055, kept by the lead). The last seven: Packleader and Cinder Herald, see COMBAT-036 to 038, and the five of tiers 3 to 5, see COMBAT-045 to 050. Their test is `nexustest/TrialElites.java`, `--part rift_stalker` takes one. `nexustest/EliteLooks.java` takes pictures of all nine. `nexustest/EliteSpawns.java` checks that each comes by a natural spawn at its tier and not one tier earlier.
- Signs do not ride the mob, they are moved along with it (COMBAT-054). A sign whose block has no model of its own, the Packleader's banner, is an item display (LEAD-067).
- No elite takes Resistance V or more, whatever its base mob gives itself (LEAD-066). Without that, a blocking Slagback could not be hurt.
- Pairs at tier 6 do not exist yet. Rematches need no code of ours.
- `worldtiers/test/boss_loot.py` compares the drops of 19 bosses with what the cake and the Convergence Armor take. Data, commands and switches: `convergence-src/worldtiers/README.md`.
- Test 4: `Tiers`, `Elites`, `TrialElites`, `EliteLooks`, `EliteSpawns` and `Bosses` in `nexustest`, run by the lead; results in `agents/combat.md`. The Harbinger falls to a levitite sword in 52.1 s. Tests 1 and 2: `worldtiers/test/run.sh`. Test 3, `worldtiers/test/server_test.py`, passed on a dedicated server (jar from `f8e3421`), restart included.

### Build order
1. Tiers, deeds, saved data, command, announcement. 2. Gate and light rule. 3. Slagback and Hollow Marshal as a trial. 4. The other elites. 5. Configs of bosses. Rematches, once step 6, are in Cataclysm already.

## 7. Decisions needed

**Answered 2026-12-27**, `DESIGN.md` section 10: 1 yes; 2 yes in principle, values later; 3 yes, together with the elites; 4 yes; 5 yes; 6 later.

1. **Deeds and tier names** in 3.1, above all tier 1 (The Dungeon or the Clogger) and tier 3 (Withered Abomination).
2. **Boss health and damage limits:** decided and set (2.4). Open is only how the fights feel.
3. **Turn off Thaumaturge's champions** once our elites exist? Recommended.
4. **Leave early bosses open** instead of locking structures (3.6)? Recommended.
5. **Move the Dead King and the Hierophant** to Age IV in the quests? Recommended, and tier 4 relies on it.
6. **Cataclysm bosses that scale with the number of players**, by mixin? Useful for the server, but it can break when Cataclysm updates. Recommended for later.

## 8. Not checked

- Triggers of Tyros, the Brass Colossus, the Giant Taintacle and the Greater Crimson Portal.
- Exact chance and loot of Thaumaturge's champions.
- Damage limits of the Fold Warden, Sculksaur and Thaumaturge bosses.
- Drops that a mod gives by code and not by a loot table.
- 84 mobs in the list have no known way to spawn. Many come from rituals (Occultism) or patrols (Immersive Engineering).
- What only play shows: how the fights feel, and how often an elite comes in a normal game.
