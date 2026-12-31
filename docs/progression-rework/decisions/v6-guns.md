# Decisions: combined guns, recoil, rockets (brief 4)

### GUNS-001: The guns use Iron's Artifice's modifier menu
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Fusillade, Doomspeaker and Horizon open the modifier menu of Iron's Artifice with the same key, and keep their modifiers in the same item component. Small mixins in `combine` let its container accept our guns.
- Why: The menu, the key and the items exist already. A second system would be the same thing twice.
- Instead of: A menu of our own; the attachment screen of Create: Gunsmithing, which only knows guns with ammunition of its library.
- Where: combine/mixin/GunContainerMixin, GunMenuPacketMixin, GunMenuKeyMixin, Mods.java
- To change it: Remove the three mixins from combine.mixins.json; the slots are gone, what is fitted stays in the item.

### GUNS-002: 3, 4 and 5 slots, one modifier of each group
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Fusillade 3 slots, Doomspeaker 4, Horizon 5. Modifiers belong to groups (powder, core, tip, trigger, feed, oil, stock, sight, muzzle), and a gun takes one of each group.
- Why: Iron's Artifice gives its guns 5 to 7 slots, but those need ammunition and reloading. Fewer slots make a choice, and more of them reward the next step.
- Instead of: The same number for all; slots that must be unlocked.
- Where: combine/res/gun_modifiers.json
- To change it: `slots` and `group` in that file.

### GUNS-003: Own numbers and firm limits
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Each modifier has a number of its own for our guns, close to its effect in its own mod. Together they give at most 30% faster fire, 30% more damage a second while firing, 50% more shots before the heat and a 20% shorter pause. `tools/gun_table.py` tries every allowed set and fails when a full gun reaches the next bare one.
- Why: Hair Trigger gives 50% in Iron's Artifice and Overcharged Powder comes on top; without ammunition as a brake that would skip a tier.
- Instead of: The original numbers; no limit.
- Where: combine/res/gun_modifiers.json (`caps`), Mods.Stats, tools/gun_table.py
- To change it: `caps`, then run tools/gun_table.py.

### GUNS-004: What does not fit
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Not taken: Bloodletting Tip, Soulfire Coin, Chain Shot, Hook Shot, Breaching Shell, Wind Chamber, Spiral Tip, Antigravity Powder, Scattershot, Mechanical Repeater, bayonets, and the attachments that rebuild one gun of Create: Gunsmithing.
- Why: They change ammunition, bullet drop, reloading or a melee attack that our guns do not have, or bleeding, which has rules of its own.
- Instead of: Accepting them without an effect.
- Where: combine/res/gun_modifiers.json
- To change it: Add a line there.

### GUNS-005: Joining guns loses no modifier
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Modifiers and attachments inside the guns that go into a combined gun move into the new one as far as they fit. The rest goes to the player who first holds the new gun.
- Why: They were lost without a word before.
- Instead of: Dropping them at the crafters, which a machine would leave on the floor.
- Where: Mods.carry, FusedGun.inventoryTick
- To change it: Mods.carry

### GUNS-006: Recoil moves the picture, not the aim
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Each shot throws the view by an amount of its gun, never more than 4 degrees, and it comes back by itself. In third person 30% of it is left. Both are settings in config/combine-client.toml and in the mod's settings screen; the game's own Damage Tilt setting counts too.
- Why: COMBINE already promised that aiming stays exact. The server knows nothing of it, so no setting changes a hit.
- Instead of: Turning the player, as Iron's Artifice does: these guns fire five times a second, and that would only be work for the hand.
- Where: client/Recoil.java, `kick` in gun_modifiers.json
- To change it: Those numbers.

### GUNS-007: Rockets show the blast of their radius
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: Blasts of the gun library (Create: Gunsmithing's rocket launcher and grenades) show the big explosion with fire and smoke from radius 2 on, and are told to players within 192 blocks instead of 64.
- Why: The client got every blast as one that breaks no blocks and drew a single small puff for radius 4. No texture was missing.
- Instead of: New textures; own explosion entity.
- Where: combine/mixin/NtglBlastMixin, NtglBlastRangeMixin
- To change it: Those two files.

### GUNS-008: A heavier voice reaches further
- Date, status: 2026-12-30, Active
- Decided by: this agent (Guns)
- Choice: New shot sounds for the three guns and one for the suppressor. Fusillade is heard 18 blocks away, Doomspeaker 22, Horizon 26, special shots up to 27, suppressed shots 16 at half volume.
- Why: All three had the same volume and the same short bang.
- Instead of: Samples; louder files.
- Where: combine/tools/sounds.py, FusedGun.fire
- To change it: The volumes in FusedGun.fire.

### GUNS-009: A gun with modifiers is no repair material
- Date, status: 2026-12-31, Active
- Decided by: this agent (Guns)
- Choice: Anvil, grindstone and crafting grid refuse a combined gun as the second one while modifiers are fitted in it.
- Why: They would be destroyed without a word.
- Instead of: Handing them out, which a machine would do on the floor.
- Where: Mods.anvil, Mods.grindstone, FusedGun.isRepairable
- To change it: Those three.

### GUNS-010: Guns start in the mode their author put first
- Date, status: 2026-12-31, Active
- Decided by: this agent (Guns)
- Choice: The gun library's lists are read in the order they were written.
- Why: Lithium's tag map turned them around, so a new rocket launcher fired four rockets at once.
- Instead of: Switching off Lithium's `alloc.nbt`, which would cost speed everywhere.
- Where: combine/mixin/NtglOrderMixin
- To change it: That file.
- **The effects check mends the ground first.** In the first joined run "pushes" and "pulls" failed because the foes stood in the crater that the rockets of the part before had made (they really go off since the fire mode fix). The test now puts the ground back and checks that it is level, waits for twenty shots and not for a time, and prints how many were fired. The foe of the "jumps" check stands 4.9 blocks aside instead of 3.8: still within the five blocks of a jump, but a stray pellet of a scatter blast no longer reaches it. No gun was changed.
