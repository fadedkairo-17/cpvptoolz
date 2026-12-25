package dev.cpvptoolz.module.crystal;

import dev.cpvptoolz.util.GeometryDrawer;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.util.ARGB;

/** Makes the game run its glowing-outline pass this frame. */
final class OutlinePass {
	private OutlinePass() {
	}

	/** Too late to ask here: LevelRendererMixin has already done it while the game was collecting entities. */
	static void request(WorldRenderContext context) {
	}

	/** Whatever is drawn with this gets an outline in the given colour. */
	static GeometryDrawer drawer(int argb) {
		OutlineBufferSource buffers = Minecraft.getInstance().renderBuffers().outlineBufferSource();
		buffers.setColor(ARGB.red(argb), ARGB.green(argb), ARGB.blue(argb), 255);
		return new GeometryDrawer(buffers);
	}
}
