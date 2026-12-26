package dev.convergence.tetheredcam;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

/** A camera that leaves the body, but never by more than 32 blocks. Client only: the server sees a player who stands still. */
@Mod(value = "tetheredcam", dist = Dist.CLIENT)
public final class TetheredCam {
    public static final double LIMIT = 32;

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.DoubleValue MAX_DISTANCE, SPEED;
    static final ModConfigSpec.BooleanValue THROUGH_BLOCKS, EXIT_ON_DAMAGE;
    static {
        var b = new ModConfigSpec.Builder();
        MAX_DISTANCE = b.comment("How many blocks the camera may be from your body. Never more than 32.").defineInRange("maxDistance", LIMIT, 4, LIMIT);
        SPEED = b.comment("Starting speed in blocks per second. The mouse wheel changes it while you fly.").defineInRange("speed", 10.0, Freecam.SLOWEST, Freecam.FASTEST);
        THROUGH_BLOCKS = b.comment("Fly through blocks. Off: walls stop the camera.").define("throughBlocks", true);
        EXIT_ON_DAMAGE = b.comment("Return to your body as soon as you take damage.").define("exitOnDamage", true);
        SPEC = b.build();
    }

    public static final KeyMapping TOGGLE = new KeyMapping("key.tetheredcam.toggle", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_F6, "key.categories.misc");

    public TetheredCam(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(TOGGLE));
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((ClientTickEvent.Pre e) -> Freecam.tick());
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> Freecam.stop(false));
        bus.addListener(EventPriority.LOWEST, (MovementInputUpdateEvent e) -> Freecam.input(e.getInput()));
        bus.addListener(EventPriority.HIGHEST, (InputEvent.MouseScrollingEvent e) -> {
            if (!Freecam.active()) return;
            Freecam.scroll(e.getScrollDeltaY());
            e.setCanceled(true);
        });
        // the crosshair and the player's reach are in different places now, so clicks do nothing
        bus.addListener(EventPriority.HIGHEST, (InputEvent.InteractionKeyMappingTriggered e) -> {
            if (!Freecam.active()) return;
            e.setSwingHand(false);
            e.setCanceled(true);
        });
        bus.addListener((RenderGuiLayerEvent.Pre e) -> { if (Freecam.active() && e.getName().equals(VanillaGuiLayers.CROSSHAIR)) e.setCanceled(true); });
    }
}
