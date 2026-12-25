package dev.cpvptoolz.util;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/** Stands in for the draw queue newer versions have: same call, but it draws right away. */
public record GeometryDrawer(MultiBufferSource buffers) {
	private static final Map<Float, RenderType> LINES = new HashMap<>();
	private static final RenderType FILL = RenderType.create("cpvptoolz_fill", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
			RenderType.CompositeState.builder()
					.setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
					.setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
					.setWriteMaskState(RenderStateShard.COLOR_WRITE)
					.setCullState(RenderStateShard.NO_CULL)
					.createCompositeState(false));

	public void submitCustomGeometry(PoseStack poseStack, RenderType type, BiConsumer<PoseStack.Pose, VertexConsumer> shape) {
		shape.accept(poseStack.last(), buffers.getBuffer(type));
	}

	/** The game's own debug quads also fill the depth buffer, which would hide whatever is behind the see-through box. */
	public static RenderType fill() {
		return FILL;
	}

	/** The game's own line type, but with a chosen width. */
	public static RenderType lines(float width) {
		return LINES.computeIfAbsent(width, key -> RenderType.create("cpvptoolz_lines_" + key, DefaultVertexFormat.POSITION_COLOR_NORMAL,
				VertexFormat.Mode.LINES, 1536, RenderType.CompositeState.builder()
						.setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
						.setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(key)))
						.setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
						.setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
						.setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
						.setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
						.setCullState(RenderStateShard.NO_CULL)
						.createCompositeState(false)));
	}
}
