package dev.cpvptoolz.module.crystal;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;

/** From 26.2 on the game runs its glowing-outline pass by itself whenever something with an outline was submitted. */
final class OutlinePass {
	private OutlinePass() {
	}

	static void request(LevelExtractionContext context) {
	}
}
