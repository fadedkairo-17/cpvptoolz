package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.renderer.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
abstract class HandPoseMixin {
	/** Vanilla slides a loaded crossbow to the middle of the screen; reporting it as unloaded here leaves it at the side. */
	@ModifyExpressionValue(
			method = "renderArmWithItem",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CrossbowItem;isCharged(Lnet/minecraft/world/item/ItemStack;)Z"))
	private boolean cpvptoolz$keepCrossbowAside(boolean charged) {
		return charged && !Modules.ONE_HANDED_CROSSBOW.keepsLoadedCrossbowAside();
	}
}
