package dev.cpvptoolz.module.hud;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;

/**
 * A module that draws something on the HUD. Its position is kept as a fraction of the free space on
 * each axis, so an element pushed into a corner stays there at any window size or GUI scale.
 */
public abstract class HudModule extends Module {
	private final NumberSetting scale = add(new NumberSetting("scale", "Scale", 100, 50, 200, 10, "%"));
	private final float defaultX;
	private final float defaultY;
	private float anchorX;
	private float anchorY;

	protected HudModule(String id, String name, Item icon, String description, float defaultX, float defaultY) {
		super(id, name, Category.HUD, icon, description, false);
		this.defaultX = defaultX;
		this.defaultY = defaultY;
		this.anchorX = defaultX;
		this.anchorY = defaultY;
	}

	/** Unscaled size. {@code preview} is true in the HUD editor, where sample content is shown. */
	protected abstract int width(Minecraft client, boolean preview);

	protected abstract int height(Minecraft client, boolean preview);

	protected abstract boolean hasContent(Minecraft client);

	protected abstract void draw(GuiGraphics graphics, Minecraft client, boolean preview);

	public final void renderInGame(GuiGraphics graphics, Minecraft client) {
		if (hasContent(client)) {
			render(graphics, client, false);
		}
	}

	public final void render(GuiGraphics graphics, Minecraft client, boolean preview) {
		Bounds bounds = bounds(graphics.guiWidth(), graphics.guiHeight(), client, preview);
		graphics.pose().pushMatrix();
		graphics.pose().translate(bounds.x(), bounds.y());
		graphics.pose().scale(scale.percent(), scale.percent());
		draw(graphics, client, preview);
		graphics.pose().popMatrix();
	}

	public final Bounds bounds(int screenWidth, int screenHeight, Minecraft client, boolean preview) {
		int width = Math.round(width(client, preview) * scale.percent());
		int height = Math.round(height(client, preview) * scale.percent());
		return new Bounds(Math.round((screenWidth - width) * anchorX), Math.round((screenHeight - height) * anchorY), width, height);
	}

	public final void moveTo(float x, float y, Bounds bounds, int screenWidth, int screenHeight) {
		setAnchor(x / Math.max(1, screenWidth - bounds.width()), y / Math.max(1, screenHeight - bounds.height()));
	}

	public final void setAnchor(float x, float y) {
		anchorX = Mth.clamp(x, 0.0F, 1.0F);
		anchorY = Mth.clamp(y, 0.0F, 1.0F);
	}

	public final void resetPosition() {
		setAnchor(defaultX, defaultY);
	}

	public final float anchorX() {
		return anchorX;
	}

	public final float anchorY() {
		return anchorY;
	}

	public final NumberSetting scale() {
		return scale;
	}

	public record Bounds(int x, int y, int width, int height) {
		public boolean contains(double px, double py) {
			return px >= x && px < x + width && py >= y && py < y + height;
		}
	}
}
