package dev.cpvptoolz.gui;

import com.mojang.blaze3d.platform.cursor.CursorTypes;

import dev.cpvptoolz.CPvPToolz;
import dev.cpvptoolz.Config;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.hud.HudModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The mod's menu, laid out like the game's own two-list screens: modules left, settings right. */
public final class ModuleScreen extends Screen {
	private static final int HEADER = 52;
	private static final int FOOTER = 33;
	private static final int GAP = 6;
	private static final int BUTTON_WIDTH = 98;

	/** Remembered so reopening the menu mid-fight lands on the same module. */
	private static Module selected = Modules.ALL.getFirst();

	private final Screen parent;
	private final AnchorBlast anchor = new AnchorBlast();
	private SettingsList settings;

	public ModuleScreen(Screen parent) {
		super(Component.literal("CPvPToolz"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int total = Math.min(width - 12, 440);
		int left = (width - total) / 2;
		int listWidth = Math.min(192, total * 46 / 100);
		int listHeight = height - HEADER - FOOTER;

		settings = new SettingsList(minecraft, left + listWidth + GAP, HEADER, total - listWidth - GAP, listHeight);
		settings.show(selected);
		addRenderableWidget(new ModuleList(minecraft, left, HEADER, listWidth, listHeight, selected, this::select));
		addRenderableWidget(settings);

		int buttonsLeft = width / 2 - (BUTTON_WIDTH * 3 + 16) / 2;
		int buttonY = height - FOOTER + 7;
		addRenderableWidget(Button.builder(Component.literal("Move HUD..."), button -> minecraft.setScreen(new HudEditScreen(this)))
				.bounds(buttonsLeft, buttonY, BUTTON_WIDTH, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Reset Module"), button -> resetSelected())
				.bounds(buttonsLeft + BUTTON_WIDTH + 8, buttonY, BUTTON_WIDTH, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
				.bounds(buttonsLeft + (BUTTON_WIDTH + 8) * 2, buttonY, BUTTON_WIDTH, 20).build());
	}

	private void select(Module module) {
		if (selected != module) {
			selected = module;
			settings.show(module);
		}
	}

	private void resetSelected() {
		selected.resetToDefaults();

		if (selected instanceof HudModule hud) {
			hud.resetPosition();
		}

		settings.show(selected);
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.renderBackground(graphics, mouseX, mouseY, partialTick);
		// Part of the background, so flying debris passes behind the lists and never covers a setting.
		anchor.render(graphics, font, width);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (anchor.isOver(mouseX, mouseY, width)) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		settings.stopWaitingForKey();

		if (anchor.isOver(event.x(), event.y(), width)) {
			return anchor.detonate();
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (settings.captureKey(event)) {
			return true;
		}

		if (CPvPToolz.menuKey().matches(event)) {
			onClose();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
