package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;

@Mixin(FirstPersonHandsAndItems.class)
abstract class HandChoiceMixin {
	@ModifyReturnValue(method = "evaluateWhichHandsToRender", at = @At("RETURN"))
	private static FirstPersonHandsAndItemsRenderState.HandRenderSelection cpvptoolz$keepOffhandVisible(
			FirstPersonHandsAndItemsRenderState.HandRenderSelection original, LocalPlayer player) {
		return Modules.ONE_HANDED_CROSSBOW.showsBothHands(player)
				? FirstPersonHandsAndItemsRenderState.HandRenderSelection.RENDER_BOTH_HANDS : original;
	}
}
