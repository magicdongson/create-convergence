package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Uses Create's wrench on every block of Create and its addons, plain and with sneak, and writes what happened to wrench.tsv. */
final class WrenchAll {
    static final List<String> MODS = List.of("create", "create_dragons_plus", "alloyed", "ars_creo", "brassterminal", "aeronautics", "offroad", "simulated", "sable", "create_enchantment_industry", "cgs",
            "create_integrated_farming", "aeronauticswinds", "create_connected", "create_thaumaturgy", "create_wizardry", "create_wt", "create_ultimate_factory", "createaddition", "createarscompat", "createcopycatcasing",
            "deployer", "firebox", "kaleidoscope_contraption", "sliceanddice", "trading_floor", "combine", "bits_n_bobs", "protection_pixel", "bioscanner");
    private static final TagKey<Block> PICKUP = TagKey.create(Registries.BLOCK, ResourceLocation.parse("create:wrench_pickup"));

    private static final TagKey<Block> TURN = TagKey.create(Registries.BLOCK, ResourceLocation.parse("wrenchmore:turn")), MORE = TagKey.create(Registries.BLOCK, ResourceLocation.parse("wrenchmore:pick_up"));

    private static String use(ServerPlayer p, BlockPos at, BlockState s, boolean sneak, Direction side) {
        var l = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, 0, -2), at.offset(2, 3, 2))) l.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
        l.setBlock(at, s, 2 | 16);
        if (l.getBlockState(at) != s) return "unstable";
        p.getInventory().clearContent();
        ItemStack w = item("create:wrench", 1);
        p.setItemInHand(InteractionHand.MAIN_HAND, w);
        p.setShiftKeyDown(sneak);
        String r;
        try { r = p.gameMode.useItemOn(p, l, w, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter().relative(side, 0.5), side, at, false)).toString(); }
        catch (Throwable x) { r = "threw " + x; }
        BlockState now = l.getBlockState(at);
        int got = 0;
        for (ItemStack i : p.getInventory().items) if (!i.is(w.getItem())) got += i.getCount();
        p.setShiftKeyDown(false);
        return (now.isAir() ? "removed" : now == s ? "same" : now.is(s.getBlock()) ? "turned" : "other") + "," + r + "," + got;
    }

    static void main() throws Exception {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.teleportTo(p.getX(), p.getY(), p.getZ()); });
        List<Block> all = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) if (MODS.contains(BuiltInRegistries.BLOCK.getKey(b).getNamespace())) all.add(b);
        int[] ignored = new int[2], turn = new int[1], more = new int[1];
        List<String> wrong = new ArrayList<>();
        try (var out = new PrintWriter("wrench.tsv", "UTF-8")) {
            out.println("block\tclass\tiwrenchable\tpickup_tag\titem\tentity\thardness\tproperties\tplain\tsneak");
            for (Block b : all) { String line = server(real -> {
                // a stand-in: screens that open on it reach no client
                ServerPlayer p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(real.serverLevel());
                p.setPos(real.position());
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                BlockState s = b.defaultBlockState();
                BlockPos at = p.blockPosition().offset(2, 1, 0);
                String plain = use(p, at, s, false, Direction.UP), sneak = use(p, at, s, true, Direction.UP);
                if (!plain.startsWith("turned")) { String side = use(p, at, s, false, Direction.NORTH); if (side.startsWith("turned")) plain = side; }
                String id = BuiltInRegistries.BLOCK.getKey(b).toString();
                if (s.is(TURN)) { turn[0]++; if (!plain.startsWith("turned,SUCCESS")) wrong.add(id + " click " + plain); }
                if (s.is(MORE)) { more[0]++; if (!sneak.startsWith("removed,SUCCESS") || sneak.endsWith(",0")) wrong.add(id + " sneak " + sneak); }
                else if (!(b instanceof IWrenchable) && !s.is(PICKUP) && sneak.startsWith("removed,SUCCESS")) wrong.add(id + " should stay, sneak " + sneak);
                p.serverLevel().setBlock(at, Blocks.AIR.defaultBlockState(), 2 | 16);
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
                if (!(b instanceof IWrenchable) && !s.is(PICKUP)) ignored[0]++;
                if (sneak.startsWith("same")) ignored[1]++;
                Class<?> c = b.getClass();
                return String.join("\t", BuiltInRegistries.BLOCK.getKey(b).toString(), c.getName(), "" + (b instanceof IWrenchable), "" + s.is(PICKUP), "" + (b.asItem() != net.minecraft.world.item.Items.AIR), "" + s.hasBlockEntity(),
                        "" + b.defaultDestroyTime(), s.getProperties().stream().map(x -> x.getName()).sorted().toList().toString(), plain, sneak);
            }); out.println(line); }
        }
        log("blocks " + all.size() + ", unknown to the wrench " + ignored[0] + ", sneak leaves them " + ignored[1]);
        check("all were tried", all.size() > 500);
        if (!net.neoforged.fml.ModList.get().isLoaded("wrenchmore")) return;
        check("the added blocks turn (" + turn[0] + ") and come along with sneak (" + more[0] + "), nothing else does: " + wrong, wrong.isEmpty() && turn[0] > 30 && more[0] > 70);
        byHand();
    }

    /** The same as a player at the keyboard, seen from the client: the terminal turns instead of opening, and comes along with sneak. */
    private static void byHand() {
        BlockPos at = server(p -> p.blockPosition().offset(0, 0, -2));
        srv(p -> {
            p.getInventory().clearContent();
            p.getInventory().selected = 0;
            p.getInventory().setItem(0, item("create:wrench", 1));
            p.serverLevel().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("brassterminal:storage_terminal")).defaultBlockState());
        });
        run(() -> { mc.player.getInventory().selected = 0; mc.player.setYRot(180); mc.player.setXRot(35); });
        sleep(800);
        BlockState before = client(() -> mc.level.getBlockState(at));
        shot("wrench_before");
        press(at);
        BlockState after = client(() -> mc.level.getBlockState(at));
        shot("wrench_after");
        check("a click turns the terminal, seen by the player too: " + before + " to " + after, after != before && after.is(before.getBlock()) && server(p -> p.serverLevel().getBlockState(at)) == after);
        check("and does not open it", client(() -> mc.screen == null));
        run(() -> mc.options.keyShift.setDown(true));
        sleep(400);
        press(at);
        run(() -> mc.options.keyShift.setDown(false));
        check("sneak takes it along", client(() -> mc.level.getBlockState(at).isAir()) && server(p -> p.getInventory().countItem(item("brassterminal:storage_terminal", 1).getItem())) == 1);
        srv(p -> { p.getInventory().clearContent(); p.serverLevel().setBlockAndUpdate(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("brassterminal:storage_terminal")).defaultBlockState()); });
        sleep(500);
        press(at);
        check("without a wrench it still opens", client(() -> mc.screen != null));
        close();
    }

    private static void press(BlockPos at) {
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter().add(0, 0, 0.5), Direction.SOUTH, at, false)));
        sleep(700);
    }
}
