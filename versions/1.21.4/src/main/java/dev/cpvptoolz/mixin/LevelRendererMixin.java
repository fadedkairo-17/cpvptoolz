package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cpvptoolz.module.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

/** Lets the glow module add its crystals and anchors to the game's glowing-outline pass. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@Shadow
	protected abstract boolean shouldShowEntityOutlines();

	@WrapOperation(
			method = {"collectVisibleEntities", "renderEntities"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean cpvptoolz$glowCrystal(Minecraft client, Entity entity, Operation<Boolean> original) {
		return entity instanceof EndCrystal crystal && Modules.GLOW.crystalOutline(crystal) != 0 || original.call(client, entity);
	}

	@ModifyExpressionValue(
			method = "renderEntities",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getTeamColor()I"))
	private int cpvptoolz$colorCrystal(int color, @Local Entity entity) {
		int outline = entity instanceof EndCrystal crystal ? Modules.GLOW.crystalOutline(crystal) : 0;
		return outline != 0 ? outline : color;
	}

	/** The outline pass only runs when an entity glows, and anchors aren't entities. */
	@ModifyReturnValue(method = "collectVisibleEntities", at = @At("RETURN"))
	private boolean cpvptoolz$outlineAnchors(boolean anyGlowing) {
		return anyGlowing || Modules.GLOW.isEnabled() && Modules.GLOW.visibleAnchorCount() > 0 && shouldShowEntityOutlines();
	}
}
