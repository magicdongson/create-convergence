// SPDX-License-Identifier: GPL-3.0-only
package dev.convergence.mealtime;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

/** Eating animations for every food. Client only: the game itself decides when something is eaten, this only draws the hands meanwhile. */
@Mod(value = "mealtime", dist = Dist.CLIENT)
public final class Mealtime {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;
    static {
        var b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Eating animations in first person").define("enabled", false);
        SPEC = b.build();
    }
    private static final KeyMapping TOGGLE = new KeyMapping("key.mealtime.toggle", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
    static final boolean GECKO = ModList.get().isLoaded("geckolib"), IRIS = ModList.get().isLoaded("iris");

    public Mealtime(IEventBus bus, ModContainer c) {
        c.registerConfig(ModConfig.Type.CLIENT, SPEC);
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((RegisterKeyMappingsEvent e) -> e.register(TOGGLE));
        if (ModList.get().isLoaded("punchy")) bus.addListener((FMLLoadCompleteEvent e) -> e.enqueueWork(Mealtime::punchy));
        // last, so that a mod which draws a hand of its own for its own item goes first
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (RenderHandEvent e) -> { if (on()) Meal.draw(e); });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (TOGGLE.consumeClick()) {
                set(!on());
                var p = Minecraft.getInstance().player;
                if (p != null) p.displayClientMessage(Component.translatable("mealtime.now", on() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF), true);
            }
            if (on()) Meal.update(); else Meal.clear();
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post e) -> {
            if (!(e.getScreen() instanceof AccessibilityOptionsScreen s)) return;
            for (var w : s.children()) if (w instanceof OptionsList l)
                l.addSmall(OptionInstance.createBoolean("mealtime.option", v -> Tooltip.create(Component.translatable("mealtime.option.tip")), on(), Mealtime::set));
        });
    }

    /** Punchy moves the hands as well, also while eating. It is off while a meal is on screen, by its own API (useMinecraftHands would only change the look of its arms). By name, so that it need not be there. */
    private static void punchy() {
        try { Class.forName("punchy.api.PunchyApi").getMethod("disable", String.class, BooleanSupplier.class).invoke(null, "mealtime/meal", (BooleanSupplier) Mealtime::busy); }
        catch (ReflectiveOperationException | LinkageError x) { org.slf4j.LoggerFactory.getLogger("mealtime").warn("Cannot tell Punchy about meals", x); }
    }

    public static boolean on() { return SPEC.isLoaded() && ENABLED.get(); }
    public static void set(boolean v) { ENABLED.set(v); SPEC.save(); if (!v) Meal.clear(); }
    /** Is a meal on screen, so that both hands are taken? */
    public static boolean busy() { return Meal.now != null; }
}
