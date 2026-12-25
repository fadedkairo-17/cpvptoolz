package dev.cpvptoolz.setting;

import java.util.List;
import java.util.Locale;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class EnumSetting<E extends Enum<E>> extends Setting<E> {
	private final Class<E> type;

	public EnumSetting(String key, String name, E defaultValue) {
		super(key, name, defaultValue);
		this.type = defaultValue.getDeclaringClass();
	}

	public List<E> values() {
		return List.of(type.getEnumConstants());
	}

	public static String display(Enum<?> value) {
		String lower = value.name().toLowerCase(Locale.ROOT).replace('_', ' ');
		return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name());
	}

	@Override
	public void fromJson(JsonElement json) {
		set(Enum.valueOf(type, json.getAsString()));
	}
}
