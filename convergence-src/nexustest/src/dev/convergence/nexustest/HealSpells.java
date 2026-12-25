package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectHeal;
import com.hollingsworth.arsnouveau.common.spell.method.MethodTouch;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.entity.spells.HealingAoe;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Healing spells and Legendary Survival Overhaul's body parts. Each case runs inside one server tick, so natural healing cannot join in. */
final class HealSpells {
    /** hp: health gained; limb: healing per body part; food: exhaustion added; max: maximum health before and after. */
    record Result(float hp, float[] limb, float food, float maxBefore, float maxAfter, float health, float[] left) {
        float sum() { float s = 0; for (float f : limb) s += f; return s; }
        int parts() { int n = 0; for (float f : limb) if (f > 0.001f) n++; return n; }
        @Override public String toString() { return "hp +" + hp + ", limbs " + Arrays.toString(limb) + ", exhaustion " + food + ", max " + maxBefore + " -> " + maxAfter; }
    }

    static float[] limbs(Player p) {
        var v = BodyPartEnum.values();
        float[] f = new float[v.length];
        for (int i = 0; i < f.length; i++) f[i] = AttachmentUtil.getBodyDamageAttachment(p).getBodyPartDamage(v[i]);
        return f;
    }

    /** damage: share of each part's health that is missing, in the order of BodyPartEnum. */
    static Result with(ServerPlayer t, float health, float[] damage, Runnable spell) {
        var a = AttachmentUtil.getBodyDamageAttachment(t);
        for (int i = 0; i < damage.length; i++) a.setBodyPartDamage(BodyPartEnum.values()[i], damage[i] * a.getBodyPartMaxHealth(BodyPartEnum.values()[i]));
        a.updateBrokenHearts(t);
        t.setHealth(health);
        float hp = t.getHealth(), food = t.getFoodData().getExhaustionLevel(), max = t.getMaxHealth();
        float[] was = limbs(t);
        spell.run();
        float[] now = limbs(t), d = new float[was.length];
        for (int i = 0; i < d.length; i++) d[i] = was[i] - now[i];
        return new Result(t.getHealth() - hp, d, t.getFoodData().getExhaustionLevel() - food, max, t.getMaxHealth(), t.getHealth(), now);
    }

    static void iron(io.redspace.ironsspellbooks.api.spells.AbstractSpell s, ServerPlayer caster, ServerPlayer target) {
        var m = MagicData.getPlayerMagicData(caster);
        if (target != null) m.setAdditionalCastData(new TargetEntityCastData(target));
        s.onCast(caster.level(), 1, caster, CastSource.COMMAND, m);
        m.resetAdditionalCastData();
    }

    static void ars(ServerPlayer caster, ServerPlayer target) {
        var spell = new Spell(MethodTouch.INSTANCE, EffectHeal.INSTANCE);
        new SpellResolver(new SpellContext(caster.level(), spell, caster, LivingCaster.from(caster))).onResolveEffect(caster.level(), new EntityHitResult(target));
    }

    static boolean near(float a, float b) { return Math.abs(a - b) < 0.02f; }

    static final float[] MIX = {0.2f, 0.9f, 0.1f, 0.5f, 0, 0, 0.3f, 0}, ONE_GONE = {0, 1, 0, 0, 0, 0, 0, 0}, TWO_GONE = {0.5f, 1, 0, 0, 1, 0, 0.2f, 0}, NONE = new float[8];

    static void main() {
        create();
        close();
        srv(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setInvulnerable(true); p.getFoodData().setFoodLevel(20); });
        sleep(3000);
        for (boolean other : new boolean[]{false, true}) {
            String who = other ? "another player: " : "self: ";
            java.util.function.Function<ServerPlayer, ServerPlayer> target = p -> other ? friend(p) : p;
            Result r = server(p -> { var t = target.apply(p); return with(t, 4, MIX, () -> ars(p, t)); });
            check(who + "Ars Heal, half for the worst part only: " + r, r.hp > 1 && r.parts() == 1 && near(r.limb[1], r.hp / 2) && near(r.food, 2.5f));
            r = server(p -> { var t = target.apply(p); return with(t, 4, MIX, () -> aoe(p, t)); });
            check(who + "Healing Circle, half spread over the injured parts: " + r, near(r.hp, 3) && r.parts() == 5 && near(r.sum(), 1.5f) && r.food == 0);
            if (other) {
                r = server(p -> { var t = target.apply(p); return with(t, 4, MIX, () -> iron(SpellRegistry.BLESSING_OF_LIFE_SPELL.get(), p, t)); });
                check(who + "Blessing of Life, half for the worst part: " + r, r.hp > 1 && r.parts() == 1 && near(r.limb[1], Math.min(r.hp / 2, r.limb[1] + r.left[1])) && r.food == 0);
            }
            r = server(p -> { var t = target.apply(p); return with(t, 4, MIX, () -> iron(SpellRegistry.CLOUD_OF_REGENERATION_SPELL.get(), p, null)); });
            check(who + "Cloud of Regeneration, half spread over the injured parts: " + r, r.hp > 0 && r.parts() == 5 && near(r.sum(), r.hp / 2) && r.food == 0);
        }
        Result r = server(p -> with(p, 4, MIX, () -> iron(SpellRegistry.HEAL_SPELL.get(), p, null)));
        check("Iron's Heal, half for the worst part: " + r, r.hp > 1 && r.parts() == 1 && near(r.limb[1], r.hp / 2) && r.food == 0);
        r = server(p -> with(p, 4, ONE_GONE, () -> iron(SpellRegistry.HEAL_SPELL.get(), p, null)));
        check("Iron's Heal on a ruined arm frees its locked hearts: " + r, r.maxAfter > r.maxBefore && r.parts() == 1);
        r = server(p -> with(p, 2, TWO_GONE, () -> iron(SpellRegistry.GREATER_HEAL_SPELL.get(), p, null)));
        check("Greater Heal heals every part and fills the locked hearts: " + r, Arrays.equals(r.left, NONE) && r.maxAfter > r.maxBefore && r.health == r.maxAfter && r.food == 0);
        r = server(p -> with(p, p.getMaxHealth(), MIX, () -> iron(SpellRegistry.HEAL_SPELL.get(), p, null)));
        check("Iron's Heal at full health still treats the part: " + r, r.hp == 0 && r.limb[1] > 0.5f);
        r = server(p -> with(p, 4, NONE, () -> iron(SpellRegistry.HEAL_SPELL.get(), p, null)));
        check("nothing injured: only health: " + r, r.hp > 1 && r.parts() == 0);
        r = server(p -> with(p, 4, MIX, () -> p.heal(4)));
        check("other healing leaves the parts alone: " + r, near(r.hp, 4) && r.parts() == 0);
        r = server(p -> with(p, 4, MIX, () -> MobEffects.HEAL.value().applyInstantenousEffect(null, null, p, 0, 1)));
        check("a healing potion leaves the parts alone: " + r, r.hp > 1 && r.parts() == 0);
        for (double share : new double[]{0, 1}) {
            r = server(p -> {
                dev.convergence.nexus.ServerConfig.LIMB_SHARE.set(share);
                try { return with(p, 4, MIX, () -> iron(SpellRegistry.HEAL_SPELL.get(), p, null)); } finally { dev.convergence.nexus.ServerConfig.LIMB_SHARE.set(0.5); }
            });
            check("share set to " + share + ": " + r, near(r.sum(), (float) (r.hp * share)));
        }
        r = server(p -> {
            dev.convergence.nexus.ServerConfig.LIMB_SHARE.set(0.0);
            try { return with(p, 2, TWO_GONE, () -> iron(SpellRegistry.GREATER_HEAL_SPELL.get(), p, null)); } finally { dev.convergence.nexus.ServerConfig.LIMB_SHARE.set(0.5); }
        });
        check("share 0 also stops Greater Heal's: " + r, r.parts() == 0);
        srv(p -> friend.discard());
    }

    static ServerPlayer friend;

    /** Another player in the world, whose client swallows all packets. It is never ticked, so its body parts get their size here. */
    static ServerPlayer friend(ServerPlayer p) {
        if (friend == null) {
            friend = net.neoforged.neoforge.common.util.FakePlayerFactory.get(p.serverLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("friend".getBytes()), "friend"));
            var mine = AttachmentUtil.getBodyDamageAttachment(p);
            for (var b : BodyPartEnum.values()) AttachmentUtil.getBodyDamageAttachment(friend).setBodyPartMaxHealth(b, mine.getBodyPartMaxHealth(b));
            friend.setPos(p.position().add(1, 0, 0));
            p.serverLevel().addNewPlayer(friend);
        }
        return friend;
    }

    static void aoe(ServerPlayer owner, ServerPlayer target) {
        var a = new HealingAoe(owner.level());
        a.setOwner(owner);
        a.setDamage(3);
        a.applyEffect(target);
    }
}
