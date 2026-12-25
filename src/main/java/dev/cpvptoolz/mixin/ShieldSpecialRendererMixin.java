package dev.cpvptoolz.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.cpvptoolz.module.combat.ShieldPainter;
import dev.cpvptoolz.module.combat.ShieldStatuses;

import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemDisplayContext;

@Mixin(ShieldSpecialRenderer.class)
abstract class ShieldSpecialRendererMixin {
	@Shadow
	@Final
	private MaterialSet materials;

	@Shadow
	@Final
	private ShieldModel model;

	@Inject(
			method = "submit(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
			at = @At("TAIL"))
	private void cpvptoolz$submitOverlay(DataComponentMap components, ItemDisplayContext context, PoseStack poseStack,
			SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline, CallbackInfo ci) {
		if (components instanceof ShieldStatuses.Tinted tinted) {
			ShieldPainter.submit(tinted.argb(), materials, model, poseStack, collector, light, overlay);
		}
	}
}
