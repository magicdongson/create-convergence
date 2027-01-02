package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.leclowndu93150.thaumaturge.api.golems.parts.GolemMaterial;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Golem Press makes golems of every material out of what the pack has: Create's brass and iron sheets, and only the right metal. */
final class B8Golems {
    static BlockPos at;

    static ItemStack of(String id, int n) { return new ItemStack(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElseThrow(), n); }
    static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }
    static GolemMaterial mat(String m) { return TTGolemParts.materials().get(ResourceLocation.parse("thaumaturge:" + m)); }
    static GolemProperties golem(String m) { return GolemProperties.createDefault().withMaterial(mat(m)); }
    static BlockEntityGolemBuilder press(ServerPlayer p) { return (BlockEntityGolemBuilder) p.serverLevel().getBlockEntity(at); }
    static int left(ServerPlayer p) { int n = 0; for (ItemStack s : p.getInventory().items) n += s.getCount(); return n; }

    /** A fresh press, and the golem's own list in the bag, with one item changed for another. */
    static void ready(ServerPlayer p, GolemProperties g, String from, String to) {
        var l = p.serverLevel();
        l.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        l.setBlock(at, BuiltInRegistries.BLOCK.get(ResourceLocation.parse("thaumaturge:golem_builder")).defaultBlockState(), 3);
        p.getInventory().clearContent(); int i = 0;
        for (ItemStack s : g.components()) p.getInventory().setItem(i++, id(s).equals(from) ? of(to, s.getCount()) : s.copy());
    }
    /** Essentia until the golem lies in the press. */
    static boolean finish() {
        return until(() -> server(p -> { var b = press(p); b.insert(Reservoir.aspect(p.serverLevel(), "machina"), 1, Direction.DOWN, false); return !b.outputHandler().getStackInSlot(0).isEmpty(); }), 60000);
    }

    static void main() throws Exception {
        create(); close();
        srv(p -> {
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "thaumaturge research " + p.getScoreboardName() + " everything");
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); at = p.blockPosition().offset(0, 0, 2);
        });
        srv(p -> {
            var dead = new TreeSet<String>(); int n = 0;
            for (var m : TTGolemParts.materials()) for (var h : TTGolemParts.heads()) for (var a : TTGolemParts.arms()) for (var g : TTGolemParts.legs()) for (var d : TTGolemParts.addons()) {
                n++; for (ItemStack s : new GolemProperties(m, h, a, g, d, 0).components()) if (id(s).matches("thaumaturge:plate_(brass|iron)")) dead.add(id(s));
            }
            check("no golem of " + n + " asks for a plate without a recipe: " + dead, n > 500 && dead.isEmpty());
        });
        for (String m : List.of("wood", "clay", "iron", "brass", "thaumium", "void")) {
            String base = server(p -> id(golem(m).components().get(0)));
            boolean began = server(p -> { ready(p, golem(m), m.equals("brass") ? "thaumaturge:plate_brass" : "thaumaturge:plate_iron", m.equals("brass") ? "create:brass_sheet" : "create:iron_sheet"); return press(p).beginAssembly(golem(m), p); });
            check(m + ": the press starts, out of " + base, began);
            check(m + ": it took all the parts, left " + server(B8Golems::left), server(B8Golems::left) == 0);
            check(m + ": the golem comes out", began && finish());
        }
        record Wrong(String m, String real, String fake) {}
        for (var w : List.of(new Wrong("brass", "create:brass_sheet", "create:golden_sheet"), new Wrong("brass", "create:brass_sheet", "create:cardboard"), new Wrong("iron", "create:iron_sheet", "create:copper_sheet"),
                new Wrong("thaumium", "thaumaturge:plate_thaumium", "create:iron_sheet"), new Wrong("void", "thaumaturge:plate_void", "create:cardboard"))) srv(p -> {
            ready(p, golem(w.m), w.real, w.fake); int had = left(p); boolean swapped = p.getInventory().contains(of(w.fake, 1));
            check(w.m + " not out of " + w.fake + " (in the bag: " + swapped + ")", swapped && !press(p).beginAssembly(golem(w.m), p) && left(p) == had);
        });
        // as a player: open the press, brass chosen, press the button
        srv(p -> ready(p, golem("brass"), "", ""));
        int brass = server(p -> TTGolemParts.materials().stream().toList().indexOf(mat("brass")));
        Class<?> sc = Class.forName("com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen");
        var index = sc.getDeclaredField("matIndex"); index.setAccessible(true); index.setInt(null, brass);
        srv(p -> p.gameMode.useItemOn(p, p.serverLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.NORTH, at, false)));
        check("the press opens", until(() -> sc.isInstance(mc.screen), 5000)); sleep(800);
        var f = sc.getDeclaredField("components"); f.setAccessible(true);
        @SuppressWarnings("unchecked") var list = (List<ItemStack>) f.get(mc.screen);
        check("the window lists Create's Brass Sheet: " + list, list.stream().anyMatch(s -> id(s).equals("create:brass_sheet")));
        shot("golem_press");
        var b = sc.getDeclaredField("craftButton"); b.setAccessible(true); var w = (net.minecraft.client.gui.components.AbstractWidget) b.get(mc.screen);
        check("the button can be pressed", w.active);
        click(w.getX() + w.getWidth() / 2., w.getY() + w.getHeight() / 2., 0);
        check("the button starts the brass golem", until(() -> server(p -> press(p).pendingGolem() != null && press(p).pendingGolem().material() == mat("brass")), 5000));
        check("it took the parts", server(B8Golems::left) == 0);
        check("the brass golem comes out", finish()); sleep(500); shot("golem_done");
    }
}
