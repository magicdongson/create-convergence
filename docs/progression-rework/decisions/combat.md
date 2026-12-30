# Decisions: Combat Designer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 011 were written afterwards, from `COMBAT.md` and `DESIGN.md`.

| No. | Decision | Status |
|---|---|---|
| COMBAT-001 | World tiers: seven, with deeds and names | Active |
| COMBAT-002 | The tier belongs to the world, and early deeds wait | Active |
| COMBAT-003 | Which mobs wait for tier 1 | Active |
| COMBAT-004 | Listed mobs need block light 0 | Active |
| COMBAT-005 | Elites: chance and limits | Replaced by COMBAT-030 |
| COMBAT-006 | Nine elites with two moves each | Proposed |
| COMBAT-007 | Health and damage limits of the Cataclysm bosses | Replaced by COMBAT-026 |
| COMBAT-008 | Thaumaturge's champions go off with our elites | Active |
| COMBAT-009 | Lairs stay open | Active |
| COMBAT-010 | `neocrorines` keeps its weight of 90 | Active |
| COMBAT-011 | The Hunter stops breaking doors | Replaced by COMBAT-034 |
| COMBAT-012 | No registry entries, packets or mixins in `worldtiers` | Active |
| COMBAT-013 | A refused spawn is lost, not given to another mob | Active |
| COMBAT-014 | A structure's own mobs pass the gate | Active |
| COMBAT-015 | Vanilla's rule for mobs without one | Active |
| COMBAT-016 | New mobs of tiers 2 to 5 | Active |
| COMBAT-017 | The mage with guards is a Cultist with two skeletons | Active |
| COMBAT-018 | A walking Citadel Keeper drops no scrap at all | Active |
| COMBAT-019 | The light rule also covers Deeplings | Active |
| COMBAT-020 | Who does a deed | Active |
| COMBAT-021 | Lowering the tier forgets the later deeds | Active |
| COMBAT-022 | Guests vanish in Peaceful | Active |
| COMBAT-023 | Advancements have a page but no toast | Active |
| COMBAT-024 | Tier 4 opens with any maze boss | Active |
| COMBAT-025 | Of the taint swarm only the last one counts | Active |
| COMBAT-026 | Values of EQUIPMENT-011 are in the config | Active |
| COMBAT-027 | Every hit of an elite does a fixed amount | Active |
| COMBAT-028 | Slagback as built | Active |
| COMBAT-029 | Hollow Marshal as built | Active |
| COMBAT-030 | Slagback's chance is 30%, not 3% | Active |
| COMBAT-031 | Safe homes: any bed counts | Active |
| COMBAT-032 | Nothing hits during a wind-up | Active |
| COMBAT-033 | Champions are off, elites carry their loot bag | Active |
| COMBAT-034 | The Hunter stops breaking doors | Active |
| COMBAT-035 | No mob of Undead Revamped breaks doors | Active |
| COMBAT-036 | New elites start on trial, switched off | Active |
| COMBAT-037 | Packleader as built | Proposed |
| COMBAT-038 | Cinder Herald as built, in place of other mobs | Proposed |
| COMBAT-039 | Signs hang by the model, and shine when open | Replaced by COMBAT-041 |
| COMBAT-040 | Hollow Marshal: light blue banner, short lines of light | Active |
| COMBAT-041 | Slagback's slab is a thick block, and sparks show it is open | Active |
| COMBAT-042 | The Cinder Herald's rods shine while the ring is whole | Active |
| COMBAT-043 | Rematches stay as Cataclysm has them | Active |
| COMBAT-044 | Boss rewards are checked against the recipes | Active |
| COMBAT-045 | Five more elites are written and switched off | Active |
| COMBAT-046 | Values of the five new elites | Proposed |
| COMBAT-047 | Signs of the five new elites | Active |
| COMBAT-048 | The Gale Tyrant hunts every player | Active |
| COMBAT-049 | Anchors of the Rift Stalker are no blocks | Active |
| COMBAT-050 | Drops of the five new elites | Active |
| COMBAT-051 | The Rift Stalker's sign does not ride it | Replaced by COMBAT-054 |
| COMBAT-052 | The Tide Reaver stands still during its moves | Active |
| COMBAT-053 | Elite tests keep the player's limbs whole | Active |
| COMBAT-054 | No elite's sign rides it any more | Active |
| COMBAT-055 | The seven elites on trial are switched on | Active |
| COMBAT-056 | The Rift Stalker stays immune to arrows | Active |
| COMBAT-058 | Better Combat with data of our own for every weapon | lead | Active |
| COMBAT-059 | Wide swings do less to each foe | lead | Active |
| COMBAT-060 | Horses leave players alone | Active |
| COMBAT-061 | A blow without a list of trails no longer stops the game | Active |
| COMBAT-062 | Punchy keeps Better Combat's own blows | Active |
| COMBAT-063 | Punchy leaves hands that another mod draws | Active |
| COMBAT-064 | Keys of Punchy | Active |

### COMBAT-001: World tiers: seven, with deeds and names
- Date, status: 2026-12-27, Active
- Decided by: lead (approved, `DESIGN.md` section 10; LEAD-009). Proposed by this agent.
- Choice: Tier 0 Quiet Nights (start), 1 The Dead Wake (`undead_revamp2:thedungeon` or `undead_revamp2:clogger`), 2 Embers (`legendary_monsters:posessed_paladin` or `legendary_monsters:cloud_golem`), 3 The Watched Hour (`legendary_monsters:withered_abomination`), 4 Thin Sky (`thaumaturge:eldritch_hierophant`, `ars_nouveau:wilden_boss` or `irons_spellbooks:dead_king`), 5 The Gauntlet (`legendary_monsters:the_obliterator` or `upfall:fold_warden`), 6 Convergence (`cataclysm:netherite_monstrosity`). Any one deed is enough.
- Why: Each deed is the last fight of the age before, so danger follows the ages and not the clock.
- Instead of: Time or player level: punishes slow players. One deed per tier: forces one mod's path.
- Where: `COMBAT.md` 3.1; `gen/modules/96b_world_tiers.py`, `TIERS`
- To change it: `TIERS`. Quests and the advancements `worldtiers:tier_1` to `tier_6` depend on the numbers.

### COMBAT-002: The tier belongs to the world, and early deeds wait
- Date, status: 2026-12-27, Active
- Decided by: lead (with the design, LEAD-009). Proposed by this agent.
- Choice: The tier is the highest one whose deeds, and those of all tiers before, are done. It only rises; an operator's `set` is the only way down. Existing worlds start at 0. No mob gets more health because the tier rises.
- Why: One strong friend cannot push a young world from 1 to 5, but the deed is not lost.
- Instead of: A tier for each player: two players in one place would need two sets of mobs.
- Where: `COMBAT.md` 3.1, 3.5; `TierRules.climb`
- To change it: `TierRules.climb` and its test.

### COMBAT-003: Which mobs wait for tier 1
- Date, status: 2026-12-27, Active
- Decided by: lead (with the design). List by this agent.
- Choice: `undead_revamp2`: `theheavy`, `thehunter`, `bomber`, `thebeartamer`, `thewolf`, `thehorrors`, `thehorrorsdecoys`, `thepregnant`, `bigsucker`, `invisiimmortal`, `slaveman`; also `irons_spellbooks:necromancer` and `cataclysm:amethyst_crab`.
- Why: Heavy 120 health, Pregnant 100, Big Sucker hits for 10, Horrors for 12, all possible in the first night. They are about 63 of 682 parts of the surface weight (9%). Source: `combat/mobs.tsv`.
- Instead of: Lower their weight: they would still come in the first night.
- Where: `GATES` in `96b_world_tiers.py`
- To change it: `GATES`.

### COMBAT-004: Listed mobs need block light 0
- Date, status: 2026-12-27, Active
- Decided by: lead (with the design). Proposed by this agent.
- Choice: In the wild every listed mob needs block light 0, at every tier. All 25 Undead Revamped mobs with a wild spawn are listed.
- Why: They spawn at light 7 or less, so a base that is safe from vanilla monsters is not safe from them.
- Instead of: Light 7 as today: lit bases stay unsafe.
- Where: `COMBAT.md` 3.3; `max_block_light` in `GATES`; config `light_rule`
- To change it: `light_rule = false`, or the number per group. A farm for these mobs in dim light stops working.

### COMBAT-005: Elites: chance and limits
- Date, status: 2026-12-27, Replaced by COMBAT-030 for the chance of the Slagback, else Active
- Decided by: this agent. A first guess, to be measured.
- Choice: 3% of spawns of the base mob; one living elite within 128 blocks; 10 minutes between two near the same player; block light 0 also at four points 6 blocks away; not within 64 blocks of a bed or 128 of the world spawn; none near a player in their first hour. Goal: one per player in 40 minutes of night or caving.
- Why: Rare enough to be an event. No measurement behind the numbers.
- Instead of: A fixed timer: predictable, and it ignores where players are.
- Where: `COMBAT.md` 3.2, 3.3. Not built.
- To change it: `COMBAT.md`, later the elite files.

### COMBAT-006: Nine elites with two moves each
- Date, status: 2026-12-27, Proposed
- Decided by: this agent. The lead approved elites in principle, not each number.
- Choice: Slagback (`undead_revamp2:theheavy`, 160 health / 8 damage), Packleader (`thebeartamer`, 90/7), Cinder Herald (`minecraft:blaze`, 80/8), Hollow Marshal (`minecraft:wither_skeleton`, 100/10), Hexbound Cantor (`irons_spellbooks:necromancer`, 90), Unblinking Guardian (`thaumaturge:eldritch_guardian`, 140/10), Rift Stalker (`legendary_monsters:chorusling`, 140/10), Gale Tyrant (`upfall:duskwing`, 120/10), Tide Reaver (`cataclysm:deepling_brute`, 180/14). A wind-up of at least one second, no broken blocks.
- Why: New danger from moves that can be learned, not from bigger numbers.
- Instead of: Random bonuses as Thaumaturge's champions have: cannot be read before they hit.
- Where: `COMBAT.md` section 4. Not built.
- To change it: `COMBAT.md` section 4. Drops need the Recipe Engineer's view.

### COMBAT-007: Health and damage limits of the Cataclysm bosses
- Date, status: 2026-12-27, Replaced by COMBAT-026
- Decided by: lead for the principle (LEAD-010), this agent for the numbers
- Choice: Health / hit limit / limit per second: Harbinger 390/22/16, Leviathan 440/22/18, Ignis 495/24/20, Maledictus 504/24/20, Scylla 546/26/22, Ender Guardian 533/28/24, Ancient Remnant 675/28/26, Netherite Monstrosity 840/32/30.
- Why: Today the best weapon saves almost no time. The values are a first guess from four assumed weapons (8, 11, 17, 25 damage).
- Instead of: Remove the limits: strong gear would end a boss in seconds.
- Where: `COMBAT.md` 2.4. No config changed.
- To change it: `cataclysm-common.toml`, after `EQUIPMENT.md` and a test in the game.

### COMBAT-008: Thaumaturge's champions go off with our elites
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-011). Proposed by this agent.
- Choice: `allowChampionMobs = false` in the same change that brings the elites, and another source for the loot bags.
- Why: Two systems of special mobs would confuse, and theirs shows no warning.
- Instead of: Now: the loot bags would have no source.
- Where: `DESIGN.md` section 10. Not done yet.
- To change it: That config value.

### COMBAT-009: Lairs stay open
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-008). Proposed by this agent.
- Choice: No structure is locked by tier. The gate does not touch spawners, structures, summons or commands.
- Why: Finding a lair too early is part of the fun, and the bosses are hard enough.
- Instead of: Locks on altars: works for some bosses only.
- Where: `COMBAT.md` 3.6; `SpawnGate.wild`
- To change it: A click event for the altars, see `COMBAT.md` 3.6.

### COMBAT-010: `neocrorines` keeps its weight of 90
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The spawn weight stays, although most tries fail.
- Why: It uses up about 13% of the monster picks on the surface. Removing it would add mobs, and the user asked for slightly fewer.
- Instead of: Remove it: more mobs.
- Where: `COMBAT.md` section 1. Nothing changed.
- To change it: A biome modifier in `96_spawns.py`.

### COMBAT-011: The Hunter stops breaking doors
- Date, status: 2026-12-27, Replaced by COMBAT-034
- Decided by: this agent
- Choice: `Allows hunter to destroy fence or doors = false` in `minecraft/config/Undead_mobs.toml`.
- Why: Safe bases, `COMBAT.md` 3.3. It was not part of this build order, so the file is unchanged.
- Instead of: Leave it: a fence is no protection from tier 1 on.
- Where: `Undead_mobs.toml`, group `hunter`. Not changed yet.
- To change it: That line.

### COMBAT-012: No registry entries, packets or mixins in `worldtiers`
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Titles, chat and sound are vanilla. The tier is saved in `data/worldtiers.dat` of the Overworld, the mark of a guest in the mob's own data.
- Why: A client with an older copy of the pack should still be able to join. Not tested.
- Instead of: Own packets for a nicer screen: not needed now.
- Where: `convergence-src/worldtiers/`
- To change it: Add an optional packet as `brassterminal` does.

### COMBAT-013: A refused spawn is lost, not given to another mob
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The gate answers `FAIL` in `MobSpawnEvent.SpawnPlacementCheck`. The mob stays in the list of choices.
- Why: Tier 0 becomes calmer, which fits the user's wish for slightly fewer mobs.
- Instead of: Take it out of the list: every other mob would become more common.
- Where: `SpawnGate.check`
- To change it: Move the test to `LevelEvent.PotentialSpawns`.

### COMBAT-014: A structure's own mobs pass the gate
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: If a structure at the place names the mob in its own spawn list, tier and light do not count. Example: the necromancers of the catacombs.
- Why: Follows from open lairs (COMBAT-009). Such mobs spawn as natural ones, so they had to be told apart.
- Instead of: Hold them back: empty lairs at tier 0.
- Where: `SpawnGate.lair`
- To change it: Remove the call in `SpawnGate.check`.

### COMBAT-015: Vanilla's rule for mobs without one
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `cataclysm:draugr`, `irons_spellbooks:citadel_keeper` and `irons_spellbooks:cultist` need solid ground and vanilla darkness (`vanilla_rule`). This stays on when `hold_back_mobs` is off.
- Why: No spawn rule for them was found in their jars, and the game's default allows any place, also in the air and by day.
- Instead of: Trust the default: Draugr falling from the sky at noon.
- Where: `TierRules.judge`, `GATES`
- To change it: `GATES`.

### COMBAT-016: New mobs of tiers 2 to 5
- Date, status: 2026-12-27, Active
- Decided by: this agent for mobs, weights and groups (first guesses, not measured); lead for the places (W11)
- Choice: Weight and group. Tier 2: `minecraft:blaze` 6, 3-5 in fortresses; `minecraft:skeleton` 25, 4-6 and `irons_spellbooks:citadel_keeper` 1, 1 in `minecraft:soul_sand_valley`, `betternether:soul_plain`, `betternether:bone_reef`. Tier 3: `irons_spellbooks:cultist` 4, 1 under open sky in the Overworld; `thaumaturge:eldritch_guardian` 1, 1-2 in `thaumaturge:eldritch`. Tier 4: `legendary_monsters:chorusling` 5, 2-3; `upfall:cragmaw` 5, 2-3; `upfall:duskwing` 3, 1-2. Tier 5: `cataclysm:draugr` 30, 2-3 in `#c:is_snowy`; `cataclysm:koboleton` 30, 2-4 in `#c:is_desert`; `cataclysm:deepling` 30, 1-2 in deep oceans.
- Why: Weights stand beside about 540 of a surface biome. Cataclysm lets 1 in 30 Deeplings through, so 30 counts as 1. The limit on living monsters does not change. Vanilla also limits skeletons in the soul sand valley itself (`spawn_costs`), so little changes there. Blazes and not Wither Skeletons, because more skulls would mean more Nether Stars.
- Instead of: Biome modifiers: they cannot depend on a tier.
- Where: `GUESTS` in `96b_world_tiers.py`; `SpawnGate.choice`
- To change it: `GUESTS`, then a new data pack. All at once: config `new_mobs`.

### COMBAT-017: The mage with guards is a Cultist with two skeletons
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `irons_spellbooks:cultist` (60 health) and two `minecraft:skeleton`, from tier 3.
- Why: In the code it looks for players and has no goal against villagers. Players with blood spell power of 1.15 or more are left alone. The Pyromancer and Cryomancer wait until they are angry.
- Instead of: Archevoker: also looks for players only, but it calls Vexes, which is much for a first mage. With Vindicators as guards, villages would be in danger.
- Where: `night_cultist` in `GUESTS`
- To change it: `GUESTS`. Whether skeleton arrows start a fight among them is not tested.

### COMBAT-018: A walking Citadel Keeper drops no scrap at all
- Date, status: 2026-12-27, Active
- Decided by: lead for `farmers_spell:decrepit_scrap` (W12), this agent for `minecraft:netherite_scrap`
- Choice: Both items are taken out of the drops of keepers that came as guests. Keepers from spawners keep them.
- Why: His own table gives netherite scrap at 12.5% for a player's kill, which is the same way around the gate as W12.
- Instead of: Only the decrepit scrap: the shortcut would stay.
- Where: `no_drops` of `walking_keeper`; `SpawnGate.drops`
- To change it: `no_drops`.

### COMBAT-019: The light rule also covers Deeplings
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Five Deepling kinds need block light 0 in the wild, at every tier. Their lairs are free (COMBAT-014).
- Why: Their own rule asks for water only, so they would come into lit harbours and underwater bases.
- Instead of: No rule: contradicts safe bases.
- Where: `deeplings` in `GATES`
- To change it: `GATES`.

### COMBAT-020: Who does a deed
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The player who gets the kill. If nobody does, the nearest player within 64 blocks. Machines alone and `FakePlayer` do not count.
- Why: A summoned creature may strike last, and a farm should not raise the tier.
- Instead of: Direct kills only: unfair to summoners.
- Where: `Deeds.killer`; config `witness_distance`
- To change it: `witness_distance = 0` turns the second case off.

### COMBAT-021: Lowering the tier forgets the later deeds
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `/worldtiers set N` below the present tier removes the deeds of all tiers above N. `deed remove` leaves the tier.
- Why: Otherwise the next deed would bring the old tier straight back.
- Instead of: Keep them: `set` would undo itself.
- Where: `TierRules.keep`
- To change it: `TierCommand.set`.

### COMBAT-022: Guests vanish in Peaceful
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Mobs that came as guests are removed in Peaceful, unless they have a name tag.
- Why: Several mods keep their monsters in Peaceful. That fits a lair, not a visitor.
- Instead of: Leave them: hostile mobs in Peaceful.
- Where: `SpawnGate.peace`
- To change it: Remove that method.

### COMBAT-023: Advancements have a page but no toast
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `worldtiers:tier_1` to `tier_6` show on their own advancement page, without toast or chat line. The mod gives them, at login up to the world's tier.
- Why: The mod already shows a title and a chat line. The quest book needs the advancement.
- Instead of: Hidden ones without a name: may show badly in the quest book (not checked).
- Where: `96b_world_tiers.py`, `build`
- To change it: `show_toast`, `announce_to_chat` there.

### COMBAT-024: Tier 4 opens with any maze boss
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-041). Names read by this agent.
- Choice: Deeds beside `ars_nouveau:wilden_boss` and `irons_spellbooks:dead_king`: `thaumaturge:eldritch_hierophant`, `thaumaturge:eldritch_warden`, `thaumaturge:eldritch_golem`, `thaumaturge:cultist_portal_greater`, `thaumaturge:taintacle_giant`. Extends COMBAT-001.
- Why: These are the five encounters in `thaumaturge/labyrinth/eldritch.json` of Thaumaturge 1.1.1.
- Instead of: Only the Hierophant: one maze in eight.
- Where: `MAZE` in `96b_world_tiers.py`; `check_data.py` compares it with the jar
- To change it: `MAZE`.

### COMBAT-025: Of the taint swarm only the last one counts
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `thaumaturge:taintacle_giant` is a deed only if no other one lives within 64 blocks (`last` in the tier's file).
- Why: Three or more appear at once, so the first kill does not end the maze.
- Instead of: Each kill: tier 4 for a third of a fight.
- Where: `SWARMS` in `96b_world_tiers.py`; `Deeds.others`
- To change it: `SWARMS`.

### COMBAT-026: Values of EQUIPMENT-011 are in the config
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-037)
- Choice: Multiplier, hit limit, limit per second: Harbinger 1.8, 24, 24; Leviathan 2.0, 24, 24; Ignis 1.8, 24, 24; Maledictus 2.0, 26, 26; Scylla 2.0, 28, 26; Ender Guardian 1.4, 32, 26; Ancient Remnant 1.8, 30, 28; Netherite Monstrosity 1.6, 32, 30.
- Why: Replaces COMBAT-007. A script set them and compared them with `equipment/cataclysm-limits.tsv`.
- Instead of: COMBAT-007: four bosses in 30 seconds.
- Where: `minecraft/config/cataclysm-common.toml`
- To change it: That file, `health_multiplier` first. Not tested in a game.

### COMBAT-027: Every hit of an elite does a fixed amount
- Date, status: 2026-12-27, Active
- Decided by: lead for 13 (LEAD-036), this agent for the way
- Choice: Slagback and Hollow Marshal hit for 13 on Normal, 7.5 on Easy, 19.5 on Hard. The number replaces what the mob, its weapon and its own mod work out.
- Why: The Heavy adds 3 when it holds a stone, a Wither Skeleton adds its sword. A fixed number is the one the Equipment Designer calculated with.
- Instead of: Set the attack attribute: weapon and stone come on top.
- Where: `hit` in `ELITES`; `Elites.damage`
- To change it: `hit`.

### COMBAT-028: Slagback as built
- Date, status: 2026-12-27, Active
- Decided by: this agent (trial, first guesses)
- Choice: 160 health. Hits from the front do 20% until a pour opens the plates for 5 s. Pour: wind-up 1.5 s, five blocks long, 4 s, 4 fire damage each half second, 8 s rest. The heat ends at the first wall and changes no block. Sign: a slab of polished blackstone on the back that becomes magma when open. Drops: 1 `undead_revamp2:heavyupgrade`, 1 to 2 `undead_revamp2:heavytooth`, one loot bag.
- Why: Follows `COMBAT.md` 4. Fire Resistance helps against the pour, which is a fair answer to it.
- Instead of: -
- Where: `slagback` in `ELITES`; `Moves.ClosedPlates`, `Moves.Pour`
- To change it: `ELITES`.

### COMBAT-029: Hollow Marshal as built
- Date, status: 2026-12-27, Active
- Decided by: this agent (trial, first guesses)
- Choice: 100 health, 1.15 times the size, banner, shield, three `minecraft:skeleton` guards. No damage while a guard stands within 10 blocks. Mark: wind-up 1.5 s, then each guard shoots at the marked spot for 7. Drops: 2 `cataclysm:black_steel_ingot`, one loot bag.
- Why: Only fortresses have Wither Skeletons, so it comes only there, not in the soul sand valley as planned.
- Instead of: Wither Skeletons in the valley: more skulls, so more Nether Stars.
- Where: `hollow_marshal` in `ELITES`; `Moves.ShieldLine`, `Moves.Mark`
- To change it: `ELITES`.

### COMBAT-030: Slagback's chance is 30%, not 3%
- Date, status: 2026-12-27, Active
- Decided by: this agent. A guess, not measured.
- Choice: 30% of Heavies in the wild, 3% of Wither Skeletons. The other limits of COMBAT-005 stay and are built.
- Why: Heavies are 2 of 682 parts of the surface weight. 3% of that would mean almost never. The ten minutes between two elites keep it rare.
- Instead of: 3% for all.
- Where: `chance` in `ELITES`; config `elite_chance` multiplies all
- To change it: `chance`.

### COMBAT-031: Safe homes: any bed counts
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: No elite within 64 blocks of any bed or a player's respawn point, not only an online player's bed.
- Why: The homes of players who are away are safe too, and so are most villages.
- Instead of: Only beds of players online: a base could be visited while its owner is away.
- Where: `Elites.refusal`
- To change it: `FROM_BED`.

### COMBAT-032: Nothing hits during a wind-up
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: While an elite winds up, it stands still and its own hits do nothing. The shortest wind-up is 20 ticks, also when a file asks for less.
- Why: The wind-up is the moment to read the move. The Heavy strikes by its own code, outside the game's goals, so it had to be stopped at the hit. It may still throw a player up.
- Instead of: Stop its code by its own data fields: unclear side effects.
- Where: `Elites.damage`, `MoveClock.SHORTEST`
- To change it: There.

### COMBAT-033: Champions are off, elites carry their loot bag
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-011) for off, this agent for the source
- Choice: `allowChampionMobs = false`. Each elite killed by a player rolls `thaumaturge:gameplay/champion_bag`, the same table as before. Fulfils COMBAT-008.
- Why: Same bag, same odds, no new item. Bags become rarer, because elites are rarer than champions were. Chests, the Cultist Leader and the maze bosses still give bags. The switch also stops the 15% champions among the maze's guardians.
- Instead of: Put bags on common mobs: they would become common.
- Where: `thaumaturge-common.toml`; `BAG` in `96b_world_tiers.py`
- To change it: `BAG`.

### COMBAT-034: The Hunter stops breaking doors
- Date, status: 2026-12-27, Active
- Decided by: lead (build order of 2026-12-27)
- Choice: `Allows hunter to destroy fence or doors = false`. Fulfils COMBAT-011.
- Why: Safe bases.
- Instead of: -
- Where: `minecraft/config/Undead_mobs.toml`
- To change it: That line.

### COMBAT-035: No mob of Undead Revamped breaks doors
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-046), on this agent's advice
- Choice: A switch in `worldtiers` takes door breaking from every mob of the mod.
- Why: 13 of its mobs break doors on every difficulty (`registerGoals` in the jar of Undead Revamped). The switch of COMBAT-034 covers only the Hunter's own way. DESIGN wants bases to stay liveable.
- Instead of: Leave it as the mod does it; then only an iron door keeps them out.
- Where: `Elites.join`; config `undead_break_doors`
- To change it: `undead_break_doors = true`.
- Checked in the code: The mod gives 13 mobs `BreakDoorGoal`, but never lets their paths lead through a closed door (`setCanOpenDoors` is set only for the Slaveman, which opens doors). So they rarely get to break one, and without the goal their paths are the same: round to an open way, or as near as they can get. My first message made them sound worse than they are. Vanilla zombies are not touched.
- Test: `nexustest/Doors.java`, not run.

### COMBAT-036: New elites start on trial, switched off
- Date, status: 2026-12-27, Active
- Decided by: lead asked for it, this agent for the way
- Choice: Packleader and Cinder Herald have `trial` in their file and come only with `trial_elites = true`. `/worldtiers elite` calls them always, so they can be tested.
- Why: They wait until Slagback and Hollow Marshal pass.
- Instead of: A chance of 0: then the real chance would have to be remembered elsewhere.
- Where: `trial` in `ELITES` of `96b_world_tiers.py`; config `trial_elites`
- To change it: Take `trial=True` away to let one in for good.

### COMBAT-037: Packleader as built
- Date, status: 2026-12-27, Proposed
- Decided by: this agent (first guesses)
- Choice: 90 health, hit 13, two `undead_revamp2:thewolf`, 30% of Bear Tamers in forest and taiga. Horn: wind-up 1.5 s, both wolves leap for 7 each; any hit by a player breaks it off. Grief: when a wolf dies, wind-up 1.25 s, then it runs in a straight line at the killer. Sign: a red banner on its back. Drops: 2 to 3 Bostrox ingots, 1 Hunter Eye, one loot bag.
- Why: Bear Tamers are 4 of 682 parts of the surface weight, as rare as Heavies. The line is set when it starts to run, so a step aside is enough.
- Instead of: A charge that follows the player: no answer but running.
- Where: `packleader` in `ELITES`; `Moves.Horn`, `Moves.Grief`
- To change it: `ELITES`.

### COMBAT-038: Cinder Herald as built, in place of other mobs
- Date, status: 2026-12-27, Proposed
- Decided by: this agent (first guesses)
- Choice: 80 health, hit 13, one and a half times the size, four rods that turn around it. Anything thrown or shot bounces off, spells that fly too; a snowball, a water bottle or a blow scatters the rods for 6 s. Fall: wind-up 1.5 s, drops on the marked spot, then lies stunned for about 3 s. Drops: 2 Cinder Essence, one loot bag. It takes the place of 1% of Zombified Piglins and Magma Cubes, and of 3% of Blazes.
- Why: Blazes live only in fortresses, but the plan has it in the open Nether. Taking a place adds no mob to the count.
- Instead of: Blazes as a new spawn in the open Nether: more Blaze Rods for everyone.
- Where: `cinder_herald` and `instead_of` in `ELITES`; `Elites.choose`; `Moves.RodRing`, `Moves.Fall`
- To change it: `ELITES`.

### COMBAT-039: Signs hang by the model, and shine when open
- Date, status: 2026-12-27, Replaced by COMBAT-041 for the size of the slab, else Active
- Decided by: lead gave the order, values from the Visual Designer, recalculated by this agent
- Choice: Slagback's slab: 0.8 wide and high, 0.3 thick, its middle 1.35 above the feet and 0.8 behind the middle of the body. Open, it shines at full light. `size`, `height` and `behind` are given for every sign. Changes the sign of COMBAT-028.
- Why: The model of the Heavy is drawn 1.45 times as large as its file, and its back is at up to 0.8 blocks in rest. The old slab was mostly inside. By model and animations the new one shows fully at rest, idle, walking and running. In its swings the body moves away from it.
- Instead of: Keep the hitbox as the measure: it says little about these mobs.
- Where: `sign` in `ELITES`; `Elite.hang`, `Elite.paint`
- To change it: `sign` in `ELITES`. Not seen in a game.

### COMBAT-040: Hollow Marshal: light blue banner, short lines of light
- Date, status: 2026-12-27, Active
- Decided by: lead for the banner (LEAD-049), this agent for the lines on the Visual Designer's advice
- Choice: `minecraft:light_blue_banner` instead of black. The lines to its guards are pale dust, which is gone after 0.4 to 2 seconds. Changes the look of COMBAT-029.
- Why: The sparks of end rods last three seconds and would hang behind the mobs when they move.
- Instead of: Fewer sparks: then the line has gaps.
- Where: `hollow_marshal` in `ELITES`; `Moves.ShieldLine`
- To change it: There.

### COMBAT-041: Slagback's slab is a thick block, and sparks show it is open
- Date, status: 2026-12-27, Active
- Decided by: this agent, values and advice from the Visual Designer
- Choice: 0.8 blocks in every direction, from 0.15 to 0.95 behind the middle of the body. While it is open, a lava spark rises above the shoulders every half second.
- Why: It leans forward when it runs, and the thin slab would hang free behind it. It faces whom it fights, so a lone player often cannot see its back.
- Instead of: The thin slab of COMBAT-039.
- Where: `slagback` in `ELITES`; `Moves.ClosedPlates`
- To change it: `sign` in `ELITES`. Not seen in a game.

### COMBAT-042: The Cinder Herald's rods shine while the ring is whole
- Date, status: 2026-12-27, Active
- Decided by: this agent, on the Visual Designer's advice
- Choice: `"shine": "closed"` in its sign. Other signs shine while open. Adds to COMBAT-038.
- Why: A Blaze is always drawn at full light, but blocks that ride along take the light of the place. In a dark fortress the ring would be nearly black, and it is what the player has to read.
- Instead of: A brighter block: still dark in the dark.
- Where: `cinder_herald` in `ELITES`; `Elite.paint`
- To change it: `shine` in `ELITES`. Not seen in a game.

### COMBAT-043: Rematches stay as Cataclysm has them
- Date, status: 2026-12-27, Active
- Decided by: this agent, on a finding of the Progression Architect
- Choice: No code for rematches. Build step 6 is dropped. They are open from the first win, not from tier 6.
- Why: Five bosses leave a Boss Respawner that takes their eye, two want their wake item again, one has a waiting time. The armor needs up to four wins over a boss, so holding them back until tier 6 would only make players wait.
- Instead of: Own rematches at tier 6: a second system beside the one that is there.
- Where: `respawner` of each boss in `cataclysm-common.toml`
- To change it: COMBAT.md 3.1. Read in the class files, not seen in a game.

### COMBAT-044: Boss rewards are checked against the recipes
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the Progression Architect
- Choice: A static check counts what one full set of the armor takes, back through the recipes, and what each boss gives for certain.
- Why: A trophy with a chance would block the last age by bad luck, and a changed recipe can raise the need unseen.
- Instead of: A test in the game: slow, and it cannot prove that a drop is certain.
- Where: `worldtiers/test/boss_loot.py`
- To change it: the table `BOSSES` in it

### COMBAT-045: Five more elites are written and switched off
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the lead (LEAD-058)
- Choice: Hexbound Cantor, Unblinking Guardian, Rift Stalker, Gale Tyrant and Tide Reaver, `trial: true`. Each has its moves in a file of its own; the shared code only got hooks that every elite may use.
- Why: One test run can cover them once the first two elites have passed. A fault in the shared code is repaired in one place, a fault in a move touches one elite.
- Instead of: All moves in `Moves.java`: it would have doubled, and five elites would share one file.
- Where: `CantorMoves`, `GuardianMoves`, `StalkerMoves`, `TyrantMoves`, `ReaverMoves`; `ELITES` in `96b_world_tiers.py`
- To change it: `trial` of an elite, or `trial_elites` in the config. Not run in a game.

### COMBAT-046: Values of the five new elites
- Date, status: 2026-12-27, Proposed
- Decided by: this agent
- Choice: Health from COMBAT.md 4. A hit does 14 in Age IV and 21 in V and VI (EQUIPMENT-007). Moves do less than a hit, for they often strike several times: gaze 2, rising to 10; second mouth 10; feathers 8; harpoon 14. Chance 0.03 of the base mob, for the Reaver 0.1 of the rare Brute and 0.03 of a Deepling.
- Why: The older plan of 10 to 14 a hit does not fit the armor of these ages.
- Instead of: The numbers of the first plan.
- Where: `ELITES` in `96b_world_tiers.py`
- To change it: the same table. Guesses until played.

### COMBAT-047: Signs of the five new elites
- Date, status: 2026-12-27, Active
- Decided by: the Visual Designer's numbers, taken over by this agent
- Choice: Bone wards wider out; BetterNether's eye block, tipped so its pupil looks outward; living chorus flowers; no block on the Gale Tyrant, only wind trails; horn coral around the Reaver's body. The place of a sign is set again when the mob's pose changes.
- Why: Calculated from the mods' models. A Deepling lies flat when it swims, so a crown would hang 3 blocks off, and every sign would sink with the lower hitbox.
- Instead of: A coral crown and froglight eyes, as first planned.
- Where: `sign` in `ELITES`; `Elite.paint`
- To change it: `sign` in `ELITES`; `turn` tips a block. Not seen in a game.

### COMBAT-048: The Gale Tyrant hunts every player
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A move gives it a target within 32 blocks that it can see.
- Why: A plain Duskwing only attacks players in sky metal armor and forgets all others at once. The elite would circle and do nothing.
- Instead of: Leave it: most players would never see a move.
- Where: `TyrantMoves.Hunt`
- To change it: the move `hunt` in `ELITES`

### COMBAT-049: Anchors of the Rift Stalker are no blocks
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Each is a floating block with a box that can be hit. One blow breaks it for good. They stand on firm ground only, are not saved, and vanish with the elite or ten seconds after the fight. Trade works only between two places with ground.
- Why: No elite places blocks, and nobody may land over the void or lose items there.
- Instead of: Real chorus flowers: they would stay behind and could be harvested.
- Where: `StalkerMoves`, `Elite.prop`
- To change it: `anchors` in `ELITES`

### COMBAT-050: Drops of the five new elites
- Date, status: 2026-12-27, Active
- Decided by: the Recipe Engineer checked them, asked by this agent
- Choice: As in COMBAT.md 4, each with the champion bag. The scroll holds a random spell no better than a plain Necromancer's.
- Why: None opens a gate early or makes a recipe too cheap. The Eldritch Eye is fine because this elite lives only in the Outer Lands, so it stays at one.
- Instead of: Only one Lacrima: possible later if players should search longer.
- Where: `loot` in `ELITES`
- To change it: the same. The tool `gates` needs an exception, see `agents/combat.md`.

### COMBAT-051: The Rift Stalker's sign does not ride it
- Date, status: 2026-12-27, Replaced by COMBAT-054
- Decided by: this agent, after the first game run
- Choice: `"rides": false` in its sign: the flowers are moved along every tick instead of riding.
- Why: Mobs of Legendary Monsters refuse all damage while anything rides them (`IAnimatedMonster.hurt`), so the elite could not be killed.
- Instead of: A mixin into the other mod: more than needed.
- Where: `Elite.hang`, `Elite.tick`; `rift_stalker` in `ELITES`
- To change it: `rides` in the sign. Every later elite from Legendary Monsters needs it too. Not run again in a game.

### COMBAT-052: The Tide Reaver stands still during its moves
- Date, status: 2026-12-27, Active
- Decided by: this agent, after the first game run
- Choice: Undertow and Harpoon hold it in place from the wind-up on.
- Why: A Brute's own throw flings it at its prey in the water, also after a wind-up began. Then there is nothing left to pull, and the player cannot read the move. That this is why the undertow pulled nobody in the test is likely, not proved.
- Instead of: A stronger pull: it would not help if the Reaver is already beside its prey.
- Where: `Moves.stay`, `ReaverMoves`
- To change it: the calls of `Moves.stay`

### COMBAT-053: Elite tests keep the player's limbs whole
- Date, status: 2026-12-27, Active
- Decided by: this agent, after the second game run
- Choice: `nexustest/Elites.arena` heals all limbs every tick. The planned numbers of all moves stay as they are; no elite was changed.
- Why: The feathers did 16 instead of 8 and the harpoon 28 instead of 14, because Legendary Survival Overhaul's Vulnerability was on the test player (badly hurt chest). Its text says 20% more damage, its code doubles: `CommonNeoForgeEvents.onEntityHurt` computes amount x (1 + 0.2 x level + 1). It is not the head shot: that rule counts projectiles only and works in a later event, and both moves are melee damage of the elite. Read in the code; the test now also writes down a hit on a broken chest, not run yet.
- Instead of: A helmet for the test player: it would change nothing. Lower numbers for the two moves: wrong for every player with a whole chest.
- Where: `Elites.heal`, `TrialElites.brokenChest`; log `testrun/trial-game.log`
- To change it: `Elites.whole`. What the rule does to players is the lead's choice (LEAD-064 counts on 20%).

### COMBAT-054: No elite's sign rides it any more
- Date, status: 2026-12-27, Active; the Packleader's banner needed LEAD-067 as well
- Decided by: this agent, after looking at the pictures of the fifth build
- Choice: All signs are block displays of their own, set to the elite's place every tick and hung anew when it is loaded. `rides` is gone from the data. This replaces COMBAT-051.
- Why: In the pictures of `EliteLooks` the Packleader's banner was not to be seen, the Slagback's open block floated over its head, and the swimming Reaver had no corals. The signs that did not ride (Rift Stalker) were right. That riding is the cause is likely, not proved: on the server the riders had the planned places.
- Instead of: Other heights for the three: they would hide the cause, and a rider's place depends on the pose of each mob.
- Where: `Elite.hang`, `Elite.tick`, `Elite.gone`; `EliteLooks.drawn` compares what the player's side of the game has with the elite's file
- To change it: `Elite.hang`. Not run in a game yet.

### COMBAT-055: The seven elites on trial are switched on
- Date, status: 2026-12-27, Active: the lead kept it (`538b815`)
- Decided by: this agent proposes it, asked by the lead to prepare it; the lead decides after a clean run
- Choice: `trial=True` is taken out of Packleader, Cinder Herald, Hexbound Cantor, Unblinking Guardian, Rift Stalker, Gale Tyrant and Tide Reaver in `ELITES`. The switch `trial_elites` stays for later elites.
- Why: All their moves, wind-ups and drops passed in the game but for the two doubled hits (COMBAT-053). Their loot now counts as a source: `undead_revamp2:bostroxingot`, `irons_spellbooks:cinder_essence`, `cataclysm:lacrima` in the renewables matrix.
- Instead of: `trial_elites = true` in the config: every existing config file would keep `false`.
- Where: `96b_world_tiers.py`, `renewables.json`, `RENEWABLES-MATRIX.md`, `RECIPE-EXPORT.md`; one commit of its own
- To change it: Revert that commit, or give a single elite `trial=True` again and run `renewables_matrix.py --build ... --fix`.

### COMBAT-056: The Rift Stalker stays immune to arrows
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the lead to look for immune base mobs
- Choice: Nothing is changed. `COMBAT.md` now says that arrows and tridents do nothing to it.
- Why: `ChoruslingEntity.hurt` in Legendary Monsters 2.2.4 returns false for every `AbstractArrow` and for trident damage, at all times. A blow always counts, and a blow is needed for its anchors anyway, so nobody is stuck. It is the mob's own trait, which its ordinary kind has as well.
- Instead of: Letting arrows through for the elite only: it would need a mixin into the other mod, and players would learn two rules for one mob.
- Where: `COMBAT.md` 3.1; `agents/combat.md`, section Immune base mobs
- To change it: A mixin on `ChoruslingEntity.hurt`. Not tried in a game.

### COMBAT-057: Crimson patrols wait for tier 2 and day 20
- Date, status: 2026-12-28, Active
- Decided by: the user asked to keep them and to fit day and chance to the pack; the numbers by the lead
- Choice: None at tier 0 and 1 or before day 20. Then 5% at tier 2, 10% at tier 3, 15% from tier 4, for each try, about every ten minutes of the day. Before: 10% from day 5.
- Why: A patrol killed two players eight times on day 5. Its captain (60 health) opens a portal (100 health) that keeps up to four cultists around it. By our own rule the world answers to deeds, so the tier counts first; the day only keeps a fast group from meeting them at once.
- Instead of: A later day alone, which says nothing about gear; the portal taken away, which is the point of the patrol and the cult's only way into the Overworld.
- Where: `PATROLS` in `96b_world_tiers.py`, `SpawnGate.patrol`, `crimsonPatrolChance = 15.0` in `thaumaturge-common.toml`, a line in `qc_tiers.py`
- To change it: Those numbers. The config is the chance at the highest tier; `share` is multiplied with it.

### COMBAT-058: Better Combat with data of our own for every weapon
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: 321 weapons and tools of other mods get a swing by rule, and guessing by name is off. Chorus Scythe, Lush Mace and the Theri Claws keep their own fighting system.
- Why: Guessing gives swings to guns, staffs and wrenches.
- Instead of: The guess of Better Combat.
- Where: `gen/modules/99zy_better_combat.py`, `config/bettercombat/server.json5`
- To change it: A rule or an exception in the module. The build stops when a weapon has none.

### COMBAT-059: Wide swings do less to each foe
- Date, status: 2026-12-28, Active
- Decided by: lead
- Choice: 70% with two foes, 40% with three or more, before Sweeping Edge. Two weapons are 10% faster, and the second one does 85%. Animals, villagers, pets and team mates are only hit when aimed at.
- Why: Fights should not get far easier.
- Instead of: The values of Better Combat: 50% at five foes, 20% faster, 100%.
- Where: `config/bettercombat/server.json5`
- To change it: The same file.

### COMBAT-060: Horses leave players alone
- Date, status: 2026-12-29, Active
- Decided by: user (the rule), combat (how)
- Choice: Horses never hurt a player and never fight for their owner. A ridden charge still hurts monsters.
- Why: The user asked for it. Both switches exist in the mod, and all its horses go through them, also our zebra.
- Instead of: A mixin of our own.
- Where: `config/icys-better-horses.json`: `horse_pvp`, `horse_defend`
- To change it: Set either to "yes".

### COMBAT-061: A blow without a list of trails no longer stops the game
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Our 17 combined weapons get the missing list, and Better Combat also accepts a weapon that has none.
- Why: The game stopped at the first blow of these weapons, because Better Combat expects the list. The second part covers weapons of mods added later.
- Instead of: Only one of the two.
- Where: `combine/tools/attacks.py`, `combine/.../TrailMixin.java`
- To change it: Take the mixin out once Better Combat fixes it.

### COMBAT-062: Punchy keeps Better Combat's own blows
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: The switch "Better Combat" in Punchy stays off, as it is in a new game. During a blow the hand moves as Better Combat says, before and after it as Punchy says.
- Why: Switched on, all weapons get the same few blows, also our combined ones.
- Instead of: Punchy's blows; its extra resource pack, which is another download.
- Where: default of Punchy, no file in the pack
- To change it: Punchy's own menu.

### COMBAT-063: Punchy leaves hands that another mod draws
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: A small mod for players only, `handfit`: Punchy steps aside for guns, wands, the thaumometer, cannons, spears and shields with moves of their own. Also for big models that sat in the player's face: most weapons of Cataclysm and Legendary Monsters, the machine tools of Immersive Engineering, a few of Ars Nouveau. Its sleeves show the armor that Cosmetic Armor shows.
- Why: Punchy draws its hand even when another mod already drew one, so there would be two.
- Instead of: A list of items by hand; leaving these items broken.
- Where: `convergence-src/handfit`
- To change it: A name in `OwnLook.java`, or take the mod out.

### COMBAT-064: Keys of Punchy
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Menu on F8, looking at the item on Alt+Y.
- Why: F8 is its own key. Its other one, I, already opens the skills.
- Instead of: Its defaults.
- Where: `config/nexus-default-keys.txt`
- To change it: The same file, or Controls.

### COMBAT-065: One owner for every blow
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Better Combat owns every normal swing: who is hit, how far, how wide, with one weapon or two. Punchy with `handfit` draws the hands. Fight Club owns only its special moves (charge, pounce, spin, throw, block, bash, the mace's charge), and `weaponarts` the four moves of Create Weaponry. While a special move runs, Better Combat is told to pause.
- Why: Fight Club's own sweep and thrust run for every target of a Better Combat swing, so one swing would hurt twice.
- Instead of: Fight Club for everything (it knows 24 weapons, the pack has 384); leaving out its moves.
- Where: `config/fight_club.toml`: `data_driven_sweeps`, `thrust_penetration`, `dual_wielding`, `longsword_offhand_penalty`, `swing_through_grass` off
- To change it: The same file.

### COMBAT-066: Swords block, a shield stays better
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Holding right click with a sword takes 40% off a blow from the front. Only real swords do it: 39 items that are swords just for the game's code, or have a right click of their own (staffs, clubs, scythes, boss weapons, our combined weapons), do not. What the other hand can use goes first: shield, food, pearl, bow. While sneaking the sword goes first.
- Why: It gives plain swords something that boss weapons do not have. A shield still stops all of a blow. Without the last rule nobody could eat with a sword in the hand.
- Instead of: No sword block; block for everything the game calls a sword.
- Where: `gen/no_block.json`, tag `weaponarts:no_block`, `weaponarts/.../OffHand.java`
- To change it: `sword_blocking` in `config/fight_club.toml`, or the list.

### COMBAT-067: Fight Club's changes to Minecraft
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Off: the anvil limit stays, potions do not stack and have no wait, the shield keeps its half circle, skeletons do not throw daggers. On: shield bash; zombies with longswords, but only from world tier 1 on, and they never drop one.
- Why: The Blaze Forger is the pack's way past the anvil limit. Stacks of 16 potions would make potions, brewing and the bags for them worthless. Bosses hit from the side, so a narrower shield would only hurt. A zombie's diamond longsword would skip an age.
- Instead of: The mod's defaults.
- Where: `config/fight_club.toml`, `weaponarts/.../MobWeaponsMixin.java`
- To change it: The same file; the tier in `MobWeaponsMixin`.

### COMBAT-068: Which weapons of the pack join Fight Club
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: 37 knives pounce but cannot be thrown. Athame and Bone Dagger can also be thrown. Seven two-handed swords without a right click of their own spin: Claymore, both Flamberges, Boreal Blade, Void Sword, Shattered Greatsword, Bostrox Sword. The Ancient Spear charges. Everything else stays with Better Combat alone. All keep their own damage and speed.
- Why: A knife that flies off the cutting board is a nuisance. Boss weapons and staffs already have an ability on the right click.
- Instead of: Fight Club's own tag of all knives, which also takes in a mace, a machete and a sword.
- Where: `gen/modules/99zz_fight_club.py`; every weapon in `additions/combat-weapons.tsv`
- To change it: The lists at the top of the module.

### COMBAT-069: Seven weapons of Fight Club's own stay
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: Longsword in iron, diamond and netherite; spear in stone, iron, diamond and netherite. The other 17 are hidden, without recipe. Iron and diamond ones are made by Deployer and Mechanical Press from Create Weaponry's sword heads and handles, netherite on the smithing table like every other netherite tool, the stone spear by hand.
- Why: The pack had no plain two-handed sword and no plain spear. Its daggers are the knives we already have. Wood, gold, silver and electrum add nothing.
- Instead of: All of them; new heads and patterns for the Spout, which would be the same work twice.
- Where: `gen/modules/99zz_fight_club.py`
- To change it: `OWN` in the module.

### COMBAT-070: Glaive, katana, mace and hammer get a move each
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: On right click, in our mod `weaponarts`. Glaive, Wide Reap: a full circle that pushes back, but the shaft does little to those close by. Katana, Passing Cut: a dash that cuts everyone on the way, then one second in which blows hurt 30% more. Mace, Crack Armor: one heavy blow, the foe loses 30% of its armor for six seconds (big foes 15%), but only one foe, and a miss costs the wait. Hammer, Ground Slam: a wave that lifts and slows, but slow, broken by a hit, and it misses what is in the air. Each has a wait of 5 to 8 seconds, for all weapons of its kind together.
- Why: Fight Club has no type for them, and until now they were only weaker swords.
- Instead of: Calling them longswords and spears.
- Where: `convergence-src/weaponarts`, all numbers in `Art.java`
- To change it: `Art.java`.

### COMBAT-071: Create Weaponry's numbers
- Date, status: 2026-12-29, Active
- Decided by: combat
- Choice: More damage and speed, normal reach. In iron: glaive 8.5 at 1.0 a second, katana 6.5 at 1.6, mace 7 at 1.1, hammer 11 at 0.8. The reach bonus of three blocks becomes 1.25 for the glaive, 0.5 for the katana, 0.25 for the mace. Knockback of the mace 1 instead of 2.
- Why: They dealt 3 to 6 a second in iron, where a sword deals 9.6, and made up for it by hitting from six blocks away, out of reach of every foe.
- Instead of: The earlier decision to leave them.
- Where: `Art.java`
- To change it: `Art.java`.
