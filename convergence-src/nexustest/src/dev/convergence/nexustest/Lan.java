package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.NexusMenu;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Two games: one hosts, the other plays on it over the network. They follow each other through files in -Dnexustest.sync. */
final class Lan {
    static final int PORT = 25599;
    static final Path SYNC = Path.of(System.getProperty("nexustest.sync", "."));

    static void say(String s) { try { Files.writeString(SYNC.resolve(s), "x"); } catch (Exception e) { throw new RuntimeException(e); } }
    static void hear(String s) {
        long end = System.currentTimeMillis() + 420000;
        while (!Files.exists(SYNC.resolve(s))) { if (System.currentTimeMillis() > end) throw new IllegalStateException("waited too long for " + s); sleep(200); }
    }

    static ServerPlayer guest() { return mc.getSingleplayerServer().getPlayerList().getPlayers().stream().filter(p -> !p.getUUID().equals(mc.player.getUUID())).findFirst().orElse(null); }
    static <T> T onServer(java.util.function.Supplier<T> s) { return mc.getSingleplayerServer().submit(s).join(); }

    static void host() {
        create();
        onServer(() -> { mc.getSingleplayerServer().setUsesAuthentication(false); return 0; });
        check("world opened to LAN", client(() -> mc.getSingleplayerServer().publishServer(GameType.SURVIVAL, true, PORT)));
        srv(p -> p.getInventory().add(new ItemStack(Items.EMERALD, 9)));
        say("hosting");
        hear("joined");
        sleep(2000);
        onServer(() -> {
            ServerPlayer g = guest();
            g.getInventory().clearContent();
            for (ItemStack s : new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.STONE, 33), item("backpacked:backpack", 1), item("ars_nouveau:ring_of_lesser_discount", 1)}) g.getInventory().add(s);
            g.giveExperienceLevels(30);
            return 0;
        });
        say("given");
        check("host opens its own Nexus", open());
        hear("equipped");
        check("server sees the guest's helmet", onServer(() -> guest().getInventory().getArmor(3).is(Items.DIAMOND_HELMET)));
        check("server sees the guest's ring", onServer(() -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(guest()).orElseThrow().isEquipped(item("ars_nouveau:ring_of_lesser_discount", 1).getItem())));
        check("server sees the cobblestone in the guest's backpack", onServer(() -> smenu(guest()).slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.COBBLESTONE))));
        check("the host's own items are untouched", server(p -> p.getInventory().countItem(Items.EMERALD)) == 9);
        // the server changes the guest's slots while the guest has the screen open
        onServer(() -> { guest().getInventory().add(new ItemStack(Items.GOLD_INGOT, 3)); smenu(guest()).slotsOf("backpack/0").stream().filter(s -> s.isActive() && !s.hasItem()).findFirst().orElseThrow().set(new ItemStack(Items.REDSTONE, 11)); return 0; });
        say("changed");
        hear("seen");
        // hoster takes the backpack off the guest: the page must disappear there
        onServer(() -> { NexusMenu m = smenu(guest()); Slot s = m.slotsOf(NexusMenu.G_PACK_EQUIP).get(0); ItemStack b = s.getItem().copy(); s.set(ItemStack.EMPTY); guest().getInventory().add(b); return 0; });
        say("unequipped");
        hear("left");
        close();
    }

    static void join() {
        hear("hosting");
        run(() -> ConnectScreen.startConnecting(new TitleScreen(), mc, new ServerAddress("127.0.0.1", PORT), new ServerData("lan", "127.0.0.1:" + PORT, ServerData.Type.OTHER), false, null));
        inWorld("joined over the network");
        say("joined");
        hear("given");
        sleep(800);
        check("guest opens Nexus on the server", open());
        quick(find(Items.DIAMOND_HELMET));
        quick(find(item("ars_nouveau:ring_of_lesser_discount", 1).getItem()));
        quick(find(pack()));
        sleep(500);
        check("backpack page over the network", tab("backpack/0"));
        quick(find(Items.COBBLESTONE));
        check("guest sees cobblestone in it", client(() -> menu().slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.COBBLESTONE))));
        shot("80_guest");
        say("equipped");
        hear("changed");
        sleep(800);
        check("guest sees items the server added", find(Items.GOLD_INGOT) >= 0 && client(() -> menu().slotsOf("backpack/0").stream().anyMatch(s -> s.getItem().is(Items.REDSTONE))));
        say("seen");
        hear("unequipped");
        sleep(800);
        check("the page goes away when the backpack does", start("backpack/0") < 0);
        shot("81_guest_after");
        close();
        say("left");
    }

    // ---- a dedicated server, driven through its console by the script that started it ----

    static int asked;
    /** Runs console commands on the server and returns what it printed. */
    static String console(String... lines) {
        String n = String.format("%03d", asked++);
        try { Files.writeString(SYNC.resolve("tmp-" + n), String.join("\n", lines)); Files.move(SYNC.resolve("tmp-" + n), SYNC.resolve("cmd-" + n)); hear("ok-" + n); return Files.readString(SYNC.resolve("ok-" + n)); }
        catch (java.io.IOException e) { throw new RuntimeException(e); }
    }
    static boolean has(String slot, String item) { return console("execute if items entity Guest " + slot + " " + item).contains("passed"); }
    static int port = PORT;
    /** From now on connects through a relay that holds everything back, like a server far away. */
    static void far(int ms) {
        try {
            var in = new java.net.ServerSocket(0, 5, java.net.InetAddress.getByName("127.0.0.1"));
            port = in.getLocalPort();
            Thread t = new Thread(() -> { try { while (true) { var c = in.accept(); var s = new java.net.Socket("127.0.0.1", PORT); c.setTcpNoDelay(true); s.setTcpNoDelay(true); late(c, s, ms); late(s, c, ms); } } catch (java.io.IOException e) { log("relay ended " + e); } }, "relay");
            t.setDaemon(true);
            t.start();
        } catch (java.io.IOException e) { throw new RuntimeException(e); }
    }
    private static void late(java.net.Socket from, java.net.Socket to, int ms) {
        record Part(long at, byte[] data) {}
        var q = new java.util.concurrent.LinkedBlockingQueue<Part>();
        Thread r = new Thread(() -> { try { byte[] b = new byte[65536]; int n; while ((n = from.getInputStream().read(b)) >= 0) q.add(new Part(System.nanoTime() + ms * 1_000_000L, java.util.Arrays.copyOf(b, n))); } catch (java.io.IOException e) { /* closed */ } q.add(new Part(System.nanoTime(), null)); }, "relay in");
        Thread w = new Thread(() -> { try { while (true) { Part p = q.take(); long wait = p.at() - System.nanoTime(); if (wait > 0) Thread.sleep(wait / 1_000_000L, (int) (wait % 1_000_000L)); if (p.data() == null) break; to.getOutputStream().write(p.data()); } to.close(); } catch (Exception e) { /* closed */ } }, "relay out");
        r.setDaemon(true); w.setDaemon(true); r.start(); w.start();
    }
    static void connect(String what) {
        run(() -> ConnectScreen.startConnecting(new TitleScreen(), mc, new ServerAddress("127.0.0.1", port), new ServerData("ded", "127.0.0.1:" + port, ServerData.Type.OTHER), false, null));
        inWorld(what);
    }
    static void disconnect() {
        run(() -> { mc.level.disconnect(); mc.disconnect(new net.minecraft.client.gui.screens.GenericMessageScreen(net.minecraft.network.chat.Component.empty())); mc.setScreen(new TitleScreen()); });
        sleep(2500);
    }

    /** A Crafting Terminal and a vault, with a server that is another program. */
    static void terminal() {
        console("gamemode survival Guest", "tp Guest 0.5 -60 0.5 0 20", "fill -4 -60 -4 4 -57 4 air", "setblock 0 -60 2 brassterminal:crafting_terminal", "setblock 1 -60 2 create:item_vault", "setblock -1 -60 2 minecraft:chest",
                "item replace block -1 -60 2 container.0 with minecraft:oak_planks 40", "item replace entity Guest inventory.0 with minecraft:cobblestone 20");
        sleep(1500);
        run(() -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(0.5, -59.5, 2), net.minecraft.core.Direction.NORTH, new net.minecraft.core.BlockPos(0, -60, 2), false)));
        check("the terminal opens on a server", until(() -> nexus() != null && nexus().currentPage().id.equals(NexusMenu.G_TERMINAL), 5000));
        if (nexus() == null) return;
        sleep(1200);
        quick(NexusMenu.MAIN); sleep(500);
        check("shift-click stores on a server", !has("container.*", "minecraft:cobblestone"));
        run(() -> dev.convergence.terminal.TerminalMenu.shownHere.sendFill(net.minecraft.resources.ResourceLocation.parse("minecraft:crafting_table"), false)); sleep(900);
        int g = start(NexusMenu.G_TERMINAL_CRAFT);
        check("a recipe is laid out on a server", client(() -> menu().slots.get(g).getItem().is(Items.CRAFTING_TABLE)));
        quick(g); sleep(1200);
        check("crafting on a server", has("container.*", "minecraft:crafting_table"));
        shot("92_dedicated_terminal");
        close();
        console("clear Guest", "item replace block 1 -60 2 container.0 with minecraft:cobblestone 5", "setblock 0 -60 2 air");
        run(() -> { if (mc.screen != null) mc.screen.onClose(); });
        console("clear Guest", "kill @e[type=item]");
    }

    private static int seen(String type) { int n = 0; for (var e : mc.level.entitiesForRendering()) if (Zebra.id(e).equals(type)) n++; return n; }

    static void dedicated() {
        hear("hosting");
        connect("joined the dedicated server");
        console("execute at Guest run summon naturalist:zebra ~3 ~1 ~", "execute at Guest run summon minecraft:donkey ~-3 ~1 ~");
        check("a zebra on a server is the breed", until(() -> seen("icys-better-horses:zebra_horse") == 1 && seen("naturalist:zebra") == 0, 6000));
        log("donkeys: " + client(() -> { var l = new java.util.TreeSet<String>(); for (var e : mc.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.animal.horse.AbstractHorse) l.add(Zebra.id(e)); return l; }));
        console("kill @e[type=icys-better-horses:zebra_horse]");
        console("clear Guest");
        if (net.neoforged.fml.ModList.get().isLoaded("brassterminal")) terminal();
        console("clear Guest", "give Guest minecraft:diamond_helmet", "give Guest minecraft:cobblestone 64", "give Guest backpacked:backpack", "give Guest ars_nouveau:ring_of_lesser_discount",
                "give Guest legendarysurvivaloverhaul:healing_herbs 3", "xp add Guest 40 levels");
        check("Nexus opens", open());
        quick(find(Items.DIAMOND_HELMET));
        quick(find(item("ars_nouveau:ring_of_lesser_discount", 1).getItem()));
        quick(find(pack()));
        sleep(700);
        check("the server has the helmet", has("armor.head", "minecraft:diamond_helmet"));
        check("the ring left the inventory", !has("container.*", "ars_nouveau:ring_of_lesser_discount"));
        check("backpack page", tab("backpack/0"));
        quick(find(Items.COBBLESTONE));
        sleep(500);
        check("the cobblestone left the inventory", !has("container.*", "minecraft:cobblestone"));
        console("give Guest minecraft:gold_ingot 3");
        check("items the server gives appear", find(Items.GOLD_INGOT) >= 0);
        shot("90_dedicated");
        check("the server's tool slots arrive", client(() -> menu().group(NexusMenu.G_TOOLS) != null && menu().group(NexusMenu.G_TOOLS).size() == 7));
        console("give Guest minecraft:compass", "give Guest legendarysurvivaloverhaul:thermometer", "give Guest minecraft:map");
        // the backpack page is open, so a shift-click puts things in the backpack
        quick(find(Items.COMPASS));
        sleep(500);
        check("with the backpack open a tool goes into the backpack", !has("container.*", "minecraft:compass") && client(() -> menu().slots.stream().anyMatch(q -> q.getItem().is(Items.COMPASS))));
        console("give Guest ars_nouveau:worn_notebook", "give Guest minecraft:shield");
        check("books tab on a server", tab("books")); sleep(300);
        var notebook = item("ars_nouveau:worn_notebook", 1);
        quick(find(notebook.getItem())); quick(find(Items.SHIELD)); sleep(700);
        check("the server put the book in its slot", !has("container.*", "ars_nouveau:worn_notebook"));
        check("the shield stays out of the offhand", !has("weapon.offhand", "minecraft:shield"));
        int books = start(NexusMenu.G_BOOKS);
        int place = client(() -> { for (int i = 0; i < menu().group(NexusMenu.G_BOOKS).size(); i++) if (menu().slots.get(books + i).getItem().is(notebook.getItem())) return i; return -1; });
        run(() -> dev.convergence.nexus.client.NexusClient.read(menu().containerId, place, notebook));
        check("the book opens on a server", until(() -> mc.screen != null && nexus() == null, 4000));
        for (int k = 0; k < 3 && client(() -> mc.screen != null); k++) { run(() -> mc.screen.keyPressed(256, 0, 0)); settle(); }
        run(dev.convergence.nexus.client.NexusClient::toggleProne); sleep(1500);
        check("lying down lasts on a server", client(() -> mc.player.getPose() == net.minecraft.world.entity.Pose.SWIMMING));
        run(dev.convergence.nexus.client.NexusClient::toggleProne); sleep(500);
        open();
        console("give Guest minecraft:compass");
        tab("accessories"); sleep(300);
        quick(find(Items.COMPASS)); quick(find(Items.MAP)); quick(find(item("legendarysurvivaloverhaul:thermometer", 1).getItem()));
        sleep(700);
        check("the server moved the tools", !has("container.*", "minecraft:compass") && !has("container.*", "minecraft:map") && !has("container.*", "legendarysurvivaloverhaul:thermometer"));
        check("equipped tools count", client(() -> dev.convergence.nexus.client.tools.ToolHud.has(dev.convergence.nexus.Tools.Tool.COMPASS) && dev.convergence.nexus.client.tools.ToolHud.has(dev.convergence.nexus.Tools.Tool.THERMOMETER)));
        tab("accessories"); sleep(300); shot("91_dedicated_tools");
        // skills
        log("points: " + console("skills points add Guest 50").trim());
        var c = com.tyzsskills.impl.client.cache.ClientCache.get();
        tab("skills");
        int sp = client(() -> c.METADATA.getSp());
        int owned = client(() -> c.SKILLS.getOwnedSkills().size());
        inPage(9, 60, 0); inPage(9, 60, 0);
        check("a server asks before a skill is bought", SkillAsk.asked() && client(() -> c.SKILLS.getOwnedSkills().size()) == owned);
        sleep(500); SkillAsk.tap(true);
        sleep(800);
        check("a skill is bought (" + sp + " points)", client(() -> c.SKILLS.getOwnedSkills().size()) == owned + 1);
        String bought = client(() -> c.SKILLS.getOwnedSkills().toString());
        int left = client(() -> c.METADATA.getSp());
        // healing
        var parts = sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum.values();
        console("damage Guest 5 minecraft:fall");
        sleep(500);
        int[] hurt = client(() -> java.util.stream.IntStream.range(0, parts.length).filter(i -> dev.convergence.nexus.module.SurvivalModule.hurt(mc.player, parts[i])).toArray());
        log("hurt parts " + java.util.Arrays.toString(hurt));
        if (!client(() -> mc.screen instanceof dev.convergence.nexus.client.NexusScreen)) open();
        var herbs = item("legendarysurvivaloverhaul:healing_herbs", 1).getItem();
        int slot = client(() -> { for (int i = 0; i < 36; i++) if (mc.player.getInventory().getItem(i).is(herbs)) return i; return -1; });
        if (hurt.length > 0) {
            var d = new net.minecraft.nbt.CompoundTag(); d.putInt("slot", slot); d.putIntArray("parts", new int[]{hurt[0]});
            run(() -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new dev.convergence.nexus.net.Net.Data(menu().containerId, "body_heal", NexusMenu.G_MAIN, d)));
            sleep(800);
            check("a wound is treated with one item", client(() -> mc.player.getInventory().countItem(herbs)) == 2);
        } else check("a fall hurts a body part", false);
        // back in after leaving
        close();
        disconnect();
        connect("joined again");
        check("Nexus opens again", open());
        check("the helmet is still worn", client(() -> mc.player.getInventory().getArmor(3).is(Items.DIAMOND_HELMET)));
        check("the ring is still worn", client(() -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(mc.player).orElseThrow().isEquipped(item("ars_nouveau:ring_of_lesser_discount", 1).getItem())));
        check("the backpack page is back", tab("backpack/0"));
        check("with the cobblestone", client(() -> menu().slotsOf("backpack/0").stream().mapToInt(s -> s.getItem().is(Items.COBBLESTONE) ? s.getItem().getCount() : 0).sum()) >= 64); // more when the test world is used again
        var c2 = com.tyzsskills.impl.client.cache.ClientCache.get();
        check("the skill is still owned", client(() -> c2.SKILLS.getOwnedSkills().toString()).equals(bought) && client(() -> c2.METADATA.getSp()) == left);
        shot("91_dedicated_again");
        close();
        say("left");
        sleep(1500);
    }

    /** The server does not have Nexus: everything must work as without the mod. */
    static void without() {
        hear("hosting");
        connect("joined a server without Nexus");
        console("clear Guest", "give Guest minecraft:diamond_helmet", "give Guest backpacked:backpack");
        run(() -> { var k = mc.options.keyInventory; net.minecraft.client.KeyMapping.click(k.getKey()); });
        check("the inventory key opens the normal inventory", until(() -> mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, 5000));
        shot("92_without");
        run(() -> mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, 36, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, mc.player));
        sleep(700);
        check("items can be moved in it", has("armor.head", "minecraft:diamond_helmet"));
        run(() -> mc.player.closeContainer());
        run(() -> mc.setScreen(Tree.make()));
        check("other mods' screens open as usual", until(() -> mc.screen instanceof com.tyzsskills.impl.client.screen.MainMenu, 3000));
        run(() -> mc.setScreen(null));
        sleep(500);
        say("left");
        sleep(1500);
    }
}
