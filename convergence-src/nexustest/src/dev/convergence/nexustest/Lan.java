package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Two games: one hosts, the other plays on it over the network. They follow each other through files in -Dnexustest.sync. */
final class Lan {
    static final int PORT = 25599;
    static final Path SYNC = Path.of(System.getProperty("nexustest.sync", "."));

    static void say(String s) { try { Files.writeString(SYNC.resolve(s), "x"); } catch (Exception e) { throw new RuntimeException(e); } }
    static void hear(String s) {
        long end = System.currentTimeMillis() + 420000;
        while (!Files.exists(SYNC.resolve(s))) { if (System.currentTimeMillis() > end) throw new IllegalStateException("waited too long for " + s); sleep(200); }
    }

    static ServerPlayer guest() { return mc.getSingleplayerServer().getPlayerList().getPlayers().stream().filter(p -> !p.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null); }
    static <T> T onServer(java.util.function.Supplier<T> s) { return mc.getSingleplayerServer().submit(s).join(); }

    static void host() {
        create();
        onServer(() -> { mc.getSingleplayerServer().setUsesAuthentication(false); return 0; });
        check("world opened to LAN", client(() -> mc.getSingleplayerServer().publishServer(GameType.SURVIVAL, true, PORT)));
        srv(p -> p.getInventory().add(new ItemStack(Items.EMERALD, 9)));
        say("hosting");
        hear("joined");
        sleep(2000);
        onServer(() -> {
            ServerPlayer g = guest();
            g.getInventory().clearContent();
            for (ItemStack s : new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.STONE, 33), item("backpacked:backpack", 1), item("ars_nouveau:ring_of_lesser_discount", 1)}) g.getInventory().add(s);
            g.giveExperienceLevels(30);
            return 0;
        });
        say("given");
        check("host opens its own Nexus", open());
        hear("equipped");
        check("server sees the guest's helmet", onServer(() -> guest().getInventory().getArmor(3).is(Items.DIAMOND_HELMET)));
        check("server sees the guest's ring", onServer(() -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(guest()).orElseThrow().isEquipped(item("ars_nouveau:ring_of_lesser_discount", 1).getItem())));
        check("server sees the cobblestone in the guest's backpack", onServer(() -> smenu(guest()).slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.COBBLESTONE))));
        check("the host's own items are untouched", server(p -> p.getInventory().countItem(Items.EMERALD)) == 9);
        // the server changes the guest's slots while the guest has the screen open
        onServer(() -> { guest().getInventory().add(new ItemStack(Items.GOLD_INGOT, 3)); smenu(guest()).slotsOf("backpack/0").stream().filter(s -> s.isActive() && !s.hasItem()).findFirst().orElseThrow().set(new ItemStack(Items.REDSTONE, 11)); return 0; });
        say("changed");
        hear("seen");
        // hoster takes the backpack off the guest: the page must disappear there
        onServer(() -> { NexusMenu m = smenu(guest()); Slot s = m.slotsOf(NexusMenu.G_PACK_EQUIP).get(0); ItemStack b = s.getItem().copy(); s.set(ItemStack.EMPTY); guest().getInventory().add(b); return 0; });
        say("unequipped");
        hear("left");
        close();
    }

    static void join() {
        hear("hosting");
        run(() -> ConnectScreen.startConnecting(new TitleScreen(), mc, new ServerAddress("127.0.0.1", PORT), new ServerData("lan", "127.0.0.1:" + PORT, ServerData.Type.OTHER), false, null));
        inWorld("joined over the network");
        say("joined");
        hear("given");
        sleep(800);
        check("guest opens Nexus on the server", open());
        quick(find(Items.DIAMOND_HELMET));
        quick(find(item("ars_nouveau:ring_of_lesser_discount", 1).getItem()));
        quick(find(pack()));
        sleep(500);
        check("backpack page over the network", tab("backpack/0"));
        quick(find(Items.COBBLESTONE));
        check("guest sees cobblestone in it", client(() -> menu().slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.COBBLESTONE))));
        shot("80_guest");
        say("equipped");
        hear("changed");
        sleep(800);
        check("guest sees items the server added", find(Items.GOLD_INGOT) >= 0 && client(() -> menu().slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.REDSTONE))));
        say("seen");
        hear("unequipped");
        sleep(800);
        check("the page goes away when the backpack does", start("backpack/0") < 0);
        shot("81_guest_after");
        close();
        say("left");
    }
}
