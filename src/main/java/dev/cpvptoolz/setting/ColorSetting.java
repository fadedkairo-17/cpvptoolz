package dev.cpvptoolz.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import dev.cpvptoolz.util.Colors;

import net.minecraft.util.Mth;

/**
 * An RGB colour, saved as "#RRGGBB". In the menu it is a single hue bar whose first slice is white,
 * which keeps the row compact; any exact colour can still be typed into the config file.
 */
public final class ColorSetting extends Setting<Integer> {
	/** Share of the hue bar reserved for plain white. */
	public static final float WHITE_SLICE = 0.08F;

	public ColorSetting(String key, String name, int defaultRgb) {
		super(key, name, defaultRgb & 0xFFFFFF);
	}

	@Override
	public void set(Integer value) {
		super.set(value & 0xFFFFFF);
	}

	public int argb() {
		return 0xFF000000 | get();
	}

	public int argb(int alpha) {
		return Math.clamp(alpha, 0, 255) << 24 | get();
	}

	/** The colour found at a position (0-1) along the bar. */
	public static int colorAt(float position) {
		if (position < WHITE_SLICE) {
			return 0xFFFFFF;
		}

		float hue = Math.clamp((position - WHITE_SLICE) / (1.0F - WHITE_SLICE), 0.0F, 0.999F);
		return Mth.hsvToRgb(hue, 0.85F, 1.0F) & 0xFFFFFF;
	}

	public float sliderPosition() {
		float[] hsv = Colors.toHsv(get());
		return hsv[1] < 0.05F ? WHITE_SLICE / 2.0F : WHITE_SLICE + hsv[0] * (1.0F - WHITE_SLICE);
	}

	public void setFromSlider(float position) {
		set(colorAt(Math.clamp(position, 0.0F, 1.0F)));
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(String.format("#%06X", get()));
	}

	@Override
	public void fromJson(JsonElement json) {
		set(Integer.parseInt(json.getAsString().replace("#", ""), 16));
	}
}
