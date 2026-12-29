package dev.convergence.kitchenhands;

import com.github.ysbbbbbb.kaleidoscopecookery.item.RecipeItem;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** A use of a block with the stack on the cursor (or in a slot) instead of the one in the hand: the main hand holds it only for the length of the use. */
public final class Hands {
    public static final int CURSOR = -1;
    private Hands() { }

    /** The use that is going on, on the server's thread; its stacks go back where they belong the moment it ends or its player dies. */
    private static Swap now;

    public static InteractionResult use(Player p, BlockHitResult hit, boolean sneak, int from) {
        if (from == p.getInventory().selected) return click(p, hit, sneak);
        var swap = new Swap(p, from);
        if (!p.level().isClientSide) now = swap;
        try {
            return click(p, hit, sneak);
        } finally {
            swap.back(false);
            if (now == swap) now = null;
        }
    }

    /** The hot wok can kill. Before anybody looks at what the dead player had (drops, graves), all of it lies in the inventory again. */
    static void dies(LivingDeathEvent e) {
        if (now != null && e.getEntity() == now.p) now.back(true);
    }

    private static final class Swap {
        final Player p;
        final int hand, from;
        final ItemStack kept;
        boolean done;

        Swap(Player p, int from) {
            this.p = p;
            this.from = from;
            var inv = p.getInventory();
            hand = inv.selected;
            kept = inv.getItem(hand);
            inv.setItem(hand, from == CURSOR ? p.inventoryMenu.getCarried() : inv.getItem(from));
            if (from == CURSOR) p.inventoryMenu.setCarried(ItemStack.EMPTY);
            else inv.setItem(from, kept);
        }

        void back(boolean dying) {
            if (done) return;
            done = true;
            var inv = p.getInventory();
            ItemStack left = inv.getItem(hand);
            if (from != CURSOR) {
                ItemStack other = inv.getItem(from);
                inv.setItem(from, left);
                inv.setItem(hand, other);
                return;
            }
            inv.setItem(hand, kept);
            if (dying) inv.add(left); // what finds no room stays on the cursor, which drops it
            p.inventoryMenu.setCarried(left);
        }
    }

    /** What the game does when a block is used, without the placing of blocks. */
    private static InteractionResult click(Player p, BlockHitResult hit, boolean sneak) {
        boolean was = p.isShiftKeyDown();
        p.setShiftKeyDown(sneak);
        try {
            var level = p.level();
            BlockPos pos = hit.getBlockPos();
            var state = level.getBlockState(pos);
            ItemStack stack = p.getMainHandItem(), before = stack.copy();
            boolean block = true, item = true;
            if (!level.isClientSide) { // claims and other mods may refuse it, or do their own thing
                var e = CommonHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, pos, hit);
                if (e.isCanceled()) return e.getCancellationResult();
                block = e.getUseBlock() != TriState.FALSE;
                item = e.getUseItem() != TriState.FALSE;
            }
            var ctx = new UseOnContext(p, InteractionHand.MAIN_HAND, hit);
            InteractionResult r = item ? stack.onItemUseFirst(ctx) : InteractionResult.PASS;
            if (r == InteractionResult.PASS && block && !(sneak && !stack.isEmpty() && !stack.doesSneakBypassUse(level, pos, p))) {
                var i = state.useItemOn(stack, level, p, InteractionHand.MAIN_HAND, hit);
                r = i == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION ? state.useWithoutItem(level, p, hit) : i.result();
            }
            if (r == InteractionResult.PASS && item && stack.getItem() instanceof RecipeItem) r = stack.useOn(ctx);
            if (r.consumesAction() && p instanceof ServerPlayer s) CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(s, pos, before);
            return r;
        } finally {
            p.setShiftKeyDown(was);
        }
    }
}
