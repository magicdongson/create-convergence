package dev.convergence.bossbags;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /bossbags: which bags are still unopened. /bossbags recall: bring them all to me, wherever they are. */
final class BagCommand {
    private BagCommand() {}

    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("bossbags").executes(c -> list(c, c.getSource().getPlayerOrException()))
                .then(Commands.literal("recall").executes(c -> recall(c.getSource().getPlayerOrException())))
                .then(Commands.literal("of").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> list(c, EntityArgument.getPlayer(c, "player"))))));
    }

    private static int list(CommandContext<CommandSourceStack> c, ServerPlayer p) throws CommandSyntaxException {
        var bags = Ledger.of(p.server).of(p.getUUID());
        c.getSource().sendSuccess(() -> Component.translatable(bags.isEmpty() ? "message.bossbags.none" : "message.bossbags.list", bags.size()), false);
        for (var b : bags) c.getSource().sendSuccess(() -> Component.literal("- ").append(Component.translatable("item.bossbags.boss_bag.of", b.name)).append(": ").append(Component.translatable("message.bossbags.state." + b.state.name().toLowerCase(java.util.Locale.ROOT))), false);
        return bags.size();
    }

    private static int recall(ServerPlayer p) {
        Ledger ledger = Ledger.of(p.server);
        var bags = ledger.of(p.getUUID());
        for (var b : bags) ledger.recall(b);
        // the old items would keep their slots for a second
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            var s = p.getInventory().getItem(i);
            if (s.has(BossBags.CLAIM.get()) && ledger.find(s) == null) p.getInventory().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
        }
        Delivery.deliver(p, true);
        if (bags.isEmpty()) p.sendSystemMessage(Component.translatable("message.bossbags.none"));
        return bags.size();
    }
}
