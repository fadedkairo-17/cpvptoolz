package dev.cpvptoolz.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cpvptoolz.module.combat.ShieldPainter;
import dev.cpvptoolz.module.combat.ShieldStatuses;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemDisplayContext;

@Mixin(ShieldSpecialRenderer.class)
abstract class ShieldSpecialRendererMixin {
	@Shadow
	@Final
	private ShieldModel model;

	@Inject(
			method = "render(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V",
			at = @At("TAIL"))
	private void cpvptoolz$drawOverlay(DataComponentMap components, ItemDisplayContext context, PoseStack poseStack,
			MultiBufferSource buffers, int light, int overlay, boolean foil, CallbackInfo ci) {
		if (components instanceof ShieldStatuses.Tinted tinted) {
			ShieldPainter.draw(tinted.argb(), model, poseStack, buffers, light, overlay);
		}
	}
}
