package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.model.object.crystal.EndCrystalModel;

@Mixin(EndCrystalModel.class)
abstract class EndCrystalModelMixin {
	@Unique
	private static final String SETUP_ANIM = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;)V";

	@ModifyExpressionValue(method = SETUP_ANIM, at = @At(value = "CONSTANT", args = "floatValue=3.0"))
	private float cpvptoolz$spin(float degreesPerTick) {
		return degreesPerTick * Modules.STEADY_CRYSTALS.spinMultiplier();
	}

	@ModifyExpressionValue(
			method = SETUP_ANIM,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EndCrystalRenderer;getY(F)F"))
	private float cpvptoolz$bob(float height) {
		return Modules.STEADY_CRYSTALS.height(height);
	}
}
