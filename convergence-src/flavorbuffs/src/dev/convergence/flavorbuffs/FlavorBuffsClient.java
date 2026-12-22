package dev.convergence.flavorbuffs;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class FlavorBuffsClient {
    static void init(ModContainer c) {
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
