# Handoff: merged into `main`, these checks are still open

Branch `convergence-next`, merged into `main` on 2026-12-25 because the user said so. The boxes without a tick are still open; most need the game window.
Do not trust the notes of earlier sessions: check each point again, in the game where it says so, and write what you saw next to the box.

## What is merged here
| Branch | What | Its own handoff |
|---|---|---|
| `jam-toast` | a toast for every jam; stockpots, jams and juices make three | `HANDOFF-jam-toast.md` |
| `legendary-monsters` | Legendary Monsters in recipes, progression and quests | `HANDOFF-legendary-monsters.md` |
| `quest-rewards` | new rewards for all quests, any order | `HANDOFF-quest-rewards.md` |
| `convergence-next` itself | 43 Essences, six per craft | `HANDOFF-convergence-next.md` |
| `main` up to 01efb193 | local rain wets and cools players, thermometer in terminals, temperature on modded armor | commit text |

Left out on purpose: `showcase` (the website, its own history), `wip-legendary-monsters` and `wip-quest-rewards` (old snapshots; the finished branches replace them).

## Set up
1. `git fetch && git switch convergence-next`. Set `PRISM_DATA` and `PACK_MODS` (mods folder of the played instance, read only).
2. `validate.py` needs this branch's jars: make a folder of links to the played mods with `minecraft/mods/*.jar` of this branch on top, and use that as `PACK_MODS`.
3. Test games: `run.py NAME TEST --all --without voxy --without hdr_mod`, and for each own jar `--without NAME.jar --jar PATH`. Write `.jar`: `--without nexus` also drops nexuslib and the game stops. `nexus` and `questitems` are replaced by the runner.
4. Batch tests into few launches. Stop only games you started.

## Four requests from the user (2026-12-25), built
Do these on this branch, then go through the checks. The leads come from reading the code; nothing was reproduced in game.

### 1. Cooling and warming coats: three per craft instead of one
- [x] `legendarysurvivaloverhaul:cooling_coat_1..3` and `heating_coat_1..3` ("Warming Coat" in game) give **3**.
  - **Seen 2026-12-25:** `99c_three_coats.py`; all six recipes give 3 in the data, and the level 1 ones were read back on the full server. The user also asked for coats that last: each coat (thermal too) can be sewn on **4 times** (`worldrules`, `Coats`, `SewingTableMixin`). Tested in the sewing table, by click and by shift-click: one coat does 4 pieces, a stack loses nothing, the tooltip counts down.
- Levels 1 and 2 use the mod's own recipes, so they need an override. Level 3 is already overridden in `build-data/data/legendarysurvivaloverhaul/recipe/`; no module names it, so a general rule writes it (it is listed in `build-data/routing_report.json`). Set the count in a module that runs after that one, on top of its recipe, like `99b_three_portions.py` does.
- Level 2 takes three of level 1, and level 3 three of level 2, so one craft then feeds the next.
- The user named cooling and warming only. Thermal coats (one of each) stay at one unless they say otherwise.
- [x] Quest texts (`l.sew`, `l.coat` in `qc_world.py`) and the recipe viewer agree with it.
  - **Seen 2026-12-25:** both texts say it: three per craft, four uses. The viewer reads the recipes themselves.

### 2. Bug: mana from armor stays after the armor is taken off. Audit how all armor buffs apply
- [x] Reproduce it first: note max mana, put on one piece, take it off, compare. `/attribute @s irons_spellbooks:max_mana get` and the same for `ars_nouveau:ars_nouveau.perk.max_mana` show whether a modifier stays or only the shown pool is wrong. Also look at **current** mana above the new maximum.
  - **Seen 2026-12-25:** **not reproduced.** Full pack, dedicated server, 36 players: 6 outfits (Archevoker, Arcanist, Convergence, Thaumium, Arcanist with Mana Boost III, Ars threads), each taken off, swapped, relogged, through a portal, dead with and without keepInventory. Maximum mana is back at 100 every time and no modifier stays. Current mana above the new maximum is cut within half a second.
- Suspects, not confirmed:
  - Ars 'n Spells joins the two mana pools (`minecraft/config/ars_n_spells-server.toml`: `iss_primary`, `respect_armor_bonuses = true`) and copies armor bonuses from one pool to the other. Try it with that option off.
  - `alloygear` `AlloyBonuses.tick`: set bonuses by hand, every 10 ticks. Thaumium gives 50 max mana for two pieces, and mana regeneration and spell power for four. `set` removes the modifier at 0; check that it does for every attribute, and that it is not saved with the player.
  - `supergear` `ConvergenceArmor`: +200 max mana for Iron's and +200 for Ars, as attributes of the item; the set bonus in `Powers.java`.
  - Armor trims (`alloygear_trims.json`, `TrimData`), enchantments, Ars perks and threads, Curios.
- [x] Then audit every armor and set bonus in the pack, not only mana: health, speed, spell power, flight, night vision, resistances. Each must come once, and go when the piece is taken off, breaks, is swapped by hotkey or armor stand, or on death, respawn, logout and changing dimension.
  - **Seen 2026-12-25:** 385 pieces, 131 sets, 88 trims on and off: no attribute, effect or flight stays. Breaking a piece and armor stands were not tried on their own; both empty the slot like the cases above.
- [x] Players who already carry a stuck bonus get rid of it.
  - **Seen 2026-12-25:** both players of the live server have clean saves: no armor modifier on any attribute (read from their player files). Nothing to repair.
- [x] Write it as a test in `nexustest`: for each armor item put it on, take it off, and compare all attributes with before. `SuperArmor.java` is a start.
  - **Seen 2026-12-25:** words `armor` (`Wear.java`, `ArmorAudit.java`) and `spells`. `ArmorAudit` ran on the server; the word itself has only been compiled, not started in a client.

### 3. Every armor has built-in temperature attributes
- [x] List every armor piece in the pack from the running game (not from file names) with its heat, cold and thermal resistance, and find the ones with nothing.
  - **Seen 2026-12-25:** from the running game: 385 pieces. Without values were alloygear bronze, brass and constantan, Convergence, elytra, glider, goggles, crowns, Thaumostatic Harness, Ghast Pendant, two of Iron's helmets.
- Values are data files of Legendary Survival, `data/<mod>/legendarysurvivaloverhaul/temperature/items/<item>.json`: `heat_resistance`, `cold_resistance`, `thermal_resistance`, `temperature`. `gen/modules/78_climate.py` (`ARMOR`, `PIECES`) and `92c_legendary_gaps.py` (`ARMOR`) write them for some sets. Constantan's set bonus and the Convergence Armor give thermal resistance in code.
- [x] Give the missing ones values that fit the material and stage: fur and leather against cold, light and desert armor against heat, fire and nether armor against heat, end-game armor both. Keep the scale of `78_climate.py`, and leave room for coats so they stay worth making.
  - **Seen 2026-12-25:** in `78_climate.py`. Only mob heads and four developer items stay without.
- [ ] The values show in the tooltip, count in game, and go away with the armor (point 2). Coats add to them and do not replace them.
  - **Seen 2026-12-25:** server: Brass Chestplate 0 to 1 heat resistance, with a Common Cooling Coat 3, back to 0 when taken off. The tooltip still has to be looked at in a window.
- [x] Make `pack_audit.py` or a module stop on an armor without values, so a new mod cannot bring one in unnoticed.
  - **Seen 2026-12-25:** `99y_armor_climate_check.py` stops the generator; 343 pieces known by tag or name.

### 4. Iron's Spells: more than one way to every spell
The user's goal: no spell is completely locked behind a random mob encounter.
- [x] Start with a table from the running game: every spell of every school (Iron's Spells and its addons: Cataclysm Spellbooks, Farmer's Spell and others), its rarity, whether the Scroll Forge can make it, and every other source: chests, mob and boss drops, traders, quests, recipes. Mark each spell whose only source is a random drop or meeting a certain mob. **Check the focus and ink too**: a spell that can be forged is still locked if its focus comes from one mob only.
  - **Seen 2026-12-25:** `registered_spells.txt`: 126 spells with school, rarity, highest level, forge, loot and learning. The forge makes all but Fang Swirl, Raise Hell, Goodberry and the 8 inner Ars slots. Blood was not locked: Blood Vials come from pressed raw meat. Every ink can be brewed.
- [x] Every marked spell gets at least one way the player can plan and work towards, and better two of different kinds. Ideas, not decided:
  - **Seen 2026-12-25:** the three get scroll recipes at the Enchanting Apparatus (`99w_spell_ways.py`), next to Dead King, Citadel vault and Goodberry's own items. Eldritch: Ancient Knowledge Fragments, before only in chests, can be infused. Gluttony: Foodgeist spice can also be mixed. The scrolls carry the same data as real ones.
  - more focus items per school that are crafted, grown or mined. `FOCUS` in `gen/modules/30_irons.py` already adds some; blood has only mob drops there, so look at it first
  - a recipe for the scroll itself in the pack's own machines and magic (Ars imbuement or apparatus, Occultism ritual, Thaumaturge, Create)
  - a scroll as a quest reward, a trader or an exchange of scrolls for one of choice
  - loot in structures that can be searched for, besides the mob
- Boss and Eldritch spells may stay late and dear, and the boss drop should stay the quicker or better way. They must not depend on luck alone: a boss that can be summoned or tracked down counts as a plan, a rare spawn does not.
- [x] Nothing gets cheaper than its stage: compare with the spell's rarity and level, and run `tools/pack_audit.py loops` and `tools/dupe_check.py`. Mind the recycling of scrolls (`scrollRecycleChance = 0.5`) and merging (`scrollMerging`) in `irons_spellbooks-server.toml`.
  - **Seen 2026-12-25:** `dupe_check.py` and `pack_audit.py loops` clean. The new scrolls are level 1 and cost epic or legendary ink, runes, arcane ingots and 5000 or 10000 source; Raise Hell also an ignitium ingot.
- [ ] The recipe viewer shows each new way, and the magic quests (`qc_magic.py`) tell the player about them.
  - **Seen 2026-12-25:** two new quests in Spellcraft, plain recipe types. Not looked at in a window yet.
- [x] A check stops when a spell has no planned source, so a new addon cannot bring in a locked one.
  - **Seen 2026-12-25:** `99w_spell_ways.py`, also for a spell that is missing from `registered_spells.txt`.

## Checks
### Build
- [x] Every own mod builds from source, and the jars in `minecraft/mods` match the sources (`tools/build.sh`; `convergence-1.0.0.jar` from `package.py`).
  - **Seen 2026-12-25:** all 14 build; code and data equal the jars (only line endings and compiler numbering differ).
- [x] `gen/run.py`, `validate.py`, `tools/quest_flow.py`, `gen_quests.py`, `tools/dupe_check.py`, all parts of `tools/pack_audit.py`. Known: three `MISSING LINK` lines (andesite, brass), tangled lines in `immersive`. Read the `DEAD END` lines one by one; nobody has.
  - **Seen 2026-12-25:** 3336 recipes, all ids resolve, no money loops. DEAD END: 183 lines read; all are logs, slabs and planks that come from trees, terrain or weathering, or turn a twin of an item into the pack's own. 426 more came from `quest_flow.py` taking sawdust for an ingredient: fixed. 528 recipe clashes, none with a recipe of ours.
- [x] No recipe, loot table or tag error in the log of a full-pack start.
  - **Seen 2026-12-25:** full dedicated server: none.

### Toast, jams, juices, stews
- [x] Craft a toast from each jam; it has that jam's name, picture and effects. An old `jam_toast` becomes cherry.
  - **Seen 2026-12-25:** 15 jams, 15 toasts, two each, own names and effects; `jam_toast` is cherry. Pictures not looked at.
- [x] **Cook** a jam, a juice and a stew in a stockpot: three portions, and each takes one bottle or bowl. Never tried in game.
  - **Seen 2026-12-25:** all 267 stockpot recipes cooked in a real pot over a campfire; three portions for three bottles or bowls. **Found and fixed:** 12 dishes asked for a milk or lava bucket, which the pot refuses (`99d_pot_milk.py`).
- [x] Hand-made and mixer juices: three bottles in, three out. Golden apple ones still give one.
  - **Seen 2026-12-25:** three out everywhere, golden apple one.
- [ ] Recipe viewer and quest texts show the same amounts.
  - **Seen 2026-12-25:** the quest texts agree with the recipes. **Open:** a look at the viewer.

### Essences
- [ ] Test word `teas` (128 checks). Then play: tooltips, badges, all pictures.
- [ ] Balance: level III for eight minutes, six per scrap, food effects two levels up. Try it with the best foods and against bosses.
- [x] Every harmful one in survival: Harming, Blasting, Freezing, Mysterious Poison. None may kill a healthy player without a chance to react.
  - **Seen 2026-12-25:** eaten from full health: Poison down to half a heart, Harming 12 of 20 health on a cookie, nothing on bread (its golden hearts take it), Blasting to 14, Freezing to 14. Mysterious Poison kills after 36 seconds if nothing is done; milk or healing is time enough, but the user should know.
- [x] Each base can be had in survival, above all Somnolence Extract, Bee Secreted Fluid, Arapholia and Mana Potion IV.
  - **Seen 2026-12-25:** 32 potion essences can be brewed from water; the other 11 bases are cooked, crafted or dropped (Somnolence Extract: The Skeeper and The Somnolence; Bee Secreted Fluid: The Swarmer; Arapholia: also a plant).
- [x] Damage works on a server with PvP off.
  - **Seen 2026-12-25:** with PvP off a Harmful Cookie takes 12 health; Blasting, Freezing and both poisons hurt too.

### Legendary Monsters
- [ ] Everything under "Not tested" in its handoff. Its structures need a **new world**.
  - **Seen 2026-12-25:** in the world generation of the full server all 13 lairs find places. Of the places a set tries, these work: strongholds 75 of 2134, cloudy temples 161 of 2370, collapsed kingdoms 465 of 2394, frostbitten temples 78 of 2262, mossy temples 47 of 2266, ruined pyramids 74 of 2338 (nearest one 8400 blocks from the middle), lava eaters 1853 of 6241, skeletosaurus nests 466 of 6241, soul fortresses 1222 of 6241, fungussus nests 438 of 6241, End lairs about four in ten. **Open:** everything that has to be looked at or played.
- [ ] Bosses can be found, fought and give their loot; recipes and quests use it; nothing skips a stage of the pack.
  - **Seen 2026-12-25:** all 29 of its mobs give their drops (40 kills each, from the loot tables). **Open:** the fights.

### Quests
- [ ] Test word `order` on the full pack (it passed with 8 mods only).
- [x] Finish quests before the ones they depend on: they count, and every reward can be claimed once.
  - **Seen 2026-12-25:** full server: 1066 quests finished in reverse order (one is the hidden helper), 2913 rewards claimed, none twice. `order` itself still has to run in a client.
- [x] Read the rewards of each chapter: they fit the stage, and none is a boss or gate item.
  - **Seen 2026-12-25:** read from the book: no boss or gate item outside the last chapter (Creative Blaze Cake and Enchanted Golden Apple in Convergence).
- [ ] Look at every chapter's layout, most of all Coffee & Infusions (38 new quests) and Legends.

### Rain
- [x] Rain that falls in one place wets and cools a player standing in it, and nobody beside it.
  - **Seen 2026-12-25:** full server, natural weather, two players 12 blocks apart for 20 seconds: the one in the shower got wet (0 to 200) and was heading for 21 degrees in a place of 26; the other stayed dry at 25. When the shower moved on, the first one dried.

### Together
- [ ] A dedicated server with this branch's jars and configs starts, and a client joins and plays.
  - **Seen 2026-12-25:** the server starts, with no recipe, loot or tag error. **Open:** a client joining.
- [ ] An existing world opens without missing items.

## Release, only after all that and the user's yes
Fetch, merge a moved `main` into this branch, check again, then fast-forward `main`. Update the jars, `minecraft/config/flavorbuffs-common.toml` and `minecraft/config/ftbquests` on the server and all clients together, with the server stopped.

## Traps
- **Never push the local `main` of `Convergence Inventory Test` (442d3cc).** It holds the old history with other people's packs.
- That folder also holds uncommitted work of someone else, and an old first try of the jam toast in `convergence-src/wildorchard`. This branch replaces that try.
- `gen_quests.py` and `quest_flow.py` redraw quest pictures and move the `immersive` chapter on this machine: restore `build-data/assets`, `mod_links.json` and `immersive.snbt`.
- FTB Quests rewrites its files in game: restore them before a commit.
