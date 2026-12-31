package dev.convergence.throwbackfit;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.util.RandomSource;
import net.mcreator.throwback.init.ThrowbackModItems;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod("throwbackfit")
public final class ThrowbackFit {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "throwbackfit");
    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOMES = DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, "throwbackfit");
    static { LOOT.register("swap", () -> SwapModifier.CODEC); BIOMES.register("right_category", () -> RightCategory.CODEC); }

    public ThrowbackFit(IEventBus bus) {
        LOOT.register(bus);
        BIOMES.register(bus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ThrowbackFit::wanderer);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ThrowbackFit::villager);
        NeoForge.EVENT_BUS.addListener(Hands::join);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Retired::use);
        NeoForge.EVENT_BUS.addListener(Retired::tooltip);
        bus.addListener(EventPriority.LOWEST, Retired::tabs);
    }

    /** Hearts are found, never bought: a trade comes back every day. */
    static boolean sells(VillagerTrades.ItemListing t, Item what) {
        if (!(t instanceof net.neoforged.neoforge.common.BasicItemListing)) return false;
        MerchantOffer o = t.getOffer(null, RandomSource.create(0));
        return o != null && o.getResult().is(what);
    }

    private static void wanderer(WandererTradesEvent e) {
        e.getGenericTrades().removeIf(t -> sells(t, ThrowbackModItems.LIFE_CRYSTAL_ITEM.get()));
        e.getRareTrades().removeIf(t -> sells(t, ThrowbackModItems.LIFE_CRYSTAL_ITEM.get()));
        Retired.trade(e.getGenericTrades());
        Retired.trade(e.getRareTrades());
    }

    private static void villager(VillagerTradesEvent e) {
        e.getTrades().values().forEach(l -> l.removeIf(t -> sells(t, ThrowbackModItems.LIFE_CRYSTAL_ITEM.get())));
        // accessories come from masters of their craft, not from the first day on
        if (e.getType() == VillagerProfession.TOOLSMITH) move(e, ThrowbackModItems.BLADE_CHARM.get(), 4);
        if (e.getType() == VillagerProfession.ARMORER) move(e, ThrowbackModItems.SHINY_RED_BALLOON.get(), 4);
    }

    private static void move(VillagerTradesEvent e, Item what, int level) {
        for (var at : e.getTrades().int2ObjectEntrySet()) if (at.getIntKey() < level) for (var i = at.getValue().iterator(); i.hasNext(); ) {
            var t = i.next();
            if (sells(t, what)) { i.remove(); e.getTrades().get(level).add(t); }
        }
    }
}
