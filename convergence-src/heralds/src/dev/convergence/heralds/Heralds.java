package dev.convergence.heralds;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Heralds.ID)
public final class Heralds {
    public static final String ID = "heralds";
    static final Logger LOG = LoggerFactory.getLogger(ID);

    public Heralds(IEventBus bus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        bus.addListener(Net::register);
        NeoForge.EVENT_BUS.register(Watch.class);
        NeoForge.EVENT_BUS.register(Hunt.class);
        if (FMLEnvironment.dist.isClient()) dev.convergence.heralds.client.Client.init(bus, mod);
    }
}
