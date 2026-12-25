package dev.cpvptoolz.module.crystal;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;

/** Makes the game run its glowing-outline pass this frame. */
final class OutlinePass {
	private OutlinePass() {
	}

	static void request(WorldExtractionContext context) {
		context.worldState().haveGlowingEntities = true;
	}
}
