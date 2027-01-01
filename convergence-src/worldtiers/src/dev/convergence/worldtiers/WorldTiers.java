package dev.convergence.worldtiers;

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

/** The world answers to milestones. No registry entries and no packets of our own, so a client without this mod can join. */
@Mod(WorldTiers.ID)
public final class WorldTiers {
    static final String ID = "worldtiers";
    static final Logger LOG = LogUtils.getLogger();

    public WorldTiers(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.register(Deeds.class);
        NeoForge.EVENT_BUS.register(SpawnGate.class);
        NeoForge.EVENT_BUS.register(Elites.class);
        NeoForge.EVENT_BUS.register(Mounds.class);
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SpawnFix::placements);
        NeoForge.EVENT_BUS.addListener(SpawnFix::position);
        NeoForge.EVENT_BUS.addListener(TierCommand::register);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener((ResourceManagerReloadListener) Tiers::load));
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> TierData.current = TierData.of(e.getServer()).tier());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> TierData.current = 0);
    }
}
