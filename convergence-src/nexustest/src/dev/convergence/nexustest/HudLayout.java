package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.client.HudCards;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

/** Everything on the screen at once, at the usual window sizes and GUI scales. The pictures have to be looked at. */
final class HudLayout {
    static final int[][] SIZES = {{1280, 720}, {1920, 1080}, {2560, 1080}};
    static final String CARD = "com.enzonic.aeronauticswinds.client.GreenhouseGoggleHudOverlay";

    static float alpha() { return client(() -> { try { var f = Class.forName(CARD).getDeclaredField("overlayAlpha"); f.setAccessible(true); return f.getFloat(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
    static void info() { run(() -> { try { Class.forName("com.enzonic.aeronauticswinds.client.InfoCardOverlay").getMethod("show", int.class, int.class, int.class, List.class, int.class).invoke(null, 0xFF2A6E3B, 0xE00E1A14, 0xFFFFFFFF, List.of("Wind: 24 km/h north-west", "Weather: gale from the sea", "Pressure: 1002 hPa, falling"), 4000); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }

    static void all(String what) {
        for (int[] s : SIZES) {
            HudRoom.size(s[0], s[1]);
            int max = client(() -> mc.getWindow().calculateScale(0, false));
            for (int k = 1; k <= Math.min(4, max); k++) {
                HudRoom.scale(k); sleep(500);
                int[] real = client(() -> new int[]{mc.getWindow().getWidth(), mc.getWindow().getHeight()});
                if (k == 1) log("window " + real[0] + "x" + real[1] + ", largest scale " + max);
                shot("hud_" + what + "_" + s[0] + "x" + s[1] + "_s" + k);
            }
        }
        HudRoom.size(1280, 720); HudRoom.scale(2);
    }

    static void main() {
        create();
        close();
        run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); });
        boolean winds = ModList.get().isLoaded("aeronauticswinds");
        srv(p -> { p.setInvulnerable(true); var inv = p.getInventory(); inv.clearContent();
            inv.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
            int n = 9;
            for (String id : List.of("minecraft:compass", "minecraft:filled_map", "minecraft:clock", "sereneseasons:calendar", "legendarysurvivaloverhaul:thermometer")) { ItemStack s = item(id, 1); if (!s.isEmpty()) inv.setItem(n++, s); }
            if (ModList.get().isLoaded("create")) p.setItemSlot(EquipmentSlot.HEAD, item("create:goggles", 1));
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            for (var e : List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DIG_SPEED, MobEffects.JUMP, MobEffects.LUCK, MobEffects.WEAKNESS, MobEffects.UNLUCK, MobEffects.GLOWING)) p.addEffect(new MobEffectInstance(e, 60000));
            // a glass house round the player
            BlockPos o = p.blockPosition();
            for (int x = -4; x <= 4; x++) for (int y = -1; y <= 5; y++) for (int z = -4; z <= 4; z++)
                if (Math.abs(x) == 4 || y == 5 || Math.abs(z) == 4) p.level().setBlockAndUpdate(o.offset(x, y, z), Blocks.GLASS.defaultBlockState());
        });
        if (ModList.get().isLoaded("legendarysurvivaloverhaul")) HudRoom.hurt();
        if (ModList.get().isLoaded("curios")) Belts.fill();
        sleep(2500);
        shot("hud_start");
        if (winds) {
            check("without Tab there is no greenhouse card", alpha() == 0);
            HudCards.key = () -> true; sleep(1500);
            check("with Tab held it is there: " + alpha(), alpha() > 0.9f);
            shot("greenhouse_tab");
            run(() -> mc.setScreen(new net.minecraft.client.gui.screens.ChatScreen(""))); sleep(400);
            check("not behind an open screen, though the key is down", alpha() == 0);
            run(() -> mc.setScreen(null)); sleep(1200);
            check("back when the screen closes and the key is still down", alpha() > 0.9f);
            HudCards.key = () -> false; sleep(200);
            check("gone with the key", alpha() == 0);
            // the game's own memory of the key says down, the key is up: the window lost the release
            Belts.hold(mc.options.keyPlayerList, true); sleep(500);
            check("a release that was missed does not keep it", client(() -> mc.options.keyPlayerList.isDown()) && alpha() == 0);
            Belts.hold(mc.options.keyPlayerList, false);
        }
        all("plain");
        if (winds) { HudCards.key = () -> true; info(); sleep(1500); shot("greenhouse_and_info");
            int y = client(HudCards::greenhouseY);
            check("the greenhouse card is right below the info card: " + y, y > 40 && y < 70); all("tab_info"); HudCards.key = () -> false; run(() -> { try { Class.forName("com.enzonic.aeronauticswinds.client.InfoCardOverlay").getMethod("clear").invoke(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }); }
        var bar = server(p -> { var b = new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.literal("A boss with a rather long name"), net.minecraft.world.BossEvent.BossBarColor.RED, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS); b.addPlayer(p); return b; });
        sleep(1500); all("boss");
        srv(p -> bar.removeAllPlayers());
        BlockPos bed = server(p -> p.blockPosition().offset(1, 0, 0));
        srv(p -> { p.serverLevel().setDayTime(14000); BlockPos b = bed;
            var red = Blocks.RED_BED.defaultBlockState();
            p.level().setBlockAndUpdate(b, red.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT).setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST));
            p.level().setBlockAndUpdate(b.east(), red.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD).setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST)); });
        sleep(800);
        for (int[] s : SIZES) for (int k = 1; k <= 4; k++) {
            HudRoom.size(s[0], s[1]);
            if (k > client(() -> mc.getWindow().calculateScale(0, false))) continue;
            HudRoom.scale(k);
            srv(p -> { p.serverLevel().setDayTime(14000); p.teleportTo(bed.getX() - 0.5, bed.getY(), bed.getZ() + 0.5); if (!p.isSleeping()) p.startSleepInBed(bed.east()).ifLeft(r -> log("bed: " + r)); });
            boolean in = until(() -> mc.player.isSleeping(), 3000); sleep(900);
            check("asleep at " + s[0] + "x" + s[1] + " scale " + k, in);
            shot("hud_sleep_" + s[0] + "x" + s[1] + "_s" + k);
            srv(p -> { if (p.isSleeping()) p.stopSleepInBed(true, true); }); sleep(400); close();
        }
        HudRoom.size(1280, 720); HudRoom.scale(2);
    }
}
