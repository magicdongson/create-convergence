package dev.convergence.terminal.client;

import dev.convergence.terminal.BrassTerminal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClientSetup {
    public static void init(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        ModFixes.init(modBus);
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(BrassTerminal.TERMINAL_MENU.get(), TerminalScreen::new));
    }
}
