package dev.convergence.bossbags;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

/** Every player who hurt a boss gets a bag of their own. The loot itself lies in the world's save (Ledger); the item is only the claim to it, so copies are worth nothing and a lost one can be given again. */
@Mod(BossBags.ID)
public final class BossBags {
    static final String ID = "bossbags";
    static final Logger LOG = LogUtils.getLogger();

    /** The claim on the item: which bag, which issue of it, whose, and how it looks. */
    public record Claim(UUID bag, int issue, UUID owner, String ownerName, ResourceLocation boss, String look, int color) {
        static final Codec<Claim> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("bag").forGetter(Claim::bag), Codec.INT.fieldOf("issue").forGetter(Claim::issue),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Claim::owner), Codec.STRING.fieldOf("owner_name").forGetter(Claim::ownerName), ResourceLocation.CODEC.fieldOf("boss").forGetter(Claim::boss),
                Codec.STRING.fieldOf("look").forGetter(Claim::look), Codec.INT.fieldOf("color").forGetter(Claim::color)).apply(i, Claim::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Claim> STREAM = ByteBufCodecs.fromCodecWithRegistries(CODEC);
    }

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister.DataComponents PARTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    static final java.util.function.Supplier<DataComponentType<Claim>> CLAIM = PARTS.registerComponentType("claim", b -> b.persistent(Claim.CODEC).networkSynchronized(Claim.STREAM));
    static final java.util.function.Supplier<BagItem> BAG = ITEMS.register("boss_bag", BagItem::new);

    public BossBags(IEventBus modBus, ModContainer container) {
        ITEMS.register(modBus);
        PARTS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new Kinds()));
        NeoForge.EVENT_BUS.register(Fights.class);
        NeoForge.EVENT_BUS.register(HandOut.class);
        NeoForge.EVENT_BUS.register(Delivery.class);
        NeoForge.EVENT_BUS.addListener(BagCommand::register);
        if (FMLEnvironment.dist == Dist.CLIENT) Looks.init(modBus);
    }
}
