package dev.cpvptoolz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.hud.HudModule;
import dev.cpvptoolz.setting.Setting;

import net.fabricmc.loader.api.FabricLoader;

/** Loads and saves config/cpvptoolz.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private Config() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("cpvptoolz.json");
	}

	public static void load() {
		Path file = file();

		if (!Files.exists(file)) {
			return;
		}

		try {
			JsonObject root = GSON.fromJson(Files.readString(file), JsonObject.class);

			if (root != null) {
				read(root);
			}
		} catch (IOException | JsonParseException e) {
			// Keep the broken file so a typo made while hand-editing doesn't wipe everything on the next save.
			CPvPToolz.LOGGER.error("Could not read {}, using defaults. The old file is kept as cpvptoolz.json.broken", file, e);

			try {
				Files.move(file, file.resolveSibling("cpvptoolz.json.broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException moveError) {
				CPvPToolz.LOGGER.error("Could not back up the broken config", moveError);
			}
		}
	}

	public static void save() {
		Path file = file();
		Path temp = file.resolveSibling("cpvptoolz.json.tmp");

		try {
			Files.createDirectories(file.getParent());
			Files.writeString(temp, GSON.toJson(write()));
			Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			CPvPToolz.LOGGER.error("Could not save {}", file, e);
		}
	}

	public static JsonObject write() {
		JsonObject root = new JsonObject();

		for (Module module : Modules.ALL) {
			JsonObject json = new JsonObject();
			json.addProperty("enabled", module.isEnabled());

			for (Setting<?> setting : module.settings()) {
				json.add(setting.key(), setting.toJson());
			}

			if (module instanceof HudModule hud) {
				json.addProperty("hudX", hud.anchorX());
				json.addProperty("hudY", hud.anchorY());
			}

			root.add(module.id(), json);
		}

		return root;
	}

	public static void read(JsonObject root) {
		for (Module module : Modules.ALL) {
			if (!(root.get(module.id()) instanceof JsonObject json)) {
				continue;
			}

			if (json.has("enabled")) {
				module.setEnabled(json.get("enabled").getAsBoolean());
			}

			for (Setting<?> setting : module.settings()) {
				JsonElement value = json.get(setting.key());

				if (value == null) {
					continue;
				}

				try {
					setting.fromJson(value);
				} catch (RuntimeException e) {
					CPvPToolz.LOGGER.warn("Ignoring bad value {} for {}.{}", value, module.id(), setting.key());
				}
			}

			if (module instanceof HudModule hud && json.has("hudX") && json.has("hudY")) {
				hud.setAnchor(json.get("hudX").getAsFloat(), json.get("hudY").getAsFloat());
			}
		}
	}
}
