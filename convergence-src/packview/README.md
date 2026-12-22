# Pack View (`packview`)

Client-only. While the player inventory (`InventoryScreen`) is open and the recipe book is closed, it draws
dark panels in columns to the left of the inventory. If they do not fit in one column, they continue in a second column further left.
Each panel appears only if its mod is loaded. The panel classes are created by reflection after a `ModList`
check, so a missing mod never loads them. A panel that throws an error is hidden for the session, and the error is logged.

| Panel | Reads | Click |
|---|---|---|
| Curios | `CuriosApi.getCuriosInventory(player)` → every slot's stacks (Curios' client copy) | - |
| Backpacks | `BackpackHelper.getBackpacks(player)` (Backpacked's synced attachment) | Opens that backpack by sending Backpacked's own `MessageOpenBackpack(index)` through `Network.getPlay()`, the same message its key sends |
| Skills | `TyzsSkillsAPI.client()`: level, XP / goal, SP, and owned skills with their levels (icon, name and description in the tooltip). Dimmed means deactivated | - |
| Spellbook | Iron's `ClientMagicData.getPlayerMana()`, `MAX_MANA` attribute, `Utils.getPlayerSpellbookStack` → `ISpellContainer.getActiveSpells()` | - |
| Ars Book | First Ars `SpellBook` found in the hands, then the curio slots, then the inventory. Reads `SpellCasterRegistry.from(book)` for its spell slots (first glyph as the icon, the glyph chain and cost in the tooltip) and `CapabilityRegistry.getMana` for mana. Hidden when there is no book | - |

Toggle: click a panel header to collapse or expand it. The state is saved in `config/packview-client.toml`.
Mods > Pack View > Config has `enabled` (all panels) and a `show.<panel>` switch for each panel.

JEI: `compat/JeiCompat` (`@JeiPlugin`) registers a global GUI handler that returns the panel rectangles, so JEI's
list and bookmarks keep clear of them.

Build: `bash tools/build.sh packview` (compile-only jars are listed in `deps`).
