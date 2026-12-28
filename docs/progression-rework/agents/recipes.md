# Report: Recipe Engineer

**Status:** Awaiting integration. Changes 1 to 49 and 52 to 55, W8, LEAD-048, LEAD-050, QA's B21 to B23 and the four equipment changes EQUIPMENT-010, 012, 017 and 018 are built (16 keeps its recipe). The first build, up to change 23 and the world rulings, is merged and passed its first game test, says the lead. Nothing from change 24 on has run in the game.
**Branch:** `claude/rework-recipes-bd03b7`

## What I looked at
`DESIGN.md` version 2, `PROGRESSION.md` section 8, the Progression Architect's verdict per matrix row (`agents/progression.md` on their branch), and the live form of every recipe and loot table before changing it.

## Result
- **Changes 1 to 10:** in the modules that already wrote those recipes, plus the new `99a_gates.py`.
- **Changes 11 to 15, 17 to 23, Primordial Pearl out of the rare loot bag:** `99a_gates.py`, `84_end_nether.py`; `05_electrum.py` is gone.
- **Renewables:** new `99b_renewables.py`: amber, wolfram (new form), silver, glowstone time, amethyst 10%, wither rose 1%, end stone mixer off. Our terracotta washing went out of `97c_qol.py`.
- **W1 to W4, W6, W7** (`DESIGN.md` section 11), covering 52 and 54: Pyromancer Tower, both Pechs, endermite, eldritch eye, Nether Stars and pearls.
- **Purple chalk** takes ender dust. **Enchanting Apparatus:** electrum and four mithril nuggets.
- **24 to 49, 53, 55:** in the new `99c_later_ages.py`, or in the module that already wrote the recipe. 24 to 27 and 37 are one commit.
- **EQUIPMENT-010, 012, 017, 018:** `99c_later_ages.py` and `85b_metals.py`.
- **LEAD-028, LEAD-030:** no finished mechanism in the Foundry Hall and Silent Engine chests; glance slabs give half the lead of a block.
- **Mithril:** `convergence:mixing/mithril_scrap`, heated, 400 ticks: 1 mithril nugget, 8 sourcestone, 250 mB mana give the nugget back and 1 scrap at 5% (0.6% of a scrap per sourcestone; the limit is 1%). 160 sourcestone per scrap, 640 per ingot.
- **W8:** a kairite gear on a brass casing makes a Rotation Speed Controller; dragon bone crushes to bone meal and some ender dust (RECIPES-043, Proposed). Nimbusite had its use already, and the Fold Anchor is a working tool.
- **LEAD-050:** the Creative Blaze Cake takes one Kairite Gear in place of one of its two Precision Mechanisms, so the Upfall comes before it.
- **QA's B21 to B23:** gravel slabs and the straw block can be made; each ore has one recipe in Immersive Engineering's crusher (RECIPES-044).
- `RECIPE-EXPORT.md`: old and new form of all 148 changed recipes and tables. `decisions/recipes.md`: 50 logged choices. `RENEWABLES-MATRIX.md` and `ULTIMATE-FACTORY.md` follow the rulings; crushing wheels are Age II.

## Where the build differs from the change list
- **17:** golden sheets instead of wolfram nuggets. The Architect amended it: no chest, mob or trader gives wolfram, and the new wolfram recipe counts on that.
- **29:** one advanced component, because the recipe holds one capacitor and not two.
- **EQUIPMENT-017** reaches further than the list: Protection Pixel and two bayonets used that gear (RECIPES-041).
- **Silver:** only on `oreganized:crushing/glance`, not on the cut forms (Architect).

## Needs from others
- **Quest Engineer:** `qc_main.py` line 238 and `quest_art.py` line 839 draw the card `convergence:mixing/electrum_from_mithril`, which no longer exists. From the code, `card_recipe` then reports it as unresolved and draws no card; I did not run the quest build. Texts that are now wrong: `qc_main.py` 238 (mithril for electrum), `qc_magic.py` 197 (the same), `qc_dims.py` 47 (iron for terminite), `qc_occult.py` 36 (End Stone for purple chalk).
- **Quest Engineer, new:** `ie.armor` (`qc_immersive.py` 130) asks for `immersiveengineering:armor_steel_chestplate`, which can no longer be made. It should ask for `alloyed:steel_chestplate`. Texts now wrong: `qc_pixel.py` 35 (steel armor from Immersive Engineering), `qc_magic.py` 188 (lapis for the Wizardry Casing), `qc_dims.py` 45 (the Void Eye takes terminite), `qc_web.py` 59 (the same), `qc_guides.py` 96 (bronze is only for decoration) and `qc_main.py` 299 (Burning Ashes as a fire focus).
- **Quest Engineer, new:** `qc_main.py` 230 and 231 (`b.fac.wolfram`) tell the player to press the nugget and to set a filter against packing: it is a mixer now, and that filter is no longer needed. `qc_main.py` 462 (`c.cake`) should name the Kairite Gear and one Precision Mechanism.
- **Equipment Designer:** `alloygear_modular.json` line 24 and `alloygear_casting.json` line 11 still name Immersive Engineering's steel tools, and `89_protection_pixel.py` its armor. `99c_later_ages.py` corrects the result, so nothing is broken; if you clean them up, tell me.
- **World Engineer:** `84_end_nether.py` is yours. I took one line out (terminite from iron) and added three tools to one list, because the lead's changes 7 and 20 to 22 live there.
- **Progression Architect:** nothing. The trade and tag gaps in the tools are reported fixed on their branch (54816a1); I have not run that version.
- **QA Engineer:** try in game: Aeronautics' end stone recipe wins; soul sand takes 250 ticks; the three new basin recipes start; the pech traders show the new items; the eldritch eye infusion starts with a mithril ingot. Three gravel in an L (flint) and in a row (slabs), nine panicles and Nether gold ore in the crusher give what `RECIPES-044` says.

## Files changed
`gen/modules/`: `05_electrum.py` (removed), `20_electric.py`, `40_skyward.py`, `71_ars_nouveau.py`, `84_end_nether.py`, `85_new_mods.py`, `92_links.py`, `97c_qol.py`, `99a_gates.py` (new), `99b_renewables.py` (new), `99c_later_ages.py` (new), `30_irons.py`, `60_boss_eyes.py`, `85b_metals.py`, `87_immersive.py`, `90_capstone.py`. Documents: `RECIPE-EXPORT.md` (new), `RENEWABLES-MATRIX.md`, `RENEWABLES-AUDIT.md`, `ULTIMATE-FACTORY.md`, `renewables.json`, `renewables_matrix.py`. No generated game files.

## Tests
- **Newest build, `static_check.py`:** `ids`, `gates`, `loops`, `conflicts`, `chances` and `rulings` pass with 0 wrong. `quests` has 2 entries: `ie.armor` (see above) and `convergence:deploying/super_enchanting_template`, a false one, because the mod makes the super experience block with lightning in its code.
- 3,420 recipe files, no generator error. The rows below are from the first build.
- Generator into a scratch folder: 3,391 recipe files, no error. Compared with the output before the rework: 56 changed recipes and tables, and two new tags, all intended.
- `validate.py`: all ids resolve.
- `dupe_check.py` on a copy, both modes, also without the two seed recipes (wolfram, mithril): no growing circle. Both seeds grow on purpose, paid in stone, lava, source and mana. Amethyst through crying obsidian, the one that was there, is gone.
- `gate_check.py`: no gate got worse. Aeternium now needs the End. The End without the Nether, and End stone, shulker shells and levitite without the End, now work only through chests or traders. In the model the gyroscope needs mithril, the Tesla Coil a Precision Mechanism, the Upfall a gyroscope. With our trade files in the model and Iron's tag removal applied by hand: **no way to the End without the Nether is left**, and end stone before the End needs a captured dragon (`occultism:battlefield/minecraft/ender_dragon`). A Nether Star without the Wither fight needs the Occultism battlefield, which stays by ruling. The Outer Lands without mithril need the guardian's 5% drop, also kept. No age closer became impossible.
- **Not run:** Minecraft, a server, the quest build.

## Open points
- BetterEnd's own `betterend:terminite_ingot` still takes iron. It needs the End Stone Smelter, which takes thallasium, so it is no way around the End.
- The Brass Colossus and `convergence:chests/legendary_station` still give Precision Mechanisms, by ruling (LEAD-028).
- The first mithril nugget needs a netherite pickaxe **or** the excavator vein `convergence:mineral/deep_mithril`, which stays by ruling. The citadel vault gives scrap, which cannot become a nugget.
- `thaumaturge:entities/cultist_portal_greater` and `thaumaturge:entities/taintacle_giant` still drop the pearl: W7 names only bags, urns and crates (RECIPES-022).
- **Search for other recipes that pay twice for cut pieces** (asked with LEAD-030). Compared: what a block is cut or crafted into, and what machines and furnaces give for the piece. Besides glance, no slab, stair, wall, pane or carpet pays more than its block, and all 669 pairs of cutting and crafting back come out even or at a loss. One small case that is not a slab: a coconut smelts to 1 charcoal, but so does each of its 2 halves (`natures_spirit:charcoal_from_coconuts`). Not changed, see RECIPES-032. Not covered: recycling that Immersive Engineering's arc furnace works out in code.
- **The wolfram nugget runs in the mixer now (LEAD-048), and that is slower:** on paper about 418 extra nuggets an hour at 64 rpm and 642 at 256 rpm for one mixer, against 1,200 and 4,500 in the press. Not measured in the game.
- The same rule touches the nine `convergence:compacting/diamond_*_head` recipes: with nine loose diamonds in the basin the press makes a diamond block first. Nothing is lost, and a head needs three at most. Not changed.
- 183 comfort recipes that `quests` calls dead ends stay: they cost a player nothing (QA's B05). The 22 conflicts in QA's `FINE` list stay for the reasons given there.
- The energy for a bottle of lightning, 200,000 FE, is an estimate; the lead confirmed it (LEAD-044).
- Changes 50 and 51 are done in `CONVERGENCE-README.md`; so are its lines on the Tesla Coil, the gyroscope, the cake and the number of quests.
- After any change to loot, run `python docs/progression-rework/renewables_matrix.py --build <output of gen/run.py>`: it names every source in the matrix that is out of date (RECIPES-049). The same goes for the day the elites that are off are switched on: until then their loot does not count as a source, and `RECIPE-EXPORT.md` calls them switched off.
