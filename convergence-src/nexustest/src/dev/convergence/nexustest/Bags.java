package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Sleeping bags and hammocks (Comforts) with Better Days and Legendary Survival: night skipped, spawn point kept, textures, recipes. */
final class Bags {
    static final BlockPos BED = new BlockPos(40, -60, 40);

    static void cmd(String s) { srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withPermission(4).withSuppressedOutput(), s)); }
    static long day() { return server(p -> p.serverLevel().getDayTime()); }
    static boolean sleeping() { return server(p -> p.isSleeping()); }
    static boolean spawnKept() { return server(p -> BED.equals(p.getRespawnPosition()) && p.getRespawnDimension() == Level.OVERWORLD); }
    static void stand(double x, double z, float yaw, float pitch) {
        srv(p -> p.teleportTo(p.serverLevel(), x, -60, z, yaw, pitch));
        sleep(700);
    }
    static void use(BlockPos pos, Direction side) {
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).relative(side, 0.5), side, pos, false)));
    }
    /** Waits until the player is up again; returns the time slept through. */
    static long nap(long from) {
        long end = System.currentTimeMillis() + 60000;
        while (sleeping() && System.currentTimeMillis() < end) sleep(50);
        return day() - from;
    }
    static void block(String id, int x, int z) {
        cmd("fill " + x + " -60 " + z + " " + x + " -60 " + (z + 1) + " air"); // half a bed breaks the other half
        cmd("setblock " + x + " -60 " + z + " " + id + "[facing=south,part=foot]");
        cmd("setblock " + x + " -60 " + (z + 1) + " " + id + "[facing=south,part=head]");
    }

    static void main() {
        create();
        close();
        srv(p -> {
            p.server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, p.server);
            p.setRespawnPosition(Level.OVERWORLD, BED, 0, true, false);
            p.getInventory().clearContent();
        });
        textures();
        recipes();

        // a bag from the hand: placed, slept in, packed up again
        stand(0.5, 0.5, 0, 60);
        cmd("time set 6000");
        srv(p -> p.getInventory().setItem(0, item("comforts:sleeping_bag_red", 1)));
        run(() -> mc.player.getInventory().selected = 0);
        sleep(600);
        use(new BlockPos(0, -61, 2), Direction.UP);
        sleep(1500);
        check("by day a bag does not put you to sleep", !sleeping());
        cmd("fill -3 -60 -3 6 -58 6 air");
        srv(p -> p.getInventory().clearContent());
        cmd("kill @e[type=item]");
        cmd("time set 13500");
        cmd("weather clear");
        srv(p -> { p.setHealth(8); p.getInventory().setItem(0, item("comforts:sleeping_bag_red", 1)); });
        sleep(600);
        log("before: health " + server(p -> p.getHealth()) + " " + temperature());
        long t = day();
        use(new BlockPos(0, -61, 2), Direction.UP);
        sleep(700);
        boolean down = sleeping();
        check("placing a bag at night puts you to sleep", down);
        shot("bag_asleep");
        long slept = nap(t);
        long now = day() % 24000;
        check("the night is skipped: slept " + slept + " ticks, woke at " + now, slept > 8000 && (now < 3000 || now > 23000));
        sleep(500);
        check("the bed stays the spawn point", spawnKept());
        check("the bag is packed up again", server(p -> p.getInventory().countItem(item("comforts:sleeping_bag_red", 1).getItem())) == 1);
        log("after: health " + server(p -> p.getHealth()) + " " + temperature());

        // a bag that is already on the ground
        block("comforts:sleeping_bag_blue", 3, 2);
        srv(p -> p.getInventory().clearContent());
        cmd("time set 14000");
        stand(2.0, 1.0, 0, 60);
        t = day();
        use(new BlockPos(3, -60, 2), Direction.UP);
        sleep(700);
        check("a bag on the ground can be slept in", sleeping());
        slept = nap(t);
        check("again the night is skipped: " + slept + ", woke at " + day() % 24000, slept > 8000);
        sleep(300);
        check("the spawn point is still the bed", spawnKept());
        check("the bag stays where it was", server(p -> !p.serverLevel().getBlockState(new BlockPos(3, -60, 2)).isAir()));

        // a real bed still sets it
        block("minecraft:red_bed", 3, 2);
        cmd("time set 14000");
        stand(2.0, 1.0, 0, 60);
        use(new BlockPos(3, -60, 2), Direction.UP);
        sleep(700);
        check("a bed still works", sleeping());
        srv(p -> p.setHealth(8));
        nap(day());
        sleep(500);
        log("after a bed: health " + server(p -> p.getHealth()));
        check("a bed still sets the spawn point", !spawnKept());
        srv(p -> p.setRespawnPosition(Level.OVERWORLD, BED, 0, true, false));

        // hammock: day into dusk
        block("comforts:hammock_green", 3, 2);
        cmd("time set 3000");
        stand(2.0, 1.0, 0, 60);
        t = day();
        use(new BlockPos(3, -60, 2), Direction.UP);
        sleep(700);
        check("a hammock works by day", sleeping());
        slept = nap(t);
        log("hammock slept " + slept + ", woke at " + day() % 24000);
        check("a hammock ends at dusk", slept > 8000 && day() % 24000 > 11000 && day() % 24000 < 14500);
        sleep(300);
        check("a hammock keeps the spawn point", spawnKept());
        cmd("time set 15000");
        sleep(500);
        use(new BlockPos(3, -60, 2), Direction.UP);
        sleep(700);
        check("a hammock does not work at night", !sleeping());

        // pictures
        cmd("time set 5000");
        cmd("gamerule doDaylightCycle false");
        cmd("fill -3 -60 -3 12 -58 8 air");
        cmd("kill @e[type=item]");
        DyeColor[] c = DyeColor.values();
        for (int i = 0; i < 16; i++) block("comforts:sleeping_bag_" + c[i].getName(), i % 8, 2 + i / 8 * 3);
        srv(p -> { p.getInventory().clearContent(); for (int i = 0; i < 9; i++) p.getInventory().setItem(i, item("comforts:sleeping_bag_" + c[i].getName(), 1)); });
        srv(p -> { p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), 4.0, -56.5, -0.5, 0, 52); });
        sleep(3000);
        shot("bags_all");
        cmd("fill -3 -60 -3 12 -58 8 air");
        block("minecraft:red_bed", 1, 3);
        block("comforts:sleeping_bag_red", 3, 3);
        block("comforts:sleeping_bag_cyan", 5, 3);
        block("comforts:hammock_cyan", 7, 3);
        srv(p -> p.teleportTo(p.serverLevel(), 4.5, -58.6, -0.2, 0, 32));
        sleep(2500);
        shot("bags_and_bed");
    }

    static String temperature() {
        return "temperature " + server(p -> { try {
            return String.valueOf(sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil.getTempAttachment(p).getTemperatureLevel());
        } catch (Throwable x) { return "unread: " + x; } });
    }

    static void textures() {
        int bad = 0;
        for (DyeColor c : DyeColor.values()) for (String k : List.of("sleeping_bag", "hammock")) {
            var atlas = client(() -> mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS));
            for (String t : List.of("item/" + k + "_" + c.getName(), "entity/" + k + "/" + c.getName())) {
                var s = client(() -> atlas.apply(ResourceLocation.fromNamespaceAndPath("comforts", t)));
                String from = mc.getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath("comforts", "textures/" + t + ".png")).map(r -> r.sourcePackId()).orElse("nowhere");
                if (s.contents().name().equals(MissingTextureAtlasSprite.getLocation()) || !from.contains("convergence")) { bad++; log("texture " + t + " from " + from); }
            }
        }
        check("every colour has our texture, " + bad + " bad", bad == 0);
    }

    static void recipes() {
        int[] n = new int[2];
        until(() -> dev.emi.emi.api.EmiApi.getRecipeManager() != null && !dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().isEmpty(), 60000);
        for (DyeColor c : DyeColor.values()) {
            String id = "comforts:sleeping_bag_" + c.getName();
            var out = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByOutput(dev.emi.emi.api.stack.EmiStack.of(item(id, 1))));
            if (c == DyeColor.RED) for (var r : out) log("EMI " + r.getId() + " from " + r.getInputs());
            if (out.stream().anyMatch(r -> r.getId() != null && r.getId().toString().equals(id))) n[0]++;
        }
        check("EMI shows the recipe of every colour: " + n[0], n[0] == 16);
    }
}
