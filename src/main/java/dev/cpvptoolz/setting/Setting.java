package dev.cpvptoolz.setting;

import com.google.gson.JsonElement;

/** One configurable value on a module. Knows how to turn itself into JSON and back. */
public abstract class Setting<T> {
	private final String key;
	private final String name;
	private final T defaultValue;
	private T value;

	protected Setting(String key, String name, T defaultValue) {
		this.key = key;
		this.name = name;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public final String key() {
		return key;
	}

	public final String name() {
		return name;
	}

	public final T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public final void reset() {
		set(defaultValue);
	}

	public abstract JsonElement toJson();

	/** May throw on malformed input; the config loader keeps the default in that case. */
	public abstract void fromJson(JsonElement json);
}
