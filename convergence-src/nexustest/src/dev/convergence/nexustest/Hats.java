package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/** Straw hats over helmets and hotbar items on a backtank, before and after. The pictures have to be looked at. */
final class Hats {
    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent();
            String[] bar = {"minecraft:diamond_sword", "minecraft:iron_axe", "minecraft:iron_pickaxe", "minecraft:iron_shovel", "", "", "minecraft:bow", "minecraft:trident", "minecraft:shield"};
            for (int i = 0; i < 9; i++) if (!bar[i].isEmpty()) p.getInventory().setItem(i, item(bar[i], 1)); });
        run(() -> mc.player.getInventory().selected = 4);
        Worn.slim(false);
        List<Item> hats = client(() -> { List<Item> l = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).getPath().contains("straw_hat")) l.add(i); return l; });
        log("hats " + hats);
        for (String tank : new String[]{"create:copper_backtank", "create:netherite_backtank"}) {
            Worn.bare(); Worn.armor("create:copper_diving_helmet", tank, "", "create:copper_diving_boots");
            Worn.look("tank_" + tank.substring(7, 11), tank.contains("copper") ? Worn.POSES : new String[]{"stand", "sneak"});
        }
        srv(p -> p.getInventory().clearContent());
        for (Item hat : hats) {
            Worn.bare(); Worn.armor(BuiltInRegistries.ITEM.getKey(hat).toString());
            Worn.look("helmet_" + BuiltInRegistries.ITEM.getKey(hat).getPath(), "stand", "sneak");
            Worn.bare(); Worn.armor("minecraft:diamond_helmet", "minecraft:diamond_chestplate");
            boolean fits = Worn.wear(List.of(hat)).isEmpty();
            log(hat + " has a slot: " + fits);
            if (!fits) continue;
            check("the helmet is not drawn under " + hat, client(() -> dev.convergence.nexus.client.OnTheBack.hat(mc.player)));
            Worn.look("hat_" + BuiltInRegistries.ITEM.getKey(hat).getPath(), "stand", "sneak", "swim", "walk");
            if (hat != hats.get(0)) continue;
            for (var e : Worn.sets().entrySet()) { if (e.getKey().equals("elytra")) continue; Worn.armor(e.getValue()); Worn.look("hat_on_" + e.getKey(), "stand", "sneak"); }
            check("the helmet still protects", client(() -> mc.player.getArmorValue()) > 0);
        }
        Worn.bare(); Worn.armor("minecraft:diamond_helmet");
        check("without a hat the helmet is drawn", !client(() -> dev.convergence.nexus.client.OnTheBack.hat(mc.player)));
    }
}
