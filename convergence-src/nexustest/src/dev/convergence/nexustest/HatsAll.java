package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** A straw hat over a helmet of every kind: each of Iron's sets, and one helmet for every mod and item class. The pictures have to be looked at. */
final class HatsAll {
    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); });
        run(() -> mc.getToasts().clear());
        Worn.slim(false);
        var kinds = new LinkedHashMap<String, String[]>();
        client(() -> {
            for (Item i : BuiltInRegistries.ITEM) {
                if (!(i instanceof ArmorItem a) || a.getType() != ArmorItem.Type.HELMET) continue;
                var id = BuiltInRegistries.ITEM.getKey(i);
                if (id.getPath().contains("straw_hat") || id.getNamespace().equals("aces_spell_utils")) continue;
                String key = id.getNamespace().equals("irons_spellbooks") ? id.toString() : id.getNamespace() + " " + i.getClass().getName();
                if (kinds.containsKey(key)) continue;
                String chest = id.getPath().replace("helmet", "chestplate").replace("hood", "robes");
                kinds.put(key, new String[]{id.toString(), !chest.equals(id.getPath()) && BuiltInRegistries.ITEM.containsKey(id.withPath(chest)) ? id.withPath(chest).toString() : ""});
            }
            return 0;
        });
        Worn.bare();
        Worn.wear(List.of(item("kaleidoscope_cookery:straw_hat", 1).getItem()));
        List<String[]> all = new ArrayList<>(kinds.values());
        log("helmets " + all.size() + ": " + all.stream().map(s -> s[0]).toList());
        int n = 0;
        for (String[] s : all) {
            Worn.armor(s);
            if (!client(() -> dev.convergence.nexus.client.OnTheBack.hat(mc.player))) check("a hat over " + s[0], false);
            run(() -> { mc.getToasts().clear(); mc.setScreen(new Worn.Stage("stand")); });
            sleep(150);
            shot("all_" + String.format("%02d", n++) + "_" + s[0].replace(':', '_'));
            run(() -> mc.setScreen(null));
        }
        check("every kind has a picture", n == all.size() && n > 20);
    }
}
