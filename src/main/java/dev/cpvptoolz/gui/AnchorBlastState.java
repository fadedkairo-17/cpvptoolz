package dev.cpvptoolz.gui;

import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.world.level.block.state.BlockState;

/** One frame of blocks for {@link AnchorBlastRenderer}. Positions are in blocks from the logo's center, y up. */
record AnchorBlastState(List<Cube> cubes, int x0, int y0, int x1, int y1, int centerY, ScreenRectangle scissorArea, ScreenRectangle bounds)
		implements PictureInPictureRenderState {
	record Cube(BlockState block, Vector3f position, Quaternionf rotation, float scale, int overlay) {
	}

	/** Draws on a canvas that starts at the top of the screen, reaching {@code halfWidth} to either side of the center. */
	static void draw(GuiGraphics graphics, List<Cube> cubes, int centerX, int halfWidth, int height, int centerY) {
		int left = centerX - halfWidth;
		int right = centerX + halfWidth;
		ScreenRectangle scissor = graphics.scissorStack.peek();
		ScreenRectangle bounds = PictureInPictureRenderState.getBounds(left, 0, right, height, scissor);
		graphics.guiRenderState.submitPicturesInPictureState(new AnchorBlastState(cubes, left, 0, right, height, centerY, scissor, bounds));
	}

	@Override
	public float scale() {
		return AnchorBlast.BLOCK_SIZE;
	}
}
