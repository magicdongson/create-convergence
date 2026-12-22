package dev.convergence.thinoutline;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

@Mod(value = "thinoutline", dist = Dist.CLIENT)
public final class ThinOutline {
    private static final ModConfigSpec.DoubleValue THICKNESS;
    private static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        THICKNESS = b.comment("Thickness of the block outline and other default lines, in pixels on a 1080p-high screen.",
                "It scales with screen height. Vanilla uses 2.5 and scales with width.")
                .defineInRange("thickness", 1.0, 0.25, 10.0);
        SPEC = b.build();
    }

    public ThinOutline(ModContainer c) {
        c.registerConfig(ModConfig.Type.CLIENT, SPEC);
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    /** Replaces the width vanilla just set for lines that do not ask for their own. */
    public static void apply() {
        if (SPEC.isLoaded()) {
            float scale = Minecraft.getInstance().getWindow().getHeight() / 1080.0F;
            RenderSystem.lineWidth(Math.max(0.25F, (float) (THICKNESS.get() * scale)));
        }
    }
}
