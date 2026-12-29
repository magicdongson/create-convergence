package dev.convergence.worldrules;

import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.entity.AndalusianHorse;
import icy.betterhorses.net.registry.BreedType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericFollowOwnerGoal;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * What Iron's Summon Horse spell calls in this pack: a horse of Icy's Better Horses in body, gait and controls, but still a summon.
 * Better Horses is told that nobody owns it. All its books (herd, handbook, whistle, revival) go by the owner, so none ever lists it.
 */
public class SummonedSteed extends AndalusianHorse implements IMagicSummon {
    private static final UUID NOBODY = new UUID(0, 0);

    public SummonedSteed(EntityType<? extends Horse> type, Level level) { super(type, level); }

    void bind(LivingEntity caster) {
        setOwnerUUID(caster.getUUID());
        bhSetCoat(bhCoatSet().roll(getRandom()));
    }

    // ---- what Better Horses asks; its mixin adds these to every horse, so they override without the annotation ----

    /** On the client an owner that is not the player, or Better Horses would offer its command menu, which can do nothing here. */
    public UUID bh_getOwner() { return level().isClientSide ? NOBODY : null; }
    public void bh_setOwner(UUID owner) {}
    public boolean bh_maySaddleUp(UUID player) { return level().isClientSide || player != null && player.equals(getOwnerUUID()); }
    /** The handbook notes every breed a player sees. */
    public HorseBreed bh_getBreed() { return HorseBreed.UNKNOWN_SPECIES; }
    public boolean bh_mayPullCart() { return false; }

    /**
     * Better Horses saves each of its horses as a plain one with a copy of its own data, so that a world survives without the mod, and turns
     * only its own breeds back. A summon would come back as a tame horse that stays, so it is saved as what it is.
     */
    @Override
    public boolean saveAsPassenger(CompoundTag t) {
        if (!super.saveAsPassenger(t)) return false;
        t.putString("id", EntityType.getKey(getType()).toString());
        t.remove("BH_EntityId");
        ListTag tags = t.getList("Tags", Tag.TAG_STRING);
        tags.removeIf(x -> x.getAsString().startsWith("icys-better-horses:backup="));
        if (tags.isEmpty()) t.remove("Tags");
        return true;
    }

    // ---- riding ----

    @Override public boolean isTamed() { return true; }
    @Override public boolean isSaddled() { return true; }
    @Override public boolean isSaddleable() { return false; }
    @Override public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) { return false; }
    @Override public boolean isBodyArmorItem(ItemStack s) { return false; }
    @Override protected boolean canAddPassenger(Entity e) { return e instanceof Player && super.canAddPassenger(e); }
    @Override public void openCustomInventoryScreen(Player p) {}

    /** The caster mounts, and may take somebody along. Nothing else: no feeding, gear, chests or shears. */
    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (!level().isClientSide && !hasPassenger(p)) {
            if (isVehicle() ? canAddPassenger(p) : p.getUUID().equals(getOwnerUUID())) doPlayerRide(p);
            else if (!isVehicle()) makeMad();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new GenericFollowOwnerGoal(this, this::getSummoner, 0.8, 12, 4, false, 32));
    }

    // ---- a summon ----

    @Override
    public void onUnSummon() {
        if (level().isClientSide) return;
        MagicManager.spawnParticles(level(), ParticleTypes.POOF, getX(), getY(), getZ(), 25, 0.4, 0.8, 0.4, 0.03, false);
        discard();
    }

    @Override public boolean hurt(DamageSource s, float n) { return !shouldIgnoreDamage(s) && super.hurt(s, n); }
    @Override public void die(DamageSource s) { onDeathHelper(); super.die(s); }
    @Override public void onRemovedFromLevel() { onRemovedHelper(this); super.onRemovedFromLevel(); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && random.nextFloat() < 0.25f)
            level().addParticle(ParticleTypes.ENCHANT, getRandomX(0.8), getRandomY() + 0.5, getRandomZ(0.8), 0, 0.08, 0);
    }

    // leaves nothing behind
    @Override protected boolean shouldDropLoot() { return false; }
    @Override public boolean shouldDropExperience() { return false; }
    @Override protected void dropEquipment() {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean isFood(ItemStack s) { return false; }
    @Override public boolean canMate(Animal other) { return false; }
    @Override protected boolean canParent() { return false; }
    @Override public boolean canFallInLove() { return false; }

    @Override protected Component getTypeName() { return Component.translatable("entity.irons_spellbooks.spectral_steed"); }
}
