package dev.cpvptoolz.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import net.minecraft.util.Mth;

/** A whole-number setting shown as a slider. Percentages are stored as 0-100 style integers. */
public final class NumberSetting extends Setting<Integer> {
	private final int min;
	private final int max;
	private final int step;
	private final String suffix;

	public NumberSetting(String key, String name, int defaultValue, int min, int max, int step, String suffix) {
		super(key, name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
		this.suffix = suffix;
	}

	@Override
	public void set(Integer value) {
		int snapped = min + Math.round((value - min) / (float) step) * step;
		super.set(Mth.clamp(snapped, min, max));
	}

	/** The value as a multiplier, for percentage settings: 150 -> 1.5. */
	public float percent() {
		return get() / 100.0F;
	}

	public float sliderPosition() {
		return (get() - min) / (float) (max - min);
	}

	public void setFromSlider(float position) {
		set(Math.round(min + Mth.clamp(position, 0.0F, 1.0F) * (max - min)));
	}

	public String display() {
		return get() + suffix;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement json) {
		set(json.getAsInt());
	}
}
