package dev.convergence.worldtiers;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.TreeSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /worldtiers for everyone; set, deed and check for operators. */
final class TierCommand {
    private TierCommand() {}

    private static final SuggestionProvider<CommandSourceStack> KNOWN = (c, b) -> SharedSuggestionProvider.suggest(Tiers.now.list().stream().flatMap(t -> t.deeds().stream()), b);
    private static final SuggestionProvider<CommandSourceStack> DONE = (c, b) -> SharedSuggestionProvider.suggest(TierData.of(c.getSource().getServer()).done(), b);

    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(literal("worldtiers").executes(TierCommand::status)
            .then(literal("status").executes(TierCommand::status))
            .then(literal("elite").requires(s -> s.hasPermission(2)).then(argument("elite", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Tiers.now.elites().keySet(), b))
                .then(argument("pos", BlockPosArgument.blockPos()).executes(TierCommand::elite).then(literal("check").executes(TierCommand::mayElite)))))
            .then(literal("set").requires(s -> s.hasPermission(2)).then(argument("tier", IntegerArgumentType.integer(0)).executes(TierCommand::set)))
            .then(literal("deed").requires(s -> s.hasPermission(2)).executes(TierCommand::deeds)
                .then(literal("add").then(argument("deed", StringArgumentType.greedyString()).suggests(KNOWN).executes(TierCommand::add)))
                .then(literal("remove").then(argument("deed", StringArgumentType.greedyString()).suggests(DONE).executes(TierCommand::remove))))
            .then(literal("patrol").requires(s -> s.hasPermission(2)).then(argument("mob", ResourceArgument.resource(e.getBuildContext(), Registries.ENTITY_TYPE))
                .then(argument("pos", BlockPosArgument.blockPos()).executes(TierCommand::patrol))))
            .then(literal("check").requires(s -> s.hasPermission(2)).then(argument("mob", ResourceArgument.resource(e.getBuildContext(), Registries.ENTITY_TYPE))
                .then(argument("pos", BlockPosArgument.blockPos()).executes(TierCommand::check)))));
    }

    private static void say(CommandContext<CommandSourceStack> c, Component text) { c.getSource().sendSuccess(() -> text, false); }

    private static int status(CommandContext<CommandSourceStack> c) {
        int tier = TierData.of(c.getSource().getServer()).tier();
        say(c, Deeds.line(tier));
        var next = Deeds.next(tier);
        if (next != null) say(c, next);
        return tier;
    }

    private static int set(CommandContext<CommandSourceStack> c) {
        var server = c.getSource().getServer();
        var data = TierData.of(server);
        var deeds = Tiers.now.deeds();
        int asked = IntegerArgumentType.getInteger(c, "tier"), before = data.tier(), tier = TierRules.clamp(deeds, asked);
        if (tier != asked) { c.getSource().sendFailure(Component.literal("The highest tier is " + tier)); return 0; }
        if (tier < before) {
            var kept = TierRules.keep(deeds, tier, data.done());
            for (String d : new TreeSet<>(data.done())) if (!kept.contains(d)) data.forget(d);
        }
        data.tier(tier);
        if (tier != before) Deeds.announce(server, before, tier, Component.empty());
        c.getSource().sendSuccess(() -> Component.literal("World tier " + before + " -> " + tier), true);
        return 1;
    }

    private static int deeds(CommandContext<CommandSourceStack> c) {
        var deeds = TierData.of(c.getSource().getServer()).deeds();
        if (deeds.isEmpty()) say(c, Component.literal("No deeds yet"));
        deeds.forEach((d, who) -> say(c, Component.literal(d + " (" + who + ")")));
        return deeds.size();
    }

    private static int add(CommandContext<CommandSourceStack> c) {
        String deed = StringArgumentType.getString(c, "deed");
        if (Tiers.now.list().stream().noneMatch(t -> t.deeds().contains(deed))) { c.getSource().sendFailure(Component.literal("No tier asks for " + deed)); return 0; }
        Deeds.done(c.getSource().getServer(), deed, c.getSource().getTextName());
        say(c, Component.literal("Noted. World tier " + TierData.of(c.getSource().getServer()).tier()));
        return 1;
    }

    private static int remove(CommandContext<CommandSourceStack> c) {
        boolean gone = TierData.of(c.getSource().getServer()).forget(StringArgumentType.getString(c, "deed"));
        say(c, Component.literal(gone ? "Forgotten. The tier stays, use set to change it" : "That deed was not done"));
        return gone ? 1 : 0;
    }

    /** Puts an elite into the world, whatever the tier and the limits say. */
    private static int elite(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        var k = Tiers.now.elites().get(StringArgumentType.getString(c, "elite"));
        if (k == null) { c.getSource().sendFailure(Component.literal("No such elite")); return 0; }
        if (!Elites.put(k, c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "pos"), net.minecraft.world.entity.MobSpawnType.COMMAND)) return 0;
        c.getSource().sendSuccess(() -> Component.literal(k.name() + " is here"), true);
        return 1;
    }

    private static int mayElite(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        var k = Tiers.now.elites().get(StringArgumentType.getString(c, "elite"));
        if (k == null) { c.getSource().sendFailure(Component.literal("No such elite")); return 0; }
        String no = Elites.refusal(k, c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "pos"));
        say(c, Component.literal(no == null ? "elite=ALLOWED" : "elite=REFUSED because: " + no));
        return no == null ? 1 : 0;
    }

    /** Sends this mob as if its mod had sent it on patrol, so the day and the tier decide whether it comes. */
    private static int patrol(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        var type = ResourceArgument.getResource(c, "mob", Registries.ENTITY_TYPE).value();
        var mob = type.create(c.getSource().getLevel(), null, BlockPosArgument.getLoadedBlockPos(c, "pos"), net.minecraft.world.entity.MobSpawnType.PATROL, false, false);
        boolean came = mob != null && c.getSource().getLevel().addFreshEntity(mob);
        say(c, Component.literal(came ? "patrol=CAME" : "patrol=HELD_BACK"));
        return came ? 1 : 0;
    }

    /** Why a mob could or could not spawn at a place. "own rule" is that of the mob's mod and may contain chance. */
    private static int check(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        var level = c.getSource().getLevel();
        var type = ResourceArgument.getResource(c, "mob", Registries.ENTITY_TYPE).value();
        var pos = BlockPosArgument.getLoadedBlockPos(c, "pos");
        var verdict = SpawnGate.judge(type, level, pos);
        boolean lair = SpawnGate.lair(type, level, pos);
        String guests = Tiers.now.guests().stream().filter(g -> SpawnGate.here(g, level, pos)).map(g -> g.id().getPath()).sorted().toList().toString();
        say(c, Component.literal("verdict=" + verdict + " lair=" + lair + " tier=" + TierData.current + " blocklight=" + level.getBrightness(LightLayer.BLOCK, pos)
                + " place=" + SpawnPlacements.isSpawnPositionOk(type, level, pos) + " guests=" + guests));
        return verdict == TierRules.Verdict.ALLOWED || lair ? 1 : 0;
    }
}
