package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.mojang.serialization.Dynamic;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Storage Links and Brass Storage Pipes: what they join, how they look, the wrench, water, old worlds, contraptions and the time a big network takes. Needs brassterminal and create. */
final class StoragePipes {
    static final String L = "brassterminal:storage_link", P = "brassterminal:storage_pipe", TERM = "brassterminal:storage_terminal", VAULT = "create:item_vault";
    static BlockPos o;
    private static Method scan;

    static BlockState state(String s) { try { return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState(); } catch (Exception e) { throw new RuntimeException(s, e); } }
    static void put(int x, int y, int z, String s) { srv(p -> set(p, x, y, z, s)); }
    static void set(ServerPlayer p, int x, int y, int z, String s) {
        // as a hand would place it: the block asks its neighbours first
        ServerLevel l = p.serverLevel(); BlockPos at = o.offset(x, y, z);
        l.setBlock(at, Block.updateFromNeighbourShapes(state(s), l, at), 3);
    }
    static String side(int x, int y, int z, Direction d) { return server(p -> side(p.serverLevel().getBlockState(o.offset(x, y, z)), d)); }
    static String side(BlockState s, Direction d) { for (var q : s.getProperties()) if (q.getName().equals(d.getSerializedName())) return s.getValue(q).toString().toLowerCase(); return "?"; }
    static String sides(int x, int y, int z) { StringBuilder b = new StringBuilder(); for (Direction d : Direction.values()) b.append(side(x, y, z, d).charAt(0)); return b.toString(); }
    /** Where the storages lie that a terminal at this place reaches. */
    static List<BlockPos> reach(ServerLevel l, BlockPos at) {
        try {
            var c = Class.forName("dev.convergence.terminal.StorageNetwork");
            if (scan == null) { scan = c.getDeclaredMethod("scan", ServerLevel.class, BlockPos.class); scan.setAccessible(true); }
            var f = c.getDeclaredField("places"); f.setAccessible(true);
            @SuppressWarnings("unchecked") var r = (List<BlockPos>) f.get(scan.invoke(null, l, at));
            return r;
        } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
    }
    static int reach(int x, int y, int z) { return server(p -> reach(p.serverLevel(), o.offset(x, y, z)).size()); }
    static void clear() {
        srv(p -> { for (BlockPos b : BlockPos.betweenClosed(o.offset(-16, 0, -10), o.offset(24, 12, 24))) if (!p.serverLevel().getBlockState(b).isAir()) p.serverLevel().setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16);
            p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(o).inflate(40), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard); });
    }
    static String wrench(int x, int y, int z, Direction face, Vec3 on, boolean sneak) {
        return server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, item("create:wrench", 1)); p.setShiftKeyDown(sneak);
            BlockPos at = o.offset(x, y, z);
            var r = p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atLowerCornerOf(at).add(on), face, at, false));
            p.setShiftKeyDown(false);
            return r.toString();
        });
    }
    static void use(String id, int x, int y, int z, Direction face) {
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item(id, 16)); BlockPos at = o.offset(x, y, z);
            p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).relative(face, .5), face, at, false)); });
    }
    static void look(double x, double y, double z, double ax, double ay, double az, String name) {
        double dx = ax - x, dy = ay - y, dz = az - z;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        srv(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y - 1.62, o.getZ() + z, yaw, pitch); });
        run(() -> { mc.options.hideGui = true; mc.getToasts().clear(); });
        sleep(2500); shot(name);
    }

    static void main() throws Exception {
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.setGameMode(GameType.CREATIVE); p.getInventory().clearContent(); p.serverLevel().setDayTime(6000); o = p.blockPosition().above(2); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(o.getX() + 3, o.getY() + 3, o.getZ() - 6); });
        joins(); wrenches(); water(); others(); turned(); pictures(); emi(); bearing(); speed(); old();
    }

    static void joins() {
        clear();
        // vault, link, four pipes, terminal in a row to the east
        put(0, 0, 0, VAULT); put(1, 0, 0, L); for (int i = 2; i < 6; i++) put(i, 0, 0, P); put(6, 0, 0, TERM + "[facing=north]");
        sleep(400);
        check("a terminal finds the vault through link and pipes", reach(6, 0, 0) == 1);
        check("the link runs through to the vault and ends in its frame at the pipe: " + sides(1, 0, 0), side(1, 0, 0, Direction.WEST).equals("through") && side(1, 0, 0, Direction.EAST).equals("port"));
        check("a pipe in the row is open to both sides only: " + sides(3, 0, 0), sides(3, 0, 0).equals("nnnnoo"));
        check("and the last one to the terminal: " + sides(5, 0, 0), sides(5, 0, 0).equals("nnnnoo"));
        put(4, 0, 0, "minecraft:air");
        check("without one pipe the vault is gone", reach(6, 0, 0) == 0);
        check("and the ends close: " + sides(3, 0, 0) + " " + sides(5, 0, 0), sides(3, 0, 0).equals("nnnnon") && sides(5, 0, 0).equals("nnnnno"));
        use(P, 3, 0, 0, Direction.EAST);
        check("a pipe placed by hand joins both: " + sides(4, 0, 0), sides(4, 0, 0).equals("nnnnoo") && reach(6, 0, 0) == 1);
        until(() -> side(mc.level.getBlockState(o.offset(4, 0, 0)), Direction.EAST).equals("open"), 3000);
        String seen = client(() -> { var s = mc.level.getBlockState(o.offset(4, 0, 0)); return side(s, Direction.WEST) + side(s, Direction.EAST); });
        check("the player sees it so: " + seen, seen.equals("openopen"));
        // what stands beside a pipe
        for (var t : new Object[][] {{"minecraft:chest", true}, {"minecraft:barrel", true}, {"minecraft:shulker_box", true}, {"minecraft:furnace", false}, {"minecraft:hopper", false}, {"minecraft:stone", false}, {"minecraft:oak_sign", false}, {"create:depot", false}}) {
            put(3, 1, 0, (String) t[0]); sleep(250);
            boolean open = side(3, 0, 0, Direction.UP).equals("open");
            int n = reach(6, 0, 0);
            check(t[0] + " on a pipe: open " + open + ", storages " + n, open == (boolean) t[1] && n == ((boolean) t[1] ? 2 : 1));
        }
        put(3, 1, 0, "minecraft:air");
        put(6, 0, -1, P);
        check("no pipe grows out of the screen: " + sides(6, 0, -1), side(6, 0, -1, Direction.SOUTH).equals("none"));
        put(6, 0, -2, "minecraft:barrel");
        check("and the network does not leave there: " + reach(6, 0, 0), reach(6, 0, 0) == 1);
        put(6, 0, -1, L);
        check("a link does, as always: " + reach(6, 0, 0), reach(6, 0, 0) == 2);
        // items really move
        srv(p -> p.level().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, o, null).insertItem(0, item("minecraft:diamond", 5), false));
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(o.offset(6, 0, 0)), Direction.UP, o.offset(6, 0, 0), false)); });
        boolean opened = until(() -> mc.screen != null, 5000);
        sleep(1200);
        shot("pipes_terminal");
        check("the terminal opens over pipes", opened);
        close();
    }

    static void wrenches() {
        clear();
        // two lines side by side
        for (int z = 0; z < 2; z++) { put(0, 0, z, "minecraft:barrel"); for (int x = 1; x < 5; x++) put(x, 0, z, P); put(5, 0, z, TERM + "[facing=east]"); }
        check("side by side they are one network: " + reach(5, 0, 0), reach(5, 0, 0) == 2);
        for (int x = 1; x < 5; x++) wrench(x, 0, 0, Direction.UP, new Vec3(.5, .69, .9), false); // on the arm to the south
        sleep(200);
        check("the wrench shuts the arm it points at: " + sides(2, 0, 0) + " " + sides(2, 0, 1), sides(2, 0, 0).equals("nnncoo") && sides(2, 0, 1).equals("nnnnoo"));
        put(5, 0, 1, "minecraft:air");
        check("and two networks are left: " + reach(5, 0, 0), reach(5, 0, 0) == 1);
        look(3, 2.6, -2.2, 3, .2, 1, "pipes_shut");
        wrench(2, 0, 1, Direction.NORTH, new Vec3(.5, .5, 5 / 16.), false);
        check("opened again from the other pipe: " + sides(2, 0, 0) + " " + sides(2, 0, 1), sides(2, 0, 0).equals("nnnooo") && sides(2, 0, 1).equals("nnonoo") && reach(5, 0, 0) == 2);
        wrench(3, 0, 0, Direction.SOUTH, new Vec3(.5, .5, 12 / 16.), false);
        check("and from the shut side itself: " + sides(3, 0, 0), sides(3, 0, 0).equals("nnnooo"));
        srv(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); });
        wrench(4, 0, 1, Direction.UP, new Vec3(.5, .69, .5), true);
        check("sneaking picks the pipe up", server(p -> p.level().getBlockState(o.offset(4, 0, 1)).isAir() && p.getInventory().countItem(item(P, 1).getItem()) == 1));
        put(4, 1, 0, L);
        wrench(4, 1, 0, Direction.UP, new Vec3(.5, 1, .5), true);
        if (net.neoforged.fml.ModList.get().isLoaded("wrenchmore")) check("and the link", server(p -> p.level().getBlockState(o.offset(4, 1, 0)).isAir() && p.getInventory().countItem(item(L, 1).getItem()) == 1));
        int[] n = new int[1];
        srv(p -> { p.setGameMode(GameType.CREATIVE); BlockPos at = o.offset(3, 0, 1); p.level().destroyBlock(at, true); });
        sleep(300);
        srv(p -> n[0] = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(o).inflate(12)).stream().filter(e -> e.getItem().is(item(P, 1).getItem())).mapToInt(e -> e.getItem().getCount()).sum());
        check("a broken pipe drops itself: " + n[0], n[0] == 1);
        String recipe = server(p -> { var r = p.server.getRecipeManager().byKey(ResourceLocation.parse(P)); return r.isEmpty() ? "none" : r.get().value().getResultItem(p.registryAccess()).toString(); });
        check("the recipe is there: " + recipe, recipe.equals("4 " + P));
    }

    static void water() {
        clear();
        put(0, 0, 0, "minecraft:water"); use(P, 0, -1, 0, Direction.UP); sleep(200);
        // the block below is the ground or air: place the state itself if the hand had nothing to click on
        if (!server(p -> p.level().getBlockState(o).is(state(P).getBlock()))) srv(p -> { p.level().setBlock(o, Blocks.WATER.defaultBlockState(), 3); p.setItemInHand(InteractionHand.MAIN_HAND, item(P, 1));
            ((net.minecraft.world.item.BlockItem) item(P, 1).getItem()).place(new net.minecraft.world.item.context.BlockPlaceContext(p, InteractionHand.MAIN_HAND, p.getMainHandItem(), new BlockHitResult(Vec3.atCenterOf(o), Direction.UP, o, false))); });
        check("a pipe placed in water keeps it", server(p -> p.level().getBlockState(o).is(state(P).getBlock()) && p.level().getFluidState(o).isSource()));
        srv(p -> p.level().destroyBlock(o, false));
        check("and leaves it behind", server(p -> p.level().getBlockState(o).is(Blocks.WATER)));
        clear();
        srv(p -> { for (int x = 0; x < 5; x++) for (int z = -1; z < 2; z++) p.level().setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3); });
        put(2, 0, 0, P); put(0, 0, 0, "minecraft:water"); sleep(2500);
        check("running water does not wash a pipe away", server(p -> p.level().getBlockState(o.offset(2, 0, 0)).is(state(P).getBlock())));
        srv(p -> { for (int x = 0; x < 5; x++) for (int z = -1; z < 2; z++) p.level().setBlock(o.offset(x, -1, z), Blocks.AIR.defaultBlockState(), 3); });
    }

    static void others() {
        clear();
        // Create's own copycats dress up as a link; the inside of a copycat is no part of the network
        put(0, 0, 0, P); put(1, 0, 0, "create:copycat_panel[facing=up]"); use(L, 1, 0, 0, Direction.UP); sleep(300);
        String as = server(p -> p.level().getBlockEntity(o.offset(1, 0, 0)) instanceof com.simibubi.create.content.decoration.copycat.CopycatBlockEntity c ? c.getMaterial().toString() : "none");
        check("a copycat takes the link's looks: " + as, as.contains("storage_link"));
        check("and stays a copycat for the pipe: " + sides(0, 0, 0), sides(0, 0, 0).equals("nnnnnn"));
        // a piston moves a pipe out of a line
        for (int x = 0; x < 5; x++) put(x, 0, 4, P);
        put(2, 0, 3, "minecraft:piston[facing=south]"); put(1, 0, 3, "minecraft:redstone_block"); sleep(300);
        srv(p -> p.level().setBlock(o.offset(2, 1, 3), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3)); sleep(1200);
        check("a piston moves a pipe, and all three know: " + sides(1, 0, 4) + " " + sides(2, 0, 5) + " " + sides(3, 0, 4),
                sides(1, 0, 4).equals("nnnnon") && sides(2, 0, 5).equals("nnnnnn") && sides(3, 0, 4).equals("nnnnno"));
    }

    static void turned() {
        String t = server(p -> {
            BlockState s = state(P + "[north=open,up=closed,east=open]"), r = s.rotate(p.level(), o, Rotation.CLOCKWISE_90);
            BlockState m = state(L + "[north=port,east=through]").mirror(net.minecraft.world.level.block.Mirror.LEFT_RIGHT);
            return side(r, Direction.EAST) + side(r, Direction.SOUTH) + side(r, Direction.NORTH) + side(r, Direction.UP) + " " + side(m, Direction.SOUTH) + side(m, Direction.EAST) + side(m, Direction.NORTH);
        });
        check("turned and mirrored buildings keep their sides: " + t, t.equals("openopennoneclosed portthroughnone"));
        // as an old world has it: the name alone
        String old = server(p -> { var n = new CompoundTag(); n.putString("Name", L); return BlockState.CODEC.parse(new Dynamic<>(NbtOps.INSTANCE, n)).getOrThrow().toString(); });
        check("a link of an old world loads: " + old, old.contains("storage_link") && old.contains("north=none"));
    }

    static void pictures() {
        clear();
        // a storage room: a wall of links and vaults, pipes to a terminal, chests on the way
        srv(p -> { for (int x = -4; x < 16; x++) for (int z = -3; z < 8; z++) p.level().setBlock(o.offset(x, -1, z), Blocks.SPRUCE_PLANKS.defaultBlockState(), 2); });
        for (int x = 0; x < 3; x++) for (int y = 0; y < 2; y++) put(x, y, 3, L);
        put(3, 0, 3, VAULT); put(3, 1, 3, VAULT); put(-1, 0, 3, "minecraft:barrel"); put(0, 0, 2, L); put(0, 2, 3, "minecraft:chest");
        for (int x = 4; x < 9; x++) put(x, 1, 3, P);
        put(6, 0, 3, P); put(6, 2, 3, P); put(6, 3, 3, L); put(6, 1, 2, P); put(6, 1, 1, "minecraft:chest"); put(9, 1, 3, TERM); put(9, 0, 3, "create:brass_casing"); put(7, 1, 4, P); put(7, 1, 5, "minecraft:barrel");
        put(8, 2, 3, P); put(8, 3, 3, P); put(7, 3, 3, P); put(11, 0, 3, L); put(13, 0, 3, P); put(12, 0, 1, L); put(13, 0, 1, L); put(13, 1, 1, L); put(12, 0, 0, L);
        sleep(800);
        log("wall " + sides(1, 0, 3) + " " + sides(1, 1, 3) + ", corner " + sides(6, 1, 3));
        look(4.5, 3.6, -3.2, 4.5, 1, 3, "pipes_room");
        look(1.5, 1.8, -.2, 1.2, .9, 3, "pipes_wall");
        look(7.2, 2.6, .2, 6.9, 1.5, 3.5, "pipes_junction");
        look(5.2, 3.2, 7.4, 6.4, 1.2, 3.5, "pipes_behind");
        look(12.9, 2.6, -2, 12.8, .5, 1.4, "links_corner");
        look(11.5, 1.6, 1.6, 11.5, .5, 3.5, "link_alone");
        look(8.4, .4, 5.4, 7, 2.6, 3.5, "pipes_from_below");
        srv(p -> p.serverLevel().setDayTime(18000)); look(4.5, 3.6, -3.2, 4.5, 1, 3, "pipes_night"); srv(p -> p.serverLevel().setDayTime(6000));
        srv(p -> { p.setItemInHand(InteractionHand.MAIN_HAND, item(P, 8)); p.setItemInHand(InteractionHand.OFF_HAND, item(L, 8)); });
        run(() -> mc.options.hideGui = false); sleep(600); shot("pipes_in_hand");
        srv(p -> p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY));
    }

    private static void emi() {
        var pipe = dev.emi.emi.api.stack.EmiStack.of(item(P, 1));
        until(() -> !dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByOutput(pipe).isEmpty(), 60000);
        var l = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByOutput(pipe).stream().map(r -> String.valueOf(r.getId())).toList());
        check("EMI shows how a pipe is made: " + l, l.contains(P));
        run(() -> dev.emi.emi.api.EmiApi.displayRecipes(pipe));
        sleep(1500); shot("pipes_emi"); run(() -> mc.setScreen(null));
    }

    /** A bearing carries a link and its pipes away and sets them down again. */
    static void bearing() {
        clear();
        for (int x = -2; x <= 2; x++) put(x, 3, 0, "minecraft:smooth_stone");
        put(-1, 4, 0, L); put(0, 4, 0, P); put(1, 4, 0, P); put(2, 4, 0, "minecraft:barrel"); put(1, 5, 0, P);
        put(0, 2, 0, "create:mechanical_bearing[facing=up]");
        String before = sides(-1, 4, 0) + sides(0, 4, 0) + sides(1, 4, 0) + sides(1, 5, 0);
        srv(p -> p.serverLevel().addFreshEntity(new SuperGlueEntity(p.serverLevel(), new AABB(o.getX() - 2, o.getY() + 3, o.getZ(), o.getX() + 3, o.getY() + 6, o.getZ() + 1))));
        sleep(500);
        put(0, 1, 0, "create:creative_motor[facing=up]");
        boolean up = until(() -> server(p -> be(p).getMovedContraption() != null), 8000);
        check("a bearing takes link and pipes along", up && server(p -> p.level().getBlockState(o.offset(0, 4, 0)).isAir()));
        sleep(1200);
        look(.5, 6.6, -3.6, .5, 4.4, .5, "pipes_contraption");
        srv(p -> { be(p).setAngle(0); p.level().setBlock(o.offset(0, 1, 0), Blocks.AIR.defaultBlockState(), 3); });
        if (!until(() -> server(p -> be(p).getMovedContraption() == null), 6000)) srv(p -> be(p).disassemble());
        sleep(1200);
        String after = sides(-1, 4, 0) + sides(0, 4, 0) + sides(1, 4, 0) + sides(1, 5, 0);
        check("and sets them down as they were: " + before + " " + after, before.equals(after));
    }
    private static MechanicalBearingBlockEntity be(ServerPlayer p) { return (MechanicalBearingBlockEntity) p.serverLevel().getBlockEntity(o.offset(0, 2, 0)); }

    /** What a network of some hundred blocks costs: a look by an open terminal (twice a second), placing one block, a neighbour that reports a change. */
    static void speed() {
        for (String kind : new String[] {P, L}) {
            clear();
            // a snake of 600 blocks on ten floors, a barrel at every tenth
            int[] n = new int[2];
            srv(p -> {
                ServerLevel l = p.serverLevel();
                l.setBlock(o.offset(-1, 0, 0), state(TERM), 3);
                long t = System.nanoTime();
                for (int i = 0; i < 600; i++) {
                    int y = i / 100, r = i % 100 / 10, x = i % 10; if (r % 2 == 1) x = 9 - x; if (y % 2 == 1) { r = 9 - r; x = 9 - x; }
                    BlockPos at = o.offset(x, y * 2, r * 2);
                    l.setBlock(at, Block.updateFromNeighbourShapes(state(kind), l, at), 3); n[0]++;
                    if (i % 10 == 9 && i % 100 != 99) { BlockPos b = o.offset(x, y * 2, r * 2 + (y % 2 == 1 ? -1 : 1)); l.setBlock(b, Block.updateFromNeighbourShapes(state(kind), l, b), 3); n[0]++; }
                    if (i % 100 == 99) { l.setBlock(at.above(), Block.updateFromNeighbourShapes(state(kind), l, at.above()), 3); n[0]++; }
                    if (i % 10 == 4) { l.setBlock(at.above(), Blocks.BARREL.defaultBlockState(), 3); n[1]++; }
                }
                log(kind + ": " + n[0] + " blocks placed in " + (System.nanoTime() - t) / 1000 + " us");
            });
            srv(p -> { for (int i = 0; i < 400; i++) reach(p.serverLevel(), o.offset(-1, 0, 0)); });
            double us = server(p -> { long t = System.nanoTime(); for (int i = 0; i < 200; i++) reach(p.serverLevel(), o.offset(-1, 0, 0)); return (System.nanoTime() - t) / 200 / 1000.; });
            int found = reach(-1, 0, 0);
            check("%s, %d blocks: one look takes %.0f us, finds %d of %d barrels".formatted(kind, n[0], us, found, n[1]), us < 2500 && found > n[1] / 2);
            double one = server(p -> { ServerLevel l = p.serverLevel(); BlockPos at = o.offset(5, 2, 4); BlockState was = l.getBlockState(at); long t = System.nanoTime();
                for (int i = 0; i < 200; i++) { l.setBlock(at, Blocks.AIR.defaultBlockState(), 3); l.setBlock(at, Block.updateFromNeighbourShapes(state(kind), l, at), 3); } return (System.nanoTime() - t) / 400 / 1000.; });
            check("%s: one block placed or taken in the middle takes %.0f us".formatted(kind, one), one < 500);
            double tick = server(p -> p.server.getAverageTickTimeNanos() / 1e6);
            log("average tick with it standing there " + tick + " ms");
        }
        look(-6, 9, -8, 5, 5, 8, "pipes_many");
    }

    /** Links as an old world has them, all sides unset: right after the world was opened again. */
    static void old() {
        clear();
        srv(p -> { ServerLevel l = p.serverLevel(); int f = 2 | 16; l.setBlock(o, state(VAULT), f); for (int x = 1; x < 4; x++) l.setBlock(o.offset(x, 0, 0), state(L), f); l.setBlock(o.offset(4, 0, 0), state(TERM), f); l.setBlock(o.offset(2, 1, 0), Blocks.CHEST.defaultBlockState(), f); });
        check("links without their sides, as before: " + sides(2, 0, 0) + ", storages " + reach(4, 0, 0), sides(2, 0, 0).equals("nnnnnn") && reach(4, 0, 0) == 2);
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()); });
        sleep(1500);
        run(() -> mc.createWorldOpenFlows().openWorld(WORLD, () -> {}));
        inWorld("the world opens again");
        check("after loading they show what they join: " + sides(1, 0, 0) + " " + sides(2, 0, 0) + " " + sides(3, 0, 0), sides(1, 0, 0).equals("nnnntt") && sides(2, 0, 0).equals("npnntt") && sides(3, 0, 0).equals("nnnntt"));
        check("and link what they linked: " + reach(4, 0, 0), reach(4, 0, 0) == 2);
        look(2.5, 2.2, -2.4, 2.5, .4, .5, "links_old_world");
    }
}
