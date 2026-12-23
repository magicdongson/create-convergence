package dev.convergence.flavorbuffs;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class FlavorBuffsClient {
    static void init(net.neoforged.bus.api.IEventBus bus, ModContainer c) {
        bus.addListener(DrinkBadge::register);
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
