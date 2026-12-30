# Decisions: Throwback's materials, world and installer

Format and rules: `RULES.md`, "Decision log". The lead's frame is `ADDITIONS.md`, "Throwback: the lead's decisions", 5 to 10. All of 2026-12-29.

### TBWORLD-001: Four things merge, two get new names
- Date, status: 2026-12-29, Active
- Decided by: lead (ruby, mahogany, bandage), this agent (reptile meat, limestone, basalt)
- Choice: ruby, mahogany, bandage and reptile meat become the pack's own. Limestone stays and is called Ochre Limestone, polished basalt is called Honed Basalt.
- Why: seen side by side, Create's limestone is pale grey and Throwback's deep orange; its fossil and thunderstone blocks are painted on the orange.
- Instead of: merging limestone (grey caves with orange ores in them).
- Where: `85j_throwback.py`, `Merged.java`, `additions/tbworld.md`
- To change it: the `merged` table in the module and in `Merged.java`, and `hidden_items.json`

### TBWORLD-002: Blood gold and fossils stay
- Date, status: 2026-12-29, Active
- Decided by: this agent, within lead's decision 5
- Choice: both through Create: blood gold by heated mixer in Age IV, with recipes for the seven armor pieces that had none and a Blood Rune as use outside its gear; fossils by crushing, washing and pressing in Age II.
- Why: each is the reason to go back to one boss or one cave.
- Instead of: hiding them, which would leave the Hellmuncher and the desert caves without a use.
- Where: `85j_throwback.py`
- To change it: the same file

### TBWORLD-003: World data in a mod of its own
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `throwbackfit` holds code, world, loot and names; the generator holds recipes. It requires Throwback.
- Why: the requirement makes NeoForge stop with a clear sentence when the hand-made download is missing, and the day Throwback leaves the pack one jar and one module go with it.
- Instead of: more files in `convergence-1.0.0.jar`, which would crash or go quiet without Throwback.
- Where: `convergence-src/throwbackfit`, `.gitignore`
- To change it: nothing else depends on it

### TBWORLD-004: Finds are rare, and move by swapping
- Date, status: 2026-12-29, Active
- Decided by: user ("rare", "Integrate some loot items into other loot pools"), numbers by this agent
- Choice: the rates in `additions/tbworld.md`. In other structures a find replaces an ordinary stack.
- Why: "without more loot in total" cannot be kept by adding tables.
- Instead of: `neoforge:add_table`, which only adds.
- Where: `throwbackfit/res/data`, `SwapModifier.java`
- To change it: the `chance` of each file in `loot_modifiers`, `rarity_filter` of each placed feature

### TBWORLD-005: A life crystal is a heart container
- Date, status: 2026-12-29, Active
- Decided by: user (rare, same look), lead (same limit), this agent (how)
- Choice: it adds to the health that Legendary Survival Overhaul stores. No trade sells one.
- Why: two counters side by side would allow 20 extra hearts, and a cleric sold three a day.
- Instead of: lowering Throwback's own limit of 40, which would still add to the other mod's.
- Where: `Hearts.java`, `LifeCrystalMixin.java`, `ThrowbackFit.java`
- To change it: `Maximum Additional Health` in that mod's config rules both

### TBWORLD-006: Nobody downloads Throwback for the player
- Date, status: 2026-12-29, Active
- Decided by: lead (by hand for everybody), this agent (how)
- Choice: open the page, wait, find by size and SHA-1, copy. Exit code 3 means "only this is missing".
- Why: the author allows downloads only on CurseForge.
- Instead of: moving the file (the download is the player's), asking for Enter (the command often comes through a pipe and has no keyboard).
- Where: `tools/`, `install.ps1`, `install.sh`; test `tools/test_by_hand.py`
- To change it: the entry's `"manual"` in `mods.lock.json`

### TBWORLD-007: Three of its seven events for every entity are cut short
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: mana only for players, the glow of dropped bags off (it never worked), the worms' rule without building a tag each time. The other four return after one or two comparisons and stay.
- Why: measured, see `additions/tbworld.md`, "Tests".
- Instead of: taking all seven off the event bus, which would lose tribal armor's healing and mobs' sword swings.
- Where: `ManaTickMixin`, `BagGlowTickMixin`, `WormTickMixin`
- To change it: each is one line

### TBWORLD-008: Feral Claws and Hermes Boots leave the early chests
- Date, status: 2026-12-29, Active
- Decided by: lead
- Choice: Feral Claws (12% attack speed) only in End city finds, Hermes Boots (15% speed) only in stronghold finds. Old Dice stay with the piglins
- Why: The tables of the classes put them in Age III and IV
- Instead of: Leaving them in jungle and underground chests, where Age I finds them.
- Where: `throwbackfit/res/data`, chests and finds
- To change it: Those tables.
