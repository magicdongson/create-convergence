package dev.convergence.handfit;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Whether another mod drew this hand in the last frame: it then cancels the event, so that Minecraft draws nothing more. */
final class Drawn {
    private static final Item[] ITEM = new Item[2];
    private static final boolean[] BY_ANOTHER = new boolean[2];
    private static final long[] AT = new long[2];

    static void seen(RenderHandEvent e) {
        int i = e.getHand().ordinal();
        ITEM[i] = e.getItemStack().getItem(); BY_ANOTHER[i] = e.isCanceled(); AT[i] = System.nanoTime();
    }

    /** The answer is one frame old. It no longer counts for another item, or if the hand was not drawn for a while. */
    static boolean byAnother(Player p, boolean main) {
        int i = main ? 0 : 1;
        return BY_ANOTHER[i] && System.nanoTime() - AT[i] < 1_000_000_000L && p.getItemInHand(InteractionHand.values()[i]).is(ITEM[i]);
    }
}
