package dev.cpvptoolz.module.combat;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.CPvPToolz;

import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;

/**
 * Lays a see-through colour over a shield, so its own texture and any banner design stay visible.
 *
 * <p>The colour is drawn the way the game draws a banner layer, with a plain white design that covers the whole
 * shield. Those layers wait in a buffer of their own, so anything drawn differently would end up under the banner.
 */
public final class ShieldPainter {
	private static final Material WHITE = Sheets.SHIELD_MAPPER.apply(CPvPToolz.id("white"));
	/** After the shield, up to 16 banner layers and the enchantment glint. */
	private static final int LAST = 20;

	private ShieldPainter() {
	}

	public static void submit(int argb, MaterialSet materials, ShieldModel model, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
		TextureAtlasSprite sprite = materials.get(WHITE);
		OrderedSubmitNodeCollector last = collector.order(LAST);

		poseStack.pushPose();
		poseStack.scale(1.0F, -1.0F, -1.0F);
		last.submitModelPart(model.handle(), poseStack, Sheets.shieldSheet(), light, overlay, sprite, false, false, argb, null, 0);
		last.submitModelPart(model.plate(), poseStack, Sheets.shieldSheet(), light, overlay, sprite, false, false, argb, null, 0);
		poseStack.popPose();
	}
}
