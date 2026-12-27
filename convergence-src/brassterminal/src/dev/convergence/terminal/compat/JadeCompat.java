package dev.convergence.terminal.compat;

import com.hlysine.create_connected.content.itemsilo.ItemSiloBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import dev.convergence.terminal.BrassTerminal;
import dev.convergence.terminal.Stats;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

/** Looking at an Item Vault or Silo tells how full it is. Jade's own settings can turn it off. */
@WailaPlugin
public final class JadeCompat implements IWailaPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BrassTerminal.MODID, "capacity");
    // one of each: Jade tells them apart by id and sends only a number
    private static final Data DATA = new Data();
    private static final Line LINE = new Line();
    private static final boolean SILO = ModList.get().isLoaded("create_connected");

    @Override public void register(IWailaCommonRegistration r) {
        r.registerBlockDataProvider(DATA, ItemVaultBlock.class);
        if (SILO) Silo.data(r);
    }

    @Override public void registerClient(IWailaClientRegistration r) {
        r.registerBlockComponent(LINE, ItemVaultBlock.class);
        if (SILO) Silo.line(r);
    }

    private static final class Silo {
        static void data(IWailaCommonRegistration r) { r.registerBlockDataProvider(DATA, ItemSiloBlock.class); }
        static void line(IWailaClientRegistration r) { r.registerBlockComponent(LINE, ItemSiloBlock.class); }
    }

    static final class Data implements IServerDataProvider<BlockAccessor> {
        @Override public ResourceLocation getUid() { return ID; }
        @Override public void appendServerData(CompoundTag tag, BlockAccessor a) {
            var h = a.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, a.getPosition(), null);
            if (h == null) return;
            Stats s = Stats.of(List.of(h));
            tag.putLongArray("brassterminal", new long[]{s.stored(), s.most(), s.used(), s.places()});
        }
    }

    static final class Line implements IBlockComponentProvider {
        @Override public ResourceLocation getUid() { return ID; }
        @Override public void appendTooltip(ITooltip tip, BlockAccessor a, IPluginConfig config) {
            long[] v = a.getServerData().getLongArray("brassterminal");
            if (v.length < 4 || v[3] == 0) return;
            Stats s = new Stats(v[0], v[1], (int) v[2], (int) v[3], 1);
            var h = IElementHelper.get();
            int color = 0xFF000000 | Mth.hsvToRgb((1 - s.full()) / 3f, 0.75f, 0.6f);
            tip.add(h.progress(s.full(), Component.translatable("brassterminal.capacity.short", String.format("%,d", s.stored()), String.format("%,d", s.most())),
                    h.progressStyle().color(color).textColor(-1), BoxStyle.getNestedBox(), true));
        }
    }
}
