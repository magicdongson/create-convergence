package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import dev.convergence.nexus.client.ClientConfig;
import dev.convergence.terminal.TerminalMenu;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.reward.ItemReward;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbquests.quest.task.Task;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Brief 4, sections 1, 2, 32, 33 and 34. Parts: void, terminal, wash, heat, pages, repaired, sweep; none = all that the loaded mods allow. */
final class V6Quests {
    static final String VOID = "2837CD6FF6BA2B79", INGOT = "thaumaturge:ingot_void";
    static BlockPos home;

    static void main() throws Exception {
        create();
        close();
        home = server(ServerPlayer::blockPosition);
        srv(p -> p.setInvulnerable(true));
        String part = System.getProperty("nexustest.part", "");
        if (part.isEmpty() || part.contains("void")) voidIngot();
        if (part.isEmpty() || part.contains("terminal")) terminal();
        if (part.isEmpty() || part.contains("wash")) wash();
        if (part.isEmpty() || part.contains("heat")) heat();
        if (part.isEmpty() || part.contains("pages")) pages();
        if (part.isEmpty() || part.contains("repaired")) repaired();
        if (part.contains("fitted")) fitted();
        if (part.contains("bear")) bear();
        if (part.isEmpty() || part.contains("sweep")) { registries(); sweep(); }
    }

    static void clear() {
        srv(p -> {
            p.closeContainer();
            p.getInventory().clearContent();
            p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(20)).forEach(e -> e.discard());
            for (BlockPos b : BlockPos.betweenClosed(home.offset(-6, 0, -6), home.offset(6, 6, 6))) p.level().setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        });
        sleep(200);  // what the broken blocks held lies about now, and would fall into the next basin
        srv(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(20)).forEach(e -> e.discard()));
        sleep(200);
    }
    static void cmd(String c) { srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(p.serverLevel()).withPosition(p.position()), c)); }

    // ------------------------------------------------------------------ 1: the Void Metal Ingot
    static void forget(Quest q) { srv(p -> forget(p, q)); sleep(100); }
    /** As the reset in the book does it: the tasks and the quest itself. */
    static void forget(ServerPlayer p, Quest q) { q.forceProgressRaw(Order.data(p), new dev.ftb.mods.ftbquests.util.ProgressChange(q, p.getUUID()).setReset(true)); }
    static boolean counted(Quest q, int ms) { return until(() -> Order.done(q), ms); }

    static void way(Quest q, String how, Runnable get, boolean want) {
        clear(); forget(q);
        check("  not finished before: " + how, !Order.done(q));
        get.run();
        boolean done = counted(q, want ? 5000 : 3000);
        check("Void Metal Ingot, " + how + ": " + (done ? "finished" : "not finished") + ", in the bag " + server(p -> p.getInventory().countItem(item(INGOT, 1).getItem())), done == want);
    }

    static void voidIngot() {
        Quest q = Order.quest(VOID);
        check("the quest is there", q != null);
        if (q == null) return;
        ItemTask t = (ItemTask) q.getTasksAsList().get(0);
        check("it wants the real item: " + t.getItemStack() + " x" + t.getMaxProgress(), t.getItemStack().is(item(INGOT, 1).getItem()) && t.getMaxProgress() == 1 && t.test(item(INGOT, 1)));
        way(q, "put into the bag", () -> srv(p -> p.getInventory().add(item(INGOT, 1))), true);
        way(q, "picked up from the ground", () -> srv(p -> p.serverLevel().addFreshEntity(new ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), item(INGOT, 2)))), true);
        way(q, "given by a command", () -> cmd("give NexusTester " + INGOT), true);
        way(q, "taken on top of a stack that was there", () -> { srv(p -> p.getInventory().add(item(INGOT, 3))); sleep(2500); forget(q); srv(p -> p.getInventory().add(item(INGOT, 1))); }, true);
        for (String[] from : new String[][]{{"thaumaturge:nugget_void", "9"}, {"thaumaturge:metal_void", "1"}}) {
            if (item(from[0], 1).isEmpty()) continue;
            way(q, "crafted from " + from[0], () -> {
                srv(p -> { p.level().setBlockAndUpdate(home.offset(0, 0, 2), Blocks.CRAFTING_TABLE.defaultBlockState()); p.openMenu(p.level().getBlockState(home.offset(0, 0, 2)).getMenuProvider(p.level(), home.offset(0, 0, 2))); });
                until(() -> mc.player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu, 4000);
                srv(p -> { for (int i = 1; i <= Integer.parseInt(from[1]); i++) p.containerMenu.getSlot(i).set(item(from[0], 1)); });
                sleep(500);
                press(0, ClickType.QUICK_MOVE);
                sleep(300);
                run(() -> mc.player.closeContainer());
            }, true);
        }
        // FTB Quests looks at the bag about a second after a change: whether this one counts is up to its clock, so it is only noted
        clear(); forget(q);
        srv(p -> p.getInventory().add(item(INGOT, 1))); sleep(150); srv(p -> p.getInventory().clearContent());
        log("in the bag for 150 ms: counts " + counted(q, 3000));
        crucible(q);
        // used afterwards: it stays done, and the reward comes once
        way(q, "once more, for what follows", () -> srv(p -> p.getInventory().add(item(INGOT, 2))), true);
        srv(p -> p.getInventory().clearContent());
        sleep(1500);
        check("used up afterwards, it stays finished", Order.done(q));
        Order.claim(q);
        party(q);
    }

    static void crucible(Quest q) {
        ResourceLocation gate = ResourceLocation.parse("thaumaturge:base_eldritch");
        Runnable throwSeed = () -> {
            BlockPos at = home.offset(0, 1, 2);
            srv(p -> { p.level().setBlockAndUpdate(at.below(), Blocks.LAVA.defaultBlockState()); Terminals.block(p, at, "thaumaturge:crucible"); });
            sleep(300);
            srv(p -> { var be = (BlockEntityCrucible) p.level().getBlockEntity(at); be.getTank().fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE); });
            boolean hot = until(() -> server(p -> ((BlockEntityCrucible) p.level().getBlockEntity(at)).getHeat() > 150), 30000);
            srv(p -> {
                var be = (BlockEntityCrucible) p.level().getBlockEntity(at);
                be.addAspects(aspect(p, "metallum"), 20); be.addAspects(aspect(p, "vitium"), 10);
                log("crucible hot " + hot + ", " + be.getAspects().totalAmount() + " aspects");
                ItemStack left = be.attemptSmelt(item("thaumaturge:void_seed", 1), p);
                log("seed left over: " + left);
            });
            sleep(1200);
            srv(p -> p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(8)).forEach(e -> { log("out came " + e.getItem()); e.setNoPickUpDelay(); e.moveTo(p.position()); }));
        };
        check("a new player does not know the research", !server(p -> ResearchManager.of(p).hasCompleted(gate)));
        way(q, "a Void Seed in the crucible WITHOUT the research", throwSeed, false);
        srv(p -> { for (String r : List.of("f_voidseed", "metallurgy", "unlock_eldritch", "base_eldritch")) log("learn " + r + " " + ResearchManager.complete(p, ResourceLocation.fromNamespaceAndPath("thaumaturge", r))); });
        way(q, "a Void Seed in the crucible with the research", throwSeed, true);
    }
    static Holder<IAspect> aspect(ServerPlayer p, String id) {
        var key = ResourceLocation.fromNamespaceAndPath("thaumaturge", id);
        for (var r : p.registryAccess().registries().toList()) if (r.key().location().getPath().contains("aspect")) {
            var h = ((net.minecraft.core.Registry<?>) r.value()).getHolder(key);
            if (h.isPresent() && h.get().value() instanceof IAspect) return (Holder<IAspect>) (Object) h.get();
        }
        throw new IllegalStateException("no aspect " + id);
    }

    /** A new party starts with nothing finished. The helper chapter that opens the book has to be finished in it too. */
    static void party(Quest q) {
        Quest open = server(p -> { List<Quest> l = new ArrayList<>(); ServerQuestFile.INSTANCE.forAllQuests(l::add); return l.stream().filter(x -> x.getChapter().id == 0x130446D8A60FC0D2L).findFirst().orElse(null); });
        clear(); forget(q);
        srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "ftbteams party create Testers"));
        sleep(1500);
        log("team " + server(p -> Order.data(p).toString()));
        check("the helper quest is finished in a new party", server(p -> Order.data(p).isCompleted(open)));
        srv(p -> p.getInventory().add(item(INGOT, 1)));
        check("Void Metal Ingot in a new party", counted(q, 5000));
        forget(q); clear();
        srv(p -> p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "ftbteams party leave"));
        sleep(1500);
        check("the helper quest is finished after leaving it", server(p -> Order.data(p).isCompleted(open)));
        forget(q);
        srv(p -> p.getInventory().add(item(INGOT, 1)));
        check("Void Metal Ingot after leaving the party", counted(q, 5000));
    }

    // ------------------------------------------------------------------ 2: amounts, and the quests that could not be finished
    static void repaired() {
        Quest eyes = Order.quest("6D9412D24307F4C3");
        clear(); forget(eyes);
        srv(p -> p.getInventory().add(new ItemStack(Items.ENDER_EYE, 11)));
        check("eleven Eyes of Ender are not twelve", !counted(eyes, 3000));
        srv(p -> p.getInventory().add(new ItemStack(Items.ENDER_EYE, 1)));
        check("twelve are", counted(eyes, 5000));
        // the mod's own pirate, killed by the player; a plain Drowned before it
        Quest pirates = server(p -> { List<Quest> l = new ArrayList<>(); ServerQuestFile.INSTANCE.forAllQuests(l::add);
            return l.stream().filter(q -> q.getTasks().stream().anyMatch(t -> t instanceof dev.ftb.mods.ftbquests.quest.task.KillTask k && k.getTitle().getString().contains("Drowned"))).findFirst().orElse(null); });
        check("the pirate quest is there: " + (pirates == null ? null : name(pirates)), pirates != null);
        if (pirates == null || !net.neoforged.fml.ModList.get().isLoaded("irons_artifice")) return;
        clear(); forget(pirates);
        for (boolean pirate : new boolean[]{false, true}) {
            srv(p -> {
                try {
                    var d = pirate ? (net.minecraft.world.entity.monster.Drowned) Class.forName("io.redspace.irons_artifice.entity.DrownedPirateHelper").getMethod("createDrownedPirate", net.minecraft.server.level.ServerLevel.class).invoke(null, p.serverLevel())
                        : net.minecraft.world.entity.EntityType.DROWNED.create(p.serverLevel());
                    d.moveTo(p.getX() + 2, p.getY(), p.getZ()); d.setNoAi(true); p.serverLevel().addFreshEntity(d);
                    log((pirate ? "pirate" : "drowned") + " with " + d.getMainHandItem() + ", table " + d.getLootTable().location());
                    d.hurt(p.damageSources().playerAttack(p), 10000);
                } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            });
            boolean done = counted(pirates, 2500);
            check((pirate ? "a pirate counts" : "a plain Drowned does not"), done == pirate);
        }
    }

    // ------------------------------------------------------------------ modifiers in the combined guns, and a bear of one's own
    static boolean has(String adv) { return server(p -> { var a = p.server.getAdvancements().get(ResourceLocation.parse(adv)); return a != null && p.getAdvancements().getOrStartProgress(a).isDone(); }); }
    /** The gun in the hand gets these through its own menu, as a player does it; then the menu is closed. */
    static void fit(String... mods) {
        check("the modifier menu opens", Guns.menuOpens());
        int n = client(() -> mc.player.containerMenu.slots.size() - 36);
        for (String m : mods) {
            srv(p -> p.getInventory().setItem(9, item(m, 1))); sleep(200);
            Guns.slotClick(n, 0, ClickType.QUICK_MOVE); sleep(200);
        }
        close(); srv(p -> p.closeContainer()); sleep(500);
    }
    static void asked(String what, String adv, Quest q, boolean want) {
        boolean done = want ? counted(q, 5000) : counted(q, 2500);
        check(what + ": advancement " + has(adv) + ", quest " + done + ", in the gun " + Guns.inGun(), done == want && has(adv) == want);
    }
    static void fitted() {
        String ia = "irons_artifice:", one = "convergence:fusillade_fitted", all = "convergence:horizon_full";
        Quest first = Order.quest("55F3BFD2E92DAA4D"), full = Order.quest("54778C0F0E427D3E");
        clear(); Guns.hold(item("combine:fusillade", 1));
        asked("a bare Fusillade", one, first, false);
        srv(p -> p.getInventory().setItem(9, item(ia + "gun_oil_modifier", 1)));
        asked("a Fusillade and a modifier beside it", one, first, false);
        fit(ia + "gun_oil_modifier");
        asked("a Fusillade with one modifier", one, first, true);
        clear(); Guns.hold(item("combine:horizon", 1));
        asked("a bare Horizon", all, full, false);
        fit(ia + "overcharged_powder_modifier", ia + "hair_trigger_modifier", "cgs:gatling_drum", ia + "gun_oil_modifier");
        asked("a Horizon with four", all, full, false);
        fit(ia + "steel_core_modifier");
        asked("a Horizon with five", all, full, true);
    }
    static void bear() {
        Quest q = Order.quest("3DD4D0A82CF758C1"); String adv = "convergence:bear_friend";
        clear();
        for (String id : new String[]{"minecraft:wolf", "naturalist:bear", "naturalist:black_bear"}) {
            boolean want = !id.startsWith("minecraft");
            forget(q); srv(p -> { var a = p.server.getAdvancements().get(ResourceLocation.parse(adv)); if (a != null) p.getAdvancements().revoke(a, "bear"); }); sleep(300);
            srv(p -> {
                var t = (net.minecraft.world.entity.TamableAnimal) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(p.serverLevel());
                t.moveTo(p.getX() + 2, p.getY(), p.getZ()); t.setNoAi(true); p.serverLevel().addFreshEntity(t); t.tame(p);
            });
            boolean done = counted(q, want ? 5000 : 2500);
            check(id + " tamed: advancement " + has(adv) + ", quest " + done, done == want && has(adv) == want);
        }
    }

    // ------------------------------------------------------------------ 2: every item of the book, held once
    static void sweep() {
        clear();
        List<Quest> quests = server(p -> { List<Quest> l = new ArrayList<>(); ServerQuestFile.INSTANCE.forAllQuests(l::add); return l; });
        List<ItemTask> tasks = new ArrayList<>(); TreeMap<String, Integer> kinds = new TreeMap<>();
        for (Quest q : quests) for (Task t : q.getTasks()) { kinds.merge(t.getType().getTypeId().toString(), 1, Integer::sum); if (t instanceof ItemTask i) tasks.add(i); }
        log("tasks " + kinds);
        List<String> bad = new ArrayList<>();
        for (Quest q : quests) for (Reward r : q.getRewards()) if (r instanceof ItemReward i && (i.getItem().isEmpty() || i.getItem().getItem() instanceof dev.ftb.mods.ftbquests.item.MissingItem)) bad.add("reward of " + name(q));
        for (Quest q : quests) if (q.getChapter().id != 0x130446D8A60FC0D2L && q.getTasks().isEmpty()) bad.add("no task: " + name(q));
        List<ItemTask> todo = new ArrayList<>();
        for (ItemTask t : tasks) {
            ItemStack s = t.getItemStack();
            if (s.isEmpty() || s.getItem() instanceof dev.ftb.mods.ftbquests.item.MissingItem) bad.add("missing item: " + name(t.getQuest()) + " " + s);
            else if ((t.getMaxProgress() + s.getMaxStackSize() - 1) / s.getMaxStackSize() > 36) bad.add("does not fit into a bag: " + name(t.getQuest()) + " " + t.getMaxProgress() + " " + s);
            else todo.add(t);
        }
        srv(p -> todo.stream().map(Task::getQuest).distinct().forEach(q -> forget(p, q)));
        for (int round = 0; round < 2 && !todo.isEmpty(); round++) {
            List<ItemTask> left = new ArrayList<>();
            for (int at = 0; at < todo.size(); ) {
                List<ItemTask> now = new ArrayList<>(); List<ItemStack> bag = new ArrayList<>();
                while (at < todo.size()) {
                    ItemTask t = todo.get(at); ItemStack s = t.getItemStack(); long n = t.getMaxProgress();
                    if (bag.size() + (n + s.getMaxStackSize() - 1) / s.getMaxStackSize() > 36) break;
                    for (; n > 0; n -= s.getMaxStackSize()) bag.add(s.copyWithCount((int) Math.min(n, s.getMaxStackSize())));
                    now.add(t); at++;
                }
                srv(p -> { p.getInventory().clearContent(); for (int i = 0; i < bag.size(); i++) p.getInventory().setItem(i, bag.get(i)); });
                until(() -> server(p -> now.stream().allMatch(t -> Order.data(p).isCompleted(t))), 3500);
                for (ItemTask t : now) if (!server(p -> Order.data(p).isCompleted(t))) left.add(t);
            }
            todo.clear(); todo.addAll(left);
        }
        srv(p -> p.getInventory().clearContent());
        for (ItemTask t : todo) bad.add("holding it does not count: " + name(t.getQuest()) + " " + t.getItemStack() + " x" + t.getMaxProgress());
        sleep(1500);
        for (Quest q : quests) if (q.getTasks().stream().allMatch(t -> t instanceof ItemTask) && !q.getTasks().isEmpty() && !Order.done(q)) bad.add("all tasks done, the quest is not: " + name(q));
        bad.forEach(b -> log("QUEST " + b));
        check("every one of " + tasks.size() + " item tasks counts when its item is held; " + bad.size() + " problems", bad.isEmpty() && tasks.size() > 700);
    }
    static String name(Quest q) { return q.getCodeString() + " " + q.getChapter().getTitle().getString() + "/" + q.getTitle().getString(); }

    /** What this game really knows, for docs/progression-rework/tools/quest_audit.py. */
    static void registries() throws Exception {
        var j = new com.google.gson.JsonObject();
        srv(p -> {
            put(j, "item", BuiltInRegistries.ITEM.keySet().stream()); put(j, "block", BuiltInRegistries.BLOCK.keySet().stream());
            put(j, "living", BuiltInRegistries.ENTITY_TYPE.stream().filter(net.minecraft.world.entity.ai.attributes.DefaultAttributes::hasSupplier).map(BuiltInRegistries.ENTITY_TYPE::getKey));
            put(j, "entity", BuiltInRegistries.ENTITY_TYPE.keySet().stream());
            put(j, "dimension", p.server.levelKeys().stream().map(ResourceKey::location));
            put(j, "advancement", p.server.getAdvancements().getAllAdvancements().stream().map(a -> a.id()));
            put(j, "recipe", p.server.getRecipeManager().getRecipes().stream().map(r -> r.id()));
            put(j, "loot_table", p.server.reloadableRegistries().getKeys(Registries.LOOT_TABLE).stream());
            put(j, "item_tag", BuiltInRegistries.ITEM.getTags().filter(t -> t.getSecond().size() > 0).map(t -> t.getFirst().location()));
            put(j, "biome", p.registryAccess().registryOrThrow(Registries.BIOME).keySet().stream());
            put(j, "structure", p.registryAccess().registryOrThrow(Registries.STRUCTURE).keySet().stream());
        });
        Files.writeString(mc.gameDirectory.toPath().resolve("logs/registries.json"), j.toString());
        log("registries written, " + j.getAsJsonArray("recipe").size() + " recipes");
    }
    static void put(com.google.gson.JsonObject j, String key, Stream<ResourceLocation> ids) {
        var a = new com.google.gson.JsonArray();
        ids.map(ResourceLocation::toString).sorted().forEach(a::add);
        j.add(key, a);
    }

    // ------------------------------------------------------------------ 33: shift-click in the Crafting Terminal
    static BlockPos term, chest;
    static void press(int slot, ClickType how) { run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slot, 0, how, mc.player)); sleep(600); }
    static TreeMap<String, Integer> all(ServerPlayer p) {
        var m = new TreeMap<String, Integer>();
        var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null);
        for (int i = 0; i < h.getSlots(); i++) add(m, h.getStackInSlot(i));
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) add(m, p.getInventory().getItem(i));
        add(m, p.containerMenu.getCarried());
        if (p.containerMenu instanceof TerminalMenu t) t.gridItems().forEach(s -> add(m, s));
        for (ItemEntity e : p.serverLevel().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(20))) add(m, e.getItem());
        return m;
    }
    static void add(TreeMap<String, Integer> m, ItemStack s) { if (!s.isEmpty()) m.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(), s.getCount(), Integer::sum); }

    /** grid: nine cells "item*count" or "-". want and gone: the change of everything there is. The network has plenty of every ingredient. */
    static void craft(String what, String grid, String want, String leftInGrid) {
        srv(p -> {
            p.getInventory().clearContent();
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null);
            for (int i = 0; i < h.getSlots(); i++) h.extractItem(i, 64, false);
            var g = (TerminalMenu) p.containerMenu;
            String[] c = grid.split(" ");
            var kinds = new java.util.LinkedHashSet<String>();
            for (int i = 0; i < 9; i++) {
                String[] x = c[i].split("\\*");
                g.getSlot(i + 1).set(c[i].equals("-") ? ItemStack.EMPTY : item("minecraft:" + x[0], x.length > 1 ? Integer.parseInt(x[1]) : 1));
                if (!c[i].equals("-")) kinds.add(x[0]);
            }
            int at = 0;
            for (String k : kinds) for (int n = 0; n < 3; n++) h.insertItem(at++, item("minecraft:" + k, 64), false);
        });
        sleep(500);
        var before = server(V6Quests::all); var stored = server(V6Quests::inChest);
        press(0, ClickType.QUICK_MOVE);
        var after = server(V6Quests::all); var now = server(V6Quests::inChest);
        var diff = new TreeMap<String, Integer>(after);
        before.forEach((k, v) -> diff.merge(k, -v, Integer::sum));
        diff.values().removeIf(v -> v == 0);
        String left = server(p -> { var m = new TreeMap<String, Integer>(); ((TerminalMenu) p.containerMenu).gridItems().forEach(s -> add(m, s)); return m.toString(); });
        check("shift-click, " + what + ": " + diff + ", grid " + left, diff.toString().equals(want) && left.equals(leftInGrid));
        check("  the storage was not touched", now.equals(stored));
        check("  the client shows the same grid", client(() -> { var m = new TreeMap<String, Integer>(); for (int i = 1; i < 10; i++) add(m, mc.player.containerMenu.getSlot(i).getItem()); return m.toString(); }).equals(left));
    }
    static TreeMap<String, Integer> inChest(ServerPlayer p) { var m = new TreeMap<String, Integer>(); var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null); for (int i = 0; i < h.getSlots(); i++) add(m, h.getStackInSlot(i)); return m; }

    static void terminal() {
        clear();
        run(() -> ClientConfig.set(ClientConfig.TERMINALS, false));
        term = home.offset(0, 0, 2); chest = home.offset(1, 0, 2);
        srv(p -> { Terminals.block(p, term, "brassterminal:crafting_terminal"); Terminals.block(p, chest, "minecraft:chest"); });
        sleep(600);
        Terminals.use(term);
        check("the terminal's own screen is open", client(() -> mc.player.containerMenu instanceof TerminalMenu));
        craft("shaped, one of each", "oak_planks oak_planks - oak_planks oak_planks - - - -", "{crafting_table=1, oak_planks=-4}", "{}");
        craft("shaped, five of each", "oak_planks*5 oak_planks*5 - oak_planks*5 oak_planks*5 - - - -", "{crafting_table=5, oak_planks=-20}", "{}");
        craft("shaped, uneven cells", "oak_planks*7 oak_planks*2 - oak_planks*9 oak_planks*3 - - - -", "{crafting_table=2, oak_planks=-8}", "{oak_planks=13}");
        craft("several from one", "oak_log*3 - - - - - - - -", "{oak_log=-3, oak_planks=12}", "{}");
        craft("shapeless", "iron_ingot*4 flint*2 - - - - - - -", "{flint=-2, flint_and_steel=2, iron_ingot=-2}", "{iron_ingot=2}");
        craft("buckets come back", "milk_bucket milk_bucket milk_bucket sugar*2 egg*2 sugar*2 wheat*2 wheat*2 wheat*2", "{bucket=3, cake=1, egg=-1, milk_bucket=-3, sugar=-2, wheat=-3}", "{bucket=3, egg=1, sugar=2, wheat=3}");
        craft("bottles come back", "honey_bottle*2 honey_bottle*2 - honey_bottle*2 honey_bottle*2 - - - -", "{glass_bottle=8, honey_block=2, honey_bottle=-8}", "{glass_bottle=4}");
        craft("not enough for anything", "oak_planks oak_planks - oak_planks - - - - -", "{}", "{oak_planks=3}");
        shot("v6_terminal");
        // no room: vanilla drops what does not fit, nothing vanishes
        srv(p -> { for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new ItemStack(Items.COBBLESTONE, 64)); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); p.containerMenu.getSlot(1).set(new ItemStack(Items.OAK_LOG, 2)); });
        sleep(400);
        var before = server(V6Quests::all);
        press(0, ClickType.QUICK_MOVE);
        check("a full bag: nothing happens", server(V6Quests::all).equals(before));
        // one click keeps its refill
        srv(p -> { p.getInventory().clearContent(); for (int i = 1; i < 10; i++) p.containerMenu.getSlot(i).set(ItemStack.EMPTY); for (int i : new int[]{1, 2, 4, 5}) p.containerMenu.getSlot(i).set(new ItemStack(Items.OAK_PLANKS));
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, chest, null); for (int i = 0; i < h.getSlots(); i++) h.extractItem(i, 64, false); h.insertItem(0, new ItemStack(Items.OAK_PLANKS, 64), false); });
        sleep(400);
        press(0, ClickType.PICKUP);
        check("one click makes one and lays the grid out again: " + server(V6Quests::inChest), server(p -> p.containerMenu.getCarried().is(Items.CRAFTING_TABLE) && p.containerMenu.getCarried().getCount() == 1) && server(V6Quests::inChest).toString().equals("{oak_planks=60}"));
        press(0, ClickType.QUICK_MOVE);
        check("a shift-click after it makes the one that lies there: " + server(V6Quests::all), server(V6Quests::inChest).toString().equals("{oak_planks=60}") && server(V6Quests::all).get("crafting_table") == 2);
        // a second player at the same block
        srv(p -> {
            var be = (MenuProvider) p.level().getBlockEntity(term);
            var other = LootBags.join(p.server, "Friend"); other.moveTo(p.position()); other.getInventory().clearContent();
            var b = (TerminalMenu) be.createMenu(77, other.getInventory(), other);
            other.containerMenu = b;
            for (int i : new int[]{1, 2, 4, 5}) p.containerMenu.getSlot(i).set(new ItemStack(Items.OAK_PLANKS, 3));
            var was = all(p);
            check("both see the result", p.containerMenu.getSlot(0).getItem().is(Items.CRAFTING_TABLE) && b.getSlot(0).mayPickup(other) && b.getSlot(0).getItem().is(Items.CRAFTING_TABLE));
            b.clicked(0, 0, ClickType.QUICK_MOVE, other);
            p.containerMenu.clicked(0, 0, ClickType.QUICK_MOVE, p);
            int theirs = other.getInventory().countItem(Items.CRAFTING_TABLE), mine = all(p).get("crafting_table") - was.get("crafting_table"), planks = was.get("oak_planks") - all(p).get("oak_planks");
            check("two players shift-click one grid: " + theirs + " and " + mine + ", planks used " + planks, theirs == 3 && mine == 0 && planks == 12);
            other.getInventory().clearContent(); other.containerMenu = other.inventoryMenu;
            p.server.getPlayerList().remove(other);
        });
        close();
        run(() -> ClientConfig.set(ClientConfig.TERMINALS, true));
    }

    // ------------------------------------------------------------------ 32: the real recipes, rolled by Create
    static void wash() {
        for (String id : new String[]{"gravel", "sand", "red_sand", "soul_sand", "immersiveengineering/crushed_raw_lead", "immersiveengineering/crushed_raw_silver", "immersiveengineering/crushed_raw_nickel", "immersiveengineering/crushed_raw_aluminum", "immersiveengineering/crushed_raw_uranium"}) srv(p -> {
            var r = p.server.getRecipeManager().byKey(ResourceLocation.parse("create:splashing/" + id)).orElse(null);
            if (r == null) { log("no recipe for washing " + id); return; }
            var got = new TreeMap<String, Integer>(); int runs = 100000;
            for (int i = 0; i < runs; i++) for (ItemStack s : ((ProcessingRecipe<?, ?>) r.value()).rollResults(p.getRandom())) add(got, s);
            log("WASH " + id + " x" + runs + " " + got);
            if (id.equals("gravel")) check("gravel gives nuggets often and ore rarely", Math.abs(got.get("iron_nugget") - 25000) < 700 && Math.abs(got.get("iron_ore") - 500) < 110 && Math.abs(got.get("flint") - 25000) < 700);
            if (id.equals("sand")) check("sand gives copper", Math.abs(got.get("copper_nugget") - 10000) < 500);
        });
    }

    // ------------------------------------------------------------------ 34: what may lie under the Basin
    static void heat() {
        String coal = "{Fuel:{Size:1,Items:[{Slot:0,id:\"minecraft:coal\",count:9}]},Heat:595,Burn:9000}", fed = "{fuelLevel:1,burnTimeRemaining:9000}";
        melt("a hot Firebox", "firebox:firebox" + coal, true);
        melt("a cold Firebox", "firebox:firebox", false);
        melt("a Blaze Burner that got no fuel", "create:blaze_burner[blaze=smouldering]", true);
        melt("a fed Blaze Burner", "create:blaze_burner[blaze=kindled]" + fed, true);
        melt("an empty burner", "create:blaze_burner[blaze=none]", false);
        melt("magma", "minecraft:magma_block", false);
        melt("a campfire", "minecraft:campfire", false);
        melt("nothing", "minecraft:stone", false);
        if (!item("createaddition:liquid_blaze_burner", 1).isEmpty()) melt("a Liquid Blaze Burner", "createaddition:liquid_blaze_burner[blaze=smouldering]", true);
        if (!item("create_thaumaturgy:ignis_burner", 1).isEmpty()) {
            melt("an Ignis Burner with Ignis", "create_thaumaturgy:ignis_burner{Burning:\"thaumaturge:ignis\",Left:9000f}", true);
            melt("an Ignis Burner without", "create_thaumaturgy:ignis_burner", false);
        }
        String brass = "minecraft:copper_ingot 1,create:zinc_ingot 1";
        mix("brass over an unfed burner", "create:blaze_burner[blaze=smouldering]", brass, "brass_ingot", false);
        mix("brass over a hot Firebox", "firebox:firebox" + coal, brass, "brass_ingot", false);
        mix("brass over a fed burner", "create:blaze_burner[blaze=kindled]" + fed, brass, "brass_ingot", true);
        clear();
    }
    /** What the recipe viewer says: both blocks lead to the six melting recipes, and the page shows them. */
    static void pages() {
        clear();
        until(() -> client(() -> dev.emi.emi.api.EmiApi.getRecipeManager() != null && !dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().isEmpty()), 90000);
        for (String id : new String[]{"firebox:firebox", "create:blaze_burner"}) {
            var uses = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipesByInput(dev.emi.emi.api.stack.EmiStack.of(item(id, 1))).stream().map(r -> String.valueOf(r.getId())).sorted().toList());
            var melts = uses.stream().filter(r -> r.contains("firebox/")).toList();
            log("EMI uses of " + id + ": " + uses.size() + ", melting " + melts);
            check("EMI: " + id + " is shown with the melting recipes", !melts.isEmpty());
        }
        var page = client(() -> dev.emi.emi.api.EmiApi.getRecipeManager().getRecipes().stream().filter(r -> String.valueOf(r.getId()).endsWith("firebox/copper")).findFirst().orElse(null));
        check("EMI has the page of the copper recipe", page != null);
        run(() -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        sleep(1500);
        if (page != null) { run(() -> dev.emi.emi.api.EmiApi.displayRecipe(page)); sleep(2000); shot("v6_emi_copper"); }
        run(() -> dev.emi.emi.api.EmiApi.displayRecipes(dev.emi.emi.api.stack.EmiStack.of(Items.COPPER_INGOT))); sleep(2000); shot("v6_emi_copper_ingot");
        close(); close();
    }
    static void melt(String what, String under, boolean want) { mix("copper over " + what, under, "minecraft:copper_ingot 1", "molten_copper", want); }

    /** A mixer that a motor turns, over a basin, over the block. */
    static void mix(String what, String under, String in, String out, boolean want) {
        clear();
        BlockPos b = home.offset(0, 0, 3);
        String at = " " + b.getX() + " %d " + b.getZ() + " ", side = " " + (b.getX() + 1) + " %d " + b.getZ() + " ";
        cmd("setblock" + at.formatted(b.getY()) + under);
        cmd("setblock" + at.formatted(b.getY() + 1) + "create:basin");
        cmd("setblock" + at.formatted(b.getY() + 3) + "create:mechanical_mixer");
        cmd("setblock" + side.formatted(b.getY() + 2) + "create:creative_motor[facing=up]{ScrollValue:128}");
        cmd("setblock" + side.formatted(b.getY() + 3) + "create:cogwheel[axis=y]");
        if (under.contains("Heat:")) {  // a Firebox burns while a fan blows at it
            cmd("setblock " + (b.getX() - 3) + " " + b.getY() + " " + b.getZ() + " create:creative_motor[facing=east]{ScrollValue:128}");
            cmd("setblock " + (b.getX() - 2) + " " + b.getY() + " " + b.getZ() + " create:encased_fan[facing=east]");
            log("the Firebox got hot: " + until(() -> server(p -> p.level().getBlockState(b).toString().contains("smouldering")), 10000));
        }
        sleep(1200);
        srv(p -> {
            var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, b.above(), null);

            for (String s : in.split(",")) { ItemStack rest = net.neoforged.neoforge.items.ItemHandlerHelper.insertItem(h, item(s.split(" ")[0], Integer.parseInt(s.split(" ")[1])), false); if (!rest.isEmpty()) log("basin did not take " + rest); }
        });
        boolean got = until(() -> server(p -> basin(p, b.above()).contains(out)), want ? 15000 : 6000);
        check(what + ": " + (got ? "made" : "not made") + ", below " + server(p -> p.level().getBlockState(b)) + ", basin " + server(p -> basin(p, b.above())), got == want);
        if (what.contains("got no fuel")) shot("v6_burner");
    }
    static String basin(ServerPlayer p, BlockPos at) {
        var s = new StringBuilder();
        var h = p.level().getCapability(Capabilities.ItemHandler.BLOCK, at, null);
        for (int i = 0; h != null && i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) s.append(h.getStackInSlot(i)).append(' ');
        var f = p.level().getCapability(Capabilities.FluidHandler.BLOCK, at, null);
        for (int i = 0; f != null && i < f.getTanks(); i++) if (!f.getFluidInTank(i).isEmpty()) s.append(BuiltInRegistries.FLUID.getKey(f.getFluidInTank(i).getFluid())).append(' ').append(f.getFluidInTank(i).getAmount()).append(' ');
        return s.toString();
    }
}
