package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.bettercombat.api.fx.ConditionalTrailAppearance;
import net.bettercombat.api.fx.TrailAppearance;
import net.bettercombat.client.ClientNetwork;
import net.bettercombat.client.particle.SlashParticleUtil;
import net.bettercombat.logic.AnimatedHand;
import net.bettercombat.logic.WeaponRegistry;
import net.bettercombat.network.Packets;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** What {@link Weapons} leaves out: whole rows of blows, everything that can come between a blow, and a second player seen swinging. The last "swings" line in the log names what the game died of. */
final class Swings {
    private static final int OTHER = -77001;
    private static BlockPos o;

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true); p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true);
            p.serverLevel().setDayTime(6000); p.getInventory().clearContent(); o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 6, 9))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 9))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        });
        gap();
        List<String> all = client(() -> BuiltInRegistries.ITEM.stream().filter(i -> WeaponRegistry.getAttributes(new ItemStack(i)) != null).map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).sorted().toList());
        log("weapons here: " + all.size());
        if (!System.getProperty("nexustest.part", "").equals("between")) { rows(all); watched(all); }
        between();
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }

    /** A weapon whose trail has no "conditional" list, as a data pack may leave it out. */
    private static void gap() {
        String s = client(() -> {
            try { var m = new ConditionalTrailAppearance().merge(new ConditionalTrailAppearance(TrailAppearance.DEFAULT, null)); return m.conditional() != null ? "fine" : "null"; }
            catch (RuntimeException x) { return x.toString(); }
        });
        check("a trail without a conditional list is no crash: " + s, s.equals("fine"));
        if (net.neoforged.fml.ModList.get().isLoaded("combine")) {
            String t = client(() -> { var bad = new ArrayList<String>(); int n = 0;
                for (var i : BuiltInRegistries.ITEM) { var a = WeaponRegistry.getAttributes(new ItemStack(i)); if (a == null || a.trailAppearance() == null) continue; n++; if (a.trailAppearance().conditional() == null) bad.add(i.toString()); }
                return n + " with a trail, without the list: " + bad; });
            check(t, t.startsWith("17 ") && t.endsWith("[]"));
        }
    }

    private static void fresh() {
        srv(p -> {
            p.stopRiding();
            for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(40))) e.discard();
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 5);
            p.getInventory().clearContent(); p.removeAllEffects(); p.getFoodData().setFoodLevel(20); p.setHealth(p.getMaxHealth());
            var z = EntityType.HUSK.create(p.serverLevel());
            z.moveTo(o.getX() + .5, o.getY(), o.getZ() + 2.3, 180, 0); z.setNoAi(true); z.setPersistenceRequired();
            z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); z.setHealth(1000); z.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            p.serverLevel().addFreshEntity(z);
        });
        run(() -> mc.player.getInventory().selected = 0);
    }
    private static void hands(String main, String off) {
        srv(p -> { p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item(main, 1)); p.setItemInHand(InteractionHand.OFF_HAND, off.isEmpty() ? ItemStack.EMPTY : item(off, 1)); });
        until(() -> client(() -> BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(main)), 3000);
    }
    private static void attack() { run(() -> KeyMapping.click(mc.options.keyAttack.getKey())); }
    private static long beat() { return client(() -> (long) (mc.player.getCurrentItemAttackStrengthDelay() * 50)); }

    /** Every blow of the row, and the first again. Only for rows of our own weapons and one weapon of each row the others have. */
    private static void rows(List<String> all) {
        Set<String> seen = new TreeSet<>(); int n = 0, blows = 0;
        for (String id : all) {
            String row = client(() -> Arrays.stream(WeaponRegistry.getAttributes(item(id, 1)).attacks()).map(a -> a.animation()).toList().toString());
            if (!id.startsWith("combine:") && !seen.add(row)) continue;
            log("swings row " + id + " " + row);
            if (n++ % 6 == 0) fresh();
            hands(id, "");
            int view = n % 3; run(() -> mc.options.setCameraType(CameraType.values()[view]));
            sleep(beat() + 100);
            int len = client(() -> WeaponRegistry.getAttributes(mc.player.getMainHandItem()).attacks().length);
            for (int i = 0; i <= len; i++) { attack(); sleep(Math.min(2500, beat() + 100)); blows++; }
            close();
        }
        check(n + " weapons, " + blows + " blows in whole rows", n >= 17);
    }

    /** Another player, as this game is told about by the server: every movement and trail of every weapon, through the packet's own writing and reading. */
    private static void watched(List<String> all) {
        fresh();
        run(() -> {
            var r = new RemotePlayer(mc.level, new GameProfile(UUID.nameUUIDFromBytes(new byte[] {1, 2}), "Onlooker"));
            r.setId(OTHER); r.moveTo(o.getX() + .5, o.getY(), o.getZ() + 3.5, 180, 0); mc.level.addEntity(r);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        int[] n = {0}; List<String> bad = new ArrayList<>();
        for (String id : all) {
            log("swings seen " + id);
            run(() -> {
                var r = (RemotePlayer) mc.level.getEntity(OTHER); ItemStack s = item(id, 1);
                r.setItemSlot(EquipmentSlot.MAINHAND, s);
                var w = WeaponRegistry.getAttributes(s);
                for (var a : w.attacks()) try {
                    var trail = SlashParticleUtil.trailParticlesFromAttack(new net.bettercombat.api.AttackHand(a, new net.bettercombat.api.ComboState(1, w.attacks().length), false, w, s));
                    var pack = new Packets.AttackAnimation(OTHER, AnimatedHand.from(n[0] % 2 == 1, w.isTwoHanded()), a.animation(), 12, .5f, 3, 6, new Packets.SwingParticles(trail, SlashParticleUtil.appearanceFor(r, s)));
                    var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), mc.level.registryAccess());
                    Packets.AttackAnimation.CODEC.encode(buf, pack);
                    ClientNetwork.handleAttackAnimation(Packets.AttackAnimation.CODEC.decode(buf));
                    n[0]++;
                } catch (RuntimeException x) { bad.add(id + " " + x); }
            });
            sleep(90);
        }
        run(() -> mc.level.removeEntity(OTHER, Entity.RemovalReason.DISCARDED));
        bad.forEach(b -> log("bad: " + b));
        check("another player's " + n[0] + " blows with " + all.size() + " weapons are drawn, failed " + bad.size(), bad.isEmpty() && n[0] > all.size());
    }

    private interface Step { void go() throws Exception; }
    /** One weapon swung, and in the middle of the blow something else happens. */
    private static void during(String name, String main, String off, Step s) {
        log("swings between " + name + " with " + main + " / " + off);
        fresh(); hands(main, off);
        try {
            for (int i = 0; i < 3; i++) {
                sleep(Math.min(1500, beat() + 100));
                attack(); sleep(i == 0 ? 60 : i == 1 ? 200 : 420);
                s.go(); sleep(350);
                if (client(() -> mc.screen != null)) close();
            }
        } catch (Exception x) { check(name + ": " + x, false); return; }
        run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), false); KeyMapping.set(mc.options.keyAttack.getKey(), false); });
        check(name + " with " + main + (off.isEmpty() ? "" : " and " + off), client(() -> mc.player != null && mc.player.isAlive()));
    }
    private static void use(boolean on) { run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), on); if (on) KeyMapping.click(mc.options.keyUse.getKey()); }); }
    private static boolean has(String id) { return BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(id)); }

    private static void between() {
        for (String w : List.of("minecraft:iron_sword", "minecraft:diamond_axe", "minecraft:trident", "minecraft:mace", "combine:gravewarden", "combine:nightfall", "create_wt:iron_katana", "irons_spellbooks:claymore", "irons_spellbooks:graybeard_staff",
                "cataclysm:the_incinerator", "ars_nouveau:enchanters_sword", "alloygear:brass_sword", "farmersdelight:skillet")) {
            if (!has(w)) { log("not here: " + w); continue; }
            during("a shield raised", w, "minecraft:shield", () -> { use(true); sleep(300); attack(); sleep(200); use(false); });
            during("two weapons", w, "minecraft:iron_sword", () -> { attack(); sleep(300); attack(); });
            during("the same in both hands", w, w, () -> { attack(); sleep(300); attack(); });
            during("right click", w, "", () -> { use(true); sleep(500); use(false); });
            during("another slot", w, "", () -> { run(() -> mc.player.getInventory().selected = 5); sleep(200); attack(); run(() -> mc.player.getInventory().selected = 0); });
            during("hands swapped", w, "minecraft:torch", () -> run(() -> KeyMapping.click(mc.options.keySwapOffhand.getKey())));
            during("dropped", w, "", () -> { srv(p -> { p.drop(p.getMainHandItem(), false); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); }); sleep(150); srv(p -> p.setItemInHand(InteractionHand.MAIN_HAND, item(w, 1))); });
            during("broken", w, "", () -> srv(p -> { var s = p.getMainHandItem(); if (s.isDamageableItem()) { s.setDamageValue(s.getMaxDamage() - 1); s.hurtAndBreak(5, p, EquipmentSlot.MAINHAND); } }));
            during("inventory opened", w, "", () -> { run(() -> KeyMapping.click(mc.options.keyInventory.getKey())); sleep(250); close(); });
            during("from a horse", w, "", () -> srv(p -> { if (p.getVehicle() != null) return; var h = EntityType.HORSE.create(p.serverLevel()); h.moveTo(p.position()); h.setTamed(true); h.setNoAi(true); p.serverLevel().addFreshEntity(h); p.startRiding(h, true); }));
            during("from a boat", w, "", () -> srv(p -> { if (p.getVehicle() != null) return; var b = EntityType.BOAT.create(p.serverLevel()); b.moveTo(p.position()); p.serverLevel().addFreshEntity(b); p.startRiding(b, true); }));
            during("crouching and jumping", w, "", () -> { run(() -> mc.options.keyShift.setDown(true)); sleep(100); run(() -> mc.options.keyJump.setDown(true)); sleep(150); run(() -> { mc.options.keyShift.setDown(false); mc.options.keyJump.setDown(false); }); });
            if (net.neoforged.fml.ModList.get().isLoaded("combat_roll")) during("a roll", w, "", () -> {
                run(() -> { for (var k : mc.options.keyMappings) if (k.getName().contains("roll") && k.getCategory().toLowerCase().contains("roll")) { k.setDown(true); KeyMapping.click(k.getKey()); } });
                sleep(150); run(() -> { for (var k : mc.options.keyMappings) if (k.getName().contains("roll")) k.setDown(false); });
            });
        }
        // the player dies in the middle of a blow, and changes the world
        log("swings between death"); fresh(); hands(has("combine:gravewarden") ? "combine:gravewarden" : "minecraft:iron_sword", ""); sleep(1500); attack(); sleep(120);
        srv(p -> { p.server.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY).set(true, p.server); p.setInvulnerable(false); p.kill(); });
        sleep(800); run(() -> mc.player.respawn()); boolean back = until(() -> client(() -> mc.player != null && mc.player.isAlive()), 8000);
        run(() -> mc.setScreen(null)); sleep(500); attack(); sleep(700);
        check("death in the middle of a blow", back);
        log("swings between worlds"); srv(p -> p.setInvulnerable(true)); fresh(); hands("minecraft:iron_sword", ""); sleep(1000); attack(); sleep(100);
        srv(p -> { var n = p.server.getLevel(net.minecraft.world.level.Level.NETHER); n.setBlock(new BlockPos(0, 99, 0), Blocks.STONE.defaultBlockState(), 3); p.teleportTo(n, .5, 100, .5, 0, 0); });
        sleep(3000); attack(); sleep(800);
        check("another world in the middle of a blow", client(() -> mc.level.dimension() == net.minecraft.world.level.Level.NETHER));
        srv(p -> p.teleportTo(p.server.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0)); sleep(2000);
    }
}
