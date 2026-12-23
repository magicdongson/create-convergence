package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/** The Electrician no longer sells the Tesla Coil that the pack turned off. */
final class Trades {
    static final String COIL = "immersiveengineering:tesla_coil";
    static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    static void main() {
        create();
        close();
        electrician();
    }
    static void electrician() {
        var job = BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse("immersiveengineering:electrician"));
        String sold = server(p -> {
            var v = EntityType.VILLAGER.create(p.serverLevel());
            v.setPos(p.position().add(1, 0, 1));
            var all = new TreeSet<String>();
            var trades = VillagerTrades.TRADES.get(job);
            for (int level = 1; level <= 5; level++) for (var l : trades.get(level)) for (int i = 0; i < 20; i++) { var o = l.getOffer(v, p.getRandom()); if (o != null) all.add(level + " " + id(o.getResult())); }
            return all.toString();
        });
        log("electrician: " + sold);
        check("no Tesla Coil for sale", !sold.contains(COIL));
        check("the other Master trade stays", sold.contains("5 "));
        String after = server(p -> {
            var v = EntityType.VILLAGER.create(p.serverLevel());
            v.setPos(p.position().add(1, 0, 1));
            v.setVillagerData(v.getVillagerData().setProfession(job).setLevel(5));
            v.setNoAi(true);
            p.serverLevel().addFreshEntity(v);
            int n = v.getOffers().size();
            v.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 24), item(COIL, 1), 12, 30, 0.05f));
            p.interactOn(v, InteractionHand.MAIN_HAND);
            return (v.getOffers().size() == n && v.getOffers().stream().noneMatch(o -> id(o.getResult()).equals(COIL))) + " " + n;
        });
        check("an Electrician who had it forgets it, and only it: " + after, after.startsWith("true"));
        srv(p -> p.closeContainer());  // the talk opened the trade screen
        close();
    }
}
