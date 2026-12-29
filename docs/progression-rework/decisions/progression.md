# Decisions: Progression Architect

Format and rules: `RULES.md`, "Decision log". Entries 001 to 018 were written afterwards, from my documents and messages. Numbers in brackets are changes in `PROGRESSION.md` section 8. "In the model" means the recipe graph in `tools/`; nothing here was tested in game.

| No. | Decision | Status |
|---|---|---|
| 001 | One closing item per age | Active |
| 002 | Six recipes make the closers real | Active |
| 003 | Gate the Tesla Coil, not the Energized Core | Active |
| 004 | The Wither and the Upfall belong to Age V | Active |
| 005 | End goods come from the End | Active |
| 006 | Six routes around an age stay | Active |
| 007 | Finds and slow renewables that stay | Active |
| 008 | Burning Ashes may stay in magic chests | Replaced by 010 |
| 009 | First stars, pearls and mechanisms are not found | Active |
| 010 | Two eyes become real keys | Active |
| 011 | Renewables matrix confirmed, silver with a limit | Active |
| 012 | Wolfram needs something made of wolfram | Active |
| 013 | Wolfram nuggets in two vaults | Replaced by 014 |
| 014 | No wolfram in the vaults | Active |
| 015 | Mithril starts from a mithril seed | Active |
| 016 | Exact mithril recipe approved | Active |
| 017 | The pech sells no dragon breath | Active |
| 018 | Blaze rods in chests may stay | Replaced by 019 |
| 019 | No blaze rods from the tower or the pech | Active |
| 020 | Mithril ingot in the eldritch eye: agreed | Active |
| 021 | How the model reads tags | Active |
| 022 | The merged build is sound | Active |
| 023 | Bronze belongs to Age I in the model | Active |
| 024 | Blaze Cake without Crushing Wheels is accepted | Proposed |
| 025 | Form of the route | Replaced by 027 |
| 026 | Eyes pay for rematches: leave it | Proposed |
| 027 | The test reads a plain table | Replaced by 028 |
| 028 | `route.json` stays the form of the route | Active |
| 029 | Ages II and III in a file of my own until QA takes them | Replaced by PROGRESSION-032 |
| 030 | A block gives only what its loot table names | Active |
| 031 | What to do with the demands nobody took up | Active |
| 032 | The steps of Ages II and III live in QA's route table | Active |
| 033 | The model reads the config switches of recipes | Active |
| 034 | One step of the scroll wheel moves one item | Active |
| 035 | Three magic skills, each about as strong as one piece of armor | Active |
| 036 | The wrench works on 100 more addon blocks, by list | Active |

### PROGRESSION-001: One closing item per age
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (LEAD-004)
- Choice: I `create:blaze_burner`, II `create:precision_mechanism`, III `createaddition:tesla_coil`, IV `ars_nouveau:enchanting_apparatus`, V `upfall:skyward_key`, VI `create:creative_blaze_cake`, VII the four Convergence pieces.
- Why: Each is needed later or shows the skill of its age. The draft's openers did not hold: the core is a hand craft, and essence is made in Age I.
- Instead of: The draft's list (Energized Core, arcane essence, gyro and the eight eyes as openers).
- Where: `PROGRESSION.md` 2 to 4
- To change it: The recipes of 002, the age pages of the quest book and the world tiers.

### PROGRESSION-002: Six recipes make the closers real
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (yes to 1 to 5 and 7)
- Choice: No kiln brass (1). Precision Mechanism in the coil (2), mithril ingot in the gyro (3), electrum in the apparatus (4), gyro in the Skyward Key (5), terminite only from thallasium (7).
- Why: In the live recipes each of these could be made ages too early.
- Instead of: Telling the order only through quests.
- Where: `PROGRESSION.md` 8, `99a_gates.py`
- To change it: One recipe each. 3 and 5 work together: without 3 the key no longer needs mithril.

### PROGRESSION-003: Gate the Tesla Coil, not the Energized Core
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead
- Choice: `irons_spellbooks:energized_core` keeps its recipe; the coil takes the mechanism.
- Why: The user chose Iron's original recipes.
- Instead of: A harder core.
- Where: change 2, B3
- To change it: One recipe.

### PROGRESSION-004: The Wither and the Upfall belong to Age V
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (LEAD-004)
- Choice: Wither, Skyward Key, Upfall, then the Cataclysm bosses.
- Why: The key takes a Nether Star, and the star wakes the Harbinger.
- Instead of: The old quest order, with the Upfall after the gauntlet.
- Where: `PROGRESSION.md` 2
- To change it: Quest pages and world tiers; the recipes allow both.

### PROGRESSION-005: End goods come from the End
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (LEAD-005)
- Choice: Conjured, mined and dropped end stone closed (8, 9, 10); blaze powder from cinderpearl and scoria closed (13, 14).
- Why: End stone opened levitite, shulker shells and the Void Eye together.
- Instead of: Closing each of those goods alone.
- Where: B2, B10, B11
- To change it: Reopening one of the three end stone ways opens all End goods.

### PROGRESSION-006: Six routes around an age stay
- Date, status: 2026-12-27, Active
- Decided by: this agent; the lead confirmed the vein (LEAD-017)
- Choice: Electrum from gold and silver (B5), mithril from the excavator vein (B6), the eldritch eye from an Overworld guardian at 5% (B7), iesnium by spirit trade (B12), early flight (B14), chorus fruit from Archie (B15).
- Why: Each costs a fight, a big machine or a high price, or opens no gate.
- Instead of: Closing everything, which leaves one path through the pack.
- Where: `PROGRESSION.md` 7
- To change it: One recipe, vein, trade or drop each. B7 is the only way to the Outer Lands without mithril.

### PROGRESSION-007: Finds and slow renewables that stay
- Date, status: 2026-12-27, Active
- Decided by: this agent; the lead confirmed the Colossus (LEAD-028) and netherite scrap (16)
- Choice: The Brass Colossus drops mechanisms (L2), crushing wheels stand in the workshop (L3), levitite in End chests (L6); netherite scrap from nether bricks at 0.5% (R6), Heart of the Sea and nautilus shell at 1% (R7), diamond from coal blocks (R8), skulls from the wild hunt (R9).
- Why: A boss or a trip pays for it, or it is slow.
- Instead of: Removing them.
- Where: `PROGRESSION.md` 7
- To change it: One table or recipe each. R6 and R9 are why netherite and the star do not need the Nether.

### PROGRESSION-008: Burning Ashes may stay in magic chests
- Date, status: 2026-12-27, Replaced by PROGRESSION-010
- Decided by: this agent
- Choice: `cataclysm:burning_ashes` stays in Iron's chests (L7).
- Why: Ignis' arena is in the Nether anyway.
- Instead of: Taking it out.
- Where: L7
- To change it: See 010.

### PROGRESSION-009: First stars, pearls and mechanisms are not found
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (LEAD-018, LEAD-022, LEAD-028)
- Choice: No star or pearl from bags, crates and urns (12, 54), no netherite from the sculksaur (15), no finished mechanism in the vaults (17).
- Why: Each closes an age or ties the armor to a place.
- Instead of: Keeping small chances.
- Where: `99a_gates.py`
- To change it: Loot tables.

### PROGRESSION-010: Two eyes become real keys
- Date, status: 2026-12-27, Active. Replaces 008
- Decided by: this agent (proposed), lead (LEAD-007; yes to 53 and 55)
- Choice: Abyss Eye in both sacrifice recipes, `cataclysm:abyssal_sacrifice` and `cataclysm:abyssal_sacrifice2` (48, 53). Flame Eye in `cataclysm:burning_ashes` (49), and the ashes leave the tag `irons_spellbooks:fire_focus` (55).
- Why: One open recipe or chest makes the key useless.
- Instead of: Locking the lairs by code, or leaving all eight eyes as guides.
- Where: `PROGRESSION.md` 3 and 8
- To change it: Three recipes and one tag. The ashes no longer work as a fire focus.

### PROGRESSION-011: Renewables matrix confirmed, silver with a limit
- Date, status: 2026-12-27, Active
- Decided by: this agent, asked by the lead (LEAD-014)
- Choice: Eight rows, two switch-offs and 100 rejections approved. Silver at 30% only on `oreganized:crushing/glance`.
- Why: The twin for recycling takes slabs, two from one block, and would pay twice.
- Instead of: Silver on both.
- Where: `agents/progression.md`, table per row
- To change it: `99b_renewables.py`

### PROGRESSION-012: Wolfram needs something made of wolfram
- Date, status: 2026-12-27, Active
- Decided by: this agent and the lead (LEAD-015); the form is the Recipe Engineer's
- Choice: Deepslate crushing rejected; `convergence:compacting/wolfram_nugget` approved.
- Why: The first wolfram is the gate of the Precision Mechanism.
- Instead of: A deployer whose wolfram tool wears out; more parts for the same effect.
- Where: `PROGRESSION.md` 8
- To change it: One recipe; see 014.

### PROGRESSION-013: Wolfram nuggets in two vaults
- Date, status: 2026-12-27, Replaced by PROGRESSION-014
- Decided by: this agent
- Choice: Change 17 put electron tubes and wolfram nuggets in place of finished mechanisms.
- Why: A find that helps without skipping.
- Instead of: Empty rows.
- Where: change 17
- To change it: See 014.

### PROGRESSION-014: No wolfram in the vaults
- Date, status: 2026-12-27, Active. Replaces 013
- Decided by: this agent, confirmed by the lead
- Choice: `create:electron_tube` and `create:golden_sheet` instead.
- Why: One nugget from a vault would start the recipe of 012. No loot table, structure or pech trade gives wolfram today. Villager trades were not checked.
- Instead of: 013.
- Where: change 17, `99a_gates.py`
- To change it: Only together with 012.

### PROGRESSION-015: Mithril starts from a mithril seed
- Date, status: 2026-12-27, Active
- Decided by: user ("Allow it, slowly"); the gate is this agent's and the lead's (LEAD-016)
- Choice: The recipe takes `create_wizardry:mithril_nugget` and gives it back.
- Why: Only the ore needs a netherite-tier pickaxe, so only an item of mithril proves the trip.
- Instead of: A source gem, arcane essence or netherite as gate; each comes without mithril.
- Where: `PROGRESSION.md` 8
- To change it: One recipe.

### PROGRESSION-016: Exact mithril recipe approved
- Date, status: 2026-12-27, Active
- Decided by: this agent and the lead (LEAD-027)
- Choice: `convergence:mixing/mithril_scrap` as the Recipe Engineer sent it: 8 sourcestone and 250 mB mana for 5% of a scrap.
- Why: 0.625% a sourcestone is under the 1% limit. In the model there is no nugget without raw mithril or its ore, so the vault's scrap cannot start it.
- Instead of: No other form was sent.
- Where: `99b_renewables.py`
- To change it: Chance and amounts in one recipe.

### PROGRESSION-017: The pech sells no dragon breath
- Date, status: 2026-12-27, Active
- Decided by: this agent (proposed), lead (yes to 52)
- Choice: `minecraft:dragon_breath` leaves `thaumaturge:thaumaturge/pech_trade/forager`.
- Why: Dragon breath runs the ending fan, which makes end stone and chorus fruit.
- Instead of: Closing the fan, which is a fair reward after the dragon.
- Where: change 52
- To change it: One trade; it opens the End goods again.

### PROGRESSION-018: Blaze rods in chests may stay
- Date, status: 2026-12-27, Replaced by PROGRESSION-019
- Decided by: this agent
- Choice: Close the pech's blaze rod (56), leave chest finds.
- Why: I took them for rare finds.
- Instead of: Changing the chests too.
- Where: section 8 G
- To change it: See 019.

### PROGRESSION-019: No blaze rods from the tower or the pech
- Date, status: 2026-12-27, Active. Replaces 018
- Decided by: World Designer (found it), lead (LEAD-020), this agent agrees
- Choice: W1 to W3. My change 56 is part of W2.
- Why: 018 was wrong. A Pyromancer Tower chest holds about four rods. The other Iron's chests I had listed hold none; that was the tag fault of 021. With W1 to W3 the End needs the Nether without exception in the model.
- Instead of: 018.
- Where: `DIMENSIONS.md` 5.1
- To change it: One table and two trades.

### PROGRESSION-020: Mithril ingot in the eldritch eye: agreed
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-021), checked by this agent
- Choice: No objection to `irons_spellbooks:mithril_ingot` in `thaumaturge:infusion/eldritch_eye`.
- Why: In the model an arcane ingot needs no andesite alloy, brass, burner or Nether. With mithril, only the guardian's drop leads around it.
- Instead of: A mithril nugget. It would ask for the ore itself, while an ingot can also come from the citadel vault's scrap. The vault is a hard Nether fight, so the ingot is fine.
- Where: `PROGRESSION.md` 8
- To change it: One infusion.

### PROGRESSION-021: How the model reads tags
- Date, status: 2026-12-27, Active
- Decided by: this agent; the World Designer found the fault
- Choice: `packdata.py` keeps a tag as steps, file by file, first what a file adds, then what it removes. A removal also takes out what an included tag brought.
- Why: Before, `irons_spellbooks:lootable_focus` still held the blaze rod in the model.
- Instead of: Correcting that tag by hand.
- Where: `tools/packdata.py`, `_tag` and `expand`
- To change it: Mod files are read in name order. The game's own load order was not checked; it matters only where one mod adds what another removes.

### PROGRESSION-022: The merged build is sound
- Date, status: 2026-12-27, Active
- Decided by: this agent (model run)
- Choice: Changes 24 to 55 need no correction. Every closing item from II on takes a part of an earlier age, nothing is impossible or circular, no new shortcut past an age.
- Why: 69 gates and the closer matrix, run on data generated from the merged branch.
- Instead of: Asking for another change to tie the burner, the coil or the apparatus harder. Those links are held by quests and tiers.
- Where: `PROGRESSION.md` 1, 4 and 5
- To change it: The recipes of 002.

### PROGRESSION-023: Bronze belongs to Age I in the model
- Date, status: 2026-12-27, Active
- Decided by: Equipment Engineer (EQUIPMENT-018); this agent for the model
- Choice: `alloyed:bronze_ingot` has the planned age I.
- Why: By recipe alone it would be Age 0, because cinder flour also comes from a flower.
- Instead of: Age 0, or gating the flour. Bronze opens nothing that matters.
- Where: `tools/ages.py`, `FLOOR`
- To change it: One line there, then make the tables again.

### PROGRESSION-024: Blaze Cake without Crushing Wheels is accepted
- Date, status: 2026-12-27, Proposed
- Decided by: this agent
- Choice: The hand-made cinder flour stays, although superheating no longer asks for Crushing Wheels.
- Why: Superheating still needs the burner, and no gate moves.
- Instead of: Taking the flower recipe away, which would touch ruling 14 again.
- Where: `PROGRESSION.md` 8
- To change it: One recipe.

### PROGRESSION-025: Form of the route
- Date, status: 2026-12-27, Replaced by PROGRESSION-027
- Decided by: this agent; sent to the QA Engineer, no answer yet
- Choice: `route.json`: per age the steps (item, count, source, needs), a proof with the items it cannot be had without, the deed and the bottleneck ("counted" or "guess"). No playing times. A closing item that also lies in chests lists what only a crafted one proves.
- Why: A test can read it, and `tools/route.py` checks each step against the build.
- Instead of: Prose only, or guessed hours.
- Where: `ROUTE.md`, `route.json`, `tools/route.py`
- To change it: The lists at the top of the script.

### PROGRESSION-026: Eyes pay for rematches: leave it
- Date, status: 2026-12-27, Proposed
- Decided by: this agent; read in Cataclysm 3.33
- Choice: Five eyes stay the price of a rematch, as the mod has it. The quest book should say so.
- Why: The full Convergence set needs four Ender Guardians, Netherite Monstrosities and Ancient Remnants. It also gives those eyes a second use.
- Instead of: Turning the respawner off, which would leave only new structures.
- Where: `respawner = true` in `minecraft/config/cataclysm-common.toml`
- To change it: Five settings.

### PROGRESSION-027: The test reads a plain table
- Date, status: 2026-12-27, Replaced by PROGRESSION-028
- Decided by: QA Engineer (proposed), this agent
- Choice: `route.tsv` with age, kind, id, count and note, one step per line. `route.json` stays for the proofs, bottlenecks and kills.
- Why: The test takes inputs away and needs every machine and small part, which `route.json` leaves out.
- Instead of: 025, one file for both.
- Where: `route.tsv`, `tools/route_table.py`
- To change it: The table; the script tells what no longer fits.

### PROGRESSION-028: `route.json` stays the form of the route
- Date, status: 2026-12-27, Active
- Decided by: QA Engineer, this agent
- Choice: I keep `route.json` in the form of 025. The QA Engineer owns `route.tsv` with the small steps in between; their `tools/route_check.py` fails when a step, proof or deed of mine is missing there.
- Why: One owner per file. Two tables at the same path would collide when the branches merge.
- Instead of: 027. My own table and `tools/route_table.py` are removed; commit 69c9194 still has them.
- Where: `route.json`, `tools/route.py`
- To change it: The lists at the top of `tools/route.py`.

### PROGRESSION-029: Ages II and III in a file of my own until QA takes them
- Date, status: 2026-12-27, Replaced by PROGRESSION-032
- Decided by: the lead asked for the route, this agent chose the form
- Choice: `route-2-3.tsv` has the format of the QA Engineer's `route.tsv` and starts with what that table leaves in the pocket. `tools/route_next.py` plays both, with their checker plus the recipe kinds it lacks. Mechanisms are counted at 60% of their mean, as in their rule: three tries for one, five for two.
- Why: One owner per file (028), and QA can copy lines and code when it suits them.
- Instead of: Writing into `route.tsv` and `route_check.py`.
- Where: `route-2-3.tsv`, `tools/route_next.py`
- To change it: Move the lines into `route.tsv`; then both files can go.

### PROGRESSION-030: A block gives only what its loot table names
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The model no longer hands out every block of the world as an item. It has to stand in its own loot table, by hand or with Silk Touch. The route now takes sparkgel for the Energized Core and smelts cincinnasite, not its ore. It also counts the crafters a recipe fills: 13 for the alternator, 21 for the Crushing Wheels.
- Why: An Aer crystal breaks into an essentia crystal, so the old route could not be played. All gates and the matrix of closing items came out the same.
- Instead of: Correcting only the two steps.
- Where: `tools/ways.py`, `tools/route.py`
- To change it: One line in `build` of `ways.py`.

### PROGRESSION-031: What to do with the demands nobody took up
- Date, status: 2026-12-27, Active
- Decided by: this agent, as a recommendation. The lead approved the elites (LEAD-058), the repairs (LEAD-059) and `TECHNICAL.md` (LEAD-060); leaving out the boss moves is LEAD-061
- Choice: Build the five missing elites now, switched off; the QA Engineer repairs the slow places in our own mods and writes `TECHNICAL.md`; new boss moves are left out, if the user agrees.
- Why: The first three need no game. New moves for other mods' bosses need code inside those mods.
- Instead of: Leaving them unnamed until the end.
- Where: `DELIVERABLES.md`, "Demands of the brief that nobody has taken up"
- To change it: The lead's answer; nothing is built on it.

### PROGRESSION-032: The steps of Ages II and III live in QA's route table
- Date, status: 2026-12-27, Active
- Decided by: the QA Engineer took them over, this agent removed its own copy
- Choice: `route-2-3.tsv` and `route_next.py` are gone. `route.tsv` and `route_check.py` hold all steps from 0 to III. Before removing them I compared the tables: no line of mine is missing, and the result on the fourth build is the same.
- Why: Two tables with the same steps drift apart.
- Instead of: Keeping both.
- Where: `route.tsv`, `tools/route_check.py`, from commit `5a866b4` of the QA Engineer
- To change it: The two files are in git at `e347722`.

### PROGRESSION-033: The model reads the config switches of recipes
- Date, status: 2026-12-27, Active
- Decided by: this agent, on a finding of the QA Engineer
- Choice: `packdata.py` looks up in `minecraft/config` whether a recipe's switch is off, and knows recipes that exist only while a switch is off. 17 recipes leave the model: the vanilla iron, golden and diamond tools, and two of the classic Blaze Enchanter.
- Why: Every switch counted as on. In the game the vanilla iron pickaxe cannot be crafted. Zinc, nickel, constantan and uranium move from Age 0 to Age I with it. No gate, closing item or step of `route.json` changed.
- Instead of: Only the rule for `"value": false`: it would have missed the Blaze Enchanter.
- Where: `tools/packdata.py`, `_switch`
- To change it: `_cond` in the same file. Limits: it reads only `<mod>-common.toml`; switches with another kind of condition still count as on.

### PROGRESSION-034: One step of the scroll wheel moves one item
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user asked to find out why the wheel sometimes takes more than one item
- Choice: Nexus limits what Mouse Tweaks gets from one wheel event to one item. The small steps of a smooth wheel still add up to one.
- Why: Mouse Tweaks moves as many items as the step is large. In the test game a step of 2 moved 2 items and a step of 3 moved 3, in a chest and in a backpack page of Nexus. A mouse or Windows can report fast notches as one large step, which explains the "sometimes".
- Instead of: Mouse Tweaks' own setting `ScrollItemScaling=1` ("always one"): it counts every event as one item, so a smooth wheel would move several items per notch.
- Where: `convergence-src/nexus/.../mixin/MouseTweaksMixin.java`, test `Wheel`
- To change it: Remove `nexus$oneItem`.

### PROGRESSION-035: Three magic skills, each about as strong as one piece of armor
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user asked for a couple of spell skills that are not too strong
- Choice: Deep Reserves (+20 maximum mana per level), Spell Focus (+1% spell power per level), Thrifty Caster (mana returns 2% faster and vis costs 1% less per level). Five levels each, prices 6, 9, 13, 18, 24 points.
- Why: All three together give +100 mana, +5% spell power, +10% mana return and 5% cheaper vis. The convergence set gives +1600 mana, +60% power and 20% cheaper vis, the void robe with the traveller boots +550, +28% and 18%. Mana and spell power count for Iron's and Ars, vis for Thaumaturge.
- Instead of: Cooldown or cast time: they multiply with everything else and get strong quickly.
- Where: `minecraft/config/tyzs_skills/custom/skills/spell_{reserves,focus,thrift}.json`, test `SpellSkills`
- To change it: The numbers under `values`; the text names the amount per level, so change it too.

### PROGRESSION-036: The wrench works on 100 more addon blocks, by list
- Date, status: 2026-12-29, Active
- Decided by: this agent; the user asked for the wrench on all Create addons
- Choice: A small mod `wrenchmore` with two block tags: 88 blocks are picked up with sneak, 41 are turned with a click. Liquids, ores, stone, glass, plants and inner parts of machines stay as they are.
- Why: I used the wrench on all 1,311 blocks of Create and its addons. Most machines knew it already. A list is safe: a rule for everything would also take ores without the right pickaxe and break large machines apart.
- Instead of: Create's own tag `create:wrench_pickup`: it can only pick up, not turn.
- Where: `convergence-src/wrenchmore`, every block with its reason in `WRENCH.md`, test `WrenchAll`
- To change it: Add or remove a block in `wrenchmore/res/data/wrenchmore/tags/block/`.
