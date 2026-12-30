package dev.convergence.nexus;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import dev.convergence.nexus.net.Net;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

/** Common entry point: menu type, slot lock storage, packets and configs. Nothing here refers to an optional mod. */
@Mod(Nexus.ID)
public final class Nexus {
    public static final String ID = "nexus";
    public static final Logger LOG = LogUtils.getLogger();

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ID);

    public static final Supplier<MenuType<NexusMenu>> MENU = MENUS.register("nexus",
            () -> IMenuTypeExtension.create((id, inv, buf) -> new NexusMenu(id, inv, buf.readNbt())));

    /** One bit per player inventory slot (0-35). Kept through death: the slots stay locked even if the items are gone. */
    public static final Supplier<AttachmentType<Long>> LOCKS = ATTACHMENTS.register("locks",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());

    public Nexus(IEventBus bus, ModContainer container) {
        MENUS.register(bus);
        ATTACHMENTS.register(bus);
        bus.addListener(Net::register);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        NeoForge.EVENT_BUS.register(Locks.class);
        NeoForge.EVENT_BUS.register(Prone.class);
        NeoForge.EVENT_BUS.register(Belt.class);
        NeoForge.EVENT_BUS.register(MagicHeal.class);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> RecipeChoice.forget(e.getEntity()));
        if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
            Books.register();
            Belt.register();
        }
    }

    public static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath(ID, path); }
}
