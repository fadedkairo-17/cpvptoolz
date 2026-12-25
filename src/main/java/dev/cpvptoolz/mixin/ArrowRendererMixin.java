package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.combat.ArrowHitboxes;
import dev.cpvptoolz.util.Colors;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

@Mixin(ArrowRenderer.class)
abstract class ArrowRendererMixin {
	@Unique
	private static final String SUBMIT = "submit(Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V";

	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;F)V",
			at = @At("TAIL"))
	private void cpvptoolz$extractLook(AbstractArrow arrow, ArrowRenderState state, float partialTick, CallbackInfo ci) {
		Modules.ARROW_HITBOXES.extract(arrow, state);
	}

	@Inject(method = SUBMIT, at = @At("HEAD"))
	private void cpvptoolz$submitBox(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		ArrowHitboxes.Look look = ArrowHitboxes.lookOf(state);

		if (look != null && look.boxed()) {
			Modules.ARROW_HITBOXES.submitBox(look, state, poseStack, collector);
		}
	}

	@WrapOperation(
			method = SUBMIT,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
	private <S> void cpvptoolz$tintArrow(SubmitNodeCollector collector, Model<? super S> model, S renderState, PoseStack poseStack, RenderType renderType,
			int light, int overlay, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original,
			@Local(argsOnly = true) ArrowRenderState state) {
		ArrowHitboxes.Look look = ArrowHitboxes.lookOf(state);

		if (look != null && look.tinted()) {
			// The tint multiplies a fairly dark texture, so lift it a little to keep the colour readable.
			int tint = 0xFF000000 | Colors.lighten(look.rgb(), 0.15F);
			collector.submitModel(model, renderState, poseStack, renderType, light, overlay, tint, null, outline, crumbling);
		} else {
			original.call(collector, model, renderState, poseStack, renderType, light, overlay, outline, crumbling);
		}
	}
}
