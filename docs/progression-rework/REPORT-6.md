# Sixth brief: what was done

State of 1 January 2027. The brief is in `BRIEF-6.md`, every choice with its reason in `decisions/v8-sixth.md`, what players read in `CHANGELOG.md`. It is published with the update of 1 January 2027, evening.

**Words used here.** *Tested*: seen or measured in a running game on the test box. *Partly*: some of it. *Not verified*: built, but nobody has seen it work.

| # | Asked for | State | Cause | Changed |
|---|---|---|---|---|
| 1 | Weapons held by the grip, better small blocks | Tested in every view | The voxel pack put all items in the hand with one rule for flat pictures | `mealtime` |
| 2 | Goggles on the head | Tested | The pack made a cutout of what is worn | `mealtime` |
| 3 | Eclipse moon and sun | Tested without shaders and with Complementary Unbound, Complementary Reimagined, Eclipse, and the unchanged Eclipse | The moon was made for one sun size | `shaderfixes`, Eclipse Convergence shader |
| 4 | Furnaces in Nexus | Tested: 11 kinds of furnace and station open as a page, and fuel, smelting, experience, hoppers and shift-clicks work | They were only painted in its look | `nexus` |
| 5 | Doubled enchantment texts | Tested: no enchantment of the whole pack is explained twice | Fight Club and L2Core write the text, and Nexus wrote it again | `nexus` |
| 6 | Black clouds from above | Tested in fog, mist, clear, cloudy, overcast and thunderstorm, fog and cloudy also at dawn, dusk and night; fog and thunderstorm also with Complementary Unbound and Eclipse | In fog by day Atmospherics' second cloud layer was lit a little over white (1.009). A colour is one byte, so 257 was written as 1, almost black | `shaderfixes` |
| 7 | Zebras, world tiers in the quest book | Zebras tested, 72 patterns among 900 animals. Page tested | One picture for each species | `zebras`, quest book |
| 8 | Waypoints beyond 200 blocks | Tested at the border, in another dimension, after joining again and with several bosses | Nothing hid them | `heralds` |
| 9 | Blasts on AMD | Tested with Linux' own driver (Mesa) on the box's processor. **Not seen on a real AMD card** | AstemirLib remembered an old depth format, so the driver refused the copy | `shaderfixes` |
| 10 | Movable bar | Tested at every GUI size | - | `nexus` |
| 11 | Framed glass | Tested on NVIDIA. The last change, at the edge beside stairs, was not run again on Mesa | The frost is drawn along the borders of a window only, not where a shape cuts the pane | `builderlinks` |
| 12 | Lock theme, Switchup | Tested | Locks had one colour; Switchup knew the backpack only | `nexus`, `packpolish` |
| 13 | Ingot recipes | Tested, 26 molten metals. 19 recipes are new | Only the metals of Create Weaponry had them | data of `convergence` |
| + | Floating land far away | Tested: no floating pieces in 1,026 real chunks. With the old version 4,096 guessed treetops stayed in one chunk, with the new one none | Voxy SeedGen guesses trees from the seed, and Voxy never took the empty air of the real land | `shaderfixes` |

## The blasts on AMD

The AMD player's log has one line that fits: `OpenGL error at blitDepth: 0x502`, at the first effect of Archie's Dinosaurs. The test copies the depth as the library does, three times: at the start, after another mod has added a stencil to the screen's framebuffer, and after that framebuffer was made anew.

| Driver | Before | After |
|---|---|---|
| Mesa | right, refused (0x502), refused | right, right, right |
| NVIDIA | right, refused (0x502), refused | right, right, right |
| Mesa with the Eclipse shader | right, right, right | right, right, right |

So it also happened on NVIDIA. Besides, all 40 blast and flash particles of the whole pack were drawn with the Mesa driver, and each could be seen.

## A freeze we found on the way

Two of our own test runs stood still for good. Voxy can put a piece of land away in the moment somebody changes it. It then stops with "Section freed while marked as dirty" and never gives its lock back. The new fix for floating land changes land more often, so it met this. The published version does not have that fix. `shaderfixes` now takes the piece back and lets Voxy save it first.

The test lets six threads take, change and let go the same two pieces for 40 seconds while a seventh saves them.

| `shaderfixes` | Pieces taken | That moment met | Threads stuck |
|---|---|---|---|
| without this fix | 52,103, then it stood still | 1 | 6 |
| with it | 98,585,106 | 1,802 | 0 |

## Limits

- Floating pieces that a single-player world has already saved go only when the chunk is loaded again.
- On Mesa without a graphics card the Eclipse shader draws glowing squares in snow and rain. The unchanged Eclipse does the same, and no player has reported it on a real card.
- No text exists for three enchantments: Reactive (Ars Nouveau), Conductivity and Thrift (Throwback). They show their name only.
- The black clouds were looked for in the Overworld only.
- No run had several players at once. The furnaces ran with the game's own built-in server, not with a separate one.
- Better Combat shows no weapon for two hands in the left hand. That is its own rule.
