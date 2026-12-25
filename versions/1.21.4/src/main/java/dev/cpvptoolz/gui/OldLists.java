package dev.cpvptoolz.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ObjectSelectionList;

/** Gives this version's lists the few things the menu uses from newer ones: rows that know their place, and a taller title row. */
final class OldLists {
	private OldLists() {
	}

	private record Place(int x, int y, int width, int height) {
		private static final Place NOWHERE = new Place(0, 0, 0, 0);
	}

	abstract static class SelectableRow<E extends SelectableRow<E>> extends ObjectSelectionList.Entry<E> {
		private Place place = Place.NOWHERE;

		abstract void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick);

		@Override
		public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
			place = new Place(left, top, width, height);
			renderContent(graphics, mouseX, mouseY, hovered, partialTick);
		}

		int getContentX() {
			return place.x() + 2;
		}

		int getContentY() {
			return place.y();
		}

		int getContentRight() {
			return place.x() + place.width() - 2;
		}

		int getContentXMiddle() {
			return place.x() + place.width() / 2;
		}

		int getContentYMiddle() {
			return place.y() + place.height() / 2;
		}
	}

	abstract static class WidgetRow<E extends WidgetRow<E>> extends ContainerObjectSelectionList.Entry<E> {
		private Place place = Place.NOWHERE;

		abstract void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick);

		@Override
		public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
			place = new Place(left, top, width, height);
			renderContent(graphics, mouseX, mouseY, hovered, partialTick);
		}

		int getX() {
			return place.x();
		}

		int getWidth() {
			return place.width();
		}

		int getContentY() {
			return place.y();
		}

		int getContentXMiddle() {
			return place.x() + place.width() / 2;
		}
	}

	/** Rows all have one height here, so the title and description go in the list's header, which may have its own. */
	abstract static class TitledList<E extends WidgetRow<E>> extends ContainerObjectSelectionList<E> {
		private E title;

		TitledList(Minecraft client, int width, int height, int y, int rowHeight) {
			super(client, width, height, y, rowHeight, 0);
		}

		void addEntry(E title, int height) {
			this.title = title;
			headerHeight = height;
		}

		@Override
		protected void renderHeader(GuiGraphics graphics, int left, int top) {
			if (title != null) {
				title.render(graphics, -1, top, left, getRowWidth(), headerHeight, -1, -1, false, 0.0F);
			}
		}
	}
}
