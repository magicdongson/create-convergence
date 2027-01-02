package dev.convergence.nexus.client;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Personal look and behaviour, saved in config/nexus-client.toml. */
public final class ClientConfig {
    public enum Theme { DARK, VANILLA, TRANSPARENT, DARK_TRANSPARENT }
    public enum Preview { OFF, SHIFT, ALWAYS }

    public static final List<String> DEFAULT_ORDER = List.of("character", "equipment", "accessories", "books", "backpacks", "magic", "skills",
            "survival", "storage", "quests", "travel", "reference");

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue REPLACE, STATIONS, STATIONS_HERE, BACKPACKED, OTHERS, MOUNTS, STORAGE, TERMINALS, CAPACITY, PANE_ADDS, DESCRIPTIONS, RETURN, MODEL, EFFECTS, ACCESSORIES_PANE, PACK_TABS, SEARCH_DIM, SEARCH_TOOLTIPS,
            SEARCH_FOCUS, SEARCH_CLEAR, PROTECT_LOCKED, TOOL_LINES, TOOL_OVERLAYS, OVERLAYS, BELT_SCROLL, BELT_PICK, CONFIRM_SKILLS;
    public static final ModConfigSpec.EnumValue<Theme> THEME;
    public static final ModConfigSpec.EnumValue<Preview> PREVIEW;
    public static final ModConfigSpec.IntValue PANES, SCALE, ROWS, OFFSET_X, OFFSET_Y;
    /** Page Nexus opens on: a tab id, or "last". */
    public static final ModConfigSpec.ConfigValue<String> START;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ORDER, HIDDEN, OFF, OVERLAYS_OFF, LANDING, STATION_SCREENS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("general");
        REPLACE = b.comment("Open Nexus instead of the survival inventory. The vanilla one stays reachable from a button in Nexus.").define("replaceInventory", true);
        RETURN = b.comment("Come back to Nexus after closing another mod's screen that was opened from it.").define("returnToNexus", true);
        BACKPACKED = b.comment("Open worn backpacks in Nexus, also with Backpacked's own keys. Off: Backpacked opens its own screen.").define("openBackpacksHere", true);
        OTHERS = b.comment("Open the skill tree and the body screen as Nexus pages, also with those mods' own keys.").define("openSkillsAndBodyHere", true);
        MOUNTS = b.comment("Open the inventories of horses, llamas, elephants and other animals as a Nexus page.").define("openMountsHere", true);
        STORAGE = b.comment("Open chests, barrels, shulker boxes, hoppers and other plain storage as a Nexus page.").define("openStorageHere", true);
        STATIONS_HERE = b.comment("Open furnaces, smokers, smelters, brewing stands and cooking pots as a Nexus page.").define("openStationsHere", true);
        TERMINALS = b.comment("Open Storage Terminals and Crafting Terminals as a Nexus page.").define("openTerminalsHere", true);
        CAPACITY = b.comment("Show how full the storage is, as a bar above the items of a terminal.").define("storageCapacityBar", true);
        CONFIRM_SKILLS = b.comment("Ask before a skill of Tyz's Skills is bought or refunded, in its own screen too.").define("confirmSkills", true);
        PROTECT_LOCKED = b.comment("Also protect locked slots outside Nexus: shift-clicks in chests and the drop key.").define("protectLockedEverywhere", true);
        b.pop().push("interface");
        THEME = b.comment("Look of the screen.").defineEnum("theme", Theme.DARK);
        SCALE = b.comment("GUI scale while Nexus is open. 0 uses the game's setting.").defineInRange("guiScale", 0, 0, 8);
        ROWS = b.comment("Rows of the upper page. Fewer are used when the window is too low.").defineInRange("pageRows", 5, 4, 9);
        OFFSET_X = b.comment("Move the screen sideways, in GUI pixels.").defineInRange("offsetX", 0, -400, 400);
        OFFSET_Y = b.comment("Move the screen up or down, in GUI pixels.").defineInRange("offsetY", 0, -200, 200);
        STATIONS = b.comment("Show furnaces, anvils and other workstations in the look of Nexus. Each keeps its own screen and all it does.").define("stationsInThisLook", true);
        STATION_SCREENS = b.comment("Which screens are meant: their classes. Those of the game itself by their short name.")
                .defineListAllowEmpty("stationScreens", List.of("FurnaceScreen", "BlastFurnaceScreen", "SmokerScreen", "AnvilScreen", "SmithingScreen", "GrindstoneScreen", "StonecutterScreen", "CartographyTableScreen", "LoomScreen", "EnchantmentScreen", "BrewingStandScreen", "CraftingScreen", "CrafterScreen", "org.betterx.betterend.client.gui.EndStoneSmelterScreen",
                        "vectorwing.farmersdelight.client.gui.CookingPotScreen",
                        "com.molybdenum.alloyed.client.screen.ForgeScreen",
                        "io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilScreen",
                        "io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableScreen",
                        "io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeScreen",
                        "sfiomn.legendarysurvivaloverhaul.client.screens.SewingTableScreen",
                        "xfacthd.framedblocks.client.screen.FramingSawScreen",
                        "xfacthd.framedblocks.client.screen.PoweredFramingSawScreen",
                        "com.enzonic.aeronauticswinds.client.loft.SailLoftScreen",
                        "blusunrize.immersiveengineering.client.gui.AlloySmelterScreen",
                        "blusunrize.immersiveengineering.client.gui.CokeOvenScreen",
                        "blusunrize.immersiveengineering.client.gui.BlastFurnaceScreen",
                        "sfiomn.legendarysurvivaloverhaul.client.screens.ThermalScreen"), () -> "", o -> o instanceof String);
        MODEL = b.comment("Show the character.").define("characterModel", true);
        EFFECTS = b.comment("Show active effects under the character.").define("effects", true);
        ACCESSORIES_PANE = b.comment("Offer the accessory slots in the left pane too.").define("accessoriesPane", true);
        PACK_TABS = b.comment("One tab per equipped backpack. Off: a single tab for the first one.").define("tabPerBackpack", true);
        DESCRIPTIONS = b.comment("Explain enchantments and effects in tooltips while Shift is held.").define("describeOnShift", true);
        PREVIEW = b.comment("Large preview of the item under the mouse, in the left pane.").defineEnum("itemPreview", Preview.SHIFT);
        LANDING = b.comment("Panels on the left when the inventory opens, one to three of: model, search, craft, accessories. Or last for those that were open before.")
                .defineListAllowEmpty("landingPanels", List.of("model"), () -> "", o -> o instanceof String);
        PANES = b.comment("How many of those panels can be open side by side, as far as the window has room.").defineInRange("panelsAtOnce", 3, 1, 3);
        PANE_ADDS = b.comment("A click on a panel's button opens or closes it beside the others. Off: the click switches to that panel, and Shift or the right mouse button adds it.").define("clickAddsPanel", false);
        b.pop().push("tools");
        TOOL_LINES = b.comment("Show season, temperature, wind and speed under Diorama's minimap while those tools are equipped or carried.").define("linesUnderMinimap", true);
        TOOL_OVERLAYS = b.comment("Let Immersive Overlays see equipped tools, and hide its boxes for what the minimap already shows.").define("feedImmersiveOverlays", true);
        OVERLAYS = b.comment("Show tool overlays at all: the minimap, the lines under it, Immersive Overlays' boxes and the body temperature. There is a key for this.").define("showOverlays", true);
        OVERLAYS_OFF = b.comment("Tools whose overlay is turned off: compass, map, clock, calendar, thermometer, speedometer, wind.")
                .defineListAllowEmpty("overlaysOff", List.of(), () -> "", o -> o instanceof String);
        BELT_SCROLL = b.comment("The scroll wheel also reaches the extra tool slot, between the last and the first slot of the hotbar.").define("scrollToToolSlot", true);
        BELT_PICK = b.comment("A short press of the tool slot key takes the equipped tool that fits the block you look at, or for a mob the sword, else the axe, else the knife.").define("toolForBlock", true);
        b.pop().push("tabs");
        START = b.comment("Page the inventory opens on: one of the tabs below, or last for the one that was open before.").define("openOn", "equipment");
        ORDER = b.comment("Tab order.").defineListAllowEmpty("order", DEFAULT_ORDER, () -> "", o -> o instanceof String);
        HIDDEN = b.comment("Tabs that are turned off.").defineListAllowEmpty("hidden", List.of(), () -> "", o -> o instanceof String);
        OFF = b.comment("Information panels that are turned off, by adapter id (irons_spellbooks, thaumaturge, waystones...).")
                .defineListAllowEmpty("disabledPanels", List.of(), () -> "", o -> o instanceof String);
        b.pop().push("search");
        SEARCH_DIM = b.comment("Darken items that do not match the search.").define("dimOthers", true);
        SEARCH_TOOLTIPS = b.comment("Search in tooltips as well as names.").define("searchTooltips", false);
        SEARCH_FOCUS = b.comment("Put the cursor in the search box when its pane opens.").define("focusOnOpen", true);
        SEARCH_CLEAR = b.comment("Empty the search boxes when an inventory is closed or another one is opened. Off: the search stays until you change it.").define("clearOnClose", true);
        b.pop();
        SPEC = b.build();
    }

    private ClientConfig() {}

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }

    public static <T> void set(ModConfigSpec.ConfigValue<T> v, T value) {
        if (!SPEC.isLoaded()) return;
        v.set(value);
        SPEC.save();
    }

    /** Saved order. Tabs added by an update go behind the tab they follow in the default order. */
    public static List<String> order() {
        List<String> l = new ArrayList<>();
        for (String s : get(ORDER)) if (DEFAULT_ORDER.contains(s) && !l.contains(s)) l.add(s);
        for (int i = 0; i < DEFAULT_ORDER.size(); i++)
            if (!l.contains(DEFAULT_ORDER.get(i))) l.add(i == 0 ? 0 : l.indexOf(DEFAULT_ORDER.get(i - 1)) + 1, DEFAULT_ORDER.get(i));
        return l;
    }

    public static boolean has(ModConfigSpec.ConfigValue<List<? extends String>> list, String id) { return get(list).contains(id); }

    public static void toggle(ModConfigSpec.ConfigValue<List<? extends String>> list, String id) {
        List<String> l = new ArrayList<>(get(list));
        if (!l.remove(id)) l.add(id);
        set(list, l);
    }
}
