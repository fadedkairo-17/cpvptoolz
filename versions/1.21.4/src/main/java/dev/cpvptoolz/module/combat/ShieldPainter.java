package dev.cpvptoolz.module.combat;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.CPvPToolz;

import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;

/**
 * Lays a see-through colour over a shield, so its own texture and any banner design stay visible.
 *
 * <p>The colour is drawn the way the game draws a banner layer, with a plain white design that covers the whole
 * shield. Those layers wait in a buffer of their own, so anything drawn differently would end up under the banner.
 */
public final class ShieldPainter {
	private static final Material WHITE = new Material(Sheets.SHIELD_SHEET, CPvPToolz.id("entity/shield/white"));

	private ShieldPainter() {
	}

	public static void draw(int argb, ShieldModel model, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
		poseStack.pushPose();
		poseStack.scale(1.0F, -1.0F, -1.0F);
		model.renderToBuffer(poseStack, WHITE.buffer(buffers, RenderType::entityNoOutline), light, overlay, argb);
		poseStack.popPose();
	}
}
