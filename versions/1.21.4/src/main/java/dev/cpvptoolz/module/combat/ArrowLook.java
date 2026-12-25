package dev.cpvptoolz.module.combat;

/** Added to the game's arrow render state, which can't carry extra data on its own in this version. */
public interface ArrowLook {
	ArrowHitboxes.Look cpvptoolz$look();

	void cpvptoolz$setLook(ArrowHitboxes.Look look);
}
