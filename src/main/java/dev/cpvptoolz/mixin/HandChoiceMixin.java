package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
abstract class HandChoiceMixin {
	@ModifyReturnValue(method = "evaluateWhichHandsToRender", at = @At("RETURN"))
	private static ItemInHandRenderer.HandRenderSelection cpvptoolz$keepOffhandVisible(
			ItemInHandRenderer.HandRenderSelection original, LocalPlayer player) {
		return Modules.ONE_HANDED_CROSSBOW.showsBothHands(player)
				? ItemInHandRenderer.HandRenderSelection.RENDER_BOTH_HANDS : original;
	}
}
