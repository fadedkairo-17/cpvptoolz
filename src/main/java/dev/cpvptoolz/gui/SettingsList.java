package dev.cpvptoolz.gui;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.setting.EnumSetting;
import dev.cpvptoolz.setting.NumberSetting;
import dev.cpvptoolz.setting.Setting;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The selected module's settings, as the same buttons and sliders the game's own options screens use. */
final class SettingsList extends ContainerObjectSelectionList<SettingsList.Row> {
	private static final int ROW_HEIGHT = 24;
	private static final int LINE_HEIGHT = 10;

	private Module module;
	private Button keyButton;
	private boolean waitingForKey;

	SettingsList(Minecraft client, int x, int y, int width, int height) {
		super(client, width, height, y, ROW_HEIGHT);
		setX(x);
	}

	void show(Module module) {
		this.module = module;
		waitingForKey = false;
		clearEntries();
		setScrollAmount(0.0);

		List<FormattedCharSequence> description = minecraft.font.split(Component.literal(module.description()), getRowWidth());
		addEntry(new TitleRow(Component.literal(module.name()), description), 20 + description.size() * LINE_HEIGHT);

		for (Setting<?> setting : module.settings()) {
			addEntry(new WidgetRow(widgetFor(setting)));
		}

		keyButton = Button.builder(Component.empty(), button -> {
			waitingForKey = true;
			updateKeyLabel();
		}).build();
		updateKeyLabel();
		addEntry(new WidgetRow(keyButton));
	}

	private static AbstractWidget widgetFor(Setting<?> setting) {
		return switch (setting) {
			case BoolSetting bool -> CycleButton.onOffBuilder(bool.get())
					.create(Component.literal(bool.name()), (button, value) -> bool.set(value));
			case EnumSetting<?> choice -> cycleButton(choice);
			case NumberSetting number -> new NumberSlider(number);
			case ColorSetting color -> new ColorSlider(color);
			default -> throw new IllegalStateException("No widget for " + setting.key());
		};
	}

	private static <E extends Enum<E>> CycleButton<E> cycleButton(EnumSetting<E> setting) {
		return CycleButton.<E>builder(value -> Component.literal(EnumSetting.display(value)), setting.get())
				.withValues(setting.values())
				.create(Component.literal(setting.name()), (button, value) -> setting.set(value));
	}

	// Toggle key

	private void updateKeyLabel() {
		Component key = module.toggleKey().getTranslatedKeyMessage();

		if (waitingForKey) {
			// Same markers the Controls screen puts around the key being changed.
			key = Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <").withStyle(ChatFormatting.YELLOW);
		}

		keyButton.setMessage(Component.literal("Toggle Key: ").append(key));
	}

	void stopWaitingForKey() {
		if (waitingForKey) {
			waitingForKey = false;
			updateKeyLabel();
		}
	}

	/** Takes the next key press while the toggle key button is waiting. Escape clears the key. */
	boolean captureKey(KeyEvent event) {
		if (!waitingForKey) {
			return false;
		}

		module.toggleKey().setKey(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
		KeyMapping.resetMapping();
		minecraft.options.save();
		stopWaitingForKey();
		return true;
	}

	@Override
	public int getRowWidth() {
		return Math.min(200, width - 20);
	}

	@Override
	protected int scrollBarX() {
		return getRight() - SCROLLBAR_WIDTH;
	}

	abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
	}

	private final class TitleRow extends Row {
		private final Component title;
		private final List<FormattedCharSequence> description;

		private TitleRow(Component title, List<FormattedCharSequence> description) {
			this.title = title;
			this.description = description;
		}

		@Override
		public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			graphics.drawCenteredString(minecraft.font, title, getContentXMiddle(), getContentY() + 2, 0xFFFFFFFF);
			int y = getContentY() + 15;

			for (FormattedCharSequence line : description) {
				graphics.drawCenteredString(minecraft.font, line, getContentXMiddle(), y, 0xFFD0D0D0);
				y += LINE_HEIGHT;
			}
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of();
		}
	}

	private static final class WidgetRow extends Row {
		private final AbstractWidget widget;

		private WidgetRow(AbstractWidget widget) {
			this.widget = widget;
		}

		@Override
		public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			widget.setRectangle(getWidth(), 20, getX(), getContentY());
			widget.render(graphics, mouseX, mouseY, partialTick);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(widget);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(widget);
		}
	}

	private static final class NumberSlider extends AbstractSliderButton {
		private final NumberSetting setting;

		private NumberSlider(NumberSetting setting) {
			super(0, 0, 200, 20, Component.empty(), setting.sliderPosition());
			this.setting = setting;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(setting.name() + ": " + setting.display()));
		}

		@Override
		protected void applyValue() {
			// The handle isn't snapped to the setting's steps: arrow keys move it by less than one step at a time.
			setting.setFromSlider((float) value);
		}
	}

	/** A slider over the hue bar, with its label written in the color it is set to. */
	private static final class ColorSlider extends AbstractSliderButton {
		private static final int BAR_HEIGHT = 4;

		private final ColorSetting setting;

		private ColorSlider(ColorSetting setting) {
			super(0, 0, 200, 20, Component.empty(), setting.sliderPosition());
			this.setting = setting;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(setting.name()).withColor(setting.get()));
		}

		@Override
		protected void applyValue() {
			setting.setFromSlider((float) value);
		}

		@Override
		public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
			super.renderWidget(graphics, mouseX, mouseY, partialTick);
			int left = getX() + HANDLE_WIDTH / 2;
			int length = getWidth() - HANDLE_WIDTH;
			int top = getBottom() - BAR_HEIGHT - 2;

			for (int i = 0; i < length; i++) {
				graphics.fill(left + i, top, left + i + 1, top + BAR_HEIGHT, 0xFF000000 | ColorSetting.colorAt(i / (float) length));
			}

			int marker = left + (int) (value * length);
			graphics.fill(marker - 2, top - 1, marker + 2, top + BAR_HEIGHT + 1, 0xFF000000);
			graphics.fill(marker - 1, top, marker + 1, top + BAR_HEIGHT, 0xFFFFFFFF);
		}
	}
}
