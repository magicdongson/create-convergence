package dev.convergence.nexus.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.convergence.nexus.Belt;
import dev.convergence.nexus.Nexus;
import dev.convergence.nexus.net.Net;
import java.util.List;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;

/** The extra hotbar slot and the wheel that chooses its tool. Tap the key for the tool that fits the block or mob in view, or to switch between hotbar and tool; hold it for the wheel. */
public final class BeltClient {
    public static final KeyMapping KEY = new KeyMapping("key.nexus.belt", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_0, "key.categories.nexus");
    private static final int TOOLS = Belt.Kind.values().length, HOLD = 4;
    /** The ring, in gui pixels from the middle of the screen. */
    private static final float INNER = 26, OUTER = 72;
    private static final int DEAD = 14;

    /** The tool the slot shows while the hotbar is in use. */
    private static int chosen;
    private static boolean down, wheel;
    private static int ticks, hover = -1;
    private static double lastX, lastY;

    private BeltClient() {}

    private static boolean on;

    static void init(IEventBus bus) {
        on = true;
        bus.addListener((RegisterGuiLayersEvent e) -> {
            e.registerAbove(VanillaGuiLayers.HOTBAR, Nexus.rl("tool_slot"), BeltClient::drawSlot);
            e.registerAboveAll(Nexus.rl("tool_wheel"), BeltClient::drawWheel);
        });
        NeoForge.EVENT_BUS.register(BeltClient.class);
    }

    // ---- choosing ----

    /** @return false if this server does not know the tool slot */
    public static boolean send(int n) {
        var con = Minecraft.getInstance().getConnection();
        if (con == null || !con.hasChannel(Net.Belt.TYPE)) return false;
        if (n >= 0) chosen = n;
        PacketDistributor.sendToServer(new Net.Belt(n));
        return true;
    }

    /** The server says what is selected. */
    public static void told(Player p, int n) {
        if (n >= 0 && n < TOOLS) chosen = n;
        Belt.put(p, n);
    }

    private static boolean has(Player p, int n) { return !Belt.get(p, n).isEmpty(); }

    /** The next slot with a tool in it, starting with n itself, or -1. */
    private static int next(Player p, int n, int way) {
        for (int i = 0; i < TOOLS; i++) {
            int k = Math.floorMod(n + i * way, TOOLS);
            if (has(p, k)) return k;
        }
        return -1;
    }

    /** The tool the slot stands for: the selected one, else the last chosen, else the first there is. */
    public static int current(Player p) { return Belt.active(p) ? Belt.selected(p) : next(p, chosen, 1); }

    public static boolean wheelOpen() { return wheel; }

    /** Scrolling reaches the tool slot behind the last place of the hotbar and before the first. @return true if that was all */
    public static boolean scrollPast(Inventory inv, double way) {
        Player p = inv.player;
        if (way == 0) return false;
        if (Belt.active(p)) {
            Belt.select(p, -1);
            inv.selected = way > 0 ? 8 : 0;
            return true;
        }
        int n = ClientConfig.get(ClientConfig.BELT_SCROLL) && inv.selected == (way > 0 ? 0 : 8) ? current(p) : -1;
        if (n < 0) return false;
        Belt.select(p, n);
        return Belt.active(p);
    }

    // ---- key and mouse ----

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (KEY.consumeClick()) pressed = true;
        Player p = mc.player;
        if (p == null || mc.screen != null || p.isSpectator() || !p.isAlive()) { down = false; close(false); return; }
        if (Belt.active(p) && has(p, Belt.selected(p))) chosen = Belt.selected(p);
        if (pressed && !down) { down = true; ticks = 0; }
        if (!down) return;
        if (KEY.isDown()) {
            if (++ticks >= HOLD && !wheel) open(p);
            return;
        }
        down = false;
        if (wheel) close(true);
        else tap(p);
    }

    /** Takes the weapon for the mob or the tool for the block under the crosshair. With that one in the hand already, or nothing there, the key goes between hotbar and tool. */
    private static void tap(Player p) {
        int fit = -1;
        if (ClientConfig.get(ClientConfig.BELT_PICK)) {
            if (mobInView(p) != null) fit = weapon(p);
            if (fit < 0) fit = toolFor(p, Minecraft.getInstance().hitResult);
        }
        if (fit >= 0 && fit != Belt.selected(p)) Belt.select(p, fit);
        else if (Belt.active(p)) Belt.select(p, -1);
        else if (current(p) >= 0) Belt.select(p, current(p));
        else p.displayClientMessage(Component.translatable("nexus.belt.none"), true);
    }

    /** How far away a mob may be, in blocks. Farther than the hand reaches: the weapon comes out before the fight. */
    private static final double SIGHT = 24;
    private static final Belt.Kind[] WEAPONS = {Belt.Kind.SWORD, Belt.Kind.AXE, Belt.Kind.KNIFE};

    /** The first weapon there is, or -1. */
    public static int weapon(Player p) {
        for (Belt.Kind k : WEAPONS) if (has(p, k.ordinal())) return k.ordinal();
        return -1;
    }

    /** The mob under the crosshair, or null. Grass does not hide it, walls do. The player's own mount and pets do not count. */
    public static LivingEntity mobInView(Player p) {
        Vec3 eye = p.getEyePosition(), way = p.getViewVector(1).scale(SIGHT);
        Vec3 end = p.level().clip(new ClipContext(eye, eye.add(way), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, eye, end, p.getBoundingBox().expandTowards(way).inflate(1), e -> fair(p, e), eye.distanceToSqr(end));
        return hit != null && hit.getEntity() instanceof LivingEntity l ? l : null;
    }

    private static boolean fair(Player p, Entity e) {
        return e instanceof LivingEntity l && !(e instanceof ArmorStand) && l.isAlive() && e.isPickable() && !e.isSpectator() && !e.isInvisibleTo(p) && !e.isPassengerOfSameVehicle(p)
                && !(e instanceof OwnableEntity o && p.getUUID().equals(o.getOwnerUUID()));
    }

    /** What breaks without a drop unless the tool has Silk Touch, and which no tool is quicker for. */
    private static final List<TagKey<Block>> FRAGILE = List.of(Tags.Blocks.GLASS_BLOCKS, Tags.Blocks.GLASS_PANES, BlockTags.ICE);

    /**
     * The best equipped tool for that block, or -1 if none is better than the bare hand. First whether it drops anything, then the speed
     * with Efficiency. For glass and ice Silk Touch decides, for ores of equal speed Fortune.
     */
    public static int toolFor(Player p, HitResult look) {
        if (!(look instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return -1;
        BlockState s = p.level().getBlockState(hit.getBlockPos());
        if (s.isAir() || s.getDestroySpeed(p.level(), hit.getBlockPos()) < 0) return -1;
        boolean fragile = FRAGILE.stream().anyMatch(s::is), ore = s.is(Tags.Blocks.ORES);
        int best = -1;
        double most = 0;
        for (int i = 0; i < TOOLS; i++) {
            ItemStack t = Belt.get(p, i);
            if (t.isEmpty()) continue;
            double speed = t.getDestroySpeed(s);
            boolean right = t.isCorrectToolForDrops(s), silk = fragile && level(p, t, Enchantments.SILK_TOUCH) > 0;
            if (s.requiresCorrectToolForDrops() ? !right && speed <= 1 : speed <= 1 && !silk) continue; // no better than the hand
            if (speed > 1) { int e = level(p, t, Enchantments.EFFICIENCY); if (e > 0) speed += e * e + 1; }
            double worth = speed + (right || !s.requiresCorrectToolForDrops() ? 1e6 : 0) + (silk ? 1e7 : 0) + (ore ? level(p, t, Enchantments.FORTUNE) * 1e-3 : 0);
            if (worth > most) { most = worth; best = i; }
        }
        return best;
    }

    private static int level(Player p, ItemStack s, ResourceKey<Enchantment> e) {
        return p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(e).map(s::getEnchantmentLevel).orElse(0);
    }

    private static void open(Player p) {
        if (current(p) < 0) return;
        Minecraft mc = Minecraft.getInstance();
        wheel = true;
        hover = next(p, current(p), 1);
        mc.mouseHandler.releaseMouse();
        lastX = mc.mouseHandler.xpos();
        lastY = mc.mouseHandler.ypos();
    }

    private static void close(boolean pick) {
        if (!wheel) return;
        wheel = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) mc.mouseHandler.grabMouse();
        if (pick && mc.player != null && has(mc.player, hover)) Belt.select(mc.player, hover);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void scroll(InputEvent.MouseScrollingEvent e) {
        Player p = Minecraft.getInstance().player;
        if (p == null || !down && !KEY.isDown() || e.getScrollDeltaY() == 0) return;
        e.setCanceled(true);
        down = true; // the next tick may not have seen the key yet
        if (!wheel) open(p);
        int way = e.getScrollDeltaY() > 0 ? -1 : 1;
        if (wheel) hover = next(p, hover + way, way);
    }

    /** A click on the wheel takes the tool at once; the hand does not swing. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void click(InputEvent.MouseButton.Pre e) {
        if (!wheel || e.getAction() != InputConstants.PRESS) return;
        e.setCanceled(true);
        down = false;
        close(e.getButton() == InputConstants.MOUSE_BUTTON_LEFT);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        wheel = down = false;
        chosen = 0;
    }

    // ---- drawing ----

    private static final ResourceLocation LEFT = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_left"), RIGHT = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_right"),
            FRAME = ResourceLocation.withDefaultNamespace("hud/hotbar_selection");

    private static boolean hidden(Minecraft mc) { return mc.player == null || mc.options.hideGui || mc.player.isSpectator(); }

    /** The sword that fills up stands between the hotbar and the slot. */
    private static int bar() { return Minecraft.getInstance().options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? 22 : 0; }

    /** How much room the tool slot and the attack indicator take beside the hotbar, for the mods that draw there. */
    public static int taken(boolean rightSide) {
        Minecraft mc = Minecraft.getInstance();
        if (hidden(mc) || rightSide != (mc.player.getMainArm() == HumanoidArm.RIGHT)) return 0;
        return bar() + (!on || current(mc.player) < 0 ? 0 : SLOT_W);
    }

    private static final int SLOT_W = 29;

    /** Across the hotbar from the offhand, with the game's own sprites, so resource packs restyle it too. */
    private static void drawSlot(GuiGraphics g, DeltaTracker time) {
        Minecraft mc = Minecraft.getInstance();
        if (hidden(mc)) return;
        Player p = mc.player;
        int n = current(p);
        if (n < 0) return;
        boolean right = p.getMainArm() == HumanoidArm.RIGHT;
        int bar = bar();
        int middle = g.guiWidth() / 2, y = g.guiHeight() - 23;
        int x = right ? middle + 91 + bar : middle - 91 - 29 - bar, ix = right ? x + 10 : x + 3;
        RenderSystem.enableBlend();
        g.blitSprite(right ? RIGHT : LEFT, x, y, 29, 24);
        if (Belt.active(p)) g.blitSprite(FRAME, ix - 4, y, 24, 23);
        ItemStack s = Belt.get(p, n);
        if (s.isEmpty()) icon(g, n, ix, y + 4, 0.8f);
        else {
            g.renderItem(p, s, ix, y + 4, 0);
            g.renderItemDecorations(mc.font, s, ix, y + 4);
        }
    }

    /** The outline an empty slot has in the inventory. */
    private static void icon(GuiGraphics g, int n, int x, int y, float alpha) {
        g.setColor(1, 1, 1, alpha);
        RenderSystem.enableBlend();
        g.blit(Nexus.rl("textures/slot/" + Belt.SLOT.substring("nexus_".length()) + Belt.Kind.values()[n].id + ".png"), x, y, 0, 0, 16, 16, 16, 16);
        g.setColor(1, 1, 1, 1);
    }

    private static void drawWheel(GuiGraphics g, DeltaTracker time) {
        Minecraft mc = Minecraft.getInstance();
        if (!wheel || hidden(mc)) return;
        Player p = mc.player;
        float cx = g.guiWidth() / 2f, cy = g.guiHeight() / 2f;
        double mx = mc.mouseHandler.xpos(), my = mc.mouseHandler.ypos();
        if (mx != lastX || my != lastY) { // else the scroll wheel decides
            lastX = mx;
            lastY = my;
            double dx = mx * g.guiWidth() / mc.getWindow().getScreenWidth() - cx, dy = my * g.guiHeight() / mc.getWindow().getScreenHeight() - cy;
            int at = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dy)) * TOOLS / 360), TOOLS);
            if (dx * dx + dy * dy > DEAD * DEAD && has(p, at)) hover = at;
        }
        g.flush();
        for (int i = 0; i < TOOLS; i++) {
            boolean on = i == hover;
            segment(g, cx, cy, i, INNER, OUTER + (on ? 4 : 0), on ? 0xB0000000 | Ui.accent() & 0xFFFFFF : has(p, i) ? 0xA0141416 : 0x60141416);
            segment(g, cx, cy, i, INNER, INNER + 1.5f, on ? 0xFFFFFFFF : 0x80000000 | Ui.accent() & 0xFFFFFF);
        }
        for (int i = 0; i < TOOLS; i++) {
            double a = Math.PI * 2 * i / TOOLS, r = (INNER + OUTER) / 2 + (i == hover ? 2 : 0);
            int x = (int) Math.round(cx + Math.sin(a) * r) - 8, y = (int) Math.round(cy - Math.cos(a) * r) - 8;
            ItemStack s = Belt.get(p, i);
            if (s.isEmpty()) icon(g, i, x, y, 0.7f);
            else {
                g.renderItem(p, s, x, y, i);
                g.renderItemDecorations(mc.font, s, x, y);
            }
        }
        if (!has(p, hover)) return;
        Component name = Belt.get(p, hover).getHoverName();
        int w = mc.font.width(name), x = Math.round(cx) - w / 2, y = Math.round(cy - OUTER) - 20;
        g.fill(x - 4, y - 3, x + w + 4, y + 11, 0xA0141416);
        g.drawString(mc.font, name, x, y, 0xFFFFFFFF);
    }

    private static void segment(GuiGraphics g, float cx, float cy, int n, float in, float out, int argb) {
        final int steps = 12;
        double gap = 0.02, from = Math.PI * 2 * (n - 0.5) / TOOLS + gap, to = Math.PI * 2 * (n + 0.5) / TOOLS - gap;
        var pose = g.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= steps; i++) {
            double a = from + (to - from) * i / steps;
            float sin = (float) Math.sin(a), cos = (float) Math.cos(a);
            b.addVertex(pose, cx + sin * in, cy - cos * in, 0).setColor(argb);
            b.addVertex(pose, cx + sin * out, cy - cos * out, 0).setColor(argb);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
    }
}
