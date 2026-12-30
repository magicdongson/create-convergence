# Decisions: Storage Links and Brass Storage Pipes

Format and rules: `RULES.md`, "Decision log".

| No. | Decision | By | Status |
|---|---|---|---|
| PIPES-001 | The connections of a link stand in its block state, the network does not read them | this agent | Active |
| PIPES-002 | The link is a wooden box in an andesite frame, the pipe runs in channels on its sides | this agent | Active |
| PIPES-003 | Pipes join by themselves, the wrench shuts single sides | this agent | Active |
| PIPES-004 | Two brass sheets and a green glass pane give four pipes | this agent | Active |
| PIPES-005 | Range and number of storages stay as they are | this agent | Active |

### PIPES-001: The connections of a link stand in its block state, the network does not read them
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `storage_link` has six sides with `none`, `port` (ends in the frame) or `through` (runs over the edge into another link or a flat storage). The server sets them. `StorageNetwork.scan` asks the blocks themselves, except for sides of a pipe that were shut.
- Why: Only a server knows whether a block is a storage. A link of an old world has no sides saved and loads as "none"; it works at once, and is redrawn one tick after its chunk loads (`Pipes.loaded`).
- Instead of: Create's connected textures, worked out while drawing: a client cannot tell a storage from another block, and Copycats, contraptions and terrain mods each treat such models differently.
- Where: `brassterminal`: `Pipes.java`, `LinkBlock.java`; test `StoragePipes.old`
- To change it: A new side value needs its parts in `tools/pipes_art.py`.

### PIPES-002: The link is a wooden box in an andesite frame, the pipe runs in channels on its sides
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Still a whole block to stand on and build against. The sides lie two pixels deep, the brass round with the green eye sits on each, and pipes go from it to every connected neighbour. The eye is brighter when the link is connected. Light now passes through the block (it did not before).
- Why: Asked for as a container with a pipe through it. Real depth, and one drawing for each direction, so neighbours meet without a seam. Without light passing, the deeper sides would be black.
- Instead of: Flat pictures with drawn shadows; an open cage with the pipe in the middle, which no longer looks like storage.
- Where: `tools/pipes_art.py` writes the textures, models and blockstates; do not edit those by hand
- To change it: Shades and shapes at the top of that script, then run it.

### PIPES-003: Pipes join by themselves, the wrench shuts single sides
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `storage_pipe` joins links, terminals (not on the screen), pipes and storages. A click with the wrench shuts or opens the side pointed at, sneaking picks the pipe up. A shut side stays shut and shows an iron plug. Pipes can hold water.
- Why: A pipe has no front to turn, but two lines side by side have to be kept apart.
- Instead of: Colours for separate lines, which is more blocks for the same end.
- Where: `PipeBlock.java`
- To change it: `PipeBlock.onWrenched`.

### PIPES-004: Two brass sheets and a green glass pane give four pipes
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Crafting `brassterminal:storage_pipe`: 2 `c:plates/brass`, 1 `minecraft:green_stained_glass_pane` -> 4. At the Engineer's Workbench 2 sheets, a pane and a circuit board -> 8.
- Why: The same age as the link (brass from the heated mixer, sheets from the press) and half its price a block, because a pipe only carries. The circuit board doubles the yield, as it does for the link.
- Instead of: A sequenced assembly or a deployer: too slow for a block that is needed by the dozen.
- Where: `brassterminal/res/data/brassterminal/recipe/storage_pipe.json`, `gen/modules/87b_heavy_industry.py`
- To change it: Those two places; the blueprint only appears once the new `brassterminal.jar` is in the mods folder.

### PIPES-005: Range and number of storages stay as they are
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: 64 blocks from the terminal and 256 storages, settings `range` and `maxInventories`.
- Why: The limits hold the cost of a look at the network, whatever carries it.
- Instead of: A longer range for pipes: an open terminal would then depend on chunks far away.
- Where: `brassterminal-common.toml`
- To change it: The settings.
