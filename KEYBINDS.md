# Keys

The keys a new player gets. This file is written by `convergence-src/tools/keybinds.py`; the keys themselves are in `minecraft/config/nexus-default-keys.txt`.

## How keys are kept

For each key the first of these that knows it decides:

1. the player's own `options.txt`,
2. `config/nexus-keys.txt`, what the player last had. The game writes it whenever options are saved, so a lost `options.txt`, an update or a mod that was missing for a while resets nothing,
3. `config/nexus-default-keys.txt`, the pack's choice. The Reset buttons in Controls also go back to this,
4. the mod itself.

- **Change a default:** edit its line in `nexus-default-keys.txt`. Players who already have a key saved keep theirs.
- **A mod renames a key:** add `old.name > new.name` to that file. What the player chose for the old name moves to the new one.
- **Never** put `key_` lines back into the pack's `options.txt`.

Code: `convergence-src/nexus`, `client/KeyMemory.java` and `mixin/OptionsMixin.java`. Test: `nexustest/.../Looks.java`, part `keys`.

## Keys of the pack's own mods

| Action | Key | Internal name |
|---|---|---|
| Armor colors | - | `key.supergear.colors` |
| Open Nexus inventory | - | `key.nexus.open` |
| Open backpack page | - | `key.nexus.open_backpack` |
| Lock slot (hold and click) | Left Alt | `key.nexus.lock` |
| Show or hide tool overlays | F7 | `key.nexus.overlays` |
| Lie down or get up | SHIFT + Z | `key.nexus.prone` |
| Tool slot (tap) and tool wheel (hold) | 0 | `key.nexus.belt` |
| Open the crafting tree | - | `key.craftingtree.open` |
| Crafting tree of the item under the mouse | Y | `key.craftingtree.hovered` |
| Freecam | F6 | `key.tetheredcam.toggle` |

## All other keys that are set

### Gameplay

| Action | Key | Internal name |
|---|---|---|
| Attack/Destroy | Left Button | `key.attack` |
| Use Item/Place Block | Right Button | `key.use` |
| Pick Block | Middle Button | `key.pickItem` |
| Open Gun Modifiers | ALT + X | `key.irons_artifice.open_modifier_menu` |
| Reload | X | `key.irons_artifice.reload` |

### Movement

| Action | Key | Internal name |
|---|---|---|
| Walk Forwards | W | `key.forward` |
| Strafe Left | A | `key.left` |
| Walk Backwards | S | `key.back` |
| Strafe Right | D | `key.right` |
| Jump | Space | `key.jump` |
| Sneak | Left Shift | `key.sneak` |
| Sprint | Left Control | `key.sprint` |

### Inventory

| Action | Key | Internal name |
|---|---|---|
| Drop Selected Item | Q | `key.drop` |
| Open/Close Inventory | E | `key.inventory` |
| Swap Item With Off Hand | F | `key.swapOffhand` |
| Hotbar Slot 1 | 1 | `key.hotbar.1` |
| Hotbar Slot 2 | 2 | `key.hotbar.2` |
| Hotbar Slot 3 | 3 | `key.hotbar.3` |
| Hotbar Slot 4 | 4 | `key.hotbar.4` |
| Hotbar Slot 5 | 5 | `key.hotbar.5` |
| Hotbar Slot 6 | 6 | `key.hotbar.6` |
| Hotbar Slot 7 | 7 | `key.hotbar.7` |
| Hotbar Slot 8 | 8 | `key.hotbar.8` |
| Hotbar Slot 9 | 9 | `key.hotbar.9` |

### Multiplayer

| Action | Key | Internal name |
|---|---|---|
| Open Chat | T | `key.chat` |
| List Players | Tab | `key.playerlist` |
| Open Command | / | `key.command` |
| Social Interactions Screen | P | `key.socialInteractions` |

### Miscellaneous

| Action | Key | Internal name |
|---|---|---|
| Take Screenshot | F2 | `key.screenshot` |
| Toggle Perspective | F5 | `key.togglePerspective` |
| Toggle Fullscreen | F11 | `key.fullscreen` |
| Advancements | L | `key.advancements` |

### Creative Mode

| Action | Key | Internal name |
|---|---|---|
| Save Hotbar Activator | C | `key.saveToolbarActivator` |
| Load Hotbar Activator | X | `key.loadToolbarActivator` |

### Iris

| Action | Key | Internal name |
|---|---|---|
| Toggle Shaders | K | `iris.keybind.toggleShaders` |

### JEI (Overlays)

| Action | Key | Internal name |
|---|---|---|
| Show/Hide JEI Overlays | CTRL + O | `key.jei.toggleOverlay` |
| Select Search Bar | CTRL + F | `key.jei.focusSearch` |

### JEI (Hovering With Mouse)

| Action | Key | Internal name |
|---|---|---|
| Add/Remove Bookmark | A | `key.jei.bookmark` |
| Show Recipe for Hovered Ingredient | R | `key.jei.showRecipe` |
| Show Recipe for Hovered Ingredient (Alternate) | Left Button | `key.jei.showRecipe2` |
| Show Uses for Hovered Ingredient | U | `key.jei.showUses` |
| Show Uses for Hovered Ingredient (Alternate) | Right Button | `key.jei.showUses2` |
| Craft Bookmarked Recipe (One) | SHIFT + Left Button | `key.jei.transferRecipeBookmark` |
| Craft Bookmarked Recipe (Many) | CTRL + Left Button | `key.jei.maxTransferRecipeBookmark` |
| Quick Move Ghost Item | SHIFT + Left Button | `key.jei.quickMove` |

### JEI (Search Filter)

| Action | Key | Internal name |
|---|---|---|
| Clear Search Filter | Right Button | `key.jei.clearSearchBar` |
| Previous Search | ALT + Up Arrow | `key.jei.previousSearch` |
| Next Search | ALT + Down Arrow | `key.jei.nextSearch` |

### JEI (Cheat Mode)

| Action | Key | Internal name |
|---|---|---|
| Cheat One Item | Left Button | `key.jei.cheatOneItem` |
| Cheat One Item (Alternate) | Right Button | `key.jei.cheatOneItem2` |
| Cheat One Stack | SHIFT + Left Button | `key.jei.cheatItemStack` |
| Cheat One Stack (Alternate) | Middle Button | `key.jei.cheatItemStack2` |
| Cheat One Item to Inventory | ALT + Right Button | `key.jei.cheatOneItemToInventory` |
| Cheat One Stack to Inventory | ALT + Left Button | `key.jei.cheatItemStackToInventory` |

### JEI (Hovering With Mouse Over Config Button)

| Action | Key | Internal name |
|---|---|---|
| Toggle Cheat Mode | CTRL + Left Button | `key.jei.toggleCheatModeConfigButton` |
| Toggle Hide Ingredients When Not Searching | CTRL + Right Button | `key.jei.toggleHideIngredientsWhenNotSearching` |

### JEI (Edit Mode)

| Action | Key | Internal name |
|---|---|---|
| Hide Ingredient | CTRL + Left Button | `key.jei.toggleHideIngredient` |
| Hide Ingredient (With Wildcard) | CTRL + Right Button | `key.jei.toggleWildcardHideIngredient` |

### JEI (Recipes)

| Action | Key | Internal name |
|---|---|---|
| Previous Recipe | Backspace | `key.jei.recipeBack` |
| Previous Recipe Page | Page Up | `key.jei.previousRecipePage` |
| Next Recipe Page | Page Down | `key.jei.nextRecipePage` |
| Pause Recipe Ingredient Cycling | Left Shift | `key.jei.pauseRecipeCycling` |
| Previous Recipe Category | SHIFT + Page Up | `key.jei.previousCategory` |
| Next Recipe Category | SHIFT + Page Down | `key.jei.nextCategory` |
| Close Recipes GUI | Escape | `key.jei.closeRecipeGui` |

### Sorted

| Action | Key | Internal name |
|---|---|---|
| Sorted: Open Find Items | ALT + O | `key.sorted.search` |
| Sorted: Item gestures (hold) | Left Alt | `key.sorted.item_gestures` |

### Immersive Engineering

| Action | Key | Internal name |
|---|---|---|
| Magnetic Shield Glove (doubletap) | S | `key.immersiveengineering.magnetEquip` |
| Zoom with the Railgun | Middle Button | `key.immersiveengineering.railgunZoom` |

### Combat Roll

| Action | Key | Internal name |
|---|---|---|
| Roll | R | `keybinds.combat_roll.roll` |

### Ponder

| Action | Key | Internal name |
|---|---|---|
| Ponder | W | `key.ponder.ponder` |

### Archie’s Dinosaurs Key Bindings

| Action | Key | Internal name |
|---|---|---|
| Use Armor Ability | ; | `ec_ad.armor` |
| Primary Mount Attack | Left Button | `ec_ad.mount_primary_attack` |
| Special Mount Attack | Right Button | `ec_ad.mount_special_attack` |

### Diorama

| Action | Key | Internal name |
|---|---|---|
| Open map | M | `key.diorama.open_map` |
| Add waypoint here | ALT + B | `key.diorama.new_waypoint` |
| Waypoint list | ALT + M | `key.diorama.waypoints` |
| Zoom minimap in | = | `key.diorama.zoom_in` |

### Icy's Better Horses

| Action | Key | Internal name |
|---|---|---|
| Horse Whistle / Info | . | `key.icys-better-horses.call` |
| Horse Command Wheel | , | `key.icys-better-horses.radial` |
| Manage Horses | ALT + . | `key.icys-better-horses.manage` |
| Horse Walk Cycle (gear up) | Up Arrow | `key.icys-better-horses.gear` |
| Horse Walk Cycle (gear down) | Down Arrow | `key.icys-better-horses.gear_down` |
| Rear Horse | Left Arrow | `key.icys-better-horses.rear` |
| Free Look (hold while riding) | Left Control | `key.icys-better-horses.free_look` |
| Open Cart | ALT + , | `key.icys-better-horses.cart_menu` |
| Switch Horse / Player Inventory | ALT + E | `key.icys-better-horses.rider_panel` |
| Toggle Horse Charge | Right Arrow | `key.icys-better-horses.charge` |

### Occultism

| Action | Key | Internal name |
|---|---|---|
| Open Satchel | ALT + S | `key.occultism.backpack` |
| Open Ender Satchel | ALT + Z | `key.occultism.ender_bag` |
| Open Storage Accessor | ALT + N | `key.occultism.storage_remote` |

### NTGL Weapons

| Action | Key | Internal name |
|---|---|---|
| Reload | X | `key.ntgl.reload` |
| Unload | Insert | `key.ntgl.unload` |
| Modify Attachments | ALT + X | `key.ntgl.attachments` |
| Fire Select | Home | `key.ntgl.fire_select` |
| Ammo Select | End | `key.ntgl.ammo_select` |
| Melee Attack | CTRL + X | `key.ntgl.melee` |
| Show key tips | F4 | `key.ntgl.key_tips` |

### Create Simulated

| Action | Key | Internal name |
|---|---|---|
| Physics Staff Rotate Mode | Tab | `simulated.keyinfo.rotate_mode` |

### Protection Pixel

| Action | Key | Internal name |
|---|---|---|
| Armor Load Platform | Right Shift | `key.protection_pixel.armortabletrigger` |
| Active | Space | `key.protection_pixel.wingfly` |
| Flyfoward | W | `key.protection_pixel.flyfoward` |

### Cataclysm Key Category

| Action | Key | Internal name |
|---|---|---|
| Cataclysm Ability | [ | `key.cataclysm.ability` |
| Cataclysm Helmet Ability | ] | `key.cataclysm.helmet_ability` |
| Cataclysm Chestplate Ability | Y | `key.cataclysm.chestplate_ability` |
| Cataclysm Boots Ability | \ | `key.cataclysm.boots_ability` |

### Legendary Survival Overhaul

| Action | Key | Internal name |
|---|---|---|
| Show Description | Left Shift | `key.legendarysurvivaloverhaul.added_desc` |
| Show Body Health | ALT + J | `key.legendarysurvivaloverhaul.body_health` |

### Curios

| Action | Key | Internal name |
|---|---|---|
| Open/Close Curios Inventory | G | `key.curios.open.desc` |

### Ars Nouveau

| Action | Key | Internal name |
|---|---|---|
| (Spell Book) Open Book | C | `key.ars_nouveau.open_book` |
| Toggle Selection HUD | ALT + V | `key.ars_nouveau.selection_hud` |
| (Spell Book) Next Slot | X | `key.ars_nouveau.next_slot` |
| (Spell Book) Previous Slot | Z | `key.ars_nouveau.previous_slot` |
| Head Curio Menu | ALT + G | `key.ars_nouveau.head_curio_hotkey` |
| Open Documentation | Left Control | `key.ars_nouveau.open_documentation` |

### HDR Mod

| Action | Key | Internal name |
|---|---|---|
| Open Config Menu | F9 | `key.hdr_mod.open_config_menu` |
| Take HDR Screenshot | F10 | `key.hdr_mod.take_hdr_screenshot` |

### FTB Quests

| Action | Key | Internal name |
|---|---|---|
| Open Quests | J | `key.ftbquests.quests` |

### FTB Quests (GUI)

| Action | Key | Internal name |
|---|---|---|
| Zoom In | = | `key.ftbquests.gui.zoom_in` |
| Reset Zoom | 0 | `key.ftbquests.gui.zoom_reset` |
| Next Chapter | Tab | `key.ftbquests.gui.next_chapter` |
| Previous Chapter | SHIFT + Tab | `key.ftbquests.gui.prev_chapter` |
| Recenter GUI | Space | `key.ftbquests.gui.recenter` |
| Search | CTRL + F | `key.ftbquests.gui.search` |
| See Extended Quest Info | F1 | `key.ftbquests.gui.extended_info` |
| Move Selection / Scroll Up | Up Arrow | `key.ftbquests.gui.move_up` |
| Move Selection / Scroll Down | Down Arrow | `key.ftbquests.gui.move_down` |
| Move Selection / Scroll Left | Left Arrow | `key.ftbquests.gui.move_left` |
| Move Selection / Scroll Right | Right Arrow | `key.ftbquests.gui.move_right` |
| Player Preferences | CTRL + P | `key.ftbquests.gui.player_prefs` |

### FTB Quests (GUI Editor Mode)

| Action | Key | Internal name |
|---|---|---|
| Undo | CTRL + Z | `key.ftbquests.gui_editor.undo` |
| Redo | CTRL + Y | `key.ftbquests.gui_editor.redo` |
| Select All | CTRL + A | `key.ftbquests.gui_editor.select_all` |
| Select None | CTRL + D | `key.ftbquests.gui_editor.select_none` |
| Delete Hovered / Selected | Delete | `key.ftbquests.gui_editor.delete` |
| Force-delete Hovered / Selected | SHIFT + Delete | `key.ftbquests.gui_editor.force_delete` |
| Toggle Crosshairs | CTRL + R | `key.ftbquests.gui_editor.toggle_crosshairs` |
| Copy | CTRL + C | `key.ftbquests.gui_editor.copy` |
| Paste | CTRL + V | `key.ftbquests.gui_editor.paste` |
| Open Reward Table Editor | CTRL + T | `key.ftbquests.gui_editor.reward_tables` |
| Force-complete Hovered | ALT + C | `key.ftbquests.gui_editor.complete_object` |
| Force-reset Hovered | ALT + R | `key.ftbquests.gui_editor.reset_object` |
| Save Quests Now | CTRL + S | `key.ftbquests.gui_editor.save` |
| Reload Theme | F5 | `key.ftbquests.gui_editor.reload_theme` |

### FTB Quests (Quest View Panel)

| Action | Key | Internal name |
|---|---|---|
| Edit Title | T | `key.ftbquests.gui_quest_panel.edit_title` |
| Edit Subtitle | S | `key.ftbquests.gui_quest_panel.edit_subtitle` |
| Edit Description | D | `key.ftbquests.gui_quest_panel.edit_desc` |
| Insert Page Break | P | `key.ftbquests.gui_quest_panel.add_page_break` |
| Insert Line | L | `key.ftbquests.gui_quest_panel.add_line` |
| Insert Image | I | `key.ftbquests.gui_quest_panel.add_image` |
| Edit Quest Properties | Q | `key.ftbquests.gui_quest_panel.edit_quest_props` |

### Backpacked

| Action | Key | Internal name |
|---|---|---|
| Open Backpack | B | `key.backpacked.open_backpack` |
| Open Management | ALT + K | `key.backpacked.open_management` |

### Create

| Action | Key | Internal name |
|---|---|---|
| Focus Schematic Overlay | Left Alt | `create.keyinfo.toolmenu` |
| Access Nearby Toolboxes | Left Alt | `create.keyinfo.toolbelt` |
| Shift Modifier | Left Shift | `create.keyinfo.shift_modifier` |
| Ctrl Modifier | Left Control | `create.keyinfo.ctrl_modifier` |
| Alt Modifier | Left Alt | `create.keyinfo.alt_modifier` |

### Jade

| Action | Key | Internal name |
|---|---|---|
| Open Config | Keypad 0 | `key.jade.config` |
| Show Overlay | Keypad 1 | `key.jade.show_overlay` |
| Toggle Fluid | Keypad 2 | `key.jade.toggle_liquid` |
| Show Recipes | Keypad 3 | `key.jade.show_recipes` |
| Show Uses | Keypad 4 | `key.jade.show_uses` |
| Narrate | Keypad 5 | `key.jade.narrate` |
| Show Details | Left Shift | `key.jade.show_details` |

### key.categories.thaumaturge

| Action | Key | Internal name |
|---|---|---|
| Open Thaumonomicon | N | `key.thaumaturge.thaumonomicon` |
| Change Wand Focus | H | `key.thaumaturge.change_focus` |
| Activate Hover Harness | ALT + F | `key.thaumaturge.toggle_hover` |
| Misc Wand Toggle | ALT + H | `key.thaumaturge.misc_toggle` |

### L_Ender 's Delight

| Action | Key | Internal name |
|---|---|---|
| Open Stat GUI | ALT + L | `key.lendersdelight.open_stat` |

### Deployer

| Action | Key | Internal name |
|---|---|---|
| Open Value Edit Box | Middle Button | `deployer.key.value_edit_box` |

### Create: Thaumaturgy

| Action | Key | Internal name |
|---|---|---|
| Aura View: Switch Mode on Hovered Goggles | Left Alt | `key.create_thaumaturgy.aura_view_hovered` |
| Aura View: Switch Mode | U | `key.create_thaumaturgy.aura_view_mode` |
| Aura View: Mark This Chunk | ALT + I | `key.create_thaumaturgy.aura_view_mark` |
| Signs of Flux: Off / On | O | `key.create_thaumaturgy.flux_signs` |

### Legendary Monsters Key Category

| Action | Key | Internal name |
|---|---|---|
| Legendary Monsters Boots Ability | \ | `key.legendary_monsters.fiery_boots_ability` |
| Legendary Monsters Chestplate Ability | Y | `key.legendary_monsters.mossy_chestplate_ability` |
| key.legendary_monsters.roar_ability | [ | `key.legendary_monsters.roar_ability` |
| key.legendary_monsters.helmet_ability | ] | `key.legendary_monsters.helmet_ability` |

### Iron's Spells 'n Spellbooks - General

| Action | Key | Internal name |
|---|---|---|
| Spell Wheel Hold | ` | `key.irons_spellbooks.spell_wheel` |
| Cast Selected Spell | V | `key.irons_spellbooks.spellbook_cast` |
| Spell Bar Scroll Modifier | Left Alt | `key.irons_spellbooks.spell_bar_modifier` |

### Wan's Ancient Beasts

| Action | Key | Internal name |
|---|---|---|
| Special Ability | ' | `key.wan_ancient_beasts.special_ability` |

### key.categories.tyzs_skills

| Action | Key | Internal name |
|---|---|---|
| Open Skill Menu | I | `key.tyzs_skills.open_menu` |

### Shoulder Surfing

| Action | Key | Internal name |
|---|---|---|
| Adjust Camera Down | ALT + Page Down | `key.shouldersurfing.adjust_camera_down` |
| Adjust Camera In | ALT + Home | `key.shouldersurfing.adjust_camera_in` |
| Adjust Camera Left | ALT + Left Arrow | `key.shouldersurfing.adjust_camera_left` |
| Adjust Camera Out | ALT + End | `key.shouldersurfing.adjust_camera_out` |
| Adjust Camera Right | ALT + Right Arrow | `key.shouldersurfing.adjust_camera_right` |
| Adjust Camera Up | ALT + Page Up | `key.shouldersurfing.adjust_camera_up` |
| Swap Shoulder | ALT + F5 | `key.shouldersurfing.swap_shoulder` |

## Not set

146 more actions have no key. Set one in Options, Controls, Key Binds if you want it.

## Keys used more than once

Create, the spell mods and the guns only listen while you hold their item, ride or look at their block, so most of these never meet. `GUI` keys only count in a window.

| Key | Actions |
|---|---|
| \ | Cataclysm Boots Ability (Cataclysm Key Category), Legendary Monsters Boots Ability (Legendary Monsters Key Category) |
| C | Save Hotbar Activator (Creative Mode), (Spell Book) Open Book (Ars Nouveau) |
| CTRL + F (GUI) | Select Search Bar (JEI (Overlays)), Search (FTB Quests (GUI)) |
| Left Alt | Focus Schematic Overlay (Create), Access Nearby Toolboxes (Create), Alt Modifier (Create), Spell Bar Scroll Modifier (Iron's Spells 'n Spellbooks - General) |
| Left Alt (GUI) | Sorted: Item gestures (hold) (Sorted), Lock slot (hold and click) (Nexus Inventory), Aura View: Switch Mode on Hovered Goggles (Create: Thaumaturgy) |
| [ | Cataclysm Ability (Cataclysm Key Category), key.legendary_monsters.roar_ability (Legendary Monsters Key Category) |
| Left Control | Sprint (Movement), Free Look (hold while riding) (Icy's Better Horses), Open Documentation (Ars Nouveau), Ctrl Modifier (Create) |
| Left Shift | Sneak (Movement), Shift Modifier (Create), Show Details (Jade) |
| Left Shift (GUI) | Pause Recipe Ingredient Cycling (JEI (Recipes)), Show Description (Legendary Survival Overhaul) |
| ] | Cataclysm Helmet Ability (Cataclysm Key Category), key.legendary_monsters.helmet_ability (Legendary Monsters Key Category) |
| S | Walk Backwards (Movement), Magnetic Shield Glove (doubletap) (Immersive Engineering) |
| Space | Jump (Movement), Active (Protection Pixel) |
| Tab | List Players (Multiplayer), Physics Staff Rotate Mode (Create Simulated) |
| W | Walk Forwards (Movement), Ponder (Ponder), Flyfoward (Protection Pixel) |
| X | Load Hotbar Activator (Creative Mode), Reload (NTGL Weapons), Reload (Gameplay), (Spell Book) Next Slot (Ars Nouveau) |
| ALT + X | Modify Attachments (NTGL Weapons), Open Gun Modifiers (Gameplay) |
| Y | Cataclysm Chestplate Ability (Cataclysm Key Category), Legendary Monsters Chestplate Ability (Legendary Monsters Key Category) |
| Left Button | Attack/Destroy (Gameplay), Primary Mount Attack (Archie’s Dinosaurs Key Bindings) |
| Left Button (GUI) | Show Recipe for Hovered Ingredient (Alternate) (JEI (Hovering With Mouse)), Cheat One Item (JEI (Cheat Mode)) |
| CTRL + Left Button (GUI) | Craft Bookmarked Recipe (Many) (JEI (Hovering With Mouse)), Toggle Cheat Mode (JEI (Hovering With Mouse Over Config Button)), Hide Ingredient (JEI (Edit Mode)) |
| SHIFT + Left Button (GUI) | Craft Bookmarked Recipe (One) (JEI (Hovering With Mouse)), Quick Move Ghost Item (JEI (Hovering With Mouse)), Cheat One Stack (JEI (Cheat Mode)) |
| Middle Button | Pick Block (Gameplay), Zoom with the Railgun (Immersive Engineering), Open Value Edit Box (Deployer) |
| Right Button | Use Item/Place Block (Gameplay), Special Mount Attack (Archie’s Dinosaurs Key Bindings) |
| Right Button (GUI) | Show Uses for Hovered Ingredient (Alternate) (JEI (Hovering With Mouse)), Clear Search Filter (JEI (Search Filter)), Cheat One Item (Alternate) (JEI (Cheat Mode)) |
| CTRL + Right Button (GUI) | Toggle Hide Ingredients When Not Searching (JEI (Hovering With Mouse Over Config Button)), Hide Ingredient (With Wildcard) (JEI (Edit Mode)) |
