# Decisions: UI helper

Format and rules: `RULES.md`, "Decision log". Inventory, HUD, skill screen and what is worn. What was seen in the game stands in the entry.

| No. | Decision | By | Status |
|---|---|---|---|
| UI-001 | Sorting is done by the server in one step | this agent | Active |
| UI-002 | Nexus is never learned as a block's menu | this agent | Active |
| UI-003 | The HUD beside the hotbar makes room for the tool slot | this agent | Active |
| UI-004 | A wide "Clear Items" button under the crafting grid | this agent | Active |
| UI-005 | A question before a skill is bought or refunded | this agent | Active |
| UI-006 | What hangs on the back makes room for the backpack | this agent | Active |
| UI-008 | Obscure Tooltips draws every hover box | lead | Active |
| UI-009 | The tool key picks the tool | lead | Active |
| UI-010 | Sorted reads chests quietly | lead | Active |

### UI-001: Sorting is done by the server in one step
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Sorted still plans the layout. Nexus sends the whole plan to the server, which checks it (same menu, same counts, every slot may be taken from and put into, own inventory without locked slots, plain storage) and carries it out at once, or not at all. A stack that only grew meanwhile is moved with what it gained. If something changed meanwhile Sorted plans again, up to three times, and only then clicks as before.
- Why: Sorted moves items by up to hundreds of single clicks, 15 a tick on a server. An item picked up, a hopper or a mouse click in between can leave a stack on the cursor. The game's log shows it ("cursor still holds 6 minecraft:stick after the sort"). The test on a server with 150 ms delay and sticks arriving gave the same line once with Sorted's clicks and never in one step. Sorted put the stack back that time and all rounds of both ways ended tidy, so a sort that stays wrong was not reproduced.
- Instead of: Faster clicks, which only makes the gap smaller; a sorter of our own, which would lose Sorted's settings.
- Where: `nexus`: `Arrange.java`, `SortedCompat.ask`, `SortedServerMixin`, `SortedPlanMixin`; tests `Sorting`, `SortServer`
- To change it: Take `SortedServerMixin` out of `nexus.mixins.json`; Sorted then clicks again.

### UI-002: Nexus is never learned as a block's menu
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: `SortedLearnMixin` stops Sorted from noting `nexus:nexus` for a crate or cabinet that opens as a Nexus page, and entries of that kind are removed from `sorted.json` at the start.
- Why: With such an entry Sorted turned away the block's real menu, so storing nearby skipped it for good. The supplied settings hold two of them, for Lootr's chest and barrel, which are left out on purpose.
- Instead of: Only cleaning the file by hand: it would fill up again.
- Where: `nexus`: `SortedLearnMixin`, `SortedCompat.register`
- To change it: Nothing planned.

### UI-003: The HUD beside the hotbar makes room for the tool slot
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Legendary Survival Overhaul's wounded body moves right by the width of the tool slot and of the attack indicator, its temperature moves left by the same when the left hand is the main hand. Only while something is there, and only while the player has not set an offset of their own. The roll arrows go above the slot (`combat_roll/hud_config.json`, y -12 to -43).
- Why: All three stood on the same place, 91 to 120 pixels right of the middle. The room is counted in GUI pixels from the middle, so it holds for every scale and width; at 320 pixels, the smallest GUI, the body still ends at 298.
- Instead of: Moving the tool slot: it mirrors the offhand slot, where players look for it.
- Where: `nexus`: `BeltClient.taken`, `BodyHudMixin`, `TemperatureHudMixin`; test `HudRoom`
- To change it: The offsets in Legendary Survival Overhaul's client settings; Combat Roll's own HUD editor.

### UI-004: A wide "Clear Items" button under the crafting grid
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: The button has its name on it and is grey while the grid is empty. The server moves the items to the inventory and drops the rest. The Crafting Terminal's small button became the same one and still puts things into the storage. The vanilla inventory and the crafting table get a small button beside the recipe book.
- Why: Asked for as clearly visible. The recipe list below starts 14 pixels lower, which costs a row at most.
- Instead of: An icon only, which nobody finds; closing and opening the inventory, which already returns the items.
- Where: `nexus`: `NexusMenu.clearGrid`, `GridClear.java`, `client/ClearButton.java`, `NexusScreen.drawClear`; test `ClearGrid`
- To change it: `RecipeBook.TOP` and `NexusScreen.clearY` place it.

### UI-005: A question before a skill is bought or refunded
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: One window for the skill tree and for the Nexus page: the skill, level before and after, what its values become, the cost or what comes back, and the points before and after, green with an arrow up or red with an arrow down. It takes the look of the screen it lies on. Yes does nothing for the first 0.35 seconds, works once, and shows new numbers first if they changed. Enter confirms, Escape cancels. It can be turned off in the Nexus settings.
- Why: Asked for. Both screens buy through one method of the mod, so one mixin there covers every way.
- Instead of: A second click on the same button, which a double click also does; a check on the server by time, which would throw away honest purchases after a lag.
- Where: `nexus`: `client/SkillConfirm.java`, `SkillConfirmMixin`; test `SkillAsk`
- To change it: Client setting `confirmSkills`; `WAIT` in `SkillConfirm`.

### UI-006: What hangs on the back makes room for the backpack
- Date, status: 2026-12-28, Active
- Decided by: this agent
- Choice: Weapon Master's hotbar items (sword, bow, shield) move out to the outer face of the worn backpack, measured from its model. A backpack is not drawn under Create's backtank. Thaumaturge's band moves 0.03 blocks forward. Slot 8 of Weapon Master lies 0.06 blocks out instead of 0.12.
- Why: Each mod puts its things on the bare back, so swords stuck in the backpack, the backpack stuck out of the tank, and the band lay behind the hat layer of the skin. The item of slot 8 floated about two pixels off everything else.
- Instead of: Turning Weapon Master's back slots off; a fixed distance, which is wrong for the deep basket or the flat shell.
- Where: `nexus`: `client/OnTheBack.java`, `WeaponsOnBackMixin`, `OthersWeaponsMixin`, `BackpackUnderTankMixin`, `CuriosityBandMixin`; `z_position23` in `config/weaponmaster_ydm-common.toml`; test `Worn`
- To change it: `OnTheBack.ITEMS`, or take a mixin out of `nexus.mixins.json`.

### UI-007: A straw hat hides the helmet, and a backtank carries the items outside
- Date, status: 2026-12-28, Active
- Decided by: lead; the wish is the user's (fix the straw hat and backtank clipping)
- Choice: While a visible straw hat is in a Curios slot, no helmet is drawn; it still protects. The hat follows the head by the same distance as the head moves. Weapon Master's back items lie 0.03 blocks behind the cogs of a worn backtank.
- Why: The hat has the width of a helmet, so any two would cut each other, and modded helmets have horns and masks. The hat's model is drawn 1.275 times as big and moved 1.275 times as far, so hair came out when sneaking. The tank reaches 13.5 pixels behind the body.
- Instead of: A bigger hat, which still fails for horned helmets; hiding the items on the back.
- Where: `nexus`: `client/OnTheBack.java` (`hat`, `TANK`), `HelmetUnderHatMixin`, `StrawHatMixin`; test `Hats`
- To change it: Take the mixin out of `nexus.mixins.json`, or change `OnTheBack.TANK`.

### UI-008: Obscure Tooltips draws every hover box
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: Mixins in `packpolish` give every hover box its panel and frame, and items a durability bar in place of the durability line.
- Why: Its files may not be changed, but its licence allows mixins in a modpack.
- Instead of: A second tooltip mod.
- Where: `packpolish`, Tooltips and mixin/obscure_tooltips
- To change it: Take a mixin out of `packpolish.mixins.json`.

### UI-009: The tool key picks the tool
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: A short press takes the tool that gets drops, then the fastest. Silk Touch decides for glass and ice, Fortune breaks ties on ores. With that tool in the hand the key goes back to the hotbar.
- Why: The player asked for it, and the way back to the hotbar had to stay.
- Instead of: A key of its own.
- Where: `nexus`, BeltClient.toolFor
- To change it: `toolForBlock` in the client config.

### UI-010: Sorted reads chests quietly
- Date, status: 2026-12-28, Active
- Decided by: user (the wish), lead (how)
- Choice: The server opens the chest with all its checks but counts no viewer, so nobody sees or hears it. Storing and taking items still moves the lid.
- Why: Muting the sound for the player alone would still disturb others.
- Instead of: Muting sounds in the client.
- Where: `nexus`, Quiet
- To change it: Remove `SortedQuietMixin`.
