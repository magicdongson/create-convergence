package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Every item that Better Combat swings, each at a zombie, alone and in both hands, seen from both sides. If the game crashes, the last "weapon" line in the log names the culprit. */
final class Weapons {
    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true); p.serverLevel().setDayTime(6000); p.getInventory().clearContent();
            p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            BlockPos o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, 0, -6), o.offset(6, 5, 6))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-6, -1, -6), o.offset(6, -1, 6))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5);
        });
        run(() -> mc.player.getInventory().selected = 0);
        TreeMap<String, String> bad = new TreeMap<>();
        List<String> all = client(() -> {
            List<String> l = new ArrayList<>();
            for (var it : BuiltInRegistries.ITEM) {
                String id = BuiltInRegistries.ITEM.getKey(it).toString();
                try {
                    var a = WeaponRegistry.getAttributes(new ItemStack(it));
                    if (a == null) continue;
                    l.add(id);
                    if (a.attacks() == null || a.attacks().length == 0) { bad.put(id, "no attacks"); continue; }
                    for (var k : a.attacks()) {
                        if (k.animation() == null) bad.put(id, "an attack without a movement");
                        else if (PlayerAnimationRegistry.getAnimation(ResourceLocation.parse(k.animation())) == null) bad.put(id, "movement missing: " + k.animation());
                        if (k.hitbox() == null) bad.put(id, "an attack without a hitbox");
                    }
                    if (a.pose() != null && !a.pose().isEmpty() && PlayerAnimationRegistry.getAnimation(ResourceLocation.parse(a.pose())) == null) bad.put(id, "pose missing: " + a.pose());
                } catch (RuntimeException x) { bad.put(id, x.toString()); }
            }
            return l;
        });
        bad.forEach((k, v) -> log("bad data: " + k + ": " + v));
        check("every one of " + all.size() + " weapons has whole data, bad: " + bad.size(), bad.isEmpty() && all.size() > 300);
        // a run in the whole pack may take 20 minutes, too little for all: --part 300 starts at the 300th
        String from = System.getProperty("nexustest.part", "");
        if (from.matches("\\d+")) { log("from weapon " + from + " of " + all.size()); all = all.subList(Integer.parseInt(from) - 1, all.size()); }
        Set<String> played = new HashSet<>();
        int n = 0, other = 0;
        for (String id : all) {
            if (n++ % 12 == 0) srv(p -> { // what the weapons left lying around, and a fresh target
                for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40))) e.discard();
                var z = EntityType.ZOMBIE.create(p.serverLevel());
                z.moveTo(p.getX(), p.getY(), p.getZ() + 1.8, 180, 0); z.setNoAi(true); z.setPersistenceRequired();
                z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); z.setHealth(1000); z.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
                p.serverLevel().addFreshEntity(z);
                p.removeAllEffects(); p.getFoodData().setFoodLevel(20); p.setHealth(p.getMaxHealth());
            });
            CameraType view = CameraType.values()[n % 3];
            run(() -> mc.options.setCameraType(view));
            for (boolean both : new boolean[] {false, true}) {
                log("weapon " + id + (both ? " in both hands" : ""));
                srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 1)); p.setItemInHand(InteractionHand.OFF_HAND, both ? item(id, 1) : ItemStack.EMPTY); });
                sleep(260);
                int fresh = client(() -> { int c = 0; var a = WeaponRegistry.getAttributes(mc.player.getMainHandItem()); if (a != null) for (var k : a.attacks()) if (played.add(k.animation())) c++; return c == 0 ? 1 : a.attacks().length; });
                // with two weapons the second blow comes from the other hand
                int blows = both ? 2 : fresh;
                for (int i = 0; i < blows; i++) {
                    if (both && i == 1 && client(() -> { var h = net.bettercombat.logic.PlayerAttackHelper.getCurrentAttack(mc.player, 1); return h != null && h.isOffHand(); })) other++;
                    run(() -> KeyMapping.click(mc.options.keyAttack.getKey()));
                    long wait = client(() -> (long) (mc.player.getCurrentItemAttackStrengthDelay() * 50));
                    sleep(blows == 1 ? Math.min(450, wait) : Math.min(1600, wait + 60));
                }
            }
            if (client(() -> mc.screen != null)) close();
        }
        check("all " + n + " weapons were swung, each alone and in both hands, " + other + " of them also strike with the other hand, movements seen " + played.size(), n == all.size());
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }
}
