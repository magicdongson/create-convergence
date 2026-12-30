# Technical documentation

Deliverable 14 of the brief. Written by QA from the git history (`c6c2161`, the last commit before the rework, to the fourth build `a5c6716` and the repairs after it) and from the sources. Each owner checks their part; the table at the end says who has.

`HANDOFF.md` holds the older notes of the pack, and `README.md` the setup. This file says how the rework is built and how to change it.

## 1. How the pack is built
Minecraft 1.21.1, NeoForge 21.1.268, about 195 mods. Other authors' mods are never changed and never in git: `mods.lock.json` names them, the setup downloads them. Everything of ours comes from these sources:

| Source | Tool | Result |
|---|---|---|
| `convergence-src/gen/modules/*.py` | `gen/run.py` | recipes, loot, tags, spawn and world files in `build-data/data` |
| `convergence-src/qc_*.py`, `quest_*.py` | `gen_quests.py` | the quest book in `minecraft/config/ftbquests`, its pictures in `build-data/assets` |
| `build-data` | `package.py` | `minecraft/mods/convergence-1.0.0.jar`, a mod without code |
| `convergence-src/<mod>/src`, `res` | `tools/build.sh <mod>` | the jar of an own mod |
| `tools/packs/*.patch`, `convergence-src/extend_ashen.py` | `tools/build_packs.py` | resource and shader packs, made on each player's computer from the originals |

**Order when something changed**, in `convergence-src`, with the game closed:

1. `tools/build.sh <mod>` and copy the jar to `minecraft/mods`. First, because the generator stops when a recipe names an item no jar has.
2. `python gen/run.py ../minecraft/mods build-data`
3. `python gen_quests.py ../minecraft/config/ftbquests/quests refs.json`. It needs Pillow and reads the recipes of step 2.
4. `python validate.py build-data refs.json`
5. `python package.py build-data ../minecraft/mods/convergence-1.0.0.jar`
6. `python ../docs/progression-rework/tools/static_check.py`

- A git worktree has no mods of other authors. There, set `PACK_MODS` to the `minecraft/mods` folder of the instance and `PRISM_DATA` to Prism's folder.
- During the rework only the lead builds and commits results: jars, `build-data`, `ftbquests`, `quest_links.json`, `mod_links.json`.
- `build-data/packdata.pickle` is only a cache and never belongs in git.

### How our files win
- `convergence-1.0.0.jar` loads after every mod named in `AFTER` in `package.py`. **A new mod whose files we replace must be added there**, or its own recipe can win.
- Files that `kaleidoscope_compat` has too are repeated under `packs/zz_top`; our mod `worldrules` loads that folder last.
- `g.write` gives every new recipe of ours a condition for each mod it names. If that mod is missing, only this recipe is.

## 2. Our own mods
| Mod | For | Changed by the rework |
|---|---|---|
| `worldtiers` | The world grows more dangerous with what its players beat: tiers, held-back mobs, elites | **new** |
| `alloygear` | Armor and tools of bronze, brass and constantan, cast and modular tools | values of other mods' gear from `alloygear_balance.json` (`ItemBalance`) |
| `nexus` | One inventory screen for equipment, accessories, backpacks, crafting, magic, terminals | faster: B13, B15; recipe book after `/reload`: B19 |
| `brassterminal` | Storage Terminal, Crafting Terminal and Storage Links | limit for requests: B16 |
| `supergear` | The Convergence armor | faster: B13 |
| `worldrules` | Rules for the world: waystones, graves, hearts, uses left on items, sickles | `/graves` cheaper: B18; `Sickles`: WORLD-043 |
| `blockxp` | Experience for breaking blocks | marks of placed blocks no longer pile up: B17 |
| `craftingtree` | What an item is made from and used for, as one tree | no |
| `firebox` | A burner for the Basin before the Nether | no |
| `flavorbuffs` | Foods give fitting effects | no |
| `pairdoors` | Matching double doors open and close together | **new**, WORLD-045 |
| `packview` | Side panels beside the vanilla inventory | no |
| `questitems` | Items in the quest book answer to EMI, client only | no |
| `shaderfixes` | Effects a shader pack cannot show, leaning rain kept out of houses | `RainRoofs`: VISUALS-060 |
| `steadyconnection` | No time-out while a game hangs, fewer frames in the background | **new**, QA-046, QA-047 |
| `tetheredcam` | Freecam with a leash of 32 blocks | no |
| `thinoutline` | How thick the block outline is | no |
| `titlescreen` | The pack's title screen | no |
| `wildorchard` | Fruit trees | extra seed: RECIPES-051; tree shapes: WORLD-044 |
| `handfit` | Punchy steps aside for hands and big weapons that other mods draw, client only | **new**, COMBAT-063 |
| `kitchenhands` | The eight Kaleidoscope Cookery stations worked close up, with Hands-On Delight | **new**, RECIPES-052 |
| `mealtime` | Eating animations for every food and drink, off by default, client only. Its dishes are CC BY-NC-ND: not for money | **new**, QUESTS-063 to QUESTS-067 |
| `wrenchmore` | The Create wrench turns and picks up 100 addon blocks, list in `WRENCH.md` | **new**, PROGRESSION-036 |
| `tomes` | Throwback's two tomes cost mana, never wear out, and are drawn as a book that opens in the air | **new**, TOMES-001 to TOMES-007 |
| `nexustest` | Tests in the game. **Never in the pack** | many new tests |

A mod's `deps` file lists the jars it compiles against. Its `README.md`, where there is one, says more.

### `worldtiers`
| Class | Does |
|---|---|
| `Tiers` | reads the data files |
| `TierRules`, `MoveClock` | rules and timing without Minecraft classes, tested by `test/TierRulesTest.java` |
| `TierData` | saved with the Overworld: tier, deeds, elite waiting times |
| `Deeds` | counts a beaten foe |
| `SpawnGate` | holds mobs back and asks for block light 0 |
| `Elites`, `Elite` | choose an elite, keep it |
| `Moves`, and `CantorMoves`, `GuardianMoves`, `StalkerMoves`, `TyrantMoves`, `ReaverMoves` | the moves |
| `TierCommand`, `Config` | `/worldtiers`; switches |

- **Data files** in `data/worldtiers/worldtiers/`: `tiers/`, mobs held back, guests, `elites/`. `96b_world_tiers.py` writes them all.
- **Commands:** `/worldtiers` for everybody. For operators `set`, `deed add`, `deed remove`, `check <mob>`, `elite <name> <pos>`, and `elite ... check`, which says why none would come.
- **Switches:** `deeds`, `hold_back_mobs`, `light_rule`, `new_mobs`, `title`, `elites`, `trial_elites` (off), `elite_chance`, `witness_distance`, `undead_break_doors` (off).
- **If the mod is removed**, the world still loads. The tier is lost, and elites become ordinary mobs. This is by design (`COMBAT.md`) and was not tried.
- Design and reasons: `COMBAT.md`. Fields of the data files: `convergence-src/worldtiers/README.md`.

## 3. The generator
`gen/run.py` runs every file in `gen/modules` in the order of its name. A later module sees what an earlier one wrote. A module is skipped when a mod of its `REQUIRES` is missing. `gen/static` is copied as it is. The fourth build has 3,420 recipes.

**New or changed by the rework**

| Module | For |
|---|---|
| `89b_protection` **new** | Protection counts half |
| `89c_gun_balance` **new** | damage of two guns |
| `95c_cataclysm_biomes` **new** | Cursed Pyramid and Frosted Prison also in modded deserts and snow |
| `95d_first_finds` **new** | two finds that came an age early |
| `96b_world_tiers` **new** | all data of `worldtiers` |
| `99a_gates` **new** | closes ways around an age |
| `99b_renewables` **new** | the approved renewable resources |
| `99c_later_ages` **new** | what one age makes goes into the next |
| `99e_maze_rewards` **new** | rewards of the Outer Lands |
| `20_electric`, `30_irons`, `40_skyward`, `60_boss_eyes`, `71_ars_nouveau`, `87_immersive`, `89_protection_pixel`, `90_capstone` | gates of the ages, inside the mod's own module |
| `84_end_nether`, `85_new_mods`, `85b_metals`, `85i_modular_tools`, `92_links`, `97b_one_kitchen`, `97c_qol` | smaller changes and repaired conflicts |
| `05_electrum` | **removed** |

**All others, not changed**

| Modules | For |
|---|---|
| `00_tags_unify`, `00b_tag_repairs`, `00c_quiet_log`, `00d_one_ring_slot` | shared tags, repairs of other mods' files |
| `10_wolfram`, `11_ores`, `85c_alloy_gear`, `85d_weaponry`, `85f_casting`, `85g_firebox`, `86b_last_copies` | metals, ores, casting |
| `31_school_orbs`, `32_irons_artifice`, `50_fossil_armor`, `91_ammo`, `94_gunsmithing` | magic upgrades, armor, guns and ammunition |
| `70_thaumaturge`, `71b_ars_create`, `76_arcane_exchange`, `76b_convergence_arcana`, `77_aspects`, `88_occultism`, `99w_spell_ways`, `99x_irons_originals` | magic mods and what joins them |
| `72_lso`, `78_climate`, `99y_armor_climate_check` | thirst, temperature, seasons |
| `73_backpacked`, `73b_sleeping_bags`, `85h_waystones` | backpacks, sleeping bags, waystones |
| `74_undead_revamped`, `75_monster_parts`, `92b_boss_links`, `92c_legendary_gaps`, `83_boss_meat` | mobs, their drops, repairs |
| `79_dragons_plus`, `80_machine_routing`, `87b_heavy_industry` | machines |
| `81_integrated_farming`, `85e_cookery`, `97_dishes`, `97d_any_block_any_wood`, `99b_three_portions`, `99d_pot_milk` | food, woods and slabs |
| `82_leaf_colours`, `93_animals`, `95_worldgen`, `95b_legendary_biomes`, `96_spawns` | world, animals, leaves |
| `86_polish`, `98_dedupe` | doubled recipes and names |
| `99z_supergear` | the Convergence armor |

Names decide the order: `99b_renewables` and `99b_three_portions` are two different modules.

## 4. Settings changed by the rework
| File in `minecraft/config` | Change | Why |
|---|---|---|
| `cataclysm-common.toml` | health, armor, damage and damage limits of the eight bosses | `COMBAT.md`, `equipment/cataclysm-limits.tsv` |
| `Undead_mobs.toml` | the Hunter breaks no fences or doors | COMBAT, LEAD-046 |
| `create_enchantment_industry-server.toml` | `ignoreEnchantmentCompatibility` off | `EQUIPMENT.md`: otherwise all kinds of Protection fit on one piece |
| `irons_artifice-server.toml` | damage of two weapons, 16 and 6 | `EQUIPMENT.md` |
| `thaumaturge-common.toml` | `allowChampionMobs` off, because our elites take their place | `COMBAT.md` |
| `ftbquests/` | the quest book, made by `gen_quests.py`: never edit it by hand | `QUESTBOOK.md` |

A server needs the same files.

**Textures:** `tools/packs/ashen.patch` and `eclipse.patch` hold only our changes to the packs. `Convergence Fixes` has two new Immersive Engineering textures and three repaired models of Undead Revamped. See `VISUAL-AUDIT.md`.

## 5. How to add something

### A recipe
Put it in the module of its mod, or in a new file whose name sorts to the right place:

```python
REQUIRES = ["create", "thaumaturge"]

def build(g):
    g.need("create:brass_casing", "thaumaturge:amber")          # stops the build when an item does not exist
    g.write("convergence:mixing/my_part", {
        "type": "create:mixing",
        "ingredients": [g.I("create:brass_casing"), g.I("thaumaturge:amber")],
        "results": [g.res("create:precision_mechanism", 1, 0.5)]})   # item, count, chance
```

- `g.shaped` and `g.mech` make crafting table and Mechanical Crafter recipes. `g.orig(id)` gives another mod's recipe, `g.disable(id)` removes one, `g.replace_key` swaps an ingredient.
- `g.tag`, `g.untag`, `g.loot`, `g.lang` and `g.file` do the same for tags, loot, names and any other file.
- Two recipes with the same input on one machine: the player gets only one of them. `static_check.py` finds that (`conflicts`).
- If it belongs to a gate or a ruling, add its line to `docs/progression-rework/tools/expected.py`. If it is a renewable resource, it needs a line in the matrix and an approval first.

### A quest
Add a `Q(...)` line to the chapter's `qc_*.py`:

```python
Q("a.press", "item:create:mechanical_press", None, "What it is for, in one or two sentences.", "a.wheel", 4, 2)
```

- In order: own name, task, title (`None`: the item's name), text, quests before it, place x and y. Then by name: `size`, `sh` (shape), `xp`, `opt=True` (side quest), `rw` (reward), `nxt` (what "Next" points to besides).
- Tasks: `item:ID` or `item:ID*COUNT`, `kill:ENTITY`, `dim:DIMENSION`, `adv:ADVANCEMENT`, `check`. How each is written: `quest_engine.py`.
- **Never change the name of a quest that players may have.** Its id is made from it, and progress would be lost.
- Then run steps 3 to 6 of section 1. The check `quests` finds an item that comes later than its chapter.

### A step of the route
`route.tsv` lists every step from the first log to the end of Age III. If a recipe on the way changes, `static_check.py --only route` says which line no longer works. The kinds of lines are explained at the top of `tools/route_check.py`. A new machine type goes into `Walker` there and into `Walk.java`.

### An elite
1. Add an entry to `ELITES` in `96b_world_tiers.py`: `base` (the mob), `min_tier`, `chance`, `biomes`, `health`, `hit`, `notice` (a sound), `sign` or `equipment`, `moves`, `loot`.
2. The existing moves are `closed_plates`, `pour`, `shield_line`, `mark`, `horn`, `grief`, `rod_ring` and `fall`, and those of the five later elites in their own `...Moves` classes. A new one is a class of its own; `Moves.create` finds it by its `id`, through its `switch` or the list `LATER`. It needs a wind-up of at least one second and an answer a player has, and it must not place or remove blocks.
3. Give it `trial=True` until it was tested; then it only comes with the switch `trial_elites`. All nine elites are on, none is on trial.
4. Run `worldtiers/test/run.sh <empty folder>`. In the game, `/worldtiers elite <name> <pos>` calls it.
5. Add it to a test class like `nexustest/Elites.java` and to `EliteLooks`. `EliteSpawns` finds it by itself.

### A test
- **Static:** a function in `static_check.py`, and a planted fault in `test_static_check.py` that proves the check can fail.
- **In the game:** a class with a static `main()` in `nexustest`; `run.py NAME MyClass --all` finds it by name. Rules and helpers: `nexustest/README.md`.
- **Pure logic:** keep it free of Minecraft classes and test it with plain Java, as `TierRulesTest` and `PaceTest` do.
- Only one game at a time, and only in the lead's test slot. What exists: `QA.md` section 3. What ran: `TESTING-REPORT.md`.

## 6. Interfaces other code can use
| From | What |
|---|---|
| `nexus` | `SlotModule`: another mod's real slots as a page. `describe` is asked every tick, so use `Kept` when it is not free |
| `brassterminal` | `Payloads.Bulk`: store, restock, tidy; each kind at most ten times a second for one player. `Payloads.contents`: what the storages hold |
| `worldtiers` | data files (section 2), the advancements `worldtiers:tier_1` and up for quests |
| `supergear` | `Buffs.here()`, `Buffs.toggle()` on the client |

They serve our own mods and can change with any version.

## 7. Known limits
- Open faults of our mods: `QA.md` section 5. B11, B12 and B14 wait for a measurement.
- Bosses keep their own moves in this version (LEAD-061).
- On Windows the tools fail on `build-data` in a deeply nested folder such as a worktree, because the paths get too long. Copy it to a short path, or let the generator write there.
- Tools read the files, not the game. Villager trades and drops made in code are not seen.
- What was never tried in the game: `TESTING-REPORT.md`.

## Checked by
| Part | Owner | Checked |
|---|---|---|
| 1, build and order | Lead | open |
| 2, `worldtiers`; 5, elite; boss values in 4 | Combat Designer | open |
| 2, `alloygear`; weapons and enchanting in 4 | Equipment Designer | open |
| 3, modules; 5, recipe | Recipe Engineer | open |
| 3, `95c`, `95d`, `99e` | World Designer | open |
| 4, textures; 1, packs | Visual Designer | open |
| 5, quest | Quest Designer | open |
| 2, other mods; 5, test; 6 | QA | yes, against the sources |
