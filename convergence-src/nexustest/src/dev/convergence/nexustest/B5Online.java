package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil;

/** Brief 5 on a server that is another program: srv.sh NAME B5Online 6 --all --user Guest --server /t/server5 --own-server ... */
final class B5Online {
    static final BlockPos URN = new BlockPos(0, 200, 3), ORE = new BlockPos(0, 201, 3);

    static boolean canteen(String id) {
        console("item replace entity Guest weapon.mainhand with legendarysurvivaloverhaul:" + id); sleep(900);
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(URN), Direction.NORTH, URN, false)));
        boolean ok = until(() -> { var s = mc.player.getMainHandItem(); return ThirstUtil.getCapacityTag(s) >= 10 && ThirstUtil.getHydrationEnumTag(s) == sfiomn.legendarysurvivaloverhaul.api.thirst.HydrationEnum.PURIFIED; }, 5000);
        log(id + " " + client(() -> ThirstUtil.getCapacityTag(mc.player.getMainHandItem()) + " " + ThirstUtil.getHydrationEnumTag(mc.player.getMainHandItem())));
        return ok;
    }

    static void main() {
        hear("hosting");
        connect("joined the dedicated server");
        console("op Guest", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set noon", "difficulty normal", "gamemode survival Guest", "effect give Guest minecraft:resistance infinite 10 true", "forceload add -32 -32 32 32", "fill -10 199 -10 10 199 10 smooth_stone",
            "fill -10 200 -10 10 206 10 air", "tp Guest 0.5 200 0.5 0 20", "setblock 0 200 3 thaumaturge:everfull_urn");
        check("the player stands there", until(() -> mc.level.getBlockState(URN).getBlock() == B5.b("thaumaturge:everfull_urn"), 20000)); close(); sleep(5000);
        check("the urn fills a canteen", canteen("canteen"));
        console("setblock 0 200 3 air", "setblock 0 200 3 thaumaturge:everfull_urn"); sleep(5000);
        check("and a large one", canteen("large_canteen"));
        shot("b5_online_urn");

        // a boss
        int none = client(() -> B5Hunt.pins().size()); check("no waypoints at first: " + none, none == 0);
        console("summon minecraft:wither 6 202 -6 {NoAI:1b,PersistenceRequired:1b,Tags:[\"b5\"]}"); check("the Wither has a waypoint: " + B5Hunt.text(), B5Hunt.count(1));
        console("summon minecraft:warden -6 200 -6 {NoAI:1b,PersistenceRequired:1b,Tags:[\"b5w\"]}"); check("a second boss, two waypoints: " + B5Hunt.text(), B5Hunt.count(2));
        disconnect(); connect("joined again"); close();
        check("after joining again both are there once: " + B5Hunt.text(), B5Hunt.count(2));
        console("kill @e[tag=b5]"); check("the dead one is off the map: " + B5Hunt.text(), B5Hunt.count(1));
        console("tp @e[tag=b5w] 0 -500 0", "kill @e[tag=b5w]"); check("all gone: " + B5Hunt.text(), B5Hunt.count(0));

        // the own wolf and a cow in the way of a spell
        var u = client(() -> mc.player.getUUID()); int[] n = net.minecraft.core.UUIDUtil.uuidToIntArray(u); String owner = "[I;" + n[0] + "," + n[1] + "," + n[2] + "," + n[3] + "]";
        for (String s : new String[]{"fireball", "icicle", "lightning_bolt", "fire_breath"}) {
            console("tp Guest 0.5 200 0.5 180 5", "summon minecraft:wolf 0.5 200 -4 {NoAI:1b,Tags:[\"mine\"],Owner:" + owner + "}", "summon minecraft:wolf 1.6 200 -4 {NoAI:1b,Tags:[\"theirs\"],Owner:[I;1,2,3,4]}"); sleep(700);
            console("cast Guest irons_spellbooks:" + s + " 3"); sleep(4000);
            String mine = console("data get entity @e[tag=mine,limit=1] Health"), theirs = console("data get entity @e[tag=theirs,limit=1] Health"), full = console("execute as @e[tag=mine] run attribute @s minecraft:generic.max_health get");
            check(s + ": my wolf " + mine.strip() + "; another's " + theirs.strip() + "; most " + full.strip(), number(mine) > 0 && number(mine) >= number(full));
            console("tp @e[tag=mine] 0 -500 0", "tp @e[tag=theirs] 0 -500 0", "kill @e[tag=mine]", "kill @e[tag=theirs]", "kill @e[type=item]");
        }

        // mithril with wolfram, mined by hand
        console("tp Guest 0.5 200 0.5 0 0", "setblock 0 200 3 air", "setblock 0 201 3 irons_spellbooks:mithril_ore", "item replace entity Guest weapon.mainhand with subterrous:wolfram_pickaxe"); sleep(1500);
        B5Online.mine(); sleep(1200);
        check("wolfram mined the mithril", client(() -> mc.level.getBlockState(ORE).isAir()) && (console("execute if entity @e[type=item,nbt={Item:{id:\"irons_spellbooks:raw_mithril\"}}]").contains("passed") || client(() -> mc.player.getInventory().items.stream().anyMatch(x -> x.is(item("irons_spellbooks:raw_mithril", 1).getItem())))));
        log("far land on a server: " + client(() -> net.neoforged.fml.ModList.get().isLoaded("voxyseedgen"))); run(() -> { if (net.neoforged.fml.ModList.get().isLoaded("voxyseedgen")) mc.player.connection.sendCommand("voxyseedgen status"); }); sleep(1500); shot("b5_online_seedgen");
    }

    static float number(String s) { var m = java.util.regex.Pattern.compile("(-?\\d+(?:\\.\\d+)?)f?\\s*$").matcher(s.strip()); return m.find() ? Float.parseFloat(m.group(1)) : -1; }

    static void mine() {
        run(() -> mc.gameMode.startDestroyBlock(ORE, Direction.NORTH));
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end && !client(() -> mc.level.getBlockState(ORE).isAir())) { run(() -> { mc.gameMode.continueDestroyBlock(ORE, Direction.NORTH); mc.player.swing(InteractionHand.MAIN_HAND); }); sleep(50); }
    }
}
