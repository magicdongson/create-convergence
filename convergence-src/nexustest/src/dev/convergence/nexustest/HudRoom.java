package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import dev.convergence.nexus.client.BeltClient;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** The wounded body, the temperature and the roll arrows stand beside the tool slot, never on it. The pictures have to be looked at. */
final class HudRoom {
    static void hurt() {
        srv(p -> { var b = AttachmentUtil.getBodyDamageAttachment(p); for (BodyPartEnum e : BodyPartEnum.values()) b.setBodyPartDamage(e, b.getBodyPartMaxHealth(e) * 0.5f); });
        sleep(1500);
    }
    static void size(int w, int h) { run(() -> mc.getWindow().setWindowed(w, h)); sleep(900); }
    static void scale(int s) { run(() -> { mc.options.guiScale().set(s); mc.resizeDisplay(); }); sleep(300); }

    static void main() {
        if (mc.player == null) create();
        close();
        srv(p -> { p.getInventory().clearContent(); p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD)); });
        run(() -> { mc.options.hideGui = false; mc.getToasts().clear(); });
        hurt();
        check("the body is wounded for the client", client(() -> AttachmentUtil.getBodyDamageAttachment(mc.player).isWoundedBelow(0.99f)));
        check("without tools nothing moves", client(() -> BeltClient.taken(true)) == 0);
        shot("hud_00_no_tool");
        Belts.fill();
        check("the slot takes 29 on the right and nothing on the left", client(() -> BeltClient.taken(true)) == 29 && client(() -> BeltClient.taken(false)) == 0);
        for (int s = 1; s <= 3; s++) { scale(s); shot("hud_16x9_scale" + s); }
        scale(0); shot("hud_16x9_auto");
        srv(p -> p.getInventory().offhand.set(0, new ItemStack(Items.SHIELD)));
        scale(3); shot("hud_offhand");
        run(() -> mc.options.attackIndicator().set(AttackIndicatorStatus.HOTBAR));
        check("the attack indicator is counted", client(() -> BeltClient.taken(true)) == 51);
        run(() -> mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND)); run(() -> mc.player.resetAttackStrengthTicker());
        shot("hud_indicator");
        run(() -> { mc.options.mainHand().set(HumanoidArm.LEFT); mc.options.broadcastOptions(); }); sleep(800);
        check("left-handed: the room is on the left", client(() -> BeltClient.taken(false)) == 51 && client(() -> BeltClient.taken(true)) == 0);
        shot("hud_left_offhand_indicator");
        run(() -> mc.options.attackIndicator().set(AttackIndicatorStatus.CROSSHAIR));
        srv(p -> p.getInventory().offhand.set(0, ItemStack.EMPTY)); sleep(300);
        shot("hud_left");
        run(() -> { mc.options.mainHand().set(HumanoidArm.RIGHT); mc.options.broadcastOptions(); }); sleep(500);
        size(1720, 720); scale(3); shot("hud_ultrawide");
        size(1280, 960); scale(4); shot("hud_scale4");
        size(1280, 720); scale(2);
        srv(p -> { var b = AttachmentUtil.getBodyDamageAttachment(p); for (BodyPartEnum e : BodyPartEnum.values()) b.setBodyPartDamage(e, 0); });
    }
}
