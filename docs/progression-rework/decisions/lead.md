# Decisions: Lead Coordinator

Format and rules: `RULES.md`, "Decision log". Entries 001 to 018 were written afterwards, from the design documents and this project's chat.

| No. | Decision | By |
|---|---|---|
| LEAD-001 | Separate instance and branch | user |
| LEAD-002 | Frontdoor is not used | user |
| LEAD-003 | Agents start in two waves | lead |
| LEAD-004 | Ages follow the recipes; the Upfall comes before the gauntlet | lead |
| LEAD-005 | The Nether comes before the End | lead |
| LEAD-006 | The crucible keeps making brass | lead |
| LEAD-007 | Two eyes become keys | lead |
| LEAD-008 | Lairs stay open | lead |
| LEAD-009 | World tiers: deeds and names | lead |
| LEAD-010 | Higher limits for Cataclysm bosses | lead |
| LEAD-011 | Thaumaturge champions go off when our elites arrive | lead |
| LEAD-012 | Create's copper becomes Ashen's orange | lead |
| LEAD-013 | End and Nether plants muted, all modded ores glow | lead |
| LEAD-014 | Renewables matrix approved | lead |
| LEAD-015 | Wolfram needs a nugget to start | lead |
| LEAD-016 | Mithril is renewable, slowly | user |
| LEAD-017 | Vein and vault stay ways to a first mithril | lead |
| LEAD-018 | Primordial Pearl leaves the loot bags | lead |
| LEAD-019 | A decision log for every agent | user |
| LEAD-020 | Three more ways to the End closed | lead |
| LEAD-021 | The eldritch eye takes a mithril ingot | lead |
| LEAD-022 | No Nether Star or pearl by luck, wider | lead |
| LEAD-023 | Two boss arenas in more biomes | lead |
| LEAD-024 | Purple chalk takes ender dust | Quest Designer |
| LEAD-025 | Mithril opens Age IV, the apparatus closes it | Quest Designer |
| LEAD-026 | Structure of the new quest book | lead |
| LEAD-027 | Exact mithril recipe | lead |
| LEAD-028 | Two more chests lose finished Precision Mechanisms | lead |
| LEAD-029 | The endermite drops nothing of the End | lead |
| LEAD-030 | Glance slabs no longer pay twice | lead |
| LEAD-031 | Create's copper becomes Ashen's orange, by the user | user |
| LEAD-032 | The 12 source packs are copied from the old instance | user |
| LEAD-033 | Drylands join the pyramid's biomes | lead |
| LEAD-034 | No finished flaming ruby armor in the Nether City | lead |
| LEAD-035 | Protection counts half and its kinds do not stack | lead |
| LEAD-036 | New goals for hits to die, and elite damage | lead |
| LEAD-037 | Values for the Cataclysm bosses | lead |
| LEAD-038 | Stronger and weaker gear by the balance table | lead |
| LEAD-039 | One steel gear set | lead |
| LEAD-040 | Bronze without heat | lead |
| LEAD-041 | Every maze boss counts for tier 4 | lead |
| LEAD-042 | Finished gear leaves the Nether City | lead |
| LEAD-043 | Pearl from two bosses and coconut charcoal stay | lead |
| LEAD-044 | Lightning bottle costs 200,000 FE | lead |
| LEAD-045 | Agents ask at once and keep working | user |
| LEAD-046 | Undead Revamped's mobs break no doors | lead |
| LEAD-047 | Old steel tools keep repair and heads | lead |
| LEAD-048 | Wolfram is made in the mixer | lead |
| LEAD-049 | The Hollow Marshal carries a light blue banner | lead |
| LEAD-050 | The Creative Blaze Cake needs a kairite gear | lead |
| LEAD-051 | The Outer Lands stay optional in Age IV | lead |
| LEAD-052 | The tier quests name the first two elites | lead |
| LEAD-053 | Terminite gets the numbers of netherite | lead |
| LEAD-054 | Maze bosses also give an Upgrade Orb | lead |
| LEAD-055 | Two early finds go | lead |
| LEAD-056 | Uses for kairite and dragon bone | lead |
| LEAD-057 | New elites stay off until the first two pass | lead |
| LEAD-058 | The five remaining elites are built switched off | lead |
| LEAD-059 | QA owns the bugs in our own mods | lead |
| LEAD-060 | One TECHNICAL.md, written by QA | lead |
| LEAD-061 | Boss moves and phases wait for a later version | lead |
| LEAD-062 | B17, B19 and B20 of our own mods | lead |
| LEAD-063 | No Cursed Pyramid in the drylands | lead |
| LEAD-064 | Limb damage stays as it is | lead |
| LEAD-065 | A badly hurt chest no longer doubles damage | lead |
| LEAD-071 | Alchemy grows brass from brass | lead |

### LEAD-001: Separate instance and branch
- Date, status: 2026-12-27, Active
- Decided by: user (the brief)
- Choice: New Prism instance `Create Convergence Progression Rework`, branch `convergence-progression-rework`. The old instance stays untouched.
- Why: The brief asks for it.
- Instead of: Working in the live instance: ruled out by the brief.
- Where: `BRIEF.md` section 1
- To change it: Not planned.

### LEAD-002: Frontdoor is not used
- Date, status: 2026-12-27, Active
- Decided by: user: "Make sure you do not use frontdoor at all for this"
- Choice: No agent reads or writes Frontdoor for this project.
- Why: The user's words.
- Instead of: -
- Where: `RULES.md`
- To change it: The user says so.

### LEAD-003: Agents start in two waves
- Date, status: 2026-12-27, Active
- Decided by: lead
- Choice: Progression, Recipes, Combat, Visuals first; World, Equipment, Quests, QA second.
- Why: About 3 GB of memory was free, and the second group builds on the stage draft.
- Instead of: All eight at once: risk of overloading the PC.
- Where: `TRACKER.md`
- To change it: Done, cannot be changed.

### LEAD-004: Ages follow the recipes; the Upfall comes before the gauntlet
- Date, status: 2026-12-27, Active
- Decided by: lead
- Choice: Table in `DESIGN.md` section 2. The Wither closes Age V.
- Why: The armor needs the Upfall and its key needs only the Wither.
- Instead of: Upfall last, as the old quest book has it.
- Where: `DESIGN.md` 2
- To change it: Edit the table; quests, tiers 4 and 5 and change 5 depend on it.

### LEAD-005: The Nether comes before the End
- Date, status: 2026-12-27, Active
- Decided by: lead
- Choice: Changes 13 and 14: cinderpearl and scoria give cinder flour instead of blaze powder.
- Why: A flower opened the End without the Nether.
- Instead of: Leaving the cinderpearl alone, a Thaumcraft classic.
- Where: `99a_gates.py`
- To change it: Drop those three recipe edits.

### LEAD-006: The crucible keeps making brass
- Date, status: 2026-12-27, Replaced by LEAD-071
- Decided by: lead
- Choice: `thaumaturge:crucible/ingot_brass` stays.
- Why: It costs research and aspects, and is a magic player's own way.
- Instead of: Removing it, so that brass always needs the Nether.
- Where: `DESIGN.md` 10
- To change it: Disable the recipe.

### LEAD-007: Two eyes become keys
- Date, status: 2026-12-27, Active
- Decided by: lead
- Choice: Changes 48, 49, 53, 55: Abyss Eye for the Leviathan, Flame Eye for Ignis. The other six stay guides.
- Why: Possible by recipe alone.
- Instead of: All eight as keys, which needs code; none as keys.
- Where: `DESIGN.md` 10
- To change it: Leave those recipes as they are.

### LEAD-008: Lairs stay open
- Date, status: 2026-12-27, Active
- Decided by: lead, on Combat's advice
- Choice: No structure is locked. Early bosses are possible.
- Why: Walking in too early is part of the fun, and the bosses are hard.
- Instead of: Locking altars by code.
- Where: `COMBAT.md` 3.6
- To change it: Click event in `worldtiers`; four bosses need more work.

### LEAD-009: World tiers: deeds and names
- Date, status: 2026-12-27, Active
- Decided by: lead, on Combat's advice
- Choice: Seven tiers as in `COMBAT.md` 3.1.
- Why: Each deed is the last fight of an age.
- Instead of: Tiers by time or by items.
- Where: `COMBAT.md` 3.1
- To change it: Data files of `worldtiers`; quests depend on the names.

### LEAD-010: Higher limits for Cataclysm bosses
- Date, status: 2026-12-27, Active
- Decided by: lead, on Combat's advice; the numbers are a guess
- Choice: Yes in principle, values open.
- Why: The limits make better weapons nearly useless.
- Instead of: Leaving them.
- Where: `COMBAT.md` 2.4
- To change it: Config values.

### LEAD-011: Thaumaturge champions go off when our elites arrive
- Date, status: 2026-12-27, Active
- Decided by: lead, on Combat's advice
- Choice: `allowChampionMobs = false` in that same change.
- Why: Two elite systems would mix.
- Instead of: Keeping both.
- Where: `COMBAT.md` 4
- To change it: One config line.

### LEAD-012: Create's copper becomes Ashen's orange
- Date, status: 2026-12-27, Replaced by LEAD-031
- Decided by: lead, on Visual's advice
- Choice: Pink copper moves to Ashen's ramp.
- Why: Ashen is the source of truth in the brief.
- Instead of: Keeping Create's pink.
- Where: `VISUAL-AUDIT.md`
- To change it: Skip that recolour rule in the bundle build.

### LEAD-013: End and Nether plants muted, all modded ores glow
- Date, status: 2026-12-27, Active
- Decided by: lead, on Visual's advice
- Choice: Colour down to Ashen's limit with the hue kept; ores glow as vanilla's do.
- Why: One look for the whole pack.
- Instead of: Louder plants in other worlds; no glow at all.
- Where: `DESIGN.md` 10
- To change it: One build rule each.

### LEAD-014: Renewables matrix approved
- Date, status: 2026-12-27, Active
- Decided by: lead, confirmed row by row by the Progression Architect
- Choice: 100 rejections, 1 deferral and the approved rows.
- Why: They hold against the ages.
- Instead of: See the matrix.
- Where: `RENEWABLES-MATRIX.md`
- To change it: Row by row in `99b_renewables.py`.

### LEAD-015: Wolfram needs a nugget to start
- Date, status: 2026-12-27, Active
- Decided by: lead (rejected the first form), Recipe Engineer (new form), Progression Architect (approved)
- Choice: `convergence:compacting/wolfram_nugget`; deepslate crushing rejected.
- Why: Otherwise the first wolfram, the gate of Age II, would come from a machine.
- Instead of: 12.5% from crushed deepslate.
- Where: `99b_renewables.py`
- To change it: One recipe; the vaults may never hold wolfram.

### LEAD-016: Mithril is renewable, slowly
- Date, status: 2026-12-27, Active
- Decided by: user: "Allow it, slowly"; the seed form is by the Progression Architect and the lead
- Choice: A mithril nugget goes in and comes back, with a small chance of scrap; at most 1% of a scrap per sourcestone.
- Why: Only an item of mithril proves the trip. This replaces the user's older choice that no machine gives mithril.
- Instead of: Keeping it a trip; gating by source gem, which is too early.
- Where: `DESIGN.md` 10
- To change it: One recipe.

### LEAD-017: Vein and vault stay ways to a first mithril
- Date, status: 2026-12-27, Active
- Decided by: lead, told to the user, no answer yet
- Choice: `convergence:mineral/deep_mithril` and `irons_spellbooks:chests/citadel/citadel_vault` stay.
- Why: Each is a trip or a big machine.
- Instead of: Closing both, so that only the netherite pickaxe leads to mithril.
- Where: `PROGRESSION.md` B6
- To change it: Disable the vein, edit the chest.

### LEAD-018: Primordial Pearl leaves the loot bags
- Date, status: 2026-12-27, Active
- Decided by: lead
- Choice: Change 54 with the rare bag.
- Why: It is the armor's tie to the Outer Lands.
- Instead of: Keeping it as a lucky find.
- Where: `99a_gates.py`
- To change it: Loot tables.

### LEAD-019: A decision log for every agent
- Date, status: 2026-12-27, Active
- Decided by: user: "tell all the agents to keep track of their decisions and to do it automatically so we can revise later"
- Choice: `decisions/<name>.md`, kept without being asked.
- Why: The user wants to revise choices later.
- Instead of: One shared file, which would collide between branches.
- Where: `RULES.md`
- To change it: -

### LEAD-020: Three more ways to the End closed
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: W1 to W3: Pyromancer Tower gives cinder flour, the forager Pech trades no blaze rod and no dragon breath, the possessed endermite drops no ender eye.
- Why: Each hole alone keeps LEAD-005 open.
- Instead of: Leaving the tower's rods as a find.
- Where: `DIMENSIONS.md` 5.1, 5.2
- To change it: One loot table or trade each; if undone, undo LEAD-005 too.

### LEAD-021: The eldritch eye takes a mithril ingot
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `thaumaturge:infusion/eldritch_eye`: mithril ingot for gold. The stalker Pech trades an ender pearl instead of the eye.
- Why: The Outer Lands belong to Age IV. The World Designer proposed an arcane ingot, but that can be made in Age I.
- Instead of: Arcane ingot; no gate. The guardian's 5% drop stays, as a fight.
- Where: `DIMENSIONS.md` 5.3
- To change it: One infusion, one trade.

### LEAD-022: No Nether Star or pearl by luck, wider
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: W6 and W7: also crates, urns, smaller bags; the star also leaves the maze rewards, the pearl stays there.
- Why: The same tiny chance stood in many tables.
- Instead of: Only the rare bag (LEAD-018).
- Where: `DIMENSIONS.md` 5.4
- To change it: Loot tables.

### LEAD-023: Two boss arenas in more biomes
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: W5: Cursed Pyramid in four Nature's Spirit deserts, Frosted Prison in tundra and ice spikes. New chunks only.
- Why: Each spawns in a single biome today.
- Instead of: Leaving them rare.
- Where: `DIMENSIONS.md` 7
- To change it: Two biome tags. Not yet seen in game.

### LEAD-024: Purple chalk takes ender dust
- Date, status: 2026-12-27, Active
- Decided by: Quest Designer, whom the user asked to decide; confirmed by the lead
- Choice: `occultism:crafting/chalk_purple_impure`: ender pearl dust for end stone dust.
- Why: Otherwise changes 8 to 10 push most of Occultism into Age V.
- Instead of: Keeping it, with Occultism behind the End.
- Where: `QUESTBOOK.md` 10
- To change it: One recipe.

### LEAD-025: Mithril opens Age IV, the apparatus closes it
- Date, status: 2026-12-27, Active
- Decided by: Quest Designer, whom the user asked to decide; confirmed by the lead
- Choice: Four mithril nuggets for the four gold ones, on top of electrum (change 4).
- Why: Without it the age could end as it opens.
- Instead of: Another closing item.
- Where: `QUESTBOOK.md` 10
- To change it: One recipe and the line `ar.apparatus`.

### LEAD-026: Structure of the new quest book
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: Seven age pages, a page for world tiers, 1,104 quests, 1,086 ids kept, 5 duplicates removed.
- Why: Order follows the recipes and players keep their progress.
- Instead of: A book built new, which would lose progress.
- Where: `QUESTBOOK.md` 4 to 6
- To change it: Python modules `qc_*.py`; ids must never change.

### LEAD-027: Exact mithril recipe
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions". Counts once the Progression Architect approves it too
- Choice: `convergence:mixing/mithril_scrap`, heated: 1 mithril nugget, 8 sourcestone, 250 mB mana; nugget back, 1 scrap at 5%, 400 ticks. About 160 sourcestone a scrap, 640 an ingot.
- Why: Slow, below the limit of LEAD-016, and the vault's scrap cannot start it.
- Instead of: A crusher recipe without a seed.
- Where: `99b_renewables.py`
- To change it: Chance and amounts in one recipe.

### LEAD-028: Two more chests lose finished Precision Mechanisms
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `create_thaumaturgy:chests/foundry_hall` and `silent_engine` are treated like the two vaults of change 17. The Brass Colossus and `convergence:chests/legendary_station` keep theirs.
- Why: The same skip of Age II's closing item. A boss may pay it.
- Instead of: Leaving them, as change 17 names only two.
- Where: `99a_gates.py`
- To change it: Two loot tables.

### LEAD-029: The endermite drops nothing of the End
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `occultism:entities/possessed_endermite`: end stone bricks (1 in 100) also become ender pearls.
- Why: Finishes change 10: End goods come from the End.
- Instead of: Leaving a 1% leak.
- Where: `99a_gates.py`
- To change it: One loot entry.

### LEAD-030: Glance slabs no longer pay twice
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `oreganized:crushing/glance_recycling`: a slab may give at most half of what a glance block gives.
- Why: One block is cut into two slabs, so lead doubled. The design allows no duplication. Older than this rework.
- Instead of: Leaving it as an old fault.
- Where: `oreganized` recipes in the generator
- To change it: One recipe.

### LEAD-031: Create's copper becomes Ashen's orange, by the user
- Date, status: 2026-12-27, Active
- Decided by: user, in the Visual Designer's chat: "Make it orange"
- Choice: Same result as LEAD-012. Immersive Engineering's copper follows; that part is the Visual Designer's.
- Why: Corrects who decided. LEAD-012 named the lead.
- Instead of: -
- Where: VISUALS-004
- To change it: See VISUALS-004.

### LEAD-032: The 12 source packs are copied from the old instance
- Date, status: 2026-12-27, Active
- Decided by: user: "yes copy the 12 texture packs"
- Choice: The 12 files of `tools/packs/packs.json` from the old instance's `testrun/wt/tools/packs/cache` into `tools/packs/cache` of this instance and of the Visual Designer's worktree. All SHA-1 match. Git ignores the folder.
- Why: A full build needs them. Their authors forbid sharing, so they never enter the repository.
- Instead of: Downloading them again.
- Where: `tools/packs/cache/`
- To change it: Delete the copies; the old instance keeps its own.

### LEAD-033: Drylands join the pyramid's biomes
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `natures_spirit:drylands` is added to `cataclysm:has_structure/cursed_pyramid_biomes`.
- Why: It is a desert like the other four and was only missed. Answers WORLD-023.
- Instead of: Waiting to see if the pyramid is still too rare.
- Where: `95c_cataclysm_biomes.py`
- To change it: One name in the list.

### LEAD-034: No finished flaming ruby armor in the Nether City
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `betternether:chests/city_surprise` loses the `betternether:flaming_ruby_chestplate`. Ancient debris and the netherite block stay. Answers WORLD-027.
- Why: The pack asks a netherite ingot for that armor. Debris is a find of the same dimension and age.
- Instead of: Leaving 2.9% a chest.
- Where: `84_end_nether.py`
- To change it: One loot entry.

### LEAD-035: Protection counts half and its kinds do not stack
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions". On the Equipment Designer's advice
- Choice: EQUIPMENT-008 and 009, only together. Full Protection IV takes 32% instead of 64%.
- Why: It is the largest step in survival, more than any metal, and makes the common enemy harmless.
- Instead of: Raising all enemy damage; leaving it.
- Where: `EQUIPMENT.md` 4
- To change it: One data file and one config value. **Armor players already wear gets weaker at once.**

### LEAD-036: New goals for hits to die, and elite damage
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: EQUIPMENT-006 and 007: common enemies 12 to 20 hits, elites 6 to 8; elite hits 13, 14, 21 by age.
- Why: They fit the armor that exists. The old goals would need double damage from common mobs.
- Instead of: The first goals of `COMBAT.md` 5.
- Where: `EQUIPMENT.md` 3
- To change it: Data of `worldtiers`; depends on LEAD-035.

### LEAD-037: Values for the Cataclysm bosses
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: EQUIPMENT-011, all eight. Estimates until a test in the game; the Harbinger is tried first. Fulfils LEAD-010.
- Why: Real weapons were calculated against them: 43 to 68 seconds.
- Instead of: Combat's first values, with which four bosses fall in 30 seconds.
- Where: `cataclysm-common.toml`
- To change it: Config; lower `health_multiplier` first.

### LEAD-038: Stronger and weaker gear by the balance table
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: EQUIPMENT-010, 012, 013, 015, 016 as proposed.
- Why: Each piece beats gear of a later age or loses to gear of an earlier one.
- Instead of: Leaving the outliers.
- Where: `equipment/changes.tsv`
- To change it: One value or recipe each. The new numbers are estimates.

### LEAD-039: One steel gear set
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: EQUIPMENT-017: Immersive Engineering's steel armor and tools lose their recipes, Create Alloyed's stay.
- Why: Follows the user's older choice of one of each metal.
- Instead of: Both sets.
- Where: `98_dedupe.py`
- To change it: Recipes come back; existing items never leave.

### LEAD-040: Bronze without heat
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: EQUIPMENT-018: bronze opens in Age I.
- Why: It is as strong as iron and otherwise arrives beside steel.
- Instead of: Bronze as a building metal only, as `MATERIALS.md` said.
- Where: `alloyed:mixing/bronze_ingot*`
- To change it: Two recipes.

### LEAD-041: Every maze boss counts for tier 4
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: Any boss that ends a maze of the Outer Lands is a deed, not only the Hierophant.
- Why: He stands in one maze of eight, and the quest accepts any of them.
- Instead of: Only the Hierophant.
- Where: `worldtiers` tier data
- To change it: One data file.

### LEAD-042: Finished gear leaves the Nether City
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: WORLD-030: no flaming ruby sword or armor in the tower bonus chests, no flaming ruby or netherite pickaxe in the library. WORLD-031: aeternium ingots and cheaper gear stay.
- Why: Every tower chest gave pieces that cost netherite, and the pickaxe skipped the mithril gate.
- Instead of: Leaving them as finds.
- Where: `84_end_nether.py`
- To change it: Two loot tables.

### LEAD-043: Pearl from two bosses and coconut charcoal stay
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "i'm gonna get lunch you decide for them when they have questions"
- Choice: `cultist_portal_greater` and `taintacle_giant` keep the pearl (RECIPES-022); coconut halves keep giving charcoal (RECIPES-032).
- Why: Both bosses are fights. Charcoal is free from any log and feeds no loop.
- Instead of: Closing both.
- Where: -
- To change it: One loot or recipe each.

### LEAD-044: Lightning bottle costs 200,000 FE
- Date, status: 2026-12-27, Active
- Decided by: lead; the user said "you decide for them when they have questions"
- Choice: RECIPES-034 stays: 200,000 FE a bottle, so 800,000 for an Energized Core.
- Why: Close to the mod's own enchanted book at 1,000,000. It is a guess until someone tries it with a real power plant.
- Instead of: A lower or higher cost without a test.
- Where: `99c_later_ages.py`
- To change it: One number in the recipe.

### LEAD-045: Agents ask at once and keep working
- Date, status: 2026-12-27, Active
- Decided by: user: "i wanted you to be more proactive in answering the questions so that they can have more done by the time you review"
- Choice: A question goes to the lead by message the moment it comes up. The agent works on with everything else, and takes its own recommendation where that is easy to undo.
- Why: Questions waited until every agent had stopped.
- Instead of: Questions in the final report.
- Where: `RULES.md`
- To change it: The rule in `RULES.md`.

### LEAD-046: Undead Revamped's mobs break no doors
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Combat Designer's advice; the user said "you decide for them when they have questions"
- Choice: None of the 13 mobs of Undead Revamped that can break doors does so any more. Vanilla zombies keep their rule on Hard.
- Why: Bases have to stay liveable (`DESIGN.md`), and these mobs did it on every difficulty.
- Instead of: Leaving it, so that only iron doors hold.
- Where: `worldtiers`, switch `undead_break_doors`
- To change it: Set the switch to `true`.

### LEAD-047: Old steel tools keep repair and heads
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Equipment Designer's advice; the user said "you decide for them when they have questions"
- Choice: Immersive Engineering steel tools that players own keep press repair, handle bonus and loose heads. New heads only make Create Alloyed's tools.
- Why: Existing items keep working (LEAD-039).
- Instead of: Removing the line, after which a broken head could never be repaired.
- Where: `alloygear_modular.json`, the line marked `"old": true`
- To change it: Remove that line and build `alloygear`.

### LEAD-048: Wolfram is made in the mixer
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Recipe Engineer's advice; the user said "you decide for them when they have questions"
- Choice: `convergence:compacting/wolfram_nugget` becomes a `create:mixing` recipe with the same inputs, heat, lava, output and chance. The id stays.
- Why: With nine or more nuggets in the basin, the press packs ingots first and the line stops growing (read from Create's code). The mixer never packs.
- Instead of: Asking players for a basin filter.
- Where: `99b_renewables.py`
- To change it: The recipe type in that module and in `tools/expected.py`.

### LEAD-049: The Hollow Marshal carries a light blue banner
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Visual Designer's advice; the user said "you decide for them when they have questions"
- Choice: Light blue instead of black.
- Why: Black on a dark mob can hardly be seen in front of Ashen's nether bricks. Light blue matches the circle of its Mark.
- Instead of: Black.
- Where: `worldtiers`, the list `ELITES`
- To change it: One word there.

### LEAD-050: The Creative Blaze Cake needs a kairite gear
- Date, status: 2026-12-27, Active
- Decided by: lead, on the World Designer's advice; the user said "you decide for them when they have questions"
- Choice: One `upfall:kairite_gear` in the cake, in place of one of its two precision mechanisms.
- Why: The Upfall comes before the gauntlet (`DESIGN.md` 2), but the cake could be made without entering it.
- Instead of: Leaving the Upfall for Age VII; an item from an Upfall boss.
- Where: `convergence:mechanical_crafting/creative_blaze_cake`, `90_capstone.py`
- To change it: One key in that recipe, its gate in `tools/expected.py` and the quest line.

### LEAD-051: The Outer Lands stay optional in Age IV
- Date, status: 2026-12-27, Active
- Decided by: lead, on the World Designer's advice; the user said "you decide for them when they have questions"
- Choice: Nothing in Age V needs them. They count for tier 4 and become a must in Age VII through the Primordial Pearl.
- Why: Otherwise a maze boss would block the main path, against `DESIGN.md` 3 rule 5.
- Instead of: A Primordial Pearl in the skyward key.
- Where: `upfall:skyward_key`, unchanged
- To change it: Add the pearl to that recipe.

### LEAD-052: The tier quests name the first two elites
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Quest Designer's advice; the user said "you decide for them when they have questions"
- Choice: One sentence each on Slagback (tier 1) and the Hollow Marshal (tier 2), none on the other seven. It ships only if both pass their game test.
- Why: Players should know them before they meet them.
- Instead of: Saying nothing until all nine are built.
- Where: `qc_tiers.py`, QUESTS-051
- To change it: Take the two sentences out.

### LEAD-053: Terminite gets the numbers of netherite
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Equipment Designer's advice; the user said "you decide for them when they have questions"
- Choice: EQUIPMENT-029: sword 8, a full set 20 armor and 12 toughness.
- Why: It opens in Age V since change 7 and was weaker than netherite of Age III.
- Instead of: Leaving it as a collector's piece.
- Where: `alloygear` list
- To change it: Five lines there.

### LEAD-054: Maze bosses also give an Upgrade Orb
- Date, status: 2026-12-27, Active
- Decided by: lead, on the World Designer's advice; the user said "you decide for them when they have questions"
- Choice: WORLD-040. To be watched: a beaten maze grows back after 5 minutes.
- Why: Nothing forces a player into the mazes in Age IV, and the old loot was mostly gold nuggets.
- Instead of: Leaving the loot; forcing players in.
- Where: `99e_maze_rewards.py`
- To change it: If mazes are quick to repeat, lower the orb first.

### LEAD-055: Two early finds go
- Date, status: 2026-12-27, Active
- Decided by: lead, on the World Designer's advice; the user said "you decide for them when they have questions"
- Choice: WORLD-035 and 036: netherite scrap instead of a finished netherite sword in the battleground graves, millstones instead of crushing wheels in one workshop form.
- Why: Both skipped a gate.
- Instead of: Leaving them as lucky finds.
- Where: World's module, new chunks only
- To change it: As written in the two entries.

### LEAD-056: Uses for kairite and dragon bone
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Recipe Engineer's advice; the user said "you decide for them when they have questions"
- Choice: RECIPES-043: a kairite gear on a brass casing gives a Rotation Speed Controller, dragon bone blocks crush to bone meal and some ender dust.
- Why: Closes W8.
- Instead of: Both without a use.
- Where: `99c_later_ages.py`
- To change it: The last block there.

### LEAD-057: New elites stay off until the first two pass
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Combat Designer's advice; the user said "you decide for them when they have questions"
- Choice: COMBAT-037 and 038 (Packleader, Cinder Herald) are accepted as built and stay switched off. They go in once Slagback and the Hollow Marshal pass in the game.
- Why: The first two are the trial of the shared code.
- Instead of: Switching on four untested elites.
- Where: `ELITES`
- To change it: The switch of each elite.

### LEAD-058: The five remaining elites are built switched off
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Progression Architect's advice; the user said "you decide for them when they have questions"
- Choice: All elites of Ages IV to VI are built now, switched off, and go in after the first two pass.
- Why: One test then covers all nine, and Ages IV to VI are not left without elites.
- Instead of: Waiting for the first test before building.
- Where: `worldtiers`, `ELITES`
- To change it: The switch of each elite.

### LEAD-059: QA owns the bugs in our own mods
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Progression Architect's advice; the user said "you decide for them when they have questions"
- Choice: B13, B15, B16, B18 are repaired; B11, B12, B14 measured first. B10 goes to the Equipment Designer.
- Why: The brief asks to optimize inventory and synchronization, and nobody owned them.
- Instead of: Leaving them as notes.
- Where: `QA.md` 5
- To change it: -

### LEAD-060: One TECHNICAL.md, written by QA
- Date, status: 2026-12-27, Active
- Decided by: lead, on the Progression Architect's advice; the user said "you decide for them when they have questions"
- Choice: From the git history; each owner checks their part.
- Why: Deliverable 14 was missing and had no owner.
- Instead of: A part from each agent, which would repeat itself.
- Where: `TECHNICAL.md`
- To change it: -

### LEAD-061: Boss moves and phases wait for a later version
- Date, status: 2026-12-27, Active
- Decided by: lead (the user left all choices to the lead)
- Choice: Bosses keep their own moves. Only health, damage and limits change in this version.
- Why: New moves need code inside other mods, which breaks easily with their updates. The nine elites bring new moves, and the new boss values are not played yet.
- Instead of: New moves for the main bosses now.
- Where: `COMBAT.md`
- To change it: A task of its own after the first play-through.

### LEAD-062: B17, B19 and B20 of our own mods
- Date, status: 2026-12-27, Active
- Decided by: lead (the user left all choices to the lead)
- Choice: B17 is confirmed and repaired, because its marks grow with every world. Of B19 only the old recipes after `/reload` and the reflection in every frame are repaired. B20 is only watched in the two-player test.
- Why: The first can grow without end, the rest of B19 hardly costs anything, and B20 looks right in the code.
- Instead of: Repairing all; leaving all.
- Where: `QA.md` 5
- To change it: -

### LEAD-063: No Cursed Pyramid in the drylands
- Date, status: 2026-12-27, Active; replaces the drylands part of LEAD-033
- Decided by: lead (the user left all choices to the lead)
- Choice: `natures_spirit:drylands` leaves the pyramid's biomes. Blooming, lively and scorched dunes and the stratified desert stay, and so does the tundra for the Frosted Prison.
- Why: In the game, over 12 sites, 27% of the ground in the drylands was more than 8 blocks off, against 15% in the desert. The lively dunes had 18%. One site there hung up to 21 blocks over a river, but the prison hangs 20 blocks in its own snowy plains.
- Instead of: Removing the lively dunes too; keeping all five.
- Where: `gen/modules/95c_cataclysm_biomes.py`
- To change it: Add the biome to `DUNES` there. Only new chunks change.

### LEAD-064: Limb damage stays as it is
- Date, status: 2026-12-27, Active; LEAD-065 replaces the part about the chest
- Decided by: lead (the user left all choices to the lead)
- Choice: Legendary Survival Overhaul keeps its limb settings: a broken limb costs a heart, a badly hurt chest means 20% more damage.
- Why: They were in the pack before the rework, and a night in a bed heals all limbs.
- Instead of: Removing the Vulnerability effect from the chest.
- Where: `config/legendarysurvivaloverhaul-common.toml`, EQUIPMENT-032
- To change it: If the first real boss fights are too hard, take the effect off the chest first.

### LEAD-065: A badly hurt chest no longer doubles damage
- Date, status: 2026-12-27, Active, goes into the sixth build
- Decided by: lead (the user left all choices to the lead)
- Choice: The chest gets no Vulnerability effect any more. A broken chest still costs a heart. All other limb effects stay, also Hard Falling for hurt legs.
- Why: LEAD-064 counted on 20% more damage, as the effect's text says. The mod's code multiplies by 1 + 0.2 x level + 1, so by 2 at the lowest level, against nearly every source. That breaks the balance table. Read in `CommonNeoForgeEvents.onEntityHurt`, and seen in the game as 16 instead of 8 and 28 instead of 14. Hard Falling has the same fault, but only for falls, which a player can avoid.
- Instead of: Keeping it; repairing the formula in a mod of our own.
- Where: `config/legendarysurvivaloverhaul-common.toml`, `[body-damage.body-parts-effects.chest]`
- To change it: Put the effect, its level and its threshold back into the three lists.

### LEAD-066: No elite is immune because of its base mob
- Date, status: 2026-12-27, Active
- Decided by: lead (the user left all choices to the lead)
- Choice: An elite never gets Resistance V or more, the level that stops all damage. Lower levels stay.
- Why: Slagback lived through a killing blow in one of four test runs. A Heavy gives itself Resistance XXI whenever it blocks or roars, until a hit from behind stuns it (`TheheavyEntityIsHurtProcedure`, `TheheavyOnEntityTickUpdateProcedure`), and it blocks after nearly every hit. In a test made for it, 12 of 12 lived through a killing blow in the middle of a fight. Nothing shows a player why, and it works against Slagback's own rule: walk around it or wait.
- Instead of: Taking the whole block away; changing only Slagback; changing ordinary Heavies too.
- Where: `worldtiers/Elites.immune`; test `nexustest/Elites.blocks`
- To change it: Remove `Elites.immune`.

### LEAD-067: The Packleader's banner is an item, not a block
- Date, status: 2026-12-27, Active
- Decided by: lead (the user left all choices to the lead)
- Choice: An elite's sign whose block has no model of its own (a banner) is hung as an item display. All others stay block displays.
- Why: A block display draws nothing for a banner in 1.21.1, so the banner was never to be seen, riding or not. The picture test counted it all the same; now it refuses a block that cannot be drawn.
- Instead of: Another block for the banner; the banner on its head, as the Hollow Marshal has it.
- Where: `worldtiers/Tiers.Sign.item`, `worldtiers/Elite.hang` and `paint`, `nexustest/EliteLooks.drawn`
- To change it: The block of the sign in `ELITES`.

### LEAD-068: The Gale Tyrant's ring waits after a slipstream
- Date, status: 2026-12-27, Active
- Decided by: lead (the user left all choices to the lead)
- Choice: The ring of feathers begins only after 30 ticks without another move.
- Why: It began one or two ticks after the slipstream, around a player who was still flying. In one of six rings a player who did nothing slid four blocks out of a safe middle two blocks wide and took all four hits.
- Instead of: A wider middle; no pull in the slipstream; a gentler test.
- Where: `worldtiers/TyrantMoves.PlumeRing.CALM`; test `nexustest/TrialElites.rings`
- To change it: `CALM`

### LEAD-069: Cursed Pyramid and Frosted Prison stand closer together
- Date, status: 2026-12-27, Active
- Decided by: lead, by the rule set before the measurement (the user left all choices to the lead)
- Choice: Both get the grid 40/25 instead of 80/50 (WORLD-042).
- Why: In the middle of three worlds the nearest pyramid was 6,060 blocks from 0 0 and the nearest prison 6,433, over the limit of 6,000. With the new grid the three worlds give 3,632 to 15,396 and 1,136 to 4,070. One world has no fitting desert nearby, so there the pyramid stays 15,400 blocks away; no grid can change that.
- Instead of: Leaving the grid; more biomes for the pyramid.
- Where: `gen/modules/95e_arena_spacing.py`, `DENSER`
- To change it: `DENSER`. Only new chunks change, and in a world begun before the change the buildings of the old grid stay.

### LEAD-070: A player's config.zip as the pack's default
- Date, status: 2026-12-28, Active
- Decided by: user ("make my config server default"); what to leave out: lead
- Choice: `sorted.json` (inventory sorted, crates, cabinets, baskets, freezers and the repository count as storage), `livinghorizons.json` (tufts 0.11, pebbles 0.30, fallen leaves 0.19) and Jade's two new tooltips come from the zip. The other 550 files were equal to the pack's.
- Why: these are all the settings that really differ.
- Instead of: taking the whole folder. It is older than two later wishes of the user, so `enableSeasonalGrassAndFlowerGrowth` stays false and `crimsonPatrolChance` stays 15.0 with its day and tier rule. Also left out: Nexus' dark theme (personal), its quest book (older), lists the mods wrote about that player's own chests and worlds.
- Where: `minecraft/config/`
- To change it: edit those four files

### LEAD-071: Alchemy grows brass from brass
- Date, status: 2026-12-28, Active
- Decided by: user (the objection, and asking for a better link), lead (how)
- Choice: One brass ingot in the crucible with 10 Metallum and 5 Instrumentum becomes two. It stays on the first page of Alchemical Metallurgy.
- Why: Before, one copper and one flint made a brass ingot, so Age II opened without a Blaze Burner, zinc or a mixer. Now the first ingot is Create's, and alchemy saves the zinc and the blaze afterwards. The aspects are what an ingot is worth, so melting brass down gains nothing.
- Instead of: A research page that asks for an ingot first and then keeps the cheap recipe (built, then dropped: a lock, not a link); removing the recipe.
- Where: `gen/modules/86b_last_copies.py`, recipe `thaumaturge:crucible/ingot_brass`
- To change it: The catalyst and aspects in that module.

### LEAD-072: Speed without giving up the look
- Date, status: 2026-12-30, Active
- Decided by: user (more FPS), lead (how)
- Choice: Fog, coloured shadows and all other effects stay as the user set them. Only lookups whose result cannot matter are left out of the shader (`CHEAP_LOOKUPS`), models are written to the card in one piece again, and the minimap remembers which pack holds a mob's texture.
- Why: On a GTX 1080 Ti the fog is the dearest effect (2.7 of 16 ms at 2560x1440), but it is most of the pack's mood. The models were a plain fault: Sodium 0.8.15 renamed a method and compares vertex formats exactly, so with a shader pack every mob went in vertex by vertex.
- Instead of: Computing the clouds' shadow in fog for every second step only (saved 0.1 ms and changes the picture, so dropped); turning fog or coloured shadows off.
- Where: `tools/packs/eclipse.patch` (`lib/settings.glsl`), `shaderfixes/FastModels`, `shaderfixes/PackStacks`
- To change it: comment `CHEAP_LOOKUPS` out in the shader; start with `-Dshaderfixes.fastmodels=false`

### LEAD-073: Java keeps its garbage collector
- Date, status: 2026-12-30, Active
- Decided by: lead
- Choice: `instance.portable.cfg` stays with G1.
- Why: On 8 real threads G1 is good enough: 126 fps over new land, the slowest hundredth of the frames 21 ms, 263 ms of pauses in 25 s. The stutter seen first (76 fps, 81 ms) came from the test container, whose quota stopped all threads at once. Generational ZGC has no pauses, but one of two runs with it ran out of its 8 GB and froze for a whole second.
- Instead of: `-XX:+UseZGC -XX:+ZGenerational`.
- Where: `instance.portable.cfg`; test `FrameCost`, part `fly`, with `run.py --jvm=`
- To change it: `JvmArgs` in that file; players who have the pack already keep theirs, `setup.py` would have to change it.

### LEAD-074: A closed world ignores late chunk work
- Date, status: 2026-12-30, Active
- Decided by: lead
- Choice: Chunk updates for a world that has stopped, asked for by another thread, do nothing.
- Why: Leaving a world and opening another soon after ended the game ("Async update chunks"). Voxy World Gen handed in requests of the world that was left. Its licence allows no changes to it, so the check sits in Minecraft's own class.
- Instead of: a patch to Voxy World Gen; leaving the mod out.
- Where: `worldrules`, `ClosedWorldMixin`; test `Final`, part `closed`
- To change it: take the mixin out of `worldrules.mixins.json`
