// SPDX-License-Identifier: GPL-3.0-only
// Adapted from CustomRenderer.java of "Kaleidoscope: ImmersiveEating", Copyright (C) XianYue, https://github.com/MemoryToame/ImmersiveEating.
// Changed 2026-12-29: no item and no packet behind it, plays in the time the game takes to eat, no sounds of its own.
package dev.convergence.mealtime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtil;

/** Plays the hand-made animation of a dish, where the authors of ImmersiveEating made one. */
final class DishRenderer extends GeoObjectRenderer<DishRenderer.Dish> {
    private static final RawAnimation EAT = RawAnimation.begin().thenPlayAndHold("eat");
    /** Faster than this looks silly: a long animation then ends early. */
    private static final double FASTEST = 3;
    private static final DishRenderer RENDERER = new DishRenderer();

    static final class Dish implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        final String name;
        final double speed;
        Dish(String name, double speed) { this.name = name; this.speed = speed; }
        @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
            c.add(new AnimationController<>(this, "eat", 0, s -> { s.setAnimation(EAT); return PlayState.CONTINUE; }).setAnimationSpeed(speed)
                    .setSoundKeyframeHandler(e -> {}).setParticleKeyframeHandler(e -> {}).setCustomInstructionKeyframeHandler(e -> {}));
        }
        @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
        @Override public double getTick(Object o) { return RenderUtil.getCurrentTick(); }
    }
    private static ResourceLocation food(String path) { return ResourceLocation.fromNamespaceAndPath("food", path); }

    private final List<DishArms.Arm> arms = new ArrayList<>();

    private DishRenderer() {
        super(new GeoModel<>() {
            @Override public ResourceLocation getModelResource(Dish d) { return food("geo/" + d.name + ".geo.json"); }
            @Override public ResourceLocation getTextureResource(Dish d) { return food("textures/item/" + d.name + ".png"); }
            @Override public ResourceLocation getAnimationResource(Dish d) { return food("animations/" + d.name + ".animation.json"); }
        });
    }

    /** The dish with an animation of its own, or null. */
    static Object of(ItemStack s, int ticks) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getNamespace().startsWith("kaleidoscope")) return null;
        var baked = GeckoLibCache.getBakedAnimations().get(food("animations/" + id.getPath() + ".animation.json"));
        var eat = baked == null ? null : baked.getAnimation("eat");
        if (eat == null || !GeckoLibCache.getBakedModels().containsKey(food("geo/" + id.getPath() + ".geo.json"))) return null;
        return new Dish(id.getPath(), Math.min(FASTEST, Math.max(0.5, eat.length() / ticks)));
    }

    static void draw(Object dish, PoseStack ps, MultiBufferSource buf, int light) {
        RENDERER.arms.clear();
        ps.pushPose();
        ps.translate(-0.49F, -0.87F, -1.52F); // where the original puts it, in front of the eye
        RENDERER.render(ps, (Dish) dish, buf, null, null, light, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
        ps.popPose();
        for (var a : RENDERER.arms) DishArms.draw(a, buf, light);
        RENDERER.arms.clear();
    }

    @Override public RenderType getRenderType(Dish d, ResourceLocation texture, MultiBufferSource buf, float partialTick) { return RenderType.entityCutoutNoCull(texture); }

    @Override
    public void renderRecursively(PoseStack ps, Dish d, GeoBone bone, RenderType type, MultiBufferSource buf, VertexConsumer v, boolean again, float partialTick, int light, int overlay, int colour) {
        ps.pushPose();
        RenderUtil.prepMatrixForBone(ps, bone);
        if (DishArms.isArm(bone)) { var a = DishArms.of(ps, bone); if (a != null && !again) arms.add(a); }
        else renderCubesOfBone(ps, bone, v, light, overlay, colour);
        renderChildBones(ps, d, bone, type, buf, v, again, partialTick, light, overlay, colour);
        ps.popPose();
    }
}
