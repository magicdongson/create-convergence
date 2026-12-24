package dev.convergence.supergear.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.convergence.supergear.GearColors;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** The worn armor: one model per slot, built once from shape/convergence.json (written by tools/supergear_art.py). */
final class ArmorModel extends HumanoidModel<LivingEntity> {
    private static final Map<EquipmentSlot, ArmorModel> MODELS = new EnumMap<>(EquipmentSlot.class);
    private static final Map<String, float[]> PIVOTS = Map.of("head", new float[]{0, 0, 0}, "hat", new float[]{0, 0, 0}, "body", new float[]{0, 0, 0},
            "right_arm", new float[]{-5, 2, 0}, "left_arm", new float[]{5, 2, 0}, "right_leg", new float[]{-1.9F, 12, 0}, "left_leg", new float[]{1.9F, 12, 0});
    /** What a cube has: solid pixels, glowing pixels, or both. A pass draws only the cubes that have something for it. */
    private static final int SOLID = 1, GLOW = 2, ALL = 3;

    private record Group(int layers, ModelPart part) {}

    /** The entity being drawn right now and where its picture goes, from the render event. */
    private static LivingEntity drawn;
    private static MultiBufferSource target;

    private final List<Group> groups;
    private LivingEntity wearer;
    private GearColors colors = GearColors.DEFAULT;
    private boolean fresh;

    private ArmorModel(ModelPart root, List<Group> groups) { super(root); this.groups = groups; }

    static ArmorModel of(EquipmentSlot slot) {
        if (MODELS.isEmpty()) load();
        return MODELS.get(slot);
    }

    /** Resource packs changed: read the shape again on the next use. */
    static void clear() { MODELS.clear(); }

    static void drawing(LivingEntity e, MultiBufferSource to) { drawn = e; target = to; }

    /** Called right before the armor layer draws this piece. */
    ArmorModel prepare(LivingEntity wearer, GearColors colors) {
        this.wearer = wearer; this.colors = colors; fresh = true;
        return this;
    }

    /** Slim arms are one pixel narrower on the outside: keep the sleeves centered on them. */
    void fitArms() {
        if (wearer instanceof AbstractClientPlayer p && p.getSkin().model() == PlayerSkin.Model.SLIM) { rightArm.x += .5F; leftArm.x -= .5F; }
    }

    /**
     * The armor layer calls this first with the (empty) layer texture, then for the enchantment glint.
     * The first call draws the armor with its own textures. Trim patterns do not fit this shape and are left out.
     */
    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer given, int light, int overlay, int color) {
        if (given instanceof SpriteCoordinateExpander) return;
        if (!fresh) { pass(ALL, pose, given, light, overlay, color); return; }
        fresh = false;
        // the same place as the wearer: the world, its glowing outlines, a menu, or a buffer of another mod
        MultiBufferSource buffers = wearer != null && wearer == drawn ? target : Minecraft.getInstance().renderBuffers().bufferSource();
        wearer = null;
        pass(SOLID, pose, buffers.getBuffer(RenderType.armorCutoutNoCull(Paint.solid(colors))), light, overlay, color);
        var glow = Paint.glow(colors);
        pass(GLOW, pose, buffers.getBuffer(RenderType.armorCutoutNoCull(glow)), LightTexture.FULL_BRIGHT, overlay, color);
        // a second, added pass that breathes: this is the one shader packs turn into bloom
        int k = (int) (70 + 25 * Mth.sin((Util.getMillis() % 6283) / 1000F));
        pass(GLOW, pose, buffers.getBuffer(Paint.light(glow)), LightTexture.FULL_BRIGHT, overlay, 0xFF000000 | k << 16 | k << 8 | k);
    }

    private void pass(int layers, PoseStack pose, VertexConsumer to, int light, int overlay, int color) {
        for (Group g : groups) g.part.visible = (g.layers & layers) != 0;
        super.renderToBuffer(pose, to, light, overlay, color);
    }

    // ------------------------------------------------------------ reading the shape

    private static void load() {
        JsonObject json;
        try (Reader in = Minecraft.getInstance().getResourceManager().openAsReader(Paint.id("shape/convergence.json"))) {
            json = GsonHelper.parse(in);
        } catch (IOException e) { throw new IllegalStateException("Convergence armor has no shape", e); }
        JsonArray tex = json.getAsJsonArray("texture");
        float w = tex.get(0).getAsFloat(), h = tex.get(1).getAsFloat();
        for (EquipmentSlot slot : EquipmentSlot.values()) if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) MODELS.put(slot, build(json.getAsJsonArray("cubes"), slot.getName(), w, h));
    }

    /** Bone -> up to three groups (by layers) -> cubes; a turned cube is a part of its own. */
    private static ArmorModel build(JsonArray cubes, String piece, float w, float h) {
        Map<String, Map<Integer, List<ModelPart.Cube>>> plain = new HashMap<>();
        Map<String, Map<Integer, Map<String, ModelPart>>> turned = new HashMap<>();
        int n = 0;
        for (JsonElement e : cubes) {
            JsonObject c = e.getAsJsonObject();
            if (!c.get("piece").getAsString().equals(piece)) continue;
            String bone = c.get("bone").getAsString();
            int layers = c.get("layers").getAsInt();
            float[] at = floats(c, "from"), size = floats(c, "size"), uv = floats(c, "uv");
            var straight = plain.computeIfAbsent(bone, b -> new HashMap<>()).computeIfAbsent(layers, l -> new ArrayList<>());
            var parts = turned.computeIfAbsent(bone, b -> new HashMap<>()).computeIfAbsent(layers, l -> new HashMap<>());
            float[] p = c.has("rotation") ? floats(c, "pivot") : new float[3];
            var cube = new ModelPart.Cube((int) uv[0], (int) uv[1], at[0] - p[0], at[1] - p[1], at[2] - p[2], size[0], size[1], size[2], 0, 0, 0,
                    c.has("mirror"), w, h, Set.of(Direction.values()));
            if (!c.has("rotation")) { straight.add(cube); continue; }
            float[] r = floats(c, "rotation");
            parts.put("turned" + n++, posed(new ModelPart(List.of(cube), Map.of()), p, r));
        }
        List<Group> groups = new ArrayList<>();
        Map<String, ModelPart> bones = new HashMap<>();
        PIVOTS.forEach((bone, pivot) -> {
            Map<String, ModelPart> inside = new HashMap<>();
            plain.getOrDefault(bone, Map.of()).forEach((layers, list) -> {
                ModelPart part = new ModelPart(list, turned.get(bone).get(layers));
                groups.add(new Group(layers, part)); inside.put("layers" + layers, part);
            });
            bones.put(bone, posed(new ModelPart(List.of(), inside), pivot, new float[3]));
        });
        return new ArmorModel(new ModelPart(List.of(), bones), groups);
    }

    private static ModelPart posed(ModelPart part, float[] at, float[] turn) {
        PartPose pose = PartPose.offsetAndRotation(at[0], at[1], at[2], turn[0] * Mth.DEG_TO_RAD, turn[1] * Mth.DEG_TO_RAD, turn[2] * Mth.DEG_TO_RAD);
        part.setInitialPose(pose); part.loadPose(pose);
        return part;
    }

    private static float[] floats(JsonObject o, String key) {
        JsonArray a = o.getAsJsonArray(key); float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }
}
