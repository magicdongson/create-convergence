package dev.convergence.nexus.client.adapter;

import dev.convergence.nexus.client.NexusClient;
import dev.convergence.nexus.client.NexusScreen;
import dev.convergence.nexus.client.Ui;
import dev.convergence.nexus.client.page.PageBuilder;
import dev.convergence.nexus.client.page.PageBuilder.Button;
import dev.convergence.nexus.client.page.PageBuilder.Cell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil;
import sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum;
import sfiomn.legendarysurvivaloverhaul.api.temperature.TemperatureEnum;
import sfiomn.legendarysurvivaloverhaul.client.ClientHooks;
import sfiomn.legendarysurvivaloverhaul.common.attachments.thirst.ThirstAttachment;
import sfiomn.legendarysurvivaloverhaul.common.attachments.wetness.WetnessAttachment;
import sfiomn.legendarysurvivaloverhaul.config.Config;
import sfiomn.legendarysurvivaloverhaul.util.AttachmentUtil;

/** Legendary Survival Overhaul: treating body parts, temperature, thirst and wetness, each only when enabled in its config. */
public final class SurvivalAdapter implements Adapter {
    @Override public void build(PageBuilder b, LocalPlayer p, NexusScreen s) {
        if (Config.Baked.localizedBodyDamageEnabled) b.add(new BodyRow(p, s));
        if (Config.Baked.temperatureEnabled || Config.Baked.thirstEnabled || Config.Baked.wetnessEnabled) b.header(new ItemStack(Items.CAMPFIRE), Kit.t("condition"));
        if (Config.Baked.temperatureEnabled) {
            var t = AttachmentUtil.getTempAttachment(p);
            var e = t.getTemperatureEnum();
            float at = t.getTemperatureLevel() / TemperatureEnum.getMax(), to = t.getTargetTemperatureLevel() / TemperatureEnum.getMax();
            Component state = Kit.t("temperature." + e.name().toLowerCase(java.util.Locale.ROOT));
            if (dev.convergence.nexus.Tools.has(p, dev.convergence.nexus.Tools.Tool.THERMOMETER))
                b.gauge(Kit.t("temperature"), Kit.t("temperature.exact", state, Math.round(t.getTemperatureLevel())), at, to,
                        Kit.t("temperature.target", Math.round(t.getTargetTemperatureLevel())));
            else b.gauge(Kit.t("temperature"), state, e.getValue() / TemperatureEnum.getMax(), -1, Kit.t("temperature.need"));
        }
        if (Config.Baked.thirstEnabled) {
            var t = AttachmentUtil.getThirstAttachment(p);
            b.bar(Kit.t("thirst"), Kit.n(t.getHydrationLevel() + " / " + ThirstAttachment.MAX_HYDRATION), (float) t.getHydrationLevel() / ThirstAttachment.MAX_HYDRATION, 0xFF4E9AC7);
        }
        if (Config.Baked.wetnessEnabled) {
            int w = AttachmentUtil.getWetnessAttachment(p).getWetness();
            b.bar(Kit.t("wetness"), Kit.n(w * 100 / WetnessAttachment.WETNESS_LIMIT + "%"), (float) w / WetnessAttachment.WETNESS_LIMIT, 0xFF5D80B8);
        }
        if (Config.Baked.localizedBodyDamageEnabled)
            b.buttons(Button.of("nexus.body.open", () -> NexusClient.launch(() -> ClientHooks.openBodyHealthScreen(p))));
    }
}