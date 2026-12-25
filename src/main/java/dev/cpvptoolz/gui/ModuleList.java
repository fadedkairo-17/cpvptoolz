package dev.cpvptoolz.gui;

import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.module.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Every module with its icon and a checkbox. Clicking a row shows its settings; the box or a right click toggles it. */
final class ModuleList extends ObjectSelectionList<ModuleList.Row> {
	private static final int ROW_HEIGHT = 20;
	private static final int HEADING_HEIGHT = 15;
	private static final int BOX = 17;

	private final Consumer<Module> onSelect;

	ModuleList(Minecraft client, int x, int y, int width, int height, Module selected, Consumer<Module> onSelect) {
		super(client, width, height, y, ROW_HEIGHT);
		this.onSelect = onSelect;
		setX(x);

		for (Category category : Category.values()) {
			addEntry(new Heading(category), HEADING_HEIGHT);

			for (Module module : Modules.ALL) {
				if (module.category() == category) {
					ModuleRow row = new ModuleRow(module);
					addEntry(row);

					if (module == selected) {
						setSelected(row);
					}
				}
			}
		}
	}

	@Override
	public void setSelected(Row row) {
		// Arrow keys run off the end of the list with null; keep showing the last module instead.
		if (row instanceof ModuleRow module) {
			super.setSelected(row);
			onSelect.accept(module.module);
		}
	}

	@Override
	protected Row nextEntry(ScreenDirection direction) {
		return nextEntry(direction, ModuleRow.class::isInstance);
	}

	@Override
	public int getRowLeft() {
		return getX() + 3;
	}

	@Override
	public int getRowWidth() {
		return width - 12;
	}

	@Override
	protected int scrollBarX() {
		return getRight() - SCROLLBAR_WIDTH;
	}

	abstract static class Row extends ObjectSelectionList.Entry<Row> {
	}

	private final class Heading extends Row {
		private final Component title;

		private Heading(Category category) {
			title = Component.literal(category.title());
		}

		@Override
		public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			graphics.drawCenteredString(minecraft.font, title, getContentXMiddle(), getContentY() + 2, 0xFFFFFFFF);
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			return false;
		}

		@Override
		public Component getNarration() {
			return title;
		}
	}

	private final class ModuleRow extends Row {
		private final Module module;
		private final ItemStack icon;

		private ModuleRow(Module module) {
			this.module = module;
			this.icon = Icons.of(module.icon());
		}

		private int boxX() {
			return getContentRight() - BOX;
		}

		@Override
		public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			int middle = getContentYMiddle();
			graphics.renderItem(icon, getContentX(), middle - 8);

			int textX = getContentX() + 20;
			String name = minecraft.font.plainSubstrByWidth(module.name(), boxX() - 2 - textX);
			graphics.drawString(minecraft.font, name, textX, middle - 4, module.isEnabled() ? 0xFFFFFFFF : 0xFFB0B0B0, true);

			boolean overBox = hovered && mouseX >= boxX();
			String sprite = "widget/checkbox" + (module.isEnabled() ? "_selected" : "") + (overBox ? "_highlighted" : "");
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(sprite), boxX(), middle - BOX / 2, BOX, BOX);
		}

		private void toggle() {
			module.toggle();
			AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT || event.x() >= boxX()) {
				toggle();
			}

			return true;
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			if (event.isSelection()) {
				toggle();
				return true;
			}

			return super.keyPressed(event);
		}

		@Override
		public Component getNarration() {
			return CommonComponents.optionStatus(Component.literal(module.name()), module.isEnabled());
		}
	}
}
