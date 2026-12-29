package dev.convergence.combine.client;

import dev.convergence.combine.Combine;
import dev.convergence.combine.Net;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

/** Whole body movements of abilities, and the kick of guns and bows. The animations themselves are written by tools/animations.py. */
final class Poses {
    private static final ResourceLocation MOVE = ResourceLocation.fromNamespaceAndPath(Combine.ID, "move"), KICK = ResourceLocation.fromNamespaceAndPath(Combine.ID, "kick");

    static void setup() {
        // above Better Combat's own layers, so that an ability shows even in the middle of a swing
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(MOVE, 2600, p -> new ModifierLayer<>());
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(KICK, 2700, Kick::new);
        Net.Pose.show = Poses::play;
    }

    @SuppressWarnings("unchecked")
    private static void play(Net.Pose m) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(m.player()) instanceof AbstractClientPlayer p)) return;
        if (!(PlayerAnimationRegistry.getAnimation(ResourceLocation.fromNamespaceAndPath(Combine.ID, m.name())) instanceof KeyframeAnimation a)) return;
        if (!(PlayerAnimationAccess.getPlayerAssociatedData(p).get(MOVE) instanceof ModifierLayer<?> layer)) return;
        var run = new KeyframeAnimationPlayer(a);
        run.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        run.setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, false));
        ((ModifierLayer<IAnimation>) layer).replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(2, Ease.INOUTSINE), run);
    }

    /** Added to whatever pose the arms are in: a shot throws them up, and the shoulders back. */
    private record Kick(AbstractClientPlayer p) implements IAnimation {
        private float now() { return Feel.kick(p, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)); }
        @Override public boolean isActive() { return now() > 0; }
        @Override public void setupAnim(float part) {}
        @Override public Vec3f get3DTransform(String part, TransformType type, float delta, Vec3f was) {
            float k = now();
            if (k <= 0) return was;
            if (type == TransformType.ROTATION) switch (part) {
                case "rightArm", "leftArm" -> { return new Vec3f(was.getX() - 0.24F * k, was.getY(), was.getZ()); }
                case "head" -> { return new Vec3f(was.getX() - 0.05F * k, was.getY(), was.getZ()); }
                default -> { return was; }
            }
            if (type == TransformType.POSITION && (part.equals("rightArm") || part.equals("leftArm"))) return new Vec3f(was.getX(), was.getY(), was.getZ() + 1.4F * k);
            return was;
        }
    }

    private Poses() {}
}
