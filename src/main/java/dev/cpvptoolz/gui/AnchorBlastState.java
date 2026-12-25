package dev.cpvptoolz.gui;

import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.world.level.block.state.BlockState;

/** One frame of blocks for {@link AnchorBlastRenderer}. Positions are in blocks from the logo's center, y up. */
record AnchorBlastState(List<Cube> cubes, int x0, int y0, int x1, int y1, int centerY, ScreenRectangle scissorArea, ScreenRectangle bounds)
		implements PictureInPictureRenderState {
	record Cube(BlockState block, Vector3f position, Quaternionf rotation, float scale, int overlay) {
	}

	static AnchorBlastState of(List<Cube> cubes, int x0, int y0, int x1, int y1, int centerY, ScreenRectangle scissor) {
		return new AnchorBlastState(cubes, x0, y0, x1, y1, centerY, scissor, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor));
	}

	@Override
	public float scale() {
		return AnchorBlast.BLOCK_SIZE;
	}
}
