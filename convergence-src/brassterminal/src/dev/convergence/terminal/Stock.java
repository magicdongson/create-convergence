package dev.convergence.terminal;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.gui.menu.MenuBase;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.items.IItemHandler;

/** How full the storages of a Stock Keeper's network are: every inventory with a Packager and a Stock Link on the same frequency, as far as it is loaded. */
final class Stock {
    private Stock() {}

    /** @return null unless this player looks at a Stock Keeper */
    static Stats of(ServerPlayer p) {
        // on the server Create opens the same menu class for the shop and for its settings, so the block is what counts
        if (!(p.containerMenu instanceof MenuBase<?> m) || !(m.contentHolder instanceof StockTickerBlockEntity ticker) || ticker.behaviour == null) return null;
        List<IItemHandler> all = new ArrayList<>();
        Set<Object> seen = new HashSet<>();
        for (var link : LogisticallyLinkedBehaviour.getAllPresent(ticker.behaviour.freqId, false)) {
            if (!(link.blockEntity instanceof PackagerLinkBlockEntity be) || !(be.getLevel() instanceof ServerLevel level)) continue;
            var packager = be.getPackager();
            if (packager == null || packager.targetInventory == null) continue;
            IItemHandler h = packager.targetInventory.getInventory();
            if (h == null) continue;
            BlockPos at = packager.targetInventory.getTarget().getConnectedPos();
            if (seen.add(level.dimension().location() + " " + StorageNetwork.storageKey(at, level.getBlockState(at), level.getBlockEntity(at)))) all.add(h);
        }
        return Stats.of(all);
    }
}
