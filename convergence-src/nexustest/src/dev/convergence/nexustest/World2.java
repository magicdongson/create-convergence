package dev.convergence.nexustest;

import static dev.convergence.nexustest.Hidden.*;
import static dev.convergence.nexustest.NexusTest.*;

import com.enzonic.aeronauticswinds.season.LeafStore;
import dev.convergence.nexus.Belt;
import dev.convergence.nexus.client.BeltClient;
import dev.convergence.worldrules.SummonedSteed;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.entity.BhBreedHorse;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

/** Eight wishes: hammer ground, summoned horse, knives, panes, bare branches, straw, tool key, quiet chests. Pictures: panes_wheel, steed_*. */
final class World2 {
    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> {
            p.setInvulnerable(true); p.setGameMode(GameType.SURVIVAL); p.serverLevel().setDayTime(6000); p.getInventory().clearContent();
            o = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-24, 0, -8), o.offset(24, 12, 40))) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2);
            for (BlockPos b : BlockPos.betweenClosed(o.offset(-24, -1, -8), o.offset(24, -1, 40))) p.serverLevel().setBlock(b, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        });
        home(0, 10);
        part("panes", World2::panes); part("knives", World2::knives); part("straw", World2::straw); part("hammer", World2::hammer);
        part("tree", World2::tree); part("belt", World2::belt); part("quiet", World2::quiet); part("horse", World2::horse);
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    }

    interface Part { void run() throws Exception; }
    /** One broken part must not hide the others. */
    static void part(String name, Part r) {
        try { r.run(); } catch (Throwable t) { t.printStackTrace(); check(name + " ran to its end: " + t, false); }
        gone(); home(0, 10);
    }
    static void home(float yaw, float pitch) {
        srv(p -> { p.stopRiding(); p.closeContainer(); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, yaw, pitch); });
        sleep(400);
    }
    static void air(BlockPos a, BlockPos b) { srv(p -> { for (BlockPos x : BlockPos.betweenClosed(a, b)) p.serverLevel().setBlock(x, Blocks.AIR.defaultBlockState(), 2); }); }
    static void joined(BlockPos at, BlockState s) { srv(p -> p.serverLevel().setBlock(at, Block.updateFromNeighbourShapes(s, p.serverLevel(), at), 3)); }
    static int dropped(String id) { return server(p -> { int n = 0; for (var e : p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(30))) if (e.getItem().is(item(id, 1).getItem())) n += e.getItem().getCount(); return n; }); }

    static void panes() {
        BlockPos a = o.offset(0, 0, 4);
        put(a.west(), Blocks.STONE.defaultBlockState());
        for (String id : new String[] {"water_wheel", "large_water_wheel", "windmill_bearing", "shaft", "cogwheel", "large_cogwheel"}) {
            put(a, Blocks.AIR.defaultBlockState());
            srv(p -> p.serverLevel().setBlock(a.east(), block("create:" + id).defaultBlockState(), 2));
            for (String pane : new String[] {"minecraft:glass_pane", "minecraft:iron_bars", "minecraft:oak_fence"}) {
                joined(a, block(pane).defaultBlockState());
                check(pane + " leaves create:" + id + " alone and holds on to stone: " + st(a), !side(st(a), Direction.EAST) && side(st(a), Direction.WEST));
            }
            joined(a, Blocks.COBBLESTONE_WALL.defaultBlockState());
            check("  a wall too", st(a).getValue(BlockStateProperties.EAST_WALL).getSerializedName().equals("none") && !st(a).getValue(BlockStateProperties.WEST_WALL).getSerializedName().equals("none"));
        }
        air(a.offset(-1, 0, 0), a.offset(2, 1, 0));
        // the picture: a wheel in a frame of panes
        BlockPos w = o.offset(0, 1, 5);
        put(w, block("create:water_wheel").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH));
        for (int x = -3; x <= 3; x++) for (int y = 0; y <= 2; y++) if (x != 0 || y != 1) { BlockPos b = o.offset(x, y, 5); joined(b, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState()); }
        sleep(1200);
        check("the panes beside the wheel stay off it", !side(st(w.east()), Direction.WEST) && !side(st(w.west()), Direction.EAST) && side(st(w.east()), Direction.EAST));
        shot("panes_wheel");
        air(o.offset(-4, 0, 5), o.offset(4, 3, 5));
    }

    static void knives() {
        if (net.neoforged.fml.ModList.get().isLoaded("kitchenhands")) { log("knives: the board opens close up, see KitchenKnives"); return; }
        BlockPos a = o.offset(0, 0, 2);
        List<String> ids = new ArrayList<>(List.of("kaleidoscope_cookery:iron_kitchen_knife"));
        for (var id : BuiltInRegistries.ITEM.keySet()) if ((id.getNamespace().equals("betterend") || id.getNamespace().equals("betternether") || id.getNamespace().equals("farmersdelight")) && id.getPath().endsWith("_knife")) ids.add(id.toString());
        check("there are knives to try: " + ids, ids.size() > 6);
        for (String id : ids) {
            put(a, Blocks.AIR.defaultBlockState());
            put(a, block("kaleidoscope_cookery:chopping_board").defaultBlockState());
            hold("minecraft:chicken", 1, null);
            use(a, Direction.UP, .5, .2, .5);
            hold(id, 1, null);
            use(a, Direction.UP, .5, .2, .5);
            int cuts = server(p -> p.serverLevel().getBlockEntity(a) instanceof com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.ChoppingBoardBlockEntity b ? b.getCurrentCutCount() : -1);
            check(id + " cuts on the chopping board: " + cuts, cuts == 1);
        }
        put(a, Blocks.AIR.defaultBlockState());
    }

    static void straw() {
        BlockPos a = o.offset(0, 0, 2);
        put(a.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        for (String[] t : new String[][] {{"kaleidoscope_cookery:sickle", "minecraft:short_grass"}, {"minecraft:stick", "minecraft:short_grass"}}) {
            gone(); hold(t[0], 1, null);
            srv(p -> { for (int i = 0; i < 200; i++) { p.serverLevel().setBlock(a, block(t[1]).defaultBlockState(), 2); p.gameMode.destroyBlock(a); if (p.getMainHandItem().isDamageableItem()) p.getMainHandItem().setDamageValue(0); } });
            sleep(300);
            int n = dropped("farmersdelight:straw") + server(p -> p.getInventory().countItem(item("farmersdelight:straw", 1).getItem()));
            check(t[0] + " gives straw from about every fifth grass, a stick none: " + n + " of 200", t[0].endsWith("stick") ? n == 0 : n > 18 && n < 70);
        }
        put(a.below(), Blocks.SMOOTH_STONE.defaultBlockState());
    }

    static void hammer() {
        for (String id : new String[] {"terrain_slabs:calcite_slab", "natures_spirit:pink_sandstone", "minecraft:iron_ore", "minecraft:oak_planks"}) {
            if (!BuiltInRegistries.BLOCK.containsKey(net.minecraft.resources.ResourceLocation.parse(id))) { check(id + " exists", false); continue; }
            BlockPos a = o.offset(0, 0, 5);
            srv(p -> { for (BlockPos b : BlockPos.betweenClosed(a.offset(-1, 0, 0), a.offset(1, 2, 0))) p.serverLevel().setBlock(b, block(id).defaultBlockState(), 2); });
            home(0, 18);
            srv(p -> SpellRegistry.SPECTRAL_HAMMER_SPELL.get().onCast(p.serverLevel(), 1, p, CastSource.COMMAND, MagicData.getPlayerMagicData(p)));
            sleep(2500);
            int left = server(p -> { int n = 0; for (BlockPos b : BlockPos.betweenClosed(a.offset(-1, 0, 0), a.offset(1, 2, 0))) if (!p.serverLevel().getBlockState(b).isAir()) n++; return n; });
            boolean ground = !id.startsWith("minecraft:");
            check("the hammer " + (ground ? "takes " : "leaves ") + id + ": " + left + " of 9 left", ground ? left < 9 : left == 9);
            air(a.offset(-1, 0, 0), a.offset(1, 2, 0));
        }
    }

    /** Two winter trees; one is chopped. */
    static void tree() {
        BlockPos a = o.offset(0, 0, 3), b = a.offset(9, 0, 0);
        BlockState bare = block("aeronauticswinds:bare_branches").defaultBlockState(), leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 1);
        srv(p -> {
            var l = p.serverLevel();
            for (BlockPos t : new BlockPos[] {a, b}) {
                l.setBlock(t.below(), Blocks.DIRT.defaultBlockState(), 2);
                for (int y = 0; y < 5; y++) l.setBlock(t.above(y), Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
                for (BlockPos x : BlockPos.betweenClosed(t.offset(-2, 3, -2), t.offset(2, 5, 2))) if (l.getBlockState(x).isAir()) { l.setBlock(x, bare, 2); LeafStore.of(l).taken(x.immutable(), leaf); }
            }
        });
        hold("minecraft:diamond_axe", 1, null);
        shot("tree_winter");
        int chops = 0;
        while (chops < 40 && !st(a.above(2)).isAir()) { srv(p -> p.gameMode.destroyBlock(a)); chops++; sleep(60); }
        sleep(700);
        check("the tree fell after " + chops + " chops", st(a.above(2)).isAir());
        int[] left = server(p -> { int n = 0, kept = 0, other = 0; for (BlockPos x : BlockPos.betweenClosed(a.offset(-2, 3, -2), a.offset(2, 5, 2))) {
            if (p.serverLevel().getBlockState(x).is(bare.getBlock())) n++;
            var c = LeafStore.of(p.serverLevel()).chunk(ChunkPos.asLong(x)); if (c != null && c.containsKey(x.asLong())) kept++;
            BlockState beside = p.serverLevel().getBlockState(x.offset(9, 0, 0)); if (beside.is(bare.getBlock()) || beside.is(Blocks.OAK_LEAVES)) other++; /* in spring they turn green again */ } return new int[] {n, kept, other}; });
        check("no bare branches stay in the air: " + left[0], left[0] == 0);
        check("no leaf waits for spring there: " + left[1], left[1] == 0);
        log("instead of branches on the other tree: " + server(p -> { var m = new java.util.TreeMap<String, Integer>(); for (BlockPos x : BlockPos.betweenClosed(b.offset(-2, 3, -2), b.offset(2, 5, 2))) m.merge(p.serverLevel().getBlockState(x).getBlock().toString(), 1, Integer::sum); return m; }));
        check("the other tree keeps its branches: " + left[2], left[2] >= 70);
        log("drops: saplings " + dropped("minecraft:oak_sapling") + ", sticks " + dropped("minecraft:stick") + ", apples " + dropped("minecraft:apple"));
        check("they drop what leaves drop", dropped("minecraft:oak_sapling") + dropped("minecraft:stick") + dropped("minecraft:apple") > 0);
        srv(p -> { for (BlockPos x : BlockPos.betweenClosed(a.offset(-3, 0, -3), b.offset(3, 7, 3))) { LeafStore.of(p.serverLevel()).forget(ChunkPos.asLong(x), x.asLong()); p.serverLevel().setBlock(x, Blocks.AIR.defaultBlockState(), 2); } });
    }

    static void tools(String... ids) { srv(p -> { for (int k = 0; k < 6; k++) top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).get().getStacksHandler(Belt.Kind.values()[k].slot).get().getStacks().setStackInSlot(0, ids[k] == null ? ItemStack.EMPTY : item(ids[k], 1)); }); sleep(400); }
    static void tap() { run(() -> { KeyMapping.click(BeltClient.KEY.getKey()); KeyMapping.set(BeltClient.KEY.getKey(), true); }); run(() -> KeyMapping.set(BeltClient.KEY.getKey(), false)); sleep(400); }
    static boolean active() { return client(() -> Belt.active(mc.player)); }
    static String hand() { return client(() -> mc.player.getMainHandItem().getItem().toString()); }

    static void belt() {
        BlockPos a = o.offset(0, 1, 2);
        tools("minecraft:iron_pickaxe", "minecraft:iron_shovel", "minecraft:iron_sword", "minecraft:iron_axe", "minecraft:iron_hoe", "farmersdelight:iron_knife");
        String[][] fits = {{"stone", "iron_pickaxe"}, {"dirt", "iron_shovel"}, {"oak_log", "iron_axe"}, {"oak_leaves", "iron_hoe"}, {"cobweb", "iron_sword"}, {"iron_ore", "iron_pickaxe"}, {"sand", "iron_shovel"}};
        home(0, 0);
        for (String[] f : fits) {
            put(a.below(), Blocks.SMOOTH_STONE.defaultBlockState());   // sand falls
            put(a, block("minecraft:" + f[0]).defaultBlockState());
            sleep(250);
            tap();
            check(f[0] + " calls for " + f[1] + ": " + hand() + ", server " + server(p -> p.getMainHandItem().getItem().toString()), hand().equals("minecraft:" + f[1]) && server(p -> p.getMainHandItem().getItem().toString()).equals("minecraft:" + f[1]));
        }
        tap();
        check("the same key again goes back to the hotbar", !active());
        put(a, Blocks.GLASS.defaultBlockState()); sleep(250);
        srv(p -> Belt.get(p, 1).enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1));
        srv(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).get().getStacksHandler(Belt.Kind.SHOVEL.slot).get().getStacks().setStackInSlot(0, Belt.get(p, 1).copy()));
        sleep(500); tap();
        check("glass calls for the tool with Silk Touch: " + hand(), hand().equals("minecraft:iron_shovel"));
        put(a, Blocks.AIR.defaultBlockState()); sleep(300);
        home(0, -60); // the sky
        if (active()) tap();
        check("looking at air the key lets go", !active());
        tap();
        check("and takes the tool slot as it was: " + hand(), active() && hand().equals("minecraft:iron_shovel"));
        tap();
        check("and lets go again", !active());
        tools(null, null, null, null, null, null);
    }

    static final AtomicInteger heard = new AtomicInteger();
    static void quiet() throws Exception {
        BlockPos chest = o.offset(0, 0, 3), barrel = o.offset(2, 0, 3), box = o.offset(-2, 0, 3);
        put(chest, Blocks.CHEST.defaultBlockState()); put(barrel, Blocks.BARREL.defaultBlockState()); put(box, Blocks.SHULKER_BOX.defaultBlockState());
        java.util.function.Consumer<PlayLevelSoundEvent.AtPosition> ear = e -> { if (!e.getLevel().isClientSide && e.getSound() != null && e.getSound().getRegisteredName().matches(".*(chest|barrel|shulker_box)\\.(open|close)")) heard.incrementAndGet(); };
        NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.AtPosition.class, ear);
        var scan = com.sorted.client.SortedClient.class.getDeclaredField("nearbyScanning");
        scan.setAccessible(true);
        try {
            for (BlockPos at : new BlockPos[] {chest, barrel, box}) {
                String name = server(p -> p.serverLevel().getBlockState(at).getBlock().getDescriptionId());
                int stats = stats(); heard.set(0);
                // as Sorted does it while it looks around
                run(() -> { try { scan.setBoolean(null, true); com.sorted.client.SortedClient.openHidden(at); scan.setBoolean(null, false); } catch (Exception e) { throw new RuntimeException(e); } });
                sleep(700);
                check(name + ": Sorted's look opens the menu", server(p -> p.containerMenu != p.inventoryMenu));
                check("  no sound, lid or statistics", heard.get() == 0 && !lid(at) && stats() == stats);
                sleep(600); // the counter looks again every five ticks
                check("  and it stays shut", heard.get() == 0 && !lid(at));
                srv(ServerPlayer::closeContainer); sleep(400);
                check("  closing is quiet too", heard.get() == 0 && !lid(at));
                close();
                use(at, Direction.NORTH, .5, .5, 0);
                sleep(300);
                check("  a player's own click opens it as ever: " + heard.get(), heard.get() == 1 && lid(at) && stats() == stats + 1);
                close(); sleep(400);
                check("  and closes it: " + heard.get(), heard.get() == 2 && !lid(at));
            }
        } finally { NeoForge.EVENT_BUS.unregister(ear); }
        srv(p -> { for (BlockPos at : new BlockPos[] {chest, barrel, box}) p.serverLevel().setBlock(at, Blocks.AIR.defaultBlockState(), 3); });
    }
    static int stats() { return server(p -> { int n = 0; for (var s : new net.minecraft.resources.ResourceLocation[] {Stats.OPEN_CHEST, Stats.OPEN_BARREL, Stats.OPEN_SHULKER_BOX}) n += p.getStats().getValue(Stats.CUSTOM.get(s)); return n; }); }
    static boolean lid(BlockPos at) {
        return server(p -> { var l = p.serverLevel(); BlockState s = l.getBlockState(at);
            return s.is(Blocks.BARREL) ? s.getValue(BlockStateProperties.OPEN) : l.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity b ? !b.isClosed() : ChestBlockEntity.getOpenCount(l, at) > 0; });
    }

    // ---- the horse ----

    static void cast(int level) { srv(p -> SpellRegistry.SUMMON_HORSE_SPELL.get().attemptInitiateCast(ItemStack.EMPTY, level, p.serverLevel(), p, CastSource.COMMAND, false, "command")); sleep(2200); }
    static List<SummonedSteed> steeds(ServerPlayer p) { return p.serverLevel().getEntitiesOfClass(SummonedSteed.class, p.getBoundingBox().inflate(60)); }

    static void horse() {
        srv(p -> p.serverLevel().getServer().getPlayerList().getPlayers()); // the player is on the server's list
        int herd = server(p -> HorseTracker.getAll().size());
        cast(1);
        check("the spell calls one horse of Better Horses", server(p -> steeds(p).size() == 1 && steeds(p).get(0) instanceof BhBreedHorse));
        if (server(p -> steeds(p).isEmpty())) return;
        check("saddled, tame, the caster's", server(p -> { var s = steeds(p).get(0); return s.isSaddled() && s.isTamed() && s.getSummoner() == p && p.getUUID().equals(s.getOwnerUUID()); }));
        check("in no herd list", server(p -> HorseTracker.getAll().size()) == herd && server(p -> HorseTracker.getAll().stream().noneMatch(h -> h instanceof SummonedSteed)));
        double slow = server(p -> steeds(p).get(0).getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
        log("saved and loaded: " + server(p -> { CompoundTag t = new CompoundTag(); boolean saved = steeds(p).get(0).save(t); var e = EntityType.create(t, p.serverLevel()).orElse(null);
            return saved + ", " + e + (e instanceof SummonedSteed s ? ", owned " + icy.betterhorses.net.IHorseData.of(s).bh_isOwned() + ", owner " + s.getOwnerUUID() + " of " + p.getUUID() + ", saddled " + s.isSaddled() : "") + ", " + t; }));
        check("saved and loaded it is still nobody's", server(p -> { CompoundTag t = new CompoundTag(); steeds(p).get(0).save(t); var e = EntityType.create(t, p.serverLevel()).orElse(null); return e instanceof SummonedSteed s && !icy.betterhorses.net.IHorseData.of(s).bh_isOwned() && p.getUUID().equals(s.getOwnerUUID()) && s.isSaddled(); }));
        srv(p -> { var s = steeds(p).get(0); s.setNoAi(true); s.moveTo(o.getX() + .5, o.getY(), o.getZ() + 4.5, 70, 0); s.yBodyRot = s.yHeadRot = 70; });
        sleep(800); shot("steed_side");
        srv(p -> steeds(p).get(0).setNoAi(false));

        int id = client(() -> { for (var e : mc.level.entitiesForRendering()) if (e instanceof SummonedSteed) return e.getId(); return -1; });
        srv(p -> { var s = steeds(p).get(0); p.teleportTo(p.serverLevel(), s.getX(), s.getY(), s.getZ() - 2, 0, 10); });
        for (String held : new String[] {"minecraft:lead", "minecraft:shears", "minecraft:golden_carrot"}) {
            hold(held, 1, null);
            run(() -> { mc.player.stopRiding(); mc.gameMode.interact(mc.player, mc.level.getEntity(id), InteractionHand.MAIN_HAND); });
            sleep(400);
            check(held + " is neither used up nor does it do anything", server(p -> p.getMainHandItem().getCount() == 1 && !steeds(p).get(0).isLeashed() && !steeds(p).get(0).isInLove()));
            srv(ServerPlayer::stopRiding); sleep(300);
        }
        hold(null, 0, null);
        run(() -> mc.gameMode.interact(mc.player, mc.level.getEntity(id), InteractionHand.MAIN_HAND));
        sleep(600);
        check("a click mounts it", server(p -> p.getVehicle() instanceof SummonedSteed) && client(() -> mc.player.getVehicle() instanceof SummonedSteed));
        run(() -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); mc.player.setYRot(0); });
        Vec3 from = server(p -> p.position());
        run(() -> KeyMapping.set(mc.options.keyUp.getKey(), true));
        sleep(1500); shot("steed_ridden"); sleep(700);
        run(() -> KeyMapping.set(mc.options.keyUp.getKey(), false));
        double way = server(p -> p.position().distanceTo(from));
        check("the caster steers it: " + way + " blocks", way > 3);
        run(() -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        srv(ServerPlayer::stopRiding); sleep(500);

        cast(1);
        check("casting again sends it away", server(p -> steeds(p).isEmpty()));
        check("and leaves nothing", server(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(40)).isEmpty()));

        srv(p -> { MagicData.getPlayerMagicData(p).getPlayerCooldowns().clearCooldowns(); });
        home(0, 10);
        cast(5);
        double fast = server(p -> steeds(p).isEmpty() ? 0 : steeds(p).get(0).getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
        check("a higher level is faster: " + slow + " and " + fast, fast > slow * 1.3);
        srv(p -> { for (var s : steeds(p)) s.kill(); });
        sleep(1800);
        check("killed it leaves nothing", server(p -> steeds(p).isEmpty() && p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(40)).isEmpty() && p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, p.getBoundingBox().inflate(40)).isEmpty()));
        check("and no entry in the herd list", server(p -> HorseTracker.getAll().size()) == herd);
    }
}
