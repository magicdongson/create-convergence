package dev.convergence.nexustest;

import static dev.convergence.nexustest.NexusTest.*;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.LanternBlock;

/** Lists what the map shows for every mob, and every lantern: "NXT MOB id|name|health|kind on the map|icon file|face from its model|renderer". */
final class MobFacts {
    static void main() {
        create();
        close();
        sleep(3000);
        list();
    }

    static void list() {
        int[] n = client(() -> {
            int all = 0, bare = 0;
            for (var type : BuiltInRegistries.ENTITY_TYPE) {
                try {
                    if (!(type.create(mc.level) instanceof LivingEntity e) || e instanceof net.minecraft.world.entity.decoration.ArmorStand) continue;
                    e.setPos(mc.player.position());
                    var kind = dev.diorama.render.Radar.kind(e);
                    String file = dev.diorama.render.XaeroRadarIcons.describe(e);
                    boolean face = false;
                    try { face = dev.diorama.render.MobFaces.canDraw(e); } catch (RuntimeException x) { file += " " + x; }
                    all++;
                    if (file == null && !face) bare++;
                    var r = mc.getEntityRenderDispatcher().getRenderer(e);
                    log("MOB " + net.minecraft.world.entity.EntityType.getKey(type) + "|" + type.getDescription().getString() + "|" + e.getMaxHealth() + "|" + kind + "|" + file + "|" + face + "|" + (r == null ? null : r.getClass().getSimpleName())
                            + "|" + type.getCategory() + "|" + type.getTags().map(t -> t.location().toString()).filter(s -> s.contains("boss")).toList());
                } catch (Throwable x) { log("MOB " + type + " cannot be made: " + x); }
            }
            return new int[]{all, bare};
        });
        check(n[0] + " mobs, " + n[1] + " of them without an icon of any kind", n[0] > 50);
        portraits();
        for (var b : BuiltInRegistries.BLOCK) if (b instanceof LanternBlock) log("LANTERN " + BuiltInRegistries.BLOCK.getKey(b) + " light " + b.defaultBlockState().getLightEmission() + " item " + b.asItem());
        log("BELT " + server(p -> top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).map(c -> { var s = new StringBuilder(); c.getCurios().forEach((k, v) -> s.append(k).append('=').append(v.getSlots()).append(' ')); return s.toString(); }).orElse("none")));
    }

    /** All mobs without icon and face as Heralds photographs them, on one sheet, 12 in a row, in the order of the log. */
    private static void portraits() {
        int[] n = inTick(() -> {
            int all = 0, got = 0;
            try (var sheet = new com.mojang.blaze3d.platform.NativeImage(12 * 72, 12 * 72, true)) {
                var take = Class.forName("dev.convergence.heralds.client.Portraits").getMethod("take", net.minecraft.world.entity.EntityType.class);
                for (var type : BuiltInRegistries.ENTITY_TYPE) {
                    LivingEntity e;
                    try { if (!(type.create(mc.level) instanceof LivingEntity x) || x instanceof net.minecraft.world.entity.decoration.ArmorStand) continue; e = x; } catch (Throwable x) { continue; }
                    boolean face = false;
                    try { face = dev.diorama.render.MobFaces.canDraw(e); } catch (RuntimeException x) { }
                    if (face || dev.diorama.render.XaeroRadarIcons.describe(e) != null || all >= 144) continue;
                    long t = System.nanoTime();
                    var i = (com.mojang.blaze3d.platform.NativeImage) take.invoke(null, type);
                    log("PORTRAIT " + all + " " + net.minecraft.world.entity.EntityType.getKey(type) + " " + (i != null) + " " + (System.nanoTime() - t) / 1000 + " us");
                    if (i != null) {
                        got++;
                        for (int y = 0; y < 64; y++) for (int x = 0; x < 64; x++) { int c = i.getPixelRGBA(x / 4, y / 4); sheet.setPixelRGBA(all % 12 * 72 + x, all / 12 * 72 + y, c >>> 24 == 0 ? 0xFF22262A : c); }
                        i.close();
                    }
                    all++;
                }
                java.nio.file.Files.createDirectories(mc.gameDirectory.toPath().resolve("screenshots"));
                sheet.writeToFile(mc.gameDirectory.toPath().resolve("screenshots/portraits.png"));
            } catch (Exception x) { x.printStackTrace(); log("FAIL portraits " + x); }
            return new int[]{all, got};
        });
        check("portraits: " + n[1] + " of " + n[0] + " mobs without a face", n[1] > n[0] * 0.8);
    }

    /** In the client's tick, where the mod takes them. client() runs as a task of the game's queue, and a mob whose model hands that queue work and waits for it (GeckoLib's glow) would wait for ever there. */
    private static <T> T inTick(java.util.function.Supplier<T> what) {
        var done = new java.util.concurrent.CompletableFuture<T>();
        var once = new java.util.function.Consumer<net.neoforged.neoforge.client.event.ClientTickEvent.Post>() {
            @Override public void accept(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);
                try { done.complete(what.get()); } catch (Throwable x) { done.completeExceptionally(x); }
            }
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, once);
        return done.join();
    }
}
