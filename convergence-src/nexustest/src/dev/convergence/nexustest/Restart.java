package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.Locks;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

/** A player joins a dedicated server with the whole pack, leaves things there, the server stops and starts again: is everything still the same? rework.py runs the server twice. */
final class Restart {
    /** Questions for the server's console. What it answers has to be the same after the restart. */
    private static final Map<String, String> ASK = new LinkedHashMap<>();
    static {
        ASK.put("the player's items", "data get entity Guest Inventory");
        ASK.put("experience", "data get entity Guest XpLevel");
        // only ours: other mods keep thirst and temperature there, which move by themselves
        ASK.put("locked slots", "data get entity Guest \"neoforge:attachments\".\"nexus:locks\"");
        ASK.put("a chest", "data get block 0 -60 4 Items");
        ASK.put("a vault", "data get block 2 -60 4");
        ASK.put("the grid of a crafting terminal", "data get block 4 -60 4 Items");
        ASK.put("fuel in a firebox", "data get block 6 -60 4 Fuel");
        ASK.put("world tier", "worldtiers status");
    }

    static void main() throws Exception {
        hear("hosting");
        connect("joined the dedicated server");
        List<String> lines = Files.readAllLines(Path.of(System.getProperty("nexustest.script")));
        Build.compare(lines, client(() -> { var s = new java.util.HashSet<String>(); mc.level.getRecipeManager().getRecipes().forEach(h -> s.add(h.id().toString())); return s; }), "client on a server");
        console("gamemode creative Guest", "time set 6000", "gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "tp Guest 0.5 -60 0.5", "fill -2 -60 3 8 -58 5 air",
                "clear Guest", "xp set Guest 23 levels", "item replace entity Guest inventory.0 with minecraft:emerald 17", "item replace entity Guest armor.head with minecraft:diamond_helmet[custom_name='\"kept\"']",
                "setblock 0 -60 4 minecraft:chest{Items:[{Slot:3b,id:\"create:precision_mechanism\",count:5}]}",
                "setblock 2 -60 4 create:item_vault", "item replace block 2 -60 4 container.0 with create:brass_ingot 33",
                "setblock 4 -60 4 brassterminal:crafting_terminal{Items:[{Slot:4b,id:\"minecraft:stick\",count:7}]}",
                "setblock 6 -60 4 firebox:firebox{Fuel:{Size:1,Items:[{Slot:0,id:\"minecraft:coal\",count:9}]}}");
        if (known("worldtiers status")) {
            console("worldtiers set 2");
            check("the tier can be set", console("worldtiers status").contains("2"));
        } else log("no world tiers in this build");
        if (ModList.get().isLoaded("nexus")) {
            check("Nexus opens", open());
            act("lock", "", 9);
            check("a slot is locked", until(() -> (Locks.clientMask >> 9 & 1) == 1, 5000));
            close();
        }
        sleep(1500);
        console("save-all flush");
        Map<String, String> before = snapshot();
        for (var e : before.entrySet()) log(e.getKey() + ": " + e.getValue());
        check("the chest was filled", before.get("a chest").contains("precision_mechanism"));
        check("the terminal was filled", before.get("the grid of a crafting terminal").contains("stick"));
        check("the firebox was filled", before.get("fuel in a firebox").contains("coal"));
        disconnect();
        say("left"); // server.py stops the server; the next one empties this folder and says hosting again
        long end = System.currentTimeMillis() + 180_000;
        while (Files.exists(SYNC.resolve("left"))) { if (System.currentTimeMillis() > end) throw new IllegalStateException("the server did not start again"); sleep(200); }
        hear("hosting");
        run(() -> Locks.clientMask = 0);
        connect("joined again after the restart");
        sleep(2000);
        Map<String, String> after = snapshot();
        for (var e : before.entrySet()) {
            boolean same = e.getValue().equals(after.get(e.getKey()));
            if (!same) log("was " + e.getValue() + " | is " + after.get(e.getKey()));
            check("kept over a restart: " + e.getKey(), same);
        }
        if (ModList.get().isLoaded("nexus")) check("the locked slot is locked again on the client", until(() -> (Locks.clientMask >> 9 & 1) == 1, 5000));
        check("the client has the items", client(() -> mc.player.getInventory().countItem(Items.EMERALD)) == 17);
        disconnect();
        say("left");
    }

    private static boolean known(String command) { return !console(command).contains("Unknown or incomplete command"); }

    /** Each answer without the time and thread at the start of a log line. */
    private static Map<String, String> snapshot() {
        Map<String, String> m = new LinkedHashMap<>();
        ASK.forEach((what, command) -> {
            if (command.startsWith("worldtiers") && !known(command)) return;
            m.put(what, console(command).lines().map(l -> l.replaceFirst("^\\[[^]]*] \\[[^]]*]( \\[[^]]*])?: ?", "")).filter(l -> l.contains("Guest") || l.contains("block data") || !command.startsWith("data")).reduce("", (a, b) -> a + b.strip() + " "));
        });
        return m;
    }
}
