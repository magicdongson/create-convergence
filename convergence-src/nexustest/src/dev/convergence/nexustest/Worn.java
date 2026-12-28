package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

/** Pictures of everything that is worn, from four sides in many poses. They have to be looked at. Part "armor": only that set, like diamond or none. */
final class Worn {
    static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    static final String[] POSES = {"stand", "sneak", "walk", "attack", "swim", "glide", "sit", "roll"};

    static Object get(Class<?> c, Object o, String f) { try { var x = c.getDeclaredField(f); x.setAccessible(true); return x.get(o); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    static void set(Class<?> c, Object o, String f, Object v) { try { var x = c.getDeclaredField(f); x.setAccessible(true); x.set(o, v); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }

    /** Two poses, four sides each. */
    static final class Stage extends Screen {
        final String[] poses;
        final Entity seat;
        Stage(String... poses) { super(Component.literal("stage")); this.poses = poses; seat = EntityType.PIG.create(mc.level); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void renderBackground(GuiGraphics g, int mx, int my, float t) { g.fill(0, 0, width, height, 0xFF6E7A86); }
        @Override public void render(GuiGraphics g, int mx, int my, float t) {
            super.render(g, mx, my, t);
            for (int r = 0; r < poses.length; r++) {
                g.drawString(font, poses[r], 4, r * height / poses.length + 4, -1);
                for (int c = 0; c < 4; c++) draw(g, poses[r], new float[]{180, 90, 0, 225}[c], width / 8 + c * width / 4, (r + 1) * height / poses.length - 22, height * 0.38f / poses.length * 1.1f);
            }
        }
        void draw(GuiGraphics g, String pose, float yaw, int x, int y, float scale) {
            LocalPlayer p = mc.player;
            Class<?> L = LivingEntity.class;
            float body = p.yBodyRot, head = p.yHeadRot, yr = p.getYRot(), xr = p.getXRot(), bo = p.yBodyRotO, ho = p.yHeadRotO, attack = p.attackAnim;
            Pose was = p.getPose();
            Object swim = get(L, p, "swimAmount"), swimO = get(L, p, "swimAmountO"), speed = get(p.walkAnimation.getClass(), p.walkAnimation, "speed"), at = get(p.walkAnimation.getClass(), p.walkAnimation, "position"), ticks = get(L, p, "fallFlyTicks");
            p.yBodyRot = p.yBodyRotO = yaw; p.yHeadRot = p.yHeadRotO = yaw + (pose.equals("attack") ? 40 : 0); p.setYRot(yaw); p.setXRot(pose.equals("walk") ? 35 : 0);
            boolean lying = pose.equals("swim") || pose.equals("glide");
            switch (pose) {
                case "sneak" -> { p.setPose(Pose.CROUCHING); set(LocalPlayer.class, p, "crouching", true); }
                case "walk" -> { set(p.walkAnimation.getClass(), p.walkAnimation, "speed", 1f); set(p.walkAnimation.getClass(), p.walkAnimation, "position", 2.4f); }
                case "attack" -> p.attackAnim = 0.45f;
                case "swim" -> { p.setPose(Pose.SWIMMING); set(L, p, "swimAmount", 1f); set(L, p, "swimAmountO", 1f); }
                case "glide" -> { p.setPose(Pose.FALL_FLYING); flag(p, true); set(L, p, "fallFlyTicks", 40); }
                case "sit" -> set(Entity.class, p, "vehicle", seat);
                default -> {}
            }
            try {
                var tilt = new Quaternionf().rotateZ((float) Math.PI).mul(new Quaternionf().rotateX(-0.12f));
                InventoryScreen.renderEntityInInventory(g, x, y - (lying ? 40 : 0), scale, new Vector3f(), tilt, null, p);
            } finally {
                p.yBodyRot = body; p.yBodyRotO = bo; p.yHeadRot = head; p.yHeadRotO = ho; p.setYRot(yr); p.setXRot(xr); p.attackAnim = attack; p.setPose(was); if (pose.equals("sneak")) set(LocalPlayer.class, p, "crouching", false);
                set(L, p, "swimAmount", swim); set(L, p, "swimAmountO", swimO); set(L, p, "fallFlyTicks", ticks);
                set(p.walkAnimation.getClass(), p.walkAnimation, "speed", speed); set(p.walkAnimation.getClass(), p.walkAnimation, "position", at);
                if (pose.equals("glide")) flag(p, false);
                if (pose.equals("sit")) set(Entity.class, p, "vehicle", null);
            }
        }
        static void flag(Entity p, boolean on) { try { var m = Entity.class.getDeclaredMethod("setSharedFlag", int.class, boolean.class); m.setAccessible(true); m.invoke(p, 7, on); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
    }

    static void look(String name, String... poses) {
        for (boolean after : new boolean[]{false, true}) { run(() -> dev.convergence.nexus.client.OnTheBack.on = after); shoot((after ? "after_" : "before_") + name, poses); }
    }
    static void shoot(String name, String... poses) {
        for (int i = 0; i < poses.length; i += 2) {
            String[] two = i + 1 < poses.length ? new String[]{poses[i], poses[i + 1]} : new String[]{poses[i]};
            run(() -> mc.setScreen(new Stage(two)));
            if (List.of(two).contains("roll")) {
                run(() -> { try { Class.forName("net.combat_roll.client.animation.AnimatablePlayer").getMethod("playRollAnimation", String.class, net.minecraft.world.phys.Vec3.class).invoke(mc.player, "combat_roll:roll", new net.minecraft.world.phys.Vec3(0, 0, 1)); } catch (ReflectiveOperationException e) { log("no roll " + e); } });
                sleep(200);
            } else sleep(250);
            shot(name + "_" + String.join("_", two));
        }
        run(() -> mc.setScreen(null));
    }

    static void slim(boolean slim) {
        run(() -> {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            var s = mc.player.getSkin();
            var skin = new PlayerSkin(net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/entity/player/" + (slim ? "slim/alex" : "wide/steve") + ".png"), null, null, null, slim ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, true);
            set(info.getClass(), info, "skinLookup", (java.util.function.Supplier<PlayerSkin>) () -> skin);
        });
    }

    static void armor(String... ids) { srv(p -> { for (int i = 0; i < 4; i++) p.setItemSlot(SLOTS[i], i < ids.length && !ids[i].isEmpty() ? item(ids[i], 1) : ItemStack.EMPTY); }); sleep(400); }

    static void bare() { srv(p -> { CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().values().forEach(s -> { for (int i = 0; i < s.getSlots(); i++) s.getStacks().setStackInSlot(i, ItemStack.EMPTY); })); com.mrcrayfish.backpacked.BackpackHelper.removeAllBackpacks(p); }); }

    /** Puts on as many of these as there are free slots for. @return what did not fit */
    static List<Item> wear(List<Item> want) {
        List<Item> left = new ArrayList<>();
        srv(p -> {
            var h = CuriosApi.getCuriosInventory(p).orElseThrow();
            next: for (Item i : want) {
                ItemStack s = new ItemStack(i);
                for (String slot : CuriosApi.getItemStackSlots(s, p).keySet()) {
                    var st = h.getStacksHandler(slot).orElse(null);
                    if (st == null) continue;
                    for (int k = 0; k < st.getSlots(); k++) if (st.getStacks().getStackInSlot(k).isEmpty()) { st.getStacks().setStackInSlot(k, s); continue next; }
                }
                left.add(i);
            }
        });
        sleep(700);
        return left;
    }

    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> { p.setInvulnerable(true); p.getInventory().clearContent();
            String[] bar = {"minecraft:diamond_sword", "minecraft:iron_axe", "minecraft:iron_pickaxe", "minecraft:iron_shovel", "", "", "minecraft:bow", "minecraft:trident", "minecraft:shield"};
            for (int i = 0; i < 9; i++) if (!bar[i].isEmpty()) p.getInventory().setItem(i, item(bar[i], 1)); }); // Weapon Master shows them on the body
        run(() -> mc.player.getInventory().selected = 4);
        List<Item> all = client(() -> { List<Item> l = new ArrayList<>(); for (Item i : BuiltInRegistries.ITEM) if (CuriosRendererRegistry.getRenderer(i).isPresent()) l.add(i); return l; });
        log("rendered curios " + all.size() + ": " + all.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).toList());
        check("there are curios with a look", !all.isEmpty());
        slim(false);
        String[] diamond = {"minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"};
        List<Item> left = all;
        // one of each renderer first, so that every kind is seen
        var kinds = new java.util.LinkedHashMap<Class<?>, Item>();
        client(() -> { for (Item i : all) kinds.putIfAbsent(CuriosRendererRegistry.getRenderer(i).get().getClass(), i); return 0; });
        left = new ArrayList<>(kinds.values());
        log("kinds " + kinds.entrySet().stream().map(e -> e.getKey().getSimpleName() + "=" + e.getValue()).toList());
        int n = 0;
        while (!left.isEmpty() && n < 6) {
            bare();
            armor();
            srv(p -> com.mrcrayfish.backpacked.BackpackHelper.setBackpackStack(p, item("backpacked:backpack", 1), 0));
            List<Item> after = wear(left);
            if (after.size() == left.size()) { log("no slot for " + after); break; }
            log("outfit " + n + ": " + left.stream().filter(i -> !after.contains(i)).toList());
            look("outfit" + n + "_bare", n == 0 ? POSES : new String[]{"stand", "sneak"});
            armor(diamond);
            look("outfit" + n + "_diamond", n == 0 ? POSES : new String[]{"stand", "sneak"});
            if (n == 0) { slim(true); look("outfit0_slim", "stand", "attack"); slim(false); }
            left = after;
            n++;
        }
        // the first outfit again under the mods' own armor
        bare();
        srv(p -> com.mrcrayfish.backpacked.BackpackHelper.setBackpackStack(p, item("backpacked:backpack", 1), 0));
        wear(new ArrayList<>(kinds.values()));
        for (var e : sets().entrySet()) { armor(e.getValue()); look("set_" + e.getKey(), "stand", "sneak"); }
        bare();
        armor();
    }

    /** One set of every mod's armor that has a chestplate with the name of its set. */
    static Map<String, String[]> sets() {
        var m = new java.util.LinkedHashMap<String, String[]>();
        for (Item i : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(i);
            if (id.getNamespace().equals("minecraft") || !id.getPath().endsWith("chestplate") || m.keySet().stream().anyMatch(k -> k.startsWith(id.getNamespace())) || m.size() >= 14) continue;
            String base = id.getPath().substring(0, id.getPath().length() - 10);
            String[] s = new String[4];
            String[] parts = {"helmet", "chestplate", "leggings", "boots"};
            for (int k = 0; k < 4; k++) s[k] = BuiltInRegistries.ITEM.containsKey(id.withPath(base + parts[k])) ? id.withPath(base + parts[k]).toString() : "";
            m.put(id.getNamespace(), s);
        }
        if (BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse("create:copper_backtank"))) m.put("backtank", new String[]{"create:copper_diving_helmet", "create:copper_backtank", "", "create:copper_diving_boots"});
        m.put("elytra", new String[]{"", "minecraft:elytra", "", ""});
        return m;
    }
}
