package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

@Mixin(EndCrystalRenderer.class)
abstract class EndCrystalRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;F)V",
			at = @At("TAIL"))
	private void cpvptoolz$glow(EndCrystal crystal, EndCrystalRenderState state, float partialTick, CallbackInfo ci) {
		int outline = Modules.GLOW.crystalOutline(crystal);

		if (outline != 0) {
			state.outlineColor = outline;
		}
	}

	@WrapOperation(
			method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
	private void cpvptoolz$resize(PoseStack poseStack, float x, float y, float z, Operation<Void> original) {
		float size = Modules.STEADY_CRYSTALS.sizeMultiplier();
		original.call(poseStack, x * size, y * size, z * size);
	}
}
