package dev.convergence.terminal.client;

import dev.convergence.terminal.BrassTerminal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientSetup {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue LINK, CAPACITY;

    static {
        var b = new ModConfigSpec.Builder();
        b.push("search");
        LINK = b.comment("Terminals and EMI share one search: typing in either filters both.").define("linkEmiSearch", true);
        b.pop().push("display");
        CAPACITY = b.comment("Show how full the storage is, in terminals and at the Stock Keeper. The line on vaults you look at is a setting of Jade.").define("showCapacity", true);
        b.pop();
        SPEC = b.build();
    }

    static boolean linkEmi() { return SPEC.isLoaded() ? LINK.get() : LINK.getDefault(); }
    static boolean capacity() { return SPEC.isLoaded() ? CAPACITY.get() : CAPACITY.getDefault(); }
    static void linkEmi(boolean on) {
        if (!SPEC.isLoaded()) return;
        LINK.set(on);
        SPEC.save();
    }

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        ModFixes.init(modBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(CapacityBar::stockKeeper);
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(BrassTerminal.TERMINAL_MENU.get(), TerminalScreen::new));
    }
}
