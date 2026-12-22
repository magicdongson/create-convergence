package dev.convergence.terminal.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import java.lang.reflect.Method;

/** Small client fixes for other mods in the pack. Reflection only, so each one is skipped when its mod is absent. */
final class ModFixes {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int CREATIVE_WIDTH = 195, SURVIVAL_WIDTH = 176, BUTTON_SPACE = 20;

    static void init(IEventBus modBus) {
        if (ModList.get().isLoaded("ntgl")) modBus.addListener(ModFixes::showGunHands);
        if (ModList.get().isLoaded("tyzs_skills")) anchorSkillsButton();
    }

    /** NukaTeam's Gun Lib skips the player's arms whenever Iris is installed, so guns float in the air. */
    private static void showGunHands(FMLLoadCompleteEvent event) {
        try {
            Class.forName("com.nukateam.ntgl.Ntgl").getField("irisLoaded").setBoolean(null, false);
            LOG.info("Gun hands enabled with Iris");
        } catch (ReflectiveOperationException | LinkageError e) {
            LOG.warn("Could not enable gun hands with Iris", e);
        }
    }

    /** Tyz's Skills keeps its inventory button at a fixed screen position, which covers slots in the wider creative menu. */
    private static void anchorSkillsButton() {
        try {
            Class<?> settings = Class.forName("com.tyzsskills.Settings$Client");
            Object x = settings.getField("INVENTORY_X").get(null), y = settings.getField("INVENTORY_Y").get(null);
            Method set = x.getClass().getMethod("set", Object.class);
            NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Pre e) -> {
                Screen s = e.getScreen();
                int panel = s instanceof CreativeModeInventoryScreen ? CREATIVE_WIDTH : s instanceof InventoryScreen ? SURVIVAL_WIDTH : 0;
                if (panel == 0) return;
                try {
                    set.invoke(x, Math.max(0, (s.width - panel) / 2 - BUTTON_SPACE));
                    set.invoke(y, s.height / 2 + 8);
                } catch (ReflectiveOperationException ex) {
                    LOG.warn("Could not place the skills button", ex);
                }
            });
        } catch (ReflectiveOperationException | LinkageError e) {
            LOG.warn("Could not anchor the skills button", e);
        }
    }
}
