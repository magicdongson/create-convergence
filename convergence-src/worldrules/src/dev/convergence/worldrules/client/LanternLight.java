package dev.convergence.worldrules.client;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import net.irisshaders.iris.shaderpack.materialmap.NamespacedId;
import net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings;
import net.irisshaders.iris.uniforms.CapturedRenderingState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

/** The light of Immersive Lanterns' lanterns. The mod itself only feeds a dynamic light mod, which this pack has not. Thaumaturge lets a Nitor in the hand glow by adding to this client's own light, block by block, and only
 *  when the block it is in changes; the lanterns are put on the same list. Nothing of it reaches the server: monsters and crops see the light of the world as it is. */
public final class LanternLight {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ON;
    private static final double FAR = 64 * 64;
    private static final MethodHandle CARRIED;
    private static final boolean IRIS = ModList.get().isLoaded("iris");

    static {
        var b = new ModConfigSpec.Builder();
        b.push("lanterns");
        ON = b.comment("A lantern on a player's belt lights the blocks around. A shader lights your own lantern by itself, so with a shader this is for the lanterns of others.").define("light", true);
        b.pop();
        SPEC = b.build();
        MethodHandle h = null;
        if (ModList.get().isLoaded("immersivelanterns")) try {
            h = MethodHandles.publicLookup().findStatic(Class.forName("toni.immersivelanterns.lantern.Lanterns"), "carried", MethodType.methodType(ItemStack.class, Player.class));
        } catch (ReflectiveOperationException x) { org.slf4j.LoggerFactory.getLogger("worldrules").warn("Lanterns on the belt give no light: {}", x.toString()); }
        CARRIED = h;
    }

    private LanternLight() {}

    /** Adds the lanterns of the players near by to Thaumaturge's list: block, light. */
    public static Map<Long, Integer> add(Map<Long, Integer> at) {
        Minecraft mc = Minecraft.getInstance();
        if (CARRIED == null || mc.level == null || mc.player == null || !ON.get()) return at;
        for (Player p : mc.level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isInvisible() || p.distanceToSqr(mc.player) > FAR) continue;
            ItemStack lantern = carried(p);
            if (lantern.isEmpty() || !(lantern.getItem() instanceof net.minecraft.world.item.BlockItem b) || p == mc.player && shaderDoes()) continue;
            int light = b.getBlock().defaultBlockState().getLightEmission();
            if (light > 0) at.merge(BlockPos.containing(p.getX(), p.getY() + 0.9, p.getZ()).asLong(), light, Math::max);
        }
        return at;
    }

    public static ItemStack carried(Player p) {
        try { return CARRIED == null ? ItemStack.EMPTY : (ItemStack) CARRIED.invokeExact(p); }
        catch (Throwable x) { throw new IllegalStateException(x); }
    }

    /** A shader lights what is on the belt as if held. */
    private static boolean shaderDoes() { return IRIS && Iris.on(); }

    /** Shader packs light by a list of names, on which the lanterns of other mods are not. One that shines but is not listed is passed off as the game's own that is as bright. */
    private static Block like(int light) { return light >= 12 ? Blocks.LANTERN : Blocks.SOUL_LANTERN; }

    /** For the shader: what is held. */
    public static ItemStack held(ItemStack held, Object2IntFunction<?> ids) {
        if (!ON.get() || !(held.getItem() instanceof BlockItem b) || !(b.getBlock() instanceof LanternBlock)) return held;
        int light = b.getBlock().defaultBlockState().getLightEmission();
        return light == 0 || Iris.listed(held, ids) ? held : new ItemStack(like(light));
    }

    /** For the shader: this is drawn now, and it shines. What was said before, to be put back. */
    public static int drawing(BlockState s) { return IRIS && ON.get() && s.getLightEmission() > 0 ? Iris.drawing(s) : -1; }
    public static void drawn(int before) { if (before >= 0) Iris.drawn(before); }

    private static final class Iris {
        static boolean on() { return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse(); }

        @SuppressWarnings("unchecked") static boolean listed(ItemStack i, Object2IntFunction<?> ids) {
            var id = BuiltInRegistries.ITEM.getKey(i.getItem());
            return ((Object2IntFunction<NamespacedId>) ids).applyAsInt(new NamespacedId(id.getNamespace(), id.getPath())) > 0;
        }
        static int drawing(BlockState s) {
            var ids = WorldRenderingSettings.INSTANCE.getBlockStateIds();
            if (ids == null) return -1;
            int id = ids.getOrDefault(s, 0), before = Math.max(0, CapturedRenderingState.INSTANCE.getCurrentRenderedItem());
            if (id <= 0) id = ids.getOrDefault(like(s.getLightEmission()).defaultBlockState(), 0);
            CapturedRenderingState.INSTANCE.setCurrentRenderedItem(Math.max(0, id));
            return before;
        }
        static void drawn(int before) { CapturedRenderingState.INSTANCE.setCurrentRenderedItem(before); }
    }
}
