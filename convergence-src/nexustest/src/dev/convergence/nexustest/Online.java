package dev.convergence.nexustest;

import static dev.convergence.nexustest.Lan.*;
import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import java.util.regex.Pattern;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ResultContainer;

/** The things of the third brief with a server that is another program: run.py NAME Online --user Guest --server FOLDER --all ... */
final class Online {
    private static double number(String answer) { var m = Pattern.compile("(-?[0-9]+(?:\\.[0-9]+)?)[dfsb]?\\s*$", Pattern.MULTILINE).matcher(answer.strip()); double d = Double.NaN; while (m.find()) d = Double.parseDouble(m.group(1)); return d; }
    private static double health() { return number(console("data get entity @e[tag=t,limit=1] Health")); }
    private static void use(boolean on) { run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), on); if (on) KeyMapping.click(mc.options.keyUse.getKey()); }); }
    private static void clean() { console("kill @e[type=!player]", "clear Guest", "fill -8 199 -8 8 199 16 smooth_stone", "fill -8 200 -8 8 206 16 air", "tp Guest 0.5 200 0.5 0 8"); sleep(1500); check("the scene stands in the open", client(() -> mc.level.getBlockState(new BlockPos(0, 199, 2)).is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE) && mc.level.getBlockState(new BlockPos(0, 201, 2)).isAir() && mc.player.blockPosition().getY() == 200)); }

    static void main() {
        hear("hosting");
        connect("joined the dedicated server");
        console("op Guest", "gamerule doMobSpawning false", "gamerule sendCommandFeedback true", "difficulty normal", "time set noon", "weather clear 1000000", "gamerule doWeatherCycle false", "gamerule doDaylightCycle false", "forceload add -8 -8 8 16", "gamemode survival Guest", "effect give Guest minecraft:resistance infinite 4 true", "effect give Guest minecraft:saturation infinite 0 true", "scoreboard objectives add kills playerKillCount", "scoreboard objectives add mobs minecraft.custom:minecraft.mob_kills");
        sleep(3000);
        JoinBook.arrows();
        for (String[] t : new String[][] {{"throwback:soul_tome", "3"}, {"throwback:tidal_tome", "9"}}) {
            clean();
            console("summon minecraft:husk 0.5 200 " + t[1] + ".5 {NoAI:1b,Tags:[\"t\"],Silent:1b,PersistenceRequired:1b}", "attribute @e[tag=t,limit=1] minecraft:generic.max_health base set 500", "data merge entity @e[tag=t,limit=1] {Health:500f}", "item replace entity Guest weapon.mainhand with " + t[0]);
            run(() -> mc.player.getInventory().selected = 0); console("item replace entity Guest hotbar.0 with " + t[0]); sleep(1500);
            double before = health(), mana = client(() -> (double) ClientMagicData.getPlayerMana());
            use(true); sleep(1500); shot("online_" + t[0].substring(10)); sleep(1500); double left = client(() -> (double) ClientMagicData.getPlayerMana()); use(false); sleep(1000);
            double after = health(); String held = console("data get entity Guest SelectedItem");
            check("untouched before the first cast: " + before, before == 500);
            check(t[0] + " on a server: health " + before + " to " + after + ", mana " + mana + " to " + left, after < before - 10 && left < mana - 5);
            check("and it does not wear out", !held.contains("damage") && held.contains(t[0]));
        }
        clean();
        console("scoreboard players set Guest mobs 0", "item replace entity Guest hotbar.0 with minecraft:stick[enchantments={levels:{\"minecraft:fire_aspect\":3}}]",
                "summon minecraft:husk 0.5 200 2.5 {NoAI:1b,Tags:[\"t\"],Silent:1b,PersistenceRequired:1b}"); sleep(1500);
        Entity e = client(() -> { for (var x : mc.level.entitiesForRendering()) if (BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getPath().equals("husk")) return x; return null; });
        check("the client sees the husk", e != null);
        run(() -> { mc.player.getInventory().selected = 0; mc.gameMode.attack(mc.player, e); }); sleep(600);
        log("fire on it " + console("data get entity @e[tag=t,limit=1] Fire").strip() + ", rain " + client(() -> mc.level.isRaining()) + ", health " + console("data get entity @e[tag=t,limit=1] Health").strip());
        console("data merge entity @e[tag=t,limit=1] {Health:6.5f}"); long t0 = System.currentTimeMillis();
        while (System.currentTimeMillis() - t0 < 14000 && !console("execute if entity @e[tag=t]").contains("failed")) sleep(300);
        check("the husk burns to death", console("execute if entity @e[tag=t]").contains("failed"));
        double kills = number(console("scoreboard players get Guest mobs").replaceAll("\\[mobs\\].*", ""));
        log("burned to death " + (System.currentTimeMillis() - t0) / 1000.0 + " s after the blow; answer: " + console("scoreboard players get Guest mobs").strip());
        check("the kill by fire counts for the player on a server", console("execute if score Guest mobs matches 1.."). contains("passed"));

        clean();
        console("setblock 0 200 3 brassterminal:crafting_terminal", "setblock -1 200 3 brassterminal:storage_pipe", "setblock -2 200 3 brassterminal:storage_pipe", "setblock -3 200 3 brassterminal:storage_link", "setblock -4 200 3 minecraft:chest",
                "item replace block -4 200 3 container.0 with minecraft:oak_planks 40", "setblock 3 200 3 handcrafted:oak_chair", "setblock 4 200 3 handcrafted:oak_cupboard"); sleep(2000);
        log("pipe on the client: " + client(() -> mc.level.getBlockState(new BlockPos(-1, 200, 3)) + " | " + mc.level.getBlockState(new BlockPos(-3, 200, 3)) + " | " + mc.level.getBlockState(new BlockPos(3, 200, 3))));
        run(() -> { mc.player.setYRot(20); mc.player.setXRot(20); }); shot("online_pipes");
        run(() -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(0.5, 200.5, 3), net.minecraft.core.Direction.NORTH, new BlockPos(0, 200, 3), false)));
        check("the terminal opens", until(() -> nexus() != null && nexus().currentPage().id.equals(NexusMenu.G_TERMINAL), 5000)); sleep(1500);
        shot("online_terminal");
        if (nexus() != null) {
            run(() -> dev.convergence.terminal.TerminalMenu.shownHere.sendFill(net.minecraft.resources.ResourceLocation.parse("minecraft:crafting_table"), false)); sleep(1200);
            int g = start(NexusMenu.G_TERMINAL_CRAFT);
            check("planks come through the pipes from the chest", client(() -> menu().slots.get(g).getItem().is(net.minecraft.world.item.Items.CRAFTING_TABLE)));
            close();
        }

        clean();
        console("item replace entity Guest inventory.0 with minecraft:polished_diorite 8"); sleep(800);
        check("Nexus opens", open()); pane(2); sleep(800);
        run(() -> {}); clickSlot(NexusMenu.MAIN, 0); clickSlot(NexusMenu.CRAFT, 1); clickSlot(NexusMenu.CRAFT + 3, 1); clickSlot(NexusMenu.MAIN, 0); sleep(900);
        int n = Cycles.n(); String first = shown(); log("results offered: " + n + ", the server took " + first);
        check("two pillars are offered", n >= 2);
        if (n >= 2) {
            Cycles.press(0); sleep(900); String second = shown();
            check("a click changes what the server gives: " + first + " to " + second, !second.equals(first) && second.contains("pillar"));
            shot("online_cycle"); quick(NexusMenu.RESULT); sleep(900); close();
            check("and that is what lands in the inventory", has("container.*", second) && !has("container.*", first));
        }
        disconnect(); say("left"); sleep(1500);
        check("back at the title", client(() -> mc.level == null));
    }
    private static String shown() { return client(() -> { for (var s : mc.player.containerMenu.slots) if (s.container instanceof ResultContainer) return BuiltInRegistries.ITEM.getKey(s.getItem().getItem()).toString(); return "?"; }); }
}
