package dev.convergence.packview;

import java.util.LinkedHashMap;
import java.util.Map;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = PackView.ID, dist = Dist.CLIENT)
public final class PackView {
    public static final String ID = "packview";
    public static final String[] PANELS = {"curios", "backpack", "skills", "irons", "ars"};

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED;
    static final Map<String, ModConfigSpec.BooleanValue> SHOW = new LinkedHashMap<>();
    static final Map<String, ModConfigSpec.BooleanValue> COLLAPSED = new LinkedHashMap<>();

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Draw the side panels beside the player inventory.").define("enabled", true);
        b.push("show");
        for (String p : PANELS) SHOW.put(p, b.comment("Show the " + p + " panel (only when its mod is loaded).").define(p, true));
        b.pop().push("collapsed");
        for (String p : PANELS) COLLAPSED.put(p, b.comment("Collapsed state; toggled by clicking the panel header.").define(p, false));
        b.pop();
        SPEC = b.build();
    }

    public PackView(ModContainer c) {
        c.registerConfig(ModConfig.Type.CLIENT, SPEC);
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.register(Overlay.class);
    }

    public static boolean ready() { return SPEC.isLoaded(); }
    public static boolean enabled() { return !ready() || ENABLED.get(); }
    public static boolean shown(String id) { return !ready() || SHOW.get(id).get(); }
    public static boolean collapsed(String id) { return ready() && COLLAPSED.get(id).get(); }

    public static void toggle(String id) {
        if (!ready()) return;
        ModConfigSpec.BooleanValue v = COLLAPSED.get(id);
        v.set(!v.get());
        SPEC.save();
    }
}
