# Combat Designer

**Status:** Integrated, 2026-12-27. All nine elites are switched on in the main branch (`538b815`, COMBAT-055). Tiers, gate, elites and boss values passed in the game. The lead's last full round, with the new test of natural spawns, is still running.

**Repaired by the lead after the fifth build**
- LEAD-066: no elite gets Resistance V or more. A Heavy gives itself Resistance XXI while it blocks or roars; 12 of 12 Slagbacks lived through a killing blow before, 0 of 12 after.
- LEAD-067: the Packleader's banner is an item display. A block display draws nothing for a banner in 1.21.1, so COMBAT-054 did not help there. It did help the Slagback and the Tide Reaver.
- LEAD-068: the Gale Tyrant's ring begins only 30 ticks after another move. It used to begin around a player who was still being flung.

**Built in this step**
- `minecraft/config/cataclysm-common.toml`: the eight bosses by EQUIPMENT-011. `Undead_mobs.toml`: the Hunter leaves doors and fences alone. `thaumaturge-common.toml`: champions off.
- `worldtiers`: Slagback and Hollow Marshal, limits, loot, `/worldtiers elite`, `/worldtiers status`, config `elites` and `elite_chance`.
- `96b_world_tiers.py`: five maze bosses open tier 4, two elites with loot tables.
- `nexustest/Elites.java` and `Tiers.java`: tests of both elites, of the gate and of deeds in a single world.
- `worldtiers`: Packleader, Cinder Herald, Hexbound Cantor, Unblinking Guardian, Rift Stalker, Gale Tyrant and Tide Reaver; undead mobs no longer break doors (`undead_break_doors`, LEAD-046).
- `nexustest/TrialElites.java` for these seven, `nexustest/Bosses.java` for the health of all eight Cataclysm bosses, and for limits and length of the fight with the Harbinger, or with another one by `--part ignis`, or all by `--part all`.

**Decisions:** [decisions/combat.md](../decisions/combat.md), COMBAT-001 to COMBAT-056.

**Not built:** new moves and phases for bosses, pairs, scaling of bosses with players.

**Next:** the results of the last full round, above all `EliteSpawns` and `TrialElites` with all seven.

## Needs from others
| Who | What |
|---|---|
| Lead | build `worldtiers` and run the generator together: the old jar ignores the new elite files, and the new jar without them has no elites. |
| Progression Architect | `route.json`, `kills`: the Annihilator Armor takes 4 more `portal_shard`, so 8 instead of 4 and four Obliterators instead of two. Marid and Chimera give 1 each, now "not checked". How to meet them again, by my mob table (files, not the game): Obliterator with another Eye Crystal, Fold Warden with four Fold Shards (he drops 1 to 3), Paladin and Abomination stand once in each of their structures, so four and two structures. Fire Boss not checked. |
| QA Engineer | QA.md row "Boss rewards": the static part is `worldtiers/test/boss_loot.py <generator output>`. It reports three rows until `route.json` is changed. |
| QA Engineer | before the next merge: `gates` fails on one line, because it cannot know that the Unblinking Guardian lives only in the Outer Lands. Please allow `loot:worldtiers:elites/unblinking_guardian` as a way to `thaumaturge:eldritch_eye` in `tools/expected.py`. Reported by the Recipe Engineer, not run by me. |
| Recipe Engineer | Cinder Essence as an elite drop: still fairly priced? The other drops are checked. No recipe before Age VI should depend on Cataclysm bosses. Are wither skulls from Naga and Skull wanted? The Desert Eye is cheap for the seventh boss. |
| Equipment Designer | `boss_seconds` leaves out that the Harbinger heals: 2 health a second (`harbinger_auto_heal`), and 5 for each missile that hits (`harbinger_life_steal`). With the 2 a second I calculate 47 s instead of 42 with a levitite sword, and 70 instead of 59 with 10 a hit. That is inside the goal, so I propose no change. The healing of the other seven is not checked. |
| Quest Designer | Dead King and Hierophant to Age IV; Coral Golem quest after the Leviathan; a page with the tier and the next deed, by the advancements `worldtiers:tier_1` to `worldtiers:tier_6` |
| World Designer | tiers 3 to 5 put mobs into the Outer Lands, the End and the Upfall |
| QA Engineer | in the test slot, one after the other: `run.py tiers Tiers --all`, `run.py elites Elites --all`, `run.py doors Doors --all`, `run.py bosses Bosses --all --timeout 1500` (all eight: `--part all --timeout 3600`), when `Elites` has passed `run.py trial TrialElites --all` (seven elites; one with `--part gale_tyrant`), with the options from `nexustest/README.md`. |

## Tests
| Test | Result, 2026-12-27 |
|---|---|
| Compile `worldtiers` and `nexustest` | passes |
| Steps 1 and 2 load in the full pack | yes, reported by the lead |
| 1. `TierRulesTest.java`, tiers, gate, move timing | 47 checks, 0 bad |
| 2. `check_data.py`, data against the installed mods | all good: 15 deeds, 35 gated mobs, 11 guest groups, 9 elites, none on trial. A missing maze boss and a wind-up of half a second were both reported. |
| Boss values against `cataclysm-limits.tsv` | equal, 24 values |
| `boss_loot.py`, drops of 19 bosses against cake and armor | every drop is certain. 3 rows of `route.json` differ, see above. Planted mistakes (a chance on Ignis, no Fold Heart, no pearl by config) were reported. |
| 4. `Tiers` in the game, fourth build | run by the lead: 22 passed, 1 failed. The failure was in the test: the tier had been raised by command, which gives the advancement. Test corrected; fifth build: 24 of 24. The title is easy to read (seen by the lead). |
| 4. `Elites` and `Doors` in the game | run by the lead: `Elites` 28 of 28, twice; `Doors` 25 of 25. Fifth build: `Elites` 26 of 28. The last blow did not kill the Slagback, because its base mob had made itself immune (LEAD-066). Sixth build, after the repair: 30 of 30, and 0 of 12 Slagbacks lived through a killing blow in the middle of a fight |
| 4. `TrialElites` in the game | run by the lead on the fifth build: 72 passed, 2 failed. The Rift Stalker can be killed, the undertow pulls from 8.0 to 4.9 blocks. Both failures are doubled damage from Legendary Survival Overhaul's Vulnerability on the test player (COMBAT-053), not from the elites. Sixth build: 74 passed, 1 failed, the middle of the Gale Tyrant's ring was not safe. After LEAD-068 the Gale Tyrant alone: 17 of 17, hit in 0 of 6 rings. All seven together have **not run again** since. |
| 4. `Bosses` in the game | run by the lead on the fifth build: 18 of 18. The Harbinger falls in 52.1 s, also while it hits the player (33 hits). |
| Pictures of the nine elites: `EliteLooks` | run by the lead on the fifth build, 17 of 17, looked at by this agent: seven right; Packleader without banner, Slagback's open block over its head, swimming Reaver without corals. After COMBAT-054 and LEAD-067: 30 of 30, and in the new pictures, looked at by this agent, all three are right |
| Natural spawns: `EliteSpawns`, by the lead | running, no result yet |
| 3. `server_test.py` on a real server, jar from `f8e3421` | **passes**, run by the lead: 11 checks of `first`, and `second` after a restart with tier 3 and all deeds kept |

**Only play can show:** how the fights feel, and how often an elite comes in a normal game.

## Immune base mobs
Read in the installed jars on 2026-12-27; of these only the Slagback was tried in a game. Looked for: Resistance V or more, `setInvulnerable`, `hurt()` that returns false, cancelled damage events of the mob's own mod. Only the Slagback's Heavy makes itself immune (LEAD-066). Nobody can get stuck on the other eight.

| Elite, base mob | What its own mod does | Stuck? |
|---|---|---|
| Hollow Marshal, vanilla wither skeleton | no `hurt` of its own (1.21.1). Our rule: nothing but the void or `/kill` hurts it while a guard stands within 10 blocks, shown by lines to the guards | no |
| Packleader, `ThebeartamerEntity` | `hurt` refuses cactus only. Its wolves give themselves Resistance I (20%) below 30% health | no |
| Cinder Herald, vanilla blaze | no `hurt` of its own (1.21.1). Our rod ring turns shots away until a blow, snowball or bottle breaks it | no |
| Hexbound Cantor, `NecromancerEntity` | no `hurt` of its own. Iron's Spells cancels damage for casters with Evasion, Abyssal Shroud or in an ice tomb; none of its seven spells is one of these. It drinks healing potions, 10 health each at 90; how often is not checked. Our wards refuse spells until three other hits, and grow back after 8 s without one | no; a mage has to strike three times |
| Unblinking Guardian, `EntityEldritchGuardian` | halves damage of the tag `witch_resistant_to`. In the Outer Lands it has a shield of absorption that mends 1 point every 25 ticks at most | no |
| Rift Stalker, `ChoruslingEntity` | **refuses arrows and tridents always**, also fire (`in_fire`), falls and walls, and everything while something rides it (COMBAT-054) | no, but a bow alone never kills it (COMBAT-056). Guns and spells are not checked |
| Gale Tyrant, `Duskwing` | no `hurt` of its own, no effects | no |
| Tide Reaver, `Deepling_Brute_Entity` | `AbstractDeepling.hurt` refuses `hot_floor` only | no |

Resistance from other mobs: in The Undead Revamped only `TheheavyOnEntityTickUpdateProcedure` gives more than Resistance II. Iron's Spells gives Resistance II for good to a Necromancer that rides a catacombs horse; Thaumaturge gives Resistance I to a blaze from its infernal furnace. Neither is immune. Effects from other mods' spells on a mob were not looked at.

## Night of 2026-12-29
All in private test games on one computer; no separate server, no real second player.

| Item | Result |
|---|---|
| Horses leave players alone: `Horses` | 25 of 25. Old settings: 13 to 84 health lost to a kick, a charge or a wild horse; as shipped 0, for horse, mustang, both zebras and donkey. They no longer fight for their owner. A ridden charge may still hit monsters |
| Better Combat crash: `Weapons`, whole pack | all 381 weapons, each alone and in both hands, no crash. Cause: the 17 combined weapons had no list of trails; now they have it, and a weapon without one no longer stops the game |
| Better Combat, what comes between: `Swings` | small game 151 of 151, whole pack `--part between` 175 of 175. The second player is a figure fed with the server's packets |
| Punchy with `handfit`: `Hands` | whole pack with shaders 64 of 64; Nexus tool slots, roll and Cut Through 11 of 11 in a small game. 409 held items photographed (`--part looks`) and looked at before the last list of big weapons; of that list 9 were looked at again |

A full run ends after 20 minutes: `Weapons --part 313` starts at that weapon. Not tried: Punchy together with Immersive Eating and Hands-On Delight, modular weapons of `alloygear` in Punchy's hand, two real players.

## Open points
See COMBAT.md section 8. Also: spawn weights of the new mobs are guesses; an older copy of the pack joining a server with `worldtiers` is not tested.
