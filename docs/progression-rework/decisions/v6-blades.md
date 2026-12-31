# Decisions: blades (claws, spear, Sporecaster, retired guns)

Format and rules: `RULES.md`, "Decision log".

| No. | Decision | Status |
|---|---|---|
| BLADES-001 | One bleeding for the whole pack | Active |
| BLADES-002 | Which weapons are claws, and their numbers | Active |
| BLADES-003 | Marrowmaw and Worldbreaker give the same bleeding | Active |
| BLADES-004 | The Blood Gold Spear is thrown again | Active |
| BLADES-005 | The Sporecaster shoots jungle spores | Active |
| BLADES-006 | Throwback's three guns are retired | Active |
| BLADES-007 | An old gun changes when it is used | Active |
| BLADES-008 | The spear's look is one rule at the item's drawing | Active |
| BLADES-009 | Anyone can pick up a thrown spear | Active |
| BLADES-010 | No recipe for a merged Throwback thing | Active |

### BLADES-001: One bleeding for the whole pack
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Legendary Monsters' Bleeding (`legendary_monsters:bleeding`) is the pack's only bleeding. It takes 0.5 health a second for each strength, through armor, does not wait for the last blow and takes nothing off the next, and names no attacker, so it sets off nothing; World Rules gives the kill to whoever caused it.
- Why: The effect was already given by the Possessed Paladin and the Golden Halbert but never asked the game for a turn, so it did nothing (bytecode of version 2.2.4: no `shouldApplyEffectTickThisTick`). Its own damage would have been 1 to 3 at every tick.
- Instead of: An effect of our own (a second system beside a dead one), or Iron's bleed (only a line of text, no effect).
- Where: `classes/.../Claws.java`, `mixin/BleedingMixin.java`, `mixin/LastHurtAccessor.java`, damage type `classes:bleeding`.
- To change it: `A_SECOND` in `Claws.java`. The effect's description in `nexus/.../en_us.json` names the number.

### BLADES-002: Which weapons are claws, and their numbers
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Five Theri Claws and the Tidal Claws, with chance, length, highest strength and bonus from the table in `additions/v6-blades.md`. A hasty blow wounds in proportion to its damage. Only a player's own melee blow counts, not the Tidal Claws' tentacles or hook.
- Why: These are the only weapons worn as claws. Chance and strength rise with the age; the bonus stays under 20% so that a claw is no better than a sword of its age against foes that cannot bleed.
- Instead of: Also the Mossy Claw (an ingredient, 1 damage), Wincaller Fan, Fiery Jaw and Cataclysm's gauntlets (no claws); Feral Claws, Reaver's Grips and Blazing Grips (accessories, left alone).
- Where: `CLAWS` in `classes/data.py`, which writes `classes_gear.json` and the tag `classes:claws`.
- To change it: Edit the row, run `data.py`, build `classes`. Weapon tooltips follow by themselves.

### BLADES-003: Marrowmaw and Worldbreaker give the same bleeding
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Their bleed mark also gives Bleeding I for 6 seconds. The burst at five marks stays as it was.
- Why: The mark was a third bleeding that no other weapon could see. Now claws hit their marked foes harder.
- Instead of: Replacing the mark: it would change two finished weapons.
- Where: `combine/.../Hits.java`, `mark`.
- To change it: The 120 ticks and the strength in the same place.

### BLADES-004: The Blood Gold Spear is thrown again
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Holding the use key throws it, by Fight Club's own spear flight, for the spear's own 13 damage; it wears by 1, can be picked up and takes Loyalty. The Storm Spear stays a spear that only charges.
- Why: Our own Fight Club data had `right_click: false` for it, on the wrong belief that Fight Club cannot throw another mod's weapon. It can, for iron and better.
- Instead of: A projectile of our own: a second system for what Fight Club does already, with its own ways to lose or double an item.
- Where: `THROWN` in `classes/data.py`; its look in the air and while aiming: `throwbackfit/.../ThrownSpearMixin.java`, `AimedSpearMixin.java`.
- To change it: Move the id from `THROWN` to `SPEARS`.

### BLADES-005: The Sporecaster shoots jungle spores
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Its missile shows `throwback:jungle_spores`.
- Why: The weapon's own model and picture are complete in the mod and in Ashen. The placeholder was the shot: a block of green concrete powder.
- Instead of: A new picture: the mod has a fitting one.
- Where: `throwbackfit/.../SporeMixin.java`.
- To change it: The item named in that file.

### BLADES-006: Throwback's three guns are retired
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Musket, Big Iron and Scattergun, with Musket Balls, Diamond Bullets and AP Rounds, can no longer be got. Iron's Artifice takes their places: Clockwork Rifle, Six Shooter, Blunderbuss and its bullets, at the same chances and prices.
- Why: The task (section 11) asks for it. The successors fit by kind: one long gun of Age III, a six-shot revolver, a scatter gun. The bullets only fit the three guns.
- Instead of: Removing the items from the game: old worlds would lose them. Turning them all by themselves in every chest: hard to follow for the player.
- Where: `throwbackfit/.../Retired.java`, two loot tables, `gen/hidden_items.json`, `gen/modules/85j_throwback.py`, `86_polish.py`.
- To change it: `INTO` in `Retired.java` and the two loot tables.

### BLADES-007: An old gun changes when it is used
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: Using a retired gun gives its successor, keeps its name and returns its enchantments as a book; bullets change one for one. It never shoots.
- Why: Nobody loses anything and nothing can be doubled: one stack in, one stack out.
- Instead of: Copying the enchantments: Throwback's gun enchantments need not fit Iron's guns.
- Where: `Retired.java`, `use`.
- To change it: The same place.

### BLADES-008: The spear's look is one rule at the item's drawing
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: `SpearLookMixin` turns the Blood Gold Spear where Minecraft draws an item, for flight, third person and Fight Club's throwing hand alike. It replaces `ThrownSpearMixin` and `AimedSpearMixin`, which BLADES-004 names under "Where". `handfit` asks Punchy through its public API to leave the hand alone while this spear is aimed.
- Why: Fight Club draws the hand of a throw itself and treats the spear like a flat picture, so it lay across the view.
- Instead of: Switching `punchy_special_poses` off, which would change every other spear too.
- Where: `throwbackfit/.../SpearLookMixin.java`, `handfit/.../HandFit.java`, `OwnLook.java`.
- To change it: The angles in `SpearLookMixin`.

### BLADES-009: Anyone can pick up a thrown spear
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: A Blood Gold Spear that is stuck can be taken by any player, not only by its thrower. With Loyalty it returns to its thrower.
- Why: Fight Club does so for all its spears; one spear with a rule of its own would surprise.
- Instead of: The rule of the vanilla trident, which only its thrower can pick up.
- Where: Fight Club's `CombatProjectile.playerTouch`; nothing of ours. Seen in the test `BladesTwo`.
- To change it: A mixin on that method.

### BLADES-010: No recipe for a merged Throwback thing
- Date, status: 2026-12-31, Active
- Decided by: the lead; which recipe falls under which half, this agent
- Choice: Where the kept item has no equal recipe, the recipe gives the kept item; otherwise it is removed. All 14 were removed: ten cutting recipes Create makes by itself for Throwback's mahogany, since it makes the same ones for Nature's Spirit's, and four of ours that turned slabs of the dungeon and whisperwood blocks back into blocks, which have no source and no kept item.
- Why: Nothing may bring back an item that is out of the item list.
- Instead of: Leaving them, as nobody can get the inputs in a new world. An old world can hold them.
- Where: `gen/modules/85j_throwback.py` and `97d_any_block_any_wood.py`, which now skips every slab or block in `hidden_items.json`.
- To change it: Take out the loop in the first, the `hidden` test in the second.
