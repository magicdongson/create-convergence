package dev.convergence.throwbackfit;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.mcreator.throwback.entity.FrightenerEntity;

public final class Worms {
    private static final TagKey<EntityType<?>> WORM = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("throwback", "worm"));
    /** Those that Throwback lets through walls. */
    public static boolean passes(Entity e) { return e.getType().is(WORM) || e instanceof FrightenerEntity; }
}
