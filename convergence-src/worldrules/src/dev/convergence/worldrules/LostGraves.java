package dev.convergence.worldrules;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.convergence.worldrules.mixin.GraveRecords;
import it.hurts.sskirillss.yagm.block.entity.GraveStoneBlockEntity;
import it.hurts.sskirillss.yagm.data.gravedata.GraveDataManager;
import it.hurts.sskirillss.yagm.data.gravedata.GraveSaveManager;
import it.hurts.sskirillss.yagm.util.NBTReaderUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** /graves: a player's own gravestones that still hold something, with a click to mark them on the map. Only with YAGM. */
final class LostGraves {
    private static final int SHOWN = 10;

    /** @param near only the place of death is known, not where the stone stands */
    private record Grave(UUID id, ServerLevel level, BlockPos pos, boolean near, long died, List<ItemStack> items, long xp, boolean worn) {
        String dimension() { return level.dimension().location().toString(); }
        String contents() { return items.isEmpty() ? xp > 0 ? xp + " XP" : "worn items" : count(items.size(), "stack"); }
        Graves.Spot spot() { return new Graves.Spot(dimension(), pos, "Lost grave, " + contents()); }
    }

    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("graves").executes(LostGraves::list)
                .then(Commands.literal("map").executes(c -> map(c, null))
                        .then(Commands.argument("grave", UuidArgument.uuid()).executes(c -> map(c, UuidArgument.getUuid(c, "grave"))))));
    }

    private record Times(long read, int deaths, Map<UUID, Long> of) {}
    private static final Map<UUID, Times> TIMES = new HashMap<>();
    private static final long KEEP = 10_000_000_000L; // nanoseconds

    /** When each grave of this player was made. The records have no time, the backups do; YAGM copies every one of them with all its items for this, so they are read at most every ten seconds, and again after a death. */
    private static Map<UUID, Long> times(ServerPlayer p) {
        long now = System.nanoTime();
        int deaths = p.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
        TIMES.values().removeIf(t -> now - t.read >= KEEP);
        Times t = TIMES.get(p.getUUID());
        if (t != null && t.deaths == deaths) return t.of;
        Map<UUID, Long> times = new HashMap<>();
        for (CompoundTag s : GraveSaveManager.listSaves(p.serverLevel(), p.getUUID())) if (s.hasUUID("Id")) times.put(s.getUUID("Id"), s.getLong("DeathTime"));
        TIMES.put(p.getUUID(), new Times(now, deaths, times));
        return times;
    }

    private static List<Grave> find(ServerPlayer p) {
        Map<UUID, Long> times = times(p);
        List<Grave> out = new ArrayList<>();
        for (ServerLevel level : p.server.getAllLevels()) {
            var manager = GraveDataManager.get(level);
            ((GraveRecords) (Object) manager).worldrules$all().forEach((id, t) -> {
                if (!t.hasUUID("PlayerUuid") || !t.getUUID("PlayerUuid").equals(p.getUUID()) || manager.isRestoreKeyConsumed(id)) return;
                BlockPos block = manager.getGravePos(id);
                if (block != null && level.isLoaded(block) && !stands(level, block, id)) return; // gone in a way YAGM did not see
                BlockPos pos = block == null ? null : Graves.whereSeen(level, block, t);
                boolean near = pos == null;
                if (near) pos = BlockPos.containing(t.getDouble("PosX"), t.getDouble("PosY"), t.getDouble("PosZ"));
                List<ItemStack> items = NBTReaderUtils.getAllItemsFromNBT(level.registryAccess(), t).stream().filter(s -> !s.isEmpty()).toList();
                long xp = t.getLong("TotalExperience");
                boolean worn = t.contains("Accessories") || t.contains("Backpacks");
                if (!items.isEmpty() || xp > 0 || worn) out.add(new Grave(id, level, pos, near, times.getOrDefault(id, 0L), items, xp, worn));
            });
        }
        // the nearest first, then other dimensions, the latest death first
        out.sort(Comparator.<Grave>comparingInt(g -> g.level == p.level() ? 0 : 1)
                .thenComparingDouble(g -> g.level == p.level() ? g.pos.distSqr(p.blockPosition()) : -g.died));
        return out;
    }

    /** Notes in the record where a stone on a ship can be seen. */
    static void remember(ServerLevel level, CompoundTag grave, BlockPos seen) {
        var manager = GraveDataManager.get(level);
        CompoundTag record = grave.hasUUID("Id") ? ((GraveRecords) (Object) manager).worldrules$all().get(grave.getUUID("Id")) : null;
        if (record == null) return;
        record.putLong(Graves.SEEN, seen.asLong());
        manager.setDirty();
    }

    private static boolean stands(ServerLevel level, BlockPos pos, UUID id) {
        return level.getBlockEntity(pos) instanceof GraveStoneBlockEntity g && id.equals(g.getGraveData().getGraveId());
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<Grave> all = find(p);
        if (all.isEmpty()) { tell(p, Component.literal("You have no lost graves.").withStyle(ChatFormatting.GREEN)); return 0; }
        tell(p, Component.literal(count(all.size(), "lost grave") + " ").withStyle(ChatFormatting.GOLD).append(all.size() > 1 ? button("Show all on map", "/graves map") : Component.empty()));
        for (Grave g : all.subList(0, Math.min(SHOWN, all.size()))) {
            boolean here = g.level == p.level();
            MutableComponent line = Component.literal((g.near ? "near " : "") + g.pos.getX() + " " + g.pos.getY() + " " + g.pos.getZ());
            line.append(Component.literal(here ? ", " + Math.round(Math.sqrt(g.pos.distSqr(p.blockPosition()))) + " blocks away" : " in " + title(g.level)).withStyle(ChatFormatting.GRAY));
            if (g.died > 0) line.append(Component.literal(", " + ago(System.currentTimeMillis() - g.died)).withStyle(ChatFormatting.GRAY));
            line.append(Component.literal(", ").withStyle(ChatFormatting.GRAY)).append(Component.literal(g.contents()).withStyle(s -> s.withColor(ChatFormatting.AQUA).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, inside(g)))));
            tell(p, line.append(" ").append(button("Show on map", "/graves map " + g.id)));
        }
        if (all.size() > SHOWN) tell(p, Component.literal("and " + (all.size() - SHOWN) + " more").withStyle(ChatFormatting.GRAY));
        return all.size();
    }

    private static int map(CommandContext<CommandSourceStack> c, UUID one) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        var spots = find(p).stream().filter(g -> one == null || g.id.equals(one)).map(Grave::spot).toList();
        if (spots.isEmpty()) c.getSource().sendFailure(Component.literal(one == null ? "You have no lost graves." : "That grave is not there any more."));
        else if (!p.connection.hasChannel(Graves.Show.TYPE)) c.getSource().sendFailure(Component.literal("Your game cannot mark graves: update the pack."));
        else PacketDistributor.sendToPlayer(p, new Graves.Show(spots));
        return spots.size();
    }

    private static void tell(ServerPlayer p, Component text) { p.sendSystemMessage(text); }

    private static MutableComponent button(String text, String command) {
        return Component.literal("[" + text + "]").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static Component inside(Grave g) {
        MutableComponent t = Component.empty();
        int n = Math.min(12, g.items.size());
        for (ItemStack s : g.items.subList(0, n)) t.append(Component.literal(s.getCount() + " ")).append(s.getHoverName()).append("\n");
        if (g.items.size() > n) t.append("and " + (g.items.size() - n) + " more\n");
        if (g.worn) t.append("Accessories or a backpack\n");
        return t.append(g.xp + " XP");
    }

    private static String title(ServerLevel level) {
        String s = level.dimension().location().getPath().replace('_', ' ');
        return s.startsWith("the ") ? s.substring(0, 4) + cap(s.substring(4)) : "the " + cap(s);
    }
    private static String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    private static String ago(long ms) {
        long min = Math.max(0, ms / 60_000);
        return min < 1 ? "just now" : min < 60 ? count(min, "minute") + " ago" : min < 48 * 60 ? count(min / 60, "hour") + " ago" : count(min / 1440, "day") + " ago";
    }
    private static String count(long n, String what) { return n + " " + what + (n == 1 ? "" : "s"); }

    private LostGraves() {}
}
