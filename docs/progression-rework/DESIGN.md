# Design: the one document every agent follows

Owner: Lead Coordinator. Version 2, 2026-12-27, frozen after the four audits. The user's request is in `BRIEF.md` and wins over this file. How we work together is in `RULES.md`.

Marks: **Decided** is fixed until the lead changes it here. **Draft** is a starting point that the named agent must check against the real recipes and mod code, then correct through the lead.

## 1. What the pack is
A Create expansion in which every other mod is a branch of the factory. The first andesite machine still does useful work in the last recipe.

From Vazkii's "How I Design Modpacks", applied here:
- **One game, not many mods.** One name, one look and one way to do each thing. Fix every small inconsistency you meet in your area.
- **Work back from a wish.** A player picks a goal, looks at its recipe and finds the steps. So a recipe must point to interesting places, not to filler.
- **Less is more.** No new item, machine or tier unless something existing cannot do the job. Leaving a feature out is a valid design choice.
- **The fun way must be the efficient way.** Players take the best route. If waiting at a crusher beats exploring, the crusher is wrong.
- **Challenges that need an idea,** not more of the same clicks. A quirky automatic route is better than an expensive one.
- **No duplication, ever.**

## 2. The ages (Decided)
The quest book already has seven ages. They stay the backbone. Details, evidence and ids: `PROGRESSION.md`, which this table follows.

| Age | New ability | Opens with | Closes with | Dimension | Last fight |
|---|---|---|---|---|---|
| 0 First Steps | survive, smelt, cook | - | andesite alloy | Overworld | - |
| I Andesite | rotation, press, mixer, washing, first magic | andesite alloy | blaze burner | Overworld, upper caves | The Dungeon or the Clogger |
| II Brass | brass, deploying, mechanical crafting, crushing, steel | brass | precision mechanism (wolfram) | Nether shallows, deep caves | Possessed Paladin or Cloud Golem |
| III Electric | motors, electrum, heavy industry, netherite | wolfram rod | tesla coil | Deep Nether | Withered Abomination |
| IV Arcane | apparatus, infusion, rituals, mithril | mithril | enchanting apparatus with electrum and mithril nuggets | Outer Lands | Hierophant, Wilden Chimera or Dead King |
| V Skyward | flight, levitite, End metals, the Wither | eyes of ender | skyward key, then the Upfall | End, then the Upfall | Wither for the key; Obliterator or Fold Warden for the tier |
| VI Gauntlet | boss alloys, superheated casting | Nether Star | Creative Blaze Cake | all | Cataclysm bosses in order |
| VII Convergence | Convergence Armor, creative machines | Creative Blaze Cake | the four Convergence pieces | all | rematches |

Branches run side by side inside an age. An age ends with one item that needs at least two branches. **The Upfall comes before the gauntlet**; the quest book follows the recipes here.

## 3. Zenith rule for recipes (Decided)
1. An advanced item takes **finished parts of earlier ages**, not raw material in bulk.
2. Each age's signature part is used again in **at least two later ages**: andesite casing, precision mechanism, electrum/energized core, arcane part, gyroscopic mechanism, boss alloy.
3. At most **one** new intermediate per age for the whole pack, and only with the lead's approval.
4. A recipe gets longer only if the added step teaches or uses something new. More of the same ingredient is not progression.
5. A boss drop gates optional or late gear, never the only way forward in an earlier age.

## 4. Renewables (Decided)
Base: Create: Ultimate Factory 2.2.4, its recipes in `ULTIMATE-FACTORY.md`. No new extraction system.
- **No recipe before its row in `RENEWABLES-MATRIX.md` is approved** by the Progression Architect and the lead.
- Create recipes cannot check a player's progress. Gate a recipe through what it needs: the input's origin, a fluid, heat (`heated`, `superheated`), or the machine. Never through a hidden rule.
- Rare outputs use Ultimate Factory's scale: 0.5% for netherite scrap, 1% for unique mob or structure items, 8 to 12.5% for uncommon minerals, 30% for diamond from 81 coal.
- A boss's unique drop is never renewable outside that boss.
- **A renewable repeats what the player has already earned. It never hands over the first one.**
- Rulings on every row are in section 10.

## 5. World tiers (Decided: principle, deeds and names; Draft: numbers)
After Terraria's Hardmode, the world answers to milestones.
- The tier belongs to the **world**, not to each player, because friends share a server. It only rises, is announced to all, is saved with the world, and an operator can set it.
- It rises on a deed (a boss killed, a dimension's goal reached), never on time played.
- A higher tier brings **new enemies, elites with their own moves, and new drops**. Global health or damage multipliers are not the method.
- Existing worlds start at tier 0 and nothing already built is harmed.
- Base camps stay liveable: no elite spawns in lit areas, and none that break blocks.
- Working plan: own mod `worldtiers` under `convergence-src/`, data driven, server side. Reuse mobs of installed mods first. Mutant Monsters is a reference for behaviour, not a dependency, and its assets are not copied.

## 6. Equipment (Decided: principle)
Damage, protection, enemy health and world tier are tuned **from one table** in `EQUIPMENT.md`, owned by the Equipment Designer and read by the Combat Designer. The measure is hits to kill and hits to die with the gear of the age. Convergence Armor stays the top and is not strengthened.

## 7. Look (Decided)
Ashen 16x is the source of truth: `ASHEN-REFERENCE.md`, owner Visual Designer. All art changes go through the pack's own build (`build_ashen_bundle.py`, `extend_ashen.py`, `Convergence Fixes`), never into Ashen's own files.

## 8. Earlier choices of the user that stay
Found in `HANDOFF.md`; change them only if the user says so.
- Iron's Spells keep their original recipes next to the pack's.
- One of each metal, one kitchen (Kaleidoscope), one kind of ring slot. No tiny pickaxes.
- The quest book holds the player's hand: one clear step, and why. Titles may be playful.
- No spell is locked behind luck alone.
- Player keys in `options.txt` never change through an update.

Where such a choice opens a way around a gate, note it in your report. Do not close it on your own.

## 9. Facts checked at the start
- Base commit `c6c21617` equals the installed pack: all 17 of our jars match. The generator reproduces its 3,371 recipes without a difference, and `validate.py` passes.
- Create 6.0.10 reads both ways Ultimate Factory writes a chance (`ProcessingOutput.CODEC_OLD` and `CODEC_NEW`). This was read from the class file and not yet seen in game.
- Recipes come from Python modules in `convergence-src/gen/modules`. There is no KubeJS or CraftTweaker in the pack, and we do not add them.

## 10. Rulings on the audits (Decided 2026-12-27)
Numbers are those of `PROGRESSION.md` section 8, of `RENEWABLES-MATRIX.md` section 1 and of `COMBAT.md` section 7.

### Progression changes
- **1 to 10: yes.** Built and tested together. 9: remove the row.
- **11: switch the recipe off** (the matrix form), no gold nugget in its place.
- **12 to 15, 17, 20 to 23: yes.** So the Nether comes before the End. 17 as amended: electron tubes and golden sheets, **no wolfram**, because only the ore may give the first nugget.
- **52 to 55: yes.** 52 and 54 with changes 11 to 23, 53 with 48, 55 with 49.
- **16: keep** Ultimate Factory's netherite recipe as it is.
- **18: matrix form.** One recipe at `aeronautics:crushing/end_stone_powder`; Ultimate Factory's twin goes off.
- **19: yes.** 24 to 44: yes, after 1 to 23 pass. Each one that turns out worse in the real file goes back to the lead.
- **45: yes.** 46: 1%, as in the matrix. 47: yes.
- **48 and 49: yes.** The Abyss Eye and the Flame Eye become keys by recipe. The other six stay guides; no code.
- **50 and 51: yes**, with the changes they describe.
- Primordial Pearl leaves `thaumaturge:gameplay/loot_bag_rare` (L5): it is the armor's tie to the Outer Lands.
- Thaumaturge's crucible doubles brass and cannot make the first ingot (LEAD-071).

### Renewables
- **Approved:** matrix rulings 1 to 6 and 9, and the rows for amber, silver, glowstone and terracotta. The 100 rejections and the deferred aluminium stand. This approval is the lead's; the Progression Architect confirms it in `agents/progression.md` before the recipes are merged.
- **The Progression Architect confirmed every row** on 2026-12-27 (`agents/progression.md`). Silver goes only on `oreganized:crushing/glance`.
- **Wolfram: approved in a new form.** `convergence:compacting/wolfram_nugget` takes a nugget in, so the first one still comes from ore. The crushing recipe from deepslate is rejected.
- **Mithril: approved by the user on 2026-12-27, slowly and behind the netherite pickaxe.** The recipe takes a mithril nugget as a seed and gives it back, with sourcestone and `create_wizardry:mana`. At most 1% of a scrap for each sourcestone. Exact recipe: Recipe Engineer, then the Progression Architect and the lead approve it. The excavator vein and the citadel vault stay the other two ways to a first piece. Rubies stay a trip.
- **Correction:** crushing wheels are an Age II machine. `create:mechanical_crafting/crushing_wheel` needs Mechanical Crafters, and those need brass casing and an electron tube.

### Combat
- Deeds and names of the tiers: yes, as in `COMBAT.md` 3.1.
- Boss limits by config (2.4): yes in principle. Values wait for `EQUIPMENT.md` and a test in the game.
- Thaumaturge's champions go off in the same change that brings our elites, and their loot bags get another source.
- Lairs stay open. Dead King and Hierophant move to Age IV. The Coral Golem quest comes after the Leviathan.
- Scaling with the number of players: later, not in this version.

### Look
- Create's copper moves to Ashen's orange. End and Nether plants come down to the limit with their hue kept. All modded ores glow like vanilla ores.
- The 12 source packs lie in `tools/packs/cache`, with the user's yes. They are never committed.

## 11. Rulings on the world and quest audits (Decided 2026-12-27)
The user left these to the lead. Reasons and alternatives: `decisions/lead.md`.

### World (`DIMENSIONS.md` section 7)
- **W1, W2, W3: yes**, in the same build as changes 8 to 14.
- **W4: yes, but with a mithril ingot** in place of gold. An arcane ingot is no gate: it is iron, copper or gold with arcane essence, and essence is made in Age I.
- **W6, W7: yes.** They replace the list of change 54. The maze rewards keep the pearl and lose the star.
- **W5: yes**, after a look at the pyramid on dunes in a new test world. W9: yes. W10: quests ask for a beaten maze; the Hierophant's weight stays.
- **W11, W12: yes**, in `worldtiers`. W8: later, with changes 24 to 44. W13: only if Ignis proves too hard to find. W14, W15: nothing changes.

### Quest book (`QUESTBOOK.md` section 10)
- All six decisions stand. Purple chalk takes ender dust in the same build as changes 8 to 10. The apparatus takes electrum ingots **and** four mithril nuggets, so mithril opens Age IV and the apparatus closes it.
- The structure in section 4 is approved. Build steps 1 to 4 may start.

## 12. Rulings on equipment and the last open points (Decided 2026-12-27)
- **`EQUIPMENT.md` is the balance table of the pack.** All twelve proposals are approved (LEAD-035 to LEAD-040). Its new goals replace those of `COMBAT.md` section 5, and its boss values those of 2.4.
- **Tier 4** counts any boss that ends a maze of the Outer Lands.
- **Nether City:** no finished flaming ruby or netherite gear in its tower and library chests. Aeternium ingots in the End stay.
- `cultist_portal_greater` and `taintacle_giant` keep the Primordial Pearl. Coconut halves keep giving charcoal.
