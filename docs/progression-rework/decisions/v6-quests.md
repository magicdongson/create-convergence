# Decisions: Quests, washing, terminal, Blaze Burner (brief 4)

Format and rules: `RULES.md`, "Decision log". Numbers and tests: `additions/v6-quests.md`.

### V6-QUESTS-001: Washing gravel pays twice as much iron, and one time in 200 a whole ore
- Date, status: 2026-12-30, Replaced by V6-QUESTS-015
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: gravel: flint 25 % as before, iron nugget 25 % (was 12.5 %), `minecraft:iron_ore` 0.5 %. Sand: clay 25 % as before and a copper nugget 10 %
- Why: gravel took 72 pieces for an ingot and was the poorest wash in the pack; it takes 27 now. An ore is 50 times rarer than a nugget and worth about 16 of them, so it is a find and not the income. Sand is one machine further than gravel and gave no metal. Crimsite and Veridium, which start from the same gravel, stay the factories to build
- Instead of: raising all outputs, or an ore chance of some percent, which would make the ore the main product
- Where: `gen/modules/99b_washing.py`; `docs/progression-rework/tools/yields.py` measures it
- To change it: the two numbers in the module; then `yields.py` and `static_check.py --only loops`

### V6-QUESTS-002: The five metals without a second result get one
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: washing crushed lead also gives a silver nugget (25 %), silver a lead nugget (50 %), nickel a copper nugget (50 %), aluminium an iron nugget (50 %), uranium a lead nugget (50 %)
- Why: crushed iron, copper, gold and zinc have a second result in Create, these five gave nine nuggets and nothing else. The pairs are ores that lie together in the ground. All are worth less than one ninth of an ingot
- Instead of: more nuggets of the same metal, which would raise the ore yield of the whole pack
- Where: `gen/modules/99b_washing.py`
- To change it: the table BESIDE there

### V6-QUESTS-003: Red sand, soul sand, tuff, the crushing wheels and haunting stay
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: no change to them
- Why: red sand already gives 3 nuggets at 12.5 % (24 for an ingot), tuff five metals at 10 %, soul sand quartz. They are where gravel is now
- Instead of: lifting everything, which the brief rules out
- Where: nowhere; the comparison is in `additions/v6-quests.md`
- To change it: add a line to `99b_washing.py`

### V6-QUESTS-004: A shift-click in the Crafting Terminal uses the grid and nothing else
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: shift-click on the result makes as much as lies in the grid and leaves the network alone. A plain click still makes one and puts what it used back from the network
- Why: the result slot refilled the grid after every craft, and the game repeats a shift-click until the result is gone, so one shift-click emptied the storage. The refill after a single click takes exactly what that click used, is what the terminal is for, and nobody complained about it
- Instead of: removing the refill altogether; or refilling once after a shift-click, which is a withdrawal nobody asked for
- Where: `brassterminal` `TerminalMenu.quickMoveStack` and `NetworkResultSlot.onTake`. Nexus shows the same menu, so it follows
- To change it: the field `gridOnly`

### V6-QUESTS-005: A burner with a blaze in it counts as a hot Firebox
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: the six melting recipes of the Firebox run over any block with the heat level "smouldering" or more of Create: a hot Firebox, a Blaze Burner fed or not, the Liquid Blaze Burner, the Ignis Burner. Heated and superheated recipes still ask for fuel. EMI shows both blocks and says "Firebox or Blaze Burner"
- Why: Create gives a hot Firebox and an unfed burner the same heat, and the burner costs a trip to a fortress. Only the block name was asked for before
- Instead of: counting everything that warms a boiler: campfire, magma and lava cost nothing and would make the Firebox pointless; or asking for a fed burner, although the Firebox is no hotter than an unfed one
- Where: `firebox` `Firebox.hotEnough`, `BasinRecipeMixin`, `BasinCategoryMixin`
- To change it: `Firebox.hotEnough`

### V6-QUESTS-006: The Firebox stays
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: the block, its recipe and its quest stay
- Why: it is the only heat for a Basin before the Nether: a Blaze Burner needs a Blaze, and the first castings (quest `b.firebox`, age I to II) come before that. Nothing else needs it: no recipe uses it as an ingredient, only its own recipe, two tags, the six melting recipes and the quests name it
- Instead of: removing it and handing old ones out as something else, which would close the way to metal casting before the Nether
- Where: -
- To change it: give the melting recipes another early heat first

### V6-QUESTS-007: A quest that asks for a number of things gets that number
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: the amount of an item task is written as the count of the task
- Why: the generator wrote it into the item, and FTB Quests reads only the count of the task (`ItemTask.readData`). All 36 quests with an amount, from 2 crushing wheels to 27 blast bricks and 64 sourcestone, were finished by a single piece. Whoever finished one keeps it: the team data stores finished quests by id
- Instead of: lowering the texts to one piece
- Where: `quest_engine.py`; `quest_audit.py` finds a relapse
- To change it: the amounts after `*` in the qc files

### V6-QUESTS-008: Drowned Pirates in place of the Gunslinger
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: quest `ia.gunslinger` keeps its id, place and reward and now asks for a drowned pirate, known by its loot table
- Why: the Gunslinger is registered in Irons Artifice, but nothing brings it into a world: no biome, structure, raid, patrol, spawn egg or recipe of any installed mod. The quest could never be finished. The pirates are the other armed enemy of that mod: one treasure chest in four calls them
- Instead of: giving the unfinished Gunslinger, which has no loot, a place to spawn; or a second quest for the Illificer, who has the next one
- Where: `qc_magic.py`, `quest_engine.py` (`kill:<creature>~{data}`)
- To change it: that line

### V6-QUESTS-009: Power Trip asks for the hand crank and the alternator
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: they replace the Water Mill and the Windmill of Immersive Engineering in quest `co.power`
- Why: the pack took both out of use (`87_immersive.py`), so the quest could not be finished
- Instead of: bringing them back, or seven tasks in place of nine
- Where: `qc_everyday.py`
- To change it: that line

### V6-QUESTS-010: The Void Metal text names the research
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: quest `th.void` keeps its task, reward and place, and tells the four steps before the crucible takes a Void Seed
- Why: the ingot recipe of the crucible waits for the research Void Seeds (`thaumaturge:base_eldritch`). Without it the seed only dissolves, and neither quest nor hint said so
- Instead of: dropping the research from the recipe, which would skip a part of Thaumaturge
- Where: `qc_magic.py`
- To change it: the text there

### V6-QUESTS-011: No new quests for six mods without one
- Date, status: 2026-12-30, Active
- Decided by: this agent, on its own; the brief says to decide and log
- Choice: Alloy Gear, Delicate Dyes, Terrain Slabs, NTGL, Ace's Spell Utils and Yet Another Gravestone Mod stay without a quest
- Why: colours, blocks, two libraries, graves that come by themselves, and tool heads whose casting the book already teaches with iron. A quest for them would be an errand and not a step
- Instead of: one quest for each mod
- Where: nothing changed; `quest_audit.py --registries` lists those with 40 items or more
- To change it: a quest in the `qc_*.py` file of that area

### V6-QUESTS-012: Two missing arrows, and a check for what is asked twice, skipped or cut off
- Date, status: 2026-12-30, Active
- Decided by: this agent, asked by the lead to look for these three
- Choice: Ancient Beasts follows the Dinosaur Guidebook, Andesite Alloy follows Grey Matter. The 63 things asked for twice stay, and so do meals as rewards
- Why: the 30 quests of Ancient Beasts hung on nothing. Each doubled thing is one quest and one collection, and a piece counts for both. A meal feeds and opens nothing
- Instead of: taking things out of the collections, or giving other rewards, which who has claimed already could not get
- Where: `qc_world.py`, `qc_main.py`, `tools/quest_paths.py`, `static_check.py` (`book`)
- To change it: the names behind the text of `wb.intro` and `a.alloy`; `FINE` and `USED_UP` in `quest_paths.py`

### V6-QUESTS-013: Bear armor and the lantern on the belt
- Date, status: 2026-12-30, Active
- Decided by: this agent, asked by the lead for these quests
- Choice: Naturalist gets "Bear With Me" (a bear or black bear tamed) and Hide Bear Armor, which also tells of Iron. Steel and Netherite Bear Armor stand in Lead, Silver and Alloys behind the Alloy Forge. The Lantern stands in First Steps after iron. The book gives jack o'lanterns where it gave lanterns
- Why: the general quest for taming is done with any animal, so an advancement of our own looks for a bear. The steel one is made in the Alloy Forge, which that chapter teaches. A lantern as a reward would have finished the new quest before it was done
- Instead of: a quest for the worn lantern. A quest sees that the lantern was made, not that it hangs on the belt; the text tells how
- Where: `qc_new.py`, `qc_guides.py`, `qc_main.py`, `qc_magic.py`, `quest_rewards.py`, `gen/modules/73c_bear_friend.py`
- To change it: the quests `an.bear`, `an.bearhide`, `al.bear`, `al.bearnether`, `fs.lantern`

### V6-QUESTS-014: Two quests that look into the gun
- Date, status: 2026-12-31, Active
- Decided by: this agent, asked by the lead for these quests
- Choice: "Made to Measure" (a first modifier in the Fusillade) and "No Vacancy" (all five slots of the Horizon) wait for advancements of our own. These count what is in the gun with the game's own check for the contents of an item
- Why: a quest for the item would be done by the bare gun. The menu only takes what works in that gun, one of each kind, so counting is enough. A modifier that came along from joined guns counts as well
- Instead of: a check in the code of `combine`, which the game's data can do without
- Where: `qc_combine.py`, `gen/modules/73d_gun_fittings.py`, `quest_rewards.py`
- To change it: the quests `mix.fit` and `mix.fitall`; the number of slots comes from `combine/res/gun_modifiers.json`

### V6-QUESTS-015: Washing gravel: nine nuggets at once, one time in 100, instead of an ore
- Date, status: 2027-01-01, Active
- Decided by: the user, with these numbers; how the nine fall together: this agent
- Choice: gravel: flint 25 %, one iron nugget 25 %, nine iron nuggets 1 %. Sand stays: clay 25 %, copper nugget 10 %. A Create output of more than one item at 1 % or less falls whole or not at all
- Why: the user asked for it. Create rolls every item of an output by itself, so "9 at 1 %" would have given single nuggets and never nine. The average is .340 nuggets for a gravel (.329 before), 26.5 gravel for an ingot (27.3 before). Gravel is the only recipe of the pack the rule touches
- Instead of: an iron ingot at 1 %, which is the same worth but not what was asked; the rule for every output, which would change how other recipes feel
- Where: `gen/modules/99b_washing.py`; `worldrules`: `CreateRareStackMixin`; test `B9Gravel` in the whole pack
- To change it: the numbers in the module; above 1 % also the limit in the mixin
