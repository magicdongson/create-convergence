
// ---- Convergence: real HDR output through rrtt217's HDR Mod. Used only while that mod is in and its HDR is on.
// 1.0 is paper white. Up to about half of it the picture is the pack's own SDR one; above that the light the tone mapper
// would have squeezed under 1.0 comes back, rolled off towards the display's peak. Hues stay those of the SDR picture.
#if defined HDR_MOD_INSTALLED && defined HDR_ENABLED
	uniform float HdrGamePeakBrightness;
	uniform float HdrGamePaperWhiteBrightness;
	uniform float HdrUIBrightness;

	vec3 cvEncode(vec3 c) {
		vec3 a = abs(c);
		return sign(c) * mix(1.055 * pow(a, vec3(1.0 / 2.4)) - 0.055, a * 12.92, lessThan(a, vec3(0.0031308)));
	}
	vec3 cvDecode(vec3 c) {
		vec3 a = abs(c);
		return sign(c) * mix(pow((a + 0.055) / 1.055, vec3(2.4)), a / 12.92, lessThan(a, vec3(0.04045)));
	}
	float cvPeak() { return max(HdrGamePeakBrightness / max(HdrGamePaperWhiteBrightness, 1.0), 1.0); }

	// scene: linear light before tone mapping, sdr: the same after it, grey: what the tone mapper makes of scene 0.18
	vec3 cvExpand(vec3 scene, vec3 sdr, float grey) {
		const vec3 W = vec3(0.2126, 0.7152, 0.0722);
		const float KNEE = 0.5;
		float peak = cvPeak();
		float y = max(dot(sdr, W), 1e-5);
		float raw = max(dot(scene, W), 0.0) * grey / 0.18;
		float room = max(peak - KNEE, 1e-3);
		float bright = raw <= KNEE ? raw : KNEE + room * (1.0 - exp(-(raw - KNEE) / room));
		float to = mix(y, max(y, bright), smoothstep(0.25, 0.85, y));
		vec3 c = min(sdr * (to / y), vec3(peak));
		return any(isnan(c)) || any(isinf(c)) ? vec3(0.0) : c;
	}
#endif
