# Nexus Inventory: integration notes

"Embedded" means the feature
works inside the Nexus screen. "Panel" means Nexus shows the mod's own synced data and buttons that open the mod's own screen.

| Mod (installed version) | What it offers | How Nexus uses it | Limit |
|---|---|---|---|
| Curios 9.6.1 | `CuriosApi.getCuriosInventory`, `CurioSlot`, `CPacketToggleRender` | Embedded: real `CurioSlot`s for every visible slot type, cosmetic slots, render toggle | Slot order is the order Curios reports |
| Cosmetic Armor Reworked v1 | `CosArmorAPI.getCAStacks` (a `Container`), `PayloadSetSkinArmor` | Embedded: four cosmetic slots and the "hide armor" toggle | - |
| Backpacked 3.0.5 | `BackpackedInventoryAccess` (one live `BackpackInventory` per equipped backpack), `UnlockableSlot`, `MessageUnlockSlot`, `Augments` | Embedded: equip slots, one page per backpack, unlocking slots and bays, name, augments and their options. Its keys and its screens for worn backpacks open the Nexus page | Customize (the 3D look) opens Backpacked's own screen. Shelves, docks and other players' backpacks keep Backpacked's screens |
| Augmented Backpacks 1.2.0 | Extra Backpacked augment types, no storage of its own | Embedded: chosen and configured with the other augments | - |
| Wet Backpacks (`leans_extra_backpacks`) | Backpacked cosmetics only, no code | Works through Backpacked, nothing to integrate | - |
| Ars Nouveau 5.14.0 | `CapabilityRegistry.getMana`, `SpellCasterRegistry`, `GuiSpellBook.open`, `DocClientUtils.openBook` | Panel: mana, spells, open book, open documentation | The spell book screen edits the book in hand, so it only opens for a held book |
| Iron's Spells 3.16.5 | `ClientMagicData`, `Utils.getPlayerSpellbookStack`, `ISpellContainer` | Panel: mana, spellbook, spells. The book itself sits in its curio slot | Has no spellbook screen to open |
| Ars 'n Spells 3.5.1 | Mana bridge and a settings screen | Panel: opens its settings | - |
| Thaumaturge 1.1.1 | `PlayerResearchAccess`, `WarpHelper`, `ThaumonomiconBrowserScreen.reopen` | Panel: research count, warp, opens the Thaumonomicon | Its screen draws full window, so it is opened, not embedded |
| Create: Thaumaturgy 1.0.0 | Aura view mode (client config). Its research is in the Thaumonomicon | Panel: aura view switch | - |
| Occultism 1.228.0 | `MessageOpenSatchel`, `MessageOpenEnderSatchel`, `MessageOpenStorageRemote` | Buttons that send Occultism's own packets | The storage screens need Occultism's menus |
| Ars Creo, Create: Ars Compat, Create: Wizardry, Farmer's Spell | Blocks, items and recipes; no player screen | Reference tab: opens EMI filtered to the mod | Nothing else exists to integrate |
| Tyz's Skills 7.0.1 | `ClientCache` (predicts, then its own packets ask the server) | Embedded: categories, buy, refund, turn off, bookmark; spells and spell slots when the server has them on. Its key opens the page | Search, sorting, statistics and its settings are in its own tree, behind a button |
| Legendary Survival Overhaul 2.4.7.2 | `AttachmentUtil`, `BodyDamageUtil`, `BodyDamageDataManager` | Embedded: treating body parts with items from the inventory, checked by the server. Bars for temperature, thirst, wetness. Its key opens the page | A healing item used from the hand opens that mod's own screen, because that item is spent |
| TrimsEffects 2.1.1 | `TrimEffects2.createTrimDetails` | Character tab: effects of worn trims | - |
| Legendary Shrines 1.0.3 | `ClientShrineState` | Travel tab: respawn state | The bound position is private, so only the state is shown |
| Modonomicon 1.123.4 | `BookDataManager`, `BookGuiManager.openBook` | Reference tab: opens each book | - |
| FTB Quests 2101.1.42 | `ClientQuestFile`, `TeamData` | Panel: progress, pinned quests, opens the book | - |
| Waystones 21.1.48 | `WaystonesAPI.getActivatedWaystones`, `InventoryButtonMessage` | Panel: known waystones, and the return button when the pack enables it | Nexus never teleports by itself, so costs and cooldowns stay with Waystones |
| Guide books of 12 mods (`Books.java`) | The book items themselves | Embedded: a Curios slot for each, read with a click on the name or a right-click. The server opens it through the item's own `use` | Upfall's needs GuideME, Iron's needs Patchouli; without the mod there is no slot or no page |
| Pack View | Panels on the vanilla inventory only | Opens its settings; still draws on the vanilla screen | Does not draw on Nexus, which shows the same data |
| EMI 1.1.24, JEI 19.76 | Recipe handlers and GUI areas | Recipe transfer into the crafting grid; both stay clear of the screen. Food infusions (`flavorbuffs:infusing`) can be filled too | - |

## Decisions
- Nexus opens its own server menu. The vanilla inventory menu and screen are not modified, and a rail button still opens them.
- No mixins. Slot positions are moved through reflection plus an access transformer.
- A backpack's contents are written to its item stack once per tick by Backpacked. Nexus writes them immediately before each
  click, so taking off a backpack right after changing it cannot lose or copy items.
- Sorting is Sorted's job. Nexus registers its screen with Sorted and draws Sorted's buttons in the theme; it has no sorter of its own.

## Tools, F3 and minimap
- Seven Curios slot types from `res/data/nexus/curios` (compass, map, clock, calendar, thermometer, speedometer, wind). What fits: item tags
  `curios:nexus_NAME` in `res/data/curios/tags/item`. Curios stores, syncs and drops the items. A tool also counts when carried in the inventory.
- `client/tools/Readings` makes the texts, `client/tools/ToolHud` feeds them to F3, Diorama and Immersive Overlays. No mixins.
- F3: position lines need a compass, biome a map, day a clock. Legendary Survival Overhaul's "Hide Info From Debug" always removes the position;
  Nexus keeps a copy and puts it back when the player has a compass.
- Diorama: no map, no minimap. Its settings are changed only while its layer draws and put back right after, so they are never saved.
- Immersive Overlays: its public `show...` flags are set after its own scan. Boxes that repeat the minimap are hidden while the minimap shows.
- Creative and spectator are exempt. Server config: `debugScreenNeedsTools`, `minimapNeedsTools`. Client config: section `tools`.
- The slots and readings are on the Accessories page (`SlotPages.Accessories`) and in the Accessories pane; there is no Tools tab any more.
- Overlay switches: a small one on each tool slot, "Overlays: on" for all, key F7 (`key.nexus.overlays`). Client config `showOverlays`, `overlaysOff`.
  They hide the minimap or its lines, Immersive Overlays' and Living Wind's boxes and the survival mod's body temperature. F3 is not affected.

## Recipe book and crafting table slot
- `client/RecipeBook.java` shows the recipes below the crafting grid; `RecipeFill.java` decides on the server what goes where, so the client cannot
  ask for anything it does not own. The grid is emptied into the inventory first; if that has no room, nothing happens.
- It takes ingredients from the inventory and the worn backpacks, never from locked slots, and never named, enchanted, damaged or filled items.
- The slot next to the grid is a Curios slot, `nexus_crafting_table` (tag of the same name), so Nexus itself still stores nothing. A table in it, or
  in the inventory, opens the 3x3 grid. Without Curios there is no slot and the inventory counts alone.

## Backpack looks
- "Customize" opens inside Nexus. The choice is sent with Backpacked's own `MessageBackpackCosmetics`, whose handler checks that the look is unlocked.
- Progress towards locked looks is only known on the server: action `pack_looks`, answer `Net.Looks`.

## Animal inventories
- `module/MountModule.java`: the animal's own menu is made as always. The client cancels its screen and asks for `Net.Mount`; the server keeps that menu
  (it is not closed) and Nexus shows its slots, wrapped. So what fits, what is locked and whether the animal is near are still decided by its mod.
- Covered: vanilla horses, donkeys, mules, llamas and camels (with Icy's Better Horses' extra places), Walker, Soarer and Surfer (Wan's Ancient Beasts), Elephant
  (Naturalist), Therimoss, Lushsaur, Obsidiceratops and Chorusoatl (Archie's dinosaurs, only while ridden), Netherite Ministrosity (Cataclysm). New ones: add the menu class to `MENUS`.
- Left alone, because their screens do more than hold items: horse carts, the Coralosaur (its places are chests of their own), Occultism's spirits.
  Chest minecarts and chest boats count as storage, see below.
- `compat/HorseCompat.java`: Icy's bond line and a button for the horse cart, which opens the mod's own cart screen.
- The server tells the client for each slot how much fits and one item that does, which is drawn faded. The client does not guess shift-clicks into the animal.
- Shift-clicking gear off uses `remove` and `onTake` with the whole stack: a horse's chest empties itself on the ground only if it sees which item left.
- The page is always the first tab, and the inventory key does not remember it. "Show its own screen" at the side opens the original. Client setting
  `openMountsHere`, server module `mounts`.

## Chests and other storage
- `module/StorageModule.java`: works like the animals. The chest's own menu is made and stays open on the server, so its lid, its watchers and its rules
  behave as always; Nexus shows its slots. New ones: add the menu class to `MENUS`. Only exact classes count, since a subclass may do more than hold items.
- Covered: everything that opens a vanilla chest, shulker box, hopper or dispenser menu (barrels, ender chests, chest carts and boats, Farmer's Delight, Ars,
  BetterNether, Thaumaturge's Hungry Chest and so on), Framed Blocks, Immersive Engineering crates, Occultism satchels.
- Left alone: anything with progress, fuel, search or buttons (furnaces, refrigerators, storage networks, toolboxes, package ports), the Backpacked shelf and
  Thaumaturge's Focus Pouch. Never call `createMenu` on Protection Pixel's armor hanger: its menu holds a throwaway inventory and eats what is put in.
- Chests count who has them open by looking at each player's open menu. `OpenersCounterMixin` hands them the chest's own menu for that moment; without it
  the lid shuts and later never opens again.
- Satchels write into their item only in `broadcastChanges`, so the held menu gets that every tick and once before it closes.
- Sorted's item search never sees the chest's screen. `SortedCompat.record` hands it the contents by reflection and logs at debug level if Sorted changes.
  Never leave Sorted's open position set while Nexus is open: it would store `nexus:nexus` as the menu of that block in its config.
- If the server refuses (module off, something on the cursor) it answers `Net.Refused` and the client shows the screen it had held back.
- Client setting `openStorageHere`, server module `storage`. Test: `run.py storages storages`.

## Storage and Crafting Terminals
- `module/TerminalModule.java`, `compat/TerminalCompat.java`, `client/page/TerminalPage.java`. The terminal's own menu stays open behind Nexus on the server, like a
  chest's, and still does all the work; Nexus sends its clicks to it (`TerminalMenu.outer` hands it the item on the cursor).
- **A Storage Terminal must never offer crafting here.** Its page has no crafting pane, no recipe book and no filling from EMI or JEI, so upgrading stays worth it.
  The Crafting Terminal's own 3x3 grid shows in the crafting pane, with the recipe book reading storage and inventory together.
- `brassterminal/client/TerminalView.java` is the list, search and clicks of both the page and the terminal's own screen. Change it there, not in one of them.
- Search is EMI's: `@mod`, `#tag`, `$tooltip`, `-not`, `a | b`, `/regex/`. The link button ties it to EMI's search box, both ways.
- Client setting `openTerminalsHere`, server module `terminal`. Nexus builds against `brassterminal.jar`: rebuild and copy that one first.
- Test: `run.py NAME terminals --only emi,ftbquests,brassterminal,create,sorted,curios,backpacked,mousetweaks` (`--part panes|terminal|vault|text`; `modded` with `--all`).

## Sorted and storage without a screen
- Sorted moves items through screens, and Item Vaults and Item Silos have none. `SortedMixin` notices "store nearby" and "take from nearby"; once Sorted is done,
  `SortedCompat.tick` asks the server to do the same with blocks in the tag `brassterminal:nearby_storage` (`StorageNetwork.nearby`).
- The server gets a mask of the slots Sorted would move, so its locked, kept and listed items stay where they are.
- What a terminal shows is written into Sorted's item search.
- `SortedCompat.STORAGE` and `MENUS` name storage of other mods that Sorted would only learn after one was opened (cabinets, baskets, crates, repositories, freezers).
  Framed Blocks' chests do not work with it, even when listed; the reason is not known. Lootr's chests are left out on purpose.

## Sorting in one step
- `SortedServerMixin` gives Sorted's finished plan to the server (`Net.Arrange`), and `Arrange.java` carries it out at once or not at all: same menu, same counts, only slots that may be taken from and
  put into, own inventory without locked slots, Nexus's storage and backpack groups, and the menus in `StorageModule.takes`. The answers are DONE, CHANGED (Sorted plans again, three times) and REFUSED (Sorted clicks as before).
- `SortedPlanMixin`: slots that cannot be picked from stay fixed, and components that print a memory address no longer change the order. `SortedLearnMixin`: `nexus:nexus` is never learned as a block's menu.
- Tests: `run.py NAME Sorting`, and `SortServer` with `server.py` and `enable-command-block=true`; it connects through `Lan.far`, a relay that adds 150 ms.

## Beside the hotbar
- `BeltClient.taken(right)` says how much room the tool slot and the attack indicator take. `BodyHudMixin` and `TemperatureHudMixin` move Legendary Survival Overhaul's parts by it. Combat Roll's arrows stand above the slot by its own config.
- Test: `HudRoom` (pictures).

## Skills
- `SkillConfirmMixin` stops every purchase and refund in `SkillsCache.triggerAction` and opens `SkillConfirm` as a layer over the screen that asked, so the Nexus menu stays open. Client setting `confirmSkills`. Test: `SkillAsk`.

## Worn on the back
- `OnTheBack.java` measures the backpack's model and hangs Weapon Master's items outside it. Test: `Worn` (pictures of before and after).
- `BodyTools.java` gives Weapon Master the tools of the tool slots for the places its nine hotbar items leave empty. `BodyToolsMixin` puts that in front of the hotbar for the own body,
  `BodyToolsServerMixin` in what the server tells the others, so there is no packet of our own. The eye on a tool slot is Curios' render switch. Test: `ToolBody`.

## Panes
- `NexusScreen.open` holds the open panes, `land()` the ones to start with (`landingPanels`, default the character), `columns()` how many fit (`panelsAtOnce`).
- The page starts at `mainX` and the buttons at `railX`; both move with the number of panes, so never use fixed numbers for them.

## What enchantments and effects do
- `client/Descriptions.java` adds the text below the line while Shift is held. Mods that bring their own (`.desc` or `.description`) are used as they are; the rest is in
  Nexus's language file. After adding mods, `run.py NAME terminals --part modded --all` lists what is still missing. Write `%%` for a percent sign there.

## Tool slots and the extra hotbar slot
- `Belt.java`: six Curios slots (`nexus_tool_pickaxe`, `shovel`, `sword`, `axe`, `hoe`, `knife`), on the Equipment page. What fits is decided in code (predicate `nexus:belt`):
  the vanilla tag or the matching tool ability; knives by Farmer's Delight's and the common tags, and a knife is never a sword.
- The held tool never moves. While the slot is selected, `Inventory.getSelected` answers with the stack in the Curios slot (`InventoryMixin`), and what is put in the main hand
  goes there (`PlayerMixin`). So there is one stack at all times. Do not change this to swapping items with the hotbar: that is how copies and losses start.
- `Inventory.selected` keeps the last hotbar place, 0 to 8. A mod that reads `items.get(selected)` itself instead of asking for the held item sees that place, not the tool.
  Ars Nouveau's pedestals, tables and apparatus and ItemPhysic's throw took items out that way; `HeldRemovalMixin` and `ItemPhysicMixin` send them to `Belt.takeHeld`. Look for this in new mods.
- Each side keeps the number of the selected tool slot; `Net.Belt` carries it. The hotbar is selected again after joining and after death.
- `client/BeltClient.java`: the slot beside the hotbar (hidden without tools), the wheel, the key (`key.nexus.belt`, default 0: tap switches, hold opens the wheel, scrolling while held goes through
  the tools). The scroll wheel also passes the slot between places 9 and 1: client setting `scrollToToolSlot`.
- The offhand key does nothing when the offhand item does not fit the tool slot.
- Tests: `run.py belt belt --only nexus,curios,cosmeticarmorreworked,backpacked,farmersdelight,emi,ftbquests`, and `beltserver` with `server.py`.

## Recipe button, search and HUD cards
- `RecipeChoice.java` (server) keeps which recipe a player means when several fit the same items; `client/RecipeCycle.java` finds them on the client, once per change of
  the grid. The button is part of `RecipeBook` in Nexus and `CycleButton` in the inventory, the crafting table and the crafting screens of brassterminal,
  Immersive Engineering, Thaumaturge, Occultism and Ars Nouveau. A further screen needs its class in `ChosenRecipeOthersMixin` and in `CycleButton.KNOWN`.
- `client/SearchBox.java` is the edit box with the X. `NexusScreen.forgetSearch` empties all searches when an inventory is left (setting `clearOnClose`).
- `client/HudCards.java` with `GreenhouseCardMixin` and `InfoCardMixin`: Create Atmospherics' cards in the left upper corner, the greenhouse card only while Tab is held.
  `EffectRowsMixin`: the effect icons beside Diorama's map go on in further rows before they reach the middle.
- Tests: `Cycles`, `SlotMatrix` (every accessory in every slot), `HudLayout` (all HUD parts at three window sizes and GUI scales 1 to 4).
