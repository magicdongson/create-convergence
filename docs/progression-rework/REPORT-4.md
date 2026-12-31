# Fourth brief: what was done

State of 31 December 2026, 01:20, with all eight areas merged. The brief is in `BRIEF-4.md`, every choice with its reason in `decisions/v6-*.md`.

The areas and their sections: quests 1, 2, 32 to 34; find 3, 4, 28; guns 5, 8 to 10; blades 5 to 7, 11, 14; models 12, 13, 15, 16; weather 17, 18, 20, 21, 25; light 19, 22 to 24, 35 (35 finished by models); mobs 26, 27, 29 to 31.

Other pages:

- `REPORT-4-CHECKLIST.md`: all 516 requirements with their state. 434 done, 74 partly, 3 open, 5 not needed.
- `REPORT-4-BALANCE.md`: claws, guns, washing, bear armor.
- `REPORT-4-COMPATIBILITY.md`: patches, limits, test report, files.
- `CHANGELOG.md`, 31 December 2026: what players read.

## 1. Section by section

| Section | What was wrong | What changed | State |
|---|---|---|---|
| 1 Void Metal | Detection worked. The crucible only makes the ingot after the research Void Seeds, and nothing said so | Quest text and hint name the research | Done |
| 2 Quest book | 36 quests with an amount were finished by one piece. Two could not be finished. Three texts left something out | Amounts count, Gunslinger became Drowned Pirates, Power Trip asks for other machines, two missing arrows. `quest_audit.py` and `quest_paths.py` read the finished book | Done |
| 3 Search | EMI finds names, not meanings | New mod `finder` with 26 categories by rules | Done; a last whole-pack run has no result |
| 4 Drops in EMI | EMI Loot reads loot tables only | Pages for drops from loot modifiers and code, notes for other sources, Archie's trades | Partly: in the last whole-pack run EMI still hid something of 59 of 556 mobs; repaired further since, without a result |
| 5 Textures | The Sporecaster shot a block of green concrete powder. The Pyre Sovereign had no fault | It shoots Throwback's jungle spores | Done |
| 6 Blood Gold Spear | Our own data had switched the throw off | Holding use throws it, 13 damage, Loyalty works, it points ahead while aiming | Done, with two players; no dedicated server |
| 7 Claws | No bleeding; the effect of Legendary Monsters did nothing | Six claws with chance, strength and bonus by tier | Done |
| 8 Modifiers | None | 3, 4 and 5 slots in the menu of Iron's Artifice, 25 modifiers, firm limits | Done, also on a dedicated server |
| 9 Sound and recoil | All three guns had the same volume and a short bang | New sounds of our own, recoil that moves the picture and not the aim | Done; not judged by ear |
| 10 Rockets | No picture was missing for the blast. The client drew one small puff | A blast shows its real size, up to 192 blocks away. Lithium turned the list of fire modes around; new guns start in the right one again | Done, also in the whole pack |
| 11 Three firearms | - | Out of chests, trade, recipes and EMI. Old ones turn into guns of Iron's Artifice | Done |
| 12 See-through bodies | Shoulder Surfing fades the body when a wall pushes the camera close | That setting is off | Done for walls. In the whole pack with the shader two other checks fail: first person, and the Otherworld Goggles from behind; not explained |
| 13 Tomes | Parts of the book lay in one plane | A mesh of its own with small gaps | Done |
| 14 Combat together | - | One bleeding, kill credit, no double counting | Done; not on a dedicated server for blades |
| 15 Voxel pack | - | Convergence Voxel Items, off by default | Done; few items were looked at |
| 16 Food | Flat pictures | 935 of 937 foods have a body, get smaller while eaten, three settings | Done; no hand-made models for important dishes |
| 17 Glass | The film sat 5 mm behind the glass, and windows ended at chunk borders | In front of the glass, across chunks, also on Create and framed glass | Done; windows wider than 25 blocks are a little uneven |
| 18 White orbs | Hanging ice of Create: Atmospherics and Living Horizons | Off, with a setting. The own breath shows in third person only | Done |
| 19 Ores | The glow was shaded dark without a shader, far ores were dark holes with Eclipse, Complementary left four ores dark | No dark side without a shader, no dark holes with Eclipse, four ores repaired with Complementary | Partly: with Eclipse 0.59 of the near contrast at 48 blocks, accepted; with Complementary 0.38 |
| 20 Shelter | Particles flew into rooms | None in a place without open air within 4 blocks | Done |
| 21 World space | No fault found: 0 of 2031 particles move with the player, without shader | Nothing on position. Rain before the sky with Voxy is not repaired: see "Known issues" | Done; some particles fly far beyond the loaded land; in a blizzard some flakes sink on under water |
| 22 Looks | - | Haze under water without a shader. Visual Effects+, Sunbathing and Shine were tried and left out, with reasons | Done |
| 23 Complementary | - | Both can be chosen beside Eclipse, unchanged | Partly: ores far away are weak; shadows and glass not measured |
| 24 Water | Grey blue above, glaring blue below, without shader | The haze has the colour of the surface | Done; other dimensions and water of other mods not tested |
| 25 Atmospherics | The mod's haze did not reach the shader | Fog, storms, heat and cold look different with Eclipse | Done for Eclipse; Complementary keeps its own haze. Storm and thunderstorm look alike |
| 26 Map icons | 96 of 428 mobs were bare dots | 86 have a portrait; bosses and minibosses have frames; a neutral mob is coloured by what it does | Done, in three dimensions |
| 27 Messages | - | New mod `heralds`: name, direction, distance, once for each mob | Done, also with two players on a server |
| 28 Spawns | Rules of five mobs could never hold | Five mobs that could never spawn may do so now. Lists of what is held back on purpose and of what is unfinished | Done; the Silk Moth was repaired after the last test, the Skygrazer never came |
| 29 Mob fire | Mobs set the land on fire in at least ten places | No fire block from mobs, damage as before | Done |
| 30 Bear armor | - | Four tiers for tamed bears | Done |
| 31 Lanterns | - | Immersive Lanterns on the belt, light of our own | Done; not tried with Complementary |
| 32 Washing | Gravel took 72 pieces for an ingot | 27 pieces, rarely an ore, second results for six more inputs | Done |
| 33 Terminal | A shift-click refilled the grid from storage again and again | It makes what the grid holds | Done |
| 34 Firebox | Recipes asked for the block by name | Any blaze burner with a blaze counts. The Firebox stays, it is the only heat before the Nether | Done |
| 35 Diorama | - | The server shares the land Voxy World Gen has made: 2152 of 2176 far chunks after 260 s. The End opens on the surface | Done; on a server far land comes while the big map is open |

## 2. Left as it was on purpose

- The Firebox stays (V6-QUESTS-006).
- Every quest is open from the start; an arrow is advice.
- Six mods stay without a quest (V6-QUESTS-011).
- Red sand, soul sand, tuff, crushing wheels and haunting give what they gave.
- Rain and snow stay where they are in the world (WEATHER-009).
- Eclipse stays the default shader.
- Accessories with claws, such as Feral Claws, are no claw weapons (BLADES-002).

## 3. Known issues for players

- **Complementary shaders:** ores are hard to see from far away. The weather mod's own haze is not drawn.
- **Eclipse with Voxy:** rain and snow are hard to see in front of the sky and far land.
- **Eclipse at night:** ores beyond the render distance do not glow.
- **Without a shader:** a line in the deep sea where far land begins.
- **Map on a server:** far land comes only while the big map is open, and takes a few minutes.
- **Ten mobs** stay a dot on the map.
- **The lantern** needs the one belt slot.
- **Very wide windows** show the weather a little unevenly.
- **The Skygrazer** of the Upfall did not come in the spawn test.
- **EMI** may still leave out single drops of some mobs.

## 4. Not tested, or without a result

1. **Rain before the sky and far land with Voxy** (WEATHER-012): the change is in the pack, but the pictures of `sky3` show no gain. The cause was read from code and never measured; the test `Drops` for it has not run. The same pictures show the rest working: no rainbow in storms, no black midnight storm, no large blots.
2. Drop pages of 28 horses, donkeys and mules from Icy's are missing (whole-pack run find13all: 73 passed, 1 failed; the Silk Moth passes).
3. The two quests for gun modifiers: checked as files, not played.
4. Memory: `light-all` ran out of memory in the water part with 5 GB, and so did `models` when the voxel pack was switched on; with 8 GB the voxel pack works (`rest`, 19 / 0). The pack holds as much as the published version: 4762 against 4729 MB in a normal world.
5. First person with the shader in the whole pack (run `models`: up to 94 % of the pattern shows through; 11 of 11 pass with a short list).
6. The game on a player's own PC, and judgement by eye and ear.
7. Water in other dimensions, and resource packs as a source of weather effects.
8. The old world: `oldopen` lost none of 13,488 items and kept gear and machines. A filled vault, a filled backpack and an old world on a dedicated server were not tried.

## 5. Notes and files that do not agree

- `additions/v6-find.md` calls all five spawns repaired; four came in a test.
- `additions/v6-mobs.md` says Immersive Lanterns is not in this repository; `mods.lock.json` has it now.
- WEATHER-011: Voxy drew far land without Eclipse because of a define that was added in this brief. The published version did not have it, so the changelog does not call it a repair.
- The brief says "Iron's Arms" and "Doomseeker"; the pack has Iron's Artifice and the Doomspeaker.
