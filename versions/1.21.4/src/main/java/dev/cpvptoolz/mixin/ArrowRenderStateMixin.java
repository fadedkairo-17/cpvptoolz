package dev.cpvptoolz.mixin;

import dev.cpvptoolz.module.combat.ArrowHitboxes;
import dev.cpvptoolz.module.combat.ArrowLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.entity.state.ArrowRenderState;

@Mixin(ArrowRenderState.class)
abstract class ArrowRenderStateMixin implements ArrowLook {
	@Unique
	private ArrowHitboxes.Look cpvptoolz$look;

	@Override
	public ArrowHitboxes.Look cpvptoolz$look() {
		return cpvptoolz$look;
	}

	@Override
	public void cpvptoolz$setLook(ArrowHitboxes.Look look) {
		cpvptoolz$look = look;
	}
}
