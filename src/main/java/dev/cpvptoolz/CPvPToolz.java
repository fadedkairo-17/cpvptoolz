package dev.cpvptoolz;

import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.cpvptoolz.gui.AnchorBlastRenderer;
import dev.cpvptoolz.gui.ModuleScreen;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.hud.HudModule;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Entry point. Everything in this mod is client-side display only: it never sends a packet,
 * presses a button or moves the camera for the player.
 */
public final class CPvPToolz implements ClientModInitializer {
	public static final String MOD_ID = "cpvptoolz";
	public static final Logger LOGGER = LoggerFactory.getLogger("CPvPToolz");

	private static KeyMapping menuKey;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static KeyMapping menuKey() {
		return menuKey;
	}

	@Override
	public void onInitializeClient() {
		registerKeys();
		Config.load();
		SpecialGuiElementRegistry.register(context -> new AnchorBlastRenderer(context.vertexConsumers()));

		ClientTickEvents.END_CLIENT_TICK.register(CPvPToolz::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> Modules.ALL.forEach(Module::clear)));

		WorldRenderEvents.END_EXTRACTION.register(context -> {
			Modules.GLOW.extract(context);
			Modules.CRYSTAL_SPOT.extract();
		});
		WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
			Modules.GLOW.submit(context);
			Modules.CRYSTAL_SPOT.submit(context);
		});
		WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> !Modules.CRYSTAL_SPOT.isShowing());

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("hud"), CPvPToolz::drawHud);
	}

	private static void drawHud(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || client.options.hideGui) {
			return;
		}

		for (Module module : Modules.ALL) {
			if (module instanceof HudModule hud && hud.isEnabled()) {
				hud.renderInGame(graphics, client);
			}
		}
	}

	private static void registerKeys() {
		KeyMapping.Category category = KeyMapping.Category.register(id("main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.cpvptoolz.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category, 0));

		int order = 1;

		for (Module module : Modules.ALL) {
			module.bindToggleKey(KeyBindingHelper.registerKeyBinding(new KeyMapping(
					"key.cpvptoolz.toggle." + module.id(), InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), category, order++)));
		}
	}

	private static void tick(Minecraft client) {
		while (menuKey.consumeClick()) {
			if (client.screen == null) {
				client.setScreen(new ModuleScreen(null));
			}
		}

		for (Module module : Modules.ALL) {
			while (module.toggleKey().consumeClick()) {
				module.toggle();
				Config.save();
				client.gui.setOverlayMessage(Component.literal(module.name() + ": ")
						.append(Component.literal(module.isEnabled() ? "ON" : "OFF")
								.withStyle(module.isEnabled() ? ChatFormatting.GREEN : ChatFormatting.RED)), false);
			}

			if (module.isEnabled() && client.level != null && client.player != null) {
				module.tick(client);
			}
		}
	}
}
