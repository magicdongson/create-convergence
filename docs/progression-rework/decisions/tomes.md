# Decisions: the tomes

### TOMES-001: The tomes are books of our own code
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: A small mod `tomes` takes over the right click of `throwback:soul_tome` and `throwback:tidal_tome`. Items, enchantments and attributes stay Throwback's.
- Why: Throwback fires at once from a fixed procedure and takes one durability a shot. Neither the wear nor the animation can be changed by data.
- Instead of: an endless durability by component only, which leaves the shot before the book is open.
- Where: `convergence-src/tomes`
- To change it: take the jar out; Throwback's tomes work as before.

### TOMES-002: No durability at all
- Date, status: 2026-12-29, Active
- Decided by: user ("Remove durability limitations so tomes cannot break through ordinary use")
- Choice: Both tomes lose `max_damage` and `damage`, and leave `#minecraft:enchantable/durability`. A tome from before loses its wear within a second in an inventory; Unbreaking and Mending come back as an enchanted book. Thrift and Conductivity stay, and now fit the Tidal Tome too.
- Why: An enchantment against wear does nothing on a thing that cannot wear.
- Instead of: deleting the old enchantments.
- Where: `Tomes.java`, `TomeItemMixin.java`, `tomes/res/data`
- To change it: the tag `tomes:needs_durability` lists what is given back.

### TOMES-003: What a shot costs and does
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Soul Tome (III): 3 damage every 4 ticks for 3 mana, 6.5 blocks, up to three enemies, the second and third take half, 4 seconds of fire. Tidal Tome (II): 4 damage every 8 ticks for 5 mana, 14 blocks, one enemy, a push, puts out mobs and fire blocks, half more against what water hurts. Both grow with spell power and with the power of their school (fire, ice), and meet its resistance.
- Why: Emerald Wand (II) does 6 for 8 mana, Ruby Wand (III) 7.5 for 8. The tomes stay near one damage a mana, a little worse for the Tidal Tome, which reaches further and never misses. A stream hits every time: the shield of half a second after a hit does not count for it, and is put back afterwards.
- Instead of: what Throwback and `classes` did before. Measured on a husk with a held click: 4.4 damage a second for either tome. Now 14.8 (Soul) and 10.0 (Tidal), at 1 and 0.8 damage a mana.
- Where: `Kind.java`; `SHOTS` in `classes/data.py` no longer names the Soul Tome.
- To change it: the two lines in `Kind.java`.

### TOMES-004: The book opens before it shoots
- Date, status: 2026-12-29, Active
- Decided by: user (the request), this agent (times)
- Choice: 4 ticks to rise and open, then shots in the tome's own rhythm while the key is held, then 8 ticks open and 6 back into the hand. One click is one shot. Another item, death or an open screen closes it. The time of the next shot is kept, so closing and opening again is not faster. Everybody near sees it.
- Why: One number, how far the book has left the hand, moves to and fro. An interruption only turns it around.
- Instead of: a recorded animation, which jumps when it is cut.
- Where: `Casts.java` (server), `client/Books.java`, `client/BookRenderer.java`
- To change it: `OPENING`, `LINGER`, `RISE`, `FALL`.

### TOMES-005: Punchy keeps the hand
- Date, status: 2026-12-29, Active
- Decided by: brief ("join them, do not fight them")
- Choice: The book is the item's own picture. Whoever draws the hand draws the closed book in it, and the book leaves from there. No swing is sent, so no melee animation starts. Better Combat has no attack for a tome and gets none.
- Why: Punchy's licence forbids taking it apart; this needs nothing from its inside. Seen in the game: it draws a copy of the held item as if a body held it, so a tome drawn outside of any body, in first person, is the own hand.
- Instead of: hiding Punchy's hand while casting.
- Where: `client/BookRenderer.java`, `throwback/models/item`
- To change it: `PunchyApi.leaveItemsToMinecraft` as in `handfit`.

### TOMES-006: Six translations at the altars that exist
- Date, status: 2026-12-29, Active
- Decided by: user (the request), this agent (spells and prices)
- Choice: See `additions/tome-conversions.md`. 3 or 4 Arcane Essence each.
- Why: Data does it, and EMI and JEI show these altars already.
- Instead of: a new recipe type, or the Scribe's Table, which has no place for a tome that is used up.
- Where: `gen/modules/76c_tome_conversions.py`
- To change it: there.

### TOMES-007: The foci ask for the research of their parts
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Entry `convergence:tomes` after `convergence:cloth`, `thaumaturge:focus_beam` and `thaumaturge:focus_elemental`.
- Why: A ready-made focus would otherwise hand out Spray, Beam and Frost without learning them.
- Instead of: no research, or the entry for cloth alone.
- Where: the same module.
- To change it: `parents` there.
