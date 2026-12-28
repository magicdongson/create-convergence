# Quest book: audit and plan

Owner: Quest Designer. Written 2026-12-27 against `DESIGN.md` version 2. Steps 1 to 12 of the plan are built (section 9); sections 1 to 8 describe the book as it was before.

**How this was checked.** I ran the real generator on a scratch copy, once as the book is today and once with the plan below. Recipes were read from the live data that the generator loads, loot tables from the mod files. Nothing was seen in game. What I did not check is marked "not checked".

## 1. The result in short
1. The book has **1,091 quests in 49 chapters**. The seven ages hold 139 of them, First Steps another 17.
2. The order is wrong in five places that matter: the Blaze Burner sits in Age II, electrum waits for mithril, the Wither hides in the Ars chapter, the Dead King, the Hierophant and the Chimera wait for bosses of Age VI, and the Upfall is shown as the last thing of all.
3. The plan keeps **1,086 of 1,091 quests with id, task and reward**. Five true duplicates go. 18 quests are new. 16 move to another page. Total then: 1,104.
4. A trial build of this plan passes the generator's own check: no missing link, no circle, no changed id. Page layouts still need work (section 9).
5. **Changes 8 to 10 need one companion change,** or most of Occultism falls behind the End. See decision 1 in section 10.

## 2. Audit: every chapter
"Side" counts quests marked optional. "Leans on" counts dependencies on other chapters, the six largest. "Then" is the number of quests in the plan.

| Chapter | Quests | Side | Age | Purpose | Leans on (lines) | Then |
|---|---|---|---|---|---|---|
| `welcome` | 13 | 1 | all | how the pack and the book work | - | 13 |
| `goals` | 19 | 19 | all | 19 wishes, a map of links | - | 19 |
| `first` | 17 | 1 | 0 | survive, iron, first alloy | - | 17 |
| `andesite` | 20 | 3 | I | rotation, press, fans, zinc | - | 25 |
| `brass` | 24 | 4 | II, closes I today | heat, Nether, brass, precision | andesite 5 | 20 |
| `electric` | 18 | 6 | III | rolling, motors, electrum, coil | brass 6, arcane 2, extras 1 | 25 |
| `arcane` | 14 | 3 | IV, opens in I | Iron's Spells stations and materials | brass 4, thaum 1 | 16 |
| `sky` | 17 | 5 | V | vehicles, gyro, levitite | brass 7, andesite 2, arcane 1, fossils 1 | 25 |
| `gauntlet` | 21 | 2 | VI, two fights of IV | eight eyes and bosses | fossils 7, arcane 5, brass 3, convergence 2, electric 1, nether 1 | 19 |
| `convergence` | 25 | 0 | VI end, VII | trophies, cake, creative blocks, armor | gauntlet 11, electric 4, brass 2, sky 1, arcane 1, fossils 1 | 25 |
| `ars` | 38 | 18 | II to V | Ars Nouveau | brass 6, gauntlet 1, thaum 1, andesite 1, arcane 1 | 36 |
| `thaum` | 43 | 16 | I to IV | Thaumaturge and its Create add-on | brass 8, andesite 2, gauntlet 1, ars 1, storage 1, extras 1 | 43 |
| `spells` | 29 | 11 | I to VI | scrolls, focuses, school orbs | arcane 3, gauntlet 1 | 27 |
| `wizardry` | 12 | 4 | IV | mana as a fluid | brass 4, arcane 3 | 12 |
| `artifice` | 14 | 5 | II to IV | clockwork guns | brass 3, electric 1, immersive 1 | 14 |
| `lso` | 27 | 11 | 0 to II | heat, thirst, wounds | brass 2, welcome 1, first 1 | 27 |
| `packs` | 11 | 6 | 0 to II | backpacks | andesite 1 | 10 |
| `fossils` | 20 | 9 | 0 to V | dinosaurs, fossil armor | brass 2, welcome 1, andesite 1 | 20 |
| `beasts` | 30 | 11 | 0 to III | Ice Age beasts | - | 30 |
| `spoils` | 19 | 9 | VI | what boss drops make | gauntlet 9, convergence 6 | 19 |
| `under` | 13 | 7 | I to III | caves, wolfram | brass 2, andesite 1 | 12 |
| `wilds` | 15 | 9 | 0 | plants, horses | welcome 1, immersive 1 | 15 |
| `kitchen` | 33 | 13 | 0 to VI | cooking basics | gauntlet 3, brass 2, andesite 2, welcome 1, convergence 1 | 33 |
| `undead` | 29 | 10 | 0 to III | Undead Revamped | brass 3, welcome 1, artifice 1, andesite 1 | 30 |
| `storage` | 11 | 6 | II to III | Brass Terminal | brass 4 | 10 |
| `extras` | 32 | 17 | I to V | Create add-ons | brass 6, andesite 2, immersive 1 | 32 |
| `home` | 14 | 10 | 0 to II | building | andesite 2, thaum 1 | 14 |
| `skills` | 6 | 3 | 0 | combat moves | welcome 1 | 6 |
| `nether` | 22 | 6 | II to III | BetterNether | andesite 1, kitchen 1 | 22 |
| `theend` | 28 | 3 | V | dragon, BetterEnd | nether 1, electric 1, kitchen 1 | 27 |
| `upfall` | 25 | 2 | V (shown as last) | the sky dimension | theend 2, sky 1 | 22 |
| `xpworks` | 10 | 0 | III to IV | enchanting by machine | brass 7, arcane 2, extras 1 | 10 |
| `mcook` | 23 | 3 | III to IV | magic food | arcane 4, ars 3, kitchen 1 | 23 |
| `animals` | 15 | 3 | 0 | Naturalist | welcome 1, kitchen 1 | 15 |
| `immersive` | 40 | 10 | I to IV | Immersive Engineering | electric 6, andesite 5, brass 4, storage 1, artifice 1, arcane 1 | 40 |
| `occult` | 28 | 4 | II to IV | spirits, storage, miners | collect 2, welcome 1, immersive 1, storage 1, brass 1, andesite 1 | 28 |
| `pixel` | 20 | 2 | III | steam armor | brass 17, immersive 3, extras 2 | 20 |
| `guns` | 22 | 7 | II to III | Create gunsmithing | brass 13, artifice 6, extras 4, immersive 3 | 22 |
| `castforge` | 23 | 5 | I to VI | cast tools, netherite tiers | brass 3, andesite 1, nether 1, gauntlet 1, convergence 1, ars 1 | 23 |
| `metals` | 19 | 8 | I to III | lead, silver, bronze | collect 2, electric 1 | 19 |
| `legends` | 31 | 8 | II to V | lairs of Legendary Monsters | brass 3, immersive 1, artifice 1, nether 1, theend 1 | 31 |
| `kaleido` | 36 | 10 | 0 to V | Chinese kitchen | nether 1 | 36 |
| `gearx` | 10 | 2 | 0 to II | graves, waystones | ars 1, arcane 1, thaum 1 | 10 |
| `nexus` | 12 | 5 | all | inventory screen and Curios | brass 1, packs 1, lso 1 | 12 |
| `handy` | 18 | 5 | 0 to II | small recipe changes | brass 3, andesite 2 | 18 |
| `collect` | 12 | 0 | all | shelves to fill | immersive 1, electric 1, theend 1, arcane 1 | 12 |
| `brew` | 72 | 41 | 0 to IV | drinks and farm food | welcome 1 | 72 |
| `web` | 41 | 41 | all | one page per mod, a map of links | - | 41 |
| `flow` | 0 | 0 | all | flowchart of links only | - | 0 |
| `tiers` (new) | - | - | all | the world tier and the next deed | - | 7 |
| **Total** | **1091** | **384** | | | | **1104** |

`goals`, `web` and `flow` are maps: they show quests of other chapters as links (89, 218 and 435 links).

**Two facts that shape everything**
- **Nothing is locked.** The user asked for quests that can be done in any order. A hidden chapter completes itself, and every quest needs only one completed dependency. Lines are advice. This stays.
- **An id depends only on the quest's key** (`quest_engine.py`, `hid`). A quest can move to another chapter and keep its id. All 1,091 ids of the committed book match the generator.

## 3. Audit: what is wrong

### 3.1 Order against the ages
| Quest | Today | Should be |
|---|---|---|
| `b.basin` to `b.burner` (6 quests) | Age II, and the burner waits for wolfram | Age I. The burner closes it |
| `a.wolfram` | Age I, "Gate to the Brass Age" | Age II, after brass |
| `e.electrum` | waits for `m.mithril` | gold and silver (change 23) |
| `m.core` | Age IV | Age III, the coil needs it |
| netherite | no quest gives the first ingot or the pickaxe | Age III, two new quests |
| `boss.deadking` | after Scylla | Age IV |
| `th.hierophant` | after Scylla, and the text says so | Age IV |
| `ar.chimera` | after the Harbinger | Age IV |
| `ar.wither` | Ars chapter, after the Mage's Spell Book | Age V, for the Skyward Key |
| `uf.key` | does not lean on the Wither, though it takes a Nether Star | after `ar.wither` |
| `uf.*` | stage 7 of the flowchart, reward stage 6 | Age V, before the gauntlet |
| `g.intro` | after the Mechanical Crafter | after the Upfall |
| `x.coral` | open from the start of its chapter | after the Leviathan |
| `be.dragon` | after the Electric Motor | after Eyes of Ender, which have no quest |
| `bn.intro` | after an Andesite Casing | after the portal |
| `s.orbs` | after the Gauntlet page | Age IV, the way with eight runes needs no boss |

### 3.2 Quests that only say "craft this"
74 item quests have 62 characters of text or less. Many are fine, because one good line is enough ("Pull the pin, count, throw"). These say neither what it is for nor why now:

- **Main line:** `b.drain` `b.sheet` `e.wire` `e.electrumwire` `e.pei` `e.pump`, and seven of the trophies: `c.trophy.ignitium_ingot` `c.trophy.witherite_ingot` `c.trophy.cursium_ingot` `c.trophy.essence_of_the_storm` `c.trophy.abyssal_egg` `c.trophy.gauntlet_of_guard` `c.trophy.divine_soulshard`.
- **Guides:** `ie.parts` `f.therimossarmor` `uf.tart` `ek.cheese` `ek.scrap` `ek.rune` `cy.axe` `lm.scythe` `gx.scrap`.

### 3.3 Dead ends
- 501 quests have nothing after them. In a guide that is normal.
- On the main line these end without saying so: `a.wrench` `b.diamond` `m.forge` `m.cauldron` `k.prop` `k.smart` `k.gbearing` `k.burner` `k.sail`. The plan gives `b.diamond` a follower (`e.netherite`). The others get a "Next" line or are marked as side quests.
- The order checker found three missing lines: `a.saw` and `a.chute` need `a.sheet`, `b.arm` needs `b.sheet`.
- It found no quest without a source and no reward that cannot be had.

### 3.4 Rewards that skip a step
The build already refuses gated rewards, so little is left:
- `s2.set` gives a **Creative Blaze Cake**. That is one more creative machine without beating the bosses again. It comes after everything else, so it stays (decision 6).
- `upfall` counts as stage 6 and must become 5, together with its three items `upfall:dense_cloud`, `upfall:mist_gel` and `upfall:cloudberry_seeds`.
- The moved quests keep today's rewards. Their stage must be written down in `AT`, or the build stops them (`b.burner` gives blaze rods, which are stage 2).
- New to the list of things never given: Lightning Bottle, Wizardry Casing, Primordial Pearl.

### 3.5 Duplicates
Some items are asked for by two or three quests, such as the depot, the wok, the stockpot and the backpack. One pick-up ticks them all. Most teach something else each time and stay. Five teach nothing new and go (section 6).

### 3.6 Texts that are wrong already today
| Quest | Says | Is |
|---|---|---|
| `m.essence` | mix it in a Basin | the Basin must be **superheated** (`irons_spellbooks:mixing/arcane_essence`) |
| `u.tools` | as strong as netherite, "you never have to visit the Nether" | it mines like diamond, so mithril still needs a netherite pickaxe (`STTiers.class`, `neoforge:needs_netherite_tool`) |
| `e.servo` | set "exact degrees and speed" | redstone strength sets the angle, between two end points (the mod's own Ponder text) |
| `e.biomass` | burn plant waste in a liquid blaze burner | a solid pellet, pressed from biomass, which needs plant oil |

### 3.7 Texts that become wrong with changes 1 to 51
| Change | Quests to correct |
|---|---|
| 1 | `ie.kiln`: no more brass from the kiln. Electrum without a burner stays true |
| 2 | `e.tesla`, `w.gates`: also two Precision Mechanisms |
| 3 | `k.gyro`: starts from a mithril ingot. `w.gates`, `web.sky` |
| 4 | `ar.apparatus`, `w.gates`: electrum, and mithril nuggets (decision 2) |
| 5 | `uf.key`: two feathers and two Gyroscopic Mechanisms |
| 6 | `e.accum`: two electronic components |
| 7 | `be.term`: thallasium only |
| 8 to 10 | `oc.colour`: the Endermite no longer drops End Stone |
| 11 to 22, 46, 47 | no text found that names them |
| 23, 50 | `e.electrum` (text, subtitle and **recipe picture**), `m.mithril`, `wz.mithril`, `ie.ores`, `w.gates`, `web.wizardry` |
| 24 | `wz.casing`: a brass casing, not lapis |
| 25 to 27 | `k.gbearing`, `k.smart`: need a Wizardry Casing |
| 28, 29 | no text names the part. The recipe pictures update themselves |
| 30 | `be.term`, `web.farend`: terminite no longer makes the Void Eye. `th.void` gains a use |
| 31, 33 | `lm.annihilator`, `cg.launcher`: new part, line to its quest |
| 32, 34 | `z.carmor`, `ia.rifle`: check after the build |
| 35, 36 | `boss.cursed.eye`, `boss.desert.eye`: new lines, no text |
| 37 | `m.forge`: subtitle "Brass-framed" |
| 38 | `e.alt`: six cincinnasite ingots |
| 39 | `uf.compass`: needs a Gimbal Sensor, which has no quest |
| 40, 41 | `c.tank`, `c.energy`: new lines |
| 42 | `e.tesla`, `s.focus`, `wz.channeler`: the coil makes Lightning Bottles |
| 43 | no quest left: `s.salvage`, which says "fill an ingot with mana", goes |
| 44, 45 | none found |
| 48, 49 | `boss.abyss.eye`, `boss.flame.eye`: the eye becomes a part of the summoning item, so "do not throw your last one" |
| 51 | none found |

**A picture of a removed recipe breaks.** `e.electrum` shows `convergence:mixing/electrum_from_mithril`. Change 23 and the quest must be built together.

## 4. The new structure

### 4.1 Four rules for a page
1. **A page is an age.** Every quest needed for the closing item lives on it, so the chapter's percentage tells how far the age is. What belongs to a mod's own guide appears as a link.
2. **Five lanes.** The main line runs left to right in the middle. Magic is above it. Fights and the new dimension are below, factories below that, side quests at the edges.
3. **The closing item is unmistakable:** a gear of size 2 at the right end, the subtitle "This ends the ... Age", a last paragraph that says so, and "Next" links into the following age. The deed stands beside it with a link to the world tier.
4. **Guides stay guides.** They are open at any time and are not sorted by age.

### 4.2 The ages
| Page | Quests | Opens with | Main line | Closes with | Deed beside it | Shown as links |
|---|---|---|---|---|---|---|
| `first` | 17 | - | wood, stone, fire, water, iron | `fs.now`, points to `a.alloy` | - | `a.alloy`, `z.intro`, `wt.intro` |
| `andesite` | 25 | `a.alloy` | casing, wheel, press, fan, zinc, basin, firebox, mixer, portal | `b.burner` | `z.dungeon`, `z.clogger` | `m.essence`, `m.table`, `m.book`, `wt.1` |
| `brass` | 20 | `b.brass` | casing, deployer, fluids, crafter, crushing, wolfram | `b.precision` | `lm.paladin`, `lm.cloud` | `ie.steel`, `ar.imbue`, `f.armor`, `wt.2` |
| `electric` | 25 | `e.rod` | generator, motor, electrum, core; netherite below | `e.tesla` | `lm.wither` | `bn.ingot`, `ie.ores`, `ie.bench`, `ie.steel`, `m.essence`, `wz.channeler`, `lm.nether`, `wt.3` |
| `arcane` | 16 | `m.mithril` | mithril, anvil, arcane ingot, rune, orb | `ar.apparatus` | `boss.deadking`, `th.hierophant`, `ar.chimera` | `ar.pedestal`, `th.matrix`, `oc.mine`, `wz.casing`, `wt.4` |
| `sky` | 25 | `k.eyes` | dragon, gyro, levitite, Wither, key, frame | `uf.enter` | `lm.obliterator`, `uf.warden` | `be.intro`, `be.aet`, `f.amber`, `v.ending`, `wt.5` |
| `gauntlet` | 19 | `g.intro` | Harbinger, Leviathan, Ignis and Maledictus, Scylla, Ender Guardian, Remnant, Monstrosity; Tyros beside them | `boss.monstrous.kill`, then `c.cake` on the next page | the same | `x.coral`, `x.forge`, `wt.6` |
| `convergence` | 25 | `c.cake` | creative machines, armor | `s2.set` | - | `an.diamond`, `pp.overlock` |

- `uf.enter` ends Age V, because the Upfall is its goal. The guide `upfall` begins there and leads to the Fold Warden.
- The Wither stands directly before the key, with its own subtitle "The last fight before the sky".
- **The cake** closes Age VI by the design. It stays on the `convergence` page with its trophies, because 11 trophy quests point at it. The gauntlet page ends with the Monstrosity and a "Next" to the cake.

### 4.3 World tiers
A new chapter `tiers`, "The World Is Changing", in Start Here: one start quest and one quest for each tier.
- Each tier quest completes by the advancement of `worldtiers`. Under it stand its deeds as links, so the page shows both the tier and what to do next.
- The start quest explains the four things people ask: the tier is the world's, not yours; it never falls; bosses beaten before the update do not count; `/worldtiers` tells tier and next deed.
- **Needed from the Combat Designer:** the advancements `worldtiers:tier_1` to `tier_6`, given to every player who joins later up to the current tier (decision 5). Without that a friend who joins late sees an empty page.

### 4.4 Dimensions, factories, gear
| What | Where in the book |
|---|---|
| Nether | shallows at the end of Age I (`b.portal`), deep Nether in Age III (`e.netherite`) |
| Outer Lands | Age IV, through the Thaumaturge guide and the Hierophant |
| End, Upfall | Age V |
| Factories | one short quest in the age that needs the line, always after the quest for the first piece: silver and netherite scrap (III), amber (V). End stone is `v.ending`. Wolfram (II) and mithril (IV) wait for their rulings |
| Gear | stays in the guides. Each age page links the set of its age. Names and numbers wait for `EQUIPMENT.md` |

A factory quest asks for a stack of the **input**, not of the product. So it shows that the line is ready, and nobody ticks it with a lucky find.

### 4.5 New lines
These quests, and those of the sample page in section 8, lean on something else than today. Dependencies are advice, so nobody loses access.

| Quest | Leans on today | Leans on then |
|---|---|---|
| `b.burner` | `a.wolfram`, `b.empty` | `b.empty` |
| `b.portal` | `b.tool` | `b.firebox`, `fs.shield` |
| `a.wolfram` | `a.zinc`, `a.chute` | `b.brass`, `a.zinc` |
| `b.precision` | `b.deployer`, `b.casing` | `b.deployer`, `b.casing`, `a.wolfram` |
| `ar.apparatus` | `ar.pedestal`, `b.precision` | `ar.pedestal`, `b.precision`, `e.electrum`, `m.mithril` |
| `m.forge` | `m.essence`, `b.casing` | `m.essence`, `wz.casing` |
| `m.mithril` | `m.essence` | `m.essence`, `e.npick` |
| `ar.chimera` | `ar.apprentice`, `boss.mech.kill` | `ar.apprentice` |
| `th.hierophant` | `th.egolem`, `boss.storm.kill` | `th.eldritch`, `th.matrix` |
| `th.ewarden`, `th.egolem` | each other | `th.hierophant` |
| `b.cake`, `b.sturdy` | `b.burner`; `b.precision` | also `b.spout` |
| `boss.deadking` | `m.book`, `boss.storm.kill` | `m.book`, `m.anvil` |
| `k.gyro` | `k.assembler`, `m.essence`, `b.deployer` | `k.assembler`, `m.mithril`, `m.essence`, `b.deployer` |
| `k.gbearing` | `k.gyro`, `b.casing` | `k.gyro`, `wz.casing` |
| `k.smart` | `k.gyro`, `b.casing` | `k.gyro`, `wz.casing` |
| `k.levitite` | `k.gyro`, `f.amber` | `k.gyro`, `f.amber`, `be.intro` |
| `be.dragon` | `e.motor` | `k.eyes` |
| `ar.wither` | `ar.apprentice` | `e.netherite` |
| `uf.key` | `k.levitite`, `be.intro` | `k.levitite`, `k.gyro`, `be.intro`, `ar.wither` |
| `g.intro` | `b.crafter` | `uf.enter` |
| `boss.mech.kill` | `boss.mech.eye` | `boss.mech.eye`, `ar.wither` |
| `boss.void.eye` | `boss.storm.kill`, `k.levitite`, `f.chorus`, `be.term` | `boss.storm.kill`, `k.levitite`, `f.chorus`, `th.void` |
| `boss.desert.eye` | `boss.void.kill`, `b.crafter`, `f.amber` | `boss.void.kill`, `b.crafter`, `f.amber`, `e.electrum` |
| `boss.cursed.eye` | `boss.abyss.kill`, `f.talon`, `m.essence`, `c.trophy.black_steel_ingot` | `boss.abyss.kill`, `f.talon`, `m.arcaneingot`, `c.trophy.black_steel_ingot` |
| `x.coral` | `x.intro` | `boss.abyss.kill` |
| `uf.compass` | `uf.nimb` | `uf.nimb`, `k.gimbal` |
| `c.tank` | `c.cake` | `c.cake`, `wz.siphon` |
| `c.energy` | `c.cake`, `e.alt`, `e.accum` | `c.cake`, `e.tesla`, `e.accum` |
| `wz.channeler` | `wz.sheet`, `m.core` | `wz.sheet`, `m.core`, `e.bottle` |
| `s.orbs` | `m.orb`, `g.intro` | `m.orb`, `m.rune` |
| `lm.annihilator` | `lm.obliterator` | `lm.obliterator`, `k.levitite` |
| `cg.launcher` | `cg.rocket` | `cg.rocket`, `b.precision` |
| `bn.intro` | `a.casing` | `b.portal` |
| `an.iron` | `bn.intro` | `e.netherite` |
| `z.carmor` | `z.clogger` | `z.clogger`, `e.netherite` |

## 5. Moved quests
| Quest | From | To | Id (stays) |
|---|---|---|---|
| `a.wolfram` | andesite | brass | `22CAC358C7949E9E` |
| `b.basin` | brass | andesite | `4B76E2D62B219686` |
| `b.firebox` | brass | andesite | `5E1E272A611E5D34` |
| `b.mixer` | brass | andesite | `371E26C977A1DAA8` |
| `b.portal` | brass | andesite | `67D8665B4B363A73` |
| `b.empty` | brass | andesite | `6544B10B864DDD22` |
| `b.burner` | brass | andesite | `5EDAD2A8EEECFE35` |
| `m.core` | arcane | electric | `2DA03CC23B2D2120` |
| `boss.deadking` | gauntlet | arcane | `1A48625C5C436191` |
| `boss.necro` | gauntlet | arcane | `7FF27CA14535F1DA` |
| `ar.apparatus` | ars | arcane | `53FF22A7950A8E13` |
| `ar.wither` | ars | sky | `1B45AB533D87EAE4` |
| `be.dragon` | theend | sky | `302381D31118380A` |
| `uf.key` | upfall | sky | `6C94015CA18F6178` |
| `uf.frame` | upfall | sky | `21D893A7F541CEC7` |
| `uf.enter` | upfall | sky | `4A97EDF9FD5E73B3` |

The old page keeps a link where the quest is part of the guide's own story: `ar.apparatus` in `ars`, `be.dragon` in `theend`, `uf.enter` in `upfall`, `m.core` in `arcane`.

## 6. What happens to players' progress
- **Kept:** 1,086 quests keep id, task and reward. Compared one by one between today's build and the trial build: no id and no reward item differs. One task differs: `th.hierophant` now asks for a Primordial Pearl (QUESTS-016). The experience of closing quests rises. Four moved quests (`b.basin`, `b.mixer`, `b.empty`, `boss.necro`) fell to the standard amount of their new page in the trial build, so step 3 writes their present amount down.
- **Moved quests** keep their progress, because the id does not contain the chapter. This follows from the generator. A test with a real save is step 9 of the plan.
- **Percentages change** on the pages that gain or lose quests. A player who had finished "Electric" will see it open again with six new quests.
- **Rewards already claimed stay claimed.** No surviving quest gets an additional reward, so nothing can be claimed twice.
- **Text and recipe changes** never undo a completed quest.

**Ids that vanish (5):**

| Quest | Id | Same item as | Quests that leaned on it |
|---|---|---|---|
| `s.salvage` | `2E0EF5924DA96B18` | `m.arcaneingot` | `s.elixir` (now `s.book`) |
| `s.mana` | `2F60660B45850A8A` | `m.mana` | `s.cooldown` (now `s.book`) |
| `p.vault` | `5D6B1CF5C2EF9273` | `b.vault` | none |
| `u.rod` | `1C4E79176CC86681` | `e.rod` | none |
| `t.vault` | `06CDD858194E7B44` | `b.vault` | none |

Their pages show the surviving quest as a link instead. Items and experience already received stay with the player.

**New ids (18):**

| Quest | Chapter | Task | Id |
|---|---|---|---|
| `b.fac.wolfram` | brass | `item:minecraft:deepslate*64` | `44348D53B9637F8C` |
| `e.component` | electric | `item:immersiveengineering:component_electronic` | `5603BDD7BF9F45D9` |
| `e.bottle` | electric | `item:irons_spellbooks:lightning_bottle` | `0C991733B0DC8EA6` |
| `e.netherite` | electric | `item:minecraft:netherite_ingot` | `7F6AC7996178BEE3` |
| `e.npick` | electric | `item:minecraft:netherite_pickaxe` | `702D137B3BC06221` |
| `e.fac.silver` | electric | `item:oreganized:glance*32` | `4019AC1CABAF583A` |
| `e.fac.scrap` | electric | `item:minecraft:nether_bricks*64` | `5D1BE3E828A9F9BA` |
| `k.eyes` | sky | `item:minecraft:ender_eye*12` | `6D9412D24307F4C3` |
| `k.gimbal` | sky | `item:simulated:gimbal_sensor` | `172BA8AC50F549E1` |
| `k.fac.amber` | sky | `item:farmersdelight:tree_bark*36` | `695BB5D62D381CC5` |
| `z.dungeon` | undead | `kill:undead_revamp2:thedungeon` | `53DFCAE457FAA3AD` |
| `wt.intro` | tiers | `check` | `1B8701E0BB0227C7` |
| `wt.1` | tiers | `adv:worldtiers:tier_1` | `381F9138DBD6D69E` |
| `wt.2` | tiers | `adv:worldtiers:tier_2` | `738DAFB2ED0ABB03` |
| `wt.3` | tiers | `adv:worldtiers:tier_3` | `0BA9513AC5E2281B` |
| `wt.4` | tiers | `adv:worldtiers:tier_4` | `344CC54F70CCB10E` |
| `wt.5` | tiers | `adv:worldtiers:tier_5` | `6AA55B08F461EFF7` |
| `wt.6` | tiers | `adv:worldtiers:tier_6` | `645597D6E3522218` |

## 7. Rules for text and rewards

### Text
1. **One clear step first,** in the first sentence. Then why. Then, after `---`, what a curious player may want to know.
2. Always say **what it is for next**. If there is no answer, it is a side quest.
3. Two to five short sentences. Common words. Name a mod only when the player must open its book.
4. Titles may be playful. The first sentence may not: it has to work for somebody in a hurry.
5. **Numbers come from the live recipe or the mod's file.** Boss health is written only after `EQUIPMENT.md` and the boss limits are final.
6. Use `@card:` for machine recipes. A card follows a changed recipe by itself, but a sentence does not. So do not repeat a recipe in words unless one part is the point.
7. Say where a thing comes from when it cannot be crafted. `quest_hints.py` already does this for many.
8. Never write "you must" about order. Nothing is locked.
9. A closing quest ends with a paragraph that names the age it finishes.
10. Warn before a boss, a trap or a loss, in `&c`.

### Rewards
1. Food that suits the chapter, or some of the material just used. Never the next step.
2. Nothing gated: no boss drop, template, trophy, eye, signature part or creative item.
3. A closing quest gives about double the experience of a milestone. An existing quest gets **no new reward item**: a new slot could be claimed again by everybody who finished it. A larger amount in an old slot is safe.
4. Checkmarks give at most 30 experience.
5. A new quest gets a hand-picked reward in `quest_rewards.py`. A quest that changes chapter gets its present reward and experience written down too. Without that the rules of the new page apply, as the trial build showed (`uf.frame`, `b.basin`).
6. A factory quest gives something the line does not make.

### Three finished examples

**A closing quest: `b.burner`** (id `5EDAD2A8EEECFE35`, size 2, gear, subtitle "This ends the Andesite Age", needs `b.empty`, reward as today, 120 xp instead of 60, next `b.brass`, `wt.1`)
```text
Put the caught Blaze under your Basin and feed it coal or wood with right-click. It is hotter than a Firebox and needs no fan. Recipes marked &6Heated&r work now.
---
The first of them is &6brass&r: one copper and one zinc in the Basin, with a mixer above.
@div
&6You have finished the Andesite Age.&r Everything after this starts with a fire that talks back.
```

**A fight: `ar.wither`** (id `1B45AB533D87EAE4`, size 1.5, octagon, subtitle "The last fight before the sky", needs `e.netherite`, reward and 200 xp as today, next `uf.key`)
```text
Collect three skulls from Wither Skeletons in Nether fortresses. Build a T from four soul sand and put the skulls on top, the last one in the middle.
&cDo it deep underground, then run&r: it starts with an explosion.
---
It drops a &bNether Star&r, and you will want more than one. The first goes into the &bSkyward Key&r. The next wakes &cThe Harbinger&r, and the Archmage book of Ars Nouveau takes one as well.
```

**A factory: `k.fac.amber`** (id `695BB5D62D381CC5`, side quest, subtitle "Factory", task `item:farmersdelight:tree_bark*36`, needs `k.levitite`, `b.burner`, reward 80 xp, 8 `minecraft:honeycomb`, 2 `wildorchard:iced_coffee`)
```text
Big ships eat amber, and the ground runs out. Trees do not.
Saw logs to get their bark. Nine pieces and a little &6honey&r, pressed in a heated Basin, turn into amber three times in ten.
---
A tree farm feeds the saws and beehives give the honey. Leave it running before you design the big ship, not after.
@card:convergence:compacting/amber_from_bark
```
The last card works only once the recipe exists (`RENEWABLES-MATRIX.md`, section 3).

## 8. Sample age: III, Electric
This is the page as the trial build made it, with its real ids. I chose Age III because it shows every idea at once: moved, corrected and new quests, a closing item, a deed, the deep Nether and two factories.

25 quests, 18 kept, `m.core` moved here, 6 new. Links on the page: `bn.ingot`, `ie.ores`, `ie.bench`, `ie.steel`, `m.essence`, `wz.channeler`, `lm.nether`, `lm.wither`, `wt.3`.

**Assumes** changes 2, 6, 23, 38 and 42, and the silver recipe of the matrix. The positions are a draft: the generator reports 5 crossings and 5 lines that run through a quest on this page.

#### Main line

**`e.rolling` · Rolling Mill**  
Id `552B4829487AB4FE`, kept, size 1.25, at 0, 0. Needs: `b.precision`.  
Task: `item:createaddition:rolling_mill`. Reward: 70 xp, 8 create:shaft, 4 create:iron_sheet, 1 wildorchard:coffee. Next: `e.rod`.
```text
Give it rotation and drop an ingot in: out come rods. Sheets become wire. This whole age is wound from what it makes.
@recipe:createaddition:rolling_mill
```

**`e.rod` · Wolfram Rod** · *This opens the Electric Age*  
Id `1CEE7CAF72CFB484`, kept, size 1.25, at 2, 0. Needs: `e.rolling`.  
Task: `item:subterrous:wolfram_rod`. Reward: 60 xp, 4 subterrous:wolfram_nugget.
```text
Send a &bwolfram ingot&r through the Rolling Mill and you get four rods. One sits in the heart of every generator and every motor.
@card:convergence:rolling/wolfram_rod
```

**`e.wire` · Copper Wire**  
Id `7524EC9208A970A8`, kept, size 1, at 2, -2. Needs: `e.rolling`.  
Task: `item:createaddition:copper_wire`. Reward: 60 xp, 8 minecraft:copper_ingot.
```text
Send a copper sheet through the Rolling Mill. Make a stack: one spool takes four wires, and one generator takes four spools.
```

**`e.spool` · Copper Spool**  
Id `6B5271BF38DD83DC`, kept, size 1, at 4, -2. Needs: `e.wire`.  
Task: `item:createaddition:copper_spool`. Reward: 40 xp, 6 createaddition:copper_wire.
```text
Wind four copper wires around an empty spool. Two iron sheets and an iron rod make 24 empty ones, so you only do that once.
@recipe:createaddition:copper_spool
```

**`e.alt` · Alternator** · *Rotation to energy*  
Id `325DCD22006ACC67`, kept, size 1.25, at 4, 0. Needs: `e.spool`, `e.rod`, `bn.ingot`, `b.crafter`.  
Task: `item:createaddition:alternator`. Reward: 100 xp, 2 createaddition:copper_spool, 2 farmersdelight:hamburger.
```text
Lead rotation into it and electricity comes out, measured in FE. Hook it to a big water wheel or a steam engine.
The shell is &6Cincinnasite&r, the yellow metal of the Nether. You need six ingots.
@card:createaddition:mechanical_crafting/alternator
```

**`e.connector` · Small Connector**  
Id `550E447EED17D724`, kept, size 1, at 6, 0. Needs: `e.alt`.  
Task: `item:createaddition:connector`. Reward: 60 xp, 8 createaddition:copper_wire.
```text
Place one on the generator and one on the machine. Right-click the first with a spool of wire, then the second. Now they share power.
@recipe:createaddition:connector
```

**`e.cap` · Capacitor**  
Id `24D92FA1527C4911`, kept, size 1, at 6, -2. Needs: `e.rolling`.  
Task: `item:createaddition:capacitor`. Reward: 60 xp, 4 create:copper_sheet, 8 minecraft:redstone.
```text
Holds a small charge. You need one in every motor, two in the Tesla Coil, and one day some more in the &cMech Eye&r that leads to The Harbinger.
@recipe:createaddition:capacitor
```

**`e.motor` · Electric Motor** · *Energy to rotation*  
Id `4336E19ADA7883F8`, kept, size 1.25, at 8, 0. Needs: `e.connector`, `e.spool`, `e.rod`, `e.cap`, `b.sheet`, `b.crafter`.  
Task: `item:createaddition:electric_motor`. Reward: 100 xp, 2 createaddition:copper_spool, 3 create:bar_of_chocolate.
```text
The other way around: feed it FE and it turns, at the speed you set on its side. Put one next to a machine that is far from any wheel.
@card:createaddition:mechanical_crafting/electric_motor
```

**`e.electrum` · Electrum Ingot** · *Gold meets silver*  
Id `2D4183B49C51EC3B`, kept, size 1.25, at 10, 0. Needs: `e.motor`, `ie.ores`, `b.burner`.  
Task: `item:createaddition:electrum_ingot`. Reward: 70 xp, 4 minecraft:gold_ingot, 4 immersiveengineering:ingot_silver, 2 create:builders_tea.
```text
Mix one gold and one &7silver&r ingot in a heated Basin and you get two. Silver ore is deep underground, and an iron pickaxe is enough.
Keep a stack. Wires, heavy machines and the &dEnchanting Apparatus&r of the next age all want it.
@card:createaddition:mixing/electrum
```

**`e.electrumwire` · Electrum Wire**  
Id `7147684407294A70`, kept, size 1, at 12, 0. Needs: `e.electrum`.  
Task: `item:createaddition:electrum_wire`. Reward: 60 xp, 18 minecraft:gold_nugget.
```text
Roll an electrum sheet. This wire carries more than copper, and every electronic component has a piece of it inside.
```

**`m.core` · Energized Core** · *Eight sparks*  
Id `2DA03CC23B2D2120`, kept, moved here from arcane, size 1, at 14, -2. Needs: `m.essence`.  
Task: `item:irons_spellbooks:energized_core`. Reward: 60 xp, 8 minecraft:amethyst_shard, 12 minecraft:lapis_lazuli.
```text
Ring a copper block with eight lightning focus items. &eSparkgel&r counts, so kill Sparkslimes in deep caves. The &6Tesla Coil&r and the &cStorm Eye&r both need this core.
```

**`e.tesla` · Tesla Coil** · *This ends the Electric Age*  
Id `4D3A14E0FB018D7D`, kept, size 2, at 16, 0. Needs: `e.motor`, `e.electrumwire`, `e.cap`, `m.core`, `b.precision`, `b.crafter`, `b.sheet`.  
Task: `item:createaddition:tesla_coil`. Reward: 250 xp, 2 createaddition:copper_spool, 16 minecraft:redstone, 1 minecraft:lightning_rod. Next: `m.mithril`, `ar.apparatus`.
```text
Three spools, two capacitors, two &6Precision Mechanisms&r and an &dEnergized Core&r. Everything you learned in two ages goes into this one machine.
@card:createaddition:mechanical_crafting/tesla_coil
---
Feed it power, then give it a redstone signal and it shocks everything nearby, &cyou too&r. It also charges the item below it: a glass bottle becomes a &eBottle o' Lightning&r.
@div
&6You have finished the Electric Age.&r The magic of the next one runs on what you just built.
```

#### Storage and electronics

**`e.component` · Electronic Component** · *Where two workshops meet*  
Id `5603BDD7BF9F45D9`, new, size 1, at 12, -2. Needs: `e.electrumwire`, `ie.bench`.  
Task: `item:immersiveengineering:component_electronic`. Reward: 60 xp, 2 create:electron_tube, 8 minecraft:redstone.
```text
Draw the components blueprint, lay it in the &6Engineer's Workbench&r and add a treated wood slab, an &6Electron Tube&r, redstone and electrum wire.
```

**`e.accum` · Accumulator**  
Id `24C54E224D7ADD67`, kept, size 1, at 12, -4. Needs: `e.component`, `ie.steel`.  
Task: `item:createaddition:modular_accumulator`. Reward: 60 xp, 2 immersiveengineering:plate_steel.
```text
A battery. Place several together and they become one large block. Fill it at night, use it by day.
It takes two electronic components, and steel and lead sheets.
```

**`e.pei` · Portable Energy Interface**  
Id `27018D92BEFCEA48`, kept, side quest, size 1, at 14, -4. Needs: `e.accum`.  
Task: `item:createaddition:portable_energy_interface`. Reward: 60 xp, 1 createaddition:copper_spool, 2 create:bar_of_chocolate.
```text
Charges contraptions and vehicles on the move. Put one on the machine and one beside its path: when they meet, power flows. A redstone signal keeps them apart.
```

**`e.bottle` · Bottle o' Lightning** · *A storm to go*  
Id `0C991733B0DC8EA6`, new, size 1, at 18, -2. Needs: `e.tesla`.  
Task: `item:irons_spellbooks:lightning_bottle`. Reward: 60 xp, 8 minecraft:glass_bottle, 2 farmers_spell:thunder_cotton_candy.
```text
Set a glass bottle under a powered Tesla Coil and it catches a spark. It is a &eLightning&r focus for Iron's Spells, and the &6Channeler&r needs one.
```

#### Into the deep Nether

**`e.netherite` · Netherite Ingot** · *The deep Nether*  
Id `7F6AC7996178BEE3`, new, size 1.25, at 6, 3. Needs: `b.portal`, `b.diamond`.  
Task: `item:minecraft:netherite_ingot`. Reward: 100 xp, 4 minecraft:gold_ingot, 2 mynethersdelight:nether_burger.
```text
&6Ancient Debris&r hides in the lowest rock of the Nether, and only a diamond pickaxe breaks it. Smelt it to scrap. Four scraps and four gold ingots make one ingot.
Bastions keep some in their chests, if you would rather fight than dig.
@recipe:minecraft:netherite_ingot
```

**`e.npick` · Netherite Pickaxe** · *Key to the next age*  
Id `702D137B3BC06221`, new, size 1, at 8, 3. Needs: `e.netherite`.  
Task: `item:minecraft:netherite_pickaxe`. Reward: 80 xp, 1 minecraft:diamond, 2 mynethersdelight:hot_wings. Next: `m.mithril`.
```text
Put an upgrade template, your diamond pickaxe and the ingot in a Smithing Table. Templates lie in bastions and in the cities of the Nether.
Get the pickaxe before the sword. &dMithril&r, the metal of the next age, breaks for nothing less.
```

#### Factories

**`e.fac.silver` · Silver Line** · *Factory*  
Id `4019AC1CABAF583A`, new, side quest, size 1, at 10, 5. Needs: `e.electrum`, `a.crush`.  
Task: `item:oreganized:glance*32`. Reward: 80 xp, 3 immersiveengineering:ingot_lead, 2 create:builders_tea.
```text
Lead nuggets and diorite make &7Glance&r. Crush it: you get more lead than you spent, and three times in ten a silver nugget comes with it. Thirty blocks give about one ingot.
Diorite can be pressed from flint, so the whole line runs by itself. Put a filter behind the wheels for the silver.
@card:oreganized:crushing/glance
```

**`e.fac.scrap` · Scrap Line** · *Factory*  
Id `5D1BE3E828A9F9BA`, new, side quest, size 1, at 6, 5. Needs: `e.netherite`, `a.crush`.  
Task: `item:minecraft:nether_bricks*64`. Reward: 80 xp, 18 minecraft:gold_nugget, 6 kaleidoscope_nether:crimson_fruit.
```text
Crushing Wheels find a netherite scrap in one of 200 &4Nether Brick&r blocks. That is slow, so let it run while you do something else.
The wheels give part of the bricks back. Send them round again.
@card:create_ultimate_factory:crushing_netherite
```

#### Side quests

**`e.pump` · Electric Pump**  
Id `1B94EE50511AAFA4`, kept, side quest, size 1, at 8, -4. Needs: `e.motor`.  
Task: `item:createaddition:electric_pump`. Reward: 60 xp, 1 createaddition:copper_spool.
```text
Moves fluid with FE alone, so it works where no shaft reaches. The arrow shows the flow, and a wrench turns it around.
```

**`e.servo` · Servo Motor**  
Id `03AC049877D7A19C`, kept, side quest, size 1, at 10, -4. Needs: `e.motor`, `v.bearing`.  
Task: `item:createaddition:servo_motor`. Reward: 60 xp, 2 create:electron_tube, 2 farmersdelight:egg_sandwich.
```text
Redstone turns it to an exact angle: a strong signal far, a weak one a little. Set both end points on its sides, up to 180 degrees. Good for gates and cranes.
```

**`e.biomass` · Biomass Pellet**  
Id `4E8B69B68432C90F`, kept, side quest, size 1, at 0, 2. Needs: `b.burner`, `ie.squeezer`.  
Task: `item:createaddition:biomass_pellet`. Reward: 60 xp, 1 createaddition:cake_base_baked, 16 minecraft:bone_meal.
```text
Mix leaves, flowers or crops with plant oil in a heated Basin, then press the biomass into pellets. A strong solid fuel, and it grows back.
```

**`e.lbb` · Liquid Blaze Burner**  
Id `5AC5D4FB6E213DA0`, kept, side quest, size 1, at 0, 4. Needs: `e.biomass`.  
Task: `item:createaddition:straw`. Reward: 60 xp, 2 create:builders_tea.
```text
Use a &aStraw&r on a Blaze Burner and it runs on oils and bioethanol instead of cakes. Now a pipe can keep it hot.
```

**`e.barbed` · Barbed Wire**  
Id `32E377D4EB2E7FAC`, kept, side quest, size 1, at 2, -4. Needs: `e.wire`.  
Task: `item:createaddition:barbed_wire`. Reward: 60 xp, 6 minecraft:iron_ingot.
```text
Four iron wires make two. Hurts everything that walks into it, you included. Lay it around your gate, not across it.
```

#### The deed (linked, lives in `legends`)
**`lm.wither` · Withered Abomination.** Kept, task and reward as today. Two sentences are added after a divider:
```text
Haunts the Soul Fortress Remains. Drops &8Withered Bones&r for the Withered Scythe and the Withered Ribcage. Occultism asks for its horn in the &5Dimensional Battlefield&r.
@div
It has 190 health. Once your world has reached &eEmbers&r, its fall brings the next world tier, &eThe Watched Hour&r.
```

**Sources for this page:** recipes `createaddition:mechanical_crafting/alternator`, `.../electric_motor`, `.../tesla_coil`, `createaddition:crafting/modular_accumulator`, `createaddition:mixing/electrum`, `convergence:rolling/wolfram_rod`, `createaddition:crafting/spool`, `createaddition:crafting/copper_spool`, `immersiveengineering:blueprint/component_electronic`, `create_wizardry:channeler`, `oreganized:glance`, `create_ultimate_factory:crushing_netherite`; the Ponder texts of `createaddition-1.7.2.jar`; health from `COMBAT.md`. **Not checked:** where Ancient Debris lies in the Nether of this pack, and the exact spot of the bottle under the coil before change 42 exists.

## 9. Build plan
**Built on 2026-12-27: steps 1 to 12.** Where the build differs from this plan, `decisions/quests.md` says why (QUESTS-013 to 057). Of step 13 only the test in game is open. All 18 new quests are in, and one more, `m.fac.mithril` (`56F92D9B8F3CF308`). The book now has 1,105.

**2026-12-28, second round (QUESTS-059 to 062):** no reward is an item another quest asks for, 21 doubled quests are merged (`quest_merge.py`), the tier pages give health, hits and drops, taming is told in the quest of each creature, and `an.pets` is new. The book then has 1,067 quests in 50 chapters.

Small steps, one commit each. After every step the generator runs into a scratch folder and its check must say "none".

| # | Step | Files | Waits for |
|---|---|---|---|
| 1 | Correct the four texts of 3.6, add the three missing lines | `qc_main.py`, `qc_world.py` | nothing |
| 2 | Remove the five duplicates, put links in their place | `qc_magic.py`, `qc_tech.py`, `qc_world.py`, `qc_web.py`, `quest_rewards.py` | nothing (decision 4) |
| 3 | Move the 16 quests, write their rewards and stages down | `qc_main.py`, `qc_magic.py`, `qc_dims.py`, `quest_rewards.py` (`HAND`, `AT`, `CHAPTER`) | the lead's yes to section 4 |
| 4 | New lines that need no recipe change, `k.eyes`, `e.netherite`, `e.npick`, closing quests, links on the age pages | `qc_main.py`, `qc_guides.py`, `qc_dims.py` | step 3 |
| 5 | Texts and lines for changes 1 to 10 | `qc_main.py`, `qc_magic.py`, `qc_occult.py`, `qc_dims.py`, `qc_immersive.py` | Recipe Engineer: 1 to 10 merged. `oc.colour` also waits for decision 1 in the recipes |
| 6 | The same for 11 to 23, electrum in the same merge as change 23 | `qc_main.py`, `qc_magic.py`, `qc_immersive.py`, `qc_web.py` | 11 to 23 merged |
| 7 | The same for 24 to 51, with `e.component`, `e.bottle`, `k.gimbal` | as before, and `qc_guns.py`, `qc_guides.py`, `qc_super.py` | 24 to 49 merged |
| 8 | Chapter `tiers`, `z.dungeon`, deed texts | new `qc_tiers.py`, `gen_quests.py`, `qc_world.py`, `qc_guides.py` | Combat Designer: `worldtiers` with decision 5 |
| 9 | Factory quests | `qc_main.py` | matrix recipes merged; wolfram and mithril rulings |
| 10 | Maps and strips: flowchart with the Upfall before the bosses, wishes, mod map, `w.gates`, `w.map`, the age picture | `qc_flow.py`, `qc_goals.py`, `qc_web.py`, `qc_main.py` | steps 3 to 8 |
| 11 | Layout: drop the old positions of changed pages and work them out again | `quest_layout.json`, `quest_layout.py` | step 10 |
| 12 | Boss numbers and gear of each age | `qc_main.py`, `qc_guides.py`, `qc_world.py` | `EQUIPMENT.md`, boss limits |
| 13 | Final checks: ids against the list in section 6, `tools/quest_flow.py`, then the book in game with a copy of an old save | generated files by the lead | all |

**Traps**
- `gen_quests.py` and `tools/quest_flow.py` rewrite `mod_links.json`, `quest_links.json` and pictures. Run them in a copy, or restore those files. The lead commits generated files.
- `quest_links.json` adds lines by itself. After recipe changes it must be made again, or old lines come back.
- `quest_hints.py` prints "Needs a rod, from its own quest" under `e.alt` and "Needs a Spool" under `e.tesla`. Both lines go once the quests lean on those parts.
- `quest_layout.json` wins over positions in the code. Remove a quest's entry when it moves.

**Trial build:** 1,104 quests, "sanity errors: none", no overlaps, no circle, 1,086 of 1,091 ids kept. Lines that cross each other / lines that run through a quest: andesite 3 / 6, brass 2 / 2, electric 5 / 5, arcane 1 / 2, sky 3 / 11, undead 3 / 1. Today only `immersive` has any (2 / 1). `tools/quest_flow.py` ran on today's book only, not on the plan. The links of section 4.2 were built for `electric` and `tiers` only.

## 10. Decisions
The user asked the Quest Designer on 2026-12-27 to decide the six open questions. The recipes and loot tables themselves are built by their owners.

1. **Purple chalk takes ender dust.** `occultism:crafting/chalk_purple_impure`: `c:dusts/end_stone` becomes `c:dusts/ender_pearl`, the rest stays. Why: `craft_foliot` and `craft_djinni` are drawn with purple chalk, so changes 8 to 10 would push spirit storage, iesnium, the Dimensional Mineshaft and all miners from Age IV to Age V. Ender dust comes from milling an ender pearl (`convergence:milling/ender_pearl_dust`), without the End. Changes 8 to 10 stay as ruled.
2. **Mithril opens Age IV, and the Enchanting Apparatus closes it.** `ars_nouveau:enchanting_apparatus`: the four gold nuggets become four `create_wizardry:mithril_nugget`, on top of change 4. Why: today every part comes from Age III or earlier, so the age could end as it opens. The nugget comes only from washing Crushed Mithril, one piece gives nine, so the cost is small and the gate is real. `ar.apparatus` also leans on `m.mithril`.
3. **No Nether Star by luck.** Change 12 also covers Thaumaturge's `blocks/loot_crate_rare`, `blocks/loot_urn_rare` and `labyrinth/reward/` `warden`, `golem`, `hierophant`, `taint_swarm`, `crimson_portal`. Each has the star at 1 in 2453 per roll.
4. **The five duplicates go,** as listed in section 6.
5. **Tier advancements are `worldtiers:tier_1` to `worldtiers:tier_6`.** At login a player receives all of them up to the world's tier, so friends who join later see the right page.
6. **The cake in `s2.set` stays** as the last present.
