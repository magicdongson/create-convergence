package dev.convergence.nexus;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Rules decided by the server. NeoForge sends SERVER configs to every client on login. */
public final class ServerConfig {
    public enum CraftingGrid { GRID_2X2, NEEDS_CRAFTING_TABLE, GRID_3X3 }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<CraftingGrid> CRAFTING;
    public static final ModConfigSpec.BooleanValue TRASH, ROTATE, LOCKING, TOOLS_F3, TOOLS_MINIMAP;
    public static final ModConfigSpec.DoubleValue LIMB_SHARE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_MODULES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        CRAFTING = b.comment("Crafting grid in the Nexus inventory.",
                        "GRID_2X2: like the vanilla inventory. NEEDS_CRAFTING_TABLE: 3x3 while a crafting table is in the inventory. GRID_3X3: always 3x3.")
                .defineEnum("craftingGrid", CraftingGrid.NEEDS_CRAFTING_TABLE);
        TRASH = b.comment("Show the trash slot. It keeps the last stack until another one replaces it or the screen closes.").define("trashSlot", true);
        ROTATE = b.comment("Allow rotating the inventory rows with one button.").define("rotateRows", true);
        LOCKING = b.comment("Allow players to lock inventory slots.").define("slotLocking", true);
        TOOLS_F3 = b.comment("The F3 screen shows position, biome, day and so on only with the matching tool equipped or carried. Creative and spectator mode are exempt.")
                .define("debugScreenNeedsTools", true);
        TOOLS_MINIMAP = b.comment("Diorama's minimap needs a map, and its lines need their tools (compass, clock). Creative and spectator mode are exempt.")
                .define("minimapNeedsTools", true);
        LIMB_SHARE = b.comment("Healing spells also treat injured body parts (Legendary Survival Overhaul): this share of the healing, at no extra food.",
                        "Heals and Blessing of Life treat the most injured part, Healing Circle and Cloud of Regeneration spread it over all injured parts.",
                        "Greater Heal always treats everything completely. 0 turns all of it off.")
                .defineInRange("magicLimbHealingShare", 0.5, 0, 1);
        DISABLED_MODULES = b.comment("Integrations to turn off for everyone: curios, cosmetic_armor, backpacked, body_healing, mounts, storage, terminal.")
                .defineListAllowEmpty("disabledSlotIntegrations", List.of(), () -> "", o -> o instanceof String);
        SPEC = b.build();
    }

    private ServerConfig() {}

    public static boolean on(ModConfigSpec.BooleanValue v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
    public static double limbShare() { return SPEC.isLoaded() ? LIMB_SHARE.get() : LIMB_SHARE.getDefault(); }
    public static CraftingGrid crafting() { return SPEC.isLoaded() ? CRAFTING.get() : CRAFTING.getDefault(); }
    public static boolean moduleOn(String id) { return !SPEC.isLoaded() || !DISABLED_MODULES.get().contains(id); }
}
