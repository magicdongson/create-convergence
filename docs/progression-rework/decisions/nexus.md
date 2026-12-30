# Decisions: accessories, recipe button, search, HUD (v5)

Format and rules: `RULES.md`, "Decision log". Sections 4, 7, 10 and 11 of `BRIEF-3.md`.

### NEXUS-001: The server keeps which recipe is meant
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `RecipeChoice` keeps, for each player until they leave, the last 32 recipes picked with the recipe button or the recipe book. Whenever a crafting grid looks for its result, the newest of them that really fits the items wins; else the game's first match. The packet `nexus:choose` carries only a menu number and a recipe id.
- Why: the game takes the first recipe that fits and offers no way to say which one is meant. Because the server tries the recipe against its own grid each time, a client cannot get anything the items do not give, and the choice is right again after changed items, another screen or reopening.
- Instead of: removing recipes that share their items (loses things to make); a choice kept in the open screen (gone on closing, wrong after a change); trying every recipe on the server at each change (cost).
- Where: `nexus`: `RecipeChoice`, `NexusMenu.slotsChanged`, `RecipeFill`, `net/Net.Choose`; mixins `ChosenRecipeMixin` (inventory, crafting table), `ChosenRemainsMixin` (buckets that stay), `ChosenRecipeOthersMixin` (terminal, Engineer's Crafting Table, Arcane Workbench, Occultism's storage), `ChosenRecipeLecternMixin` (Ars Nouveau's lectern). There is no setting, tag or event for this in any of them, so it needs code. Test `Cycles`
- To change it: a further crafting screen needs its class in `ChosenRecipeOthersMixin` and in `CycleButton.KNOWN`.

### NEXUS-002: One button, two meanings
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: in Nexus the button (30x12, between result and table slot, "2/3") goes through the different results of the items in the grid. If there is only one result, it goes through the recipes for that same thing: all of them after a click in the recipe book, only those there are items for when the grid was filled by hand. Left click forward, right click back, the tooltip lists all with the present one in gold and "(missing)" where items lack. A recipe without its items is shown faintly in the emptied grid, as the recipe book does. Without a second option there is no button. In the other crafting screens it only goes through results.
- Why: two buttons would crowd a pane 102 pixels wide, and both cases seldom meet. Other screens have no recipe book of ours that could lay out other items.
- Instead of: a list to pick from, which covers the grid.
- Where: `nexus`: `client/RecipeBook`, `RecipeCycle`, `CycleButton`
- To change it: `RecipeBook.findCycle`.

### NEXUS-003: The search is cleared on closing, unless turned off
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `clearOnClose = true` in `nexus-client.toml`, section `search`; in the settings "Clear search on closing". It covers all three search boxes of Nexus (items, recipe book, terminal). Another inventory counts as leaving; a trip to the settings or to another mod's screen that comes back to Nexus does not.
- Why: a forgotten word makes a storage or the recipe book look empty. The user asked for an option, not for a default.
- Instead of: off by default, which would keep today's behavior but hide the option from nearly everybody.
- Where: `nexus`: `ClientConfig.SEARCH_CLEAR`, `NexusScreen.forgetSearch`, `client/SearchBox` (the X)
- To change it: the default in `ClientConfig`.

### NEXUS-004: The Unbreakable Skull goes on the charm slot
- Date, status: 2026-12-29, Undone, see NEXUS-012
- Decided by: this agent
- Choice: `cataclysm:unbreakable_skull` joins the item tag `curios:charm`.
- Why: its own slot type `talisman` has size 0 and nothing in Cataclysm's classes raises it, so the skull lies in chests but could never be worn. Cataclysm asks for it in any slot (`EntityUtil.isEquipped`).
- Instead of: giving everybody a talisman slot for one item, which adds a slot instead of a choice.
- Where: `gen/modules/00e_talisman_slot.py`; test `SlotMatrix`
- To change it: the tag in that module.

### NEXUS-005: Accessories for the back stay chest armor
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `immersiveengineering:powerpack` and `thaumaturge:thaumostatic_harness` are tagged for a slot `back` that no player has. They stay as they are.
- Why: both are worn as chest armor and work there. A back slot would let players wear them over a full chestplate, which changes balance.
- Instead of: a slot `back`.
- Where: nothing changed
- To change it: a file in `data/convergence/curios/entities`.

### NEXUS-006: Create Atmospherics' cards share the left upper corner
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: the info card moves with the mod's own settings (`infoCardOffsetX = -600`, `infoCardOffsetY = -400`, the ends of their range); a mixin reads the ends as "all the way to the edge", which the numbers alone miss at GUI scale 1. The greenhouse card moves from the right upper corner to the left one, below the info card if that is up, and is drawn only while the key for the player list (Tab) is held in the world. The key itself is asked, not the game's memory of it, so no missed release can keep the card. Info cards as such stay off (`showInfoCards = false`), as the pack had it.
- Why: the right upper corner belongs to the minimap. The mod has no setting for place or key of the greenhouse card.
- Instead of: a key of its own, which the user did not ask for.
- Where: `minecraft/config/aeronauticswinds-client.toml`; `nexus`: `client/HudCards`, mixins `GreenhouseCardMixin`, `InfoCardMixin`; test `HudLayout`
- To change it: the two offsets; `HudCards`.

### NEXUS-007: The sleeping clock goes to the left upper corner
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: Better Days `clockAlignment = "TOP_LEFT"` (was `TOP_RIGHT`).
- Why: at the right it lay on the minimap. The chat of the sleeping screen is at the lower left, the button to get up in the lower middle.
- Instead of: the middle of the top, where boss bars and the block information are.
- Where: `minecraft/config/betterdays-client.toml`; test `HudLayout`
- To change it: that setting.

### NEXUS-008: A worn tool counts in every slot that takes it
- Date, status: 2026-12-29, Active
- Decided by: this agent
- Choice: `Tools.find` looks in the tool's own slot, then in all other accessory slots.
- Why: Legendary Survival Overhaul's thermometer also fits the belt slot. There Nexus did not see it and hid the temperature.
- Instead of: taking the thermometer out of the belt, which would take away a place players use.
- Where: `nexus`: `Tools`; test `SlotMatrix`
- To change it: `Tools.Slots.find`.

### NEXUS-009: Effect icons go on in a second pair of rows
- Date, status: 2026-12-30, Replaced by NEXUS-011
- Decided by: this agent
- Choice: beside the minimap the row of effect icons ends 56 pixels right of the middle, 92 while a boss bar is up. What does not fit goes on below, good effects and bad ones each in their own row.
- Why: at 1280x720 and GUI scale 3 the third icon lay on the block information box. Diorama, which places the icons, has no setting for it.
- Instead of: moving the block information aside, where Create Atmospherics' cards and the clock are now; a smaller map, which every player has chosen for themselves.
- Where: `nexus`: `HudCards.effectX`, `EffectRowsMixin`, `BossBarsAccessor`; test `HudLayout`
- To change it: the two numbers in `HudCards.effectX`.

### NEXUS-010: A slot that has just gone counts as empty and shut
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: the accessory slots of Nexus answer "empty" and take nothing from the moment Curios has fewer slots of their type until the server's new layout is there.
- Why: the game crashed in the test `SlotMatrix` ("Slot 0 not in valid range - [0,0)"): Curios tells the client of the smaller number first, and a picture drawn before the new layout asked for a slot that was gone.
- Instead of: rebuilding the layout on the client itself, which could then differ from the server's.
- Where: `nexus`: `module/CuriosModule.slot`; test `SlotMatrix`
- To change it: `gone()` there.

### NEXUS-011: Effect icons always stay beside the map
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: as NEXUS-009, and also: with a boss bar the icons stay beside the minimap. If fewer than two fit in a row beside the bar, they start below it.
- Why: with a boss bar Diorama moves the icons below the map, where they covered the season and the temperature, two lines Diorama does not know of. Seen at GUI scale 3 and 4 in the first pictures with a boss bar.
- Instead of: moving those lines, which would jump with each boss.
- Where: `nexus`: `HudCards.effectX`, `EffectRowsMixin`; test `HudLayout`
- To change it: `HudCards.effectX`.

### NEXUS-012: The Unbreakable Skull stays in the talisman slot
- Date, status: 2026-12-30, Active
- Decided by: this agent
- Choice: NEXUS-004 is taken back; `cataclysm:unbreakable_skull` is not in `curios:charm`.
- Why: NEXUS-004 rested on a mistake. The slot type `talisman` has size 0, but `cataclysm:belt_of_beginner` and `cataclysm:belt_of_monstrosity` bring two of them each while worn (seen in the test `SlotMatrix`). The skull is meant to need a belt.
- Instead of: both places, which would make the belts worth less.
- Where: `gen/modules/00e_talisman_slot.py` removed; test `SlotMatrix.belts`
- To change it: a file `data/curios/tags/item/charm.json`.
