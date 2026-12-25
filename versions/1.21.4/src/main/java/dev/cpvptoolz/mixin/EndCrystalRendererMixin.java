package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cpvptoolz.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.renderer.entity.EndCrystalRenderer;

/** The crystal's glow is in LevelRendererMixin. */
@Mixin(EndCrystalRenderer.class)
abstract class EndCrystalRendererMixin {
	@WrapOperation(
			method = "render(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void cpvptoolz$resize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
		float size = Modules.STEADY_CRYSTALS.sizeMultiplier();
		original.call(poseStack, x * size, y * size, z * size);
	}
}
