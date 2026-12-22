package dev.convergence.blockxp;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

final class BlockXpClient {
    static void init(ModContainer c) {
        c.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
