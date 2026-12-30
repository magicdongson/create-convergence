package dev.convergence.builderlinks.mixin;

import com.duffopuffo.weatherglass.client.FilmLayout;
import com.duffopuffo.weatherglass.neoforge.FrapiGlassModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = FrapiGlassModel.class, remap = false)
public interface WeatherFilmsAccessor { @Accessor("films") FilmLayout.Films links$films(); }
