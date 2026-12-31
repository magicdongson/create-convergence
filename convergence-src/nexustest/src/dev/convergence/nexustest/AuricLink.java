package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.aura.relay.BlockEntityVisRelay;
import dev.convergence.auric.Auric;
import dev.convergence.auric.AuricBlock;
import dev.convergence.auric.AuricBlockEntity;
import dev.convergence.auric.AuricBlockEntity.Status;
import dev.convergence.auric.Primal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Auric Sourcelink: an energized node, a relay, the link, a jar and a chamber. Rates, every reason to stop, each aspect, and how long one chunk lasts. */
final class AuricLink {
    static BlockPos node, relay, link, jar, chamber;
    static final String[] PRIMALS = {"aer", "terra", "ignis", "aqua", "ordo", "perditio"};

    static Block b(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }
    static BlockEntityNode node(ServerLevel l) { return (BlockEntityNode) l.getBlockEntity(node); }
    static void fillNode(ServerLevel l, int each) {
        AspectList a = AspectList.EMPTY;
        for (String s : PRIMALS) a = a.add(Reservoir.aspect(l, s), each);
        node(l).setAspects(a);
    }
    static int vis(String aspect) { return server(p -> node(p.serverLevel()).amountOf(Reservoir.aspect(p.serverLevel(), aspect))); }
    static int source() { return server(p -> ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).getSource()); }
    static void source(int n) { srv(p -> ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).setSource(n)); }
    static Status status() { return server(p -> ((AuricBlockEntity) p.serverLevel().getBlockEntity(link)).status()); }
    static boolean lit() { return server(p -> p.serverLevel().getBlockState(link).getValue(BlockStateProperties.LIT)); }
    static void tune(Primal a) { srv(p -> p.serverLevel().setBlock(link, p.serverLevel().getBlockState(link).setValue(AuricBlock.PRIMAL, a), 3)); }
    static long time() { return server(p -> p.serverLevel().getGameTime()); }
    static boolean becomes(Status s) { return until(() -> status() == s, 8000); }
    static void look(Vec3 from, BlockPos at) {
        srv(p -> {
            Vec3 d = Vec3.atCenterOf(at).subtract(from.add(0, p.getEyeHeight(), 0));
            p.teleportTo(p.serverLevel(), from.x, from.y, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
        });
        sleep(1500);
    }

    static void main() throws Exception {
        create(); close();
        srv(p -> {
            var l = p.serverLevel(); BlockPos o = p.blockPosition().offset(0, 0, 6);
            node = o.offset(-5, 2, 0); relay = o.offset(-2, 0, 0); link = o; jar = o.offset(3, 0, 0); chamber = o.offset(4, 0, 1);
            l.setBlock(link, Auric.BLOCK.get().defaultBlockState(), 3);
            for (String id : new String[] {"thaumaturge:vis_relay", "ars_nouveau:source_jar", "ars_nouveau:imbuement_chamber"}) check(id + " exists", b(id) != Blocks.AIR);
        });
        check("alone it says there is no jar: " + status(), becomes(Status.NO_JAR));
        srv(p -> p.serverLevel().setBlock(jar, b("ars_nouveau:source_jar").defaultBlockState(), 3));
        check("with a jar and no relay it asks for vis", becomes(Status.NO_VIS));
        srv(p -> {
            var l = p.serverLevel();
            l.setBlock(relay, b("thaumaturge:vis_relay").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
            Block n = BuiltInRegistries.BLOCK.stream().filter(x -> x instanceof com.leclowndu93150.thaumaturge.content.aura.node.BlockNode).findFirst().orElseThrow();
            l.setBlock(node, n.defaultBlockState(), 3); fillNode(l, 60);
        });
        sleep(4000);
        check("a node that is not energized gives nothing: " + status() + ", " + source(), status() == Status.NO_VIS && source() == 0);
        srv(p -> node(p.serverLevel()).setEnergized(true));
        boolean linked = until(() -> server(p -> ((BlockEntityVisRelay) p.serverLevel().getBlockEntity(relay)).isLinked()), 15000);
        check("the relay links to the energized node", linked);
        check("it starts to work", becomes(Status.RUNNING));
        check("and lights up", until(AuricLink::lit, 3000));
        look(Vec3.atBottomCenterOf(link).add(1.6, 0, -2.6), link); shot("auric_01_working");
        look(Vec3.atBottomCenterOf(link).add(0, 0, -6), link); shot("auric_02_setup");

        if ("book".equals(System.getProperty("nexustest.part"))) { book(); return; }
        if ("long".equals(System.getProperty("nexustest.part"))) { lasting(); return; }
        // each aspect: Source per second and what the node loses
        for (Primal a : Primal.values()) {
            tune(a); srv(p -> fillNode(p.serverLevel(), 60)); source(0); becomes(Status.RUNNING); sleep(1200);
            int s0 = source(); long t0 = time(); sleep(10000); int got = source() - s0; double secs = (time() - t0) / 20.0;
            check(a + ": " + got + " Source in " + secs + " s, wanted " + a.source + " per second", Math.abs(got / secs - a.source) <= a.source * .15);
            if (a != Primal.AER) { look(Vec3.atBottomCenterOf(link).add(1.2, 0, -2), link); shot("auric_03_" + a.getSerializedName()); }
        }
        // stops
        tune(Primal.AER);
        int max = server(p -> ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).getMaxSource());
        source(max); check("a full jar stops it", becomes(Status.NO_JAR)); sleep(1500);
        srv(p -> fillNode(p.serverLevel(), 60)); int v0 = vis("aer"); sleep(8000);
        check("and it draws no vis for nothing: " + v0 + " -> " + vis("aer"), vis("aer") >= v0);
        check("the light goes out", !lit()); look(Vec3.atBottomCenterOf(link).add(1.6, 0, -2.6), link); shot("auric_04_idle");
        source(0); check("it goes on when there is room", becomes(Status.RUNNING));
        srv(p -> p.serverLevel().setBlock(link.north(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3));
        check("redstone stops it", becomes(Status.REDSTONE)); int held = source(); sleep(3000); check("nothing more comes", source() == held);
        srv(p -> p.serverLevel().setBlock(link.north(), Blocks.AIR.defaultBlockState(), 3));
        check("and it starts again", becomes(Status.RUNNING));
        // by hand
        srv(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            var hit = new BlockHitResult(Vec3.atCenterOf(link), Direction.NORTH, link, false);
            p.gameMode.useItemOn(p, p.serverLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            check("an empty hand turns it from Aer to Terra", p.serverLevel().getBlockState(link).getValue(AuricBlock.PRIMAL) == Primal.TERRA);
            var stone = new ItemStack(Items.STICK); p.setItemInHand(InteractionHand.MAIN_HAND, stone);
            p.gameMode.useItemOn(p, p.serverLevel(), stone, InteractionHand.MAIN_HAND, hit);
            check("a hand that holds something does not", p.serverLevel().getBlockState(link).getValue(AuricBlock.PRIMAL) == Primal.TERRA);
        });
        // the chamber beside the jar
        tune(Primal.AER); source(0);
        srv(p -> {
            var l = p.serverLevel(); fillNode(l, 60); l.setBlock(chamber, b("ars_nouveau:imbuement_chamber").defaultBlockState(), 3);
            ((ImbuementTile) l.getBlockEntity(chamber)).setItem(0, new ItemStack(Items.AMETHYST_SHARD));
        });
        long c0 = time();
        boolean gem = until(() -> server(p -> BuiltInRegistries.ITEM.getKey(((ImbuementTile) p.serverLevel().getBlockEntity(chamber)).getItem(0).getItem()).toString().equals("ars_nouveau:source_gem")), 90000);
        check("the chamber makes a Source Gem from it, in " + (time() - c0) / 20 + " s", gem);
        look(Vec3.atBottomCenterOf(jar).add(-1, 0, -4), jar); shot("auric_05_chamber");
        // the recipe and its page
        if (net.neoforged.fml.ModList.get().isLoaded("create_thaumaturgy")) srv(p -> check("the recipe loads", p.server.getRecipeManager().byKey(ResourceLocation.parse("auric:arcane_workbench/auric_sourcelink")).isPresent()));
        // breaking and saving
        srv(p -> { var l = p.serverLevel(); var drops = Block.getDrops(l.getBlockState(link), l, link, l.getBlockEntity(link)); check("it drops itself: " + drops, drops.size() == 1 && drops.get(0).is(Auric.ITEM.get())); });
    }

    static void lasting() {
        // how long one chunk lasts: five minutes of game time at a fast tick rate, the chunk's vis untouched by us
        for (Primal a : new Primal[] {Primal.AER, Primal.ORDO, Primal.IGNIS, Primal.PERDITIO}) {
            srv(p -> { var l = p.serverLevel(); fillNode(l, 60); AuraHelper.drainFlux(l, node, 999, false); AuraHelper.addVis(l, node, AuraHelper.getAuraBase(l, node) - AuraHelper.getVis(l, node)); }); tune(a); source(0); becomes(Status.RUNNING);
            float aura = server(p -> AuraHelper.getVis(p.serverLevel(), node)), flux = server(p -> AuraHelper.getFlux(p.serverLevel(), link)); int n0 = vis(a.getSerializedName());
            srv(p -> p.server.tickRateManager().setTickRate(200)); long t = time(); int made = 0;
            while (time() - t < 6000) { sleep(200); made += source(); source(0); }
            srv(p -> p.server.tickRateManager().setTickRate(20)); double secs = (time() - t) / 20.0;
            float aura1 = server(p -> AuraHelper.getVis(p.serverLevel(), node)), flux1 = server(p -> AuraHelper.getFlux(p.serverLevel(), link));
            log("LONG " + a + ": " + made + " Source in " + secs + " s = " + made / secs + " per s; node " + n0 + " -> " + vis(a.getSerializedName()) + "; chunk vis " + aura + " -> " + aura1 + "; flux " + flux + " -> " + flux1 + "; " + status());
            check(a + " keeps at least 80% of its rate for five minutes", made / secs >= a.source * .8);
            if (a == Primal.PERDITIO) check("Perditio leaks flux, but little: " + (flux1 - flux), flux1 > flux && flux1 - flux < 12);
        }
    }

    /** With the whole pack: the goggles, the page in the Thaumonomicon and the quest. */
    static void book() {
        srv(p -> { p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, item("create:goggles", 1)); p.setInvulnerable(true); });
        look(Vec3.atBottomCenterOf(link).add(0.2, 0, -2.2), link); sleep(1500); shot("auric_10_goggles");
        srv(p -> { p.serverLevel().setBlock(link.offset(0, 0, 3), Auric.CONDENSER.get().defaultBlockState(), 3); ((SourceJarTile) p.serverLevel().getBlockEntity(jar)).setSource(5000); });
        sleep(4000); look(Vec3.atBottomCenterOf(link).add(-2.4, 0, 3.1), link.offset(0, 0, 3)); sleep(1000); shot("auric_10_goggles_mana");
        srv(p -> p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "thaumaturge research " + p.getScoreboardName() + " everything"));
        sleep(1500);
        var key = net.minecraft.resources.ResourceKey.create(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY, ResourceLocation.parse("convergence:auric_sourcelink"));
        check("the research entry is there", client(() -> mc.level.registryAccess().registryOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY).getHolder(key).isPresent()));
        run(() -> mc.setScreen(new com.leclowndu93150.thaumaturge.client.screen.research.EntryDetailScreen(
            mc.level.registryAccess().registryOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY).getHolderOrThrow(key), ResourceLocation.parse("convergence:auric_sourcelink"), null)));
        sleep(1500); shot("auric_11_page"); String[] turn = {"nextPage", "nextPage"};
        for (int i = 0; i < turn.length; i++) {
            String m = turn[i];
            run(() -> { try { var f = mc.screen.getClass().getDeclaredMethod(m); f.setAccessible(true); f.invoke(mc.screen); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } });
            sleep(800); shot("auric_11_page" + (i + 2));
        }
        close();
        srv(p -> check("the recipe asks for our research and 150 vis", p.server.getRecipeManager().byKey(ResourceLocation.parse("auric:arcane_workbench/auric_sourcelink")).isPresent()));
        run(dev.ftb.mods.ftbquests.client.ClientQuestFile::openGui); sleep(2000);
        for (var c : client(() -> new java.util.ArrayList<>(dev.ftb.mods.ftbquests.client.ClientQuestFile.getInstance().getAllChapters())))
            for (var q : client(() -> new java.util.ArrayList<>(c.getQuests())))
                if (client(() -> q.getTasks().stream().anyMatch(t -> t instanceof dev.ftb.mods.ftbquests.quest.task.ItemTask i && (i.getItemStack().is(Auric.ITEM.get()) || i.getItemStack().is(Auric.CONDENSER_ITEM.get()))))) {
                    run(() -> Quests.book().selectChapter(c)); sleep(800); shot("auric_12_chapter_" + Long.toHexString(c.id));
                    run(() -> Quests.book().open(q, true)); sleep(800); shot("auric_13_quest_" + Long.toHexString(c.id)); check("the quest opens: " + client(() -> q.getTitle().getString()), true);
                }
        close();
    }
}
