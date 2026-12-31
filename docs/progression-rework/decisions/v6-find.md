# Decisions: finding things (brief 4, sections 3, 4, 28)

### FIND-001: The search understands words; the item list keeps its order
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: a small client mod, `finder`, adds what words mean to EMI's own search: categories, types, materials, mobs and bosses, mods, "armor ingredients", "made with blaze rod". Whatever EMI finds by itself stays. The pack's terminal uses the same class of EMI and gets it for free
- Why: one place to search. EMI's own aliases match parts of words, so an alias "armor ingredients" would put leather and iron under "armor"
- Instead of: aliases in `assets/emi/aliases`; turning on EMI's search in tags, which finds "sword" in every enchanting tag; new creative tabs
- Where: `convergence-src/finder`
- To change it: take the mod out; nothing else depends on it

### FIND-002: Rules, not lists
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: an item is in a category when a rule holds: existing tags first, then class, component, equipment slot, Better Combat's weapon kind, loot pages, and an id pattern only where a mod marks its items in no other way. Two tags correct single items: `convergence:finder/<group>` and `convergence:finder/not_<group>`
- Why: a mod update brings its new items into the right categories without a list to maintain
- Instead of: thousands of ids in 26 tag files
- Where: `finder/categories.py`
- To change it: edit the rules, run the file, build the mod, read the list the test writes

### FIND-003: Drops EMI Loot cannot see are shown, not changed
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: `direct_drops` tables written from the installed loot modifiers, plus the drops mods make in code. EMI Loot only shows them; no drop in the game changes
- Why: EMI Loot 0.7.10 reads loot tables only
- Instead of: a page system of our own next to EMI Loot's
- Where: `gen/modules/99zzz_find.py`
- To change it: that file; the drops made in code are the list `CODE`

### FIND-004: A word that means something no longer matches inside other words
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: for a word the search knows, EMI's match on any part of a name or a mod's name is replaced by names with a word that begins so. This narrows FIND-001
- Why: "ore" gave 1484 items (core, forest) and "spellbook" 829 (all of Iron's Spells 'n Spellbooks)
- Instead of: keeping everything EMI finds
- Where: `finder/.../Finder.java`, `extend`
- To change it: join EMI's own query again there

### FIND-005: Five mobs whose rule can never hold may spawn
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: Bigsucker, Whale, Giant Isopod, Silk Moth and Amethyst Crab get the one check repaired that shut them out. Weights, rolls, biomes and world tiers stay
- Why: their mods put them in spawn lists, so they were meant to come
- Instead of: higher weights; leaving them to spawn eggs
- Where: `worldtiers/.../SpawnFix.java`; the table in `additions/v6-find.md`
- To change it: take the mob out of that file

### FIND-006: Mobs held back on purpose stay held back
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: no change to mobs that wait for a boss, a world tier, a structure, a raid or a patrol, to horses with weight 0, or to unfinished mobs that only have an egg
- Why: rarity and progression are the pack's and the mods' choice
- Instead of: giving each mob a biome
- Where: the tables in `additions/v6-find.md`
- To change it: a biome modifier in `96_spawns.py`

### FIND-007: Sources in code are told in EMI
- Date, status: 2026-12-31, Active
- Decided by: this agent
- Choice: what is caught, laid, sheared, traded or broken off a boss gets an information page; Archie's trades get a tab of their own with what opens them
- Why: no recipe or loot table leads there
- Instead of: quest texts
- Where: `finder/info.py`, `Notes.java`, `Trades.java`
- To change it: edit info.py, run it, build
