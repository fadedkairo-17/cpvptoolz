package dev.cpvptoolz.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.util.LightCoordsUtil;

/** Draws real 3D blocks for the menu logo, the same way the game draws the player in the inventory screen. */
public final class AnchorBlastRenderer extends PictureInPictureRenderer<AnchorBlastState> {
	private static final BlockDisplayContext IN_LOGO = BlockDisplayContext.create();

	public AnchorBlastRenderer(MultiBufferSource.BufferSource bufferSource) {
		super(bufferSource);
	}

	@Override
	public Class<AnchorBlastState> getRenderStateClass() {
		return AnchorBlastState.class;
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		// The canvas starts at the top of the screen, so the logo's height is also its offset into the canvas.
		return 0.0F;
	}

	@Override
	protected void renderToTexture(AnchorBlastState state, PoseStack poseStack) {
		Minecraft client = Minecraft.getInstance();
		client.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
		FeatureRenderDispatcher features = client.gameRenderer.getFeatureRenderDispatcher();
		SubmitNodeCollector collector = features.getSubmitNodeStorage();
		BlockModelResolver models = new BlockModelResolver(client.getModelManager());
		poseStack.translate(0.0F, state.centerY() / state.scale(), 0.0F);
		poseStack.scale(1.0F, -1.0F, -1.0F);

		for (AnchorBlastState.Cube cube : state.cubes()) {
			poseStack.pushPose();
			poseStack.translate(cube.position().x, cube.position().y, cube.position().z);
			poseStack.mulPose(cube.rotation());
			poseStack.scale(cube.scale(), cube.scale(), cube.scale());
			poseStack.translate(-0.5F, -0.5F, -0.5F);
			BlockModelRenderState model = new BlockModelRenderState();
			models.update(model, cube.block(), IN_LOGO);
			model.submit(poseStack, collector, LightCoordsUtil.FULL_BRIGHT, cube.overlay(), 0);
			poseStack.popPose();
		}

		features.renderAllFeatures();
	}

	@Override
	protected String getTextureLabel() {
		return "cpvptoolz anchor";
	}
}
