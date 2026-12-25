package dev.cpvptoolz.gui;

import java.util.List;

import dev.cpvptoolz.Config;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.hud.HudModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag HUD elements around, scroll over one to resize it. Shows sample content for empty ones. */
public final class HudEditScreen extends Screen {
	private final Screen parent;
	private HudModule dragging;
	private double grabX;
	private double grabY;

	public HudEditScreen(Screen parent) {
		super(Component.literal("Move HUD"));
		this.parent = parent;
	}

	private static List<HudModule> elements() {
		List<HudModule> all = Modules.ALL.stream().filter(HudModule.class::isInstance).map(HudModule.class::cast).toList();
		List<HudModule> on = all.stream().filter(HudModule::isEnabled).toList();
		// With everything off there would be nothing to drag, so offer them all.
		return on.isEmpty() ? all : on;
	}

	private HudModule.Bounds bounds(HudModule hud) {
		return hud.bounds(width, height, minecraft, true);
	}

	private HudModule elementAt(double mouseX, double mouseY) {
		HudModule found = null;

		for (HudModule hud : elements()) {
			if (bounds(hud).contains(mouseX, mouseY)) {
				found = hud;
			}
		}

		return found;
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		// A light dim instead of the usual blur, so elements can be lined up with the real HUD.
		graphics.fill(0, 0, width, height, 0x60000000);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		HudModule hovered = dragging != null ? dragging : elementAt(mouseX, mouseY);

		for (HudModule hud : elements()) {
			HudModule.Bounds box = bounds(hud);
			graphics.fill(box.x() - 2, box.y() - 2, box.x() + box.width() + 2, box.y() + box.height() + 2, 0x40000000);
			graphics.renderOutline(box.x() - 3, box.y() - 3, box.width() + 6, box.height() + 6, hud == hovered ? 0xFFFFFFFF : 0xFF808080);
			hud.render(graphics, minecraft, true);
		}

		graphics.drawCenteredString(font, "Drag to move, scroll to resize, Esc when done", width / 2, 12, 0xFFFFFFFF);

		if (hovered != null) {
			graphics.drawCenteredString(font, hovered.name() + " (" + hovered.scale().display() + ")", width / 2, 24, 0xFFFFFF55);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		dragging = elementAt(event.x(), event.y());

		if (dragging != null) {
			grabX = event.x() - bounds(dragging).x();
			grabY = event.y() - bounds(dragging).y();
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (dragging == null) {
			return super.mouseDragged(event, deltaX, deltaY);
		}

		dragging.moveTo((float) (event.x() - grabX), (float) (event.y() - grabY), bounds(dragging), width, height);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		HudModule hud = elementAt(mouseX, mouseY);

		if (hud != null) {
			hud.scale().set(hud.scale().get() + (scrollY > 0 ? 10 : -10));
		}

		return true;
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
