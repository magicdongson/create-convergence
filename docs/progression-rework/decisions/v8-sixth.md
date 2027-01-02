# Decisions: the sixth brief

### SIXTH-001: Long weapons are held as their own mod holds them
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: The voxel pack gives Create Weaponry Tinkering's weapons (and every other long weapon) the hand position of their own model. Things that are a block once placed, such as the repeater, stand as that block.
- Why: The voxel pack put all items in the hand with one rule for flat pictures, so a glaive was gripped by its blade. A repeater is a flat picture, and a cube of it looked like nothing.
- Instead of: a list of hand positions for each weapon, which breaks with every new one.
- Where: `mealtime`: `Body.java`, `Stand.java`, `Forms.java`, `Food.java`; `resourcepacks/Convergence Voxel Items/assets/mealtime/voxel_items.json`
- To change it: `voxel_items.json`

### SIXTH-002: What is worn on the head keeps its own model
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: With the voxel pack, goggles, hats and crowns on a head are drawn by their own mod's model.
- Why: The pack made a cutout of them, which floated beside the head.
- Instead of: moving the cutout for each hat.
- Where: `mealtime`: `Body.java`
- To change it: the same place

### SIXTH-003: The moon of an eclipse is measured from the sun that is on screen
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: shaderfixes works out how large and where the sun of the shader pack in use is, and Atmospherics' moon takes the same place and size. Without shaders it takes the sun of the resource pack.
- Why: Every shader style has a sun of its own size; the moon was made for one of them.
- Instead of: one fixed size, which fits one pack.
- Where: `shaderfixes`: `SunPicture.java`, `PackEclipse.java`, `AtmosphericsSunSizeMixin`, `AtmosphericsPackSunMixin`; the changed Eclipse shader
- To change it: `SunPicture.java`

### SIXTH-004: Furnaces are a page of Nexus, with their own menu behind it
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: Furnace, Blast Furnace, Smoker, those of other mods and the cooking pot open in Nexus. The station's own menu stays open behind the page and does the work.
- Why: So fuel, hoppers, experience and the rules of each mod stay as they are, and nothing can be made that the block would not make.
- Instead of: a furnace of Nexus' own, which would have to copy every mod's rules.
- Where: `nexus`: `module/StationModule.java`, `client/page/StationPage.java`
- To change it: the list of menus at the top of `StationModule.java`

### SIXTH-005: One text for each enchantment
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: Where another mod already writes an enchantment's text below it, Nexus adds nothing. A text with that mod's own numbers wins.
- Why: Fight Club writes its text always, Nexus with Shift: Skewer stood there twice.
- Instead of: switching the texts off in one mod, which leaves others without any.
- Where: `nexus`: `client/Descriptions.java`
- To change it: the same place

### SIXTH-006: A zebra's stripes come from its own number
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: 72 patterns, 24 for each species, chosen by the animal's UUID.
- Why: Nothing has to be saved or sent, and a zebra looks the same for everybody and after a restart.
- Instead of: drawing stripes in the game for each animal: one texture each costs memory.
- Where: `zebras`: `art.py`, `Zebras.java`, `ZebraRenderer.java`
- To change it: the number of patterns in `art.py`

### SIXTH-007: Boss waypoints hide beyond 200 blocks
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: The waypoint is only not drawn while you are farther away or in another dimension, and comes back when you return.
- Why: The coordinates stay in the chat, and a boss that is still alive is found again.
- Instead of: deleting the waypoint, after which a boss you ran from is lost.
- Where: `heralds`: `client/Spots.java`
- To change it: `waypointDistance` in `heralds-client.toml`, 0 for always

### SIXTH-008: The bar next to the recipe window can be dragged
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: Take it at its grip. It stays inside the window at every GUI size; the place is kept as a share of the screen.
- Why: A place in pixels would be outside after changing the GUI size.
- Instead of: a setting with numbers.
- Where: `nexus`: `client/Bar.java`, `client/ClientConfig.java`
- To change it: the grip, or `nexus-client.toml`

### SIXTH-009: Locks wear the theme of Nexus
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: Chains and locks exist once for each of Nexus' themes.
- Why: The old ones had one colour for all.
- Instead of: tinting one picture, which loses the metal.
- Where: `nexus`: `client/Chains.java`; pictures from `tools/lock_art.py`
- To change it: `tools/lock_art.py`

### SIXTH-010: Switchup selects a tool slot instead of emptying it
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: The best tool is looked for in Nexus' tool slots and in the backpack. One in a slot is only selected; with equal tools the slot wins. Three seconds after you stop, the old choice comes back unless you chose something else.
- Why: Moving tools out of their slots would put them in the wrong ones.
- Instead of: only the backpack, as before.
- Where: `packpolish`: `MoreAugments.java`
- To change it: `MoreAugments.java`

### SIXTH-011: Every molten metal becomes an ingot again
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: 100 mB and Create Weaponry's ingot pattern make one ingot. Only the 19 metals without such a recipe got one.
- Why: One ingot melts to 100 mB, so nothing is won or lost on the way round.
- Instead of: 900 mB blocks as well: nine ingots make one.
- Where: `gen/modules/85f_casting.py`, `85h_alloying.py`
- To change it: the list of metals there

### SIXTH-012: Far land trusts the real land
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: When a chunk really exists, its empty air also clears what Voxy SeedGen had guessed there. Guesses never overwrite real land.
- Why: SeedGen guesses trees from the seed. Voxy skips empty sections, so a guessed treetop above the real land stayed in the sky for good.
- Instead of: turning SeedGen off, and with it the far land you have not visited.
- Where: `shaderfixes`: `FarAir.java`, `VoxyRawIngestMixin`, `VoxyAirMixin`, `SeedGenRealMixin`
- To change it: the same place

### SIXTH-013: AstemirLib asks for the depth format every time
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: The library behind Archie's Dinosaurs' blasts remembered the depth format of the screen; now it looks each time.
- Why: Another mod adds a stencil later. The formats then differ, the driver refuses the copy (error 0x502 at `blitDepth`, as in the AMD player's log) and the blasts are drawn without a scene.
- Instead of: switching its effects off on AMD.
- Where: `shaderfixes`: `AstemirDepthFormatMixin`
- To change it: remove the mixin if the library does it itself

### SIXTH-014: Frost also grows along the cut edge of a pane
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: Where a slab, stairs or a framed shape cut a pane, the edge gets the same frost as the border of a window.
- Why: The neighbours were frosted and the edge was not, which looked like an opaque strip along the wood.
- Instead of: frost over the whole cut pane.
- Where: `builderlinks`: `Films.java`, `ThinQuads.java`, `Glass.java`, `Windows.java`, `CutFace.java`, `WeatherShapeMixin`, `WeatherCutMixin`, `WeatherEdgesMixin`
- To change it: `FROST` in `Films.java`

### SIXTH-015: Voxy saves a piece of land before it puts it away
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: A piece of far land that was changed while it waited to be saved is taken back at the moment Voxy would put it away, and saved first.
- Why: Voxy stops there with "Section freed while marked as dirty" and keeps its lock. Every thread that wants land then waits, and the game stands still when the chunks are built anew. SIXTH-012 touches the coarse land often enough that two of our own test runs froze.
- Instead of: undoing SIXTH-012, or catching the error, which would lose the change.
- Where: `shaderfixes`: `VoxyUnloadMixin`, `VoxySectionAccess`; the test is `B6Far`, part `rush`
- To change it: remove the mixin if Voxy does it itself

### SIXTH-016: The cloud deck is at most white
- Date, status: 2027-01-01, Active
- Decided by: this agent
- Choice: The light of Atmospherics' cloud deck is held at white, with its hue kept.
- Why: In fog by day it became 1.009. A corner's colour is one byte, so 257 was written as 1, and the whole deck was black from above.
- Instead of: hiding the deck, or making all clouds darker.
- Where: `shaderfixes`: `AtmosphericsDeckLightMixin`; the test is `B6Clouds`
- To change it: remove the mixin if Atmospherics does it itself
