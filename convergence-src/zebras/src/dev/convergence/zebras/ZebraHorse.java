package dev.convergence.zebras;

import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.BreedType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.Level;

/** A zebra as a breed of Better Horses, which does everything but the voice. */
public class ZebraHorse extends BhBreedHorse {
    public ZebraHorse(EntityType<? extends Horse> type, Level level) { super(type, level); }

    @Override public ResourceKey<BreedType> bhFixedBreed() { return Zebras.BREED.getKey(); }

    static AttributeSupplier.Builder attributes() { return bhAttributes(BhContent.WILD.get()); }

    @Override protected SoundEvent getAmbientSound() { return Zebras.voice("ambient", super.getAmbientSound()); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Zebras.voice("hurt", super.getHurtSound(s)); }
    @Override protected SoundEvent getDeathSound() { return Zebras.voice("death", super.getDeathSound()); }
}
