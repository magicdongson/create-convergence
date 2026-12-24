package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.Books;
import dev.convergence.nexus.NexusMenu;
import dev.convergence.nexus.Prone;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.nexus.client.NexusClient;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The guide book slots, the page Nexus opens on, lying down, and that no shift-click fills the offhand. */
final class Guides {
    private static String page() { return client(() -> nexus() == null ? "none" : nexus().currentPage().id); }

    static void main() {
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        start_page();
        books();
        prone();
        offhand();
    }

    private static void start_page() {
        open(); check("opens on equipment: " + page(), page().equals("equipment")); shot("equipment");
        tab("reference"); close(); open(); check("opens on equipment again: " + page(), page().equals("equipment")); close();
        run(() -> ClientConfig.set(ClientConfig.START, "last"));
        open(); tab("reference"); close(); open(); check("last used: " + page(), page().equals("reference")); close();
        run(() -> ClientConfig.set(ClientConfig.START, "storage"));
        open(); check("another start page: " + page(), page().equals("storage")); close();
        run(() -> ClientConfig.set(ClientConfig.START, "equipment"));
    }

    private static void books() {
        List<Books.Book> all = Books.ALL.stream().filter(Books.Book::exists).toList();
        log("books " + all.stream().map(Books.Book::id).toList() + ", missing " + Books.ALL.stream().filter(b -> !b.exists()).map(Books.Book::id).toList());
        srv(p -> { for (var b : all) p.getInventory().add(b.sample()); p.getInventory().add(new ItemStack(Items.BOOK)); });
        sleep(400);
        open(); check("books tab", tab("books")); shot("books_empty");
        int s = start(NexusMenu.G_BOOKS);
        check("a slot for each", client(() -> menu().group(NexusMenu.G_BOOKS).size()) == all.size());
        for (int i = NexusMenu.MAIN; i < NexusMenu.HOTBAR + 9; i++) if (!at(i).isEmpty()) quick(i);
        for (int i = 0; i < all.size(); i++) check(all.get(i).id() + " lies in its slot: " + sat(s + i), all.get(i).is(sat(s + i)));
        check("a plain book does not fit", find(Items.BOOK) >= 0);
        check("in sync: " + desync(), desync().isEmpty());
        shot("books_full"); close();
        srv(p -> p.getInventory().setItem(p.getInventory().selected, new ItemStack(Items.DIAMOND, 3)));
        for (int i = 0; i < all.size(); i++) {
            int n = i;
            open(); tab("books");
            ItemStack b = at(s + i);
            run(() -> NexusClient.read(menu().containerId, n, b));
            boolean ok = until(() -> mc.screen != null && nexus() == null, 3000);
            sleep(500);
            log("book " + all.get(i).id() + " -> " + (ok ? client(() -> mc.screen == null ? "closed" : mc.screen.getClass().getName()) : "nothing opened"));
            shot("read_" + all.get(i).id());
            check(all.get(i).id() + " did not touch the hand", server(p -> p.getMainHandItem().is(Items.DIAMOND) && p.getMainHandItem().getCount() == 3) && client(() -> mc.player.getMainHandItem().is(Items.DIAMOND)));
            for (int k = 0; k < 3 && client(() -> mc.screen != null && nexus() == null); k++) { run(() -> { if (mc.screen != null) mc.screen.keyPressed(256, 0, 0); }); sleep(400); }
            if (ok) check("back on the books page: " + page(), page().equals("books"));
            close();
        }
        open(); tab("books");
        double[] q = client(() -> { var x = menu().slots.get(s); return new double[]{nexus().getGuiLeft() + x.x + 30, nexus().getGuiTop() + x.y + 8}; });
        hover(q[0], q[1]); shot("books_hover"); click(q[0], q[1], 0);
        check("a click on the name opens it", until(() -> mc.screen != null && nexus() == null, 3000));
        for (int k = 0; k < 3 && client(() -> mc.screen != null); k++) { run(() -> mc.screen.keyPressed(256, 0, 0)); settle(); }
    }

    private static void prone() {
        for (int k = 0; k < 3 && client(() -> mc.screen != null); k++) { run(() -> mc.screen.keyPressed(256, 0, 0)); settle(); }
        run(NexusClient::toggleProne); sleep(1000);
        check("lies down on both sides: " + client(() -> mc.player.getPose() + " " + mc.player.getBbHeight()) + ", " + server(p -> p.getPose() + " " + p.getBbHeight()), client(() -> mc.player.getPose() == Pose.SWIMMING) && server(p -> p.getPose() == Pose.SWIMMING && p.getBbHeight() < 0.7));
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)); sleep(700); shot("prone");
        double x = client(() -> mc.player.getZ() + mc.player.getX());
        run(() -> mc.options.keyUp.setDown(true)); sleep(1500); run(() -> mc.options.keyUp.setDown(false));
        double d = Math.abs(client(() -> mc.player.getZ() + mc.player.getX()) - x);
        check("crawls " + d, d > 0.5 && d < 5);
        run(NexusClient::toggleProne); sleep(500);
        check("gets up", client(() -> mc.player.getPose() == Pose.STANDING) && server(p -> p.getPose() == Pose.STANDING));
        open();
        double[] q = client(() -> new double[]{nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop()});
        int y = client(() -> { try { var m = nexus().getClass().getDeclaredMethod("proneY"); m.setAccessible(true); return (int) m.invoke(nexus()); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
        hover(q[0], y + 11); shot("prone_button"); click(q[0], y + 11, 0); sleep(400);
        check("the button lies down", client(() -> Prone.is(mc.player)) && server(p -> Prone.is(p) && p.getPose() == Pose.SWIMMING)); close();
        srv(p -> { var b = p.blockPosition(); for (var c : net.minecraft.core.BlockPos.betweenClosed(b.offset(-2, 0, -2), b.offset(2, 1, 2))) p.level().setBlockAndUpdate(c, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState()); });
        sleep(900);
        check("water makes the player get up", client(() -> !Prone.is(mc.player)) && !server(p -> Prone.is(p)));
        run(() -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
        srv(p -> { var b = p.blockPosition(); for (var c : net.minecraft.core.BlockPos.betweenClosed(b.offset(-9, -2, -9), b.offset(9, 3, 9))) if (p.level().getFluidState(c).isSource()) p.level().setBlockAndUpdate(c, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); });
        sleep(500);
    }

    /** Every item of the game once: none of them may end up in the offhand, in Nexus or in the other inventory screens. */
    static void offhand() {
        String off = server(p -> {
            StringBuilder b = new StringBuilder(); int n = 0;
            for (var it : BuiltInRegistries.ITEM) if (it != Items.AIR && p.getEquipmentSlotForItem(new ItemStack(it)) == net.minecraft.world.entity.EquipmentSlot.OFFHAND) { n++; if (n < 40) b.append(BuiltInRegistries.ITEM.getKey(it)).append(' '); }
            return n + ": " + b;
        });
        log("items that count as offhand gear " + off);
        open();
        check("no item goes to the offhand in Nexus: " + sweep(true), sweep(true).isEmpty()); close();
        check("no item goes to the offhand in the plain inventory: " + sweep(false), sweep(false).isEmpty());
        srv(p -> { p.getInventory().clearContent(); });
    }

    private static String sweep(boolean nexus) {
        return server(p -> {
            StringBuilder bad = new StringBuilder();
            for (var it : BuiltInRegistries.ITEM) {
                if (it == Items.AIR) continue;
                p.getInventory().clearContent();
                p.getInventory().setItem(9, new ItemStack(it));
                try { if (nexus) smenu(p).quickMoveStack(p, NexusMenu.MAIN); else p.inventoryMenu.quickMoveStack(p, 9); } catch (Exception x) { continue; }
                if (!p.getOffhandItem().isEmpty()) bad.append(BuiltInRegistries.ITEM.getKey(it)).append(' ');
            }
            p.getInventory().clearContent();
            return bad.toString();
        });
    }
}
