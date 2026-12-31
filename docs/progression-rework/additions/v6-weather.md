# Weather: details

Decisions and reasons: `../decisions/v6-weather.md`. "Difference" is the mean difference of two pictures per colour channel, 0 to 255.
All numbers are from test games on the test box, not from play.

## Glass (17)
Inside looking out, with the shader, from 12 blocks to 0.8:

| Glass | Before | After |
|---|---|---|
| Glass | 16 to 8.6 | 12.2 to 13.3 |
| Stained glass | 26 to 1.0 | 11.7 to 19.6 |

- Test `GlassNear`, all kinds (glass, stained, Create, framed blocks and panes, large and mixed windows): 28 of 40 checks failed before, 1 of 44 after (the window seen again from 112 blocks away, see below).
- Corner window of all four kinds with an uneven outline: 18 of 18 checks. In earlier runs one place failed because the player had dropped to the floor and looked at the wall.
- A window that was 112 blocks away comes back with all its 714 faces, with and without our changes; the pictures differ by 0.0 to 1.4. A change for that case was tried and taken out again.
- Windows wider than about 25 blocks are a little uneven, without a hard edge.

## Snow (18)
- Hanging specks at once: deep freeze about 119 soft balls and 12 small squares before, 0.1 after; ice storm 0.0, snow 0.4, clear 0.0. Falling flakes: 849 in snow.
- The large white cloud in front of the camera in the cold was the player's own breath: off in first person, fainter in third (WEATHER-010).

## Shelter (20)
Weather particles in a place, mean at once:

| Place | Rules off | Rules on |
|---|---|---|
| Closed rooms (also glass, slab and framed roofs) and cellar | 0.9 to 4.3 | 0.0 |
| Porch, hurricane / blizzard | not compared | 0.1 / 0.4 |
| Open hall, hurricane / blizzard | not compared | 3.7 / 9.0 |
| Outside, hurricane / blizzard | not compared | 15.9 / 21.5 |

Test `Shelter`: 24 of 38 checks pass with the rules off, 38 of 38 with them on.

- With the shader the haze of a storm also filled closed rooms: the height map without leaves is not sent to a client. Now 14 blocks of clear air in rooms with windows and with a roof of framed glass, in five kinds of weather.
- Specks of snow on the walls and ceilings of rooms, seen in the whole pack with the shader, are gone in the small set of mods. One or two bright dots in the room with the framed roof are of another kind and not looked into.

## World space (21)
0 of up to 2031 particles move along with the player in 24 kinds of weather without the shader, 0 of up to 1981 in 12 kinds with it.

Without the shader, in a monsoon and a blizzard, test `Lands`:
- Field, mountain, hills, valley, forest, overhang, cave, water, snow and Create limestone: 194 to 1918 particles at once near the player, at most 1.8 % of them inside blocks. Deep in the cave and under the overhang 0.0 to 0.2.
- Open: in a blizzard 55 of 519 flakes sink on under the surface of water. Rain does not.
- Render distance 4, 8 and 14: 1479 to 1870 at once, no more after 20 seconds. None is older than its time. Some fly far beyond the loaded land (mostly 115 to 179 blocks, once 575); which kind was not looked into.
- After a leap of 384 blocks none is farther away than 95 blocks.
- Nether and End: no rain or snow. Back home 1672 and 1477 particles, 1758 before.
- Walking under a roof and out again: the clear air grows from 0 to 14 blocks, by 1.1 at most in a tenth of a second.

Where the effects come from: Create: Atmospherics (rain, snow, hail, haze), Living Wind (specks and streaks of wind), Living Horizons (flurries, drifting snow), Eclipse (clouds, fog). Atmospherics takes its season from Serene Seasons, as its log says. Resource packs were not looked into.

## Looks (25)
Difference from clear weather with the shader:

| Kind | Before | After |
|---|---|---|
| Fog | 10.3 | 33.9 |
| Mist | 9.8 | 22.3 |
| Sandstorm | 6.0 | 66.2 |
| Heatwave | 1.4 | 17.4 |
| Scorcher | 2.1 | 35.3 |
| Deep freeze | 6.1 | 12.7 to 21.7 |
| Overcast | 4.5 | 23.1 |
| Cloudy | 4.1 | 10.7 |
| Windy | 0.9 | 6.3 |
| Breeze | 0.5 | 8.7 |

- The heavy storms were 2.8 to 3.9 apart; monsoon, squall and hurricane are now 6.5 or more from their nearest. Storm and thunderstorm are still alike in a picture (3.5).
- Only Eclipse Convergence draws this haze. Complementary would need the same change inside the pack, and those packs stay as they are.
- Storms are dark at noon, but grey, and the ground can be seen.
- Snow layers that appear in rain on cold days are Create: Atmospherics' own rule for frost, not changed here.
- Without the shader nothing was changed: the kinds could be told apart.

## Whole pack with Voxy (sky3)

Known problem: with the shader and Voxy, rain and snow are clear before near blocks but hard to see before the sky and far land. Setting the depth test back (WEATHER-012) did not repair it; the cause is open. Next step: run test `Drops`, which logs the depth test in use with the change off and on.
