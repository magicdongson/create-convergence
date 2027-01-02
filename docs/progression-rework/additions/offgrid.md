# Offgrid: does it fit into the pack?

**Verdict: add Offgrid 2.0.0 as it is, on both sides, with its own settings.** Later found: it refused Create's funnels, Redstone Links and some other blocks, 71 block items in all; fixed beside it (QA-056). The condition: the pictures with the shader in the whole pack must be looked at first (see "What only the whole pack can show").

Offgrid is all rights reserved: its jar is fetched like the others and nothing of it is copied.

## What a player gets
Building stays free: no recipe, no quest gate, no item.

| Feature | In survival, with the game's own clicks |
|---|---|
| Small things on slabs and stairs | Torch, lantern, button, pot, candle, lever, pressure plate and skull stand on the slab, not half a block above it; also on Terrain Slabs. 26 of 32 pairs stood off the grid. The rest were on fences, where the normal place is right, and one pressure plate that does not fit on a step |
| Several things in one block | Five buttons on the five sides of one hole |
| Two kinds of slab in one block | Any two vanilla or Terrain Slabs. Breaking one half leaves the other |
| Panes, bars, fences, walls, chains in slabs, stairs, trapdoors | Also Create's brass bars and FramedBlocks' framed pane; also in Terrain Slabs. In trapdoors only the fence, the brass bars and the framed pane were seen |
| Carpet and snow | Lie on the lower step of stairs and on slabs |
| Paintings and item frames | On floors, under ceilings and on slabs |

## Beside our other mods

| With | Result |
|---|---|
| Terrain Slabs | Mixes, holds panes, carries small things and snow |
| FramedBlocks, Copycats | Their slabs do not mix with others: they are set on top as before. Nothing breaks |
| Create | Drills, deployers, pistons, bearings (turned 0, 90 and 180 degrees) and glued plates carry everything along. Deployers place exactly as they do without Offgrid |
| Sable ships | Three flights with everything on board, set down unchanged |
| `builderlinks` | The wrench cuts a pane that stands in a slab, but only its own side. Between two panes in slabs the neighbour keeps its arm; click that one too |
| `wrenchmore`, Create's wrench | Nothing lost or doubled |
| Light | A torch on a slab lights as before, also after the world is opened again |
| Diorama | Two kinds of slab in one block are plain grey on the map. Everything else keeps its colour |

## Nothing doubled, nothing lost
Every thing in the world, in Offgrid's own places, on the ground and in the bag was counted before and after: placing, breaking a half, breaking what other things stand on, pistons (nine strokes, some cut short), slabs pushed into each other, two explosions without drop decay, drills, deployers, water, bearing, ship, a chunk border, closing and opening the world. **No count changed in any run.** Server and client saw the same blocks each time.

The one failed check of the `edge` part, "the chunks were unloaded", fails without Offgrid too: the game keeps those chunks loaded. So unloading alone is not shown; closing and opening the world is.

## Speed
One run without and one with Offgrid, on copies of the same world, in a small game of 24 and 25 mods, no shader, no other game open. A second pair was cut short because the computer ran out of memory. So this shows that there is no large cost; it cannot show a small one.

| Same place, ms where not said | Without | With |
|---|---|---|
| Frame, four directions, median | 0.40 to 0.43 | 0.41 to 0.43 |
| Frame, slowest 1% begin at | 1.06 to 1.32 | 1.40 to 1.48 |
| Tick, median and slowest 5% | 1.17 and 1.52 | 1.20 and 1.59 |
| New land, per chunk, three places | 66.5, 48.3, 67.6 | 64.0, 43.8, 56.5 |
| Memory after the start and at the end, MB | 1865 and 1888 | 1863 and 1900 |
| Start of the game, s | 60 | 60 |
| Setting one torch on a full block, 1600 times | 0.07 | 0.18 |
| Setting one torch on a slab, 1600 times | not possible | 0.34 |

The slowest 1% of the frames got about 0.3 ms longer in three of four directions and 0.16 in the fourth. That may be real or chance.

**Not measured:** the time to build chunks, because the test's own wait of 150 ms hid it, and the cost of drawing 1600 torches on slabs, because fallen torches of the first half lay there too. Both are corrected in `OgPerf`, but it has not run since.

## If it is ever taken out again
Blocks of two kinds of slab and everything that shares a block are lost, because only Offgrid knows them. Things that stand alone off the grid go back to the middle of their block. This is read from its files, not tried. Make a backup first.

## Found on the way, not Offgrid's
Sable 2.0.7 stops the server when a ship is set down in the same moment it was taken off: "Sub-level assembly attempted inside plot of already removed sub-level". It happens with and without Offgrid, when the test does both within a tick or two. With 2.5 seconds between it never happened. Whether a player can be that fast was not tried.

## What only the whole pack can show
- **The shader.** In the small games every solid block was invisible with the shader, with and without Offgrid, so those pictures say nothing about Offgrid.
- Speed in the whole pack, and with the shader.
- Voxy: by its files a block of two kinds of slab has no model without its data, so it may be a hole in far land. Voxy does not run in a hidden test window; look at it in a normal game.
- `Shelves`, `Copies`, `Frost`, `Hands`, `KitchenByHand` and `ToolBody` with the three new mods. Done in the whole pack already: `Weapons`, all 405 in two runs, no failure (the first run ended at its time limit after 349, the second began at 250), and `WrenchAll`, 8 of 8.

Tests: `Offgrid` (`--part` with a list of its parts), `OgPerf` with `og_perf.py`, and `Together`, which plays several tests in one game (compiled, not run yet).
