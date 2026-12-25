package dev.cpvptoolz.gui;

import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.state.BlockState;

/** The blocks of the menu logo. Positions are in blocks from the logo's center, y up. */
final class AnchorBlastState {
	record Cube(BlockState block, Vector3f position, Quaternionf rotation, float scale, int overlay) {
	}

	private AnchorBlastState() {
	}

	static void draw(GuiGraphics graphics, List<Cube> cubes, int centerX, int halfWidth, int height, int centerY) {
		graphics.enableScissor(centerX - halfWidth, 0, centerX + halfWidth, height);
		AnchorBlastRenderer.draw(graphics, cubes, centerX, centerY);
		graphics.disableScissor();
	}
}
