package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.reward.ItemReward;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The quests for the bear armor and the lantern on the belt: a picture of each, a bear and a black bear fed until they are tame, a lantern made at the table. */
final class JoinQuests {
    static final String LANTERN = "0512FD87B95864EC", BEAR = "3DD4D0A82CF758C1", HIDE = "6B13A496DF6A9658", STEEL = "54B8748154AD482E", NETHERITE = "150FFD41CD6FF88A";
    static final ResourceLocation FRIEND = ResourceLocation.parse("convergence:bear_friend");

    static void main() {
        System.setProperty("nexustest.part", String.join(",", LANTERN, BEAR, HIDE, STEEL, NETHERITE));
        BookLook.main();
        check("the advancement is loaded", server(p -> p.server.getAdvancements().get(FRIEND) != null));
        for (String id : List.of("naturalist:bear", "naturalist:black_bear")) bear(id);
        lantern();
    }

    private static boolean friend() { return server(p -> { var a = p.server.getAdvancements().get(FRIEND); return a != null && p.getAdvancements().getOrStartProgress(a).isDone(); }); }

    private static void bear(String id) {
        Quest q = Order.quest(BEAR);
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setInvulnerable(true); p.getInventory().clearContent(); });
        Mobs.command("kill @e[type=!player]"); Mobs.command("advancement revoke @a only " + FRIEND); V6Quests.forget(q); sleep(1500);
        check(id + ": neither the advancement nor the quest is there before", !friend() && !Order.done(q));
        int bear = server(p -> {
            var b = (TamableAnimal) entity(id).create(p.serverLevel());
            ((AgeableMob) b).setBaby(true); b.setNoAi(true); b.moveTo(p.getX() + 1.5, p.getY(), p.getZ()); p.serverLevel().addFreshEntity(b); return b.getId();
        });
        sleep(500);
        int fed = 0;
        while (fed < 60 && !server(p -> ((TamableAnimal) p.serverLevel().getEntity(bear)).isTame())) {
            srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item("minecraft:salmon", 8)); p.interactOn(p.serverLevel().getEntity(bear), InteractionHand.MAIN_HAND); });
            fed++; sleep(150);
        }
        check(id + " is tame after " + fed + " salmon", server(p -> { var b = (TamableAnimal) p.serverLevel().getEntity(bear); return b.isTame() && b.isOwnedBy(p); }));
        check(id + " fires " + FRIEND, until(JoinQuests::friend, 3000));
        check(id + " completes Bear With Me", V6Quests.counted(q, 6000));
    }

    private static net.minecraft.world.entity.EntityType<?> entity(String id) { return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)); }

    private static void lantern() {
        Quest q = Order.quest(LANTERN);
        List<String> gives = server(p -> { // straight from a quest, or as one of the things a reward table can give
            List<String> l = new ArrayList<>();
            ServerQuestFile.INSTANCE.forAllQuests(x -> { for (Reward r : x.getRewards()) {
                if (r instanceof ItemReward i && i.getItem().is(Items.LANTERN)) l.add(x.getTitle().getString());
                if (r instanceof dev.ftb.mods.ftbquests.quest.reward.RandomReward t && t.getTable() != null)
                    for (var w : t.getTable().getWeightedRewards()) if (w.getReward() instanceof ItemReward i && i.getItem().is(Items.LANTERN)) l.add(x.getTitle().getString() + " by chance");
            } });
            return l;
        });
        check("no quest gives a Lantern: " + gives, gives.isEmpty());
        srv(p -> p.getInventory().clearContent()); V6Quests.forget(q); sleep(1500);
        check("Light on Your Hip is not finished before", !Order.done(q));
        srv(p -> { BlockPos t = p.blockPosition().offset(0, 0, 2); p.level().setBlockAndUpdate(t, Blocks.CRAFTING_TABLE.defaultBlockState()); p.openMenu(p.level().getBlockState(t).getMenuProvider(p.level(), t)); });
        check("the table opens", until(() -> mc.player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu, 4000));
        srv(p -> { for (int i = 1; i <= 9; i++) p.containerMenu.getSlot(i).set(item(i == 5 ? "minecraft:torch" : "minecraft:iron_nugget", 1)); });
        sleep(500);
        run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player)); sleep(300);
        run(() -> mc.player.closeContainer());
        check("a Lantern was made", server(p -> p.getInventory().countItem(Items.LANTERN)) == 1);
        check("it completes Light on Your Hip", V6Quests.counted(q, 6000));
    }
}
