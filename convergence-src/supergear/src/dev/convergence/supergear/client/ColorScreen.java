package dev.convergence.supergear.client;

import dev.convergence.supergear.GearColors;
import dev.convergence.supergear.Net;
import dev.convergence.supergear.SuperGear;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Colors of the worn Convergence armor: pick the pieces, pick the part, set the color. The player on the left shows it at once. */
public final class ColorScreen extends Screen {
    private static final int W = 306, H = 206, INK = 0xFF050506, LINE = 0xFF8A8378, DIM = 0xFF4D4943, HOT = 0xFFD9B56A, FILL = 0xF0121214, WELL = 0xFF070708, TEXT = 0xFFF3EAD8, SOFT = 0xFFA79F92;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PARTS = {"plate", "trim", "glow"}, BARS = {"hue", "saturation", "brightness"};
    private record Preset(String name, GearColors colors) {}
    private static final Preset[] PRESETS = {new Preset("convergence", GearColors.DEFAULT), new Preset("crimson", new GearColors(0xE4E0D8, 0x9A2430, 0xFFB03A)),
            new Preset("emerald", new GearColors(0x1F4A3A, 0xC9CED6, 0xB6FF4A)), new Preset("ember", new GearColors(0x241C1C, 0xB4532A, 0xFF6A1F)),
            new Preset("frost", new GearColors(0x9FB7CC, 0xEEF4FA, 0x59C8FF)), new Preset("royal", new GearColors(0x23408F, 0xE2B85C, 0xFFF0A8)),
            new Preset("amethyst", new GearColors(0x5B3A86, 0xC8B8DC, 0xFF6FE0)), new Preset("brass", new GearColors(0x6A4B32, 0xD0A050, 0x7CE8B0)),
            new Preset("void", new GearColors(0x101014, 0x4A4458, 0xA24BFF)), new Preset("rose", new GearColors(0xD79AA8, 0xFFF3EE, 0xFF5C8A))};

    private int left, top, part, bar = -1;
    private EquipmentSlot only;           // null: all worn pieces
    private final float[] hsv = new float[3];
    private final Map<EquipmentSlot, GearColors> unsent = new EnumMap<>(EquipmentSlot.class);
    private long sent;
    private EditBox hex;
    private boolean filling;
    private float angle = 25;
    private boolean turning;
    private long frame;

    private ColorScreen() { super(Component.translatable("supergear.colors.title")); }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setScreen(new ColorScreen());
    }

    @Override
    protected void init() {
        left = (width - W) / 2; top = (height - H) / 2;
        hex = new EditBox(font, left + 226, top + 121, 68, 14, Component.translatable("supergear.colors.hex"));
        hex.setMaxLength(7);
        hex.setFilter(s -> s.matches("#?[0-9a-fA-F]*"));
        hex.setResponder(s -> {
            String d = s.startsWith("#") ? s.substring(1) : s;
            if (filling || d.length() != 6) return;
            int rgb = Integer.parseInt(d, 16);
            toHsv(rgb); apply(rgb);
        });
        addRenderableWidget(hex);
        addRenderableWidget(new Flat(left + 226, top + 182, 68, 16, Component.translatable("gui.done"), b -> onClose()));
        pick();
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void removed() { send(); }
    @Override public void tick() { if (!unsent.isEmpty() && Util.getMillis() - sent > 150) send(); }

    // ------------------------------------------------------------ colors

    private ItemStack worn(EquipmentSlot slot) {
        LocalPlayer p = Minecraft.getInstance().player;
        ItemStack s = p == null ? ItemStack.EMPTY : p.getItemBySlot(slot);
        return SuperGearClient.isPiece(s) ? s : ItemStack.EMPTY;
    }
    private boolean any() { for (EquipmentSlot s : SLOTS) if (!worn(s).isEmpty()) return true; return false; }
    private boolean chosen(EquipmentSlot slot) { return (only == null || only == slot) && !worn(slot).isEmpty(); }

    /** The color of the picked part on the first picked piece. */
    private int current() {
        for (EquipmentSlot s : SLOTS) if (chosen(s)) return get(SuperGear.colors(worn(s)), part);
        return get(GearColors.DEFAULT, part);
    }
    private static int get(GearColors c, int part) { return part == 0 ? c.plate() : part == 1 ? c.trim() : c.glow(); }
    private static GearColors with(GearColors c, int part, int rgb) { return new GearColors(part == 0 ? rgb : c.plate(), part == 1 ? rgb : c.trim(), part == 2 ? rgb : c.glow()); }

    private void pick() {
        if (only != null && worn(only).isEmpty()) only = null;
        int rgb = current();
        toHsv(rgb); show(rgb);
    }
    private void show(int rgb) { filling = true; hex.setValue(String.format(Locale.ROOT, "#%06X", rgb)); filling = false; }

    private void apply(int rgb) { for (EquipmentSlot s : SLOTS) if (chosen(s)) set(s, with(SuperGear.colors(worn(s)), part, rgb)); }

    /** Shown at once on this side, sent to the server a few times a second at most. */
    private void set(EquipmentSlot slot, GearColors c) { worn(slot).set(SuperGear.COLORS.get(), c); unsent.put(slot, c); }

    private void send() {
        if (unsent.isEmpty()) return;
        if (Minecraft.getInstance().getConnection() != null) unsent.forEach(Net::color);
        unsent.clear(); sent = Util.getMillis();
    }

    private void toHsv(int rgb) {
        float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F, max = Math.max(r, Math.max(g, b)), d = max - Math.min(r, Math.min(g, b));
        if (d > 0) hsv[0] = Mth.positiveModulo((max == r ? (g - b) / d : max == g ? 2 + (b - r) / d : 4 + (r - g) / d) / 6, 1); // gray keeps the old hue
        hsv[1] = max == 0 ? hsv[1] : d / max; hsv[2] = max;
    }
    private static int rgb(float h, float s, float v) { return Mth.hsvToRgb(Math.min(h, .9999F), s, v) & 0xFFFFFF; }

    // ------------------------------------------------------------ places

    private int pieceX(int i) { return left + 104 + i * 39; }
    private int partX(int i) { return left + 104 + i * 65; }
    private int barY(int i) { return top + 78 + i * 14; }
    private static final int BAR = 118;
    private int barX() { return left + 176; }
    private int presetX(int i) { return left + 104 + i % 5 * 39; }
    private int presetY(int i) { return top + 149 + i / 5 * 15; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        setFocused(null);
        if (button != 0) return false;
        for (int i = 0; i < 5; i++) if (in(mx, my, pieceX(i), top + 24, 34, 24) && (i == 0 ? any() : !worn(SLOTS[i - 1]).isEmpty())) { only = i == 0 ? null : SLOTS[i - 1]; pick(); return click(); }
        for (int i = 0; i < 3; i++) if (in(mx, my, partX(i), top + 54, 60, 16)) { part = i; pick(); return click(); }
        for (int i = 0; i < 3; i++) if (any() && in(mx, my, barX() - 2, barY(i) - 1, BAR + 4, 13)) { bar = i; slide(mx); return true; }
        for (int i = 0; i < PRESETS.length; i++) if (any() && in(mx, my, presetX(i), presetY(i), 34, 12)) {
            for (EquipmentSlot s : SLOTS) if (chosen(s)) set(s, PRESETS[i].colors);
            pick(); return click();
        }
        if (in(mx, my, left + 10, top + 24, 84, 158)) { turning = true; return true; }
        return false;
    }
    private boolean click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (bar >= 0) { slide(mx); return true; }
        if (turning) { angle += (float) dx * 1.5F; return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }
    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (bar >= 0) send();
        bar = -1; turning = false;
        return super.mouseReleased(mx, my, button);
    }
    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (super.keyPressed(key, scan, mods)) return true;
        if (getFocused() != hex && minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        return false;
    }

    private void slide(double mx) {
        hsv[bar] = (float) Mth.clamp((mx - barX()) / (BAR - 1), 0, 1);
        int c = rgb(hsv[0], hsv[1], hsv[2]);
        show(c); apply(c);
    }

    // ------------------------------------------------------------ drawing

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        super.renderBackground(g, mx, my, partial);
        box(g, left, top, W, H, LINE, FILL);
        box(g, left + 10, top + 24, 84, 158, DIM, WELL);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        boolean any = any();
        text(g, title, left + 10, top + 10, W - 20, HOT, false);
        for (int i = 0; i < 5; i++) {
            ItemStack s = i == 0 ? ItemStack.EMPTY : worn(SLOTS[i - 1]);
            boolean on = any && (i == 0 ? only == null : only == SLOTS[i - 1]), can = i == 0 ? any : !s.isEmpty();
            int x = pieceX(i);
            box(g, x, top + 24, 34, 24, on ? HOT : can && in(mx, my, x, top + 24, 34, 24) ? LINE : DIM, can ? 0xFF1A1A1D : WELL);
            if (i == 0) text(g, Component.translatable("supergear.colors.all"), x + 3, top + 32, 28, on ? TEXT : SOFT, true);
            else if (can) g.renderItem(s, x + 9, top + 28);
            else g.fill(x + 13, top + 35, x + 21, top + 36, DIM);
        }
        for (int i = 0; i < 3; i++) {
            int x = partX(i), rgb = 0;
            for (EquipmentSlot s : SLOTS) if (chosen(s)) { rgb = get(SuperGear.colors(worn(s)), i); break; }
            if (!any) rgb = get(GearColors.DEFAULT, i);
            box(g, x, top + 54, 60, 16, part == i ? HOT : in(mx, my, x, top + 54, 60, 16) ? LINE : DIM, 0xFF1A1A1D);
            box(g, x + 3, top + 57, 10, 10, INK, 0xFF000000 | rgb);
            text(g, Component.translatable("supergear.colors." + PARTS[i]), x + 16, top + 58, 40, part == i ? TEXT : SOFT, false);
        }
        for (int i = 0; i < 3; i++) {
            int y = barY(i), x0 = barX();
            text(g, Component.translatable("supergear.colors." + BARS[i]), left + 104, y + 2, 66, SOFT, false);
            g.fill(x0 - 1, y - 1, x0 + BAR + 1, y + 11, INK);
            for (int x = 0; x < BAR; x++) {
                float f = x / (BAR - 1F);
                int c = i == 0 ? rgb(f, 1, 1) : i == 1 ? rgb(hsv[0], f, Math.max(hsv[2], .25F)) : rgb(hsv[0], hsv[1], f);
                g.fill(x0 + x, y, x0 + x + 1, y + 10, 0xFF000000 | c);
            }
            int at = x0 + Math.round(hsv[i] * (BAR - 1));
            g.fill(at - 2, y - 2, at + 3, y + 12, INK);
            g.fill(at - 1, y - 1, at + 2, y + 11, TEXT);
            g.fill(at, y, at + 1, y + 10, 0xFF000000 | rgb(hsv[0], i == 0 ? 1 : hsv[1], i == 0 ? 1 : hsv[2]));
        }
        text(g, Component.translatable("supergear.colors.hex"), left + 104, top + 124, 66, SOFT, false);
        box(g, left + 176, top + 121, 44, 14, INK, 0xFF000000 | rgb(hsv[0], hsv[1], hsv[2]));
        int over = -1;
        for (int i = 0; i < PRESETS.length; i++) {
            int x = presetX(i), y = presetY(i); GearColors c = PRESETS[i].colors;
            boolean hot = in(mx, my, x, y, 34, 12);
            if (hot) over = i;
            box(g, x, y, 34, 12, hot ? HOT : DIM, 0xFF000000 | c.plate());
            g.fill(x + 16, y + 2, x + 24, y + 10, 0xFF000000 | c.trim());
            g.fill(x + 24, y + 2, x + 32, y + 10, 0xFF000000 | c.glow());
        }
        text(g, over < 0 ? Component.translatable("supergear.colors.presets") : Component.translatable("supergear.colors.preset." + PRESETS[over].name), left + 104, top + 139, 190, over < 0 ? SOFT : TEXT, false);
        text(g, Component.translatable(any ? "supergear.colors.turn" : "supergear.colors.none"), left + 10, top + 187, any ? 84 : 210, any ? SOFT : HOT, false);
        model(g);
    }

    /** The player, turning slowly; drag to turn it by hand. */
    private void model(GuiGraphics g) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return;
        long now = Util.getMillis();
        if (!turning && frame != 0) angle += Math.min(100, now - frame) * .02F;
        frame = now;
        float body = p.yBodyRot, yaw = p.getYRot(), pitch = p.getXRot(), head = p.yHeadRot, headO = p.yHeadRotO;
        p.yBodyRot = 180 + angle; p.setYRot(180 + angle); p.setXRot(0); p.yHeadRot = 180 + angle; p.yHeadRotO = 180 + angle;
        g.enableScissor(left + 12, top + 26, left + 92, top + 180);
        try {
            float size = 48 / p.getScale();
            Quaternionf tilt = new Quaternionf().rotateX(-8 * Mth.DEG_TO_RAD);
            InventoryScreen.renderEntityInInventory(g, left + 52, top + 122, size, new Vector3f(0, p.getBbHeight() / 2, 0), new Quaternionf().rotateZ(Mth.PI).mul(tilt), tilt, p);
        } finally {
            g.disableScissor();
            p.yBodyRot = body; p.setYRot(yaw); p.setXRot(pitch); p.yHeadRot = head; p.yHeadRotO = headO;
        }
    }

    private static void box(GuiGraphics g, int x, int y, int w, int h, int line, int fill) {
        g.fill(x, y, x + w, y + h, INK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, line);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
    }

    /** Text that shrinks when the room is too narrow. It is never cut off. */
    private void text(GuiGraphics g, Component t, int x, int y, int room, int color, boolean centered) {
        int w = font.width(t); float k = Math.min(1, room / (float) Math.max(1, w));
        g.pose().pushPose();
        g.pose().translate(centered ? x + (room - w * k) / 2 : x, y + 4 * (1 - k), 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, t, 0, 0, color, false);
        g.pose().popPose();
    }

    /** A button in the look of this screen. */
    private final class Flat extends Button {
        Flat(int x, int y, int w, int h, Component t, OnPress press) { super(x, y, w, h, t, press, DEFAULT_NARRATION); }
        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            box(g, getX(), getY(), width, height, isHoveredOrFocused() ? HOT : LINE, 0xFF1A1A1D);
            text(g, getMessage(), getX() + 4, getY() + (height - 8) / 2, width - 8, TEXT, true);
        }
    }
}
