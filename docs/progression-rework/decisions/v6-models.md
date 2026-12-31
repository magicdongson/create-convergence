# Decisions: models (sections 12, 13, 15, 16)

### MODELS-001: Bodies stay solid in the shoulder view
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Shoulder Surfing's `adjust_transparency` is off, in the pack's settings file and as the mod's own default. When the camera is right inside the body, the body is still left out.
- Why: With it on, the own body fades down to 15 % whenever the camera is less than 0.3 blocks beside it, and a wall behind the player always pushes it there. The same setting moves the armor of every player and mob, in every view, into the layer for see-through things.
- Instead of: a shader change or a new body renderer. The invisibility effect and other real transparency do not go through this setting.
- Where: `minecraft/config/shouldersurfing-client.toml`; `SolidBodyMixin` in `tetheredcam`
- To change it: Mods > Shoulder Surfing > Player > Transparency, then restart.

### MODELS-002: The open tomes have a mesh of their own
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The same book, picture and movement as before, with every part in a place of its own: covers 0.2 pixels thick and turned outward, 0.06 pixels between the pages and what is next to them. A loose leaf is drawn only while it turns.
- Why: In the game's book the spine lies in one plane with the inner edges of both blocks of pages, and the covers are 0.01 pixels from the pages. On an enchanting table nobody sees it; in a hand the parts flicker through each other.
- Instead of: hiding the spine or the leaves, or a new book design.
- Where: `convergence-src/tomes`, `client/BookMesh.java`
- To change it: `GAP` and `HALF` there.

### MODELS-003: Food bodies are made in the player's game
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Mealtime makes a body for a food when it is first drawn, from the picture that is installed: fruit, jars and bottles are turned round their middle, bowls and plates get their depth, meat and skewers are thick in the middle, slices are thin.
- Why: More than 900 foods from more than 40 authors. Models drawn from their pictures may not be shipped, and any resource pack, Ashen's too, stays the source of the look.
- Instead of: 900 model files, or blocks from other mods as models.
- Where: `convergence-src/mealtime`: `Shape.java` (mesh), `Forms.java` (rules), `res/assets/mealtime/food_forms.json` (what the rules get wrong)
- To change it: a line in `food_forms.json`, also from a resource pack.

### MODELS-004: What is bitten off is never stored
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: The size of a food in a hand follows from how long its holder has been eating, asked at every draw. In a slot the food stays whole. Bowls and bottles whose empty vessel looks the same sink to that vessel's picture; other vessels stay full until the game swaps them.
- Why: Then an interrupted meal, another slot or another food needs no reset, other players look right without a message, and the item itself is never touched.
- Instead of: a stage written on the item.
- Where: `Body.java`, `Food.java`
- To change it: `STEPS` and `bites` in `Body.java`; Options > Accessibility > Bites in Food.

### MODELS-005: Settings: bodies and bites on, the eating animations as they were
- Date, status: 2026-12-30, Active
- Decided by: brief (persistent, in Mealtime's settings, no restart), this agent (defaults)
- Choice: `food_models` ALL, WORLD (flat in slots) or FLAT, and `bites` on or off, beside the old switch. A file that exists gets the two new lines and keeps the rest.
- Why: The old switch is the player's choice and stays off by default.
- Instead of: Turning the old switch on for everybody: it is the player's choice.
- Where: `Mealtime.java`
- To change it: Options > Accessibility, or Mods > Mealtime > Config.

### MODELS-006: The voxel pack is a list, not pictures
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: "Convergence Voxel Items" is a resource pack of its own, off by default. It only says which flat items get which body; Mealtime makes them from the installed pictures. Without Mealtime it does nothing.
- Why: Nothing made from another author's picture may be shipped. Drawn bows, damage and moving pictures work on, because the body replaces a model after the game has chosen it.
- Instead of: 5000 model files.
- Where: `minecraft/resourcepacks/Convergence Voxel Items`
- To change it: the lines in its `voxel_items.json`.

### MODELS-007: Only the nearest food lying about gets a body
- Date, status: 2026-12-30, Active
- Decided by: this agent, after measuring
- Choice: Food in item frames and on the ground shares 9,000 faces a frame, nearest first. What is farther away is drawn flat, and always in a shader pack's shadow pass. Hands and slots are not limited.
- Why: With a shader pack 200 foods on the ground cost 42.4 ms a frame instead of 7.3, and 160 in frames 32.9 instead of 7.8.
- Instead of: a setting that players would have to find first; bodies with fewer faces everywhere.
- Where: `Crowd.java`
- To change it: `FACES` in `Crowd.java`.

### MODELS-008: Diorama and Voxy meet in the save, not in code
- Date, status: 2026-12-31, Active
- Decided by: this agent, after reading both mods and measuring
- Choice: No bridge from Voxy's store to Diorama. Diorama draws the chunks that Voxy World Gen writes; on a server `share-land=generated`.
- Why: Same land, same place, nothing made twice. The map reached 2152 of 2176 far chunks on a server in 260 seconds.
- Instead of: reading Voxy's store, which has no interface, is coarser and changes with each version; asking the server for new land with the map closed, which costs traffic for a map nobody looks at.
- Where: `minecraft/config/diorama-server.properties`
- To change it: `share-land=visited` shares only what players have seen.

### MODELS-009: The End's map opens on the surface
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: In a dimension without light of the sky and without a ceiling, the height of the ground above the head decides between surface and caves. The Nether stays as Diorama means it.
- Why: Diorama took the whole End for a cave, and far land is never drawn on caves.
- Instead of: Taking the End for a dimension with a sky, which would leave its caves without a map of their own.
- Where: `DioramaEndMixin` in `shaderfixes`
- To change it: the two depths in it, 8 blocks to go in and 4 to come out.
