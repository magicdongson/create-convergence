# Decisions: Throwback, classes and combat

Format and rules: `RULES.md`, "Decision log".

| No. | Decision | Status |
|---|---|---|
| TBCLASS-001 | The Nether and the End are open | Active |
| TBCLASS-002 | One mana, held by Iron's Spells | Active |
| TBCLASS-003 | Mage gear works both ways | Active |
| TBCLASS-004 | What counts as ranged | Active |
| TBCLASS-005 | No class menu and no lock | Active |
| TBCLASS-006 | Limits for what adds up | Active |
| TBCLASS-007 | Life steal is real damage and at most 2 health a second | Active |
| TBCLASS-008 | The time a mob cannot be hurt is the game's again | Active |
| TBCLASS-009 | Netherite armor stays as it was | Active |
| TBCLASS-010 | Armor shred stays | Active |
| TBCLASS-011 | Bosses keep the health they have | Active |
| TBCLASS-012 | The three bosses fit Ages II, III and IV | Active |
| TBCLASS-013 | The Hellmuncher's body asks for its head by name | Active |
| TBCLASS-014 | Accessory slots: 1, then 2, then 3 | Active |
| TBCLASS-015 | Throwback's melee weapons, one by one | Active |
| TBCLASS-016 | Beams of swords come with each swing and stop at walls | Active |
| TBCLASS-017 | The weapon models stay as they are | Active |
| TBCLASS-018 | Ammunition chooses itself | Active |

### TBCLASS-001: The Nether and the End are open
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Neither portal waits for the Frightener or the Hellmuncher, for players and for everything else. The rule beside it stays: Throwback's magic missiles do not change worlds. The messages about portals are gone. The world still remembers both kills, because Throwback's wild spawns and Mining Fatigue in its dungeons read them.
- Why: The Nether is Age I and II of `ROUTE.md`, the Frightener Age III. A lock would shut out everybody who is there already.
- Instead of: Setting the two flags in the world: that would also switch on the later spawns at once.
- Where: `classes`: `NetherPortalMixin`, `EndPortalMixin`, `FrightenerDeathMixin`, `HellmuncherDeathMixin`
- To change it: Remove the four from `classes.mixins.json`.

### TBCLASS-002: One mana, held by Iron's Spells
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Throwback's mana is a copy of Iron's, written each tick. What a wand takes from the copy, or an accessory adds to it, goes to Iron's mana at once, 1 for 1. Throwback's own regeneration and both of its displays are off; Iron's bar also shows with a wand in hand.
- Why: Ars Nouveau already shares Iron's mana (`ars_n_spells`). 1 for 1 keeps every tooltip true, and a wand then does about 1 damage per mana, as Iron's first spells do.
- Instead of: Two numbers side by side; a rate of 2, which made wands twice as dear as spells.
- Where: `Mana.java`, `ManaOverlayMixin`, `ManaBarMixin`
- To change it: The rate would go into `Mana.tick`.

### TBCLASS-003: Mage gear works both ways
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Throwback's magic percent becomes Iron's spell power (which Ars reads too) and counts for Thaumaturge's foci. Its Mana Crystals raise Iron's maximum, 20 each. Its regeneration raises Iron's. Its cheaper mana counts for every spell and as vis discount. The other way round, Iron's spell power makes Throwback's wands stronger.
- Why: A mage is a mage in all four mods.
- Instead of: A table of numbers per item: every new item would need a line.
- Where: `Mana.gear`, `Mana.spend`, `Combat.classed`
- To change it: The limits in `Combat`.

### TBCLASS-004: What counts as ranged
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Every projectile of a player that is no spell, and hits by the damage types of `classes:ranged` (guns of Create: Gunsmithing/NTGL, Immersive Engineering, the potato cannon, Iron's Artifice). Throwback's own shots carry the number already and are left out. Melee is the game's own attack damage, so it needs nothing.
- Why: One rule for all mods; a new bow works by itself.
- Instead of: A list of weapons.
- Where: `Combat.classed`, tags in `classes/data.py`
- To change it: The tags.

### TBCLASS-005: No class menu and no lock
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: You are what you wear. Each age has a set of armor for each class with a few percent more of that class: fighter 1% to 3.5% per piece, ranger 2% to 5%. Mages get only what was missing (Ages I and V), their robes already have much.
  Throwback's ruby set gave a fighter 5% per piece; it is merged into the nether ruby set, which now gives 4%, because the Nether opens before Age III.
- Why: `BRIEF-2.md` 4.2 asks for classes without closing anything. Fighter sets already have the best armor, so they get less.
- Instead of: Skill trees or a choice at the start.
- Where: `SETS` in `classes/data.py`
- To change it: The same table.

### TBCLASS-006: Limits for what adds up
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: At most 60% more damage of a class, 35% chance and 2.5 times damage for critical strikes, 50% more damage taken by wounds, 20% life steal.
- Why: Without them a full set of accessories passes the usual weapon of the next age by itself.
- Instead of: Changing each item: later items would break it again.
- Where: constants in `Combat.java`
- To change it: The same constants.

### TBCLASS-007: Life steal is real damage and at most 2 health a second
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: A part of the damage that arrived after armor.
- Why: Throwback counted the damage before armor, and each target of a wide swing: up to full health in one swing in a crowd.
- Instead of: Removing it: it is what sets the blood gold weapons apart.
- Where: `Combat.dealt`
- To change it: `STEAL_SECOND`

### TBCLASS-008: The time a mob cannot be hurt is the game's again
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: 20 ticks after every blow, arrow and spell. Only shots of Throwback's own weapons, whose pellets are meant to hit together, set it to 0.
- Why: Throwback made it shorter for everything: 25% more hits for fast weapons and mobs, two thirds more hits on players in a crowd, and arrows of all mods stacked. The pack's weapons, elites and Better Combat were measured with 20. It could even make the time longer: a harder blow within it reset 15 to 18.
- Instead of: Keeping it and lowering all damage.
- Where: `HurtTimeBeforeMixin`, `HurtTimeAfterMixin`
- To change it: Remove both from the mixin lists.

### TBCLASS-009: Netherite armor stays as it was
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: No 25% more armor for a full set.
- Why: It would have more armor than the sets of Age V.
- Instead of: Throwback's rule, which adds 25%.
- Where: `SilencedMixin`
- To change it: The list of targets there.

### TBCLASS-010: Armor shred stays
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: 10% of the armor per level.
- Why: Measured: 2 of 20 points per level. That is no danger for bosses.
- Instead of: A lower number.
- Where: -
- To change it: -

### TBCLASS-011: Bosses keep the health they have
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Throwback's scaler is off. It multiplied the health of the Wither, the Ender Dragon and its own three each time one came into the world, also after a restart or when its chunk loaded again, and healed it: on hard the Wither went from 300 to 450, then 675. Nothing scales with players.
- Why: "No mob gets more health because the tier rises" (COMBAT-002), and all other bosses of the pack are the same for one or five players.
- Instead of: Scaling once per boss.
- Where: `SilencedMixin`, `Bosses.join`
- To change it: `classes_bosses.json`

### TBCLASS-012: The three bosses fit Ages II, III and IV
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Redstone Golem 300 health, armor 10, hit 13. Frightener 450, 12, 14. Hellmuncher 650, 14, 18. The Golem's wave stops at 16 damage; it had no limit and gave back a fifth of all it had blocked.
- Why: Goal of `EQUIPMENT.md`: 40 to 90 seconds with the usual weapon of the age. Neighbours: Paladin 400/12/15, Dead King 500, Chimera 1000.
- Instead of: The old numbers: armor 14 to 20 in Age II to IV is nearly nothing for a slow weapon and too much for a fast one.
- Where: `BOSSES` in `classes/data.py`, `GolemShockwaveMixin`
- To change it: The same table.

### TBCLASS-013: The Hellmuncher's body asks for its head by name
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Each of the 15 segments looked at all entities within 500 blocks twice a tick, and at each hit. Now it asks the world for the one it hangs on. What a segment takes, the head takes with its armor, without a second roll for a critical strike.
- Why: The old way costs a server a large part of its tick near a mob farm.
- Instead of: Fewer segments; leaving it alone.
- Where: `HellmuncherBodyMixin`, `Bosses.follow`, `Bosses.handOn`
- To change it: -

### TBCLASS-014: Accessory slots: 1, then 2, then 3
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: One from the start, one more with world tier 2, one more with tier 4. They stay with the player.
- Why: Six at once, beside all other curio slots, were more than the rest of an early player's gear.
- Instead of: Slots by crafted items: a second system beside the tiers.
- Where: `Slots.java`, `data/throwback/curios/slots/accessory.json`
- To change it: `TIERS`

### TBCLASS-015: Throwback's melee weapons, one by one
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Each has a way of Better Combat, an age, and damage and speed that fit the usual weapon of that age (`additions/tbclass.md`). The spears may charge, Eviscerator and Seismic Blade spin like longswords in Fight Club. The Soul Tome does 2.5 a shot instead of 4.5.
- Why: Better Combat had no data for any of them. Names alone would have made the Black Cleaver a dagger.
- Instead of: Rules by name in `99zy_better_combat.py`.
- Where: `WEAPONS`, `SPEARS`, `LONGSWORDS`, `SHOTS` in `classes/data.py`
- To change it: The same table. Files of the mod come before the generator's, which leaves out what a mod already has.

### TBCLASS-016: Beams of swords come with each swing and stop at walls
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: Dark Blade and Enchanted Sword send their beam with each blow of Better Combat, and it hits nothing the player cannot see. It also hits what the blade hits, so both do less by themselves (5 and 6.5 damage).
- Why: Better Combat's blows are no swing for the game: measured, no beam came at all. And the beams went through walls.
- Instead of: No beams; beams at full damage through walls.
- Where: `SwordBeamMixin` (only with Better Combat), `Combat.beam`, `Combat.incoming`, tag `classes:swing_beam`
- To change it: The tag.

### TBCLASS-017: The weapon models stay as they are
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: No model of ours. The two models that do not load (`custom/eviscerator`, `custom/revolver`) belong to no item: the Eviscerator draws `custom/frightenersword`, the Big Iron `custom/big_iron`. Blood spear and musket only name a parent that does not exist and have all parts themselves. The one real fault, a sprite the Big Iron's particles ask for, points to the mod's own picture.
- Why: Looked at in the hand, from the front and in the hotbar: all complete, no missing texture. The lines in the log are harmless.
- Instead of: Models of our own.
- Where: `convergence-src/classes/res/assets/minecraft/atlases/blocks.json`
- To change it: -

### TBCLASS-018: Ammunition chooses itself
- Date, status: 2026-12-29, Active
- Decided by: this agent, under the user's words "you choose all choices".
- Choice: A bow, slingshot or gun of Throwback with nothing chosen, or whose choice ran out, takes the first fitting ammunition in the inventory.
- Why: Seven of these weapons did nothing at all in the test, without a word, until Throwback's own key was pressed.
- Instead of: Only telling the player about the key.
- Where: `Ammunition.java`
- To change it: Remove it from the list in `Classes.java`.
