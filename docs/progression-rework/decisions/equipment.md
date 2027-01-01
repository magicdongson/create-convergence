# Decisions: Equipment Designer

Format and rules: `RULES.md`, "Decision log". Entries 001 to 021 were written afterwards, from `EQUIPMENT.md`. The line "Built" says what is in the build; nothing was tested in the game. Numbers such as 008 mean entries of this log.

| No. | Decision | By | Status |
|---|---|---|---|
| EQUIPMENT-001 | Usual gear of each age | this agent | Active |
| EQUIPMENT-002 | Assumed enchantments | this agent | Active |
| EQUIPMENT-003 | How the balance is calculated | this agent | Active |
| EQUIPMENT-004 | Enemies used for each age | this agent | Active |
| EQUIPMENT-005 | When gear counts as too strong or dead | this agent | Active |
| EQUIPMENT-006 | New goals for hits to die | lead (LEAD-036) | Active |
| EQUIPMENT-007 | Damage of elites | lead (LEAD-036) | Active |
| EQUIPMENT-008 | Protection counts half | lead (LEAD-035) | Active |
| EQUIPMENT-009 | Kinds of Protection no longer stack | lead (LEAD-035) | Active |
| EQUIPMENT-010 | Super enchanting opens in Age VI | lead (LEAD-038) | Active |
| EQUIPMENT-011 | Values for the eight Cataclysm bosses | lead (LEAD-037) | Active |
| EQUIPMENT-012 | Advanced Netherite moves to Ages IV and V | lead (LEAD-038) | Active |
| EQUIPMENT-013 | Seven weapons and two armor sets too strong for their age | lead (LEAD-038) | Active |
| EQUIPMENT-014 | The Printer stays as it is | this agent | Active |
| EQUIPMENT-015 | School robes 20 to 15 armor | lead (LEAD-038) | Active |
| EQUIPMENT-016 | Weak gear gets better numbers | lead (LEAD-038) | Active |
| EQUIPMENT-017 | Immersive Engineering's steel gear goes | lead (LEAD-039) | Active |
| EQUIPMENT-018 | Bronze without heat | lead (LEAD-040) | Active |
| EQUIPMENT-019 | What stays although it stands out | this agent | Active |
| EQUIPMENT-020 | No new item, no change to durability | this agent | Active |
| EQUIPMENT-021 | Convergence Armor is left alone | lead (task text and `DESIGN.md` 6) | Extended by EQUIPMENT-033 |
| EQUIPMENT-022 | One list in `alloygear` for changed item values | this agent | Active |
| EQUIPMENT-023 | Gun files are made from the mod's jar | this agent | Active |
| EQUIPMENT-024 | The build is compared with `changes.tsv` | this agent | Active |
| EQUIPMENT-025 | Every row of `changes.tsv` must be in the build | this agent | Active |
| EQUIPMENT-026 | A game test for the balance table | this agent | Active |
| EQUIPMENT-027 | Steel tools point to Create Alloyed at the source | lead (LEAD-047) | Active |
| EQUIPMENT-028 | Ages in `gear.tsv` follow the finished build | lead (task text) | Active |
| EQUIPMENT-029 | Terminite gets the numbers of netherite | lead (LEAD-053) | Active |
| EQUIPMENT-030 | The game test also covers terminite and old steel tools | lead (task text) | Active |
| EQUIPMENT-031 | The bronze mining bonus is an attribute | this agent | Active |
| EQUIPMENT-032 | The Protection test reads the damage, not the health | this agent | Active |
| EQUIPMENT-033 | Magic armor helps all three magic mods | user, lead | Active |
| EQUIPMENT-034 | The Boots of the Traveller help all three magic mods | user, lead | Active |
| EQUIPMENT-035 | Press repair costs half the metal | user, this agent | Active |
| EQUIPMENT-036 | The tool slot key takes a weapon for a mob | user, this agent | Active |
| EQUIPMENT-037 | Tool slots show on the body in the places the hotbar leaves empty | user, this agent | Active |

### EQUIPMENT-001: Usual gear of each age
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: 0 `minecraft:iron_sword`, iron armor; I `alloygear:constantan_sword`, constantan; II `alloyed:steel_sword`, `subterrous` wolfram armor; III netherite sword and armor; IV `irons_spellbooks:spellbreaker`, netherite armor; V `upfall:levitite_sword`, levitite armor; VI `cataclysm:the_incinerator`, ignitium; VII `legendary_monsters:the_tesseract`, Convergence Armor.
- Why: One melee weapon and one full set that can be made in that age, near the middle and not the best. This is my judgement; nobody counted what players wear. The Tesseract is an Age VI item, because Convergence has no weapon of its own.
- Instead of: Diamond in Ages 0 and I, which is as early by recipe but asks for luck in mining; bronze in Age I, which needs a heated mixer (Age II). The strongest gear is a separate row set, `strongest_now`.
- Where: `equipment/loadouts.tsv`, `EQUIPMENT.md` 2
- To change it: Edit `loadouts.tsv`, run `tools/equipment_balance.py`. The goals and boss limits (006, 007, 011) depend on it.

### EQUIPMENT-002: Assumed enchantments
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Today: Sharpness and Protection I in Age 0, II in Age I, V and IV from Age II. In the proposal: Sharpness 1, 2, 3, 3, 4, 5, 5, 5 and Protection 1, 2, 3, 3, 4, 4, 4, 4 for Ages 0 to VII.
- Why: The Printer and Blaze Forger of Create Enchantment Industry are Age II items by recipe, so one book can be copied. The lower levels in the proposal are a guess: no proposed change stops full enchanting in Age II.
- Instead of: Full enchantments from Age II in the proposal as well. Survival in Ages II and III would then be higher than the table says.
- Where: `equipment/loadouts.tsv`, `EQUIPMENT.md` 2 and 4
- To change it: Edit the two columns, run the tool.

### EQUIPMENT-003: How the balance is calculated
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Every hit lands; no critical hits, potions, food, shields or healing; at most 2 melee hits a second; 20 health; armor counts to 30. A mob does its base damage without a held weapon. Bosses of Cataclysm follow the bucket in `IABoss_monster`.
- Why: Same terms for all ages, and each rule was read from a class file or is vanilla's formula.
- Instead of: Guessing how often players miss or eat. It would hide the differences between gear.
- Where: `tools/equipment_balance.py`
- To change it: Edit the tool. All result tables change.

### EQUIPMENT-004: Enemies used for each age
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Four common mobs an age, for example zombie, spider and pillager in 0, and Draugr, Deepling Brute and Koboleton in VI. Elites use the planned numbers of `COMBAT.md` 4; Age I uses the Clogger.
- Why: They follow Combat's tiers. The choice of four is mine.
- Instead of: All 243 mobs of `mobs.tsv`, where rare and passive ones would blur the range.
- Where: `COMMON`, `ELITE` and `BOSS` in `tools/equipment_balance.py`
- To change it: Edit those lists, run the tool.

### EQUIPMENT-005: When gear counts as too strong or dead
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Too strong: at least the damage per second of the usual weapon two ages later and 25% above its own age. Weak: below 95% of the usual weapon two ages earlier. Armor was compared by hand.
- Why: Two ages leave room for finds and preferences. The numbers are a judgement.
- Instead of: Comparing with the next age only, which flags half the list.
- Where: column `flag` in `equipment/gear.tsv`, `EQUIPMENT.md` 6
- To change it: The marks came from a script outside the repository; change them in the table.

### EQUIPMENT-006: New goals for hits to die
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-036), on this agent's proposal
- Choice: Common enemies 12 to 20 hits instead of 7 to 10, elites 6 to 8 instead of 4 to 5.
- Why: Netherite without enchantments already survives 17 hits of 5. The old goals would need common mobs of 11 to 17 damage.
- Instead of: Raising all mob damage, which `DESIGN.md` 5 rules out; weaker armor in general.
- Where: `EQUIPMENT.md` 3; goals now in `COMBAT.md` 5
- To change it: Combat's table and the elite hits (007).
- Built: nothing to build; a goal for 007 and for `COMBAT.md`.

### EQUIPMENT-007: Damage of elites
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-036), on this agent's proposal
- Choice: 13 a hit in Ages II and III, 14 in IV, 21 in V and VI. Planned are 7 to 14. Health may stay as planned, with 7 to 19 hits to kill.
- Why: These values give about 7 hits to die with the proposed Protection.
- Instead of: Health of 200 to 300 for Combat's goal of 20 to 30 hits. Their moves already take time.
- Where: `EQUIPMENT.md` 3
- To change it: Depends on 001, 002, 006 and 008.
- Built: open; it is data of `worldtiers`, by the Combat Designer.

### EQUIPMENT-008: Protection counts half
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-035), on this agent's proposal
- Choice: `minecraft:enchantment/protection`: 0.5 for the first level and 0.5 for each further one, instead of 1.0 and 1.0. Full Protection IV takes 32% instead of 64%. Fire, Blast and Projectile Protection stay.
- Why: It is the largest step in survival, more than any metal, and one data file.
- Instead of: 0.75, which still gives 32 hits of 5 damage; 0.6 (27 hits); a lower highest level, which would break books players own; stopping the Printer (014).
- Where: rank 1 in `equipment/changes.tsv`, `EQUIPMENT.md` 4
- To change it: One file, `89b_protection.py`. Gear already worn weakens at once. Needs 009.
- Built: in `gen/modules/89b_protection.py`. Not tested in the game.

### EQUIPMENT-009: Kinds of Protection no longer stack
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-035), on this agent's proposal
- Choice: `ignoreEnchantmentCompatibility` from `true` to `false` in `create_enchantment_industry-server.toml`.
- Why: Otherwise four kinds on one piece bring back what 008 takes away.
- Instead of: Halving all four kinds.
- Where: rank 2 in `equipment/changes.tsv`
- To change it: One config value. It also forbids other pairs, such as Sharpness with Smite.
- Built: yes. The setting is only read by super enchanting and by the Blaze Forger in super mode; everything else refused such pairs before. Now refused there too: any two of Protection, Fire, Blast and Projectile Protection; any two of Sharpness, Smite, Bane of Arthropods, Impaling, Density, Breach and `wan_ancient_beasts:hunter_mark`; Depth Strider with Frost Walker; Infinity with Mending; Multishot with Piercing; Fortune with Silk Touch; Riptide with Channeling or Loyalty; `subterrous:battering` with Knockback; `undead_revamp2:devillsweep` with Sweeping Edge; `wan_ancient_beasts` Blood Thirst with Life Steal; and what `mynethersdelight:poaching` lists. Gear and books that hold a pair keep it, and it keeps working. The Printer has no check, so such a book can still be copied, but in the Blaze Forger only the first of a pair goes onto a clean item. Read from the class files, not tested in the game.

### EQUIPMENT-010: Super enchanting opens in Age VI
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), on this agent's proposal
- Choice: `create_enchantment_industry:super_enchanting_template` by deploying `cataclysm:witherite_ingot` onto the Super Experience Block, instead of pressing the block.
- Why: Protection V and Sharpness VI are possible in Age II today.
- Instead of: Setting the level extensions to 0, which removes the feature.
- Where: rank 3 in `equipment/changes.tsv`
- To change it: One recipe in `85_new_mods.py`.
- Built: yes, by the Recipe Engineer. Not tested in the game.

### EQUIPMENT-011: Values for the eight Cataclysm bosses
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-037), on this agent's proposal
- Choice: Health multiplier, hit limit, limit per second: Harbinger 1.8, 24, 24; Leviathan 2.0, 24, 24; Ignis 1.8, 24, 24; Maledictus 2.0, 26, 26; Scylla 2.0, 28, 26; Ender Guardian 1.4, 32, 26; Ancient Remnant 1.8, 30, 28; Netherite Monstrosity 1.6, 32, 30.
- Why: Gives 43 to 68 s with a levitite sword; the goal is 45 to 75. I picked the values by hand from a trial of many. They are not tested in the game.
- Instead of: Combat's values: the first four bosses then fall in about 30 s. Without more health, a higher limit only shortens the fights.
- Where: rank 4 in `equipment/changes.tsv`, `equipment/cataclysm-limits.tsv`, `EQUIPMENT.md` 5
- To change it: `cataclysm-common.toml`. If fights feel long, lower only `health_multiplier`. Try the Harbinger first.
- Built: yes, by the Combat Designer. Not tested in the game.

### EQUIPMENT-012: Advanced Netherite moves to Ages IV and V
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), on this agent's proposal
- Choice: One added part changes: gold ingot takes `irons_spellbooks:mithril_ingot`, emerald `occultism:iesnium_ingot`, diamond `upfall:nimbusite_ingot`, in the mixer and in the arc furnace.
- Why: The diamond set (26 armor, sword 11) beats levitite of Age V and is had in Age III.
- Instead of: Lower numbers for the sets, which would leave them without a purpose.
- Where: rank 6 in `equipment/changes.tsv`
- To change it: Six recipes in `85b_metals.py`, owned by the Recipe Engineer.
- Built: yes, by the Recipe Engineer. Not tested in the game.

### EQUIPMENT-013: Seven weapons and two armor sets too strong for their age
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), on this agent's proposal
- Choice: Iesnium Butcher Knife 15 to 8; Flaming Ruby Sword 10 @ 2.0 to 8.5 @ 1.8; Primitive Machete 12 to 9; Nailgun nails 8 and 5 to 5 and 3, rate 2 to 3 ticks; Gatling 12 and 8 to 8 and 6; Six Shooter 8 to 6; Blunderbuss 22 to 16; Bostrox helmet 6 to 3; Bone Reptile `armor_multiplier` 0.73.
- Why: Each beats usual gear of a later age. The new numbers are my estimate: a little above the usual weapon, so that they stay worth making.
- Instead of: Dearer recipes; the guns would still be the best weapon for bosses.
- Where: ranks 5 and 7 to 9 in `equipment/changes.tsv`
- To change it: One value each.
- Built: `alloygear` (022), `89c_gun_balance.py` (023), `irons_artifice-server.toml`, `cataclysm-common.toml`. Cataclysm rounds armor, so the Bone Reptile helmet gets 4. Not tested in the game.

### EQUIPMENT-014: The Printer stays as it is
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: No proposal against copying enchanted books, and none against Sharpness.
- Why: Enchanting by machine is what a Create pack is about, and 008 takes away the harm. Sharpness adds 3 a hit, which matters less in every age.
- Instead of: A list of books that cannot be copied, or a higher price. Take this up again if 008 is refused.
- Where: `EQUIPMENT.md` 4
- To change it: `printingEnchantedBookCostMultiplier` in `create_enchantment_industry-server.toml`.

### EQUIPMENT-015: School robes 20 to 15 armor
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), on this agent's proposal
- Choice: Nine school sets of Iron's Spells: helmet 2, chestplate 6, leggings 5, boots 2. Mana and spell power stay.
- Why: They give diamond's armor points for wool and essence in Age 0.
- Instead of: A later recipe. Iron's original recipes stay by the user's choice, so I left them alone.
- Where: rank 10 in `equipment/changes.tsv`
- To change it: Attribute event in `alloygear`.
- Built: in `alloygear` (022). Not tested in the game.

### EQUIPMENT-016: Weak gear gets better numbers
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-038), on this agent's proposal
- Choice: Immolator 12, Annihilator 11, Meat Shredder 12, Tidal Claws 11; Enderitium Sword 10 and Axe 12; Fiery Jaw and Golden Halbert 9; Bostrox Sword 6.5 @ 1.6; Bone Dagger speed 2.4.
- Why: Each is weaker than gear one or more ages earlier. The new numbers are estimates.
- Instead of: Removing them, which loses trophies.
- Where: ranks 11 and 12 in `equipment/changes.tsv`
- To change it: Config for the four of Cataclysm, attribute event for the rest.
- Built: `cataclysm-common.toml` and `alloygear` (022). Not tested in the game.

### EQUIPMENT-017: Immersive Engineering's steel gear goes
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-039), on this agent's proposal
- Choice: Remove the recipes of `immersiveengineering:armor_steel_*` and of its steel sword, axe, pickaxe, shovel and hoe, with their five tool assembly recipes. Create Alloyed's steel gear stays.
- Why: Same metal, nearly the same numbers, and Alloyed's set has a bonus. It follows the user's choice of one of each metal.
- Instead of: Keeping both; removing Alloyed's.
- Where: rank 13 in `equipment/changes.tsv`
- To change it: `98_dedupe.py`. Existing items keep working.
- Built: yes, by the Recipe Engineer. Not tested in the game.

### EQUIPMENT-018: Bronze without heat
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-040), on this agent's proposal
- Choice: `alloyed:mixing/bronze_ingot` and `bronze_ingot_x3` lose `heated`, so bronze opens in Age I.
- Why: Bronze gear is as strong as iron and arrives beside steel.
- Instead of: Leaving bronze as a building metal, as `MATERIALS.md` says.
- Where: rank 14 in `equipment/changes.tsv`
- To change it: Two recipes. If taken, 001 may use bronze for Age I.
- Built: yes, by the Recipe Engineer. Not tested in the game.

### EQUIPMENT-019: What stays although it stands out
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Diamond gear in Age 0, the Hell Knife, thallasium gear, Create Weaponry's katana, glaive and mace, and the Age V sets of 20 to 24 armor.
- Why: Diamond is vanilla and expected; the knife is a rare find; katana and glaive reach further; the Age V sets differ by function.
- Instead of: Changing each to fit the table.
- Where: `EQUIPMENT.md` 6
- To change it: Add a row to `equipment/changes.tsv`.

### EQUIPMENT-020: No new item, no change to durability
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: Every age gets its reason to change gear from existing functions (`EQUIPMENT.md` 7). Durability and repair stay.
- Why: The brief asks for new items only when nothing existing can do the job. The functions exist but are hardly explained.
- Instead of: New alloys or sets for Ages IV and V.
- Where: `EQUIPMENT.md` 7
- To change it: Quest texts by the Quest Designer.

### EQUIPMENT-021: Convergence Armor is left alone
- Date, status: 2026-12-27, Active
- Decided by: lead (task text and `DESIGN.md` 6)
- Choice: No change to `supergear`.
- Why: It stays the top and is not strengthened.
- Instead of: -
- Where: `EQUIPMENT.md` 2
- To change it: The lead or the user says so.

### EQUIPMENT-022: One list in `alloygear` for changed item values
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `alloygear_balance.json` holds old and new value for 46 items. `ItemBalance.java` swaps the number when the game asks an item for its attributes. If the item's own value is not the expected old one, it is left alone and the server log names it.
- Why: Fight and tooltip read the same event, so they agree, and gear players already own follows. The old value guards against silent changes in a mod update. It runs after Legendary Monsters, which sets its weapons in the same event.
- Instead of: Changing the default components of the items, which would not reach Legendary Monsters' weapons.
- Where: `convergence-src/alloygear`
- To change it: Edit the list and `changes.tsv`, build `alloygear`.

### EQUIPMENT-023: Gun files are made from the mod's jar
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: The generator reads `nailgun.json` and `gatling.json` from Create: Gunsmithing's jar and writes them with new damage and rate. It stops if an old value differs. The module is `89c_gun_balance.py`, not `94_gunsmithing.py`, which belongs to the Recipe Engineer.
- Why: The game takes the whole file from the last pack, and our pack is loaded after `cgs`. A copy in the repo would go stale and contain another author's data.
- Instead of: A copy in the repo; changing bullets in code.
- Where: `gen/modules/89c_gun_balance.py`
- To change it: Edit the numbers there and in `changes.tsv`.

### EQUIPMENT-024: The build is compared with `changes.tsv`
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `tools/equipment_check.py <build-data> [alloygear.jar]` reads the generated files, the configs and the jar. It also fails if anything else in the guns' files or the Protection file differs from the original. Rows of other owners show as open and do not fail.
- Why: The table is the balance table of the pack, so a drift between table and build must show.
- Instead of: A list of expected values inside the test, which would be a second table.
- Where: `tools/equipment_check.py`
- To change it: When the other rows are built, add their ranks to `MINE`, so that they fail too.

### EQUIPMENT-025: Every row of `changes.tsv` must be in the build
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `equipment_check.py` fails on any row that is not built, no longer only on mine. Changes that part of 024.
- Why: All 50 rows are built now, so an open one is a step back.
- Instead of: Keeping the list of my own ranks.
- Where: `tools/equipment_check.py`
- To change it: Take a row out of `changes.tsv` when it is no longer wanted.

### EQUIPMENT-026: A game test for the balance table
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `nexustest/Gear.java` reads the tooltip of the 46 items and of Cataclysm's four weapons, swings each weapon at an iron golem, puts on the nine robe sets, shoots the Nailgun and Gatling, and takes 10 damage without Protection, with I and with IV. A Blaze Forger in super mode is offered a second kind of Protection, and Unbreaking as the counter-check.
- Why: The offline check cannot see what other mods do at run time.
- Instead of: Pulling the trigger and running the forger with liquid. The test makes the shot with the mod's own projectile and calls the forger's own rule, so ammunition, air, trigger, tanks and the 3 ticks between nails are not covered.
- Where: `convergence-src/nexustest/src/dev/convergence/nexustest/Gear.java`
- To change it: The numbers come from `alloygear_balance.json`; those of Cataclysm and the guns stand in the class.

### EQUIPMENT-027: Steel tools point to Create Alloyed at the source
- Date, status: 2026-12-27, Active
- Decided by: lead (task text and LEAD-047), on this agent's proposal
- Choice: The casting list and Protection Pixel's recipes name `alloyed:steel_*`. In the list of modular tools, Immersive Engineering's line stays and is marked `"old": true`: no recipe is made from it, but tools that exist keep handle bonus, press repair and loose heads.
- Why: `99c_later_ages.py` had to undo at the end what earlier modules wrote. The build is the same as before, except that Alloyed's five tools take the tag `alloygear:handles` instead of a list of the same seven handles.
- Instead of: Removing the line, after which a broken head could never be repaired.
- Where: `alloygear_modular.json`, `alloygear_casting.json`, `85i_modular_tools.py`, `89_protection_pixel.py`, `99c_later_ages.py`
- To change it: The `old` mark in the list; build `alloygear`.

### EQUIPMENT-028: Ages in `gear.tsv` follow the finished build
- Date, status: 2026-12-27, Active
- Decided by: lead (task text), found by the Progression Architect
- Choice: Terminite 5, Advanced Netherite gold and emerald 4, diamond 5, bronze 1; Immersive Engineering's four steel armor pieces leave the table. All 624 items, 18 guns and 91 trinkets were compared with `tools/ages.py` on a new build: no other age differs. `loadouts.tsv` gains `strongest_proposed` for Ages III to V.
- Why: The table was made before the recipe changes. Every `usual_now`, `strongest_now` and `usual_proposed` row of `balance.tsv` stays the same, so the approved numbers stand.
- Instead of: Correcting `strongest_now` too, which shows the pack before the changes.
- Where: `equipment/gear.tsv`, `loadouts.tsv`, `balance.tsv`
- To change it: Compare again after recipe changes. By recipe alone the gold and emerald sets are still possible earlier (`earliest_by_recipe`), through chest finds.

### EQUIPMENT-029: Terminite gets the numbers of netherite
- Date, status: 2026-12-27, Active
- Decided by: lead (LEAD-053), on this agent's proposal
- Choice: Sword 7 to 8 damage, chestplate 7 to 8 armor, toughness of each piece 1 to 3: a full set has 20/12 instead of 19/4. Dodge, reach and the other tools stay as they are.
- Why: As an Age V metal it was weaker than netherite from Age III; the dodge stops only 30% of projectiles, once in 6 seconds. Now a full set survives 8 to 25 common hits instead of 6 to 19. Levitite (24/16, sword 10) and aeternium (24/14, sword 8.5) stay ahead, so it is a side choice and the step to aeternium.
- Instead of: Leaving it to the dodge alone, or numbers near levitite, which would make aeternium pointless.
- Where: `alloygear_balance.json`, `ItemBalance.java` (can now change toughness), `changes.tsv` rank 15
- To change it: Five lines in the list and in `changes.tsv`; build `alloygear`. The game test counts 51 items.

### EQUIPMENT-030: The game test also covers terminite and old steel tools
- Date, status: 2026-12-27, Active
- Decided by: lead (task text); terminite by this agent
- Choice: Adds to 026: tooltips of 51 items, the terminite set on a player, an old Immersive Engineering steel pickaxe (handle bonus, three ingots on a depot, repair by a running press, broken head), and the five new steel heads, which must give Alloyed's tools.
- Why: LEAD-047 promises the repair, and nothing offline can show it.
- Instead of: A class of its own, which would need another start of the game.
- Where: `Gear.java`, which uses the helpers of `ModularTools.java`
- To change it: `oldSteel()` and `robes()` in `Gear.java`

### EQUIPMENT-031: The bronze mining bonus is an attribute
- Date, status: 2026-12-27, Active
- Decided by: this agent; the repair of B10 is a task of the lead
- Choice: The server still counts the blocks mined in a row and turns them into a modifier of `player.block_break_speed` (`alloygear:work_hardened`, 8% to 40%). It is only set when its value changes: at most five times in a run and once at its end, nothing while the full bonus lasts.
- Why: Only the server posts the event for a broken block, so the client always counted 0 and mined at normal speed. The game sends attributes to the client by itself.
- Instead of: A packet of our own, or counting on the client too with a mixin, which could disagree with the server.
- Where: `AlloyBonuses.java`: `tick`, `set`, `broke`; test `workHardened()` in `Gear.java`
- To change it: The 8% stand in `tick`, the limit of five in `broke`.

### EQUIPMENT-032: The Protection test reads the damage, not the health
- Date, status: 2026-12-27, Active
- Decided by: this agent
- Choice: `Gear` takes the final damage from the game's event and runs this part last. The tooltip check accepts the sum that another mod writes in brackets.
- Why: In the first run 10 damage cost 12 health. Legendary Survival Overhaul gives each hit to a limb; head, arms and feet break at 8 damage, chest and legs at 12 (at 20 health). A broken limb takes one heart off the maximum, before the damage is subtracted, so a player at full health loses 2 more. The damage itself was 10.
- Instead of: Switching the mod's limbs off for the test.
- Where: `Gear.java`; the mod: `CommonNeoForgeEvents.onEntityHurtDamage`, `BodyDamageAttachment.updateBrokenHearts`
- To change it: Nothing planned. The limbs are settings in `minecraft/config/legendarysurvivaloverhaul-common.toml`.
- In play: A broken limb costs one heart until it is healed. A projectile to a head without a helmet does double damage (`onEntityHurtDamage`: final damage x 2.0, only for damage tagged `is_projectile`). `EQUIPMENT.md` 2 says what that means for the table.
- Corrected: This entry first said that a badly hurt chest means 20% more damage, which is only the effect's text. The code (`onEntityHurt`) multiplies by 1 + 0.2 x level + 1, so by 2. Found by the Combat Designer; the effect goes off the chest in the sixth build (LEAD-065).

### EQUIPMENT-033: Magic armor helps all three magic mods
- Date, status: 2026-12-28, Active
- Decided by: user (the request), lead (the numbers)
- Choice: Per piece. Thaumaturge's robe 50 mana, goggles of revealing 50 mana, crimson robe and fortress 75 mana and 2% spell power, void robe 150 mana and 8% spell power (raised from 125 and 5% on the same day, by the user). Iron's sets 1% (wandering magician), 2% (pumpkin), 3% (schools, wizard), 4% (netherite battlemage and boss pieces) off vis costs; Ars robes 3%. Convergence Armor 5% per piece, what the void robe inside it gave.
- Why: Iron's and Ars already share mana and spell power, so only Thaumaturge stood apart. Its own discounts are 2-3% (robe) and 5% (void), which is the scale used. The void robe is Age IV and has to beat Iron's school robes, which are made in Age 0 and give 125 mana and 5% general spell power.
- Instead of: One merged armor set, which takes away looks and recipes; mana for wands, which would do away with vis.
- Where: `alloygear/res/alloygear_magic.json`, `MagicArmor.java`; test `Magic`
- To change it: The numbers in that file.
- Extends: EQUIPMENT-021. Convergence Armor gains the discount it had lost.

### EQUIPMENT-034: The Boots of the Traveller help all three magic mods
- Date, status: 2026-12-29, Active
- Decided by: user (the request), lead (the numbers)
- Choice: 100 mana, 4% spell power and 3% off vis costs.
- Why: The void robe, crimson robe and fortress have no boots, so these are the fourth piece. Wizard boots give 125 mana, 5% and 3%; these are a little lower because they also give speed and jump. They had no vis discount of their own, so they get all three.
- Instead of: 50 mana like the cloth boots, which is low for an Age IV item.
- Where: `alloygear/res/alloygear_magic.json`, `GogglesAccessMixin.java` (Thaumaturge cut 7.999% to 7%, now 8%); test `Magic`
- To change it: The numbers in that file.
- Extends: EQUIPMENT-033.

### EQUIPMENT-035: Press repair costs half the metal
- Date, status: 2026-12-29, Active
- Decided by: user ("it should take half the materials (rounded up) to repair broken tool heads"); that it also holds for worn tools: this agent
- Choice: A full repair takes half of what the head was cast from, rounded up: pickaxe and axe 2 instead of 3, sword and hoe 1 instead of 2, shovel 1. The same rate holds for a tool that is only worn. Mending still makes each ingot restore half as much again.
- Why: At the old price for worn tools, letting a pickaxe break would have been cheaper than repairing it in time.
- Instead of: Half price for broken heads only. A new default under the old name `repairCost`: worlds that exist have 1.0 in their file and would have kept it.
- Where: `alloygear`: `ModularConfig.java`, option `repairMetal`; tests `ModularTools`, `Gear`
- To change it: `repairMetal` in `alloygear-server.toml` of the server.

### EQUIPMENT-036: The tool slot key takes a weapon for a mob
- Date, status: 2026-12-29, Active
- Decided by: user (sword, axe, knife in that order); distance and exceptions: this agent
- Choice: A tap takes the first weapon there is when a mob is under the crosshair, up to 24 blocks away. Grass does not hide a mob, walls do. Without a weapon the key works as before. The player's own pets, the own mount, armor stands and invisible mobs do not count.
- Why: The hand reaches three blocks, and by then the fight has begun. Next to the own dog the key should still find the tool for the block.
- Instead of: Only mobs within reach.
- Where: `nexus`: `BeltClient.mobInView`, `weapon`; client option `toolForBlock` switches both off; test `ToolBody`
- To change it: `SIGHT` and `WEAPONS` in `BeltClient`.

### EQUIPMENT-037: Tool slots show on the body in the places the hotbar leaves empty
- Date, status: 2026-12-29, Active
- Decided by: user (the request), this agent (the places)
- Choice: Weapon Master has nine places, one for each hotbar place. A tool slot gets a place whose hotbar item is not drawn (empty, torches, blocks). The same item in hotbar and tool slot is shown once. The tool in the hand is not on the body. Each tool slot has an eye that hides its tool. Everything that fits a tool slot is drawn, also the 17 weapons that Weapon Master skipped, such as The Incinerator.
- Why: Two things then never hang in the same spot, and the player's own settings for the nine places keep working.
- Instead of: Six more places, which would cross the nine and need a screen for their settings.
- Where: `nexus`: `BodyTools.java`, `BodyToolsMixin`, `BodyToolsServerMixin`; test `ToolBody`
- To change it: `ORDER` and `BEST` in `BodyTools`.

### EQUIPMENT-038: Magic armor makes mana come back faster
- Date, status: 2027-01-01, Active
- Decided by: user (the request), this agent (the numbers)
- Choice: Every magic armor piece gives percent faster mana regeneration, 2 (wandering magician) to 15 (Convergence Armor, its helmet 50). Ars robes give 8/12/16 (sorcerer), 7/10/14 (arcanist), 6/9/12 (battlemage) by tier, in place of the fixed 1/2/3 of Ars. Threads and enchantments keep their fixed numbers.
- Why: Iron's gives back 2% of the maximum mana a second. More mana never shortened the time to fill up, and no line told of regeneration. The fixed number of Ars, turned into Iron's, was worth 61% for a tier 1 set and 114% for a tier 3 set, more than Convergence Armor, and less the more mana one had.
- Instead of: A higher base regeneration for everybody, which armor would not change; a lower `cross_system_regen_multiplier`, which also weakens threads, enchantments and potions.
- Where: `regen` and `flat_regen` in `alloygear/res/alloygear_magic.json`, `MagicArmor.java`; test `Magic`
- To change it: The numbers in that file.
- Left alone: Mana Depletion of Create: Wizardry. Below 5 mana there is no casting, 30% less speed and a quarter of the regeneration, until about 3 seconds after. Its switch is `manaDepletionEnabled`.

### EQUIPMENT-039: All magic armor on one curve
- Date, status: 2027-01-01, Active
- Decided by: user ("proper scaling between ALL magic sets"), this agent (the numbers)
- Choice: Mana, general spell power and regeneration of a whole set. Wandering magician 160, 4%, 8%. Scarecrow and Thaumaturge's robe with goggles 300, 8%, 16%. Shabby Wizard 240, 12.5%, 16%. Wizard 400, 16%, 16%. School robes and Gluttonous Chef 400, 16%, 20%, and 28% in their school. Crimson cult 400, 16%, 20%. Netherite battlemage 600, 36%, 28%. Void robe with traveller boots 675, 44%, 38%. Crystalite 740, 51%, 44%. Convergence Armor 1000, 80%, 95%. Ars by tier, with its own mana: sorcerer 280, 8%, 32% / 400, 20%, 48% / 640, 36%, 64%; arcanist 240, 8%, 28% / 360, 16%, 40% / 560, 28%, 56%; battlemage 200, 4%, 24% / 320, 12%, 36% / 480, 20%, 48%. Single pieces: fortress 125, 5%, 7%; paladin, infernal sorcerer and boots of speed 200, 14%, 12%; tarnished crown 175 and 25% regeneration.
- Why: Iron's multiplies general and school power. Four school robes from Age 0 came to 1.20 x 1.40 = 1.68 in their school, more than Convergence Armor with 1.60; now 1.48 and 1.80. The wizard's robe is what a school robe is made from, so it may not give more. Of the Ars sets the light one gives the most magic, since the heavy one has 20 armor to its 11.
- Instead of: Moving the recipes of the school robes to a later age, which takes early mages their clothes.
- Where: `alloygear_magic.json`, `MagicArmor.java`. A number joins the line the piece already has, so nothing is listed twice; a negative one lowers it. Armor points stay in `alloygear_balance.json`. Thaumaturge's robe and Crystalite also get spell power from `classes_gear.json`.
- To change it: The numbers in that file.
- Changes the numbers of EQUIPMENT-033 and EQUIPMENT-034.

### EQUIPMENT-040: Convergence Armor gives 1,000 mana
- Date, status: 2027-01-01, Active
- Decided by: user
- Choice: 250 of Iron's mana a piece. It gave 200 of Iron's and 200 of Ars'.
- Why: Both share one pool, so the set came to 1,600, more than twice the next best.
- Instead of: Keeping both lines with smaller numbers, which shows two lines of maximum mana.
- Where: `ConvergenceArmor.java` in `supergear`; tests `Magic`, `SuperArmor`
- To change it: The number there.
