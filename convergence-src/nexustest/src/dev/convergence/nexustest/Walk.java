package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.kinetics.crafter.RecipeGridHandler;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftbquests.net.SubmitTaskMessage;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.task.CheckmarkTask;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbquests.quest.task.Task;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Goes through the ages step by step with nothing but what the steps before brought. The steps are lines of -Dnexustest.script, made by tools/route_check.py
 * from docs/progression-rework/route.tsv: KIND ID COUNT EXTRA GIVES LINE.
 * When a step fails, the player gets what it should have given (GIVES), so a later failure has a cause of its own. The same fault again is only counted.
 * Crafting and smelting ask the game which recipe it takes for the input. Create's machines are not built: their recipe's inputs, machine and own dice are used.
 */
final class Walk {
    private static final List<ItemStack> BAG = new ArrayList<>();          // only touched on the server's thread
    private static final Set<String> HAD = new HashSet<>(), QUESTS = new HashSet<>();
    private static final Map<String, Integer> FAULTS = new LinkedHashMap<>();
    private static String at = "", gives = "-";

    static void main() throws Exception {
        create();
        close();
        srv(p -> { p.setInvulnerable(true); p.server.setDifficulty(Difficulty.NORMAL, true); p.getInventory().clearContent(); });
        List<String> lines = Files.readAllLines(Path.of(System.getProperty("nexustest.script")));
        for (String l : lines) if (l.startsWith("quest ")) QUESTS.add(l.split(" ")[1]);
        int n = 0;
        for (String l : lines) {
            String[] s = l.split(" ");
            at = "step " + ++n + " (line " + s[5] + " of route.tsv) " + String.join(" ", List.of(s).subList(0, 4));
            gives = s[4];
            List<ItemStack> before = server(p -> BAG.stream().map(ItemStack::copy).toList());
            try { step(s[0], s[1], Integer.parseInt(s[2]), s[3]); }
            catch (RuntimeException x) {
                Throwable c = x;
                while (c.getCause() != null) c = c.getCause();
                fault(c instanceof IllegalStateException ? c.getMessage() : c.toString());
                help(before, s);
            }
        }
        FAULTS.forEach((why, k) -> { if (k > 1) log(k + " steps failed the same way: " + why); });
        log("walked " + n + " steps, " + HAD.size() + " kinds of items seen");
    }

    /** A fault is printed as FAIL once. Later steps with the same words are only noted. */
    private static void fault(String why) {
        if (FAULTS.merge(why, 1, Integer::sum) == 1) check(at + ": " + why, false);
        else log("again " + at);
    }
    /** For what must be true, or the step did not work. */
    private static void must(String what, boolean ok) {
        if (!ok) throw new IllegalStateException("not so: " + what);
        check(at + ": " + what, true);
    }

    /** As if the failed step had worked: the pocket as before it, and what it should have given. */
    private static void help(List<ItemStack> before, String[] s) {
        srv(p -> {
            BAG.clear();
            before.forEach(b -> BAG.add(b.copy()));
            p.getInventory().clearContent();
            if (!gives.equals("-")) for (String g : gives.split(",")) { String[] i = g.split("="); gain(item(i[0], Integer.parseInt(i[1]))); }
            if (s[0].equals("quest")) {
                Quest q = Order.quest(s[1]);
                if (q != null) q.forceProgress(Order.data(p), new dev.ftb.mods.ftbquests.util.ProgressChange(q, p.getUUID()));
            }
        });
        if (s[0].equals("kill") && !s[3].equals("-")) Elites.command("worldtiers set " + s[3]);
        if (!gives.equals("-")) log("helped: the test gives " + gives);
    }

    private static void step(String kind, String id, int n, String extra) {
        switch (kind) {
            case "age" -> { log("---- age " + id + ", ends with " + extra); if (!extra.equals("-")) srv(p -> locked(p, extra)); }
            case "find" -> srv(p -> gain(item(id, n)));
            case "mine" -> srv(p -> mine(p, id, n, extra));
            case "hunt" -> srv(p -> hunt(p, id, n));
            case "make" -> {
                srv(p -> make(p, id, n, extra));
                // the table expects only what is certain, or 60% of what is not
                if (!gives.equals("-")) for (String g : gives.split(",")) { String i = g.split("=")[0]; if (server(p -> count(i)) == 0) throw new IllegalStateException("it gave no " + i); }
                check(at, true);
            }
            case "strip" -> srv(p -> strip(p, id, n, extra));
            case "fill" -> srv(p -> { need(p, id, n); for (int i = 0; i < n; i++) gain(PotionContents.createItemStack(Items.POTION, Potions.WATER)); });
            case "catch" -> srv(p -> grab(p, id, extra));
            case "sleep" -> srv(Walk::sleepOnce);
            case "go" -> go(id);
            case "kill" -> kill(id, extra);
            case "quest" -> quest(id, extra);
            case "close" -> { must(id + " is in the pocket", server(p -> count(id)) > 0); shot("walk_" + id.replace(':', '_')); }
            default -> check(at + ": a kind of step this test knows", false);
        }
    }

    // ---- what the player has ----
    private static String name(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }
    private static int count(String id) { return BAG.stream().filter(s -> name(s).equals(id)).mapToInt(ItemStack::getCount).sum(); }

    private static void gain(ItemStack s) {
        if (s.isEmpty()) return;
        HAD.add(name(s));
        for (ItemStack b : BAG) if (ItemStack.isSameItemSameComponents(b, s)) { b.setCount(b.getCount() + s.getCount()); return; }
        BAG.add(s.copy());
    }

    /** Takes one that fits, from the largest pile. */
    private static ItemStack take(java.util.function.Predicate<ItemStack> fits, String what) {
        ItemStack b = BAG.stream().filter(s -> !s.isEmpty() && fits.test(s)).max(Comparator.comparingInt(ItemStack::getCount).thenComparing(Walk::name)).orElse(null);
        if (b == null) throw new IllegalStateException("nothing left for " + what);
        ItemStack one = b.copyWithCount(1);
        b.shrink(1);
        if (b.isEmpty()) BAG.remove(b);
        return one;
    }
    private static void need(ServerPlayer p, String id, int n) { for (int i = 0; i < n; i++) take(s -> name(s).equals(id), id); }
    private static String words(Ingredient i) { return java.util.Arrays.stream(i.getItems()).limit(4).map(Walk::name).toList().toString(); }

    // ---- recipes ----
    private static RecipeHolder<?> recipe(ServerPlayer p, String id) {
        return p.server.getRecipeManager().byKey(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalStateException("the game has no such recipe"));
    }

    private static void make(ServerPlayer p, String id, int n, String needs) {
        if (!needs.equals("-")) for (String m : needs.split("&")) {
            if (java.util.Arrays.stream(m.split("\\|")).noneMatch(HAD::contains)) throw new IllegalStateException("the player never had " + m);
        }
        var h = recipe(p, id);
        for (int i = 0; i < n; i++) {
            if (h.value() instanceof CraftingRecipe r) craft(p, h, r);
            else if (h.value() instanceof AbstractCookingRecipe r) cook(p, h, r);
            else if (h.value() instanceof SequencedAssemblyRecipe r) assemble(p, h.id(), r);
            else if (h.value() instanceof ProcessingRecipe<?, ?> r) {
                for (Ingredient x : r.getIngredients()) take(x, words(x));
                r.rollResults(r.getRollableResults(), p.level().random).forEach(Walk::gain);   // without the list, a recipe used by hand leaves out the block it makes
            } else throw new IllegalStateException("this test cannot use " + h.value().getType());
        }
    }

    /** What Mechanical Crafters pass on to each other. Their recipes take no ordinary grid. Merging moves what is there one place right (LEFT) or up (DOWN). */
    private static RecipeGridHandler.GroupedItems crafters(int w, int t, List<ItemStack> grid) {
        RecipeGridHandler.GroupedItems all = null;
        for (int y = 0; y < t; y++) {
            RecipeGridHandler.GroupedItems row = null;
            for (int x = w - 1; x >= 0; x--) {
                var one = new RecipeGridHandler.GroupedItems(grid.get(y * w + x));
                if (row != null) row.mergeOnto(one, net.createmod.catnip.math.Pointing.LEFT);
                row = one;
            }
            if (all != null) all.mergeOnto(row, net.createmod.catnip.math.Pointing.DOWN);
            all = row;
        }
        return all;
    }

    private static void craft(ServerPlayer p, RecipeHolder<?> want, CraftingRecipe r) {
        var in = r.getIngredients();
        int w, t;
        if (r instanceof ShapedRecipe s) { w = s.getWidth(); t = s.getHeight(); }
        else { w = in.size() <= 4 ? 2 : 3; t = w; }
        List<ItemStack> grid = new ArrayList<>();
        for (int i = 0; i < w * t; i++) { Ingredient x = i < in.size() ? in.get(i) : Ingredient.EMPTY; grid.add(x.isEmpty() ? ItemStack.EMPTY : take(x, words(x))); }
        CraftingInput input = CraftingInput.of(w, t, grid);
        if (r instanceof MechanicalCraftingRecipe) {
            long cells = grid.stream().filter(s -> !s.isEmpty()).count();
            if (count("create:mechanical_crafter") < cells) throw new IllegalStateException("it fills " + cells + " Mechanical Crafters, " + count("create:mechanical_crafter") + " are there");
            ItemStack out = RecipeGridHandler.tryToApplyRecipe(p.level(), crafters(w, t, grid)), hoped = r.assemble(input, p.registryAccess());
            if (out == null || !ItemStack.matches(out, hoped)) throw new IllegalStateException("the crafters give " + out + ", not " + hoped + ", for " + grid);
            gain(out);
            return;
        }
        var usual = p.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, p.level());
        var got = usual.orElseThrow(() -> new IllegalStateException("the grid gives nothing for " + grid));
        ItemStack out = got.value().assemble(input, p.registryAccess()), hoped = r.assemble(input, p.registryAccess());
        if (!ItemStack.matches(out, hoped)) throw new IllegalStateException("the grid gives " + out + " by " + got.id() + ", not " + hoped);
        gain(out);
        got.value().getRemainingItems(input).forEach(Walk::gain);
    }

    /** Every station of every loop takes its part from the pocket. Create itself moves the piece on, and at the end draws what comes out. */
    private static void assemble(ServerPlayer p, ResourceLocation id, SequencedAssemblyRecipe r) {
        ItemStack piece = take(r.getIngredient(), words(r.getIngredient()));
        try {
            var advance = SequencedAssemblyRecipe.class.getDeclaredMethod("advance", ResourceLocation.class, ItemStack.class, net.minecraft.util.RandomSource.class);
            advance.setAccessible(true);
            for (int i = 0; i < r.getLoops(); i++) for (var s : r.getSequence()) {
                var in = s.getRecipe().getIngredients();
                for (Ingredient x : in.subList(Math.min(1, in.size()), in.size())) take(x, words(x));   // the first is the piece itself
                piece = (ItemStack) advance.invoke(r, id, piece, p.level().random);
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        String now = name(piece);
        if (r.resultPool.stream().noneMatch(o -> name(o.getStack()).equals(now))) throw new IllegalStateException("after all stations it is " + now);
        gain(piece);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void cook(ServerPlayer p, RecipeHolder<?> want, AbstractCookingRecipe r) {
        Ingredient x = r.getIngredients().getFirst();
        var input = new SingleRecipeInput(take(x, words(x)));
        RecipeManager all = p.server.getRecipeManager();
        var got = (RecipeHolder<? extends AbstractCookingRecipe>) all.getRecipeFor((RecipeType) r.getType(), input, p.level()).orElse(null);
        if (got == null) throw new IllegalStateException("the oven takes nothing");
        ItemStack out = got.value().assemble(input, p.registryAccess()), hoped = r.assemble(input, p.registryAccess());
        if (!ItemStack.matches(out, hoped)) throw new IllegalStateException("the oven gives " + out + " by " + got.id() + ", not " + hoped);
        gain(out);
    }

    /** No crafting, smelting or Create recipe gives the closing item from what the player ever had. Other machines are only checked on paper. */
    private static void locked(ServerPlayer p, String item) {
        List<String> open = new ArrayList<>();
        for (RecipeHolder<?> h : p.server.getRecipeManager().getRecipes()) {
            List<Ingredient> in;
            boolean gives;
            if (h.value() instanceof ProcessingRecipe<?, ?> r) { in = r.getIngredients(); gives = r.getRollableResults().stream().anyMatch(o -> name(o.getStack()).equals(item)); }
            else if (h.value() instanceof SequencedAssemblyRecipe r) {
                in = new ArrayList<>(List.of(r.getIngredient()));
                for (var s : r.getSequence()) { var of = s.getRecipe().getIngredients(); in.addAll(of.subList(Math.min(1, of.size()), of.size())); }
                gives = r.resultPool.stream().anyMatch(o -> name(o.getStack()).equals(item));
            }
            else if (h.value() instanceof CraftingRecipe || h.value() instanceof AbstractCookingRecipe) { in = h.value().getIngredients(); gives = name(h.value().getResultItem(p.registryAccess())).equals(item); }
            else continue;
            if (gives && !in.isEmpty() && in.stream().allMatch(x -> x.isEmpty() || java.util.Arrays.stream(x.getItems()).anyMatch(s -> HAD.contains(name(s))))) open.add(h.id().toString());
        }
        check(at + ": " + item + " cannot be made yet " + open, open.isEmpty());
    }

    // ---- the world ----
    private static BlockPos spot(ServerPlayer p) { return p.blockPosition().offset(3, 0, 0); }
    private static ItemStack tool(String id) {
        if (id.equals("-")) return ItemStack.EMPTY;
        return BAG.stream().filter(s -> name(s).equals(id)).findFirst().orElseThrow(() -> new IllegalStateException("no " + id + " in the pocket")).copyWithCount(1);
    }

    private static void mine(ServerPlayer p, String id, int n, String with) {
        var state = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new IllegalStateException("no such block")).defaultBlockState();
        ItemStack tool = tool(with);
        must("the tool is good enough", !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state));
        int got = 0;
        for (int i = 0; i < n; i++) for (ItemStack s : Block.getDrops(state, p.serverLevel(), spot(p), null, p, tool)) { got += s.getCount(); gain(s); }
        must("drops " + got + " items", got > 0);
    }

    private static Mob put(ServerPlayer p, String mob, int up) {
        Mob m = (Mob) BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(mob)).orElseThrow(() -> new IllegalStateException("no such mob")).create(p.serverLevel());
        m.moveTo(p.getX() + 2, p.getY() + up, p.getZ(), 0, 0);
        m.setNoAi(true);
        m.setNoGravity(true);
        p.serverLevel().addFreshEntity(m);
        return m;
    }

    private static void hunt(ServerPlayer p, String mob, int n) {
        Mob m = put(p, mob, 0);
        var table = p.server.reloadableRegistries().getLootTable(m.getLootTable());
        var with = new LootParams.Builder(p.serverLevel()).withParameter(LootContextParams.THIS_ENTITY, m).withParameter(LootContextParams.ORIGIN, m.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, m.damageSources().playerAttack(p)).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, p)
            .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, p).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, p).create(LootContextParamSets.ENTITY);
        int got = 0;
        for (int i = 0; i < n; i++) for (ItemStack s : table.getRandomItems(with)) { got += s.getCount(); gain(s); }
        m.discard();
        must(got + " items from " + n, got > 0);
    }

    private static BlockHitResult face(BlockPos b, Direction d) { return new BlockHitResult(Vec3.atCenterOf(b), d, b, false); }

    private static void strip(ServerPlayer p, String id, int n, String axe) {
        need(p, id, n);
        BlockPos b = spot(p);
        var l = p.serverLevel();
        l.setBlockAndUpdate(b, BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState());
        p.setItemInHand(InteractionHand.MAIN_HAND, tool(axe));
        p.gameMode.useItemOn(p, l, p.getMainHandItem(), InteractionHand.MAIN_HAND, face(b, Direction.WEST));
        ItemStack out = new ItemStack(l.getBlockState(b).getBlock(), n);
        l.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        p.getInventory().clearContent();
        must("becomes " + name(out), name(out).contains("stripped_"));
        gain(out);
    }

    private static void sleepOnce(ServerPlayer p) {
        BlockPos b = spot(p);
        var bed = Blocks.WHITE_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, Direction.EAST);
        p.serverLevel().setDayTime(18000);
        p.serverLevel().updateSkyBrightness();
        p.serverLevel().setBlockAndUpdate(b.east(), bed.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        p.serverLevel().setBlockAndUpdate(b, bed);
        var no = p.startSleepInBed(b.east());
        check(at + ": falls asleep" + no.left().map(x -> ", but: " + (x.getMessage() == null ? x : x.getMessage().getString())).orElse(""), no.right().isPresent());
        if (p.isSleeping()) p.stopSleepInBed(true, true);
        p.serverLevel().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        p.serverLevel().setBlockAndUpdate(b.east(), Blocks.AIR.defaultBlockState());
        p.serverLevel().setDayTime(6000);
    }

    /** The portal is lit with the player's own flint and steel. The way through it is a teleport. */
    private static void go(String dim) {
        ResourceKey<net.minecraft.world.level.Level> to = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dim));
        if (dim.equals("minecraft:the_nether")) srv(p -> {
            ServerLevel l = p.serverLevel();
            BlockPos o = p.blockPosition().offset(4, 0, 4);
            for (int x = 0; x < 4; x++) for (int y = 0; y < 5; y++) l.setBlockAndUpdate(o.offset(x, y, 0), (x % 3 == 0 || y % 4 == 0 ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND, tool("minecraft:flint_and_steel"));
            p.gameMode.useItemOn(p, l, p.getMainHandItem(), InteractionHand.MAIN_HAND, face(o.offset(1, 0, 0), Direction.UP));
            p.getInventory().clearContent();
            check(at + ": flint and steel lights the frame, inside is " + l.getBlockState(o.offset(1, 1, 0)), l.getBlockState(o.offset(1, 1, 0)).is(Blocks.NETHER_PORTAL));
        });
        double[] home = server(p -> new double[]{p.getX(), p.getY(), p.getZ()});
        srv(p -> {
            ServerLevel l = p.server.getLevel(to);
            if (l == null) throw new IllegalStateException("no such dimension");
            BlockPos b = BlockPos.containing(home[0] / l.dimensionType().coordinateScale(), 80, home[2] / l.dimensionType().coordinateScale());
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-2, -1, -2), b.offset(2, 3, 2))) l.setBlockAndUpdate(q, (q.getY() < b.getY() ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState());
            p.teleportTo(l, b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0);
        });
        check(at + ": the player stands there", until(() -> mc.level != null && mc.level.dimension() == to && mc.screen == null, 60000));
        sleep(2000);
        shot("walk_" + dim.replace(':', '_'));
    }

    /** With the item in the hand, on the living creature, as a right click does it. */
    private static void grab(ServerPlayer p, String mob, String with) {
        p.getInventory().clearContent();
        p.setItemInHand(InteractionHand.MAIN_HAND, take(s -> name(s).equals(with), with));
        Mob m = put(p, mob, 0);
        p.interactOn(m, InteractionHand.MAIN_HAND);
        List<ItemStack> now = new ArrayList<>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (!p.getInventory().getItem(i).isEmpty()) now.add(p.getInventory().getItem(i).copy());
        boolean gone = m.isRemoved();
        if (!gone) m.discard();
        must("the creature is caught, in the hand is " + now, gone && now.stream().noneMatch(s -> name(s).equals(with)));
        p.getInventory().clearContent();
        now.forEach(Walk::gain);
    }

    private static void kill(String mob, String tier) {
        srv(p -> {
            LivingEntity m = put(p, mob, 10);
            m.setLastHurtByPlayer(p);
            m.setHealth(0);
            m.die(m.damageSources().playerAttack(p));
            m.remove(Entity.RemovalReason.KILLED);
        });
        String said = Elites.command("worldtiers status").replace('\n', ' ');
        if (!tier.equals("-")) must("says " + said, said.contains("World tier " + tier + ":"));
    }

    // ---- the quest book ----
    /** Shows the quest what the player has, or ticks it off, and waits until it is done. */
    private static void quest(String id, String key) {
        Quest q = Order.quest(id);
        if (q == null) throw new IllegalStateException("there is no such quest");
        List<String> before = server(p -> q.streamDependencies().filter(d -> d instanceof Quest && QUESTS.contains(d.getCodeString()) && !Order.data(p).isCompleted(d)).map(d -> d.getCodeString()).toList());
        must("what the book puts before it is done " + before, before.isEmpty());
        List<Long> ticks = server(p -> {
            List<Long> l = new ArrayList<>();
            p.getInventory().clearContent();
            Map<String, Integer> want = new LinkedHashMap<>();
            for (Task t : q.getTasks()) {
                if (t instanceof CheckmarkTask) l.add(t.id);
                if (t instanceof ItemTask i) for (ItemStack s : BAG) if (i.test(s) && want.putIfAbsent(name(s), 1) == null) {
                    for (long left = Math.min(s.getCount(), i.getMaxProgress()); left > 0; left -= s.getMaxStackSize()) p.getInventory().add(s.copyWithCount((int) Math.min(left, s.getMaxStackSize())));
                    break;
                }
            }
            return l;
        });
        for (long t : ticks) run(() -> NetworkManager.sendToServer(new SubmitTaskMessage(t)));
        must("the quest is done", until(() -> Order.done(q), 8000));
        srv(p -> p.getInventory().clearContent());
    }
}
