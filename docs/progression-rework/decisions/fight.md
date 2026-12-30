# Decisions: fights (v5)

### FIGHT-001: A creature remembers who poisoned it, set it on fire or froze it
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: every effect, the fire and the frost on a creature keep the player who caused them, in the creature's saved data. When it dies of one, the death names that player: experience, loot, counters, advancements, quests, boss bags and world tiers follow from that by themselves. The type of the damage stays.
- Why: vanilla poison, wither and fire and the effects of about a dozen mods hurt without naming anyone. The game forgets the last hit after five seconds, so a slow death counted for nobody.
- Instead of: a list of effects (new ones would be missing), or a longer memory of the last hit (then a fall or a lava lake a minute later would count too).
- Where: `convergence-src/worldrules`, `Blame.java` and the `Blame*` mixins. Test: `nexustest`, `DotKills`.
- To change it: take the `Blame*` names out of `worldrules.mixins.json` and the line out of `WorldRules.java`.

### FIGHT-002: Whose work an effect is, when the mod does not say
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: World Rules knows whose turn it is (which entity ticks, who hits whom, which effect acts). An effect without a named source belongs to that one, and through an arrow, cloud, pet or summon to its owner. What a creature gets in its own turn is nobody's.
- Why: many mods call the short form that names nobody, from an arrow's flight, a hit or a click.
- Instead of: a patch for each mod.
- Where: `Blame.begin`, `Blame.now`.
- To change it: there.

### FIGHT-003: Only the death names the player, not each bit of damage
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: a tick of poison still has no attacker. A pet's or summon's kill gives its owner experience and loot, and the kill itself stays the animal's, as with its bites.
- Why: with an attacker in each tick, everything that acts when a player hits (life steal, combos, on-hit effects, anger) would act several times a second.
- Instead of: new damage sources for each effect.
- Where: `Blame.death`. Boss Bags asks `Blame.player` for the share in a boss's bag.
- To change it: there.

### FIGHT-004: First person stays, the view over the shoulder is one more step of F5
- Date, status: 2026-12-29, Active
- Decided by: this agent (first person as the default is from the request)
- Choice: Shoulder Surfing starts in first person and remembers what the player chose last with F5. The body turns to the crosshair with every attack, not only when something is under it.
- Why: with its own default a new player would start over the shoulder: a whole-pack run without a settings file did just that. So the pack ships the file, and our Freecam mod changes the default inside the mod too, for a start without the file. Better Combat hits in the direction of the body, so a blow with nothing under the crosshair would go sideways.
- Instead of: turning the other views off, or locking the camera to the body. Its switch to first person in narrow places stays off: tried, and it already jumped with one wall behind the player. Instead the body is hidden when the camera is nearer than 0.6 blocks (the mod: 0.45), as in a passage one block wide.
- Where: `minecraft/config/shouldersurfing-client.toml`, `convergence-src/tetheredcam`, `mixin/ship/FirstPersonMixin.java`.
- To change it: there, or in the game under Mods, Shoulder Surfing.

### FIGHT-005: Its keys are ALT with left, right, Home, End, Page Up, Page Down and F5
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: ALT + left and right, Page Up and Page Down move the camera, ALT + Home and End bring it nearer or further, ALT + F5 changes the shoulder. Free look and the other twelve start without a key.
- Why: its own keys (arrows, U, Left Alt) belong to horses, Create: Thaumaturgy, Create and Iron's Spells here. ALT with up and down goes through JEI's last searches. Free look is held down, and no key is free for that.
- Instead of: taking keys from other mods.
- Where: `minecraft/config/nexus-default-keys.txt`, `KEYBINDS.md`.
- To change it: there.

### FIGHT-006: Swings, spells and Freecam in the view over the shoulder
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: our Freecam mod is also a plugin of Shoulder Surfing. While a Better Combat swing runs, an Iron's spell is cast, a key that casts is down or a gun aims, the body looks to the crosshair. Freecam pauses the view and gives it back after the flight.
- Why: Shoulder Surfing only watches the attack and use keys, and it takes the mouse away from the free camera.
- Instead of: a mod of its own for three small things.
- Where: `convergence-src/tetheredcam`, `Shoulder.java` and `Freecam.java`. Test: `nexustest`, `OverShoulder`.
- To change it: the key names are in `Shoulder.AIMS`.

### FIGHT-007: The view over the shoulder knows Sable's ships
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: the camera stops at a ship's walls. On a seat of a ship F5 goes through Sable's two ship views as before, and the shoulder comes after them.
- Why: this version of Shoulder Surfing searches for walls by itself and looked straight through ships, and Sable's own patch for it is for an older version. It also knows three views only: Sable's could not be reached, and setting one would have ended the game.
- Instead of: keeping the view off ships.
- Where: `convergence-src/tetheredcam`, `Ships.java` and `mixin/ship`.
- To change it: remove the names from `tetheredcam.ship.mixins.json`.

### FIGHT-008: Aiming over the shoulder works on ships
- Date, status: 2026-12-30, Active
- Decided by: lead
- Choice: a ship's block under the crosshair counts where it is seen, for the crosshair, for the turn of the body and for how far mobs are looked for.
- Why: Sable keeps ships millions of blocks away and names that place. The body turned to it, and each picture searched a box of 18 million blocks and wrote an error to the log.
- Instead of: keeping the view off ships.
- Where: `convergence-src/tetheredcam`, `Ships.inWorld`, `ShipPickMixin`, `ShipCrosshairMixin`, `ShipAimMixin`. Test: `nexustest`, `OverShoulder`.
- To change it: remove the names from `tetheredcam.ship.mixins.json`.
