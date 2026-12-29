# Decisions: Recipe Engineer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 019 and 028 were written afterwards, from the commits. Exact old and new recipes: `RECIPE-EXPORT.md`.

| No. | Decision | Status | By |
|---|---|---|---|
| RECIPES-001 | Where the changes live | Active | this agent |
| RECIPES-002 | Iron still makes terminite in BetterEnd's smelter | Active | this agent |
| RECIPES-003 | Golden sheets in the two vaults | Active | Progression Architect (item), this agent (amount) |
| RECIPES-004 | Cinder flour keeps the old numbers | Active | lead (item), this agent (numbers) |
| RECIPES-005 | One recipe for crushed end stone | Active | this agent, approved by the lead and the Progression Architect |
| RECIPES-006 | End stone does not multiply, apples make no chorus | Active | this agent, approved by the lead |
| RECIPES-007 | Amethyst from crying obsidian at 10% | Active | this agent, approved by the lead and the Progression Architect |
| RECIPES-008 | Wither roses at 1% | Active | this agent, approved by the lead |
| RECIPES-009 | Soul sand takes 250 ticks | Active | this agent, approved by the lead |
| RECIPES-010 | Silver from glance | Active | this agent (30%), Progression Architect (limit) |
| RECIPES-011 | Wolfram takes a nugget in | Active | this agent (form and numbers), approved by the Progression Architect and the lead |
| RECIPES-012 | Amber from bark and honey | Active | this agent, approved by the lead and the Progression Architect |
| RECIPES-013 | Our terracotta washing goes | Active | this agent, approved by the lead |
| RECIPES-014 | Nautilus shells and Heart of the Sea stay at 1% | Active | this agent, approved by the lead |
| RECIPES-015 | A hundred resources get no renewable | Active | this agent, approved by the lead and the Progression Architect |
| RECIPES-016 | Mithril: the seed recipe | Active | user ("Allow it, slowly"), lead (seed, limit of 1%), this agent (numbers) |
| RECIPES-017 | Mithril runs in the mixer | Active | this agent |
| RECIPES-018 | Dragon breath leaves the forager Pech without a replacement | Replaced by RECIPES-020 | this agent |
| RECIPES-019 | Maze rewards keep star and pearl | Replaced by RECIPES-021 | this agent |
| RECIPES-020 | A Pech sells no key | Active | lead (W2) |
| RECIPES-021 | Stars and pearls by luck | Active | lead (W6, W7) |
| RECIPES-022 | Bosses keep their pearl | Active | this agent |
| RECIPES-023 | The Possessed Endermite gives pearls and nothing of the End | Active | lead (end stone and ender eye), this agent (bricks) |
| RECIPES-024 | Purple chalk takes ender dust | Active | Quest Designer, confirmed by the lead |
| RECIPES-025 | The apparatus takes electrum and mithril | Active | lead, Quest Designer |
| RECIPES-026 | The eldritch eye takes a mithril ingot | Active | lead (W4) |
| RECIPES-027 | The Pyromancer Tower gives cinder flour | Active | lead (W1) |
| RECIPES-028 | Glance slabs still pay lead twice | Replaced by RECIPES-030 | this agent |
| RECIPES-029 | The other two mechanism chests also give golden sheets | Active | lead (chests), this agent (item) |
| RECIPES-030 | A glance slab gives half of a block | Active | lead (rule), this agent (form) |
| RECIPES-031 | The endermite's bricks are removed, not swapped | Active | lead (rule), this agent (form) |
| RECIPES-032 | Coconut halves keep their charcoal | Active | this agent |
| RECIPES-033 | The later changes sit in one module | Active | this agent |
| RECIPES-034 | What a bottle of lightning costs | Active | lead (change 42), this agent (numbers) |
| RECIPES-035 | The arcane sheet keeps its five sheets | Active | lead (change 44), this agent (form) |
| RECIPES-036 | The Laser Gatling takes one advanced component | Active | this agent |
| RECIPES-037 | Where the launcher's two mechanisms sit | Active | lead (change 33), this agent (place) |
| RECIPES-038 | Ashes of Ignis | Active | lead (change 49), this agent (form) |
| RECIPES-039 | One late metal in each Advanced Netherite alloy | Active | lead (LEAD-038), this agent (amount) |
| RECIPES-040 | The super template is deployed | Active | lead (LEAD-038), this agent (id) |
| RECIPES-041 | What hangs on the steel set that goes | Active | lead (LEAD-039), this agent (the rest) |
| RECIPES-042 | Bronze needs no heat, but still cinder flour | Active | lead (LEAD-040), this agent (check) |
| RECIPES-043 | W8: uses for kairite and dragon bone | Proposed | this agent, as a recommendation |
| RECIPES-044 | Three real recipe conflicts | Active | this agent, on the findings B21 to B23 of the QA Engineer |
| RECIPES-045 | Wolfram nugget: mixer instead of press | Replaced by RECIPES-046 | this agent, as a recommendation; asked of the lead on 2026-12-27, no answer yet |
| RECIPES-046 | Wolfram nugget runs in the mixer | Active | lead (LEAD-048), on this agent's recommendation |
| RECIPES-047 | A Kairite Gear in the Creative Blaze Cake | Active | lead (LEAD-050), on a finding of the World Designer; this agent (which of the two) |
| RECIPES-048 | The steel tool assemblies move to the Equipment Designer | Active | this agent, asked by the Equipment Designer |
| RECIPES-049 | The matrix checks its loot sources against the build | Active | this agent, on a finding and suggestion of the Progression Architect |
| RECIPES-050 | The Planarium Projector is hidden | Active | this agent, asked by the Visual Designer through the Progression Architect |
| RECIPES-051 | One more seed from a quarter of sliced fruit | Active | user (the wish), this agent (how) |

### RECIPES-001: Where the changes live
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: A recipe that one of our modules already writes is changed there. Everything else sits in two new modules: `99a_gates.py` (what closes a way around an age) and `99b_renewables.py`. Both start from the file as earlier modules left it, and stop the build when a loot table does not look as expected.
- Why: The generator refuses to write one id twice, and a mod update should be noticed, not silently skipped.
- Instead of: Rows spread over `30_irons.py`, `70_thaumaturge.py`, `88_occultism.py` as the audits suggest: harder to review and to undo as one set.
- Where: commits 2cc2f3b, 3edf701, f247dcb
- To change it: Remove a block from the module, run the generator

### RECIPES-002: Iron still makes terminite in BetterEnd's smelter
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `betterend:terminite_ingot` (iron and ender dust) stays. Only our basin recipe `convergence:mixing/terminite_from_iron` went (change 7).
- Why: The End Stone Smelter itself takes `betterend:thallasium_ingot`, so the End comes first anyway. The recipe model agrees: terminite needs the End.
- Instead of: Switching it off too: takes the mod's own recipe for no gain.
- Where: `84_end_nether.py`, commit 2cc2f3b
- To change it: Disable `betterend:terminite_ingot` in `99a_gates.py`

### RECIPES-003: Golden sheets in the two vaults
- Date, status: 2026-12-27, Active
- Decided by: Progression Architect (item), this agent (amount)
- Choice: `create_thaumaturgy:chests/engineers_vault` and `foundry_vault`: the finished Precision Mechanism becomes 2 to 4 `create:golden_sheet`, same weight 2. The electron tubes were in both already.
- Why: Gold sheets help with a mechanism. Wolfram nuggets, my first build, would have started the wolfram line without any ore. The amount follows the electron tubes beside it.
- Instead of: Wolfram nuggets (built in 3edf701, taken out in f247dcb); more electron tubes.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit f247dcb
- To change it: The item and count in the vault loop. No wolfram there while RECIPES-011 holds

### RECIPES-004: Cinder flour keeps the old numbers
- Date, status: 2026-12-27, Active
- Decided by: lead (item), this agent (numbers)
- Choice: `thaumaturge:blaze_powder_from_cinderpearl` 1; `create_thaumaturgy:milling/cinderpearl` 1 and 1 at 25%, 100 ticks; `create_ultimate_factory:crushing_scoria` 12.5%, 125 ticks. Only the item changed.
- Why: One change at a time. Cinder flour is cheap already (`create:crushing/netherrack`), so the old amounts cannot hurt.
- Instead of: Higher amounts, as flour is worth less than powder.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit 3edf701
- To change it: The three ids in the blaze powder block

### RECIPES-005: One recipe for crushed end stone
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead and the Progression Architect
- Choice: `aeronautics:crushing/end_stone_powder`: 450 ticks, 1 powder, end stone back at 50%, `minecraft:ender_pearl` at 4%. `create_ultimate_factory:compat/aeronautics_crushing_endstone` is off.
- Why: Two recipes shared one input and Aeronautics always won by name, so the pearl never dropped. Half the stone returns, so 4% a run equals Ultimate Factory's 8% for each stone used up.
- Instead of: Keeping Ultimate Factory's and switching off Aeronautics': the same result, but it takes the main mod's own recipe.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit 3edf701
- To change it: Chance and time there. The matrix holds the hourly numbers

### RECIPES-006: End stone does not multiply, apples make no chorus
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead
- Choice: `create_ultimate_factory:compat/aeronautics_mixing_endstonepowder` and `create_ultimate_factory:haunting_apple` are off.
- Why: The first turned 1 end stone into 1.5 each round without the dragon. The ending fan of Dragons Plus does both jobs once there is dragon breath.
- Instead of: A worse rate in the mixer: still End goods without the End.
- Where: `convergence-src/gen/modules/99b_renewables.py`, `convergence-src/gen/modules/99a_gates.py`
- To change it: Delete the `g.disable` line

### RECIPES-007: Amethyst from crying obsidian at 10%
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead and the Progression Architect
- Choice: `create_ultimate_factory:crushing_cryingobsidian`: `minecraft:amethyst_shard` 10% instead of 37.5%. The powdered obsidian stays.
- Why: At 37.5% one amethyst came back as three through source gems and fire essence. At 10% it comes back as 0.8.
- Instead of: Removing the shard (nothing wrong with a small one); 12.5% (exactly even, no margin).
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: Keep it under 12.5%, and run `dupe_check.py free`

### RECIPES-008: Wither roses at 1%
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead
- Choice: `create_ultimate_factory:haunting_witherrose`: 1% instead of 100%.
- Why: 1% is the number `DESIGN.md` uses for unique mob items. A rose opens no gate.
- Instead of: 25%, as change 46 first said; switching it off.
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: The chance in the loop

### RECIPES-009: Soul sand takes 250 ticks
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead
- Choice: `create_ultimate_factory:crushing_soulsand`: glowstone stays at 12.5%, with a `processing_time` of 250.
- Why: The jar misspells the field, so a whole stack was crushed at once. 250 is what stones of this kind take.
- Instead of: 125, the number in the misspelled field: twice as fast as its neighbours.
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: The time in that block

### RECIPES-010: Silver from glance
- Date, status: 2026-12-27, Active
- Decided by: this agent (30%), Progression Architect (limit)
- Choice: `oreganized:crushing/glance` gets a third output: `immersiveengineering:nugget_silver` at 30%. `oreganized:crushing/glance_recycling` gets none.
- Why: Real galena carries silver. The twin takes slabs, two for each glance, and would pay twice.
- Instead of: Silver on both, my first proposal; a recipe of its own.
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: The chance there

### RECIPES-011: Wolfram takes a nugget in
- Date, status: 2026-12-27, Active
- Decided by: this agent (form and numbers), approved by the Progression Architect and the lead
- Choice: `convergence:compacting/wolfram_nugget`, heated: 1 `subterrous:wolfram_nugget`, 4 `minecraft:deepslate`, 100 mB lava give the nugget back and 1 more at 50%. Net 8 deepslate for a nugget, 40 for a Precision Mechanism.
- Why: It must repeat the first wolfram, never hand it over. No chest, mob or trader gives any. **It grows on purpose**, paid in deepslate, lava and heat.
- Instead of: Deepslate in crushing wheels at 12.5% (rejected: gives the first nugget); a deployer wearing out a wolfram tool (more work for the player, and wear was not checked).
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: Chance and amounts there. Guess: nine loose nuggets in the basin may be pressed into an ingot first; a filter should prevent it

### RECIPES-012: Amber from bark and honey
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead and the Progression Architect
- Choice: `convergence:compacting/amber_from_bark`, heated: 9 `farmersdelight:tree_bark`, 100 mB `create:honey` give `thaumaturge:amber` at 30%.
- Why: Amber is pressed resin. The shape copies `create_ultimate_factory:compacting_coalblock`, nine in and 30% out. Levitite still needs the End through its powder.
- Instead of: Amber from the spirit miners only: far too slow for an airship.
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit f247dcb
- To change it: Chance and amounts there

### RECIPES-013: Our terracotta washing goes
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead
- Choice: `convergence:qol/splashing/terracotta` is gone; `create_ultimate_factory:splashing_terracotta` does it. The bamboo tray keeps its own.
- Why: Same input, same output, one of them never ran.
- Instead of: Switching off Ultimate Factory's.
- Where: `97c_qol.py`, commit f247dcb
- To change it: Fan flag of the terracotta row

### RECIPES-014: Nautilus shells and Heart of the Sea stay at 1%
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead
- Choice: `create_ultimate_factory:crushing_redsandstone` and `create_ultimate_factory:crushing_coral` unchanged.
- Why: Shells can be fished by machine, and the heart needs living coral. Both are slow.
- Instead of: Switching the heart off.
- Where: `RENEWABLES-MATRIX.md` section 1
- To change it: Override the recipe in `99b_renewables.py`

### RECIPES-015: A hundred resources get no renewable
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead and the Progression Architect
- Choice: 100 of 112 candidates rejected, aluminium deferred. Among the rejected: ancient debris, boss drops, elytra, dragon egg, echo shards.
- Why: Already renewable, hardly asked for, or tied to a fight or a place that a machine would empty of meaning. Each row gives its reason.
- Instead of: A route for every item, as the brief might be read.
- Where: `RENEWABLES-MATRIX.md`, `renewables.json`
- To change it: Change the row in `renewables.json`, run `renewables_matrix.py`

### RECIPES-016: Mithril: the seed recipe
- Date, status: 2026-12-27, Active: approved by the lead (LEAD-027) and the Progression Architect (`agents/progression.md`)
- Decided by: user ("Allow it, slowly"), lead (seed, limit of 1%), this agent (numbers)
- Choice: `convergence:mixing/mithril_scrap`, heated, 400 ticks: 1 `create_wizardry:mithril_nugget`, 8 `ars_nouveau:sourcestone`, 250 mB `create_wizardry:mana` give the nugget back and 1 `irons_spellbooks:mithril_scrap` at 5%. That is 0.6% of a scrap per sourcestone, 640 per ingot.
- Why: Close to netherite scrap at 0.5% a block, and 16 to 36 scrap an hour from one mixer (worked out, not measured). **It grows on purpose**, like wolfram. **Waits for the Progression Architect and the lead to approve the exact form.**
- Instead of: 8%, the limit; crushing wheels without a seed (withdrawn, a source gem is Age II); crushed mithril as the output (washes into arcane essence and loops).
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit 40dbca1
- To change it: Chance, time and mana there; not above 8% for 8 sourcestone

### RECIPES-017: Mithril runs in the mixer
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `create:mixing`, not `create:compacting`.
- Why: A press packs nine loose nuggets into a scrap, which would eat the seeds. The mixer has no such recipe, and no other basin recipe takes sourcestone.
- Instead of: The press, like wolfram.
- Where: `convergence-src/gen/modules/99b_renewables.py`, commit 40dbca1
- To change it: The recipe type

### RECIPES-018: Dragon breath leaves the forager Pech without a replacement
- Date, status: 2026-12-27, Replaced by RECIPES-020
- Decided by: this agent
- Choice: The row was removed (change 52).
- Why: The order said "take it out".
- Instead of: Another item in its place.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit a7d8593
- To change it: See RECIPES-020

### RECIPES-019: Maze rewards keep star and pearl
- Date, status: 2026-12-27, Replaced by RECIPES-021
- Decided by: this agent
- Choice: Change 54 covered the nine bags, urns and crates only.
- Why: The mazes are the Outer Lands, where the pearl belongs.
- Instead of: The star out of the mazes as well.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit a7d8593
- To change it: See RECIPES-021

### RECIPES-020: A Pech sells no key
- Date, status: 2026-12-27, Active
- Decided by: lead (W2)
- Choice: Forager: `minecraft:blaze_rod` becomes `create:cinder_flour`, `minecraft:dragon_breath` becomes `thaumaturge:quicksilver`. Stalker: `thaumaturge:eldritch_eye` becomes `minecraft:ender_pearl`. Tier and count stay.
- Why: Each of the three opened a dimension or its goods without the way there.
- Instead of: Removing the rows: the trader loses variety.
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: The `swaps` table

### RECIPES-021: Stars and pearls by luck
- Date, status: 2026-12-27, Active
- Decided by: lead (W6, W7)
- Choice: `minecraft:nether_star` out of the rare bag, urn and crate and the five maze rewards. `thaumaturge:primordial_pearl` out of all nine bags, urns and crates; the mazes keep it. `occultism:battlefield/minecraft/wither` stays.
- Why: No first star without the Wither, no pearl outside the Outer Lands.
- Instead of: nothing else on record
- Where: `convergence-src/gen/modules/99a_gates.py`, commit a7d8593 and the commit of this entry
- To change it: The two loops

### RECIPES-022: Bosses keep their pearl
- Date, status: 2026-12-27, Active: approved by the lead (LEAD-043)
- Decided by: this agent
- Choice: `thaumaturge:entities/cultist_portal_greater` and `thaumaturge:entities/taintacle_giant` are unchanged, although `DIMENSIONS.md` 5.4 lists them.
- Why: W7 names bags, urns and crates only, both are fights, and the World Designer found no natural spawn outside a maze.
- Instead of: Removing it there too.
- Where: `convergence-src/gen/modules/99a_gates.py`
- To change it: Add both tables to the pearl loop

### RECIPES-023: The Possessed Endermite gives pearls and nothing of the End
- Date, status: 2026-12-27, Active
- Decided by: lead (end stone and ender eye), this agent (bricks)
- Choice: `occultism:entities/possessed_endermite`: end stone becomes `minecraft:ender_pearl`, same count; `minecraft:ender_eye` and `minecraft:end_stone_bricks` are removed. The spider eyes keep the rest of the 25% roll.
- Why: The 1% of bricks was in no list, but it is End material from a ritual that costs dirt, stone and an egg.
- Instead of: Leaving the bricks, as I did in 2cc2f3b.
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: The two names in that block

### RECIPES-024: Purple chalk takes ender dust
- Date, status: 2026-12-27, Active
- Decided by: Quest Designer, confirmed by the lead
- Choice: `occultism:crafting/chalk_purple_impure`: `c:dusts/end_stone` becomes `c:dusts/ender_pearl`. In the pack that tag holds only `betterend:ender_dust`.
- Why: Without it, changes 8 to 10 would push spirit storage and the miners behind the End.
- Instead of: nothing else on record
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: Undo it only together with changes 8 to 10

### RECIPES-025: The apparatus takes electrum and mithril
- Date, status: 2026-12-27, Active
- Decided by: lead, Quest Designer
- Choice: `ars_nouveau:enchanting_apparatus`: 2 electrum ingots, 4 `create_wizardry:mithril_nugget`, 1 `create:precision_mechanism`, 2 sourcestone.
- Why: Mithril opens Age IV, the apparatus closes it. One piece of crushed mithril gives nine nuggets.
- Instead of: nothing else on record
- Where: `71_ars_nouveau.py`, the commit of this entry
- To change it: The keys `g` and `n`

### RECIPES-026: The eldritch eye takes a mithril ingot
- Date, status: 2026-12-27, Active
- Decided by: lead (W4)
- Choice: `thaumaturge:infusion/eldritch_eye`: `c:ingots/gold` becomes `irons_spellbooks:mithril_ingot`.
- Why: Makes Age IV true for the Outer Lands. The guardian's 5% drop stays, so a fight is still a second way.
- Instead of: Arcane ingot: can be made in Age I.
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: The component there

### RECIPES-027: The Pyromancer Tower gives cinder flour
- Date, status: 2026-12-27, Active
- Decided by: lead (W1)
- Choice: `irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies`: `minecraft:blaze_rod` becomes `create:cinder_flour`, weight 8 of 28.
- Why: An Overworld tower gave about four blaze rods a chest. With W2 and W3, the model finds no way to the End without the Nether.
- Instead of: nothing else on record
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: The entry there

### RECIPES-028: Glance slabs still pay lead twice
- Date, status: 2026-12-27, Replaced by RECIPES-030
- Decided by: this agent
- Choice: `oreganized:crushing/glance_recycling` unchanged.
- Why: Older than the rework, found by the Progression Architect. Nobody has ruled on it.
- Instead of: Halving its output.
- Where: `agents/recipes.md`, open points
- To change it: Override the recipe in `99b_renewables.py`

### RECIPES-029: The other two mechanism chests also give golden sheets
- Date, status: 2026-12-27, Active
- Decided by: lead (which chests, LEAD-028), this agent (item and amount)
- Choice: `create_thaumaturgy:chests/foundry_hall` and `create_thaumaturgy:chests/silent_engine`: the finished Precision Mechanism becomes 2 to 4 `create:golden_sheet`, weight unchanged (2 and 1). The Brass Colossus and `convergence:chests/legendary_station` keep theirs.
- Why: Same as RECIPES-003.
- Instead of: Electron tubes in the Silent Engine, which has none: one item for all four chests is easier to change.
- Where: `convergence-src/gen/modules/99a_gates.py`, the commit of this entry
- To change it: The vault loop

### RECIPES-030: A glance slab gives half of a block
- Date, status: 2026-12-27, Active
- Decided by: lead (a slab gives at most half, LEAD-030), this agent (form)
- Choice: New `convergence:crushing/glance_slab` for the three slabs: `create:crushed_raw_lead` and `immersiveengineering:nugget_lead` at 40% each. `oreganized:crushing/glance_recycling` keeps 80% each and now takes only whole blocks, stairs and walls. Two tags, `convergence:glance/slabs` and `convergence:glance/whole`, keep them apart.
- Why: Only slabs come two to a block. Stairs and walls are cut one to one.
- Instead of: Halving the one recipe for everything, which would punish bricks and stairs.
- Where: `convergence-src/gen/modules/99b_renewables.py`, the commit of this entry
- To change it: The two lists there. A new glance block of the mod has to be added by hand

### RECIPES-031: The endermite's bricks are removed, not swapped
- Date, status: 2026-12-27, Active
- Decided by: lead (nothing of the End, LEAD-029), this agent (form)
- Choice: The row `minecraft:end_stone_bricks` stays removed, as built in RECIPES-023.
- Why: LEAD-029 says the bricks become ender pearls. With the row gone the pearl is the only entry of that pool, with the same count, so the drops are the same.
- Instead of: A second pearl row at weight 1.
- Where: `convergence-src/gen/modules/99a_gates.py`, commit 331832b
- To change it: The loop over the two removed items

### RECIPES-032: Coconut halves keep their charcoal
- Date, status: 2026-12-27, Active: approved by the lead (LEAD-043)
- Decided by: this agent, as a recommendation; the lead asked to hear of such cases before any change
- Choice: `natures_spirit:charcoal_from_coconuts` stays: 1 `minecraft:charcoal` for a coconut, and also for each of its two halves or shells.
- Why: Charcoal is free from any log. Coconuts are farmed, and nothing turns charcoal back into one, so it is no loop.
- Instead of: Taking halves and shells out of the recipe.
- Where: the mod's own recipe; `agents/recipes.md`, open points
- To change it: Override the recipe in `99b_renewables.py` with `natures_spirit:coconut` as the only input

### RECIPES-033: The later changes sit in one module
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `99c_later_ages.py` holds changes 24 to 27 and the later ones, unless one of our modules already writes that recipe. It counts how often the old ingredient occurs and stops the build when the number is wrong.
- Why: Same reason as RECIPES-001: one set to review or undo.
- Instead of: Spread over the modules of each mod.
- Where: `convergence-src/gen/modules/99c_later_ages.py`; 37 is in `30_irons.py`
- To change it: Remove the line, run the generator. 24 to 27 and 37 belong together: without 24 the arcane casing skips brass

### RECIPES-034: What a bottle of lightning costs
- Date, status: 2026-12-27, Active
- Decided by: lead (change 42), this agent (numbers)
- Choice: `convergence:charging/lightning_bottle`: a Tesla Coil charges `minecraft:glass_bottle` with 200,000 FE, at most 2,000 FE a tick, so 5 seconds at full power.
- Why: Four bottles fill the 1,000 mB of an Energized Core, so a core costs 800,000 FE. The mod asks 1,000,000 FE for its enchanted book. **The number is a guess**, not measured against real power plants.
- Instead of: 4,000 FE as for cleaning copper: lightning would be free.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: `energy` in that recipe

### RECIPES-035: The arcane sheet keeps its five sheets
- Date, status: 2026-12-27, Active
- Decided by: lead (change 44), this agent (form)
- Choice: New tag `convergence:arcane_sheet_base` with the iron, golden, copper, sturdy and brass sheet of Create. The spout recipe takes it instead of the tag that also lists three filled buckets.
- Why: The mod's own tag is used for its buckets elsewhere, so it stays whole.
- Instead of: Taking the buckets out of the mod's tag.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The list there

### RECIPES-036: The Laser Gatling takes one advanced component
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `cataclysm:laser_gatling`: one `immersiveengineering:component_electronic_adv` for the one capacitor.
- Why: `PROGRESSION.md` 29 speaks of two capacitors. The real recipe holds one.
- Instead of: Making room for a second: dearer than ruled.
- Where: `92_links.py`, the commit of this entry
- To change it: The row in `SWAPS`

### RECIPES-037: Where the launcher's two mechanisms sit
- Date, status: 2026-12-27, Active
- Decided by: lead (change 33), this agent (place)
- Choice: The two andesite alloys in the third row became `create:precision_mechanism`. The two in the first row stay.
- Why: Beside the wooden grip, where the trigger is.
- Instead of: The outer two of the first row.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The pattern there

### RECIPES-038: Ashes of Ignis
- Date, status: 2026-12-27, Active
- Decided by: lead (change 49), this agent (form)
- Choice: `cataclysm:burning_ashes`: two by two, three `cataclysm:dying_ember` and `cataclysm:flame_eye`. `cataclysm:entities/ignited_revenant` always drops one ember.
- Why: The revenant dropped finished ashes every time, so an ember every time keeps the hunt worth it.
- Instead of: A chance for the ember.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The loot table there

### RECIPES-039: One late metal in each Advanced Netherite alloy
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), this agent (amount)
- Choice: One of the four added parts is `irons_spellbooks:mithril_ingot` (gold), `occultism:iesnium_ingot` (emerald) or `upfall:nimbusite_ingot` (diamond), in the mixer and the arc furnace. Three stay. The iron alloy is unchanged.
- Why: EQUIPMENT-012 says "one added part". The alloys build on each other, so a diamond alloy holds all three metals.
- Instead of: All four parts: 16 mithril ingots for a set at least.
- Where: `85b_metals.py`, the commit of this entry
- To change it: The table there

### RECIPES-040: The super template is deployed
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), this agent (id)
- Choice: `create_enchantment_industry:pressing/super_enchanting_template` is off. `convergence:deploying/super_enchanting_template` puts `cataclysm:witherite_ingot` on `create_enchantment_industry:super_experience_block`; both are used up.
- Why: A pressing recipe has room for one item only, so it had to be another type.
- Instead of: Keeping the old id for the new type: confusing in JEI.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The two recipes there

### RECIPES-041: What hangs on the steel set that goes
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-039), this agent (the rest)
- Choice: The nine recipes and five tool assemblies of Immersive Engineering's steel gear are off. Ten Protection Pixel recipes and two bayonets now take Create Alloyed's pieces. A steel head on `alloygear:treated_handle` gives Alloyed's tool. The old pieces are hidden in JEI, still work, and can still be smelted down.
- Why: Without this, every Protection Pixel suit and both bayonets could not be made, and a treated handle would fit no steel head.
- Instead of: Changing `89_protection_pixel.py` and `alloygear_modular.json`, which belong to the Equipment Designer.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The last block there. If the Equipment Designer edits those files, the block can shrink

### RECIPES-042: Bronze needs no heat, but still cinder flour
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-040), this agent (check)
- Choice: `alloyed:mixing/bronze_ingot` and `alloyed:mixing/bronze_ingot_x3` lose `heated`. Nothing else changes.
- Why: The recipe model gets both bronze and cinder flour without the Nether.
- Instead of: Dropping the flour as well.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The loop there

### RECIPES-043: W8: uses for kairite and dragon bone
- Date, status: 2026-12-27, Proposed
- Decided by: this agent, as a recommendation
- Choice: One `upfall:kairite_gear` on a brass casing gives a Rotation Speed Controller, beside the recipe with a Precision Mechanism. `betterend:dragon_bone_block` crushes to 6 bone meal, 3 more at 50%, and 1 `betterend:ender_dust` at 25%. Nimbusite already has its use in the netherite-diamond alloy (RECIPES-039). `upfall:fold_anchor` gets no recipe.
- Why: Both are extra ways, so nothing gets dearer. Dragon bone gives less bone meal (7.5 on average) than the bone block it is made from (9). By its own item text the Fold Anchor is a tool: it anchors your position and folds you back within 30 seconds. The numbers are a guess.
- Instead of: A kairite gear as a new required part: that would make the Upfall a gate for something you can build today. The Fold Anchor in a supergear: it would use up a working tool.
- Where: `convergence-src/gen/modules/99c_later_ages.py`, the commit of this entry
- To change it: The last block there

### RECIPES-044: Three real recipe conflicts
- Date, status: 2026-12-27, Active
- Decided by: this agent, on the findings B21 to B23 of the QA Engineer
- Choice: Flint takes its three gravel in an L. The rice bale of Farmer's Delight becomes `kaleidoscope_cookery:straw_block` everywhere: its recipe is off, horse feed takes the straw block, and a placed bale drops one. Immersive Engineering's general crusher recipes for gold and quartz ore leave out `minecraft:nether_gold_ore`, `thaumaturge:ore_quartz` and `thaumaturge:deepslate_ore_quartz`, which have their own.
- Why: Three gravel in a row are gravel slabs. Both bales are nine panicles, and only the straw block turns back into them. In the crusher no file shows which recipe wins; now each ore has one.
- Instead of: Four gravel in a square, as QA suggested: a press on a basin runs such squares, and it would take the gravel before `create:compacting/andesite_from_flint`, which has only three items.
- Where: `97c_qol.py`, `97b_one_kitchen.py`, `87_immersive.py` in `convergence-src/gen/modules`, the commit of this entry
- To change it: The flint line, the `rice_bale` line in `CANON`, the block "these ores have a crusher recipe of their own"

### RECIPES-045: Wolfram nugget: mixer instead of press
- Date, status: 2026-12-27, Replaced by RECIPES-046
- Decided by: this agent, as a recommendation; asked of the lead on 2026-12-27, no answer yet
- Choice: Same inputs, heat, output and chance, but `create:mixing`. The id `convergence:compacting/wolfram_nugget` stays. **Not built.**
- Why: Read in Create 6.0.10: a basin runs the fitting recipe with the most item ingredients, and the press also packs 3x3 recipes (`allowShapedSquareInPress` is on). Nine loose nuggets (9 items) go before ours (5 items). The mixer never packs, and no other mixing recipe in the build takes deepslate.
- Instead of: A filter on the basin: the player would have to know. Taking the packing recipe away from machines: other lines need it. Nine ingredients in our recipe: a tie, and no file shows who wins.
- Where: `convergence-src/gen/modules/99b_renewables.py`; needs one word in `tools/expected.py`, `APPROVED`, which belongs to the QA Engineer
- To change it: `create:compacting` to `create:mixing` in both files

### RECIPES-046: Wolfram nugget runs in the mixer
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-048), on this agent's recommendation
- Choice: RECIPES-045 is built: `convergence:compacting/wolfram_nugget` is `create:mixing`, with the same inputs, heat, lava, output and 50%. The id stays.
- Why: See RECIPES-045. It costs speed: worked out from Create's code, one mixer makes about 418 extra nuggets an hour at 64 rpm and 642 at 256 rpm, where the press on paper made 1,200 and 4,500. Amber from bark keeps the press: it takes nine bark, and no recipe packs bark.
- Instead of: See RECIPES-045.
- Where: `convergence-src/gen/modules/99b_renewables.py`, `tools/expected.py` (allowed by the lead), `renewables.json`, the commit of this entry
- To change it: A lower `processing_time` in the recipe if it is too slow; the type in the same places

### RECIPES-047: A Kairite Gear in the Creative Blaze Cake
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-050), on a finding of the World Designer; this agent (which of the two)
- Choice: In `convergence:mechanical_crafting/creative_blaze_cake` one `upfall:kairite_gear` takes the place of the right one of the two `create:precision_mechanism`. This is also kairite's use for W8; the recipe of RECIPES-043 stays as an extra way.
- Why: The Upfall comes before the gauntlet, and the cake could be made without going there. The gear needs no boss: `upfall:kairite_ore` in the Rustworks drops it, or nine dust do. Only the four creative items and the Convergence Core take the cake, and nothing on the way to the Upfall takes those.
- Instead of: -
- Where: `convergence-src/gen/modules/90_capstone.py`; gate in `tools/expected.py` (allowed by the lead); the commit of this entry
- To change it: `J` in the pattern there

### RECIPES-048: The steel tool assemblies move to the Equipment Designer
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the Equipment Designer
- Choice: `85i_modular_tools.py` stops naming the old steel tools, so the loop over the five tool assemblies leaves `99c_later_ages.py`. The rest of RECIPES-041 stays.
- Why: The Equipment Designer owns that module; by their check the output differs only in naming the tag `alloygear:handles` instead of its seven items.
- Instead of: Correcting it afterwards in my module, as before.
- Where: `99c_later_ages.py`, committed on `claude/rework-equipment-e2d726`, not here
- To change it: See their log

### RECIPES-049: The matrix checks its loot sources against the build
- Date, status: 2026-12-27, Active
- Decided by: this agent, on a finding and suggestion of the Progression Architect
- Choice: `renewables_matrix.py --build <output of gen/run.py>` compares every loot table named in `renewables.json` with the build, both ways: named but no longer giving the item, and giving it but not named. It stops with an error; `--fix` corrects the lists. 33 were out of date. Loot of elites that are switched off does not count as a source. `CONVERGENCE-README.md` is corrected too (changes 50 and 51); its owner is not named in `RULES.md`, the Progression Architect suggested this agent.
- Why: Loot changes come from several agents, so a list kept by hand falls behind.
- Instead of: Correcting the 16 tables the Architect found: the check found 17 more.
- Where: `renewables_matrix.py`, `renewables.json`, `CONVERGENCE-README.md`, the commit of this entry
- To change it: Leave `--build` out: the matrix is then written without the check. The words beside the lists (`alternatives`) stay handwritten

### RECIPES-050: The Planarium Projector is hidden
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the Visual Designer through the Progression Architect
- Choice: `ars_nouveau:planarium_projector` goes into the list of items that recipe viewers do not show.
- Why: It is a block inside the Planarium. No recipe, loot table or item tag names it, and it has no name.
- Instead of: Giving it a name and leaving it in the list: nobody can get it.
- Where: `convergence-src/gen/hidden_items.json`, the commit of this entry
- To change it: Take the line out

### RECIPES-051: One more seed from a quarter of sliced fruit
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), this agent (how)
- Choice: Slicing gives the usual slices and seed, and with a chance of 25% one more seed. Apple, pear, plum, orange, lemon, cherry, olive, black apple and gildfruit; on the chopping board, on a board on a contraption and in Create's saw.
- Why: Asked for with this number. A seed only grows into a tree that takes time, and nothing turns seeds back into fruit, so no circle: `dupe_check.py` finds none.
- Instead of: Melon and pumpkin, whose slices can be put together again: a free seed each time round. Coconuts plant themselves. Golden and honeyed apples, carrots and root fruit have no seed of their own.
- Where: data map `wildorchard:bonus_seed`, `BonusSeed.java`, `ChoppingBoardMixin`, `create/` recipes from `wildorchard/data.py`; test `Play`, part `seeds`
- To change it: `BONUS_SEED` in `data.py`, or the data map in a data pack for the board.

### RECIPES-052: Kaleidoscope's stations up close: an own mod, and every click stays Kaleidoscope's own use
- Date, status: 2026-12-29, Active
- Decided by: user (the wish: Hands-On Delight for Kaleidoscope Cookery), this agent (how)
- Choice: A new mod, Kitchen Hands, on the station library Diegesis that Hands-On Delight uses too. A click at a station is the same use of the block as before, only with the stack on the cursor instead of the one in the hand. Wok, stockpot, chopping board, millstone, steamer, shawarma spit, bamboo tray and teapot open; the recipe book beside them reads the game's own recipes.
- Why: Hands-On Delight knows only Farmer's Delight and its addons. Because Kaleidoscope's own code does the work, recipes, pack rules, wear of tools, advancements and claims need no second version, and deployers, pipes and contraptions never see a difference.
- Instead of: A copy of each station's rules in slots of its own, as Hands-On Delight has for Farmer's Delight: twice the rules, and each update of Kaleidoscope could break them.
- Where: `convergence-src/kitchenhands`; tests `Kitchen` (machines) and `KitchenByHand`
- To change it: `config/kitchenhands-client.toml` turns off any station for one player

### RECIPES-053: What does not open up close
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Stove, oil pot, grease crock, kitchenware racks, kitchen shelf, fruit basket and placed dishes stay one click. Nothing opens while sneaking or eating, with a steamer, tray or recipe sheet in the hand that belongs on the block, or at a teapot whose tea is ready.
- Why: Those are one click today; a camera flight would only make them slower. Eating belongs to Immersive Eating.
- Instead of: A station for every block of the mod.
- Where: `KitchenHands.opens`, item tag `kitchenhands:own_use`
- To change it: The tag for items, `opens` for the rest
