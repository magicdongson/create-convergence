package dev.convergence.worldrules.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.convergence.worldrules.Steeds;
import dev.convergence.worldrules.SummonedSteed;
import io.redspace.ironsspellbooks.api.events.SpellSummonEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonedEntitiesCastData;
import io.redspace.ironsspellbooks.spells.evocation.SummonHorseSpell;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Summon Horse calls a {@link SummonedSteed}. Time, recast, strength per level and the event for other mods stay the spell's own. */
@Mixin(value = SummonHorseSpell.class, remap = false)
abstract class SteedSpellMixin {
    private static final int TIME = 12000; // the spell's ten minutes

    @Shadow private void setAttributes(AbstractHorse horse, float power) {}

    /** The spell summons only without a running recast. By then ours is there, so it goes straight on to what every cast ends with. */
    @ModifyExpressionValue(method = "onCast", at = @At(value = "INVOKE", target = "Lio/redspace/ironsspellbooks/capabilities/magic/PlayerRecasts;hasRecastForSpell(Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;)Z"))
    private boolean worldrules$steed(boolean again, Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData magic) {
        if (again) return true;
        SummonedSteed steed = Steeds.create(level, caster);
        if (steed == null) return false;
        AbstractSpell spell = (AbstractSpell) (Object) this;
        steed.moveTo(caster.position().add(0, 0.15, 0), caster.getYRot(), 0);
        steed.yBodyRot = steed.yHeadRot = caster.getYRot();
        setAttributes(steed, spell.getSpellPower(spellLevel, caster) / 100f);
        LivingEntity summoned = NeoForge.EVENT_BUS.post(new SpellSummonEvent<LivingEntity>(caster, steed, spell.getSpellResource(), spellLevel)).getCreature();
        level.addFreshEntity(summoned);
        var data = new SummonedEntitiesCastData();
        SummonManager.initSummon(caster, summoned, TIME, data);
        magic.getPlayerRecasts().addRecast(new RecastInstance(spell.getSpellId(), spellLevel, spell.getRecastCount(spellLevel, caster), TIME, source, data), magic);
        return true;
    }
}
