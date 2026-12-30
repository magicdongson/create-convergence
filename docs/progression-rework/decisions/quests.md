# Decisions: Quest Designer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 012 were written after the plan was finished, from `QUESTBOOK.md`.

### QUESTS-001: Purple chalk takes ender dust
- Date, status: 2026-12-27, Active
- Decided by: this agent. The user was shown six open questions and answered "can you just decide". Also in the lead's log as LEAD-024
- Choice: `occultism:crafting/chalk_purple_impure` takes `c:dusts/ender_pearl` instead of `c:dusts/end_stone`
- Why: `craft_foliot` and `craft_djinni` are drawn with purple chalk. With changes 8 to 10, End stone comes only from the End, so spirit storage and the miners would slip from Age IV to Age V
- Instead of: leaving the Endermite's End stone (undoes change 8), or moving Occultism to Age V
- Where: `QUESTBOOK.md` section 10. Built by the Recipe Engineer with changes 8 to 10
- To change it: that recipe and the text of `oc.colour`

### QUESTS-002: Mithril opens Age IV, the Enchanting Apparatus closes it
- Date, status: 2026-12-27, Active
- Decided by: this agent, as in QUESTS-001. Also LEAD-025
- Choice: `ars_nouveau:enchanting_apparatus` takes four `create_wizardry:mithril_nugget` in place of its gold nuggets, besides the electrum of change 4. `m.mithril` opens the age in the book
- Why: every part of the apparatus came from Age III or earlier, so the age could end as it opened. Nuggets come only from washing Crushed Mithril, nine from one piece
- Instead of: opening with the Precision Mechanism (it closes Age II already), or arcane ingots (iron or gold with essence, no gate)
- Where: `QUESTBOOK.md` sections 4.2 and 10, `DESIGN.md` section 11
- To change it: the recipe, the lines of `ar.apparatus`, the texts of `m.mithril` and `ar.apparatus`

### QUESTS-003: No Nether Star by luck in Thaumaturge
- Date, status: 2026-12-27, Active
- Decided by: this agent, as in QUESTS-001. The lead widened it in LEAD-022
- Choice: change 12 also covers the rare crate, the rare urn and the five maze rewards
- Why: the same star at 1 in 2453 stands in each. The star opens Age VI
- Instead of: only the rare loot bag, which leaves seven other ways
- Where: `QUESTBOOK.md` section 10, `DIMENSIONS.md` 5.4
- To change it: the loot tables. No quest text names this chance

### QUESTS-004: Five duplicate quests go
- Date, status: 2026-12-27, Active
- Decided by: this agent, as in QUESTS-001
- Choice: `p.vault`, `t.vault`, `u.rod`, `s.mana`, `s.salvage` are removed. `b.vault`, `e.rod`, `m.mana` and `m.arcaneingot` stay. Ids in `QUESTBOOK.md` section 6
- Why: same item, same lesson. One pick-up ticked both
- Instead of: keeping them for the rewards. Other double items stay, because they teach something else each time
- Where: `QUESTBOOK.md` sections 3.5 and 6
- To change it: put the quest back under the same key. It gets its old id, so old progress would show again

### QUESTS-005: Names of the tier advancements
- Date, status: 2026-12-27, Active
- Decided by: this agent, as in QUESTS-001
- Choice: `worldtiers:tier_1` to `worldtiers:tier_6`. At login a player gets all of them up to the world's tier
- Why: the page of the world tiers completes by them. Without the login rule a friend who joins late sees an empty page
- Instead of: a kill task for each deed, which would show the player's deeds and not the world's tier
- Where: `QUESTBOOK.md` 4.3. Built by the Combat Designer in `worldtiers`
- To change it: the mod and the tasks of `wt.1` to `wt.6`

### QUESTS-006: The cake in the last armor quest stays
- Date, status: 2026-12-27, Active
- Decided by: this agent, as in QUESTS-001
- Choice: `s2.set` keeps its Creative Blaze Cake
- Why: it comes after everything else, so it skips nothing that is still ahead
- Instead of: food only. It is the one reward in the book that hands over a gated item
- Where: `quest_rewards.py`, row `s2.set`
- To change it: that row

### QUESTS-007: A page is an age
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved by the lead (LEAD-026)
- Choice: every quest needed for the closing item of an age lives on that age's page. Things from a mod's own guide appear as links. Guides are not sorted by age
- Why: the percentage of the page then tells how far the age is
- Instead of: one page per mod with a map on top (today's book), where the Blaze Burner of Age I sits in Age II
- Where: `QUESTBOOK.md` 4.1 and 4.2
- To change it: move the quest. Its id stays, because it depends on the key only

### QUESTS-008: Lines are advice, nothing is locked
- Date, status: 2026-12-27, Active
- Decided by: user, for the old book (their exact words were not looked up). Kept by this agent
- Choice: the hidden chapter `open` and "one dependency is enough" stay
- Why: the order of the ages comes from recipes, not from the book
- Instead of: locking each age behind its closing quest
- Where: `quest_engine.py`
- To change it: the engine. Every line in the book would have to be checked again

### QUESTS-009: Closing quests
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved with the plan
- Choice: a gear of size 2, the subtitle "This ends the ... Age", a last paragraph that says so, about double experience. No new reward item
- Why: the end of an age has to be visible. A new reward slot could be claimed again by everybody who finished the quest before
- Instead of: a separate checkmark "Age finished", which asks for a click and proves nothing
- Where: `QUESTBOOK.md` 4.1 and 7
- To change it: the quests `b.burner`, `b.precision`, `e.tesla`, `ar.apparatus`, `uf.enter`

### QUESTS-010: The Upfall closes Age V, the cake stays on the last page
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved with the plan
- Choice: `uf.enter` ends Age V, and the key is a step before it. `c.cake` closes Age VI but stays on the page `convergence`
- Why: the Upfall is the goal of the key. Eleven trophy quests point at the cake
- Instead of: ending with `uf.key`, or moving the cake and its trophies to the gauntlet
- Where: `QUESTBOOK.md` 4.2
- To change it: size, subtitle and text of those quests

### QUESTS-011: Factory quests ask for the input
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved with the plan
- Choice: a factory quest wants a stack of what goes into the line, not of the product
- Why: nobody ticks it with a lucky find
- Instead of: a stack of the product, or a checkmark
- Where: `QUESTBOOK.md` 4.4. Built in step 9
- To change it: the tasks of `e.fac.*`, `k.fac.amber`, `b.fac.wolfram`

### QUESTS-012: 18 new quests, no more
- Date, status: 2026-12-27, Active
- Decided by: this agent, approved with the plan
- Choice: the list in `QUESTBOOK.md` section 6. Among them the first netherite ingot and pickaxe, Eyes of Ender and one page for the world tiers
- Why: each closes a hole in the order. The book already has more than a thousand quests
- Instead of: a quest for every changed recipe
- Where: `QUESTBOOK.md` section 6
- To change it: add or drop a quest. Dropping one after release loses its id

### QUESTS-013: Moved quests keep today's reward and experience
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `uf.frame` gets its present reward as a `HAND` row; `b.basin`, `b.mixer`, `b.empty` keep 40 and `boss.necro` 150 experience, written at the quest
- Why: rewards and experience follow the page. In the trial build these five changed by moving alone
- Instead of: letting the new page decide, so two players would get different amounts for the same quest
- Where: `quest_rewards.py`, `qc_main.py`, build step 3
- To change it: those rows and numbers

### QUESTS-014: The Upfall counts as stage 5 for rewards
- Date, status: 2026-12-27, Active
- Decided by: this agent, following LEAD-004
- Choice: page `upfall`, `upfall:dense_cloud`, `upfall:mist_gel` and `upfall:cloudberry_seeds` go from stage 6 to 5
- Why: the Upfall now comes before the gauntlet
- Instead of: leaving 6, which would stop the build for `uf.enter` on the Skyward page
- Where: `quest_rewards.py`
- To change it: `CHAPTER`, `REFUND`, `STAGE` there

### QUESTS-015: Pages are laid out at each step, not at the end
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: the five changed age pages get new positions in `quest_layout.json` with every step. The main line is fixed at height 0 from left to right, the rest is placed around it by the same method as `quest_layout.py`
- Why: each commit then has a readable page. The plan had all layout in step 11
- Instead of: leaving quests on top of each other until step 11. `quest_layout.py` itself would also move the main line
- Where: `quest_layout.json`, build steps 3 and 4
- To change it: that file; positions carry no progress

### QUESTS-016: The Outer Lands quest asks for a beaten maze
- Date, status: 2026-12-27, Active
- Decided by: this agent; the lead asked for a beaten maze (DESIGN.md section 11, W10)
- Choice: `th.hierophant` keeps its id, reward and place at the end of the branch. Its task changes from `kill:thaumaturge:eldritch_hierophant` to `item:thaumaturge:primordial_pearl`, its title to "The Heart of the Maze"
- Why: the Hierophant is the boss in one maze of eight. Every maze boss leaves a pearl for each player who took part (`DIMENSIONS.md` 3.3). No other task fits: the mod has no advancement for a beaten maze
- What it means for players: whoever finished the quest keeps it, and nothing can be claimed twice. The old task was one kill, so nobody can have it half done. Whoever has not finished it needs a pearl in the inventory. Somebody who beat another boss before and spent the pearl has to beat one more maze. This follows from how the ids work and was not tested in game
- Instead of: a new key (would lose finished progress), or four kill tasks at once (needs luck again)
- Known gap: until W7 is merged, a pearl can also come from loot bags, crates and urns, very rarely. The fall of any maze boss ends the quest, but only the Hierophant is a deed for world tier 4. The tier page has to say so (step 8)
- Where: `qc_magic.py`, build step 4
- To change it: the task there

### QUESTS-017: Warden and Golem of the maze become side quests
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `th.ewarden` and `th.egolem` are marked optional and come after `th.hierophant` instead of before it. Texts say "one maze in four"
- Why: each is the boss of only 4 mazes in 16, so the main branch would still wait for luck. The old texts had them as guards on the way to the master, which is wrong
- Instead of: removing them, which would lose two ids
- Where: `qc_magic.py`
- To change it: their lines and `opt`

### QUESTS-018: The Harbinger waits for the Wither at the fight, not at the eye
- Date, status: 2026-12-27, Active
- Decided by: this agent. Differs from the plan, which had the line at `boss.mech.eye`
- Choice: `boss.mech.kill` leans on `ar.wither`, and its text says the boss sleeps until it gets a Nether Star
- Why: the eye recipe `cataclysm:mech_eye` has no star. The star wakes the boss (`The_Harbinger_Entity.class` uses it, `PROGRESSION.md` lists it as his key)
- Instead of: the line at the eye, which would claim a wrong ingredient
- Where: `qc_main.py`
- To change it: that line

### QUESTS-019: Texts of the sample page only as far as they are true today
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Age III has the sample texts, without cincinnasite, electronic components, the two Precision Mechanisms and the Lightning Bottle. `e.component`, `e.bottle`, the factories and the lines for changed recipes are not in yet
- Why: those recipes are not merged. The book must be right after every commit
- Instead of: writing the final text now and waiting for the recipes
- Where: `qc_main.py`, steps 5 to 9
- To change it: the steps 5 to 9 add them

### QUESTS-020: The electrum quest already shows the silver recipe
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `e.electrum` shows `createaddition:mixing/electrum` instead of `convergence:mixing/electrum_from_mithril`, and no longer waits for mithril
- Why: the recipe exists today and stays after change 23. So removing the mithril recipe cannot break this quest's picture any more
- Instead of: changing it in the same merge as change 23, as the plan said
- Where: `qc_main.py`
- To change it: that quest. `m.mithril` still says it can replace silver, until change 23

### QUESTS-021: Subtitles name where an age opens
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `a.alloy`, `b.brass`, `e.rod`, `m.mithril`, `k.eyes`, `g.intro` say "This opens the ...". `c.cake` says "This ends the Boss Gauntlet" and keeps its size 2.5
- Why: same words at both ends of a page. The plan named only some of them
- Instead of: the old jokes in these subtitles ("Deep ore", "Eight eyes, eight bosses")
- Where: `qc_main.py`
- To change it: the `sub` of those quests

### QUESTS-022: The Electronic Component quest comes with step 5
- Date, status: 2026-12-27, Active
- Decided by: this agent. Differs from the plan, which had it in step 7
- Choice: `e.component` (`5603BDD7BF9F45D9`) is in the book now, and `e.accum` leans on it
- Why: change 6 is built, so the accumulator takes two components today. The component's own recipe exists already
- Instead of: a text that asks for a part no quest explains
- Where: `qc_main.py`, `quest_rewards.py`
- To change it: that quest

### QUESTS-023: The apparatus text starts with its parts
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `ar.apparatus` first names the Precision Mechanism, the electrum and the four mithril nuggets, and says where nuggets come from. How to use it stands below the line. It leans on `m.mithril` and `e.electrum`
- Why: rule "one clear step first". Nobody guesses that nuggets come from washing Crushed Mithril
- Instead of: a line to `wz.nugget` in the code. `tools/quest_flow.py` adds that one by itself
- Where: `qc_main.py`
- To change it: that quest

### QUESTS-024: The arcane main line runs straight, its crafts hang below
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `m.anvil` and `m.arcaneingot` stand below the line from `m.mithril` to `ar.apparatus`
- Why: the new line would run through both of them
- Instead of: leaving out the line, which hides that mithril is needed
- Where: `quest_layout.json`
- To change it: positions there

### QUESTS-025: The Skyward Key names its gyroscopes without a line of its own
- Date, status: 2026-12-27, Active
- Decided by: this agent. Differs from the plan, which had a line `k.gyro` to `uf.key`
- Choice: only the text of `uf.key` names the two Gyroscopic Mechanisms
- Why: `uf.key` leans on `k.levitite`, and that on `k.gyro`. A second line says nothing new and crosses the page
- Instead of: the extra line
- Where: `qc_main.py`
- To change it: the needs of `uf.key`

### QUESTS-026: Eldritch Eyes and their mithril are part of the maze quest
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `th.hierophant` says each of the four eyes takes a mithril ingot, and leans on `m.mithril`
- Why: the infusion `thaumaturge:infusion/eldritch_eye` takes one now, and there is no quest for the eye
- Instead of: a new quest for the eye, which the plan does not have
- Where: `qc_magic.py`
- To change it: that quest

### QUESTS-027: Mithril's quest names its new jobs
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `m.mithril` no longer speaks of electrum. It tells players to keep some ingots for gyroscopes and Eldritch Eyes. `wz.mithril` points to the nuggets of the Enchanting Apparatus
- Why: change 23 took the old use away, and changes 3 and 4 gave new ones
- Instead of: only deleting the half sentence
- Where: `qc_main.py`, `qc_magic.py`, `qc_web.py`, `qc_immersive.py`, `quest_art.py` (a sample card used the removed recipe)
- To change it: those texts

### QUESTS-028: `m.arcaneingot` goes back above the main line
- Date, status: 2026-12-27, Active
- Decided by: this agent. Changes part of QUESTS-024
- Choice: `m.anvil` stands below the line from `m.mithril` to `ar.apparatus`, `m.arcaneingot` above it
- Why: of 24 tries by the layout tool this one has the fewest crossings, 2, and no line runs through a quest. Both below gave 4
- Instead of: the positions of step 5
- Where: `quest_layout.json`
- To change it: positions there

### QUESTS-029: The deed line is written in one place
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `qc_tiers.py` adds "This victory opens world tier N" to the eleven deed quests by itself
- Why: one list holds the deeds, so a new deed changes one line
- Instead of: the same sentence by hand in four files, as the plan said
- Where: `qc_tiers.py`
- To change it: the list `TIERS` there

### QUESTS-030: Tier 4 already says that any maze boss counts
- Date, status: 2026-12-27, Active
- Decided by: this agent, after LEAD-041
- Choice: `wt.4` names any boss that ends a maze, and links to `th.hierophant` for all of them. This closes the gap named in QUESTS-016
- Why: LEAD-041. In the merged data (`96b_world_tiers.py`) only the Hierophant counts so far, so the text is ahead of the mod until the Combat Designer adds the others
- Instead of: waiting, or naming the Hierophant only
- Where: `qc_tiers.py`
- To change it: the row "Thin Sky"

### QUESTS-031: Where The Dungeon is found
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `z.dungeon` sends players below Y -30 in the whole Overworld, not to dripstone caves. It is a side quest, and `wt.1` names the Clogger first
- Why: the mob has no spawn entry. It stands in `bossroom.nbt` (1 in 1500 chunks, up to Y -30) and `bigbossroom.nbt` (1 in 1150 chunks, up to Y -40), both for `#is_overworld`. COMBAT.md says dripstone caves; the rooms are only built of dripstone
- Instead of: the old draft text
- Where: `qc_world.py`, read from `theundeadrevamped-1.8f`
- To change it: that quest

### QUESTS-032: Little experience and small rewards for tier quests
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: 30 experience times the tier, 630 for all six, with food, torches and up to three golden apples
- Why: everybody in the world receives the tier at login, also those who did nothing. The deed itself pays the fighter
- Instead of: 100 times the tier, as in the trial build
- Where: `qc_tiers.py`, `quest_rewards.py`
- To change it: `xp` and the rows `wt.*`

### QUESTS-033: Every closing quest points to the next world tier
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `b.burner`, `b.precision`, `e.tesla`, `ar.apparatus`, `uf.enter` list `wt.1` to `wt.5` under "Next"
- Why: the same at every end. The plan had it only at `b.burner`
- Instead of: one page being different
- Where: `qc_main.py`
- To change it: `nxt` of those quests

### QUESTS-034: A fixed text for where the Primordial Pearl comes from
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `th.hierophant` has its own line in `quest_hints.py`
- Why: the generated line in `quest_sources.json` still named crates and urns, which lost the pearl
- Instead of: waiting for the lead to generate that file again
- Where: `quest_hints.py`
- To change it: that line

### QUESTS-035: A fifth factory quest, for mithril
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: new side quest `m.fac.mithril` (`56F92D9B8F3CF308`) in `arcane`: 64 sourcestone, 80 experience, 4 source gems and a source berry pie
- Why: the lead asked to explain the mithril line. The plan of 18 new quests had none, because the recipe was not ruled yet
- Instead of: a note inside `m.mithril`, which is long enough
- Where: `qc_main.py`, `quest_rewards.py`
- To change it: that quest

### QUESTS-036: How the seed nugget is explained
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: both texts say "One nugget goes in and comes back every time", and then where the first nugget comes from
- Why: the lead asked for one plain sentence. Without the second one, players would look for a way to craft the first
- Instead of: words like "seed" or "catalyst"
- Where: `b.fac.wolfram`, `m.fac.mithril`
- To change it: those texts

### QUESTS-037: A warning about loose wolfram nuggets
- Date, status: 2026-12-27, Replaced by QUESTS-052
- Decided by: this agent
- Choice: `b.fac.wolfram` tells players in red to set the Basin filter to the nugget
- Why: `agents/recipes.md`: from nine loose nuggets on, the press may make an ingot. Read from the code there, not tried in game
- Instead of: silence until the test
- Where: `qc_main.py`
- To change it: that line, after the test by the QA Engineer

### QUESTS-038: The order checker skips factory quests as sources
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `tools/quest_flow.py` ignores the task of quests with the subtitle "Factory"
- Why: a factory asks for its input. The checker took `m.fac.mithril` for the quest that teaches sourcestone, and tied `ar.core` and `ar.apparatus` to it
- Instead of: listing each wrong pair by hand
- Where: `tools/quest_flow.py`
- To change it: the condition on `sub`

### QUESTS-039: Tier 4 tells players to beat every Giant Taintacle
- Date, status: 2026-12-27, Active
- Decided by: this agent, after the Combat Designer's final list of deeds
- Choice: `wt.4` says that only the last Giant Taintacle counts. It keeps the advancement `worldtiers:tier_4` as its task, and `th.hierophant` stays the one link for all five maze bosses
- Why: the Taintacles come in a swarm of three or more, and only the last one standing is the deed. A kill task would count the first
- Instead of: a kill task, or a link for each maze boss
- Where: `qc_tiers.py`
- To change it: the row "Thin Sky"

### QUESTS-040: The steel armor quest keeps its id and asks for Alloyed's chestplate
- Date, status: 2026-12-27, Active
- Decided by: the lead (the item), this agent (the text)
- Choice: `ie.armor` asks for `alloyed:steel_chestplate`. It keeps key, place and reward. The text says that the armor of Immersive Engineering is gone
- Why: EQUIPMENT-017 removed the old recipe, so the quest could not be finished. Who finished it before keeps it
- Instead of: a new quest on the Alloyed page
- Where: `qc_immersive.py`
- To change it: that quest

### QUESTS-041: Rune quest names Fire Essence instead of Burning Ashes
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `m.rune` names Dying Ember and Fire Essence for the fire rune
- Why: change 55 took the ashes out of `irons_spellbooks:fire_focus`. Fire Essence stands in that tag (`30_irons.py`)
- Instead of: naming only the ember
- Where: `qc_main.py`
- To change it: that text

### QUESTS-042: New recipes may change a reward item, never the number of rewards
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: four old quests give another item in an old slot, because the generator picks rewards from the recipe (`k.smart`, `k.gbearing`, `wz.casing`, `ie.armor`). `ia.rifle` would have got a third reward, so its two old ones are now fixed by hand
- Why: the id of a reward comes from the quest and the slot. Another item in the same slot cannot be claimed again, a new slot can
- Instead of: fixing all five by hand, or letting the new slot in
- Where: `quest_rewards.py`, `quest_engine.py`
- To change it: the row of `ia.rifle`

### QUESTS-043: Void Metal is no longer an optional quest
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `th.void` counts for its page, and `boss.void.eye` waits for it
- Why: change 30 puts two void metal ingots into the Void Eye. A step of the main line cannot hang on a side quest
- Instead of: a link without a line, which hides why the eye cannot be built
- Where: `qc_magic.py`, `qc_main.py`
- To change it: those two quests

### QUESTS-044: The Leviathan and Ignis: build two eyes
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: the kill quests name the Abyssal Sacrifice and the Burning Ashes, say what is laid on which altar, and advise to build two eyes
- Why: changes 48, 49 and 53 make the eye a part of the item that wakes the boss. Until now no quest named these items. The altars are from `COMBAT.md`
- Instead of: the planned sentence "do not throw your last one", which names no reason
- Where: `qc_main.py`, BOSS list
- To change it: those two rows

### QUESTS-045: The upper netherites lean on mithril, iesnium and nimbusite
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `an.gold`, `an.emerald` and `an.diamond` name the new part and hang from its quest
- Why: EQUIPMENT-012 put these metals into the ingots
- Instead of: only a new text
- Where: `qc_guides.py`
- To change it: those three quests

### QUESTS-046: Lightning Bottle: the price stands in the text
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `e.bottle` says 200,000 FE and advises to charge a battery first
- Why: LEAD-044 sets the price. A player with a small generator would think that nothing happens
- Instead of: no number
- Where: `qc_main.py`
- To change it: that text, if the price changes

### QUESTS-047: The big picture follows the seven ages
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: eight rows: the first days and one row per age. The middle box is the page of that age, the boxes beside it are guides that fit there. New boxes: Lairs, Boss gear, World tiers
- Why: the old seven stages had flight and steam armor in one row and the Upfall after the bosses
- Instead of: moving only the Upfall
- Where: `qc_flow.py`, STAGES and NODES
- To change it: those two lists

### QUESTS-048: The book says "age", and "tier" only for the world
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: "The Seven Tiers" became "The Seven Ages". The strip shows the closing item of the ages III and V, and mithril for IV, because the apparatus has no clear flat picture
- Why: with world tiers in the pack, "tier" would mean two things
- Instead of: keeping both
- Where: `qc_main.py`
- To change it: those texts

### QUESTS-049: The gauntlet quests show the health of each boss
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: base health of `COMBAT.md` times `health_multiplier` of `cataclysm-common.toml`: 702, 800, 810, 840, 780, 466, 810, 960. The first page explains the limit for damage
- Why: the numbers help to judge a fight, and without the limit a strong weapon looks broken
- Instead of: only words like "hard"
- Where: `qc_main.py`, BOSS list
- To change it: those rows, whenever a multiplier changes. Nothing checks this by itself

### QUESTS-050: Good gear stands in the world tiers
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: each tier quest names what is worth wearing next, from `EQUIPMENT.md` section 7
- Why: every age has gear with a function of its own, and the book did not say so
- Instead of: a page of its own, or a line in every armor quest
- Where: `qc_tiers.py`, GEAR
- To change it: that list

### QUESTS-051: The two built elites are named in tiers 1 and 2
- Date, status: 2026-12-27, Active
- Decided by: the lead (LEAD-052), on the advice of this agent. It ships only if both elites pass their game test
- Choice: `wt.1` names the Slagback and `wt.2` the Hollow Marshal, with how to know them. The other seven are not named
- Why: their files are merged now, and a player who meets one should understand it. They have not run in a game yet
- Instead of: waiting for the test
- Where: `qc_tiers.py`
- To change it: those two sentences

### QUESTS-052: The wolfram line uses the mixer
- Date, status: 2026-12-27, Active
- Decided by: the lead (LEAD-048)
- Choice: `b.fac.wolfram` says "mix", hangs from `b.mixer` as well, and no longer warns about the Basin filter
- Why: the mixer never packs loose nuggets into an ingot
- Instead of: the warning of QUESTS-037
- Where: `qc_main.py`
- To change it: that quest

### QUESTS-053: The cake hangs from the Kairite Gear
- Date, status: 2026-12-27, Active
- Decided by: the lead (LEAD-050), the texts by this agent
- Choice: `c.cake` needs `uf.kairite` and says where the gear comes from. `uf.kairite` tells players to keep one. The gear is never a reward
- Why: the cake now takes one gear in place of one precision mechanism
- Instead of: a new trophy quest for the gear, which would ask for the same item twice
- Where: `qc_main.py`, `qc_new.py`, `quest_rewards.py`
- To change it: those quests

### QUESTS-054: The maze says that it can wait
- Date, status: 2026-12-27, Active
- Decided by: this agent, after LEAD-051
- Choice: `th.hierophant` says that nothing before the last armor needs the maze
- Why: the Outer Lands stay optional until Age VII, and the big text looked like a duty
- Instead of: making the quest optional, which would change the percentage of its page
- Where: `qc_magic.py`
- To change it: that sentence

### QUESTS-055: Seven texts get the numbers of their recipes
- Date, status: 2026-12-27, Active
- Decided by: this agent, after a wrong count found by the Progression Architect
- Choice: `b.empty` four Iron Sheets (was six). `fs.canteen` one iron ingot (was two). `a.wolfram` and `u.raw` 9 to 12 nuggets from one raw wolfram (was 12 to 18). `e.cap` one capacitor in the Mech Eye (was "some more"). `pp.overlock` three rounds (was seven). `ar.thread` seven essences and a Magebloom (the Magebloom was missing)
- Why: these are the numbers in the recipe files of the mods and of `gen/modules/10_wolfram.py`
- Instead of: changing the recipes to fit the texts
- Where: `qc_main.py`, `qc_world.py`, `qc_pixel.py`, `qc_magic.py`
- To change it: the text of that quest. If a recipe changes, its text has to follow

### QUESTS-056: The book says how to call a boss again
- Date, status: 2026-12-27, Active
- Decided by: this agent, on the advice of the Progression Architect
- Choice: `g.intro` names the five bosses that leave a Boss Respawner and take one more Eye, and the three that work differently. `s2.core` says that the full set takes four cakes
- Why: four cakes need several bosses four times, and nothing in the book said how to get a second fight. The five entity classes of Cataclysm hold the respawner and their eye, and `respawner = true` stands for all five in the config. Not seen in game
- Instead of: a line at each of the eight eyes
- Where: `qc_main.py`, `qc_super.py`
- To change it: those two texts

### QUESTS-057: All nine elites are named at their tier
- Date, status: 2026-12-27, Active
- Decided by: the lead confirmed that the nine are switched on; the texts by this agent
- Choice: `wt.1` to `wt.5` give each of the seven new elites its sign or place and one hint for the fight. The Slagback's line adds that it can always be hurt from behind (LEAD-066). `wt.intro` says that elites are rare and that no quest asks for one. Their drops are not named
- Why: each has a move that looks unfair until you know the answer. All nine came by a natural spawn at their tier in the lead's game run
- Instead of: a quest for each elite, which would ask for rare spawns; a list of drops, which would make them look like a needed source
- Where: `qc_tiers.py`
- To change it: the text of that tier in `TIERS`

### QUESTS-058: Eighteen more double quests become one each
- Date, status: 2026-12-28, Active
- Decided by: the lead, after the user reported duplicate quests in play. Goes further than QUESTS-004
- Choice: seven boss drops of page VII (the ones the Spoils page asks for too), six of the Kaleidoscope page, `hd.board`, `l.canteen`, `l.purified`, `nx.pack` and `nx.heal` are folded into the quest that asks for the same item. A link to it stands in their old place, so both pages stay complete. What only the old text said moved into the quest that stays
- Why: one pick-up ticked two or three quests, mostly with the same title. The book has 1,088 quests now, counting the hidden one
- Instead of: keeping them for the second reward. Items asked for twice for a different lesson stay, for example the Mechanical Arm at the Enchanting Apparatus
- Where: `quest_merge.py`, used by `gen_quests.py`. Their lines in `quest_rewards.py` are gone
- To change it: take the line out of `MERGE` (or the name out of `SPOILS`) and give the quest its reward line back. It gets its old id

### QUESTS-059: No reward finishes another quest
- Date, status: 2026-12-28, Active
- Decided by: this agent; the wish is the user's ("prevent one quest from completing another via their rewards")
- Choice: no reward is an item that any quest asks for. 74 items were, in 574 rewards of 497 quests. One table, `INSTEAD`, swaps each for something of about the same worth that nobody asks for: raw iron for iron ingots, lanterns for torches, rabbit hide for leather, copper sheets for iron sheets, steel plates for steel ingots. The generator stops when a reward is an item of another quest, or brings an advancement of another quest by being held or eaten. The one exception is the Creative Blaze Cake of the full Convergence Armor: that armor already took four of them
- Why: every quest is open from the start, and an item quest counts what lies in the inventory, however it came there
- Instead of: a mod that remembers which items were a reward. It would have to mark the stacks, so they no longer stack with others, or count per player and be wrong as soon as the items went through a chest. "Only from crafting" and "hand in" would undo quests for people who find or buy the item. A reward can still be worked into something a quest asks for; that is playing
- Where: `quest_rewards.py` (`INSTEAD`, `MAY_FINISH`, `finishers`, `problems`). The ids of quests, tasks and rewards are the same, so what was claimed stays claimed
- To change it: the line in `INSTEAD`. The generator says when a new quest needs one or an old line is no longer needed

### QUESTS-060: The book tells everything once (second round)
- Date, status: 2026-12-28, Active
- Decided by: this agent; the wish is the user's ("remove duplicate quests or unify sections")
- Choice: 21 quests go. Ten asked for an item another quest already asks for (`MERGE`), eleven explained what another quest explains (`TOPIC`): graves, EMI, TreeChop, biome titles, cosmetic armor, the pocket calendar, the skill menu and its tab in Nexus, wolfram and mithril nuggets. What only the lost quest said moved into the one that stays, and a link stands at the old place on other pages. Texts that stood in many quests (how an Eye is thrown, how an Upgrade Orb is made) stand once in the quest before them
- Why: one pick-up ticked two quests, and the same tip was read two or three times
- Instead of: a different item for each twin, which only hides the double. The two kitchen chapters stay apart: one is the way through the Kaleidoscope kitchen, the other the farm and the Farmer's Delight dishes; they link to each other
- Where: `quest_merge.py`, and the texts in `qc_main.py`, `qc_magic.py`, `qc_tech.py`, `qc_guides.py`, `qc_world.py`
- To change it: take the line out of `MERGE` or `TOPIC`; a quest that comes back needs a reward line in `quest_rewards.py` again. No id of a quest that stays has changed
### QUESTS-061: Each tier page says what changes, why, and what to expect, in numbers
- Date, status: 2026-12-28, Active
- Decided by: this agent; the wish is the user's (say what changes in "The World Is Changing" if it is not told elsewhere)
- Choice: the first page of `tiers` explains elites once; each tier quest lists its own elites with health, hit and drops. Tier 2 has a page on the crimson patrols (from day 20). Names, health and hits are read from `96b_world_tiers.py` when the book is made
- Why: numbers typed by hand go wrong as soon as the table changes
- Instead of: one long page about all tiers, which gives away what comes later
- Where: `qc_tiers.py`
- To change it: the numbers in `gen/modules/96b_world_tiers.py`, the words and drops in `qc_tiers.py`
### QUESTS-062: Taming is told where you meet the creature, with one new quest for the basics
- Date, status: 2026-12-28, Active
- Decided by: this agent; the wish is the user's (add taming info to the fitting quests)
- Choice: foods, odds and gains stand in the quest of each creature (dinosaurs, Cataclysm pets, familiars, horses, Legendary Monsters); the Naturalist animals stand in the Whistle quest. One new quest, `an.pets` (any tamed animal), holds the basics and the vanilla animals. All numbers were read from the code of the installed versions
- Why: the vanilla animals had no fitting quest, and one quest per animal would be 40 more
- Instead of: a taming chapter, which would tell again what the other chapters tell
- Where: `qc_new.py`, `qc_main.py`, `qc_guides.py`, `qc_world.py`, `qc_magic.py`, `qc_occult.py`, `quest_rewards.py`, `quest_layout.json`
- To change it: edit the text; after an update of one of these mods the odds must be read again
### QUESTS-063: Eating animations are a mod of our own, for the player's side only
- Date, status: 2026-12-29, Active
- Decided by: this agent; the wish is the user's (Immersive Eating for every food, with a switch that is off by default)
- Choice: `mealtime`, GPL-3.0-only, built on ideas and two classes of Immersive Eating by XianYue and the Immersive_Eating Team. It only draws the hands while the game itself counts the meal. No packets, no items, nothing on the server
- Why: the original knows about 25 Kaleidoscope dishes, needs the server, changes the held food and has a timing of its own. Here a meal takes exactly as long as before, and a player with the switch off sees and does the same as without the mod
- Instead of: the original's own NeoForge 1.21.1 version (it exists on GitHub, branch `neoforge1.21.1`), which would leave some 500 foods without an animation
- Where: `convergence-src/mealtime`, test `QuestsMeals.java`
- To change it: remove `mealtime.jar`; nothing in a world depends on it
### QUESTS-064: How a food is eaten is told by rules, not by a list
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: eight kinds (bite, nibble, skewer, spoon, fork, chopsticks, sip, gulp), chosen from the use animation, what is left over, words in the id, how full the picture is and how quickly it is eaten. Bites are taken out of the item's own picture
- Why: a food of a new mod works by itself
- Instead of: a list per item, which is out of date with every update
- Where: `Kind.java`, `Food.java`, the poses in `Meal.java`
- To change it: add a word to one of the sets in `Kind.java`
### QUESTS-065: The authors' own animations stay, unchanged, for their dishes only
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: 25 Kaleidoscope dishes keep the models, textures and animations of the original. They are played faster or slower to fit the game's eating time
- Why: they are better than anything made by rule. Their licence (CC BY-NC-ND 4.0) allows passing them on unchanged, with the names, and not for money
- Instead of: using them for other foods or recolouring them, which that licence forbids
- Where: `res/assets/food`, `res/NOTICE`, `res/LICENSE-ASSETS`, `DishRenderer.java`
- To change it: delete `res/assets/food`; these dishes then get an animation by rule. This is needed if the pack ever earns money
### QUESTS-066: Off by default, with the switch under Accessibility
- Date, status: 2026-12-29, Active
- Decided by: this agent; "off by default" is the user's
- Choice: Options > Accessibility > Eating Animations, also in the mod's config screen and on a key without a default
- Why: the game keeps its other switches for movement on screen there
- Instead of: a key or a file only, which nobody finds
- Where: `Mealtime.java`; kept in `config/mealtime-client.toml`
- To change it: `define("enabled", false)` in `Mealtime.java`
### QUESTS-067: The meal has the hands while it is on screen
- Date, status: 2026-12-29, Active
- Decided by: this agent, agreed with the Combat and Recipes agents
- Choice: with the switch on, a meal wins over Punchy, through Punchy's own API. An open Hands-On Delight station wins over the meal. With the switch off, both do what they do without this mod. Dishes placed as blocks and eaten bite by bite have no animation
- Why: two mods must not move the same hands. A placed dish has no eating time to follow
- Instead of: a mixin into Punchy, which breaks with its next version
- Where: `Mealtime.java` (`punchy`), `Station.java`
- To change it: remove the call in `Mealtime.java`; Punchy then moves the hands as well
### QUESTS-068: The second brief's additions hang on the pages that lead to them
- Date, status: 2026-12-29, Active
- Decided by: the lead; "no page for Throwback alone" is the user's (BRIEF-2, 4.8)
- Choice: 30 quests in `qc_beyond.py`. Fight Club and the classes on Skills and Combat, the four moves on Cast and Forge, the three caves in The Underground, life crystals in Legendary Survival, mana crystals in Spells, the Redstone Golem beside brass, the Frightener with the Undead, the Hellmuncher and blood gold in the Nether, boss bags on Legendary Monsters, villages in The Wilds, Offgrid in Home. Two rows on the Mod Map. The bosses are side quests: nothing on the main line needs them
- Why: each thing is met while doing the work of that page, and each needs that page's machine or gem
- Instead of: one chapter per mod
- Where: `qc_beyond.py`, positions in `quest_layout.json`
- To change it: move a quest to another `into(...)`. Its id stays, so progress is kept
