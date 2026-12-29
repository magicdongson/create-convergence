package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.*;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.*;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Every station of Kaleidoscope Cookery worked by a machine: Create's deployers and pipes must go on doing what they do. */
final class Kitchen {
    static final String KC = "kaleidoscope_cookery:";
    static BlockPos at;

    static BlockState state(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState(); }
    static BlockState with(BlockState s, String name, boolean v) { return s.setValue((BooleanProperty) s.getBlock().getStateDefinition().getProperty(name), v); }

    /** One pair of hands at one block: a deployer's, or a player's. */
    record Hands(ServerPlayer who, ServerLevel l, BlockPos b) {
        ItemStack use(ItemStack s, boolean sneak, double x, double z) {
            who.setShiftKeyDown(sneak);
            who.setItemInHand(InteractionHand.MAIN_HAND, s);
            who.gameMode.useItemOn(who, l, s, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atLowerCornerOf(b).add(x, .5, z), Direction.UP, b, false));
            who.setShiftKeyDown(false);
            return who.getMainHandItem();
        }
        ItemStack use(String id, int n) { return use(id.isEmpty() ? ItemStack.EMPTY : item(id, n), false, .4, .4); }
        ItemStack sneak(String id) { return use(id.isEmpty() ? ItemStack.EMPTY : item(id, 1), true, .4, .4); }
        @SuppressWarnings("unchecked") <T extends BlockEntity> void ticks(int n) {
            for (int i = 0; i < n; i++) {
                BlockState s = l.getBlockState(b);
                T be = (T) l.getBlockEntity(b);
                if (be == null) return;
                var t = (BlockEntityTicker<T>) ((EntityBlock) s.getBlock()).getTicker(l, s, be.getType());
                if (t != null) t.tick(l, b, s, be);
                ((net.minecraft.world.level.storage.ServerLevelData) l.getLevelData()).setGameTime(l.getGameTime() + 1); // the stations look at the clock
            }
        }
        /** How many of it lie around or are in the hands' own inventory; both are emptied. */
        int got(String id) {
            int n = 0;
            var it = item(id, 1).getItem();
            for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(3))) { if (e.getItem().is(it)) n += e.getItem().getCount(); e.discard(); }
            for (int i = 0; i < who.getInventory().getContainerSize(); i++) if (who.getInventory().getItem(i).is(it)) n += who.getInventory().getItem(i).getCount();
            who.getInventory().clearContent();
            return n;
        }
        void clear() { got("minecraft:stone"); }
    }

    static void station(String name, String block, boolean fire, Function<Hands, String> f) {
        String r;
        try {
            r = server(p -> {
                ServerLevel l = p.serverLevel();
                for (BlockPos x : BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 4, 3))) l.setBlock(x, Blocks.AIR.defaultBlockState(), 2);
                l.setBlock(at, fire ? with(state(KC + "stove"), "lit", true) : Blocks.SMOOTH_STONE.defaultBlockState(), 3);
                l.setBlock(at.above(), state(KC + block), 3);
                var h = new Hands(FakePlayerFactory.getMinecraft(l), l, at.above());
                h.who.setPos(Vec3.atCenterOf(at.above(3)));
                h.clear();
                return f.apply(h);
            });
        } catch (Throwable t) { t.printStackTrace(); r = "stopped: " + t; }
        check("machine, " + name + (r.isEmpty() ? "" : ": " + r), r.isEmpty());
    }
    static String is(String what, Object got, Object want) { return got.equals(want) ? "" : what + " is " + got + ", not " + want + "; "; }

    static void machines() {
        station("wok", "pot", true, h -> {
            h.use(KC + "oil", 1);
            h.use(KC + "raw_meatball", 1);
            var pot = (PotBlockEntity) h.l.getBlockEntity(h.b);
            String r = is("meatballs in the wok", (int) pot.getInputs().stream().filter(s -> s.is(item(KC + "raw_meatball", 1).getItem())).count(), 1);
            for (int i = 0; i < 400 && pot.getStatus() < IPot.FINISHED; i++) { h.use(KC + "kitchen_shovel", 1); h.ticks(5); }
            r += is("status", pot.getStatus(), IPot.FINISHED);
            h.clear(); h.sneak(KC + "kitchen_shovel");
            return r + is("cooked meatballs", h.got(KC + "cooked_meatball"), 1);
        });
        station("wok takes back", "pot", true, h -> { h.use(KC + "oil", 1); h.use(KC + "raw_meatball", 1); h.clear(); h.use("", 0); return is("meatballs", h.got(KC + "raw_meatball"), 1); });
        station("stockpot", "stockpot", true, h -> {
            h.use("minecraft:water_bucket", 1);
            for (int i = 0; i < 2; i++) h.use(KC + "raw_meatball", 1);
            for (int i = 0; i < 3; i++) h.use(KC + "lettuce", 1);
            var pot = (StockpotBlockEntity) h.l.getBlockEntity(h.b);
            String r = is("things in the pot", (int) pot.getInputs().stream().filter(s -> !s.isEmpty()).count(), 5);
            h.use(KC + "stockpot_lid", 1);
            r += is("lid", pot.hasLid(), true);
            for (int i = 0; i < 4000 && pot.getStatus() != IStockpot.FINISHED; i++) h.ticks(1);
            r += is("status", pot.getStatus(), IStockpot.FINISHED);
            h.clear(); h.use("", 0);
            r += is("lid", pot.hasLid(), false) + is("lids back", h.got(KC + "stockpot_lid"), 1);
            h.use("minecraft:bowl", 1);
            return r + is("soups", h.got(KC + "beef_meatball_soup"), 1);
        });
        station("stockpot takes back", "stockpot", true, h -> {
            h.use("minecraft:water_bucket", 1); h.use(KC + "raw_meatball", 1); h.clear(); h.use("", 0);
            String r = is("meatballs", h.got(KC + "raw_meatball"), 1);
            h.use("minecraft:bucket", 1);
            return r + is("water", h.got("minecraft:water_bucket"), 1);
        });
        station("chopping board", "chopping_board", false, h -> {
            h.use("minecraft:cooked_cod", 1);
            for (int i = 0; i < 12 && !((ChoppingBoardBlockEntity) h.l.getBlockEntity(h.b)).getCurrentCutStack().isEmpty(); i++) h.use(KC + "iron_kitchen_knife", 1);
            return is("bones", h.got("minecraft:bone"), 3);
        });
        station("chopping board takes back", "chopping_board", false, h -> { h.use("minecraft:cooked_cod", 1); h.clear(); h.sneak(""); return is("cod", h.got("minecraft:cooked_cod"), 1); });
        station("steamer", "steamer", true, h -> {
            h.use(KC + "raw_bamboo_tube_rice", 1);
            h.sneak("");
            var s = (SteamerBlockEntity) h.l.getBlockEntity(h.b);
            for (int i = 0; i < 6000 && s.getItems().stream().noneMatch(x -> x.is(item(KC + "bamboo_tube_rice", 1).getItem())); i++) h.ticks(1);
            h.sneak(""); h.clear(); h.use("", 0);
            return is("bamboo rice", h.got(KC + "bamboo_tube_rice"), 1);
        });
        station("teapot", "teapot", true, h -> {
            h.use("minecraft:water_bucket", 1);
            h.use(KC + "barley_tea_bag", 1);
            var t = (TeapotBlockEntity) h.l.getBlockEntity(h.b);
            for (int i = 0; i < 4000 && t.getStatus() != ITeapot.FINISHED; i++) h.ticks(1);
            String r = is("status", t.getStatus(), ITeapot.FINISHED);
            h.clear(); h.use("", 0);
            return r + is("teapots", h.got(KC + "teapot"), 1);
        });
        station("millstone", "millstone", false, h -> {
            var m = (MillstoneBlockEntity) h.l.getBlockEntity(h.b);
            if (m == null) return "no block entity in the middle";
            var up = h.l.getCapability(Capabilities.ItemHandler.BLOCK, h.b, Direction.UP);
            if (up == null) return "no way in from above";
            String r = is("left over", up.insertItem(0, item("minecraft:wheat", 1), false).getCount(), 0);
            return r + is("in the mill", m.getInput().getCount(), 1);
        });
        station("shawarma spit", "shawarma_spit", false, h -> {
            h.use("minecraft:beef", 1);
            var s = (ShawarmaSpitBlockEntity) h.l.getBlockEntity(h.b);
            String r = is("raw", s.cookingItem.getCount(), 1);
            h.l.setBlock(h.b.below(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            for (int i = 0; i < 4000 && !s.cookingItem.isEmpty(); i++) h.ticks(1);
            h.l.setBlock(h.b.below(), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            h.clear(); h.use("", 0);
            return r + is("cooked beef", h.got("minecraft:cooked_beef"), 1);
        });
        station("kitchenware racks", "kitchenware_racks", false, h -> { h.use(KC + "kitchen_shovel", 1); h.clear(); h.use("", 0); return is("shovels", h.got(KC + "kitchen_shovel"), 1); });
        station("kitchen shelf", "kitchen_shelf", false, h -> {
            var in = h.l.getCapability(Capabilities.ItemHandler.BLOCK, h.b, Direction.UP);
            return in == null ? "no way in" : is("left over", in.insertItem(0, new ItemStack(Items.APPLE), false).getCount(), 0);
        });
        station("oil pot", "oil_pot", false, h -> { h.use(KC + "oil", 3); h.clear(); h.use("", 0); return is("oil", h.got(KC + "oil"), 3); });
        station("bamboo tray", "bamboo_tray", false, h -> { h.use("minecraft:apple", 1); h.clear(); h.use("", 0); return is("apples", h.got("minecraft:apple"), 1); });
        station("grease crock", "enamel_basin", false, h -> {
            h.use("", 0); h.use(KC + "oil", 2);
            return h.l.getBlockState(h.b).toString().matches(".*oil_count=2.*") ? "" : "state " + h.l.getBlockState(h.b);
        });
    }

    /** A real deployer with a knife over a board. */
    static void deployer() {
        srv(p -> {
            ServerLevel l = p.serverLevel();
            for (BlockPos x : BlockPos.betweenClosed(at.offset(-3, 0, -3), at.offset(3, 5, 3))) l.setBlock(x, Blocks.AIR.defaultBlockState(), 2);
            l.setBlock(at, state(KC + "chopping_board"), 3);
            ((ChoppingBoardBlockEntity) l.getBlockEntity(at)).onPutItem(l, p, item("minecraft:cooked_cod", 1));
            ModularTools.deployer(l, at.above(2), item(KC + "iron_kitchen_knife", 1));
        });
        check("a running deployer cuts on the chopping board", until(() -> server(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(4)).stream().anyMatch(e -> e.getItem().is(Items.BONE))), 20000));
        shot("kitchen_deployer");
    }

    static void start() {
        create();
        close();
        at = server(p -> { p.setInvulnerable(true); p.getInventory().clearContent(); return p.blockPosition().offset(0, 1, 6); });
    }

    static void main() {
        start();
        machines();
        deployer();
    }
}
