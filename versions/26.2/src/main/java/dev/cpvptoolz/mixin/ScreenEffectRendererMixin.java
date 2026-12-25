package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapOperation(
			method = "submitFire",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"))
	private static void cpvptoolz$lowerFire(SubmitNodeCollector collector, PoseStack poseStack, RenderType renderType,
			SubmitNodeCollector.CustomGeometryRenderer flames, Operation<Void> original) {
		poseStack.pushPose();
		poseStack.translate(0.0F, Modules.CLEAR_VIEW.fireOffset(), 0.0F);
		original.call(collector, poseStack, renderType, flames);
		poseStack.popPose();
	}

	@WrapOperation(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void cpvptoolz$shrinkTotem(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
		float size = Modules.CLEAR_VIEW.totemScale();
		original.call(poseStack, x * size, y * size, z * size);
	}
}
