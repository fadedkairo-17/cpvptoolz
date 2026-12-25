package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.combat.ArrowHitboxes;
import dev.cpvptoolz.util.Colors;
import dev.cpvptoolz.util.GeometryDrawer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.ArrowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.world.entity.projectile.AbstractArrow;

@Mixin(ArrowRenderer.class)
abstract class ArrowRendererMixin {
	@Unique
	private static final String RENDER = "render(Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/projectile/AbstractArrow;Lnet/minecraft/client/renderer/entity/state/ArrowRenderState;F)V",
			at = @At("TAIL"))
	private void cpvptoolz$extractLook(AbstractArrow arrow, ArrowRenderState state, float partialTick, CallbackInfo ci) {
		Modules.ARROW_HITBOXES.extract(arrow, state);
	}

	@Inject(method = RENDER, at = @At("HEAD"))
	private void cpvptoolz$drawBox(ArrowRenderState state, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
		ArrowHitboxes.Look look = ArrowHitboxes.lookOf(state);

		if (look != null && look.boxed()) {
			Modules.ARROW_HITBOXES.submitBox(look, state, poseStack, new GeometryDrawer(buffers));
		}
	}

	@WrapOperation(
			method = RENDER,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ArrowModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
	private void cpvptoolz$tintArrow(ArrowModel model, PoseStack poseStack, VertexConsumer out, int light, int overlay, Operation<Void> original,
			@Local(argsOnly = true) ArrowRenderState state) {
		ArrowHitboxes.Look look = ArrowHitboxes.lookOf(state);

		if (look != null && look.tinted()) {
			// The tint multiplies a fairly dark texture, so lift it a little to keep the colour readable.
			model.renderToBuffer(poseStack, out, light, overlay, 0xFF000000 | Colors.lighten(look.rgb(), 0.15F));
		} else {
			original.call(model, poseStack, out, light, overlay);
		}
	}
}
