# Handoff: four open tasks, then check everything before this goes into `main`

Branch `convergence-next`, 2026-12-25. **Do not merge it into `main` until every box below is checked and the user says so.**
Do not trust the notes of earlier sessions: check each point again, in the game where it says so, and write what you saw next to the box.

## What is merged here
| Branch | What | Its own handoff |
|---|---|---|
| `jam-toast` | a toast for every jam; stockpots, jams and juices make three | `HANDOFF-jam-toast.md` |
| `legendary-monsters` | Legendary Monsters in recipes, progression and quests | `HANDOFF-legendary-monsters.md` |
| `quest-rewards` | new rewards for all quests, any order | `HANDOFF-quest-rewards.md` |
| `convergence-next` itself | 43 Essences, six per craft | `HANDOFF-convergence-next.md` |
| `main` up to f660472 | local rain wets and cools players | commit text |

Left out on purpose: `showcase` (the website, its own history), `wip-legendary-monsters` and `wip-quest-rewards` (old snapshots; the finished branches replace them).

## Set up
1. `git fetch && git switch convergence-next`. Set `PRISM_DATA` and `PACK_MODS` (mods folder of the played instance, read only).
2. `validate.py` needs this branch's jars: make a folder of links to the played mods with `minecraft/mods/*.jar` of this branch on top, and use that as `PACK_MODS`.
3. Test games: `run.py NAME TEST --all --without voxy --without hdr_mod`, and for each own jar `--without NAME.jar --jar PATH`. Write `.jar`: `--without nexus` also drops nexuslib and the game stops. `nexus` and `questitems` are replaced by the runner.
4. Batch tests into few launches. Stop only games you started.

## Still to build: four requests from the user (2026-12-25), none started
Do these on this branch, then go through the checks. The leads come from reading the code; nothing was reproduced in game.

### 1. Cooling and warming coats: three per craft instead of one
- [ ] `legendarysurvivaloverhaul:cooling_coat_1..3` and `heating_coat_1..3` ("Warming Coat" in game) give **3**.
- Levels 1 and 2 use the mod's own recipes, so they need an override. Level 3 is already overridden in `build-data/data/legendarysurvivaloverhaul/recipe/`; no module names it, so a general rule writes it (it is listed in `build-data/routing_report.json`). Set the count in a module that runs after that one, on top of its recipe, like `99b_three_portions.py` does.
- Level 2 takes three of level 1, and level 3 three of level 2, so one craft then feeds the next.
- The user named cooling and warming only. Thermal coats (one of each) stay at one unless they say otherwise.
- [ ] Quest texts (`l.sew`, `l.coat` in `qc_world.py`) and the recipe viewer agree with it.

### 2. Bug: mana from armor stays after the armor is taken off. Audit how all armor buffs apply
- [ ] Reproduce it first: note max mana, put on one piece, take it off, compare. `/attribute @s irons_spellbooks:max_mana get` and the same for `ars_nouveau:ars_nouveau.perk.max_mana` show whether a modifier stays or only the shown pool is wrong. Also look at **current** mana above the new maximum.
- Suspects, not confirmed:
  - Ars 'n Spells joins the two mana pools (`minecraft/config/ars_n_spells-server.toml`: `iss_primary`, `respect_armor_bonuses = true`) and copies armor bonuses from one pool to the other. Try it with that option off.
  - `alloygear` `AlloyBonuses.tick`: set bonuses by hand, every 10 ticks. Thaumium gives 50 max mana for two pieces, and mana regeneration and spell power for four. `set` removes the modifier at 0; check that it does for every attribute, and that it is not saved with the player.
  - `supergear` `ConvergenceArmor`: +200 max mana for Iron's and +200 for Ars, as attributes of the item; the set bonus in `Powers.java`.
  - Armor trims (`alloygear_trims.json`, `TrimData`), enchantments, Ars perks and threads, Curios.
- [ ] Then audit every armor and set bonus in the pack, not only mana: health, speed, spell power, flight, night vision, resistances. Each must come once, and go when the piece is taken off, breaks, is swapped by hotkey or armor stand, or on death, respawn, logout and changing dimension.
- [ ] Players who already carry a stuck bonus get rid of it.
- [ ] Write it as a test in `nexustest`: for each armor item put it on, take it off, and compare all attributes with before. `SuperArmor.java` is a start.

### 3. Every armor has built-in temperature attributes
- [ ] List every armor piece in the pack from the running game (not from file names) with its heat, cold and thermal resistance, and find the ones with nothing.
- Values are data files of Legendary Survival, `data/<mod>/legendarysurvivaloverhaul/temperature/items/<item>.json`: `heat_resistance`, `cold_resistance`, `thermal_resistance`, `temperature`. `gen/modules/78_climate.py` (`ARMOR`, `PIECES`) and `92c_legendary_gaps.py` (`ARMOR`) write them for some sets. Constantan's set bonus and the Convergence Armor give thermal resistance in code.
- [ ] Give the missing ones values that fit the material and stage: fur and leather against cold, light and desert armor against heat, fire and nether armor against heat, end-game armor both. Keep the scale of `78_climate.py`, and leave room for coats so they stay worth making.
- [ ] The values show in the tooltip, count in game, and go away with the armor (point 2). Coats add to them and do not replace them.
- [ ] Make `pack_audit.py` or a module stop on an armor without values, so a new mod cannot bring one in unnoticed.

### 4. Iron's Spells: more than one way to every spell
The user's goal: no spell is completely locked behind a random mob encounter.
- [ ] Start with a table from the running game: every spell of every school (Iron's Spells and its addons: Cataclysm Spellbooks, Farmer's Spell and others), its rarity, whether the Scroll Forge can make it, and every other source: chests, mob and boss drops, traders, quests, recipes. Mark each spell whose only source is a random drop or meeting a certain mob. **Check the focus and ink too**: a spell that can be forged is still locked if its focus comes from one mob only.
- [ ] Every marked spell gets at least one way the player can plan and work towards, and better two of different kinds. Ideas, not decided:
  - more focus items per school that are crafted, grown or mined. `FOCUS` in `gen/modules/30_irons.py` already adds some; blood has only mob drops there, so look at it first
  - a recipe for the scroll itself in the pack's own machines and magic (Ars imbuement or apparatus, Occultism ritual, Thaumaturge, Create)
  - a scroll as a quest reward, a trader or an exchange of scrolls for one of choice
  - loot in structures that can be searched for, besides the mob
- Boss and Eldritch spells may stay late and dear, and the boss drop should stay the quicker or better way. They must not depend on luck alone: a boss that can be summoned or tracked down counts as a plan, a rare spawn does not.
- [ ] Nothing gets cheaper than its stage: compare with the spell's rarity and level, and run `tools/pack_audit.py loops` and `tools/dupe_check.py`. Mind the recycling of scrolls (`scrollRecycleChance = 0.5`) and merging (`scrollMerging`) in `irons_spellbooks-server.toml`.
- [ ] The recipe viewer shows each new way, and the magic quests (`qc_magic.py`) tell the player about them.
- [ ] A check stops when a spell has no planned source, so a new addon cannot bring in a locked one.

## Checks
### Build
- [ ] Every own mod builds from source, and the jars in `minecraft/mods` match the sources (`tools/build.sh`; `convergence-1.0.0.jar` from `package.py`).
- [ ] `gen/run.py`, `validate.py`, `tools/quest_flow.py`, `gen_quests.py`, `tools/dupe_check.py`, all parts of `tools/pack_audit.py`. Known: three `MISSING LINK` lines (andesite, brass), tangled lines in `immersive`. Read the `DEAD END` lines one by one; nobody has.
- [ ] No recipe, loot table or tag error in the log of a full-pack start.

### Toast, jams, juices, stews
- [ ] Craft a toast from each jam; it has that jam's name, picture and effects. An old `jam_toast` becomes cherry.
- [ ] **Cook** a jam, a juice and a stew in a stockpot: three portions, and each takes one bottle or bowl. Never tried in game.
- [ ] Hand-made and mixer juices: three bottles in, three out. Golden apple ones still give one.
- [ ] Recipe viewer and quest texts show the same amounts.

### Essences
- [ ] Test word `teas` (128 checks). Then play: tooltips, badges, all pictures.
- [ ] Balance: level III for eight minutes, six per scrap, food effects two levels up. Try it with the best foods and against bosses.
- [ ] Every harmful one in survival: Harming, Blasting, Freezing, Mysterious Poison. None may kill a healthy player without a chance to react.
- [ ] Each base can be had in survival, above all Somnolence Extract, Bee Secreted Fluid, Arapholia and Mana Potion IV.
- [ ] Damage works on a server with PvP off.

### Legendary Monsters
- [ ] Everything under "Not tested" in its handoff. Its structures need a **new world**.
- [ ] Bosses can be found, fought and give their loot; recipes and quests use it; nothing skips a stage of the pack.

### Quests
- [ ] Test word `order` on the full pack (it passed with 8 mods only).
- [ ] Finish quests before the ones they depend on: they count, and every reward can be claimed once.
- [ ] Read the rewards of each chapter: they fit the stage, and none is a boss or gate item.
- [ ] Look at every chapter's layout, most of all Coffee & Infusions (38 new quests) and Legends.

### Rain
- [ ] Rain that falls in one place wets and cools a player standing in it, and nobody beside it.

### Together
- [ ] A dedicated server with this branch's jars and configs starts, and a client joins and plays.
- [ ] An existing world opens without missing items.

## Release, only after all that and the user's yes
Fetch, merge a moved `main` into this branch, check again, then fast-forward `main`. Update the jars, `minecraft/config/flavorbuffs-common.toml` and `minecraft/config/ftbquests` on the server and all clients together, with the server stopped.

## Traps
- **Never push the local `main` of `Convergence Inventory Test` (442d3cc).** It holds the old history with other people's packs.
- That folder also holds uncommitted work of someone else, and an old first try of the jam toast in `convergence-src/wildorchard`. This branch replaces that try.
- `gen_quests.py` and `quest_flow.py` redraw quest pictures and move the `immersive` chapter on this machine: restore `build-data/assets`, `mod_links.json` and `immersive.snbt`.
- FTB Quests rewrites its files in game: restore them before a commit.
