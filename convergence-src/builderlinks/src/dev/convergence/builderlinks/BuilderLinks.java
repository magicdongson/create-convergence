package dev.convergence.builderlinks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(BuilderLinks.ID)
public class BuilderLinks {
    public static final String ID = "builderlinks";

    public BuilderLinks(IEventBus bus, Dist dist) {
        Panes.TYPES.register(bus);
        PaneCamo.init(bus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Panes::onClick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Frames::onClick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent e) -> { if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel l && Thin.parts(Thin.at(l, e.getPos())) != null) Thin.poke(l, e.getPos()); });
        if (dist.isClient()) ClientLinks.init(bus);
    }
}
