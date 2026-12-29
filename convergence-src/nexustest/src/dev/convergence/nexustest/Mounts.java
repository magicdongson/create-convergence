package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The inventories of animals as a Nexus page. */
final class Mounts {
    static int id;

    /** Icy's Better Horses swaps a plain horse for one of its breeds when it appears, so the animal is looked up again. */
    static Entity on(ServerPlayer p) {
        Entity e = p.level().getEntity(id);
        if (e != null && !e.isRemoved()) return e;
        for (Entity o : p.level().getEntities(p, p.getBoundingBox().inflate(8), x -> x instanceof Mob)) {
            id = o.getId();
            ((Mob) o).setNoAi(true);
            if (o instanceof AbstractHorse h && !h.isTamed()) h.tameWithName(p);
            return o;
        }
        return null;
    }

    static boolean spawn(String type, boolean chest) {
        return server(p -> {
            Entity old = on(p);
            p.stopRiding();
            if (old != null) old.discard();
            p.getInventory().clearContent();
            var t = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(type)).orElse(null);
            Entity e = t == null ? null : t.create(p.level());
            if (e == null) return false;
            var at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(3));
            e.moveTo(at.x, p.getY(), at.z, 0, 0);
            if (e instanceof Mob m) m.setNoAi(true);
            if (e instanceof AbstractHorse h) h.tameWithName(p);
            if (e instanceof TamableAnimal h) h.tame(p);
            if (type.startsWith("ec_ad:")) try { e.getClass().getMethod("setSaddled", boolean.class).invoke(e, true); } catch (ReflectiveOperationException x) { log("no saddle: " + x); }
            if (e instanceof net.minecraft.world.entity.animal.horse.Llama l) { // a fresh llama has no strength, so no bags
                var tag = l.saveWithoutId(new net.minecraft.nbt.CompoundTag());
                tag.putInt("Strength", 4);
                l.load(tag);
            }
            p.level().addFreshEntity(e);
            id = e.getId();
            if (chest && type.endsWith(":walker")) { // as a player does it
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST));
                p.interactOn(e, InteractionHand.MAIN_HAND);
                p.getInventory().clearContent();
                log("walker has a chest: " + ((AbstractChestedHorse) e).hasChest());
            }
            else if (chest && e instanceof AbstractChestedHorse h) h.getSlot(499).set(new ItemStack(Items.CHEST));
            else if (chest) try { e.getClass().getMethod("setChested", boolean.class).invoke(e, true); } catch (ReflectiveOperationException x) { log("no chest: " + x); }
            return true;
        });
    }

    /** As a sneaking right-click does it, or straight through the animal's own method if the click does something else. */
    static boolean openIt() {
        if (server(p -> BuiltInRegistries.ENTITY_TYPE.getKey(on(p).getType()).getNamespace().equals("ec_ad"))) { // these open only while ridden
            srv(p -> { if (p.getVehicle() == null) p.startRiding(on(p), true); });
            until(() -> mc.player.getVehicle() != null, 3000);
            sleep(300);
            if (server(p -> p.getVehicle() == null)) log("not riding");
            run(() -> net.minecraft.client.KeyMapping.click(mc.options.keyInventory.getKey()));
            boolean ok = until(() -> nexus() != null, 4000);
            settle();
            return ok && client(() -> menu().mount >= 0);
        }
        srv(p -> {
            p.setShiftKeyDown(true);
            p.interactOn(on(p), InteractionHand.MAIN_HAND);
            p.setShiftKeyDown(false);
            if (p.containerMenu != p.inventoryMenu) return;
            log("opened by its own method");
            if (on(p) instanceof HasCustomInventoryScreen s) s.openCustomInventoryScreen(p);
            else for (var m : on(p).getClass().getDeclaredMethods()) if (m.getName().equals("openCustomInventory")) try { m.setAccessible(true); m.invoke(on(p), p); } catch (ReflectiveOperationException x) { log("" + x); }
        });
        boolean ok = until(() -> nexus() != null, 4000);
        settle();
        return ok;
    }

    static int gear() { return client(() -> menu().mountGear); }
    static String in(int i) { return server(p -> { var s = smenu(p).slots.get(i).getItem(); return s.isEmpty() ? "-" : s.getCount() + " " + BuiltInRegistries.ITEM.getKey(s.getItem()); }); }
    static void give(int slot, String item, int n) { srv(p -> p.getInventory().setItem(slot, item(item, n))); settle(); }
    static String shown() { return client(() -> mc.screen == null ? "nothing" : mc.screen.getClass().getSimpleName()); }

    static void animal(String type, boolean chest, String... wear) {
        try { one(type, chest, wear); } catch (RuntimeException x) { check(type + " stopped: " + x, false); x.printStackTrace(); close(); }
    }

    static void one(String type, boolean chest, String... wear) {
        String n = type.substring(type.indexOf(':') + 1);
        if (!spawn(type, chest)) { check(n + " exists", false); return; }
        sleep(400);
        if (server(p -> on(p) == null)) { check(n + " stays", false); return; }
        if (!openIt()) { check(n + " opens in Nexus, got " + shown(), false); close(); return; }
        check(n + " opens on its page", client(() -> nexus().currentPage().id.equals(NexusMenu.G_MOUNT) && nexus().currentPage().title().getString().length() > 0));
        check(n + " is the animal shown", client(() -> menu().mount) == id);
        int at = start(NexusMenu.G_MOUNT), size = client(() -> menu().group(NexusMenu.G_MOUNT).size()), g = gear();
        log(n + ": gear " + g + ", bags " + (size - g) + ", hints " + client(() -> menu().slotsOf(NexusMenu.G_MOUNT).stream().limit(g).map(s -> ((dev.convergence.nexus.module.MountModule.Shown) s).hint.toString()).toList()));
        for (int i = 0; i < wear.length; i++) give(9 + i, wear[i], 1);
        give(20, "minecraft:dirt", 64);
        give(21, "minecraft:apple", 7);
        var before = server(NexusTest::census);
        for (int i = 0; i < wear.length; i++) {
            quick(NexusMenu.MAIN + i);
            String what = "1 " + wear[i];
            boolean worn = false;
            for (int k = at; k < at + gear(); k++) worn |= in(k).equals(what);
            check(n + " wears " + wear[i], worn);
        }
        at = start(NexusMenu.G_MOUNT);
        size = client(() -> menu().group(NexusMenu.G_MOUNT).size());
        int bag = at + gear();
        if (bag < at + size) {
            quick(NexusMenu.MAIN + 11);
            quick(NexusMenu.MAIN + 12);
            check(n + " carries dirt and apples: " + in(bag) + ", " + in(bag + 1), in(bag).equals("64 minecraft:dirt") && in(bag + 1).equals("7 minecraft:apple"));
            clickSlot(bag, 0);
            clickSlot(NexusMenu.MAIN + 20, 0);
            check(n + " gives the dirt back by hand", in(NexusMenu.MAIN + 20).equals("64 minecraft:dirt") && in(bag).equals("-"));
        } else {
            quick(NexusMenu.MAIN + 11);
            boolean none = true;
            for (int k = at; k < at + size; k++) none &= !in(k).contains("dirt");
            check(n + " takes no dirt", none);
        }
        if (gear() > 0) { // a wrong item by hand goes back to the hand
            int free = -1;
            for (int k = at; k < at + gear(); k++) if (in(k).equals("-")) free = k;
            if (free >= 0) {
                give(30, "minecraft:stick", 3);
                before = server(NexusTest::census);
                clickSlot(NexusMenu.MAIN + 21, 0);
                clickSlot(free, 0);
                settle();
                check(n + " refuses a stick as gear", in(free).equals("-") && client(() -> menu().getCarried().getCount()) == 3);
                clickSlot(NexusMenu.MAIN + 21, 0);
            }
        }
        check(n + " same items on both sides " + desync(), desync().isEmpty());
        hover(5, 5);
        shot("mount_" + n);
        var after = server(NexusTest::census);
        check(n + " nothing lost or doubled", before.equals(after));
        if (!before.equals(after)) log(before + " / " + after);
        // what was put on stays on after closing
        String worn = server(p -> smenu(p).slotsOf(NexusMenu.G_MOUNT).stream().map(s -> s.getItem().toString()).toList().toString());
        close();
        check(n + " is let go", server(p -> p.containerMenu == p.inventoryMenu));
        openIt();
        String again = nexus() == null ? "closed" : server(p -> smenu(p).slotsOf(NexusMenu.G_MOUNT).stream().map(s -> s.getItem().toString()).toList().toString());
        check(n + " keeps its things", worn.equals(again));
        if (!worn.equals(again)) log(worn + " / " + again);
        // its own screen, from the button at the side
        double[] b = client(() -> new double[]{nexus().getGuiLeft() + 288 + 11, nexus().getGuiTop()});
        double y = client(() -> { try { var f = nexus().getClass().getDeclaredField("invY"); f.setAccessible(true); return nexus().getGuiTop() + f.getInt(nexus()) + 54 + 14 - 11.0; } catch (ReflectiveOperationException x) { throw new RuntimeException(x); } });
        click(b[0], y, 0);
        until(() -> mc.screen != null && nexus() == null, 3000);
        settle();
        check(n + " own screen from the button: " + shown(), client(() -> mc.screen != null) && nexus() == null && !shown().equals("InventoryScreen"));
        close();
    }

    static void main() {
        create();
        String S = "minecraft:saddle";
        animal("minecraft:horse", false, S, "minecraft:iron_horse_armor");
        animal("minecraft:donkey", true, S);
        animal("minecraft:llama", true, "minecraft:red_carpet");
        animal("minecraft:camel", false, S);
        animal("wan_ancient_beasts:walker", true);
        animal("wan_ancient_beasts:soarer", false, S);
        animal("wan_ancient_beasts:surfer", false, S);
        animal("naturalist:elephant", true, S);
        for (String d : List.of("therimoss", "lushsaur")) animal("ec_ad:" + d, false, S);
        spawn("ec_ad:coralosaur", false);
        sleep(400);
        openIt();
        check("the coralosaur keeps its own screen: " + shown(), shown().equals("CoralosaurScreen"));
        close();
        animal("cataclysm:netherite_ministrosity", false);

        // horses of the pack: the better saddle opens more places
        spawn("icys-better-horses:friesian_horse", false);
        sleep(400);
        openIt();
        int before = client(() -> menu().group(NexusMenu.G_MOUNT).size());
        give(9, "icys-better-horses:upgraded_saddle", 1);
        quick(NexusMenu.MAIN);
        sleep(300);
        int now = client(() -> menu().group(NexusMenu.G_MOUNT).size());
        check("the better saddle adds places: " + before + " to " + now, now > before);
        log("hints " + client(() -> menu().slotsOf(NexusMenu.G_MOUNT).stream().limit(menu().mountGear).map(s -> ((dev.convergence.nexus.module.MountModule.Shown) s).hint.toString()).toList()));
        check("better saddle " + desync(), desync().isEmpty());
        give(10, "minecraft:chest", 1);
        quick(NexusMenu.MAIN + 1);
        sleep(300);
        log("with a chest: " + client(() -> menu().group(NexusMenu.G_MOUNT).size()) + ", gear " + gear());
        check("with a chest " + desync(), desync().isEmpty());
        shot("mount_better_saddle");
        int bag = start(NexusMenu.G_MOUNT) + gear(), end = start(NexusMenu.G_MOUNT) + client(() -> menu().group(NexusMenu.G_MOUNT).size());
        if (bag < end) {
            give(12, "minecraft:apple", 9);
            quick(NexusMenu.MAIN + 3);
            check("the horse's chest takes apples", in(bag).equals("9 minecraft:apple"));
            var held = server(NexusTest::census);
            // taking the chest off while it holds something
            for (int k = start(NexusMenu.G_MOUNT); k < start(NexusMenu.G_MOUNT) + gear(); k++) if (in(k).equals("1 minecraft:chest")) { quick(k); break; }
            sleep(400);
            var left = server(NexusTest::census);
            check("the horse's chest is off", start(NexusMenu.G_MOUNT) + client(() -> menu().group(NexusMenu.G_MOUNT).size()) < end);
            check("taking the chest off loses nothing", held.equals(left));
            if (!held.equals(left)) log(held + " / " + left);
        }
        close();

        // Icy's horses: the bond line and the cart
        openIt();
        int bond = client(() -> dev.convergence.nexus.compat.HorseCompat.bond(mc.level.getEntity(menu().mount)));
        check("the horse has a bond: " + bond, bond >= 0);
        check("no cart button without a cart", !client(() -> dev.convergence.nexus.compat.HorseCompat.cart(mc.level.getEntity(menu().mount))));
        give(10, "icys-better-horses:horse_cart_gear", 1);
        quick(NexusMenu.MAIN + 1);
        sleep(600);
        check("the cart gear is on", client(() -> dev.convergence.nexus.compat.HorseCompat.cart(mc.level.getEntity(menu().mount))));
        check("cart " + desync(), desync().isEmpty());
        hover(5, 5);
        shot("mount_cart");
        run(() -> dev.convergence.nexus.compat.HorseCompat.openCart(mc.level.getEntity(menu().mount)));
        until(() -> mc.screen != null && nexus() == null, 3000);
        check("the cart's own screen: " + shown(), shown().equals("CartScreen"));
        shot("mount_cart_screen");
        close();
        check("cart let go", server(p -> p.containerMenu == p.inventoryMenu));

        // riding: the inventory key
        srv(p -> p.startRiding(on(p), true));
        sleep(700);
        check("E while riding opens the animal", open() && client(() -> nexus().currentPage().id.equals(NexusMenu.G_MOUNT)));
        check("the other tabs are there", tab("equipment"));
        check("back to the animal", tab(NexusMenu.G_MOUNT));
        close();
        srv(ServerPlayer::stopRiding);
        sleep(500);
        open();
        log("on foot: " + shown() + ", page " + client(() -> nexus() == null ? "-" : nexus().currentPage().id) + ", animal page " + client(() -> menu() != null && menu().group(NexusMenu.G_MOUNT) != null) + ", riding " + client(() -> Zebra.id(mc.player.getVehicle())) + " / " + server(p -> Zebra.id(p.getVehicle())));
        check("E on foot opens the last page, not the animal", nexus() != null && client(() -> menu().group(NexusMenu.G_MOUNT) == null && nexus().currentPage().id.equals("equipment")));
        close();

        // the animal goes away while the page is open
        openIt();
        srv(p -> on(p).teleportTo(p.getX() + 40, p.getY(), p.getZ()));
        boolean gone = until(() -> nexus() != null && menu().group(NexusMenu.G_MOUNT) == null && !nexus().currentPage().id.equals(NexusMenu.G_MOUNT), 3000);
        check("the page closes when the animal is far away", gone);
        close();

        // off: the animal's own screen; the server never takes over by itself
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.MOUNTS, false));
        spawn("minecraft:donkey", true);
        sleep(400);
        srv(p -> ((HasCustomInventoryScreen) on(p)).openCustomInventoryScreen(p));
        sleep(800);
        check("turned off: its own screen, " + shown(), shown().equals("HorseInventoryScreen"));
        close();
        run(() -> dev.convergence.nexus.client.ClientConfig.set(dev.convergence.nexus.client.ClientConfig.MOUNTS, true));
        // a request without an animal inventory does nothing
        run(() -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.convergence.nexus.net.Net.Mount()));
        sleep(500);
        check("a request out of nowhere is ignored", client(() -> mc.screen == null) && server(p -> p.containerMenu == p.inventoryMenu));
    }
}
