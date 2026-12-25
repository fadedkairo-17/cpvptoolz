package dev.cpvptoolz.module.combat;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.CPvPToolz;

import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.util.Unit;

/**
 * Lays a see-through colour over a shield, so its own texture and any banner design stay visible.
 *
 * <p>The colour is drawn the way the game draws a banner layer, with a plain white design that covers the whole
 * shield. Those layers wait in a buffer of their own, so anything drawn differently would end up under the banner.
 */
public final class ShieldPainter {
	private static final SpriteId WHITE = Sheets.SHIELD_MAPPER.apply(CPvPToolz.id("white"));
	/** After the shield, up to 16 banner layers and the enchantment glint. */
	private static final int LAST = 20;

	private ShieldPainter() {
	}

	public static void submit(int argb, SpriteGetter sprites, ShieldModel model, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
		collector.order(LAST).submitModel(model, Unit.INSTANCE, poseStack, WHITE.renderType(RenderTypes::bannerPattern),
				light, overlay, argb, sprites.get(WHITE), 0, null);
	}
}
