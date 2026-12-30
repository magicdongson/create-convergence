# Fight Club and Create Weaponry

Part "combat" of `BRIEF-2.md`. Decisions: COMBAT-065 to 071 in `decisions/combat.md`. Every weapon with its place: `combat-weapons.tsv`.

## Who owns a blow
| What | Owner |
|---|---|
| Normal swing: who is hit, how far, how wide, combos, two weapons | Better Combat |
| How hand and arm look in first person | Punchy, with our `handfit` |
| Hold attack: spear charge, knife pounce, mace charge. Hold use: longsword spin, throwing, sword block. Shield bash | Fight Club |
| Right click with glaive, katana, mace, hammer | `weaponarts` (ours) |

Fight Club has its own sweep and thrust. They ran for every target of a Better Combat swing, so they are off. It pauses Better Combat while it charges; `weaponarts` does the same during a move. A tap of the attack key is always a normal swing. Aimed at a block, holding attack mines as before.

## The weapons of the pack (408 items listed, 384 without Fight Club's own)
| Place | Number | What it means |
|---|---|---|
| `sword` | 43 | blocks: 40% less from the front |
| `knife` | 37 | holds and pounces, cannot be thrown |
| `dagger` | 2 | Athame, Bone Dagger: pounce and throw |
| `spear` | 1 | Ancient Spear: charge |
| `longsword` | 7 | big swords without a right click: spin |
| `mace` | 1 | Minecraft's mace: charge and hit streak |
| `art` | 68 | Create Weaponry: 17 materials, 4 kinds |
| `own` | 7 | Fight Club's own that stay |
| `hidden` | 18 | 17 of Fight Club's own and Alloyed's dead steel spear |
| `as it is` | 224 | tools, boss weapons, staffs, combined weapons: Better Combat only, own right click untouched |

Nobody's damage or speed changes through Fight Club (`spec_stats` stays off). It scales its moves by the damage of the item.
A charged spear hits for twice its damage (our data; the mod gives it only a normal blow for a full second of waiting).

## The four moves
| | Wide Reap (glaive) | Passing Cut (katana) | Crack Armor (mace) | Ground Slam (hammer) |
|---|---|---|---|---|
| Wind-up | 0.35 s | 0.15 s | 0.5 s | 0.7 s |
| Wait | 5 s | 6 s | 7 s | 8 s |
| Who | all around, 4.5 blocks | all on a dash of up to 5 blocks | one, ahead | 110 degrees ahead, 5.5 blocks |
| Damage | 1.1, inside 2 blocks 0.4 | 1.5 | 1.3 | 1.3 near to 0.7 far |
| Good at | keeping a crowd away | getting through a row | big armored foes: armor -30% for 6 s (-15% from 150 health on) | breaking up a group: lifts, slows |
| Bad at | foes that are already close | after it blows hurt 30% more for 1 s | crowds; a miss costs the wait | a hit breaks it (half the wait comes back); nothing in the air |

All need solid ground, slow the player during the wind-up and pause normal swings. The wait counts for all weapons of the same kind. Pets, team mates and peaceful animals are spared.

## Numbers of Create Weaponry
| Iron | before | now | a second |
|---|---|---|---|
| Glaive | 6 at 0.6, +3 reach | 8.5 at 1.0, +1.25 reach | 8.5 |
| Katana | 5 at 1.2, +3 reach | 6.5 at 1.6, +0.5 reach | 10.4 |
| Mace | 4 at 0.7, +2 reach, knockback 2 | 7 at 1.1, +0.25 reach, knockback 1 | 7.7 |
| Hammer | 10 at 0.6 | 11 at 0.8 | 8.8 |

An iron sword has 6 at 1.6: 9.6 a second. Each metal keeps its distance to iron.

## Fight Club's own weapons
| Item | Way | Age |
|---|---|---|
| Stone Spear | crafting table | 0 |
| Iron and Diamond Longsword | Deployer: a second sword head onto a sword head, Mechanical Press, Deployer: handle | with Create Weaponry's sword heads |
| Iron and Diamond Spear | Deployer: sword head onto a handle, a second handle, Mechanical Press | the same |
| Netherite Longsword and Spear | smithing table with the netherite template, like all netherite tools | III |

All others are hidden, have no recipe, and no mob carries them.

## Adding a weapon of another mod
**Rule: one owner for every swing.** The normal swing always belongs to Better Combat, so every melee weapon needs a file for it. Fight Club may only own what comes from *holding* attack or from right click. A weapon with a right click of its own gets nothing from Fight Club. No code of ours may hurt a foe in the same swing as Better Combat; a move of its own pauses it first (`CombatFlags.setAttacksDisabled(player, true)`, and `false` at the end).

1. **Swing**, if the mod ships none: `data/<mod>/weapon_attributes/<item>.json`, for example `{"parent": "bettercombat:claymore"}`. In the generator: `gen/modules/99zy_better_combat.py`.
2. **Special move**, `data/fight_club/weapon_items/<any folder>/<name>.json`, in the generator `gen/modules/99zz_fight_club.py`, function `kind`:
   ```json
   {"weapon": "longsword", "material": "iron", "items": ["mod:item"], "match_held_model": false}
   ```
   - `weapon`: `dagger` (hold attack: pounce; right click: throw), `spear` (hold attack: charge; right click: throw) or `longsword` (right click: spin). Nothing else.
   - `material`: only where the times and the strength of the move come from. The item keeps its damage and speed, and the move scales with its damage. Use `iron`.
   - `items`: exact ids. They win over tags, so use no tags: they catch the wrong items.
   - `"right_click": false`: no throw. Set it for all kitchen knives, and for whatever must not leave the hand.
   - `replaces`: hides Fight Club's own weapons of these materials. Leave it out; it is set once for the pack.
3. **Sword block**: every item that is a `SwordItem` in its code blocks by itself. If it is no sword, or has a right click of its own, add its id to `gen/no_block.json` (it becomes the tag `weaponarts:no_block`).
4. **Create Weaponry's four moves** belong to its items only (class in `Art.of`). Other glaives, katanas and hammers stay with Better Combat.
5. An item can have one entry only. Before you add one, look it up in `combat-weapons.tsv`.

Better in a module of your own that sorts after `99zz_fight_club.py`, or as an extra list in it, than in two places.

## Tests
| Test | Where | Result |
|---|---|---|
| `Combat2` | whole pack with Fight Club, before our data | 408 weapons listed, all with a swing except three examples of Ace's Spell Utils that nobody can get |
| `Specials` | whole pack with our data | 36 of 38. The two: a full player ate the bread in the other hand instead of blocking (repaired, passes in the small game with Flavor Buffs); a bare blow of 8 now and then takes 10, with only Fight Club always 8, so another mod does it |
| `Specials` | small game | all but two, which need our data mod and passed in the whole pack |
| `Arts` | small game | all 24 checks of the four moves. The 16 lines about numbers failed because the test asked the player's game for the damage, which Minecraft never sends; the server's numbers in them are right. The test is corrected, not run again |

- One tap at three foes: one blow for each, with sword, mace, trident, axe, longsword, spear, knife and glaive.
- Held attack: the spear struck once before it charged, because Better Combat swings by itself while the key is held. Now one blow of 11.2 on release (item 5.6).
- Knife 14.0 (item 3.5) after a jump of 3.6 blocks. Longsword 7.8 to each of three foes around. Raised sword 4.8 of 8, from behind 8. Shield 0.
- Zombies with longswords: none of 2000 in world tier 0, 10 in tier 1, none droppable.
- All seven own weapons have one recipe each, and the four from Deployer and Press come out right step by step.
- Better Combat adds up its reductions, so the first blow (75%) of a claymore or longsword at three foes at once did only 15% to each. The lead lowered the penalty for many targets from 0.6 to 0.4: now 35% to each for that blow, 60% for a normal sword blow, 85% for the claymore's last. Check it in the whole-pack `Melee` run.

Still for the whole pack: `Arts`, `Specials` again, `Melee`, `Swings` (a second player watches), `Hands`, `Weapons` (and `--part 250`).
