# Models: bodies, tomes, food, voxel items

## 12 See-through bodies
Cause: Shoulder Surfing's `adjust_transparency`. The own body fades when the camera is less than 0.3 blocks beside it, down to 15 %. A wall behind the player pushes the camera there, so it happened in every room and tunnel.
Measured in a checkered room with a wall one block behind the player, how solid Shoulder Surfing draws the body and how much of the pattern comes through:

| look | before | after |
|---|---|---|
| bare, no shader | drawn at 0.15, 64.6 % on average | drawn at 1.00, 0.9 % |
| iron, no shader | 0.15, 57.7 % | 1.00, 3.6 % |
| netherite, no shader | 0.15, 57.6 % | 1.00, 1.3 % |
| bare, shader pack | 0.15, 72.1 % | 1.00, 4.0 % |

What is left "after" are the edges, which move between two pictures, and the shadow on the floor. With the shader pack armor hid the fault, bare skin did not.
Test: area `Bodies` (`-part wall`, `-part armor`), `Models`.

Logs (`testrun/<name>/logs/latest.log`): before: `wall0`, run on purpose with the old setting. After: `wall1` (6 looks, 3 distances from the wall, with and without the shader pack, all at 1.00 and at most 3 % in the middle of the body) and `sets1` (all 37 armor sets, at most 4 %). The numbers in the table are from the older `models1`, whose own check still counted messages, shadows and light thrown back by the walls as holes.
In `armor1` two sets failed with 100 %, Speed Boots and fossil armor: they widen the view, and the test took the walls for the body. With the view held still (`sets1`) they are solid.
Motions: sneaking, swimming, gliding, spinning, bow, shield, eating, sword and riding are solid and drawn at 1.00 (`moves2`). Control `movesold` with the old setting: at a wall 25 to 57 % of the pattern shows in all nine, so the measure finds the fault. In `moves2` 17 of 18 cases without the shader pack show at most 1.2 %. The 12 cases that failed with the shader pack were measured again in the pictures, on patches of the body alone: 1.5 to 4.8 %.
The run itself still reports 3 failures: with the shader pack it counts the soft shadow on the floor as body (12 cases), and swimming at a wall without it reads 12 % with the wrong sign because the legs move; there the head differs by 2 of 255 between the rooms, by 56 with the old setting.
Cosmetic armor, alone and over iron, is drawn at 1.00 with and without the shader pack.

## 13 Tomes
Cause: in the game's book model the spine lies in the plane of the pages' inner edges, the covers are 0.01 pixels from the pages, and the two blocks of pages reach 0.02 pixels into each other. `BookMesh` has the same measures and pictures without shared planes.
The other books and tomes with a JSON model, 55 with the bookshelves, were searched for overlapping faces in one plane: none. Books drawn by a renderer of their own were not searched.
Seen clean: opening, open and closing in first and third person, in the off hand, in another player's hand (`models1`); in inventory slots, in item frames and dropped, with and without the shader pack where there is one (`last1`: `food_inventory`, `food_frames*`, `food_dropped*`).
Test: area `Tomebooks` (`-part looks`), `Models`.

## 16 Food
Rules, first that fits: `food_forms.json`; drinks, bottles, jars, glasses and buckets round; bowls and plates as dishes; skewers thick; slices, steaks, biscuits and the like thin; meat, fish and bread swollen; what stands upright round; the rest swollen.
While eaten: bites from the upper corner, the last one stays until the game takes the item. A bowl or bottle that is left over shows through from the top down.
Settings (`config/mealtime-client.toml`): `food_models` ALL, WORLD, FLAT; `bites`; `enabled` is the old switch and is not touched.
A picture no body can be made of stays flat and is named once in the log.
Test: area `Larder`; `testrun` offline check: 97,240 bodies (935 pictures, 4 forms, 13 stages, 2 ways to go) without a bad face, 0.055 ms each.

Whole pack, from its item list: 937 edible items. 935 have a flat picture and are eaten over time, 2 are canteens drunk at once. The three sandpapers (create:sand_paper, create:red_sand_paper, createaddition:diamond_grit_sandpaper) count as eaten in the code but are not food and stay as they are.
In the game so far, with a short mod list: 262, of which 260 have a body and the 2 sandpapers their own model.

Frame time, median in ms, flat items against bodies. "All" is before the limit of `Crowd.java`:

| on screen | flat | all | limited | shader: flat | all | limited |
|---|---|---|---|---|---|---|
| 90 in slots | 1.56 | 2.54 | 2.41 | 5.30 | 5.48 | 5.42 |
| 262 in slots | 3.47 | 7.91 | 7.27 | 5.66 | 8.61 | 8.22 |
| 160 in frames | 1.72 | 6.85 | 1.87 | 7.82 | 32.91 | 8.20 |
| 200 on the ground | 1.80 | 9.06 | 2.35 | 6.94 | 42.41 | 8.75 |
| 20 on the ground | 0.56 | - | 0.93 | 5.00 | - | 5.15 |

The flat columns are from the later run. Slots are not limited; the small difference there is between two runs.

Eating is the same with and without: six apples, three each way on normal difficulty, always 10 food and 6.4 saturation. In a peaceful world hunger fills up by itself, which had made an earlier comparison differ by one.

## 15 Voxel items
`minecraft/resourcepacks/Convergence Voxel Items`: two text files, no pictures. Needs Mealtime. Off by default.

## 35 Far land on Diorama's map
**How it fits together.** Diorama 0.15.1 (MIT) draws its map from chunks: those the client has near it, those in the save (alone), and those a server with Diorama sends. Its addon interface takes layers and waypoints, not land. Voxy 0.2.16 keeps far land in a store of its own, as blocks in sections of growing size, without an interface for others; Roxy only helps Voxy draw blocks of other mods; Living Horizons and the shader draw the world, not the map. A bridge from Voxy's store to the map would read private code of two mods and give coarser land.
**What joins them** is the save. Voxy World Gen V2 makes real chunks and writes them into the world as it goes; Voxy shows them far away, Diorama reads the same chunks. So both show the same land in the same place, nothing is made twice, and no code is needed between them.

| | alone | on a server |
|---|---|---|
| where the land comes from | the save, read every 60 s | the server's save, over the network |
| when | by itself | while the big map is open |
| measured, chunks 8 to 24 away (2176) | End: all after 170 s, Upfall 1103, Nether 528 (`dim2`) | 136 with the map closed, a third after 160 s and 2152 after 260 s with it open (`net6`) |
| cost | drawn on threads of its own | 943 bytes and 11 ms of a thread of its own on the server for a chunk; at most 500 KB a second for a player |

**Why `net-after3` failed:** not because of the autosave. `net5` counted the server's own region files: all 2176 chunks were finished there after 100 s, and `save-all flush` changed nothing. Diorama asks the server for a list when a player joins, and for what is new only from `MapScreen` (`refreshShared`); the test had never opened the map. The text in `diorama-server.properties` now says so. That file is read by the dedicated server and must be in its config folder.
**Dimensions:** the Upfall opens on the surface with its far land. The Nether opens on the cave the player is in, as Diorama means it; far land is under "Surface". The End always opened on caves, where far land is never drawn, because Diorama takes a place without light of the sky for a cave: fixed by `DioramaEndMixin` in `shaderfixes`, the ground above the head decides there.
**Shader pack:** the map is the same, 0 of 454,371 compared pixels differ (`mapsh1`; its own check failed because the map had grown between the two pictures).
**Without far land** (no Voxy, Roxy, Voxy World Gen): near land, clouds beyond, no error (`bare1`).
**Limits:** land the world generator has not made stays under clouds. Caves are only what each player found. The minimap on a server learns new far land only when the big map was open. Not tested: Pocket Dimension, Outer Lands, Mirror Depth; two players at once; the whole pack; the live server.
`dioramaframed` 0.1.0 has one mixin that does not fit Diorama 0.15.1 (`MapSessionMixin`); it only serves the zoom indoors, which is off.
Tests: `Vista` parts `map`, `mapdims`, `mapbare`, `mapshader`; `VistaNet` with `--server FOLDER --own-server --jar .../diorama-server.properties`.
