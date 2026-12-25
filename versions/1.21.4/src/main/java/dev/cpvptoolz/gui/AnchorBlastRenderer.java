package dev.cpvptoolz.gui;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;

/** Draws real 3D blocks for the menu logo, the same way the game draws the player in the inventory screen. */
final class AnchorBlastRenderer {
	private AnchorBlastRenderer() {
	}

	static void draw(GuiGraphics graphics, List<AnchorBlastState.Cube> cubes, int centerX, int centerY) {
		Minecraft client = Minecraft.getInstance();
		PoseStack poseStack = graphics.pose();

		flatten(graphics);
		Lighting.setupFor3DItems();
		poseStack.pushPose();
		poseStack.translate(centerX, centerY, 0.0F);
		poseStack.scale(AnchorBlast.BLOCK_SIZE, -AnchorBlast.BLOCK_SIZE, AnchorBlast.BLOCK_SIZE);
		graphics.drawSpecial(buffers -> {
			for (AnchorBlastState.Cube cube : cubes) {
				poseStack.pushPose();
				poseStack.translate(cube.position().x, cube.position().y, cube.position().z);
				poseStack.mulPose(cube.rotation());
				poseStack.scale(cube.scale(), cube.scale(), cube.scale());
				poseStack.translate(-0.5F, -0.5F, -0.5F);
				client.getBlockRenderer().renderSingleBlock(cube.block(), poseStack, buffers, LightTexture.FULL_BRIGHT, cube.overlay());
				poseStack.popPose();
			}
		});
		poseStack.popPose();
		flatten(graphics);
	}

	/** Blocks have depth and the rest of the menu is flat. Forgetting the depth keeps either from cutting into the other. */
	private static void flatten(GuiGraphics graphics) {
		graphics.flush();
		RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT);
	}
}
