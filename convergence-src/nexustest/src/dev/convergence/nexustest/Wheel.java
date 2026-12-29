package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;

/** One turn of the scroll wheel moves one item, however large the step is that the mouse reports. Needs mousetweaks and backpacked. */
final class Wheel {
    /** What the window reports to the game, so every mod that listens gets it as in play. */
    private static void turn(double dy) {
        run(() -> {
            try {
                var m = MouseHandler.class.getDeclaredMethod("onScroll", long.class, double.class, double.class);
                m.setAccessible(true);
                m.invoke(mc.mouseHandler, mc.getWindow().getWindow(), 0.0, dy);
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
        });
    }

    private static int inChest() { return server(p -> p.containerMenu.slots.stream().filter(s -> !(s.container instanceof Inventory) && s.getItem().is(Items.COBBLESTONE)).mapToInt(s -> s.getItem().getCount()).sum()); }

    private static void point(int slot) {
        double[] at = client(() -> { var sc = (AbstractContainerScreen<?>) mc.screen; Slot s = sc.getMenu().slots.get(slot); return new double[]{sc.getGuiLeft() + s.x + 8, sc.getGuiTop() + s.y + 8}; });
        hover(at[0], at[1]);
    }

    /** Turns the wheel over a slot both ways and returns how many items left or entered the storage. */
    private static int moved(double... steps) {
        int before = inChest();
        for (double d : steps) turn(d);
        settle();
        return Math.abs(inChest() - before);
    }

    private static void steps(String where) {
        for (int sign : new int[]{-1, 1}) {
            String way = where + (sign < 0 ? ", down" : ", up");
            for (double size : new double[]{1, 2, 3, 1.5}) {
                turn(-sign * 0.001); // the other way: forget the rest of an earlier step
                turn(sign * 0.001);
                int n = moved(sign * size);
                check(way + ": one step of " + size + " moves " + n, n == 1);
            }
            turn(-sign * 0.001); turn(sign * 0.001);
            int n = moved(sign * 0.25, sign * 0.25, sign * 0.25, sign * 0.25);
            check(way + ": a smooth wheel's four quarters move " + n, n == 1);
            n = moved(sign, sign, sign);
            check(way + ": three steps move " + n, n == 3);
        }
    }

    static void main() {
        if (mc.player == null) create();
        close();
        var pos = server(p -> p.blockPosition().offset(1, 0, 0));
        srv(p -> {
            p.setInvulnerable(true);
            p.getInventory().clearContent();
            p.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 32));
            p.serverLevel().setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
            ((ChestBlockEntity) p.serverLevel().getBlockEntity(pos)).setItem(0, new ItemStack(Items.COBBLESTONE, 32));
        });
        sleep(600);
        run(() -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false)));
        until(() -> client(() -> mc.screen instanceof AbstractContainerScreen<?>), 4000);
        settle();
        log("screen " + client(() -> mc.screen.getClass().getName()) + ", menu " + client(() -> mc.player.containerMenu.getClass().getName()));
        int slot = client(() -> mc.player.containerMenu.slots.stream().filter(s -> !(s.container instanceof Inventory) && s.getItem().is(Items.COBBLESTONE)).findFirst().map(s -> s.index).orElse(-1));
        check("the chest is open", slot >= 0);
        if (slot < 0) return;
        point(slot);
        steps("chest");
        shot("wheel_chest");
        close();
        srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(0, new ItemStack(Items.COBBLESTONE, 32)); p.getInventory().setItem(9, new ItemStack(pack())); });
        sleep(400);
        open(); tab("equipment"); pane(0);
        quick(find(pack())); settle();
        check("backpack page", tab("backpack/0"));
        int s = start("backpack/0");
        srv(p -> smenu(p).slots.get(s).set(new ItemStack(Items.COBBLESTONE, 32)));
        sleep(400);
        point(s);
        steps("backpack");
        shot("wheel_backpack");
        check("in sync: " + desync(), desync().isEmpty());
        close();
    }
}
