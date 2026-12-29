package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Better Combat with everything: aimed shots hurt animals, combined weapons do their thing once a swing, other mods' weapons hit,
 *  grass is no wall, tools still mine. The pictures melee_* have to be looked at. */
final class Melee {
    private static final Map<Integer, Double> HURT = new ConcurrentHashMap<>();
    private static final List<String> MELEE = List.of("gravewarden", "marrowmaw", "cinderjaw", "rimefang", "bloodrite", "spellrender", "galepiercer", "worldroot", "riftreaper", "undertow",
        "pyre_sovereign", "tempest_crown", "leviathans_due", "soulwinter", "nightfall", "worldbreaker", "confluence");
    private static final List<String> OTHERS = List.of("minecraft:diamond_axe", "minecraft:iron_sword", "alloygear:brass_sword", "advancednetherite:netherite_iron_sword", "create_wt:iron_katana", "create_wt:iron_glaive",
        "create_wt:iron_hammer", "thaumaturge:thaumium_sword", "occultism:butcher_knife", "cataclysm:khopesh", "cataclysm:the_incinerator", "cataclysm:soul_render", "legendary_monsters:chorus_blade",
        "irons_spellbooks:claymore", "undead_revamp2:toothmace", "betterend:aeternium_sword", "farmersdelight:iron_knife", "oreganized:silver_sword");
    private static final List<String> NOT = List.of("combine:horizon", "combine:last_light", "minecraft:bow", "create:wrench", "create:potato_cannon", "create:extendo_grip", "minecraft:fishing_rod", "ec_ad:chorus_scythe", "minecraft:shears");
    private static BlockPos o;

    static void main() throws Exception {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post e) -> HURT.merge(e.getEntity().getId(), (double) e.getNewDamage(), Double::sum));
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.server.setDifficulty(Difficulty.NORMAL, true); p.setGameMode(GameType.SURVIVAL); p.setInvulnerable(true);
            p.serverLevel().setDayTime(6000); p.getInventory().clearContent();
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, 0, -9), o.offset(9, 6, 30))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-9, -1, -9), o.offset(9, -1, 30))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        });
        run(() -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.player.getInventory().selected = 0; });
        sleep(800);
        if (System.getProperty("nexustest.part", "").equals("mining")) { mining(); return; }
        attributes(); aimed(); combined(); others(); grass(); mining(); pictures();
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        clear();
    }

    // ---- helpers ----
    private static void clear() { srv(p -> { for (var e : p.serverLevel().getEntities(p, p.getBoundingBox().inflate(48))) e.discard(); }); HURT.clear(); }
    /** The player stands in the middle and looks along +z, a little down. */
    private static void stand(String held, float down) {
        srv(p -> {
            p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, down);
            p.getInventory().selected = 0;
            p.setItemInHand(InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            p.setItemInHand(InteractionHand.MAIN_HAND, item(held, 1));
            p.getCooldowns().removeCooldown(p.getMainHandItem().getItem());
        });
        until(() -> !mc.player.getMainHandItem().isEmpty() && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(held), 3000);
        sleep(1500); // the attack strength after a change of weapons
    }
    private static <T extends Mob> int put(EntityType<T> type, double x, double z) {
        return server(p -> {
            T m = type.create(p.serverLevel());
            m.moveTo(o.getX() + .5 + x, o.getY(), o.getZ() + .5 + z, 180, 0);
            m.setNoAi(true); m.setPersistenceRequired();
            var hp = m.getAttribute(Attributes.MAX_HEALTH); hp.setBaseValue(1000); m.setHealth(1000);
            m.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            p.serverLevel().addFreshEntity(m);
            return m.getId();
        });
    }
    private static double hurt(int id) { return HURT.getOrDefault(id, 0.0); }
    private static void click(KeyMapping k) { run(() -> KeyMapping.click(k.getKey())); }
    private static volatile boolean ours;
    private static java.lang.reflect.Field grabbed;
    /** The game only goes on mining while it has the mouse. A window in the background gives it back at once, so it is taken again before each tick. */
    private static void mouse(boolean on) {
        run(() -> {
            try {
                if (grabbed == null) {
                    grabbed = net.minecraft.client.MouseHandler.class.getDeclaredField("mouseGrabbed"); grabbed.setAccessible(true);
                    NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Pre e) -> { if (ours) try { grabbed.setBoolean(mc.mouseHandler, true); } catch (IllegalAccessException x) { throw new RuntimeException(x); } });
                }
                ours = on;
                if (!on) grabbed.setBoolean(mc.mouseHandler, false);
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }
    private static void hold(KeyMapping k, long ms, Runnable halfway) {
        mouse(true); run(() -> { KeyMapping.set(k.getKey(), true); KeyMapping.click(k.getKey()); });
        sleep(200); run(halfway); sleep(ms - 200); run(halfway);
        run(() -> KeyMapping.set(k.getKey(), false)); mouse(false);
    }
    private static void hold(KeyMapping k, long ms) { mouse(true); run(() -> { KeyMapping.set(k.getKey(), true); KeyMapping.click(k.getKey()); }); sleep(ms); run(() -> KeyMapping.set(k.getKey(), false)); mouse(false); }
    private static int count(String field) {
        return server(p -> { try { var f = Class.forName("dev.convergence.combine.Hits").getDeclaredField(field); f.setAccessible(true); return f.getInt(null); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
    }

    // ---- tests ----
    private static void attributes() {
        for (String s : MELEE) check(s + " has its own way to swing", server(p -> { var a = WeaponRegistry.getAttributes(item("combine:" + s, 1)); return a != null && a.attacks().length >= 2 && a.attacks()[0].animation().startsWith("combine:"); }));
        for (String s : MELEE) check(s + "'s movements are loaded", client(() -> { for (var a : WeaponRegistry.getAttributes(item("combine:" + s, 1)).attacks())
            if (dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry.getAnimation(net.minecraft.resources.ResourceLocation.parse(a.animation())) == null) return false; return true; }));
        for (String s : NOT) check(s + " is not swung by Better Combat", server(p -> WeaponRegistry.getAttributes(item(s, 1)) == null));
    }

    private static void aimed() {
        for (String s : List.of("horizon", "fusillade", "doomspeaker")) {
            clear();
            int cow = put(EntityType.COW, 0, 8), beside = put(EntityType.COW, 3.5, 8), villager = put(EntityType.VILLAGER, -3.5, 8);
            stand("combine:" + s, 6);
            hold(mc.options.keyUse, 2500);
            sleep(600);
            check(s + " hurts the cow it is aimed at: " + hurt(cow), hurt(cow) > 0);
            check(s + " spares the cow and the villager beside: " + hurt(beside) + ", " + hurt(villager), hurt(beside) == 0 && hurt(villager) == 0);
        }
        clear();
        int real = server(p -> { var c = EntityType.COW.create(p.serverLevel()); c.moveTo(o.getX() + .5, o.getY(), o.getZ() + 8.5, 0, 0); c.setNoAi(true); p.serverLevel().addFreshEntity(c); return c.getId(); });
        stand("combine:horizon", 6);
        hold(mc.options.keyUse, 4000);
        check("the horizon kills an ordinary cow", server(p -> !(p.serverLevel().getEntity(real) instanceof LivingEntity l) || !l.isAlive()));
        for (String s : List.of("last_light", "echostring")) {
            clear();
            int cow = put(EntityType.COW, 0, 8);
            stand("combine:" + s, 6);
            srv(p -> p.getInventory().setItem(9, item("minecraft:arrow", 64)));
            hold(mc.options.keyUse, 1600);
            sleep(1200);
            check(s + " hurts the cow it is aimed at: " + hurt(cow), hurt(cow) > 0);
        }
        clear();
        int dog = put(EntityType.WOLF, 0, 6);
        srv(p -> ((TamableAnimal) p.serverLevel().getEntity(dog)).tame(p));
        stand("combine:horizon", 9);
        hold(mc.options.keyUse, 1500);
        sleep(500);
        check("an own dog is safe even in the line of fire: " + hurt(dog), hurt(dog) == 0);
    }

    private static void combined() {
        for (String s : MELEE) {
            clear();
            stand("combine:" + s, 0);
            int before = count("swings");
            click(mc.options.keyAttack);
            sleep(1900);
            check(s + " swings once in the air: " + (count("swings") - before), count("swings") - before == 1);
            int zombie = put(EntityType.ZOMBIE, -.5, 2), second = put(EntityType.ZOMBIE, .6, 2);
            sleep(500);
            int b = count("swings"), l = count("landed");
            click(mc.options.keyAttack);
            sleep(1700);
            check(s + " swings once on a hit: " + (count("swings") - b) + ", effects " + (count("landed") - l), count("swings") - b == 1 && count("landed") - l == 1);
            check(s + " does damage: " + hurt(zombie) + ", " + hurt(second), hurt(zombie) + hurt(second) > 0);
        }
    }

    private static void others() {
        for (String s : OTHERS) {
            clear();
            int zombie = put(EntityType.ZOMBIE, 0, 1.8);
            stand(s, 5);
            check(s + " has a way to swing", server(p -> WeaponRegistry.getAttributes(p.getMainHandItem()) != null));
            click(mc.options.keyAttack);
            sleep(1300);
            check(s + " does damage: " + hurt(zombie), hurt(zombie) > 0);
        }
    }

    private static void grass() {
        clear();
        BlockPos g = o.offset(0, 0, 1);
        var floor = server(p -> p.serverLevel().getBlockState(g.below()));
        srv(p -> { p.serverLevel().setBlock(g.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 3); DoublePlantBlock.placeAt(p.serverLevel(), Blocks.TALL_GRASS.defaultBlockState(), g, 2); });
        int zombie = put(EntityType.ZOMBIE, 0, 2.2);
        for (String s : List.of("minecraft:iron_sword", "minecraft:diamond_axe", "combine:cinderjaw")) {
            HURT.clear();
            stand(s, 10);
            click(mc.options.keyAttack);
            sleep(1400);
            check(s + " hits through tall grass: " + hurt(zombie), hurt(zombie) > 0);
            check("the grass still stands", server(p -> p.serverLevel().getBlockState(g).is(Blocks.TALL_GRASS)));
        }
        shot("melee_grass");
        srv(p -> { p.serverLevel().setBlock(g, Blocks.AIR.defaultBlockState(), 3); p.serverLevel().setBlock(g.below(), floor, 3); });
    }

    private static void mining() {
        clear();
        BlockPos b = o.offset(0, 1, 2);
        for (var e : Map.of("minecraft:diamond_pickaxe", Blocks.STONE, "minecraft:diamond_axe", Blocks.OAK_LOG, "minecraft:diamond_shovel", Blocks.DIRT, "alloygear:brass_pickaxe", Blocks.STONE).entrySet()) {
            srv(p -> p.serverLevel().setBlock(b, e.getValue().defaultBlockState(), 3));
            stand(e.getKey(), 5);
            hold(mc.options.keyAttack, 2500, () -> log("  held: aims at " + (mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult h ? h.getBlockPos().equals(b) + " " + mc.level.getBlockState(h.getBlockPos()) : mc.hitResult) + ", key " + mc.options.keyAttack.isDown()
                + ", mouse " + mc.mouseHandler.isMouseGrabbed() + ", screen " + mc.screen + ", mining " + mc.gameMode.isDestroying() + ", stage " + mc.gameMode.getDestroyStage() + ", hand " + mc.player.getMainHandItem()));
            check(e.getKey() + " still mines", server(p -> p.serverLevel().getBlockState(b).isAir()));
            srv(p -> p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 3));
        }
    }

    private static void pictures() {
        clear();
        run(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        for (String s : List.of("gravewarden", "tempest_crown", "nightfall", "worldbreaker", "confluence")) {
            stand("combine:" + s, 0);
            int row = client(() -> WeaponRegistry.getAttributes(mc.player.getMainHandItem()).attacks().length);
            for (int i = 0; i < Math.min(3, row); i++) {
                click(mc.options.keyAttack);
                sleep(client(() -> (long) (mc.player.getCurrentItemAttackStrengthDelay() * 50 * .5)));
                String n = s + "_" + i;
                run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "melee_" + n + ".png", mc.getMainRenderTarget(), c -> {}));
                sleep(client(() -> (long) (mc.player.getCurrentItemAttackStrengthDelay() * 50 * .65)));
            }
        }
        for (String s : List.of("worldroot", "marrowmaw", "bloodrite")) { // abilities
            stand("combine:" + s, 0);
            click(mc.options.keyUse);
            sleep(300);
            run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "melee_ability_" + s + ".png", mc.getMainRenderTarget(), c -> {}));
            sleep(2500);
        }
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        put(EntityType.ZOMBIE, 0, 9);
        stand("combine:horizon", 4);
        run(() -> { KeyMapping.set(mc.options.keyUse.getKey(), true); KeyMapping.click(mc.options.keyUse.getKey()); });
        sleep(620);
        run(() -> net.minecraft.client.Screenshot.grab(mc.gameDirectory, "melee_gun.png", mc.getMainRenderTarget(), c -> {}));
        run(() -> KeyMapping.set(mc.options.keyUse.getKey(), false));
    }
}
