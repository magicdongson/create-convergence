package dev.convergence.bossbags;

import java.util.List;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Client: the picture follows the kind of boss, the cord and the seal have the boss's own colour. */
final class Looks {
    /** In the order of the models, see tools/bossbag_art.py. */
    static final List<String> ALL = List.of("plain", "flame", "sea", "void", "undead", "machine", "sand", "eldritch", "wild", "frost", "sky", "sculk");

    private Looks() {}

    static void init(IEventBus bus) {
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> ItemProperties.register(BossBags.BAG.get(), ResourceLocation.fromNamespaceAndPath(BossBags.ID, "look"), (s, level, who, seed) -> {
            var c = s.get(BossBags.CLAIM.get());
            return c == null ? 0 : Math.max(0, ALL.indexOf(c.look())) / 100F;
        })));
        bus.addListener((RegisterColorHandlersEvent.Item e) -> e.register((s, layer) -> layer != 1 ? -1 : s.get(BossBags.CLAIM.get()) instanceof BossBags.Claim c ? 0xFF000000 | c.color() : 0xFFC8A860, BossBags.BAG.get()));
    }
}
