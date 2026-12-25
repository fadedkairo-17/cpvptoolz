package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.renderer.ScreenEffectRenderer;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapOperation(method = "renderFire", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
	private static void cpvptoolz$lowerFire(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
		original.call(poseStack, x, y + Modules.CLEAR_VIEW.fireOffset(), z);
	}

	@WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void cpvptoolz$shrinkTotem(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
		float size = Modules.CLEAR_VIEW.totemScale();
		original.call(poseStack, x * size, y * size, z * size);
	}
}
