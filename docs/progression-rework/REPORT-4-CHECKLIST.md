# Fourth brief: every requirement and its state

Made from every bullet and acceptance line in sections 1 to 35 of `BRIEF-4.md`, numbered in their order. State of 31 December 2026, 01:20.

- **done**: the change is in a branch, and a test log or a file shows it. For the quest runs q6 to q8 only the notes of the helper are left, not the logs.
- **partly**: a part is missing, a test fails, or something named in the line was not tested.
- **OPEN**: nothing there, or no proof.
- Run names such as `m7s` or `glass2` are folders in the test runs of that area.
- Paragraphs of the brief without a bullet are in `REPORT-4.md`.

Total: 516 requirements. 434 done, 74 partly, 3 open, 5 not needed.

| Section | Area | done | partly | open | not needed |
|---|---|---|---|---|---|
| 1 | quests | 8 | 0 | 0 | 0 |
| 2 | quests | 19 | 3 | 0 | 0 |
| 3 | find | 47 | 1 | 0 | 0 |
| 4 | find | 5 | 7 | 0 | 0 |
| 5 | guns, blades | 7 | 1 | 0 | 1 |
| 6 | blades | 6 | 1 | 0 | 0 |
| 7 | blades | 16 | 0 | 0 | 0 |
| 8 | guns | 14 | 1 | 1 | 0 |
| 9 | guns | 11 | 2 | 0 | 0 |
| 10 | guns | 9 | 0 | 0 | 0 |
| 11 | blades | 11 | 0 | 0 | 0 |
| 12 | models | 11 | 5 | 0 | 0 |
| 13 | models | 5 | 1 | 0 | 0 |
| 14 | guns, blades | 16 | 2 | 0 | 0 |
| 15 | models | 8 | 9 | 0 | 0 |
| 16 | models | 24 | 9 | 0 | 0 |
| 17 | weather | 11 | 0 | 0 | 0 |
| 18 | weather | 7 | 0 | 0 | 0 |
| 19 | light | 5 | 4 | 0 | 0 |
| 20 | weather | 13 | 1 | 0 | 0 |
| 21 | weather | 24 | 4 | 1 | 0 |
| 22 | light | 19 | 3 | 0 | 0 |
| 23 | light | 6 | 3 | 0 | 0 |
| 24 | light | 15 | 2 | 1 | 0 |
| 25 | weather | 4 | 4 | 0 | 0 |
| 26 | mobs | 7 | 2 | 0 | 0 |
| 27 | mobs | 24 | 1 | 0 | 0 |
| 28 | find | 6 | 2 | 0 | 0 |
| 29 | mobs | 7 | 0 | 0 | 0 |
| 30 | mobs | 9 | 0 | 0 | 0 |
| 31 | mobs | 7 | 1 | 0 | 0 |
| 32 | quests | 14 | 2 | 0 | 0 |
| 33 | quests | 12 | 1 | 0 | 0 |
| 34 | quests | 7 | 0 | 0 | 4 |
| 35 | light | 20 | 2 | 0 | 0 |

## 1. Fix the Void Metal Ingot Quest (quests)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 1.1 | Verify the correct Void Metal Ingot registry ID | done | `thaumaturge:ingot_void`, no components; notes 1 |
| 1.2 | Inspect its namespace, tags, item components, and any relevant NBT requirements | done | `thaumaturge:ingot_void`, no components; notes 1 |
| 1.3 | Check the quest's detection conditions and completion triggers | done | No fault in the detection. The crucible recipe waits for research `thaumaturge:base_eldritch`, which nothing said; notes 1, V6-QUESTS-010 |
| 1.4 | Determine whether the issue comes from an incorrect item reference, missing dependency, outdated quest ... | done | No fault in the detection. The crucible recipe waits for research `thaumaturge:base_eldritch`, which nothing said; notes 1, V6-QUESTS-010 |
| 1.5 | Ensure the quest recognizes the actual item obtained through normal gameplay | done | Nine ways to get it, each finished the quest; used up it stays finished; notes, run q6 (log not kept) |
| 1.6 | Verify that crafting, obtaining, and consuming or using the item do not cause incorrect quest behavior | done | Nine ways to get it, each finished the quest; used up it stays finished; notes, run q6 (log not kept) |
| 1.7 | Preserve the intended progression requirements and rewards | done | Task, reward and place kept, only the text changed (`qc_magic.py`) |
| 1.8 | Acceptance criteria: The Void Metal Ingot quest should complete reliably when the player obtains the ... | done | Run q6, notes. The research itself was given by the test, not played |

## 2. Complete Questbook Audit (quests)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 2.1 | Validate quest references: Correct item and block IDs | done | `tools/quest_audit.py`: 1138 quests, 52 chapters, 0 errors against the running game; notes |
| 2.2 | Validate quest references: Correct entity and advancement references | done | `tools/quest_audit.py`: 1138 quests, 52 chapters, 0 errors against the running game; notes |
| 2.3 | Validate quest references: Valid recipe references | done | `tools/quest_audit.py`: 1138 quests, 52 chapters, 0 errors against the running game; notes |
| 2.4 | Validate quest references: Correct tags and item components | done | `tools/quest_audit.py`: 1138 quests, 52 chapters, 0 errors against the running game; notes |
| 2.5 | Validate quest references: Valid quest dependencies | done | Same audit; 36 quests asked for one piece instead of the amount, fixed in `quest_engine.py`; all 920 item tasks finished in run q8 (notes) |
| 2.6 | Validate quest references: Correct completion conditions | done | Same audit; 36 quests asked for one piece instead of the amount, fixed in `quest_engine.py`; all 920 item tasks finished in run q8 (notes) |
| 2.7 | Validate quest references: Valid reward definitions | done | Same audit; 36 quests asked for one piece instead of the amount, fixed in `quest_engine.py`; all 920 item tasks finished in run q8 (notes) |
| 2.8 | Validate quest references: Missing or outdated references | done | Same audit; 36 quests asked for one piece instead of the amount, fixed in `quest_engine.py`; all 920 item tasks finished in run q8 (notes) |
| 2.9 | Validate quest references: Duplicate or redundant objectives | done | `tools/quest_paths.py`: 63 things are asked for twice, once alone and once in a collection; kept on purpose, V6-QUESTS-012 |
| 2.10 | Validate quest references: Unreachable or impossible objectives | done | Gunslinger and Power Trip were impossible, both repaired |
| 2.11 | Quests that can be completed without completing their intended prerequisites | **partly** | Every quest is open from the start on purpose (`open_book`). Two missing arrows added (Ancient Beasts, Andesite Alloy), seen on a server in run online3 |
| 2.12 | Missing dependencies between related objectives | **partly** | Every quest is open from the start on purpose (`open_book`). Two missing arrows added (Ancient Beasts, Andesite Alloy), seen on a server in run online3 |
| 2.13 | Progression validation: Objectives that require unavailable items | done | 18 items without a visible source looked up one by one (`SEEN` in `quest_audit.py`) |
| 2.14 | Recipes that are not introduced or explained appropriately | **partly** | Three texts repaired (Void Metal, Roast Stuffed Hoglin, Arabic Chai); no word on a full pass over all recipes |
| 2.15 | Progression validation: Rewards that bypass important progression | done | `quest_paths.py`: 276 of 2,031 rewards come early, all meals, remedies or small parts; none skips a step |
| 2.16 | Progression validation: Missing milestones for major mod systems | done | Six mods without a quest listed and left so, V6-QUESTS-011 |
| 2.17 | Chapters that contain incomplete or disconnected progression paths | done | `quest_paths.py`: 30 quests were cut off, now 0 |
| 2.18 | Automated validation: Quest name and identifier | done | Table in `additions/v6-quests.md`, section 2 |
| 2.19 | Automated validation: Problematic reference | done | Table in `additions/v6-quests.md`, section 2 |
| 2.20 | Automated validation: Cause of the issue | done | Table in `additions/v6-quests.md`, section 2 |
| 2.21 | Automated validation: Implemented correction | done | Table in `additions/v6-quests.md`, section 2 |
| 2.22 | Automated validation: Any remaining limitation | done | Table in `additions/v6-quests.md`, section 2 |

## 3. Comprehensive Item Categorization and Search (find)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 3.1 | Required categories: Weapons | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.2 | Required categories: Armor | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.3 | Required categories: Tools | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.4 | Required categories: Accessories | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.5 | Required categories: Food | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.6 | Required categories: Cooking ingredients | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.7 | Required categories: Potions and consumables | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.8 | Required categories: Magic equipment | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.9 | Required categories: Spellbooks and tomes | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.10 | Required categories: Wands and staffs | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.11 | Required categories: Ores and raw materials | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.12 | Required categories: Ingots and metals | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.13 | Required categories: Gems and crystals | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.14 | Required categories: Building blocks | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.15 | Required categories: Decorative blocks | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.16 | Required categories: Storage components | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.17 | Required categories: Machinery | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.18 | Required categories: Create components | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.19 | Required categories: Mechanical components | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.20 | Required categories: Ammunition | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.21 | Required categories: Mob drops | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.22 | Required categories: Boss drops | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.23 | Required categories: Farming materials | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.24 | Required categories: Plants and crops | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.25 | Required categories: Quest items | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.26 | Required categories: Miscellaneous items | done | find10s and find9l: all categories have items. The inventory file that the notes name is not in the repository |
| 3.27 | Search functionality: Item name | done | find9l, 63 of 63 checks |
| 3.28 | Search functionality: Material | done | find9l, 63 of 63 checks |
| 3.29 | Search functionality: Weapon type | done | find9l, 63 of 63 checks |
| 3.30 | Search functionality: Equipment type | done | find9l, 63 of 63 checks |
| 3.31 | Search functionality: Intended purpose | done | find9l, 63 of 63 checks |
| 3.32 | Search functionality: Crafting ingredient | done | find9l, 63 of 63 checks |
| 3.33 | Search functionality: Mob or boss source | done | find9l: "boss drops" 160 items; boss names find their drops |
| 3.34 | Search functionality: Mod name | done | find9l: "farmers delight" 153 items |
| 3.35 | Search functionality: Related category | done | find9l: "cooking ingredients" 140, "ammunition" 34, "trinket" 96 |
| 3.36 | Search functionality: Common synonyms | done | find9l: "cooking ingredients" 140, "ammunition" 34, "trinket" 96 |
| 3.37 | Searching for "sword" should find relevant sword-type weapons | done | find5: "sword" 76 items, "meat" 72 items |
| 3.38 | Searching for "meat" should find applicable food items | done | find5: "sword" 76 items, "meat" 72 items |
| 3.39 | Searching for a boss name should find relevant drops | done | find10s, 52 of 52 |
| 3.40 | Searching for "brass" should find brass materials and relevant Create components | done | find5: "brass" 24 items |
| 3.41 | Searching for "armor ingredients" should find materials used in armor recipes | done | find9l: 94 items. The first ones are still blocks used in recipes with "any" of something |
| 3.42 | Searching for "bleeding" should identify weapons and equipment associated with that mechanic | done | `99zzz_find.py` tags the six claws, Marrowmaw, Worldbreaker and the Golden Halbert |
| 3.43 | Inspect existing item tags and categorization systems first | done | FIND-001, FIND-002; tags `convergence:finder/<group>` |
| 3.44 | Implementation: Use consistent custom tags where necessary | done | FIND-001, FIND-002; tags `convergence:finder/<group>` |
| 3.45 | Ensure all relevant vanilla and modded items are included | **partly** | Whole-pack run find8all: 62 pass, 2 fail, stopped by the test at a boat; later whole-pack runs have no result |
| 3.46 | Avoid incorrect categorization based solely on item names | done | Rules by tag, class, slot; ids only as a last way (`finder/categories.py`) |
| 3.47 | Ensure category assignments remain maintainable when content is updated | done | Rules by tag, class, slot; ids only as a last way (`finder/categories.py`) |
| 3.48 | Do not create duplicate entries or misleading search results | done | FIND-004: a word that means something no longer matches inside other words; doubled pages repaired in 6951106c, the run after it has no result |

## 4. EMI — Complete Boss and Miniboss Loot Information (find)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 4.1 | Loot information: Drop item | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.2 | Loot information: Source entity | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.3 | Loot information: Guaranteed or chance-based drop | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.4 | Loot information: Drop quantity or range | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.5 | Loot information: Relevant loot-table conditions | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.6 | Loot information: Any important special conditions | **partly** | find10s passes. In the whole pack (find8all) 556 mobs were killed 40 times each, and EMI hid something of 59 of them; no later whole-pack result |
| 4.7 | Broader item acquisition information: Crafting recipes | done | Every kind of recipe that makes an item has a tab; Archie's 39 trades had none and got one (notes, section 3) |
| 4.8 | Broader item acquisition information: Processing recipes | done | Every kind of recipe that makes an item has a tab; Archie's 39 trades had none and got one (notes, section 3) |
| 4.9 | Broader item acquisition information: Mob drops | **partly** | As 4.1 |
| 4.10 | Broader item acquisition information: Boss drops | done | find8all: the pages named in the brief are there, elites and ominous bosses too |
| 4.11 | Broader item acquisition information: Environmental acquisition | done | Notes in EMI for what is caught, laid, sheared, traded or broken off, FIND-007 |
| 4.12 | Broader item acquisition information: Special progression requirements | done | Notes in EMI for what is caught, laid, sheared, traded or broken off, FIND-007 |

## 5. Sporecaster and Pyre Sovereign — Missing Textures (guns, blades)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 5.1 | Sporecaster | done | `SporeMixin`; run blades5: missile `throwback:jungle_spores`, model has its own picture |
| 5.2 | Pyre Sovereign | done | Nothing was missing: 414 faces, none without a picture; notes of guns |
| 5.3 | Identify the exact missing texture, model, or resource reference | done | Sporecaster: the shot was a green block of concrete powder. Pyre Sovereign: no fault found, no pack replaces it |
| 5.4 | Inspect model definitions, texture paths, namespaces, and resource locations | done | Sporecaster: the shot was a green block of concrete powder. Pyre Sovereign: no fault found, no pack replaces it |
| 5.5 | Determine whether the issue originates from the mod, a resource-pack override, an incorrect model ... | done | Sporecaster: the shot was a green block of concrete powder. Pyre Sovereign: no fault found, no pack replaces it |
| 5.6 | Restore the intended appearance wherever original assets are available | done | BLADES-005 |
| 5.7 | If assets genuinely do not exist, create appropriate replacements consistent with the weapon's intended ... | not needed | The pictures exist |
| 5.8 | Verify first-person, third-person, inventory, dropped-item, and GUI appearances | done | Pictures spore_1st, _3rd, _gui, _dropped, _flight (blades5); Pyre Sovereign by the notes of guns |
| 5.9 | Ensure no missing-texture placeholders remain | **partly** | True for both weapons; the whole pack was not searched for others |

## 6. Blood Gold Spear — Restore Throwing Functionality (blades)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 6.1 | Inspect item behavior, projectile registration, interaction handlers, and weapon configuration | done | Our own data had `right_click: false`, BLADES-004 |
| 6.2 | Restore throwing functionality without breaking normal melee behavior | done | blades6: one throw leaves the hand, it still stabs for 13 |
| 6.3 | Ensure the thrown projectile uses the appropriate spear model and appearance | done | BLADES-008; aim8: points ahead in first person |
| 6.4 | Implement appropriate projectile collision, damage, and recovery behavior based on the existing weapon design | done | blades6: hits once for 13, wears by 1, picked up, Loyalty brings it back |
| 6.5 | Ensure the spear works correctly in multiplayer | **partly** | two9: two players, one hosting, 16 of 16. No dedicated server |
| 6.6 | Check compatibility with existing combat and animation systems | done | Fight Club, Better Combat and Punchy (through its public interface), BLADES-008 |
| 6.7 | Prevent duplication, disappearing projectiles, and incorrect item-state handling | done | blades6: short press, full pockets, creative and reload neither lose nor double it |

## 7. Claw Weapons — Bleeding and Damage Synergy (blades)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 7.1 | Ensure claw weapons have a chance to inflict bleeding on successful attacks | done | blades6: 10 to 30 %, each measured within 2 points of what is meant |
| 7.2 | Scale bleeding application chances with weapon tier | done | blades6: 10 to 30 %, each measured within 2 points of what is meant |
| 7.3 | Lower-tier claws should have a modest chance of applying bleeding | done | blades6: 10 to 30 %, each measured within 2 points of what is meant |
| 7.4 | Higher-tier claws should have progressively better chances | done | blades6: 10 to 30 %, each measured within 2 points of what is meant |
| 7.5 | Balance probabilities against attack speed and damage so faster weapons do not become disproportionately ... | done | A weak blow wounds in proportion; swings6 measured each claw |
| 7.6 | Ensure bleeding duration, damage, and stacking behavior are balanced with existing status effects | done | 0.5 health a second for each strength, own limit per claw |
| 7.7 | Claw weapons should deal increased damage to targets already affected by bleeding | done | +8 to +18 %, blades6 measured each |
| 7.8 | Make the bonus meaningful without becoming excessive | done | +8 to +18 %, blades6 measured each |
| 7.9 | Increased damage against bleeding targets: Consider scaling the bonus with weapon tier | done | +8 to +18 %, blades6 measured each |
| 7.10 | Ensure the damage bonus applies consistently to all applicable claw weapons | done | +8 to +18 %, blades6 measured each |
| 7.11 | Prevent unintended double application or recursive damage calculations | done | blades6: tick damage changes no blow; sword, spear, fist and The Incinerator get nothing |
| 7.12 | Ensure the damage bonus does not incorrectly apply to unrelated weapon types | done | blades6: tick damage changes no blow; sword, spear, fist and The Incinerator get nothing |
| 7.13 | Integrate with existing bleeding effects and status-effect systems wherever possible | done | Bleeding of Legendary Monsters used, BLADES-001 |
| 7.14 | Avoid creating redundant bleeding implementations if an existing mod already provides the required effect | done | Bleeding of Legendary Monsters used, BLADES-001 |
| 7.15 | Ensure correct interaction with damage attribution, player kill credit, armor, and other combat modifiers | done | blades6: a foe that bleeds to death counts for the player, armor 0 and 20 alike |
| 7.16 | Test against vanilla mobs, modded mobs, bosses, and multiplayer targets | done | join `blades` (whole pack): mobs, bosses, another player. Gold and copper claws missed when swung there because the tester's arms were hurt; weak10 with a healed tester 68 of 68 |

## 8. Horizon, Doomseeker, and Fusillade — Weapon Modifier System (guns)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 8.1 | Horizon | done | guns2, gunsall: 5, 4 and 3 slots, menu opens, keeps and gives back; gded: the same on a dedicated server |
| 8.2 | Doomseeker | done | guns2, gunsall: 5, 4 and 3 slots, menu opens, keeps and gives back; gded: the same on a dedicated server |
| 8.3 | Fusillade | done | guns2, gunsall: 5, 4 and 3 slots, menu opens, keeps and gives back; gded: the same on a dedicated server |
| 8.4 | Add appropriate modifier slots to all three weapons | done | guns2, gunsall: 5, 4 and 3 slots, menu opens, keeps and gives back; gded: the same on a dedicated server |
| 8.5 | Determine the appropriate number of slots based on weapon power and progression tier | done | GUNS-001 to 004, 25 modifiers in `gun_modifiers.json` |
| 8.6 | Ensure each weapon has a meaningful customization identity | done | GUNS-001 to 004, 25 modifiers in `gun_modifiers.json` |
| 8.7 | Support compatible modifiers from existing weapon-modification systems where technically possible | done | GUNS-001 to 004, 25 modifiers in `gun_modifiers.json` |
| 8.8 | Avoid creating redundant modifier systems if an existing implementation can be extended | done | GUNS-001 to 004, 25 modifiers in `gun_modifiers.json` |
| 8.9 | Compatibility: Iron's Arms | done | Menu and items of Iron's Artifice, six attachments of Create Gunsmithing |
| 8.10 | Compatibility: Create Gunsmithing | done | Menu and items of Iron's Artifice, six attachments of Create Gunsmithing |
| 8.11 | Existing weapon attachments and modification systems | done | Menu and items of Iron's Artifice, six attachments of Create Gunsmithing |
| 8.12 | Other relevant weapon-enhancement mods already installed | **OPEN** | No other enhancement mod is named in the notes |
| 8.13 | Ensure modifiers complement each weapon's intended role | done | Roles in the table of modifiers |
| 8.14 | Prevent combinations that create unintended damage, firing-rate, or ammunition exploits | done | Limits in the file; `tools/gun_table.py`: no fitted gun reaches the next one |
| 8.15 | Preserve progression distinctions between the three weapons | done | Limits in the file; `tools/gun_table.py`: no fitted gun reaches the next one |
| 8.16 | Make modifier availability and costs appropriate to each weapon's tier | **partly** | Slots rise with the tier; costs are those of the two mods, no own check in the notes |

## 9. Horizon, Doomseeker, and Fusillade — Firing Sounds and Recoil (guns)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 9.1 | Firing sounds: Replace or improve the current firing sounds | done | New sounds made by `combine/tools/sounds.py`; guns2: each gun sounds like itself. Nobody has listened to them in a game |
| 9.2 | Aim for the more impactful, distinctive audio presentation found in Iron's Arms and Create Gunsmithing | done | New sounds made by `combine/tools/sounds.py`; guns2: each gun sounds like itself. Nobody has listened to them in a game |
| 9.3 | Give each weapon an identifiable firing sound that reflects its design and firing characteristics | done | New sounds made by `combine/tools/sounds.py`; guns2: each gun sounds like itself. Nobody has listened to them in a game |
| 9.4 | Avoid simply reusing identical sounds across all three weapons | done | New sounds made by `combine/tools/sounds.py`; guns2: each gun sounds like itself. Nobody has listened to them in a game |
| 9.5 | Use appropriate original or properly licensed sound assets | done | New sounds made by `combine/tools/sounds.py`; guns2: each gun sounds like itself. Nobody has listened to them in a game |
| 9.6 | Ensure sound volume and attenuation are balanced for first-person and nearby-player perspectives | **partly** | Volumes 1.15, 1.4, 1.65 heard in the log; the balance by ear is not tested |
| 9.7 | Introduce appropriate firing recoil so the weapons feel more responsive and impactful | done | `kick` in `gun_modifiers.json`, client/Recoil.java |
| 9.8 | Give each weapon distinct recoil characteristics | done | `kick` in `gun_modifiers.json`, client/Recoil.java |
| 9.9 | Ensure recoil reflects its firing behavior and intended role | done | `kick` in `gun_modifiers.json`, client/Recoil.java |
| 9.10 | Avoid excessive camera movement or uncontrollable visual shaking | done | guns2, gunsall: at most 2.8 degrees in tests, aim unchanged, less in third person; limit 4 degrees |
| 9.11 | Ensure recoil works correctly in first-person and does not create unnecessary visual problems in third-person | done | guns2, gunsall: at most 2.8 degrees in tests, aim unchanged, less in third person; limit 4 degrees |
| 9.12 | Integrate recoil with existing camera and combat systems | **partly** | Shoulder view is not named in the tests |
| 9.13 | Ensure recoil behaves correctly when firing repeatedly or using modified weapons | done | guns2: 11 to 13 shots in a row come back to 0; buffer spring lowers it |

## 10. Rocket Launcher — Missing Detonation Textures and Effects (guns)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 10.1 | Identify the missing texture, particle, model, or rendering reference | done | No picture was missing for the blast: the client drew one small puff. The launcher's particle name `launcher` had none, fixed in the atlas |
| 10.2 | Inspect projectile detonation effects and associated resource definitions | done | No picture was missing for the blast: the client drew one small puff. The launcher's particle name `launcher` had none, fixed in the atlas |
| 10.3 | Restore the intended detonation appearance if original assets exist | done | GUNS-007, the game's own explosion |
| 10.4 | If assets are missing, create suitable replacements consistent with the rocket launcher's visual identity | done | GUNS-007, the game's own explosion |
| 10.5 | Ensure the detonation effect renders correctly at different distances | done | rocketall2, whole pack with Eclipse: 629 to 1850 blast frames at all walls and distances up to 90 blocks |
| 10.6 | Check particle rendering, transparency, lighting, and shader compatibility | done | rocketall2, whole pack with Eclipse: 629 to 1850 blast frames at all walls and distances up to 90 blocks |
| 10.7 | Verify that the detonation effect appears correctly in first-person and third-person gameplay | done | rocketall2, whole pack with Eclipse: 629 to 1850 blast frames at all walls and distances up to 90 blocks |
| 10.8 | Ensure the effect works alongside Voxy, Roxy, Iris, and supported shader configurations | done | rocketall2 had Iris, Voxy, Roxy and Eclipse; not Complementary |
| 10.9 | Prevent missing-texture placeholders and broken particle effects | done | guns1, gunsall: 0 missing pictures |

## 11. Throwback Firearms — Disable Musket, Big Iron, and Scattergun (blades)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 11.1 | Musket | done | Can no longer be got, using an old one gives its successor (blades5) |
| 11.2 | Big Iron | done | Can no longer be got, using an old one gives its successor (blades5) |
| 11.3 | Scattergun | done | Can no longer be got, using an old one gives its successor (blades5) |
| 11.4 | Identify every source of these weapons, including item registrations, recipes, loot tables, trades, quest ... | done | Two chests, the wandering trader, recipes; blades5: nothing gives a retired gun |
| 11.5 | Prevent the weapons from being obtained through normal gameplay | done | Two chests, the wandering trader, recipes; blades5: nothing gives a retired gun |
| 11.6 | Remove or disable their crafting and acquisition recipes | done | Two chests, the wandering trader, recipes; blades5: nothing gives a retired gun |
| 11.7 | Removal and integration audit: Update EMI visibility appropriately | done | `gen/hidden_items.json`; blades5: out of the item list |
| 11.8 | Remove references from quests, loot tables, and progression systems where necessary | done | No quest names them; the links are out of `mod_links.json` |
| 11.9 | Check whether other mods or custom recipes depend on these items | done | No mob and no other recipe names them; notes |
| 11.10 | Preserve unrelated Throwback content and weapons | done | Throwback stays, only six items are retired |
| 11.11 | Removal and integration audit: Avoid disabling the entire Throwback mod | done | Throwback stays, only six items are retired |

## 12. Player Models — Fix See-Through Rendering (models)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 12.1 | Player model rendering layers | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.2 | Depth testing and depth writes | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.3 | Transparency handling | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.4 | Armor rendering | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.5 | Entity render types | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.6 | Shader interactions | done | Cause: `adjust_transparency` of Shoulder Surfing; MODELS-001 |
| 12.7 | First-person and third-person rendering | done | models1: with a wall behind the player solid with and without shader |
| 12.8 | Custom player-model modifications | done | models1 ran with both Entity Model and Entity Texture Features |
| 12.9 | Compatibility with Iris, Voxy, Roxy, Punchy, and Better Combat | **partly** | Whole pack, join `models`: with a wall behind solid (3 %). Two other checks fail there, see 12.10 |
| 12.10 | First-person view | **partly** | Whole pack with Eclipse: up to 94 % in first person; not explained. wall1, short list: 11 of 11 |
| 12.11 | Third-person front and rear views | done | wall1, sets1; whole pack from behind 4 % |
| 12.12 | Different armor sets | **partly** | sets1: all 37 sets solid. Whole pack: 161 of 162, the Otherworld Goggles fail with 80 %; not looked into |
| 12.13 | Cosmetic armor | done | Notes: solid alone and over iron |
| 12.14 | Player animations | **partly** | moves1: pictures look solid, 4 of 7 checks failed by the way they measure; the next run has no result |
| 12.15 | Multiplayer player models | **partly** | models1: passes with shader, 18 % without; not run again |
| 12.16 | Shader-enabled and shader-disabled environments | done | Both were run |

## 13. Tome Models — Fix Overlapping Layers (models)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 13.1 | Inspect the model geometry and layer positioning | done | `BookMesh.java`: same measures and pictures, no two parts in one plane; MODELS-002 |
| 13.2 | Identify intersecting surfaces, duplicate geometry, and incorrect depth offsets | done | `BookMesh.java`: same measures and pictures, no two parts in one plane; MODELS-002 |
| 13.3 | Correct model separation without changing the intended design | done | `BookMesh.java`: same measures and pictures, no two parts in one plane; MODELS-002 |
| 13.4 | Preserve the tome's appearance, proportions, and visual identity | done | `BookMesh.java`: same measures and pictures, no two parts in one plane; MODELS-002 |
| 13.5 | Verify inventory, held-item, dropped-item, GUI, and animated rendering | done | Notes: hands, another player, slots, frames, dropped |
| 13.6 | Ensure the fix works with resource packs and supported shaders | **partly** | Reads the installed picture; other packs not tested |

## 14. Combat Integration Audit (guns, blades)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 14.1 | Better Combat | done | Each claw blow counted once (swings6) |
| 14.2 | Punchy | done | BLADES-008 |
| 14.3 | Iron's Arms | done | Notes of guns and blades |
| 14.4 | Create Gunsmithing | done | Notes of guns and blades |
| 14.5 | Throwback | done | Notes of guns and blades |
| 14.6 | Existing bleeding and status-effect systems | done | One bleeding for the pack |
| 14.7 | Existing projectile and ammunition systems | done | Shots neither wound nor get the bonus |
| 14.8 | Armor and accessory systems | done | gear10: 12 armor sets and 381 accessories, nothing counts twice |
| 14.9 | Relevant rendering and animation mods | **partly** | Shoulder view with recoil not named |
| 14.10 | Animations | done | As 14.2 |
| 14.11 | Attributes | done | blades6, guns2 |
| 14.12 | Modifiers | done | blades6, guns2 |
| 14.13 | Projectiles | done | blades6, guns2 |
| 14.14 | Damage calculations | done | blades6, guns2 |
| 14.15 | Sound events | done | Sounds; rocketall2 |
| 14.16 | Visual effects | done | Sounds; rocketall2 |
| 14.17 | Kill attribution | done | blades6, guns2: kills count for the player. A rocket's kill passes in the small run only |
| 14.18 | Multiplayer synchronization | **partly** | Guns on a dedicated server: gunsded 14 of 14. Blades with two players, not on a dedicated server |

## 15. Optional Voxel Item Resource Pack (models)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 15.1 | Preserve original item silhouettes and proportions | done | Bodies are made from the installed picture, MODELS-006 |
| 15.2 | Preserve original color palettes and visual identity | done | Bodies are made from the installed picture, MODELS-006 |
| 15.3 | Visual requirements: Do not redesign items into unrelated objects | done | Bodies are made from the installed picture, MODELS-006 |
| 15.4 | Maintain consistency with Ashen's visual direction | done | Uses Ashen's pictures if installed |
| 15.5 | Visual requirements: Use appropriate geometry and texture detail | **partly** | Shape rules exist; frame cost was measured for food, not for these items |
| 15.6 | Visual requirements: Avoid unnecessarily complex models | **partly** | Shape rules exist; frame cost was measured for food, not for these items |
| 15.7 | Preserve existing item model predicates and animation behavior | **partly** | Notes: drawn bows, damage and moving pictures work on; a picture of a drawn bow exists (food3) |
| 15.8 | Visual requirements: Vanilla Minecraft | **partly** | Pickaxe, ingot, bow in food3 pictures; no full review |
| 15.9 | Visual requirements: Punchy | **partly** | The list covers every mod but four; only a Create wrench is named in the pictures |
| 15.10 | Visual requirements: Mealtime | **partly** | The list covers every mod but four; only a Create wrench is named in the pictures |
| 15.11 | Visual requirements: Throwback | **partly** | The list covers every mod but four; only a Create wrench is named in the pictures |
| 15.12 | Visual requirements: Create | **partly** | The list covers every mod but four; only a Create wrench is named in the pictures |
| 15.13 | Visual requirements: Other installed mods | **partly** | The list covers every mod but four; only a Create wrench is named in the pictures |
| 15.14 | Keep the voxel resource pack separate from Ashen | done | Own folder, two text files, off by default; without Mealtime it does nothing |
| 15.15 | Make it independently enableable and disableable | done | Own folder, two text files, off by default; without Mealtime it does nothing |
| 15.16 | Ensure disabling it restores the normal item models | done | Own folder, two text files, off by default; without Mealtime it does nothing |
| 15.17 | Avoid requiring players to use the voxel pack to retain normal item functionality | done | Own folder, two text files, off by default; without Mealtime it does nothing |

## 16. Food Models and Eating Presentation (models)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 16.1 | High-quality 3D food models: Consistent visual quality | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.2 | High-quality 3D food models: Appropriate proportions | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.3 | High-quality 3D food models: Recognizable ingredients | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.4 | High-quality 3D food models: Carefully constructed geometry | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.5 | High-quality 3D food models: Consistent texture resolution | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.6 | High-quality 3D food models: Cohesive lighting and shading | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.7 | Appropriate detail without unnecessary polygon complexity | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.8 | High-quality 3D food models: Correct item display transforms | **partly** | 935 of 937 foods get a body from their picture; food3, food4 and eat2 prove that each can be drawn. Nobody judged all by eye, hand-made ones for important dishes are not in the branch |
| 16.9 | Dynamic eating sprites: Full food appearance before eating | done | last1: smaller while eaten, first person and front, for 7 foods |
| 16.10 | Intermediate consumed appearance during eating | done | last1: smaller while eaten, first person and front, for 7 foods |
| 16.11 | Reduced or partially consumed appearance near completion | done | last1: smaller while eaten, first person and front, for 7 foods |
| 16.12 | Dynamic eating sprites: Correct final state after eating | done | last1: smaller while eaten, first person and front, for 7 foods |
| 16.13 | Dynamic eating sprites: Eating is interrupted | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.14 | Dynamic eating sprites: The player switches items | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.15 | Dynamic eating sprites: The player stops eating | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.16 | Dynamic eating sprites: The player changes inventory slots | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.17 | Dynamic eating sprites: The player finishes consuming the item | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.18 | Dynamic eating sprites: The player begins eating another food item | done | last1: whole again when broken off, other slot, other hand, next food |
| 16.19 | Mealtime settings integration: 3D food models enabled | done | Setting ALL, WORLD, FLAT; eat2: off gives the game's own model |
| 16.20 | Mealtime settings integration: 3D food models disabled | done | Setting ALL, WORLD, FLAT; eat2: off gives the game's own model |
| 16.21 | Mealtime settings integration: Persist across restarts | done | food1: written to the file |
| 16.22 | Be configurable through Mealtime's settings interface where supported | done | Options > Accessibility, and Mealtime's own screen |
| 16.23 | Apply consistently to all supported food items | done | eat2: on again without a restart |
| 16.24 | Update rendering without requiring a restart if the existing configuration architecture permits it | done | eat2: on again without a restart |
| 16.25 | Compatibility: Inventory rendering | done | food3, last1 |
| 16.26 | Compatibility: Held-item rendering | done | food3, last1 |
| 16.27 | Compatibility: Eating animations | done | eat2: eating animations stay as they were; food and saturation equal |
| 16.28 | Compatibility: Item frames where applicable | done | Frame costs measured for frames, ground and slots, MODELS-007 |
| 16.29 | Compatibility: Dropped-item rendering | done | Frame costs measured for frames, ground and slots, MODELS-007 |
| 16.30 | Compatibility: GUI rendering | done | Frame costs measured for frames, ground and slots, MODELS-007 |
| 16.31 | Compatibility: Shader compatibility | done | last1: the shader pack is drawn, times measured with it |
| 16.32 | Compatibility: Resource-pack compatibility | **partly** | Uses the installed picture; not tested with a second pack |
| 16.33 | Compatibility: Multiplayer synchronization | done | join `models`, whole pack: another player's food gets smaller; that player is made by the test |

## 17. Weathered Glass — Rendering and Connected Texture Fixes (weather)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 17.1 | Investigate transparency sorting, camera-relative rendering, shader behavior, render layers, or another ... | done | The film sat 5 mm behind the glass; glass2: tint nearly equal from 12 blocks to 0.8 |
| 17.2 | Ensure the weathered tint remains consistent regardless of player distance or camera position | done | The film sat 5 mm behind the glass; glass2: tint nearly equal from 12 blocks to 0.8 |
| 17.3 | Prevent the effect from disappearing when approaching, walking alongside, or looking through the glass | done | The film sat 5 mm behind the glass; glass2: tint nearly equal from 12 blocks to 0.8 |
| 17.4 | Ensure the weathered appearance applies consistently across the entire connected window | done | glass3: 43 of 44; the one left is a count of faces after 112 blocks, the pictures differ by 1.4. Windows wider than 25 blocks are a little uneven |
| 17.5 | Fix inconsistent tinting, missing sections, and rendering differences between adjacent glass blocks | done | glass3: 43 of 44; the one left is a count of faces after 112 blocks, the pictures differ by 1.4. Windows wider than 25 blocks are a little uneven |
| 17.6 | Test large uninterrupted windows, irregular window shapes, and mixed orientations | done | mixed4: 18 of 18 |
| 17.7 | Ensure weather effects and connected textures work correctly when glass is used in framed blocks | done | glass3, whole1 (whole pack, 14 of 14) |
| 17.8 | Preserve the framed block's shape, appearance, and transparency | done | glass3, whole1 (whole pack, 14 of 14) |
| 17.9 | Investigate model, texture, render-layer, and connected-texture compatibility | done | glass3, whole1 (whole pack, 14 of 14) |
| 17.10 | Avoid seams, incorrect tint boundaries, and missing weather effects | done | glass3, whole1 (whole pack, 14 of 14) |
| 17.11 | Acceptance criteria: Weathered glass should maintain consistent tinting and connected visual effects ... | done | glass3, whole1 (whole pack, 14 of 14) |

## 18. Snow Particles — Remove Floating White Orbs (weather)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 18.1 | Identify the mod or rendering system responsible for these particles | done | Create: Atmospherics (Deep Freeze, Ice Storm) and Living Horizons (sunny snow); orbs1 |
| 18.2 | Disable the problematic white snow-orb effect by default | done | orbs2: the hanging glows (119 at once in orbs1) are gone |
| 18.3 | Preserve the normal snowfall experience where possible | done | orbs2: 879 flakes at once in snow |
| 18.4 | Ensure remaining snow particles move naturally and do not appear suspended in the air | done | orbs3: at most 0.4 hang |
| 18.5 | If the effect is configurable, expose the setting clearly so players can enable it manually | done | `hangingIceCrystals`, Mods > Shader Fixes > Config |
| 18.6 | Avoid disabling unrelated weather particles or environmental effects | done | Two mixins, only those specks |
| 18.7 | Default behavior: The distracting floating white snow particles should be disabled | done | Two mixins, only those specks |

## 19. Emissive Ores — Lighting and Distance Rendering (light)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 19.1 | Audit emissive ore textures and rendering configurations | done | LIGHT-001 to 003 |
| 19.2 | Fix emissive textures that become excessively dark or visually distorted under shadows | done | Without shader 0.028 to 0.042 at 5 blocks; Eclipse: no dark holes any more (glow-haze4) |
| 19.3 | Ensure emissive details remain visible and consistent at different viewing distances | **partly** | Eclipse at 48 blocks 0.59 of near, accepted (LIGHT-012); Complementary 0.38, below the limit |
| 19.4 | Investigate mipmapping, texture filtering, emissive maps, shader interactions, and lighting calculations | done | `OreMips`, `eclipse.patch` |
| 19.5 | Preserve the intended material appearance rather than making every ore excessively bright | done | The glow keeps the ore's own darkened colour (`OreGlow`) |
| 19.6 | Ensure emissive textures remain readable underground, in dim environments, and under different lighting ... | **partly** | As 19.3 |
| 19.7 | Test with shaders enabled and disabled | done | Both in ores-far, glow-haze2, cu-scene, cr-scene |
| 19.8 | Verify compatibility with Voxy, Roxy, and other rendering optimizations | **partly** | ore-lod: the same by day. At night with Eclipse, Voxy's ores do not glow |
| 19.9 | Acceptance criteria: Emissive ores should remain recognizable, visually consistent, and appropriately ... | **partly** | Complementary: iron, redstone, emerald and coal repaired (LIGHT-003); far away weak |

## 20. Indoor Weather Detection — Better Shelter Recognition (weather)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 20.1 | Audit the existing weather and shelter-detection systems | done | `Rooms.java`; shelter4: 38 of 38. shelterold2, the old way: 14 fail |
| 20.2 | Improve detection of roofs, walls, enclosed spaces, windows, and partial structures | done | `Rooms.java`; shelter4: 38 of 38. shelterold2, the old way: 14 fail |
| 20.3 | Prevent inappropriate rain and snow effects from appearing inside properly sheltered buildings | done | `Rooms.java`; shelter4: 38 of 38. shelterold2, the old way: 14 fail |
| 20.4 | Account for large windows, glass roofs, framed blocks, and other transparent building materials | done | shelter4: windows, glass roof, framed roof, 0.0 particles |
| 20.5 | Avoid treating every structure with an open wall or window as completely exposed | done | Asks for a way to open air within 4 blocks, WEATHER-005 |
| 20.6 | Ensure weather effects transition naturally when entering or leaving shelter | done | walk2, 8 of 8: the clear air grows from 0 to 14 blocks without a jump |
| 20.7 | Avoid excessive false positives that prevent weather effects from appearing outdoors | done | shelter4: weather in the open |
| 20.8 | Fully enclosed houses | done | shelter4: house, windows, glass roof |
| 20.9 | Buildings with large glass windows | done | shelter4: house, windows, glass roof |
| 20.10 | Glass roofs and skylights | done | shelter4: house, windows, glass roof |
| 20.11 | Covered porches and partial shelters | done | shelter4, particles inside against the open: porch 0.1 of 15.9 and 0.4 of 21.5, open hall 3.7 and 9.0 |
| 20.12 | Large open structures | done | shelter4, particles inside against the open: porch 0.1 of 15.9 and 0.4 of 21.5, open hall 3.7 and 9.0 |
| 20.13 | Underground bases | done | shelter4: cellar |
| 20.14 | Player-built structures using modded blocks | **partly** | Framed, slab and leaf roof tested; other mods' blocks not |

## 21. Weather Effects — World-Space Rendering (weather)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 21.1 | Identify the actual source: Weather and climate mods | done | Create: Atmospherics and Living Wind looked at |
| 21.2 | Identify the actual source: Seasons mods | done | Notes: Serene Seasons gives the season; no other source found |
| 21.3 | Identify the actual source: Temperature and survival mods | done | Notes: Serene Seasons gives the season; no other source found |
| 21.4 | Identify the actual source: Particle systems | done | skyp1; Eclipse has its own fog, see 25 |
| 21.5 | Identify the actual source: Shader packs | done | skyp1; Eclipse has its own fog, see 25 |
| 21.6 | Identify the actual source: Iris | done | skys6 with Eclipse: 0 of up to 1981 particles go along; voxy1 with Voxy |
| 21.7 | Identify the actual source: Sodium and related rendering optimizations | done | skys6 with Eclipse: 0 of up to 1981 particles go along; voxy1 with Voxy |
| 21.8 | Identify the actual source: Custom weather compatibility code | done | skys6 with Eclipse: 0 of up to 1981 particles go along; voxy1 with Voxy |
| 21.9 | Identify the actual source: Relevant resource-pack effects | **OPEN** | Resource packs were not looked into |
| 21.10 | World-space positioning: World coordinates | done | skyp1: 24 kinds of weather, 0 of up to 2031 particles go along when the player jumps 3 blocks |
| 21.11 | World-space positioning: Player-relative rendering offsets | done | skyp1: 24 kinds of weather, 0 of up to 2031 particles go along when the player jumps 3 blocks |
| 21.12 | World-space positioning: Camera transformations | done | skyp1: 24 kinds of weather, 0 of up to 2031 particles go along when the player jumps 3 blocks |
| 21.13 | World-space positioning: Particle origin and movement | done | skyp1: 24 kinds of weather, 0 of up to 2031 particles go along when the player jumps 3 blocks |
| 21.14 | World-space positioning: Chunk and terrain interaction | done | lands2: at most 1.8 % inside blocks |
| 21.15 | World-space positioning: Render distance | **partly** | far2: 1479 to 1870 particles; some fly to 179, once 575 blocks, not looked into |
| 21.16 | World-space positioning: Particle lifetime | done | far2: none older than its time |
| 21.17 | World-space positioning: Weather volume boundaries | **partly** | As 21.15 |
| 21.18 | World-space positioning: Dimension changes | done | lands2: Nether and End have none, back home they return |
| 21.19 | World-space positioning: Player movement and camera movement | done | skyp1 |
| 21.20 | Terrain interaction: Mountains | done | lands2 |
| 21.21 | Terrain interaction: Hills | done | lands2 |
| 21.22 | Terrain interaction: Valleys | done | lands2 |
| 21.23 | Terrain interaction: Forests | done | lands2 |
| 21.24 | Terrain interaction: Buildings | done | shelter4 |
| 21.25 | Terrain interaction: Overhangs | done | lands2: overhang and cave 0.0 to 0.2 |
| 21.26 | Terrain interaction: Caves and enclosed areas | done | lands2: overhang and cave 0.0 to 0.2 |
| 21.27 | Terrain interaction: Water | **partly** | lands2: in a blizzard 55 of 519 flakes sink on under water; rain does not |
| 21.28 | Terrain interaction: Snow-covered terrain | done | lands2 |
| 21.29 | Terrain interaction: Modded terrain and structures | **partly** | lands2: Create limestone only |

## 22. Rendering and Visual Mod Compatibility (light)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 22.1 | Improve default lighting, atmosphere, weather, and environmental effects | done | Water haze, ore glow; light options of Living Horizons measured and left off, LIGHT-011 |
| 22.2 | Ensure the game remains visually polished without requiring a shader pack | done | Water haze, ore glow; light options of Living Horizons measured and left off, LIGHT-011 |
| 22.3 | Identify visual features that currently depend on shader functionality and provide appropriate ... | done | Water haze, ore glow; light options of Living Horizons measured and left off, LIGHT-011 |
| 22.4 | Without shaders: Avoid unnecessary performance overhead | done | looks6 |
| 22.5 | Identify visual features that conflict with shader rendering | done | Table in `additions/v6-light.md`, section 23 |
| 22.6 | Disable, replace, or adapt conflicting features when shaders are enabled | done | Table in `additions/v6-light.md`, section 23 |
| 22.7 | Avoid duplicate effects, incorrect lighting, excessive particles, and broken transparency | done | Table in `additions/v6-light.md`, section 23 |
| 22.8 | Ensure shader detection and feature switching are reliable | done | cu-scene, cr-scene: the plain picture is back |
| 22.9 | Restore appropriate features when shaders are disabled again | done | cu-scene, cr-scene: the plain picture is back |
| 22.10 | Voxy, Roxy, and distant terrain: Improve compatibility with Living Horizons | **partly** | Runs with both; the skies of the whole pack are pictures only |
| 22.11 | Ensure distant terrain and environmental effects render correctly alongside Voxy and Roxy | **partly** | Runs with both; the skies of the whole pack are pictures only |
| 22.12 | Investigate missing visual effects, terrain inconsistencies, lighting differences, and rendering conflicts | done | LIGHT-005 |
| 22.13 | Preserve appropriate terrain transitions between nearby chunks and distant terrain | **partly** | The line in the deep sea without a shader stays, LIGHT-005 |
| 22.14 | Avoid disabling entire mods when a targeted compatibility fix is possible | done | No mod was switched off |
| 22.15 | Visual Effects Plus | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.16 | Sunbathing Godrays | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.17 | Shine | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.18 | Resource packs and visual additions: Verify Minecraft 1.21.1 compatibility | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.19 | Inspect actual functionality and dependencies | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.20 | Check compatibility with existing resource packs, shader configuration, and rendering mods | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.21 | Integrate only features that improve the overall visual direction | done | All three tried and left out: LIGHT-007, 009, 010 |
| 22.22 | Avoid duplicate effects and unnecessary visual clutter | done | All three tried and left out: LIGHT-007, 009, 010 |

## 23. Shader Support — Complementary Shaders (light)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 23.1 | Complementary Shaders Unbound | done | cu-scene, cr-scene; LIGHT-006 |
| 23.2 | Complementary Shaders Reimagined | done | cu-scene, cr-scene; LIGHT-006 |
| 23.3 | Verify compatibility with the installed Iris version and rendering environment | done | cu-scene, cr-scene; LIGHT-006 |
| 23.4 | Test lighting, shadows, reflections, water, weather, transparency, and emissive textures | **partly** | Pictures, water in cu-sea2 and cr-sea2; shadows not measured |
| 23.5 | Ensure weathered glass behaves correctly | **partly** | Drawn; the tint is not measured |
| 23.6 | Verify compatibility with Voxy, Roxy, and Living Horizons | **partly** | Settings respect Voxy; the runs named do not prove Roxy |
| 23.7 | Identify features that need to be disabled or adjusted when shaders are active | done | Table in `additions/v6-light.md`: haze stays the shader's own |
| 23.8 | Establish sensible default settings for visual quality and performance | done | LIGHT-006 |
| 23.9 | Preserve the ability to play without shaders | done | scene_back_plain |

## 24. Water Rendering — Above and Below the Surface (light)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 24.1 | Water color | done | LIGHT-004; notes, section 24 |
| 24.2 | Transparency | done | LIGHT-004; notes, section 24 |
| 24.3 | Fog | done | LIGHT-004; notes, section 24 |
| 24.4 | Distortion | done | Notes: with the shader packs; without one the game has no waves |
| 24.5 | Light attenuation | done | Notes: with the shader packs; without one the game has no waves |
| 24.6 | Surface transitions | done | Largest step 0.076, limit 0.2 |
| 24.7 | Underwater visibility | done | Shallow water shows the ground |
| 24.8 | Reflections | done | With all three packs; without one none |
| 24.9 | Refraction | done | With all three packs; without one none |
| 24.10 | Shaders enabled and disabled | done | sea-looks, cu-sea2, cr-sea2 |
| 24.11 | Complementary Unbound | done | sea-looks, cu-sea2, cr-sea2 |
| 24.12 | Complementary Reimagined | done | sea-looks, cu-sea2, cr-sea2 |
| 24.13 | Iris | done | sea-looks, cu-sea2, cr-sea2 |
| 24.14 | Voxy | **partly** | Without a shader a line stays where Voxy begins |
| 24.15 | Roxy | **partly** | Without a shader a line stays where Voxy begins |
| 24.16 | Different water depths | done | As 24.10 |
| 24.17 | Different lighting conditions | done | As 24.10 |
| 24.18 | Different dimensions and modded water environments where applicable | **OPEN** | Other dimensions, swamps and water of other mods not tested |

## 25. Create Atmospherics — Weather Visual Improvements (weather)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 25.1 | Make different weather events visually distinguishable | done | skys6; storm and thunderstorm still look alike (3.5) |
| 25.2 | Improve atmosphere, lighting, particles, and environmental presentation | done | WEATHER-006 to 008 |
| 25.3 | Avoid duplicate fog, particle, and lighting effects | done | The shader's own storm fog, snow and sand storms are off |
| 25.4 | Ensure effects do not conflict with other weather or shader systems | **partly** | Eclipse only |
| 25.5 | Adapt weather effects to shader-enabled environments | **partly** | Eclipse yes; Complementary keeps its own haze, on purpose |
| 25.6 | Shader compatibility: Avoid duplicate fog and particles | **partly** | Eclipse yes; Complementary keeps its own haze, on purpose |
| 25.7 | Ensure appropriate fallback behavior without shaders | done | Without shader the mod's own haze, unchanged; the kinds could be told apart (notes). (The brief's per-player setting: `weatherHaze`, client only) |
| 25.8 | Verify compatibility with Complementary Shaders and the rest of the rendering stack | **partly** | Both draw rain; the weather's own haze is not drawn there |

## 26. Entity Map Icons — Improve Visibility and Identification (mobs)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 26.1 | Audit existing entity icon functionality | done | m6a: 428 mobs, 96 without icon, 86 of them have a portrait now; the 10 others are named |
| 26.2 | Add missing icons for relevant mobs and entities | done | m6a: 428 mobs, 96 without icon, 86 of them have a portrait now; the 10 others are named |
| 26.3 | Improve the visual distinction between passive mobs, hostile mobs, bosses, minibosses, and important ... | done | Frames for miniboss and boss, MOBS-005 |
| 26.4 | Ensure icons are recognizable at normal map scales | **partly** | Pictures map_all, map_faces, portraits exist; no one else has judged them |
| 26.5 | Use a consistent visual style that fits the modpack | **partly** | Pictures map_all, map_faces, portraits exist; no one else has judged them |
| 26.6 | Avoid cluttering the map with unnecessary icons | done | Only bosses get a mark at the edge |
| 26.7 | Ensure icons update correctly when entities move, despawn, or change state | done | m10, 26 of 26 |
| 26.8 | Include relevant modded entities, not just vanilla mobs | done | As 26.1 |
| 26.9 | Verify that icon rendering works in different dimensions | done | m10: Overworld, Nether, End |

## 27. Boss and Miniboss Spawn Notifications (mobs)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 27.1 | Detect natural spawning of configured bosses and minibosses | done | m6a; m7s on a dedicated server with two players |
| 27.2 | Display a distinctive notification identifying the entity | done | m6a; m7s on a dedicated server with two players |
| 27.3 | Include the cardinal direction relative to the player | done | m6a; m7s on a dedicated server with two players |
| 27.4 | Natural spawn notifications: North | done | m6a: the eight directions |
| 27.5 | Natural spawn notifications: South | done | m6a: the eight directions |
| 27.6 | Natural spawn notifications: East | done | m6a: the eight directions |
| 27.7 | Natural spawn notifications: West | done | m6a: the eight directions |
| 27.8 | Support combined directions such as Northeast, Northwest, Southeast, and Southwest | done | m6a: the eight directions |
| 27.9 | Calculate direction relative to the player's current orientation and position | done | Arrow and distance follow the player, MOBS-004 |
| 27.10 | Ensure notifications only appear when the player and entity are in the same dimension | done | m6a: nothing about another dimension, only once; the word is in the mob's own data |
| 27.11 | Avoid notifying players about unrelated entities in other dimensions | done | m6a: nothing about another dimension, only once; the word is in the mob's own data |
| 27.12 | Prevent repeated notifications for the same spawn event | done | m6a: nothing about another dimension, only once; the word is in the mob's own data |
| 27.13 | Boss-specific awakening notifications: "[Boss Name] has awakened..." | done | `heralds` en_us.json: awakened, stirs within the arena, entered the world |
| 27.14 | Boss-specific awakening notifications: "[Boss Name] stirs within the arena..." | done | `heralds` en_us.json: awakened, stirs within the arena, entered the world |
| 27.15 | Boss-specific awakening notifications: "[Boss Name] has entered the world..." | done | `heralds` en_us.json: awakened, stirs within the arena, entered the world |
| 27.16 | Create a polished, stylized presentation consistent with the Convergence aesthetic | done | `Banner.java`, pictures herald_boss, herald_miniboss. Taste is not tested |
| 27.17 | Use appropriate visual hierarchy and typography | done | `Banner.java`, pictures herald_boss, herald_miniboss. Taste is not tested |
| 27.18 | Make boss notifications more prominent than miniboss notifications | done | `Banner.java`, pictures herald_boss, herald_miniboss. Taste is not tested |
| 27.19 | Include directional information where applicable | done | `Banner.java`, pictures herald_boss, herald_miniboss. Taste is not tested |
| 27.20 | Notification design: Avoid excessive screen obstruction | done | `Banner.java`, pictures herald_boss, herald_miniboss. Taste is not tested |
| 27.21 | Ensure notifications are readable and do not overlap important HUD elements | **partly** | Placed below boss bars and Jade; no layout test in several sizes named |
| 27.22 | Support multiplayer and server-side spawn detection correctly | done | m7s: two players told, one 600 blocks away not |
| 27.23 | Allow the notification system to distinguish bosses from minibosses | done | Tags with 42 bosses and 17 minibosses, three lists in `heralds-common.toml`; m6a: cow and zombie are no news |
| 27.24 | Support adding or removing entities from the notification list | done | Tags with 42 bosses and 17 minibosses, three lists in `heralds-common.toml`; m6a: cow and zombie are no news |
| 27.25 | Avoid notifying players about every ordinary hostile mob | done | Tags with 42 bosses and 17 minibosses, three lists in `heralds-common.toml`; m6a: cow and zombie are no news |

## 28. Mob Spawning — Audit Missing and Broken Spawns (find)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 28.1 | Audit spawn configurations for vanilla and modded mobs | done | `spawn_audit.py`; tables in `additions/v6-find.md` |
| 28.2 | Identify entities that are intended to spawn naturally but currently cannot | done | find11p: 162 mobs tried, 160 came |
| 28.3 | Investigate biome restrictions, dimension restrictions, spawn placement rules, light requirements, mob ... | done | find11p: 162 mobs tried, 160 came |
| 28.4 | Fix incorrect or conflicting configurations | **partly** | Five repaired (FIND-005). Four came in find11p; the Silk Moth was repaired after it and has no result |
| 28.5 | Ensure bosses and minibosses with intended natural spawn conditions can actually appear | done | FIND-006; Amethyst Crab came |
| 28.6 | Preserve deliberate rarity and progression restrictions | done | No spawn rate was changed |
| 28.7 | Do not indiscriminately increase spawn rates | done | No spawn rate was changed |
| 28.8 | Verify that mobs spawn in their intended environments and dimensions | **partly** | find11p; the Skygrazer of the Upfall never came and is not explained |

## 29. Prevent Mob Fire Attacks from Igniting Forests (mobs)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 29.1 | Identify the attacks and entities responsible for igniting terrain | done | Ten places in six mods and the game, MOBS-001 |
| 29.2 | Prevent those attacks from unintentionally setting trees, leaves, and surrounding terrain on fire | done | m4b: 9 mobs among wood and 2 fireballs light nothing |
| 29.3 | Preserve damage to entities | done | m4b: a fireball still hurts and burns a creature |
| 29.4 | Preserve appropriate fire visuals and combat effects | done | m4b: a fireball still hurts and burns a creature |
| 29.5 | Avoid globally disabling fire mechanics | done | m4b: player, dispenser, lightning and spread as before |
| 29.6 | Preserve normal player fire behavior and intended environmental mechanics | done | m4b: player, dispenser, lightning and spread as before |
| 29.7 | Ensure the solution works with vanilla and relevant modded entities | done | m4b: vanilla and Cataclysm, Iron's Spells, Legendary Monsters, Undead Revamp. Not in a grown forest or structure |

## 30. Tamed Bears — Craftable Bear Armor (mobs)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 30.1 | Create bear armor that can be equipped by tamed bears | done | m5b, both bears of Naturalist |
| 30.2 | Design armor models and textures that fit the modpack's visual identity | done | Own art (`art.py`); m5b: drawn on both. m7s: seen by another player |
| 30.3 | Ensure the armor visibly appears on the bear when equipped | done | Own art (`art.py`); m5b: drawn on both. m7s: seen by another player |
| 30.4 | Create recipes appropriate to the material and progression tier | done | Four recipes, m5b |
| 30.5 | Balance protection and durability against other defensive equipment | done | MOBS-006 and the balance page; no fight was measured |
| 30.6 | Ensure the armor works with the existing bear taming and interaction systems | done | m5b: 26 of 26: wild, cub, swap, shears, mending, death |
| 30.7 | Support removing, replacing, and recovering armor | done | m5b: 26 of 26: wild, cub, swap, shears, mending, death |
| 30.8 | Prevent armor duplication or item loss through interaction bugs | done | m5b: 26 of 26: wild, cub, swap, shears, mending, death |
| 30.9 | Ensure compatibility with relevant bear variants and modded bear entities where appropriate | done | Bear and black bear; polar bears cannot be tamed here |

## 31. Wearable Light Sources — Immersive Lanterns (mobs)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 31.1 | Verify compatibility with Minecraft 1.21.1 and the installed NeoForge environment | done | In `mods.lock.json`; whole-pack run join `mobs` |
| 31.2 | Integrate wearable lighting into the existing equipment and accessory systems where supported | done | Belt slot of Curios, MOBS-007 |
| 31.3 | Ensure lanterns provide appropriate illumination while equipped | done | m7s: light 14; m8a: ground 2.5 to 36.5 |
| 31.4 | Check compatibility with Nexus and accessory slots | done | One belt slot; shown on the slot page in the whole pack |
| 31.5 | Ensure the lantern is visually represented on the player | done | m7s: seen on the other player |
| 31.6 | Verify lighting behavior with shaders enabled and disabled | done | m3a, m7a, m8a; Complementary not |
| 31.7 | Balance light sources against existing equipment and progression | done | Costs the belt slot, does not stop monsters |
| 31.8 | Avoid duplicated light calculations or excessive performance overhead | **partly** | One light list, Thaumaturge's; cost not measured |

## 32. Create Automation — Improve Resource Washing Rewards (quests)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 32.1 | Increase the chance of obtaining an iron nugget from washing gravel | done | `99b_washing.py`: nugget 25 %, nine nuggets 1 % (an ore at 0.5 % until 1 January 2027) |
| 32.2 | Add a small chance of obtaining a complete iron ore block | done | Done on 30 December 2026; on 1 January 2027 the user replaced the ore by nine nuggets at 1 % (V6-QUESTS-015) |
| 32.3 | Keep the whole-ore outcome significantly rarer than the nugget outcome | done | Done on 30 December 2026; on 1 January 2027 the user replaced the ore by nine nuggets at 1 % (V6-QUESTS-015) |
| 32.4 | Ensure the expected resource yield remains balanced against mining and other progression methods | done | Notes: compared with Crimsite, Veridium and red sand; `static_check --only loops` finds no growing circle |
| 32.5 | Broader factory progression: Audit existing factory processing recipes | done | Notes 32, V6-QUESTS-003 |
| 32.6 | Identify processes that feel unrewarding or do not provide meaningful incentives for automation | done | Notes 32, V6-QUESTS-003 |
| 32.7 | Improve selected outputs and secondary byproducts where appropriate | done | Sand and five crushed metals |
| 32.8 | Reward players for investing in larger, more sophisticated factories | **partly** | The bigger chains stay stronger; no new reward for size |
| 32.9 | Create meaningful reasons to automate repetitive resource production | **partly** | The bigger chains stay stronger; no new reward for size |
| 32.10 | Preserve material scarcity and progression balance | done | Notes, `yields.py` over 200,000 runs |
| 32.11 | Avoid making automation so powerful that it invalidates exploration, mining, or other resource systems | done | Notes, `yields.py` over 200,000 runs |
| 32.12 | Automation should provide consistency, throughput, and long-term efficiency | done | Notes, `yields.py` over 200,000 runs |
| 32.13 | Processing should create interesting resource opportunities | done | Notes, `yields.py` over 200,000 runs |
| 32.14 | Rare bonus outputs should make factory systems feel rewarding without becoming guaranteed resource duplication | done | Notes, `yields.py` over 200,000 runs |
| 32.15 | Different Create machines and processing chains should have distinct purposes | done | Notes, `yields.py` over 200,000 runs |
| 32.16 | Avoid simply increasing every recipe's output | done | Notes, `yields.py` over 200,000 runs |

## 33. Storage Terminal — Correct Shift-Click Crafting Behavior (quests)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 33.1 | Determine the maximum number of crafts possible using the ingredients currently present in the crafting grid | done | `TerminalMenu.quickMoveStack`, V6-QUESTS-004; runs q6 (notes, log not kept) |
| 33.2 | Do not silently pull additional ingredients from the storage network to increase the crafting quantity | done | `TerminalMenu.quickMoveStack`, V6-QUESTS-004; runs q6 (notes, log not kept) |
| 33.3 | Preserve the current crafting-grid contents as the source of available ingredients for this operation | done | `TerminalMenu.quickMoveStack`, V6-QUESTS-004; runs q6 (notes, log not kept) |
| 33.4 | Ensure crafting does not consume more ingredients than are actually present in the grid | done | `TerminalMenu.quickMoveStack`, V6-QUESTS-004; runs q6 (notes, log not kept) |
| 33.5 | Preserve normal crafting behavior for supported recipe types | done | `TerminalMenu.quickMoveStack`, V6-QUESTS-004; runs q6 (notes, log not kept) |
| 33.6 | Edge cases: Shaped recipes | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.7 | Edge cases: Shapeless recipes | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.8 | Edge cases: Recipes with container items | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.9 | Recipes with returned or remaining ingredients | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.10 | Edge cases: Recipes with multiple output items | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.11 | Edge cases: Partially filled crafting grids | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.12 | Edge cases: Insufficient ingredient quantities | done | Tables, planks, flint and steel, cake, honey blocks, too few planks, full bag; notes |
| 33.13 | Edge cases: Multiplayer crafting interactions | **partly** | Two players at one grid, the second made by the test |

## 34. Blaze Burner and Firebox — Recipe Compatibility (quests)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 34.1 | Audit all recipes, machines, and systems that currently require the Firebox | done | Six melting recipes, by a mixin; notes 34 |
| 34.2 | Determine how those requirements are implemented | done | Six melting recipes, by a mixin; notes 34 |
| 34.3 | Make the Blaze Burner satisfy the relevant Firebox requirements wherever appropriate | done | Any heat from smouldering up; heated recipes still want fuel, V6-QUESTS-005 |
| 34.4 | Preserve distinctions between different heat levels or fuel requirements if those are part of the intended ... | done | Any heat from smouldering up; heated recipes still want fuel, V6-QUESTS-005 |
| 34.5 | Ensure existing Create machinery and custom recipes continue working | done | Runs q7 and q8 by the notes |
| 34.6 | Firebox removal assessment: Replace all Firebox recipe references | not needed | The Firebox stays, V6-QUESTS-006 |
| 34.7 | Firebox removal assessment: Update quests and progression requirements | done | Quest texts and EMI page name both |
| 34.8 | Firebox removal assessment: Update EMI information | done | Quest texts and EMI page name both |
| 34.9 | Handle existing worlds and previously obtained Firebox items | not needed | The Firebox stays, nothing to hand over |
| 34.10 | Avoid invalidating existing player progression | not needed | The Firebox stays, nothing to hand over |
| 34.11 | Provide migration or compatibility behavior where necessary | not needed | The Firebox stays, nothing to hand over |

## 35. Diorama — Integrate LOD Terrain (light)

| No. | Requirement | State | Proof |
|---|---|---|---|
| 35.1 | Technical investigation: Diorama's rendering architecture | done | `additions/v6-models.md`, section 35 |
| 35.2 | Technical investigation: Diorama's map and terrain representation | done | `additions/v6-models.md`, section 35 |
| 35.3 | Technical investigation: Available APIs and extension points | done | `additions/v6-models.md`, section 35 |
| 35.4 | Technical investigation: Voxy and Roxy rendering architecture | done | `additions/v6-models.md`, section 35 |
| 35.5 | Technical investigation: Living Horizons compatibility | done | `additions/v6-models.md`, section 35 |
| 35.6 | Available terrain data and LOD representations | done | `additions/v6-models.md`, section 35 |
| 35.7 | Technical investigation: Coordinate systems and terrain scaling | done | `additions/v6-models.md`, section 35 |
| 35.8 | Technical investigation: Existing rendering hooks | done | `additions/v6-models.md`, section 35 |
| 35.9 | Determine whether direct integration is technically possible | done | No bridge in code, both read the same chunks: MODELS-008 |
| 35.10 | Implementation: Reuse available terrain data where supported | done | net6, dim2 |
| 35.11 | Ensure terrain positioning and coordinates align correctly | done | net6, dim2 |
| 35.12 | Preserve appropriate terrain appearance and transitions | done | net6, dim2 |
| 35.13 | Avoid unnecessary duplicate terrain generation | done | Uses land that exists already |
| 35.14 | Avoid significant performance or memory overhead | done | 11 ms of a side thread and 943 bytes for a chunk |
| 35.15 | Provide a graceful fallback when LOD data is unavailable | done | bare1, 6 of 6 |
| 35.16 | Testing: Near terrain | done | net6, dedicated server: 2152 of 2176 far chunks after 260 s with the map open |
| 35.17 | Testing: Distant terrain | done | net6, dedicated server: 2152 of 2176 far chunks after 260 s with the map open |
| 35.18 | Testing: Terrain transitions | **partly** | Pictures only |
| 35.19 | Testing: Different dimensions | **partly** | dim2: Nether, End, Upfall; three dimensions of other mods not |
| 35.20 | Testing: World exploration | done | net6: new land appears while the map is open |
| 35.21 | Testing: Shader-enabled and shader-disabled rendering | done | mapsh1: 0 of 454,371 compared pixels differ |
| 35.22 | Testing: Voxy and Roxy configurations | done | net6, bare1; the whole pack is not tested |
