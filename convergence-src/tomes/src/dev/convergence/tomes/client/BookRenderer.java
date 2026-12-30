package dev.convergence.tomes.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.convergence.tomes.Kind;
import dev.convergence.tomes.Tomes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A tome in a hand is a real book. While it is cast it leaves the hand, whoever draws that hand: the hand's own place is where the book starts and ends. */
final class BookRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation[] COVER = new ResourceLocation[Kind.values().length], GLOW = new ResourceLocation[COVER.length];
    static {
        for (Kind k : Kind.values()) {
            String n = k == Kind.SOUL ? "soul_tome" : "tidal_tome";
            COVER[k.ordinal()] = Tomes.id("textures/entity/" + n + ".png"); GLOW[k.ordinal()] = Tomes.id("textures/entity/" + n + "_glow.png");
        }
    }
    static final BookRenderer IT = new BookRenderer();
    private BookModel model;
    /** The player whose body is being drawn, and where its hand held the book. */
    private Player body; private final Matrix4f held = new Matrix4f(); private boolean seen; private ItemStack heldStack;
    /** Whether a creature is being drawn, whoever it is. */
    boolean drawing;

    private BookRenderer() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }

    @Override public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager m) { model = null; }

    @Override
    public void renderByItem(ItemStack s, ItemDisplayContext where, PoseStack pose, MultiBufferSource to, int light, int overlay) {
        Kind k = Kind.of(s);
        if (k == null) return;
        var mc = Minecraft.getInstance();
        float part = mc.getTimer().getGameTimeDeltaPartialTick(true);
        boolean left = where == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || where == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        // Punchy draws a copy of the held item as if a body held it. Outside of any body, that is the own hand
        boolean own = where.firstPerson() || !drawing && hand(where) && mc.options.getCameraType().isFirstPerson();
        Player p = own ? mc.player : body;
        Books.Book b = p == null ? null : Books.of(p, Books.left(p, false) != left);
        if (b != null && b.kind == k && b.lift(part) > 0) {
            if (own) {
                // the hands are drawn in the eye's own space, whatever the view matrix does with it
                Matrix4f eye = new Matrix4f(RenderSystem.getModelViewMatrix()).invert();
                float bob = Mth.sin((Books.ticks + part) * 0.12f) * 0.012f;
                Matrix4f air = eye.translate((left ? -1 : 1) * 0.06f, -0.27f + bob, -0.86f + b.kick(part) * 0.09f).mul(turned(new Vec3(0, 0, -1), 0.75f + b.kick(part) * 0.18f)).scale(0.62f);
                put(pose, between(pose.last().pose(), air, b.lift(part)));
            } else { held.set(pose.last().pose()); heldStack = s; seen = true; pose.popPose(); return; } // drawn after the body, when the way to the air is known
            draw(s, k, b, part, pose, to, light, overlay);
        } else draw(s, k, null, part, pose, to, light, overlay);
        pose.popPose();
    }

    private static boolean hand(ItemDisplayContext c) { return c == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || c == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND; }

    void bodyStarts(Player p) { body = Books.of(p) == null ? null : p; seen = false; }
    void bodyDone(Player p, float part, PoseStack pose, MultiBufferSource to, int light) {
        Books.Book b = body == p && seen ? Books.of(p) : null;
        body = null; seen = false;
        if (b == null) return;
        Vec3 look = p.getViewVector(part);
        Vec3 at = Kind.mouth(new Vec3(0, p.getEyeHeight(), 0), look);
        float bob = Mth.sin((Books.ticks + part) * 0.12f) * 0.02f, kick = b.kick(part);
        Vec3 flat = new Vec3(look.x, 0, look.z).lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getViewYRot(part)) : new Vec3(look.x, 0, look.z).normalize();
        Matrix4f air = new Matrix4f(pose.last().pose()).translate((float) (at.x - look.x * kick * 0.12), (float) at.y + bob, (float) (at.z - look.z * kick * 0.12))
                .mul(turned(flat, Mth.clamp(0.7f - (float) Math.asin(Mth.clamp(look.y, -1, 1)) * 0.6f + kick * 0.18f, 0.1f, 1.4f))).scale(0.75f);
        pose.pushPose();
        put(pose, between(held, air, b.lift(part)));
        draw(heldStack, b.kind, b, part, pose, to, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** The model opens towards +x. This turns the pages back to who looks along "look", and leans the top away. */
    private static Matrix4f turned(Vec3 look, float lean) { return new Matrix4f().rotateY((float) Math.atan2(look.z, -look.x)).rotateZ(lean); }

    private static Matrix4f between(Matrix4f hand, Matrix4f air, float t) {
        Vector3f p = hand.getTranslation(new Vector3f()).lerp(air.getTranslation(new Vector3f()), t), s = hand.getScale(new Vector3f()).lerp(air.getScale(new Vector3f()), t);
        Quaternionf to = air.getNormalizedRotation(new Quaternionf()), from = hand.determinant() < 0 ? to : hand.getNormalizedRotation(new Quaternionf());
        return new Matrix4f().translationRotateScale(p, new Quaternionf(from).slerp(to, t), s);
    }
    private static void put(PoseStack pose, Matrix4f m) {
        pose.last().pose().set(m);
        pose.last().normal().set(m.normal(new Matrix3f()));
        Vector3f s = m.getScale(new Vector3f());
        pose.last().normal().scale(s.x); // unit length again: the scale is the same on all sides
    }

    private void draw(ItemStack s, Kind k, Books.Book b, float part, PoseStack pose, MultiBufferSource to, int light, int overlay) {
        if (model == null) model = new BookModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.BOOK));
        float open = b == null ? 0 : b.opened(part), page = b == null ? 0 : b.page(part), size = 1.25f - 0.25f * open;
        pose.pushPose();
        pose.scale(size, size, size);
        pose.translate(-3 / 16f * (1 - open), 0, 0); // closed, its middle lies in the hand; open, its spine in the air
        float a = Mth.clamp(Mth.frac(page + 0.25f) * 1.6f - 0.3f, 0, 1), c = Mth.clamp(Mth.frac(page + 0.75f) * 1.6f - 0.3f, 0, 1);
        model.setupAnim(b == null ? 0 : Books.ticks + part, a, c, open);
        model.renderToBuffer(pose, ItemRenderer.getFoilBufferDirect(to, model.renderType(COVER[k.ordinal()]), false, s.hasFoil()), light, overlay, -1);
        // the writing: a glimmer in the hand, bright in the air, brightest at a shot
        float bright = 0.35f + 0.45f * open + 0.2f * (b == null ? 0 : b.kick(part));
        model.renderToBuffer(pose, to.getBuffer(RenderType.entityTranslucentEmissive(GLOW[k.ordinal()])), 0xF000F0, overlay, (int) (Math.min(1, bright) * 255) << 24 | 0xFFFFFF);
        pose.popPose();
    }
}
