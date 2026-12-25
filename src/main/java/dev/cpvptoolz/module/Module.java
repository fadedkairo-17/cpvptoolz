package dev.cpvptoolz.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.cpvptoolz.setting.Setting;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;

/** A feature that can be switched on and off on its own. */
public abstract class Module {
	private final String id;
	private final String name;
	private final String description;
	private final Category category;
	private final Item icon;
	private final boolean enabledByDefault;
	private final List<Setting<?>> settings = new ArrayList<>();
	private boolean enabled;
	private KeyMapping toggleKey;

	protected Module(String id, String name, Category category, Item icon, String description, boolean enabledByDefault) {
		this.id = id;
		this.name = name;
		this.category = category;
		this.icon = icon;
		this.description = description;
		this.enabledByDefault = enabledByDefault;
		this.enabled = enabledByDefault;
	}

	protected final <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	/** Called once per client tick while a world is loaded and the module is on. */
	public void tick(Minecraft client) {
	}

	/** Called when the module is switched off or the player leaves a world. Drop any cached state here. */
	public void clear() {
	}

	public final void setEnabled(boolean enabled) {
		if (this.enabled != enabled) {
			this.enabled = enabled;

			if (!enabled) {
				clear();
			}
		}
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final void resetToDefaults() {
		settings.forEach(Setting::reset);
		setEnabled(enabledByDefault);
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final String id() {
		return id;
	}

	public final String name() {
		return name;
	}

	public final String description() {
		return description;
	}

	public final Category category() {
		return category;
	}

	public final Item icon() {
		return icon;
	}

	public final List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public final KeyMapping toggleKey() {
		return toggleKey;
	}

	public final void bindToggleKey(KeyMapping toggleKey) {
		this.toggleKey = toggleKey;
	}
}
