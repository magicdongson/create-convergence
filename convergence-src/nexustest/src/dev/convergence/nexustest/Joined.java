package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A player on a separate server with the pack's server mods. The script that starts this passes Lan.console on to that server. */
final class Joined {
    static final String ME = mc.getUser().getName();
    static final BlockPos AT = new BlockPos(0, 100, 2);

    static void block(String id, boolean fire) {
        Lan.console("fill -3 100 -1 3 103 5 minecraft:air", "fill -3 99 -1 3 99 5 minecraft:stone", "setblock 0 99 2 " + (fire ? "kaleidoscope_cookery:stove[lit=true]" : "minecraft:stone"), "setblock 0 100 2 " + id, "tp " + ME + " 0.5 100 0.5 0 35");
        until(() -> mc.level.getBlockState(AT).is(BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(id))), 6000);
        sleep(500);
    }
    static void use(boolean sneak) {
        run(() -> mc.options.keyShift.setDown(sneak)); sleep(500);
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(AT), Direction.UP, AT, false))); sleep(500);
        run(() -> mc.options.keyShift.setDown(false)); sleep(300);
    }
    static void station(String id, boolean fire) {
        block(id, fire);
        use(false);
        boolean open = until(() -> (Boolean) KitchenByHand.diegesis("isFocused", new Class<?>[0]), 6000);
        sleep(1200);
        check("on a server, " + id + " opens close up", open);
        if (id.endsWith("chopping_board") && open) {
            KitchenByHand.b = AT;
            shot("board_on_server");
            Lan.console("item replace entity " + ME + " player.cursor with minecraft:cooked_cod 1"); sleep(1000);
            float[] s = KitchenByHand.on(.5, .15, .5);
            click(s[0], s[1], 0); sleep(1500);
            String d = Lan.console("data get block 0 100 2");
            check("on a server, a click puts the fish on the board: " + d.substring(0, Math.min(300, d.length())), d.contains("minecraft:cooked_cod"));
        }
        KitchenByHand.leave();
        check("and closes again, " + id, client(() -> mc.screen == null));
    }

    static void main() throws Exception {
        Lan.port = 25999;
        Lan.connect("joined a separate server");
        Lan.console("gamemode survival " + ME, "fill -3 99 -1 3 99 5 minecraft:stone", "tp " + ME + " 0.5 100 0.5 0 35", "gamerule doMobSpawning false", "clear " + ME, "time set day");
        for (String s : new String[] {"pot", "stockpot", "steamer", "teapot"}) station("kaleidoscope_cookery:" + s, true);
        for (String s : new String[] {"chopping_board", "shawarma_spit", "bamboo_tray", "millstone"}) station("kaleidoscope_cookery:" + s, false);
        station("farmersdelight:cutting_board", false);

        Lan.console("clear " + ME, "item replace entity " + ME + " hotbar.0 with create:wrench"); run(() -> mc.player.getInventory().selected = 0); sleep(500);
        block("alloyed:bronze_block", false);
        use(true);
        check("on a server, the wrench picks up a bronze block", Lan.console("execute if items entity " + ME + " container.* alloyed:bronze_block").contains("passed"));

        String skills = Lan.console("attribute " + ME + " irons_spellbooks:max_mana get");
        log("mana " + skills);
        check("still on the server at the end", client(() -> mc.getConnection() != null && mc.level != null && mc.player.isAlive()));
        shot("joined_end");
        Lan.disconnect();
        Lan.connect("joined the server a second time");
        Lan.disconnect();
    }
}
