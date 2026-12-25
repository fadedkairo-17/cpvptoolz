package dev.cpvptoolz.module.combat;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.CPvPToolz;
import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.setting.NumberSetting;
import dev.cpvptoolz.util.Boxes;
import dev.cpvptoolz.util.Colors;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/** Draws a box around arrows and tints them by their potion. Drawing only: real hit detection is untouched. */
public final class ArrowHitboxes extends Module {
	private static final RenderStateDataKey<Look> LOOK = RenderStateDataKey.create(() -> CPvPToolz.MOD_ID + ":arrow_look");
	private static final int NO_POTION = -1;
	private static final int SPECTRAL = 0xFFE24A;

	private final BoolSetting box = add(new BoolSetting("box", "Show hitbox", true));
	private final BoolSetting tint = add(new BoolSetting("tint", "Color the arrow", true));
	private final BoolSetting vivid = add(new BoolSetting("vivid", "Vivid colors", true));
	private final BoolSetting plainArrows = add(new BoolSetting("plainArrows", "Box plain arrows", true));
	private final ColorSetting plainColor = add(new ColorSetting("plainColor", "Plain arrow color", 0xFFFFFF));
	private final BoolSetting hideLanded = add(new BoolSetting("hideLanded", "Hide once landed", true));
	private final NumberSetting fill = add(new NumberSetting("fill", "Fill", 25, 0, 80, 5, "%"));
	private final NumberSetting lineWidth = add(new NumberSetting("lineWidth", "Line width", 3, 1, 8, 1, "px"));
	private final NumberSetting boxSize = add(new NumberSetting("boxSize", "Drawn box size", 100, 50, 200, 10, "%"));

	public ArrowHitboxes() {
		super("arrow_hitboxes", "Arrow Hitboxes", Category.COMBAT, Items.TIPPED_ARROW,
				"Boxes around arrows, colored by the potion on the tip.", true);
	}

	/** What to draw for one arrow this frame. */
	public record Look(int rgb, boolean tinted, boolean boxed) {
	}

	public static Look lookOf(ArrowRenderState state) {
		return state.getData(LOOK);
	}

	public void extract(AbstractArrow arrow, ArrowRenderState state) {
		state.setData(LOOK, isEnabled() ? look(arrow) : null);
	}

	/** Null when this arrow should look vanilla. */
	public Look look(AbstractArrow arrow) {
		boolean landed = arrow.isInGround() && hideLanded.get();
		int potion = arrow instanceof Arrow tipped ? tipped.getColor() : NO_POTION;

		if (potion != NO_POTION) {
			int rgb = potion & 0xFFFFFF;
			return new Look(vivid.get() ? Colors.vivid(rgb) : rgb, tint.get(), box.get() && !landed);
		}

		if (arrow instanceof SpectralArrow) {
			return new Look(SPECTRAL, false, box.get() && !landed);
		}

		return plainArrows.get() ? new Look(plainColor.get(), false, box.get() && !landed) : null;
	}

	/** The pose is at the arrow's feet, so the box lines up with the interpolated arrow rather than its last tick. */
	public void submitBox(Look look, ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		double half = state.boundingBoxWidth / 2.0;
		double height = state.boundingBoxHeight;
		AABB hitbox = new AABB(-half, 0.0, -half, half, height, half)
				.inflate(half * (boxSize.percent() - 1.0F), height / 2.0 * (boxSize.percent() - 1.0F), half * (boxSize.percent() - 1.0F));
		int line = 0xFF000000 | look.rgb();
		int face = Math.round(fill.percent() * 255.0F) << 24 | look.rgb();
		float width = lineWidth.get();

		if (fill.get() > 0) {
			collector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, out) -> Boxes.fill(pose, out, hitbox, face));
		}

		collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, out) -> Boxes.lines(pose, out, hitbox, line, width));
	}
}
