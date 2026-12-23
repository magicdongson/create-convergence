package dev.convergence.shaderfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Create: Atmospherics paints sea foam and wakes over a shader pack's finished water in a light of its own (0.12 at night,
 *  1.5 by day). Eclipse works on a scale about ten times lower and gets much darker at night, so the foam glowed. Our copy of
 *  the pack leaves the light that fell on the water in convergence_packLight (tools/patch_shader_ids.py): the painted part is
 *  the result over black, so it can be taken out and put back in that light. Packs without that variable stay as they were. */
@Mixin(targets = "com.enzonic.aeronauticswinds.client.ocean.IrisOceanPatch", remap = false)
public abstract class AtmosphericsFoamLightMixin {
    private static final String SHADE = "vec4 aw_marked = aw_ocean_shade(aw_pack);";

    @Inject(method = "patchFragment", at = @At("RETURN"), cancellable = true, remap = false)
    private static void shaderfixes$foamInPackLight(String source, CallbackInfoReturnable<String> cir) {
        String patched = cir.getReturnValue();
        if (patched == null || !patched.contains("convergence_packLight") || !patched.contains(SHADE)) return;
        cir.setReturnValue(patched.replace(SHADE, SHADE
            + "\n        vec3 cv_painted = aw_ocean_shade(vec4(0.0, 0.0, 0.0, aw_pack.a)).rgb;"
            + "\n        aw_marked.rgb = max(aw_marked.rgb - cv_painted + cv_painted * convergence_packLight / max(aw_Light, vec3(0.01)), vec3(0.0));"));
    }
}
