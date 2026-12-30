# Equipment: audit and balance table

Owner: Equipment Designer. This is the balance table of the pack (`DESIGN.md` 12). Section 8 says what is built. Nothing was tested in the game.

| File | Content |
|---|---|
| [equipment/gear.tsv](equipment/gear.tsv) | 620 weapons, tools and armor pieces: age, damage, speed, durability, armor, effect, routes, source |
| [equipment/guns.tsv](equipment/guns.tsv), [spells.tsv](equipment/spells.tsv), [curios.tsv](equipment/curios.tsv) | 18 guns, 85 damage spells, 91 worn trinkets |
| [equipment/loadouts.tsv](equipment/loadouts.tsv) → [balance.tsv](equipment/balance.tsv) | **the balance table**: input and result |
| [equipment/cataclysm-limits.tsv](equipment/cataclysm-limits.tsv) → [boss-times.tsv](equipment/boss-times.tsv) | boss limits today, Combat's, mine; time per weapon |
| [equipment/changes.tsv](equipment/changes.tsv) | 55 changes with id, old and new value, place |

`python tools/equipment_balance.py` recomputes both result tables after an edit of the input tables. `python tools/equipment_check.py <build-data>` compares a finished build with `changes.tsv`.

"Damage" is what one full swing does, with the 1 of the bare hand. "Age" is the planned age from `tools/ages.py`. In brackets behind a weapon: damage @ swings per second.

## 1. The result in short
1. **Enchanting is the real armor.** Full Protection IV and Sharpness V can be mass produced from Age II. In Age II a player then survives 31 to 83 common hits; the goal is 7 to 9.
2. **Halve Protection** (0.5 instead of 1 point per level). It is one data file. Full Protection IV then takes 32% instead of 64%.
3. **The common "hits to die" goals cannot be met by equipment alone.** Netherite without any enchantment already survives 17 hits of 5 damage. I propose other goals in section 3.
4. **Combat's boss limits go the right way but are too soft.** Weapons of 25 a hit do not exist, except with critical hits or potions. Section 5 has corrected values.
5. **Age III handed out Age V armor.** Advanced Netherite needed only netherite plus gold, emerald or diamond. Fixed: gold and emerald are Age IV now, diamond is Age V.
6. **Five weapons break their age**: Iesnium Butcher Knife, Flaming Ruby Sword, Primitive Machete, Nailgun and Gatling.
7. **No new item is needed.** Every age already has gear with a function of its own (section 7).

## 2. The balance table

Kill and die are numbers of hits. Every hit lands, without critical hits, potions, food or shields. "Boss" is seconds of steady hits.

### Today, usual gear with the enchantments that are common in that age
| Age | Weapon | Per second | Armor (points / toughness) | Protection | Kill common | Kill elite | Boss | Die common | Die elite | Die boss |
|---|---|---|---|---|---|---|---|---|---|---|
| 0 | Iron Sword, Sharpness I | 11 | iron 15/0 | I | 3-4 | - | - | 10-27 | - | - |
| I | Constantan Sword, II | 13 | constantan 16/2 | II | 2-5 | 27 | - | 13-24 | 6 | - |
| II | Steel Sword, V | 16 | wolfram 20/12 | IV | 2-5 | 9-19 | 27-38 | 31-83 | 26-31 | 12 |
| III | Netherite Sword, V | 18 | netherite 20/12 | IV | 2-5 | 8-10 | 28 | 31-46 | 20-26 | 13 |
| IV | Spellbreaker, V | 23 | netherite 20/12 | IV | 3-5 | 7-12 | 22-44 | 31-83 | 20 | 20-26 |
| V | Levitite Sword, V | 21 | levitite 24/16 | IV | 3-6 | 10-12 | 22-42 | 23-56 | 28 | 25-46 |
| VI | The Incinerator, V | 24 | ignitium 32/16 | IV | 2-4 | 12 | 31-64 | 56-93 | 20 | 11-31 |
| VII | The Tesseract, V | 24 | Convergence 41/20 | IV | 2-4 | 11 | 30-61 | 56-93 | 20 | 11-31 |

The game counts at most 30 armor, so Convergence Armor looks like ignitium here. Its full set also lets only a fifth of the damage through and caps each hit at 4% of health, so the real numbers are far higher. **It needs nothing.**

The strongest gear of each age is in `balance.tsv` as `strongest_now`. In Age III it survives 71 to 100 common hits and deals 27 damage a second, more than the usual weapon of Age VI.

### With the proposal (sections 4 and 5)
| Age | Per second | Protection | Kill common | Kill elite | Boss | Die common | Die elite | Die boss |
|---|---|---|---|---|---|---|---|---|
| 0 | 11 | I, halved | 3-4 | - | - | 9-25 | - | - |
| I | 13 | II | 2-5 | 27 | - | 11-19 | 5 | - |
| II | 14 | III | 2-6 | 10-21 | 31-42 | 15-39 | 12-15 | 5 |
| III | 16 | III | 2-5 | 8-10 | 31 | 15-22 | 9-12 | 6 |
| IV | 23 | IV | 3-5 | 8-12 | 23-47 | 16-44 | 11 | 11-14 |
| V | 21 | IV | 3-6 | 10-12 | 22-42 | 12-29 | 15 | 13-25 |
| VI | 24 | IV | 2-4 | 12 | 34-55 | 29-49 | 11 | 6-16 |
| VII | 24 | IV | 2-4 | 11 | 33-54 | 29-49 | 11 | 6-16 |

In Ages II and III this assumes that most players wear Protection III. The boss columns of Ages II to V have one to three bosses; those bosses are not Cataclysm's and keep today's values.

### What the table leaves out: broken limbs
Legendary Survival Overhaul also gives every hit to a limb, counted after armor and Protection. At 20 health the head, arms and feet break at 8 damage, chest and legs at 12. Read in the code (EQUIPMENT-032); from the sixth build on, two things change how many hits a player survives:

- **Lost hearts:** each broken limb takes one heart off the maximum until it is healed; two hearts always stay. Who starts a fight with one broken limb survives about 10% fewer hits than the "die" columns say, with three about 30%. A limb that breaks during the fight costs at most 2 health, and nothing when the player was already at or below the new maximum. A night in a bed heals all limbs.
- **Head shots:** a projectile that hits a head without a helmet does double damage. Bullets, the laser of Cataclysm and the fire focus of Thaumaturge count as projectiles too. The table assumes a full set of armor, so it does not change.

Up to the fifth build a chest with a fifth or less of its health left also **doubled** nearly all damage, so a player survived half as many hits from then on. LEAD-065 takes that effect away.

## 3. Compared with Combat's goals
| Goal of `COMBAT.md` 5 | Finding | Proposal |
|---|---|---|
| Kill common in 4 to 8 | Now 2 to 6. Close enough | Keep. Do not raise mob health |
| Kill elite in 20 to 30 | Now 7 to 19, because the planned elites have 80 to 180 health | Health of about 200 in Ages II and III and 300 in IV to VI, or accept 10 to 15 hits. Elites have moves that cost time, so I would accept it |
| Die to common in 7 to 10 | Would need common mobs of 11 to 17 damage a hit | **New goal: 12 to 20.** Mobs of 7 (II, III), 8 (IV) and 10 (V, VI) reach 15 |
| Die to an elite in 4 to 5 | Would need 19 damage in Age II | **New goal: 6 to 8.** Elite hits: 13 in Ages II and III, 14 in IV, 21 in V and VI. Planned today: 7 to 14 |
| Bosses of Ages II to V: 40 to 90 s | Now 22 to 44 s | Raise health by about half where a config allows it. The Combat Designer decides |
| Gauntlet 45 to 75 s, Age VII 30 to 45 s | Met with section 5: 43 to 68 s with a levitite sword, 30 to 40 s with constant critical hits | Take section 5 |

These are base numbers of a mob. A held weapon adds to them and was not counted.

## 4. Protection IV and Sharpness V

| When | How | What |
|---|---|---|
| Age 0 | enchanting table, librarians | Protection IV by luck; Sharpness V only from librarians or the anvil |
| **Age II** | Create Enchantment Industry: Printer copies any enchanted book for liquid experience; Blaze Forger joins books and gear without the rising anvil price | **one book becomes any number: full sets are common** |
| Age II | lightning on an Experience Block, then a press: Super Enchanting Template | one level above the limit: Protection V, Sharpness VI |
| Age II | `ignoreEnchantmentCompatibility = true` | all four kinds of Protection on one piece |

Four pieces with Protection V reach the game's cap of 80%. Hits a player in netherite survives with full Protection IV:

| Value per level | 5 damage | 8 | 14 | 25 |
|---|---|---|---|---|
| 1.0 (today) | 46 | 26 | 13 | 5.6 |
| 0.75 | 32 | 18 | 8.8 | 3.8 |
| **0.5** | **25** | **14** | **6.7** | **2.9** |
| none | 17 | 9.5 | 4.6 | 2.0 |

**Proposal**
1. Override `minecraft:enchantment/protection`: 0.5 for the first level and 0.5 for each further one. Fire, Blast and Projectile Protection stay at 2 per level. They become a real choice: strong against one thing.
2. Set `ignoreEnchantmentCompatibility` to `false`. Without this, step 1 is useless, because players would stack the four kinds.
3. Move the Super Enchanting Template to Age VI: deploy a Witherite Ingot (first gauntlet boss) onto the Super Experience Block.

**Leave the Printer alone.** Copying books by machine is the Create way of enchanting, and step 1 takes away the harm. Leave Sharpness alone too: +3 is a third of a steel sword but only a fifth of a gauntlet weapon.

Side effect: gear that players already wear becomes weaker at once.

## 5. Cataclysm limits against real weapons

**How the limit works** (`IABoss_monster.hurt` and `tick`): the boss has a bucket as large as the hit limit. Each hit fills it, and it empties by the limit per second. A hit that does not fit is cut. The limit counts damage **before** the boss's armor, and **all players share one bucket**: two friends are as slow as one player.

**What a hit really does in Age VI**
| Weapon | A hit | Per second |
|---|---|---|
| Levitite Sword, Sharpness V | 13 | 21 |
| Soul Render, Sharpness V | 18 | 19 |
| The Incinerator, Sharpness V | 17 | 24 |
| The Tesseract, Sharpness V | 19 | 24 |
| The Incinerator, every hit critical | about 24 | 34 |
| Gatling, piercing rounds | 12 | 48 |
| Nailgun, steel nails | 8 | 80 in bursts, 37 with reloading |
| Railgun, steel rod | 24 | about 12 |
| Firebolt, level 10 | 10.5 | 10 |
| Fireball, level 5, doubled spell power | 50 | 2, one cast in 25 s |

- Combat's range of 15 to 35 a second is right at the lower end. Melee without critical hits ends at 24.
- Only the hit limit touches single heavy hits: Fireball loses half or more. Fast guns meet only the limit per second.
- Spells are weak against bosses, not strong. Mana and cooldown hold them back, so they need no limit of their own.

**Proposed values**, as multiplier of health, hit limit and limit per second. Seconds with levitite / incinerator / constant critical hits:

| Boss | Today | Combat | **Equipment** | Seconds, Combat | Seconds, Equipment |
|---|---|---|---|---|---|
| Harbinger | 390, 22, 14 | 390, 22, 16 | **×1.8 (702), 24, 24** | 32 / 31 / 31 | 43 / 34 / 33 |
| Leviathan | 400, 20, 15 | 440, 22, 18 | **×2.0 (800), 24, 24** | 29 / 27 / 28 | 44 / 36 / 36 |
| Ignis | 450, 20, 14 | 495, 24, 20 | **×1.8 (810), 24, 24** | 28 / 27 / 27 | 45 / 36 / 36 |
| Maledictus | 420, 20, 13 | 504, 24, 20 | **×2.0 (840), 26, 26** | 29 / 27 / 28 | 47 / 38 / 34 |
| Scylla | 390, 21, 13 | 546, 26, 22 | **×2.0 (780), 28, 26** | 33 / 29 / 29 | 48 / 38 / 33 |
| Ender Guardian | 333, 22, 13 | 533, 28, 24 | **×1.4 (466), 32, 26** | 56 / 41 / 40 | 48 / 36 / 30 |
| Ancient Remnant | 450, 21, 14 | 675, 28, 26 | **×1.8 (810), 30, 28** | 46 / 38 / 33 | 56 / 45 / 36 |
| Netherite Monstrosity | 600, 25, 20 | 840, 32, 30 | **×1.6 (960), 32, 30** | 59 / 48 / 35 | 68 / 55 / 40 |

Why higher: with 16 to 20 a second the limit is still below the levitite sword, so for the first four bosses gear counts little again, and they fall in about 30 seconds. My values put the limit just above the usual weapon and give the time back through health. Weaker weapons take 61 to 93 seconds, so entering Age VI with a steel sword is hard but possible.

**If the fights feel long, lower only `health_multiplier`.** The limits can stay. My tool gives slightly other times than `COMBAT.md` 2.4 (it follows the bucket tick by swing), but the picture is the same. Try one boss first; I suggest the Harbinger.

## 6. Gear that does not fit

### Too strong for its age
| Item | Age | Now | Compare | Proposal |
|---|---|---|---|---|
| Iesnium Butcher Knife | IV | 15 @ 2.2, 30 a second | more than any boss weapon | damage 8 |
| Advanced Netherite, 4 sets and swords | III | up to 26/16, sword 11 | levitite (V) 24/16, sword 10 | gold set needs mithril, emerald set iesnium (IV), diamond set nimbusite (V) |
| Flaming Ruby Sword | III | 10 @ 2.0 | netherite 8 @ 1.6 | 8.5 @ 1.8 |
| Primitive Machete | III | 12 @ 1.6, crafting table | levitite sword 10 | damage 9 |
| Nailgun | II | 80 a second in bursts | steel sword 11 | nails 5 and 3, one tick slower: 33 in bursts, 19 sustained |
| Gatling | III | 48 a second | netherite sword 13 | rounds 8 and 6: 32 a second |
| Six Shooter, Blunderbuss | II | 27 and 28 a second with reloading | steel sword 11 | damage 6 and 16: about 21 |
| Bostrox helmet | II | 6 armor | netherite helmet 3 | 3 |
| Bone Reptile chestplate | II | 11 armor | ignitium 11 | `armor_multiplier` 0.73: 8 |
| Nine school robe sets | 0 | 20 armor from wool and essence | iron 15 | 15; mana and spell power stay |
| Hell Knife | 0 | 8 @ 2.0, chests only | iron sword 6 | leave. It is a rare find |
| Diamond gear | 0 | sword 7, armor 20/8 | iron | leave. Vanilla and expected |

Guns stay a bit above swords on purpose: they cost ammunition and cannot be enchanted. Each bullet also ignores the short pause in which a mob cannot be hurt again.

### Dead: weaker than something earlier
| Item | Age | Now | Proposal |
|---|---|---|---|
| The Immolator, The Annihilator, Meat Shredder, Tidal Claws | VI | 8.5, 8.5, 8.5, 8 | 12, 11, 12, 11 (config) |
| Enderitium Sword, Axe | V | 7.5, 9.5 | 10, 12 |
| Fiery Jaw, Golden Halbert | II | 6 @ 1.0 | 9 |
| Bostrox Sword | I | 4 @ 1.2 | 6.5 @ 1.6 |
| Bone Dagger | I | 4 @ 1.0 | speed 2.4 |
| Bronze gear | II | sword 6, armor 15/2 | mix bronze without heat, so it opens in Age I |
| Thallasium gear | V | sword 5.5, armor 12 | leave. It is a step on the way through the End, not a goal |
| Create Weaponry: katana, glaive, mace | I to III | 3 to 10 a second | done, COMBAT-071: 7.7 to 10.4 a second in iron, normal reach, a move each |

`gear.tsv` marks more Age VI weapons as weak by numbers (Brontes, Void Forge, Ceraunus, Astrape). They stay as they are, because the storm, rune, wave or bolt is the weapon.

### Duplicates
- **Steel armor and tools** exist from Create Alloyed and from Immersive Engineering, with nearly equal numbers. Keep Alloyed, which has the set bonus, and remove nine IE recipes. This follows the "one of each metal" rule.
- **Age V armor** has five sets between 20 and 24 points. They differ by function (section 7), so all stay.
- **No source at all:** 49 entries in `gear.tsv`, plus Khopesh, Coral Spear, Coral Bardiche, Electrum Machete, Electrum Shield and the IE Revolver. Nothing to do; hide them in EMI if they show.

## 7. A reason to change gear in every age
All of this exists already. The quest book should say it.

| Age | Gear | Function |
|---|---|---|
| 0 | iron, diamond; first robes | mana or armor: not both |
| I | bronze, constantan | bronze: water and bell toll; constantan: gains from heat |
| II | **wolfram, steel, brass**; fossil sets | wolfram stands still under blows but runs slower; steel cuts heavy hits and breaks shields; brass runs. Fossils walk on lava, breathe the sea, teleport or stay silent, for half the armor |
| III | **electrum, Protection Pixel suits**, netherite; first strong guns | lightning; suits with modules; netherite gear survives lava when dropped |
| IV | **thaumium and void metal, Ars and Iron's robes**, trinkets | mana and spell power; void steals life at night; rings take away one danger each |
| V | **aeternium, levitite**, terminite | terminite dodges arrows and reaches a block further, with the numbers of netherite; it is the step to aeternium. Aeternium holds its wearer above the void and repairs itself; levitite is the plain best armor |
| VI | **boss weapons**, ignitium and cursium | every weapon has an ability; none of the config weapons wears out |
| VII | Convergence Armor | all of it at once |

**Durability and repair:** steel 1000, netherite 2031, levitite 3000 uses. With the Blaze Forger, repair costs only experience from Age II on. That fits a pack about machines, so I propose no change.

## 8. Ranked changes
Exact ids and values are in [changes.tsv](equipment/changes.tsv).

| Rank | Change | Place | State |
|---|---|---|---|
| 1 | Protection 0.5 per level | `89b_protection.py` | built |
| 2 | no stacking of Protection kinds | `create_enchantment_industry-server.toml` | built |
| 3 | Super Enchanting Template in Age VI | `85_new_mods.py` | built |
| 4 | eight boss limits | `cataclysm-common.toml` | built |
| 5 | Iesnium Butcher Knife | `alloygear` | built |
| 6 | Advanced Netherite needs metals of Ages IV and V, in the mixer **and** the arc furnace | `85b_metals.py` | built |
| 7 | Flaming Ruby Sword, Primitive Machete | `alloygear` | built |
| 8 | Nailgun, Gatling, Six Shooter, Blunderbuss | `89c_gun_balance.py`, `irons_artifice-server.toml` | built |
| 9 | Bostrox helmet, Bone Reptile armor | `alloygear`, `cataclysm-common.toml` | built |
| 10 | school robes 20 → 15 armor | `alloygear` | built |
| 11 | four weak gauntlet weapons | `cataclysm-common.toml` | built |
| 12 | six dead weapons | `alloygear` | built |
| 13 | duplicate steel gear | `98_dedupe.py` | built |
| 14 | bronze without heat | `85c_alloy_gear.py` | built |
| 15 | terminite as strong as netherite: sword 8, armor 20/12 (proposed) | `alloygear_balance.json` | built |

Ranks 1 and 2 belong in one build. The `alloygear` rows are one list, `alloygear/res/alloygear_balance.json`, read by `ItemBalance.java`; tooltips show the new numbers. `brassterminal/Balance.java` does the same for the linkplate suit and could move there.

`PROGRESSION.md` changes 20 to 22, 29 and 31 to 34 fit this plan and stay.

**Noted, not closed:** Iron's original recipes make the school robes in Age 0. That is the user's choice, so rank 10 changes the armor value and not the recipe.

## 9. Answers to Combat's four points
1. **Usual gear per age:** section 2 and `loadouts.tsv`.
2. **Full Protection IV and Sharpness V:** common from Age II.
3. **15 to 35 a second in Age VI:** really 16 to 24 with steady hits, about 34 with constant critical hits.
4. **Guns and spells per hit:** guns 6 to 30, spells 5 to 50, and only slow spells and heavy hits meet the hit limit.

## 10. Decided by the lead
All proposals are approved (LEAD-035 to 040): Protection counts half, the new goals for hits to die, longer gauntlet fights with the Harbinger tried first, and bronze in Age I.

## 11. Not checked
- Anything in the game. All numbers come from class files, data files and configs.
- Effects of many trinkets (marked in `curios.tsv`), fire rate of the Laser Gatling, and what elite and boss abilities do besides the plain hit.
- Spells: power from gear is an estimate. The table assumes at most double.
- Slot order of Upfall and flaming ruby armor was inferred; the set totals do not depend on it.
- Whether our gun files win in the game. By the code they do: the mod reads `data/*/weapons` in normal pack order, and our pack loads after it.
- Whether other mods change damage at run time, apart from our own `alloygear` and `brassterminal`.
