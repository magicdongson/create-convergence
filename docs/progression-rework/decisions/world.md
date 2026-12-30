# Decisions: World Designer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 022 were written afterwards, from `DIMENSIONS.md` and the lead's answers. "Lead" means LEAD-020 to LEAD-023 in `decisions/lead.md` and `DESIGN.md` section 11.

| No. | Decision | By | Status |
|---|---|---|---|
| WORLD-001 | Five places count as worlds, three do not | this agent | Active |
| WORLD-002 | Travel by a friend stays | this agent | Active |
| WORLD-003 | Worldgen never changes with a tier | this agent | Active |
| WORLD-004 | The guardian keeps its eye | lead | Active |
| WORLD-005 | No new chert ores | this agent | Active |
| WORLD-006 | W1: Pyromancer Tower loses its blaze rods | lead | Active |
| WORLD-007 | W2: three Pech trades change | lead | Active |
| WORLD-008 | W3: the endermite loses the ender eye | lead | Active |
| WORLD-009 | W4: eldritch eye takes an arcane ingot | this agent | Replaced by LEAD-021 |
| WORLD-010 | W5: two arenas in more biomes | lead | Active |
| WORLD-011 | W6: no Nether Star in seven more tables | lead | Active |
| WORLD-012 | W7: no pearl in eight more tables | lead | Active |
| WORLD-013 | W8: one use for each loose material | this agent | Replaced by WORLD-037 |
| WORLD-014 | W9: lair table in two Nether structures | lead | Active |
| WORLD-015 | W10: quests ask for a beaten maze | lead | Active |
| WORLD-016 | W11: tiers name the pack's biomes too | lead | Active |
| WORLD-017 | W12: a walking Citadel Keeper drops no scrap | lead | Active |
| WORLD-018 | W13: Burning Arena in more biomes, only if needed | lead | Proposed |
| WORLD-019 | W14: no End or Nether metals in vanilla biomes | lead | Active |
| WORLD-020 | W15: the dragon stays optional | lead | Active |
| WORLD-021 | Late or hard side roads stay | this agent | Active |
| WORLD-022 | Two false findings taken out | this agent | Active |
| WORLD-023 | W5 built: biomes by name, not by tag | this agent | Replaced by WORLD-028 |
| WORLD-024 | W5 built: the small sites come along | this agent | Active |
| WORLD-025 | W5 built: terrain fit is left as it is | this agent | Active |
| WORLD-026 | W9 built: the existing lair table, unchanged | this agent | Active |
| WORLD-027 | The debris in the city chest stays for now | this agent | Replaced by WORLD-029 |
| WORLD-028 | Drylands join the pyramid's biomes | lead | Active |
| WORLD-029 | No finished flaming ruby chestplate in the city chest | lead | Active |
| WORLD-030 | Finished gear in the tower and library chests goes too | this agent | Replaced by WORLD-032 |
| WORLD-031 | Aeternium, thallasium and ruby gear in chests stay | this agent | Replaced by WORLD-033 |
| WORLD-032 | Finished gear in tower and library becomes its materials | lead | Active |
| WORLD-033 | Aeternium and cheaper gear in chests stay | lead | Active |
| WORLD-034 | The arena test measures against the mod's own biome | this agent | Replaced by WORLD-041 |
| WORLD-035 | No finished netherite sword in the battleground graves | this agent | Proposed |
| WORLD-036 | Millstones instead of Crushing Wheels in the workshop | this agent | Proposed |
| WORLD-037 | W8 goes to the Recipe Engineer and gets smaller | this agent | Active |
| WORLD-038 | The Upfall should give a part of the Creative Blaze Cake | this agent | Replaced by LEAD-050 |
| WORLD-039 | The Outer Lands stay a choice in Age IV | this agent | Replaced by LEAD-051 |
| WORLD-040 | A maze boss also gives an Upgrade Orb and arcane material | this agent | Proposed |
| WORLD-041 | The arena test counts hanging columns over all sites | lead | Active |
| WORLD-042 | Pyramid and prison twice as dense | lead | Active |
| WORLD-043 | A sickle picks bushes and leaves them standing | user (the wish), this agent (how) | Active |
| WORLD-044 | Fruit trees grow crooked | user (the wish), this agent (how) | Active |
| WORLD-045 | Double doors open together | user (the wish), this agent (how) | Active |
| WORLD-051 | Spectral Hammer breaks ground, not ores | lead | Active |
| WORLD-052 | The summoned horse has a Better Horses body | lead | Active |
| WORLD-053 | Panes leave moving Create parts alone | lead | Active |
| WORLD-054 | Bare branches count as leaves | lead | Active |
| WORLD-055 | Two augments get a new effect under their old id | lead | Active |
| WORLD-058 | The pack list leaves out what mods bring themselves | user (the wish), this agent (how) | Active |
| WORLD-059 | Zip packs get an index of their files | user (the wish), this agent (how) | Active |
| WORLD-060 | Climbing gets faster after a second and a half | user (the wish), this agent (how) | Active |
| WORLD-061 | Ores glow fainter and in their own colour | user (the wish), this agent (how) | Active |
| WORLD-062 | Villages Unbound comes in with modifications | this agent | Active |
| WORLD-063 | The old pool names are renamed while loading | this agent | Active |
| WORLD-064 | Village chests hold village goods | this agent | Active |
| WORLD-065 | No riches in walls, frames and on stands | this agent | Active |
| WORLD-066 | A village needs fitting ground | this agent | Active |
| WORLD-067 | A village stands alone | this agent | Active |
| WORLD-068 | The village on stilts moves to the cold oceans | this agent | Active |
| WORLD-069 | Taiga and jungle villages also in Nature's Spirit's forests | this agent | Active |
| WORLD-070 | As many people as beds, and grown ones | this agent | Active |
| WORLD-071 | Villager trades stay as they are | this agent | Active |

### WORLD-001: Five places count as worlds, three do not
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Overworld, Nether, End, Outer Lands and Upfall get a role. `irons_spellbooks:pocket_dimension`, `create_thaumaturgy:mirror_depth` and the Ars Nouveau planarium do not.
- Why: The three are private rooms or a helper nobody enters.
- Instead of: Giving each a goal or a boss; that needs new content.
- Where: `DIMENSIONS.md` 2, 3.6
- To change it: Text only; quests and guide would follow.

### WORLD-002: Travel by a friend stays
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Waystones, Iron's Portal, the stable warp scroll and the Mirror Gate may cross dimensions.
- Why: Each needs somebody who was there before. None opens a world first.
- Instead of: Blocking travel between dimensions; it would punish groups.
- Where: `DIMENSIONS.md` 2
- To change it: `config/waystones-common.toml` for Waystones. The others were not looked into.

### WORLD-003: Worldgen never changes with a tier
- Date, status: 2026-12-27, Active
- Decided by: this agent, following `COMBAT.md` 3
- Choice: A tier changes spawns only. No ore, structure or biome depends on it.
- Why: Old chunks would never get the change, so two parts of one world would differ.
- Instead of: New ores or structures by tier.
- Where: `DIMENSIONS.md` 4
- To change it: Would need code and a way to change old chunks.

### WORLD-004: The guardian keeps its eye
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-021); recommended by the Progression Architect (B7) and this agent
- Choice: `thaumaturge:entities/eldritch_guardian` still drops `thaumaturge:eldritch_eye`, 5%.
- Why: It is a fight in the open.
- Instead of: Removing the drop. Known cost: an obelisk with three eyes wakes a guardian every 200 ticks, so the fourth eye can be farmed, and the Outer Lands can be entered before Age IV.
- Where: `DIMENSIONS.md` 5.3
- To change it: One loot table.

### WORLD-005: No new chert ores
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Modded metals stay absent from Nature's Spirit chert (13 biomes).
- Why: It would take a new block and texture for each metal. The metals still lie below the chert.
- Instead of: Chert forms of zinc, wolfram, silver and the rest.
- Where: `DIMENSIONS.md` 6
- To change it: New blocks in our mod, ore features, textures from the Visual Designer.

### WORLD-006: W1: Pyromancer Tower loses its blaze rods
- Date, status: 2026-12-27, Active, built by the Recipe Engineer
- Decided by: lead (LEAD-020), on this agent's proposal
- Choice: In `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies` the blaze rod (weight 8 of 28, 15 rolls) becomes `create:cinder_flour`.
- Why: About four rods a chest in the Overworld opened the End without the Nether.
- Instead of: Fewer rods; one is enough to skip the gate.
- Where: `DIMENSIONS.md` 5.1
- To change it: One loot table. Changes 13 and 14 depend on it.

### WORLD-007: W2: three Pech trades change
- Date, status: 2026-12-27, Active, built by the Recipe Engineer
- Decided by: lead (LEAD-020, LEAD-021), on this agent's proposal
- Choice: Forager: blaze rod becomes `create:cinder_flour`, dragon breath becomes `thaumaturge:quicksilver`. Stalker: eldritch eye becomes `minecraft:ender_pearl`.
- Why: They opened the End, end stone and the Outer Lands early.
- Instead of: Moving them to a higher trade tier; that is luck, not an age.
- Where: `DIMENSIONS.md` 5.1 to 5.3
- To change it: `thaumaturge:thaumaturge/pech_trade/forager` and `stalker`. Changes 8 to 10 depend on the breath.

### WORLD-008: W3: the endermite loses the ender eye
- Date, status: 2026-12-27, Active, built by the Recipe Engineer
- Decided by: lead (LEAD-020), on this agent's proposal
- Choice: `occultism:entities/possessed_endermite` drops no `minecraft:ender_eye` (about 5% a kill before).
- Why: Its ritual costs dirt, stone and an egg, so it can be repeated until the End is open.
- Instead of: A dearer ritual.
- Where: `DIMENSIONS.md` 5.1
- To change it: One loot table, the same as change 10.

### WORLD-009: W4: eldritch eye takes an arcane ingot
- Date, status: 2026-12-27, Replaced by LEAD-021
- Decided by: this agent, as a proposal
- Choice: `irons_spellbooks:arcane_ingot` in place of gold in `thaumaturge:infusion/eldritch_eye`.
- Why: I took the arcane ingot for an Age IV part.
- Instead of: Mithril or electrum. The lead found that arcane essence is made in Age I, so my choice was no gate. A mithril ingot is used.
- Where: `DIMENSIONS.md` 5.3
- To change it: See LEAD-021.

### WORLD-010: W5: two arenas in more biomes
- Date, status: 2026-12-27, Active; built, not seen in the game
- Decided by: lead (LEAD-023), on this agent's proposal
- Choice: Cursed Pyramid in four Nature's Spirit deserts, Frosted Prison in `natures_spirit:tundra` and `minecraft:ice_spikes`.
- Why: Each had a single biome.
- Instead of: A smaller spacing (80/50 now); it would crowd the one biome.
- Where: `gen/modules/95c_cataclysm_biomes.py`; `DIMENSIONS.md` 9
- To change it: Two biome tags. Old chunks keep what they have.

### WORLD-011: W6: no Nether Star in seven more tables
- Date, status: 2026-12-27, Active, built by the Recipe Engineer
- Decided by: lead (LEAD-022), on this agent's proposal
- Choice: The star leaves `thaumaturge:blocks/loot_crate_rare`, `thaumaturge:blocks/loot_urn_rare` and the five boss tables under `thaumaturge:labyrinth/reward/`.
- Why: The first star is won from the Wither.
- Instead of: Only the rare bag. `occultism:battlefield/minecraft/wither` keeps its star: it is late.
- Where: `DIMENSIONS.md` 5.4
- To change it: Seven loot tables.

### WORLD-012: W7: no pearl in eight more tables
- Date, status: 2026-12-27, Active, built by the Recipe Engineer
- Decided by: lead (LEAD-022), on this agent's proposal
- Choice: `thaumaturge:primordial_pearl` leaves the common and uncommon bag and all six crates and urns. The maze rewards keep it.
- Why: The pearl ties the final armor to the Outer Lands.
- Instead of: Leaving the small chances. The Greater Crimson Portal and the Giant Taintacle keep theirs: no natural spawn was found.
- Where: `DIMENSIONS.md` 5.4
- To change it: Eight loot tables.

### WORLD-013: W8: one use for each loose material
- Date, status: 2026-12-27, Replaced by WORLD-037; the lead put it off until changes 24 to 44
- Decided by: this agent, as a proposal
- Choice: Nimbusite, `upfall:kairite_gear`, `betterend:dragon_bone_block` and `upfall:fold_anchor` get one use each.
- Why: None has a link to the rest of the pack.
- Instead of: Leaving them as they are, or making the ores rarer.
- Where: `DIMENSIONS.md` 3.5, 7
- To change it: Nothing is built. No recipe is chosen yet.

### WORLD-014: W9: lair table in two Nether structures
- Date, status: 2026-12-27, Active; built, not seen in the game
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: `convergence:chests/legendary_lair` joins `betternether:chests/city_surprise` and `betternether:chests/ghast_hive`.
- Why: Their chests held nothing made for this pack.
- Instead of: A new table, or all five city tables. My reason was too strong for the hive: it already holds diamonds, golden apples, ghast tears and, rarely, a wither skull.
- Where: `gen/modules/84_end_nether.py`
- To change it: Take a name out of the loop there.

### WORLD-015: W10: quests ask for a beaten maze
- Date, status: 2026-12-27, Active
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: Any maze boss counts for quests. The Hierophant's weight stays 2 of 16.
- Why: One maze in eight has the Hierophant, so a quest for him alone is luck.
- Instead of: Raising his weight to 4.
- Where: `DIMENSIONS.md` 3.3
- To change it: The quest, or `data/thaumaturge/thaumaturge/labyrinth/eldritch.json`. The deed of tier 4 also names him, beside two others.

### WORLD-016: W11: tiers name the pack's biomes too
- Date, status: 2026-12-27, Active, built by Combat
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: Tier 2 also covers `betternether:soul_plain` and `betternether:bone_reef`. Tier 5 uses `#c:is_desert` and `#c:is_snowy`.
- Why: BetterNether and Nature's Spirit share the space with the vanilla biomes.
- Instead of: Vanilla biomes only.
- Where: `DIMENSIONS.md` 4
- To change it: The `worldtiers` code.

### WORLD-017: W12: a walking Citadel Keeper drops no scrap
- Date, status: 2026-12-27, Active, built by Combat
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: The Keeper as a tier 2 walker drops no decrepit scrap. In his citadel he does.
- Why: The scrap leads to netherite (`farmers_spell:smelting/netherite_scrap`).
- Instead of: Making the walker rarer.
- Where: `DIMENSIONS.md` 4
- To change it: The `worldtiers` code.

### WORLD-018: W13: Burning Arena in more biomes, only if needed
- Date, status: 2026-12-27, Proposed
- Decided by: lead: only if Ignis proves too hard to find
- Choice: Leave `cataclysm:has_structure/burning_arena_biomes` at 7 biomes for now.
- Why: Rarity in play is not known.
- Instead of: Adding the Nether woods at once.
- Where: `gen/modules/84_end_nether.py`
- To change it: Add `woods` to that tag line.

### WORLD-019: W14: no End or Nether metals in vanilla biomes
- Date, status: 2026-12-27, Active
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: Thallasium stays out of the five vanilla End biomes, cincinnasite out of the vanilla Nether biomes.
- Why: 27 of 32 and 21 of 28 biomes are enough.
- Instead of: Adding the ores everywhere.
- Where: `DIMENSIONS.md` 3.2, 3.4
- To change it: Two biome modifiers; new chunks only.

### WORLD-020: W15: the dragon stays optional
- Date, status: 2026-12-27, Active
- Decided by: lead (`DESIGN.md` 11), on this agent's proposal
- Choice: Nothing for the Upfall needs the Ender Dragon.
- Why: The Wither and the elytra are gate enough.
- Instead of: Dragon breath or a dragon head in the Skyward Key.
- Where: `DIMENSIONS.md` 3.4
- To change it: `upfall:skyward_key` in `40_skyward.py`. Change 5 edits the same recipe.

### WORLD-021: Late or hard side roads stay
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Mithril scrap in the citadel vault and debris from the master spirit miner stay. The lead's LEAD-017 says the same for the vault.
- Why: One is behind a hard fight, the other needs late parts.
- Instead of: Closing every second source.
- Where: `DIMENSIONS.md` 5.5
- To change it: `irons_spellbooks:chests/citadel/citadel_vault`, `occultism:miner/master/ancient_debris`.

### WORLD-022: Two false findings taken out
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Iron's magic chests are not a way to blaze rods, and Pech do not spawn in the Outer Lands. No change is asked for either.
- Why: My first model skipped the `remove` lists of tags. `irons_spellbooks:lootable_focus` and `thaumaturge:has_spawn/pech` remove exactly these.
- Instead of: Changing the focus tag and the Pech spawn for nothing.
- Where: `DIMENSIONS.md` 5.1, 8
- To change it: Nothing to change. `tools/packdata.py` still has the fault for included tags.

### WORLD-023: W5 built: biomes by name, not by tag
- Date, status: 2026-12-27, Replaced by WORLD-028
- Decided by: this agent
- Choice: The pyramid gets `natures_spirit:blooming_dunes`, `natures_spirit:lively_dunes`, `natures_spirit:scorched_dunes`, `natures_spirit:stratified_desert`. The prison gets `natures_spirit:tundra` and `minecraft:ice_spikes`.
- Why: `#c:is_desert` also holds three sandy rivers, `#c:is_snowy` also mountains, forests and beaches. The buildings are about 90 blocks wide and more.
- Instead of: The tags, as `95b_legendary_biomes.py` does. `natures_spirit:drylands` is a fifth desert (`#c:is_desert` holds it, and `92c_legendary_gaps.py` counts it as dunes). I missed it in the audit because its file could not be read, so the approved list has four. It can be added if the pyramid is still too rare.
- Where: `gen/modules/95c_cataclysm_biomes.py`
- To change it: The lists in that file. A biome added by a later mod must be added by hand.

### WORLD-024: W5 built: the small sites come along
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `cataclysm:desert_site`, `cataclysm:desert_temple`, `cataclysm:desert_occupied_village`, `cataclysm:abandoned_spire`, `cataclysm:abandoned_temple` and `cataclysm:abandoned_village` also generate in the new biomes.
- Why: They read the same two tags. Their spacing (30/20) and distance to villages and arenas stay.
- Instead of: Own tags for the two arenas, which means rewriting six structure files. More Koboletons in dunes also fit tier 5.
- Where: `gen/modules/95c_cataclysm_biomes.py`
- To change it: Give the two arenas new tags in their structure files.

### WORLD-025: W5 built: terrain fit is left as it is
- Date, status: 2026-12-27, Active; a guess until it is seen
- Decided by: this agent
- Choice: No change to how the two arenas sit on the ground.
- Why: The game treats them the same way in the vanilla desert and snowy plains. Neither smooths the land around it.
- Instead of: Adding `terrain_adaptation`. Whether the pyramid's own class honors it was not checked.
- Where: `DIMENSIONS.md` 9 has the facts and the list for the test world
- To change it: If a biome looks bad, take that biome out of the list in `95c_cataclysm_biomes.py`.

### WORLD-026: W9 built: the existing lair table, unchanged
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Both chests get `convergence:chests/legendary_lair` as it is: 1 to 3 rolls of brass, electron tubes, source gems, arcane essence, otherworld essence or steel.
- Why: Nothing in it is newer than Age II, and each item can already be had without the Nether and without this table (recipe model). It holds no wolfram, mithril or netherite.
- Instead of: A Nether table of its own; one more thing to balance. Known cost: a player can find a few brass ingots in the Nether before making the first one, as in Overworld chests today.
- Where: `gen/modules/84_end_nether.py`
- To change it: The table is in `92c_legendary_gaps.py` and also feeds six Legendary Monsters chests.

### WORLD-027: The debris in the city chest stays for now
- Date, status: 2026-12-27, Replaced by WORLD-029
- Decided by: this agent; the lead has not seen it yet
- Choice: No change to the last pool of `betternether:chests/city_surprise`: per chest 2.9% `betternether:flaming_ruby_chestplate`, 2% ancient debris, 0.1% a netherite block.
- Why: Outside W5 and W9. The chance is small, and debris lies in the same dimension.
- Instead of: Taking the chestplate out. It is the one that skips something: the pack asks a netherite ingot for it.
- Where: `DIMENSIONS.md` 3.6
- To change it: Write that table anew in `84_end_nether.py`.

### WORLD-028: Drylands join the pyramid's biomes
- Date, status: 2026-12-27, Active; built, not seen in the game. Replaces WORLD-023
- Decided by: lead (LEAD-033)
- Choice: `cataclysm:has_structure/cursed_pyramid_biomes` gets five Nature's Spirit deserts: `natures_spirit:blooming_dunes`, `natures_spirit:drylands`, `natures_spirit:lively_dunes`, `natures_spirit:scorched_dunes`, `natures_spirit:stratified_desert`. The prison keeps `natures_spirit:tundra` and `minecraft:ice_spikes`. Biomes are still named one by one.
- Why: It is a desert like the other four and was only missed.
- Instead of: Waiting to see if the pyramid is still too rare; or the tag `#c:is_desert`, which also holds sandy rivers.
- Where: `gen/modules/95c_cataclysm_biomes.py`
- To change it: One name in the list. New chunks only.

### WORLD-029: No finished flaming ruby chestplate in the city chest
- Date, status: 2026-12-27, Active; built, not seen in the game. Replaces WORLD-027
- Decided by: lead (LEAD-034)
- Choice: `betternether:chests/city_surprise` loses `betternether:flaming_ruby_chestplate` (weight 29 of 1000). Ancient debris and the netherite block stay. Nothing takes its place, so the ruby block's share rises from 95.0% to 97.8%.
- Why: The pack asks a netherite ingot for that armor.
- Instead of: Leaving 2.9% a chest.
- Where: `gen/modules/84_end_nether.py`. It reads the mod's own table and takes one entry out, so the rest follows mod updates.
- To change it: Delete that block. Chests already opened keep their items.

### WORLD-030: Finished gear in the tower and library chests goes too
- Date, status: 2026-12-27, Replaced by WORLD-032. The lead asked for a report before any change
- Decided by: this agent, as a proposal
- Choice: Three edits. In `betternether:chests/wither_tower_bonus` the flaming ruby sword becomes `betternether:nether_ruby_sword`, and the pool with one flaming ruby armor piece goes. In `betternether:chests/library` the flaming ruby pickaxe and `minecraft:netherite_pickaxe` go. The templates, scrap, debris and netherite block stay.
- Why: The bonus chest **always** holds a flaming ruby sword and one armor piece, and each costs a netherite ingot by recipe. That is far more than the 2.9% of WORLD-029. The library gives a flaming ruby pickaxe in 4.7% and a netherite pickaxe in 2.3% of chests.
- Instead of: Leaving them as the city's prize: the four towers have a spawner each. Or lowering the chance.
- Where: Would go into `gen/modules/84_end_nether.py`; details in `DIMENSIONS.md` 9
- To change it: Nothing is built.

### WORLD-031: Aeternium, thallasium and ruby gear in chests stay
- Date, status: 2026-12-27, Replaced by WORLD-033. The lead has not seen it yet
- Decided by: this agent
- Choice: No change to nether ruby and cincinnasite gear, thallasium tools, terminite and aeternium ingots in the chests.
- Why: Ruby, cincinnasite and thallasium gear costs only its own ingots or gems, found in the same dimension. Aeternium is a material and not gear, and those chests stand in the End.
- Instead of: Taking aeternium ingots out. By recipe one costs a netherite ingot and super heat, and `upfall:halo_frame` needs it; a chest gives 0.4 on average, an End village's bonus chest about 2. So a player can build part of the Upfall frame from finds.
- Where: `DIMENSIONS.md` 9
- To change it: Eight BetterEnd chest tables.

### WORLD-032: Finished gear in tower and library becomes its materials
- Date, status: 2026-12-27, Active; built, not seen in the game. Replaces WORLD-030
- Decided by: lead (LEAD-042) that the gear goes and something fitting takes its place; this agent chose what
- Choice: Same pools, chances and weights, other content. `betternether:chests/wither_tower_bonus`: flaming ruby sword to 2 to 4 `irons_spellbooks:cinder_essence`; each flaming ruby armor piece to 1 `betternether:nether_ruby_block`. `betternether:chests/library`: flaming ruby pickaxe to 1 to 3 cinder essence; `minecraft:netherite_pickaxe` to 1 `minecraft:netherite_scrap`.
- Why: The player finds what the gear is made of, without the netherite ingot. The ruby block is in the surprise chest already and scrap is in the tower. Cinder essence is a fire material of the same age (III, `MATERIALS.md`). No gate, ruling or loop check gives another result than before.
- Instead of: `betternether:nether_ruby_sword` as proposed in WORLD-030: the lead asked for a material or part. Or more scrap in all four places: that would pay for the ingot again.
- Correction: WORLD-030 says the bonus chest **always** holds the sword and an armor piece. That is wrong: I missed the chance on the pools. It is 30% for the sword and 40% for one armor piece, so 58% of these chests held at least one.
- Where: `gen/modules/84_end_nether.py`, the list `swaps`. It reads the mod's own tables and stops the build if an entry is no longer there.
- To change it: One line per item in `swaps`. Chests already opened keep their items.

### WORLD-033: Aeternium and cheaper gear in chests stay
- Date, status: 2026-12-27, Active. Replaces WORLD-031
- Decided by: lead (LEAD-042)
- Choice: As proposed in WORLD-031: no change to nether ruby and cincinnasite gear, thallasium tools, terminite and aeternium ingots.
- Why: See WORLD-031.
- Instead of: Taking aeternium ingots out.
- Where: Nothing to build; `DIMENSIONS.md` 9
- To change it: Eight BetterEnd chest tables.

### WORLD-034: The arena test measures against the mod's own biome
- Date, status: 2026-12-27, Replaced by WORLD-041; run once on the fourth build, 28 passed, 2 failed
- Decided by: this agent; the lead asked for the test
- Choice: Dunes tested: `natures_spirit:lively_dunes` and `natures_spirit:drylands`. The test looks for places where the game itself would build, and places one by command only if none grows. Ground more than 8 blocks off the level the building was set on is bad. More than 25% bad ground, and more than in desert or snowy plains, is a FAIL.
- Why: The mod never fitted the land, so only "worse than before" says something about our change. 8 blocks and 25% are my guess of what looks wrong; the pictures decide.
- Instead of: Only `/place`: it builds after the plants and shows no real site. Or a fixed limit alone, which the desert could fail as well.
- Where: `nexustest/src/dev/convergence/nexustest/Arenas.java` (limits `OFF`, `BAD`; biomes in `ALL`), `nexustest/arenas.py`. The runner finds the class by its name since QA's commit `fcfc64b`; without it `arenas.py` refuses to start
- To change it: Those constants, then build `nexustest` again.

### WORLD-035: No finished netherite sword in the battleground graves
- Date, status: 2026-12-27, Proposed; built, not seen in the game
- Decided by: this agent, after the example of LEAD-042; the lead asked to fix chests
- Choice: In `irons_spellbooks:chests/battleground/burial_loot` the enchanted `minecraft:netherite_sword` (4.8% a chest) becomes one `minecraft:netherite_scrap`, same weight.
- Why: By recipe it costs a netherite ingot. The same chest holds scrap already. It was the only finished netherite gear left in a chest of the Overworld or the Nether.
- Instead of: Leaving it as a rare prize. It opens no gate, it only skips the ingot.
- Where: `gen/modules/95d_first_finds.py`
- To change it: Delete the first block there.

### WORLD-036: Millstones instead of Crushing Wheels in the workshop
- Date, status: 2026-12-27, Proposed; built, not seen in the game
- Decided by: this agent
- Choice: The vault form of the Engineer's Workshop (one of six) places two `create:millstone` where the mod has two `create:crushing_wheel`. The Colossus Foundry keeps its two.
- Why: The house stands in common Overworld biomes with nothing to fight for it, and the wheels are meant to need brass. Two of them are a whole ore doubler in Age I.
- Instead of: Leaving them; or taking them out of the foundry as well. That place belongs to the Brass Colossus, who may already pay a Precision Mechanism (LEAD-028).
- Where: `gen/modules/95d_first_finds.py`, a rule in the mod's processor list `create_thaumaturgy:engineers_workshop`. The wheel is named through the tag `convergence:too_early_in_workshops`, because `tools/packdata.py` takes every block named in a worldgen file for one that grows in the world.
- To change it: Delete the second block there. New chunks only.

### WORLD-037: W8 goes to the Recipe Engineer and gets smaller
- Date, status: 2026-12-27, Active. Replaces WORLD-013
- Decided by: this agent; the lead asked us to settle it. The Recipe Engineer had already started
- Choice: The Recipe Engineer builds W8. Only two materials still need a use: `upfall:kairite_gear` and `betterend:dragon_bone_block`.
- Why: Nimbusite now goes into `convergence:mixing/netherite_diamond_ingot` and `convergence:mixing/sky_levitite`, and both lead to the convergent alloy. `upfall:fold_anchor` is a working tool: it marks a spot and brings its owner back within 30 seconds. My table was wrong to call it a trophy without a use.
- Instead of: Building it here as well.
- Where: See the Recipe Engineer's log
- To change it: -

### WORLD-038: The Upfall should give a part of the Creative Blaze Cake
- Date, status: 2026-12-27, Replaced by LEAD-050, which approves it; the Recipe Engineer builds it
- Decided by: this agent, as a proposal
- Choice: One `upfall:kairite_gear` in `convergence:mechanical_crafting/creative_blaze_cake`, in place of an early part.
- Why: In the recipe model the cake can be made without ever entering the Upfall. `DESIGN.md` section 2 says the Upfall comes before the gauntlet. Kairite is mined, so no boss blocks the way.
- Instead of: Leaving the order to the quest book.
- Where: `DIMENSIONS.md` 10
- To change it: Nothing is built. It would also need a line in `expected.py`.

### WORLD-039: The Outer Lands stay a choice in Age IV
- Date, status: 2026-12-27, Replaced by LEAD-051, which approves it
- Decided by: this agent, as a proposal
- Choice: No recipe of Age V asks for anything from the Outer Lands. The pearl is needed in Age VII.
- Why: A pearl comes from a maze boss, and `DESIGN.md` section 3 rule 5 does not want a boss drop on the main path that early. The maze still gives a deed for tier 4; the Dead King and the Chimera give one too.
- Instead of: One `thaumaturge:primordial_pearl` in `upfall:skyward_key`.
- Where: `DIMENSIONS.md` 10
- To change it: One recipe.

### WORLD-040: A maze boss also gives an Upgrade Orb and arcane material
- Date, status: 2026-12-27, Proposed; built, not seen in the game
- Decided by: this agent; the lead asked to check that a maze is worth the trip (LEAD-051)
- Choice: The five `thaumaturge:labyrinth/reward/` tables each give one `irons_spellbooks:upgrade_orb` and two draws of arcane ingots, ancient knowledge, mithril scrap or void seeds, on top of what they gave.
- Why: Besides the pearl, which only extras use in Age IV, the reliquary held mostly gold nuggets and about one item of thaumium level. The tier 4 deed gives the player nothing by itself.
- Instead of: Finished gear, which would skip the Arcane Age's crafting; a new item that only the maze gives, which would make it a must again.
- Where: `gen/modules/99e_maze_rewards.py`; `DIMENSIONS.md` 10
- To change it: Edit `DRAWS` there, or delete the module.

### WORLD-041: The arena test counts hanging columns over all sites
- Date, status: 2026-12-27, Active; compiled, never run. Replaces WORLD-034
- Decided by: lead; how it is done by this agent
- Choice: The game builds at up to 12 sites for each biome. The share of columns with air or water under the building is averaged over them. It fails above 25% and above the mod's own biome, the rule the slope already had. The drylands are out of the test. A new line gives the distance of the nearest site.
- Why: The first run judged one building, and it stood over a canyon. Its slope numbers show how much sites differ: from 0% to 81%.
- Instead of: A higher limit, which the lead ruled out; working it out from the building files without making land, which would test my model and not the game.
- Where: `nexustest/src/dev/convergence/nexustest/Arenas.java`, `nexustest/arenas.py`; numbers in `DIMENSIONS.md` 9
- To change it: `SITES`, `OFF` and `BAD` in `Arenas.java`, then build `nexustest` again.

### WORLD-042: Pyramid and prison twice as dense
- Date, status: 2026-12-27, Active; the rule is decided, the numbers are not measured yet
- Decided by: lead, on this agent's proposal
- Choice: Spacing and separation of `cataclysm:cursed_pyramid` and `cataclysm:frosted_prison` from 80/50 to 40/25, each only if the middle of its nearest distances in three seeds is above 6000 blocks. Otherwise it stays.
- Why: In the one seed measured, the nearest pyramid found is about 15400 blocks from 0 0 and the nearest prison about 6400. Both hold a boss of Age VI. Four times as many tries should halve that.
- Instead of: Leaving it to the eyes that point the way, and to airships. Building it at once: one seed is thin, and not all biomes were measured.
- Where: `gen/modules/95e_arena_spacing.py`, a commit of its own that can be left out; measured with `nexustest/arenas.py find`; effects in `DIMENSIONS.md` 9
- To change it: Take a building out of `DENSER` there, or delete the module. Only new chunks change.

### WORLD-043: A sickle picks bushes and leaves them standing
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: Kaleidoscope's sickle uses sweet berry, coffee, sourceberry and wild cotton bushes like an empty hand does, in its whole sweep. Ripe root fruit drops and starts again. Young bushes, fruit saplings, budding tomatoes, rice and powdery cane are left alone. No sickle can break the bushes with a blow either. Grass and flowers are still mown, crops still replanted.
- Why: The sickle cut down every plant that is not a crop, so a sweep through a coffee field destroyed it.
- Instead of: Kaleidoscope's own blacklist tag, which would also stop the harvest. Other tools keep their behaviour. The two sickles of Legendary Monsters are plain weapons, they only got the rule about blows.
- Where: `worldrules/.../Sickles.java`; tags `worldrules:sickle_picks`, `sickle_regrows`, `sickle_spares` (blocks), `sickles` (items); test `Play`, part `sickles`
- To change it: Add a bush to one of the tags. No code is needed.

### WORLD-044: Fruit trees grow crooked
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: Trunks may step to the side once or twice, limbs leave at different heights and have different lengths, and every crown is an uneven egg with dents. Each fruit still has three sizes and its own character: broad apple, slim pear, low plum, dense orange, small lemon, big cherry. The first limb stays low.
- Why: The crowns were perfect balls and columns, two trees of a size looked the same.
- Instead of: Building files for each tree, which repeat; bigger trees, which put fruit out of reach.
- Where: `wildorchard/.../OrchardTrunk.java`, `OrchardCrown.java`, `TREE` in `wildorchard/data.py`; test `Play`, part `trees`
- To change it: Numbers in `TREE`, then `data.py` and build. `uneven` and `lean` set how wild it gets. Only newly grown trees change.

### WORLD-045: Double doors open together
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: When a player uses a door, the matching door beside it (same kind, same direction, other hinge) is used too. Sneaking moves only one. Works for wood, copper and modded doors. Fence gates and trapdoors are not included.
- Why: The friend asked for it. Using the second door the normal way lets locked and warded doors keep their own rules.
- Instead of: Following every change of a door, which would also react to redstone, villagers and machines. Fence gates and trapdoors: people use rows of them on purpose one by one. Create's sliding doors already do it themselves.
- Where: new mod `pairdoors`; test `Play`, part `doors`, with all 97 doors of the pack
- To change it: `doubleDoors` in `config/pairdoors-common.toml`.

### WORLD-046: The zebra is a real breed of Better Horses
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Every zebra of Naturalist turns into `icys-better-horses:zebra_horse` a tick after it appears, with owner, name, saddle and chest. It is in the wild class: hard to tame, slow to bond, may buck. Quick, light, a poor jumper. From bond 40 one close attack in five misses it and its rider. Three coats.
- Why: Zebras were plain chested horses without gear, bond or breeding with horses.
- Instead of: Only a zebra coat for horses, which would leave two kinds of zebra. Its shape is that of the Przewalski's horse, taken from the mod while the game runs; the licence of Better Horses forbids copying its textures and models, so the coats are drawn by our own script. The breed carries the namespaces of Better Horses because its breed files, names and handbook preview only look there.
- Where: new mod `zebras`; test `Zebra` (or `horses` together with the other animals)
- To change it: Numbers in `zebras/res/data/icys-better-horses/better_horses/breed/zebra.json`, coats in `zebras/art.py`, the chance in `Zebras.MISS`. Removing the mod removes the zebras of a world.

### WORLD-047: Fewer bandits than Better Horses wants
- Date, status: 2026-12-28, Active
- Decided by: lead
- Choice: One pillager patrol in five is a gang of mounted bandits instead of one in two, and one bandit joins each raid wave instead of two.
- Why: Patrols come from day 5 on, and riders are much harder to escape than pillagers on foot. The user already found early patrols too much (WORLD tiers patrol rule).
- Instead of: Turning them off, which would also take away their hats.
- Where: `gen/modules/93_animals.py`
- To change it: `patrol_chance` and `raid_bandits_per_wave` there, then `gen/run.py` and `package.py`.

### WORLD-048: Framed blocks around shafts
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Create: Copycat Casing hides shafts, cogwheels and pipes, and 152 framed shapes can be its look, camo included. A standing framed block takes a shaft in when a casing is in the other hand; the casing is not used up.
- Why: The user wanted shafts inside blocks, and with FramedBlocks if possible.
- Instead of: Doors, chests, buttons, panes, fences and walls as a look: they do something of their own or leave no room for a shaft.
- Where: new mod `builderlinks`; test `Hidden`
- To change it: block tag `builderlinks:casing_frames`.

### WORLD-049: The Create wrench disconnects panes
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: A right-click with the wrench on a side of a pane or of iron bars disconnects it, a second one connects it again. Between two panes both let go. The sides are kept with the chunk.
- Why: The user wanted panes that do not stick to every block beside them.
- Instead of: New block states, which every pane of every mod would need.
- Where: `builderlinks`, `Panes`
- To change it: remove `Panes::onClick` in `BuilderLinks`. A pane that a contraption moves may connect again.

### WORLD-050: Glass in framed blocks joins
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Framed glass connects to framed and real glass, in every framed shape. A glass pane gives a framed block the glass it is cut from, and comes back as a pane.
- Why: FramedBlocks puts its own model where Continuity had put the joined one, and Create's glass was compared with the framed block instead of its camo.
- Instead of: Joining every camo that has connected textures. The overlays of the texture pack (grass over stone and the like) are made for whole faces and would look wrong on cut shapes. The pane gives back a pane, not a glass block, because a pane costs less than half a block.
- Where: `builderlinks`, `Glass`, `PaneCamo` and the mixins `Joined*`, `FramedBlockModelMixin`, `CreateGlass*`
- To change it: `PaneCamo.glass` decides which camos count as glass.

### WORLD-051: Spectral Hammer breaks ground, not ores
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Its block list gains the natural ground of all mods and Terrain Slabs. Ores stay out.
- Why: Iron's own list has no ores, and the hammer ignores the level of tool a block needs.
- Instead of: Adding ores, which would skip the tool steps of the pack.
- Where: `gen/modules/95f_hammer_ground.py`
- To change it: Add `#c:ores` there.

### WORLD-052: The summoned horse has a Better Horses body
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: An entity of our own on that mod's Andalusian, without an owner as far as that mod knows.
- Why: Herd, handbook, whistle and revival go by the owner, so no ghosts can stay behind.
- Instead of: A normal horse with a mark, which needs a guard in each of those places.
- Where: `worldrules`, SummonedSteed
- To change it: Another breed class there and its renderer in SteedLook.

### WORLD-053: Panes leave moving Create parts alone
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: One block tag stops panes, bars, fences and walls from connecting.
- Why: All four had the fault.
- Instead of: A rule for water wheels only.
- Where: `builderlinks:panes_ignore`
- To change it: The tag.

### WORLD-054: Bare branches count as leaves
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: They fall with their tree and drop what the leaf that Atmospherics remembers there would. Branches near another log stay.
- Why: They hung in the air after a tree fell in winter.
- Instead of: Leaving them to decay.
- Where: `worldrules`, BareBranches, tag `treechop:leaves_like`
- To change it: The tag.

### WORLD-055: Two augments get a new effect under their old id
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Gridlock is now Restock and Pilferproof is now Waterskin. Reforge respects tools that only a press repairs.
- Why: Nexus has a crafting page already, and nobody steals here.
- Instead of: Turning them off, which leaves dead bays in old backpacks.
- Where: `packpolish`, Augments, Waterskin
- To change it: Remove those parts and their texts.

### WORLD-056: A pane in a frame is a pane
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), lead (how)
- Choice: The part with the pane is the upright pane that would stand in that block, cut to the framed shape. It reaches for its neighbours by a pane's rules, and alone it is a post. Shapes that are as thin as a pane keep their form.
- Why: Whole glass is still there with the glass block, and a pane has to line up with the panes beside it.
- Instead of: A thin sheet along the face of each shape, which would not meet a normal pane.
- Where: `builderlinks`, Thin, ThinQuads
- To change it: `Thin.chunky` says which shapes get thin.

### WORLD-057: The clicked half of a casing gets the block
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), lead (how)
- Choice: A double framed block in a Copycat Casing takes a block on the half that is clicked, and the Framed Hammer takes it off there.
- Why: The first block went to the first half and the next to the other, so a held button filled both with the same one.
- Instead of: A longer wait between clicks.
- Where: `builderlinks`, Frames
- To change it: `Frames.second`

### WORLD-058: The pack list leaves out what mods bring themselves
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), this agent (how)
- Choice: The screen shows the game's three packs, everything in the resource pack folder, and packs of mods that are on and can be switched off: 7 rows instead of 26. A button "Show all" brings the others back.
- Why: The rest is always on and cannot be switched off, or changes the look of a single block. They keep their place and keep working.
- Instead of: Removing them, which breaks mods that need theirs; a fixed list of names, which a new mod would make wrong.
- Where: `packpolish`, PackList and the mixins in `minecraft`
- To change it: `PackList.shown`

### WORLD-059: Zip packs get an index of their files
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), this agent (how)
- Choice: `FilePackResources.listResources` gets the files of one folder from a sorted list instead of reading all names of the zip.
- Why: 95% of the loading work was that loop. Ashen Bundle has 34000 files, and dozens of mods ask for each of its folders. Loading went from about 65 to about 20 seconds in the test game.
- Instead of: Unpacking Ashen Bundle into a folder, which players would have to download as single files; ModernFix's dynamic resources, which change how other mods load models.
- Where: `packpolish`, ZipIndex and FilePackResourcesMixin
- To change it: Take the mixin out of `packpolish.mixins.json`.

### WORLD-060: Climbing gets faster after a second and a half
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), this agent (how)
- Choice: Ladders, scaffolding and everything else that can be climbed: the usual speed for 1.5 seconds, then faster, up to three times after 5 seconds. The last two blocks up go at the usual speed.
- Why: Short ladders feel as before, and long shafts take less than half the time. Without the slow end a player would be thrown over the edge.
- Instead of: One higher speed for all ladders.
- Where: `worldrules`, LongClimbMixin
- To change it: `WARM`, `FULL` and `MOST` there.

### WORLD-061: Ores glow fainter and in their own colour
- Date, status: 2026-12-29, Active
- Decided by: user (the wish), this agent (how)
- Choice: About a tenth of the light seen before with the shader, less than half without it. Coal and other black ores stay darker than iron; the darkest, lead, hardly shows. The shader's night vision leaves glowing pixels alone, and without the shader the glow is the ore's own picture, darkened.
- Why: The shader paints very dim light blue and brightens it, so a fainter glow alone would be bluer. Without the shader the game's weak light is warm and turned diamond brown.
- Instead of: Switching the night vision off, which changes every dark place.
- Where: `tools/ore_glow.py`, `packpolish` OreGlow; in the shader `composite`, `composite4` and `composite11` (**visuals**). This changes the numbers of VISUALS-079, not its idea.
- To change it: `PLAIN`, `MAGIC`, `STRONGEST` and `SEEN` in the script, then run it again.

### WORLD-062: Villages Unbound comes in with modifications
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: The mod is adopted, together with our own small mod `settlements`. Not without it.
- Why: The buildings are the best villages seen for this pack, but as shipped the jungle village is one lone house, the chests are dungeon and shipwreck chests, and villages stand in lava, on cliffs and through ruins.
- Instead of: Taking it as it is, or only some of its villages: all five are good once repaired.
- Where: `convergence-src/settlements`, `additions/world.md`
- To change it: Remove both jars. Villages already built stay as they are.

### WORLD-063: The old pool names are renamed while loading
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: Joints that still say `beyond_the_village:` are read as `villages_unbound:`. The two pools of villagers nobody ships are ours.
- Why: Pool, name and target of 49 joints carry the mod's old name. A joint fits only if target and name agree, so pools under the old name alone would not have helped.
- Instead of: Changed copies of the buildings: the mod is all rights reserved.
- Where: `settlements`, StructureTemplateMixin and `data.py`
- To change it: Drop the mixin when the author repairs the names.

### WORLD-064: Village chests hold village goods
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: Every dungeon, wreck, temple, stronghold and fortress table in the buildings becomes the village table of the same trade. Three chests in ten keep it, the others hold a few household things.
- Why: Nobody guards a village. One had up to 126 chests, a vanilla one has about ten.
- Instead of: Empty chests, or taking the chests away.
- Where: `settlements`, processor `settlements:by_age`
- To change it: `LOOT` and `SHARE` in `data.py`, then run it.

### WORLD-065: No riches in walls, frames and on stands
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: Diamond block to warped wart block, gold and raw gold block to honeycomb block, enchanting table to bookshelf, ender chest to barrel. Enchanted books, tipped arrows, golden apples, diamonds and diamond boots become plain things.
- Why: They could be broken out or picked up on the first day.
- Instead of: Leaving a few as a find.
- Where: `settlements`, processor `settlements:by_age`
- To change it: `BLOCKS` and `ITEMS` in `data.py`.

### WORLD-066: A village needs fitting ground
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: On land at most 12% of the ground under it may be water or more than 5 blocks off the floor; in the Nether at most 25% may be lava or a drop; the village on stilts needs water below 75% and its middle at sea level. Otherwise it is not built.
- Why: Tectonic's mountains left whole streets hanging in the air, and a quarter of the Nether village stood in the lava sea.
- Instead of: Moving the village to a better place near by: the game asks for a fixed place in the grid.
- Where: `settlements`, Ground
- To change it: `WORST`, `WORST_ON_LAND`, `STEEP`.

### WORLD-067: A village stands alone
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: The game's plan of every other structure within 12 chunks is made first; if a piece would touch the village, the village is not built.
- Why: An ocean ruin stood inside the village on stilts. The answer depends only on the seed, not on which land was made first.
- Instead of: An exclusion zone against single sets: only one can be named, and mods add dozens.
- Where: `settlements`, Ground
- To change it: Tag `settlements:ignored_by_villages`, empty today.

### WORLD-068: The village on stilts moves to the cold oceans
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: `cold_ocean` and `deep_cold_ocean` instead of frozen oceans and frozen rivers.
- Why: Icebergs are made after the village and grew through its houses.
- Instead of: Forbidding icebergs near by.
- Where: tag `villages_unbound:worldgen/biome/village_cold_ocean`
- To change it: `MORE` and `LESS` in `data.py`.

### WORLD-069: Taiga and jungle villages also in Nature's Spirit's forests
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: Boreal taiga, fir and redwood forest; tropical woods, sparse tropical woods and tropical basin. No taiga river.
- Why: These forests carry none of the tags the mod asks for.
- Instead of: Only the vanilla biomes.
- Where: the two biome tags
- To change it: `MORE` in `data.py`.

### WORLD-070: As many people as beds, and grown ones
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: About 45% of the places for people on the ocean, 70% in the taiga and 50% in the Nether are used. Three of four villagers of the mushroom village are adults. Offers saved into the buildings are forgotten.
- Why: 60 people had 26 beds, and all 42 mushroom villagers were saved as children for ever, so none could work. A saved offer sold Frost Walker II.
- Instead of: More beds: that would change the buildings.
- Where: `settlements`, pool aliases and `settlements:by_age`
- To change it: `PEOPLE` in `data.py`.

### WORLD-071: Villager trades stay as they are
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user leaves design choices to us
- Choice: Nothing is taken out of the offers.
- Why: The five villages hold only workplaces of the plain game, so they sell what every village in the pack already sells. No good among them closes an age. One old oddity was found and is left to the lead: the machinist sells Heavy Engineering Blocks at level 4.
- Instead of: Taking diamond gear out of the offers, which would change all villages.
- Where: nowhere
- To change it: NeoForge's villager trades event.
