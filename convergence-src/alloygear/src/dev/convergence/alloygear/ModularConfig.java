package dev.convergence.alloygear;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The server's rules for modular tools, in config/alloygear-server.toml. Clients get them from the server. Heads, metals and handle bonuses are in alloygear_modular.json. */
final class ModularConfig {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ONLY_PRESS, BROKEN_HEAD, RETURN_HANDLE;
    static final ModConfigSpec.IntValue LEVELS;
    static final ModConfigSpec.DoubleValue COST, MENDING, HANDLE_BONUS;

    static {
        var b = new ModConfigSpec.Builder().translation("alloygear.configuration.assemblyLevels");
        LEVELS = b.comment("Levels an anvil takes to join a head and a handle, or to change a handle.").defineInRange("assemblyLevels", 1, 1, 39);
        RETURN_HANDLE = b.translation("alloygear.configuration.returnOldHandle").comment("Changing a handle gives the old one back.").define("returnOldHandle", true);
        HANDLE_BONUS = b.translation("alloygear.configuration.handleBonus").comment("How strong the handles' bonuses are. 0 turns them off.").defineInRange("handleBonus", 1.0, 0.0, 5.0);
        BROKEN_HEAD = b.translation("alloygear.configuration.brokenHeads").comment("A tool that breaks leaves its broken head. Off: it is gone, as in vanilla.").define("brokenHeads", true);
        COST = b.translation("alloygear.configuration.repairMetal").comment("Metal for a full repair, as a share of what the head was cast from, rounded up (a pickaxe: 3 ingots, so half is 2).").defineInRange("repairMetal", 0.5, 0.25, 10.0);
        ONLY_PRESS = b.translation("alloygear.configuration.onlyPressRepairs").comment("Metal tools are repaired by a Mechanical Press only: not by anvils, grindstones, the crafting grid, Mending or other mods. Void metal and aeternium still mend themselves slowly.").define("onlyPressRepairs", true);
        MENDING = b.translation("alloygear.configuration.mendingBonus").comment("While only the press repairs, Mending makes each ingot restore this much more.").defineInRange("mendingBonus", 0.5, 0.0, 5.0);
        SPEC = b.build();
    }

    /** Item lists build tooltips before a world has loaded its config. */
    static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }

    private ModularConfig() {}
}
