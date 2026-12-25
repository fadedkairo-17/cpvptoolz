package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The last place that knows both the shield and who is holding it. */
@Mixin(SpecialModelWrapper.class)
abstract class SpecialModelWrapperMixin {
	@Shadow
	@Final
	private SpecialModelRenderer<?> specialRenderer;

	@ModifyExpressionValue(
			method = "update",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/special/SpecialModelRenderer;extractArgument(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/Object;"))
	private Object cpvptoolz$tintShield(Object argument, @Local(argsOnly = true) ItemStack stack,
			@Local(argsOnly = true) ItemDisplayContext context, @Local(argsOnly = true) ItemOwner owner) {
		if (owner != null && specialRenderer instanceof ShieldSpecialRenderer && argument instanceof DataComponentMap components) {
			return Modules.SHIELD_STATUSES.tint(components, stack, context, owner.asLivingEntity());
		}

		return argument;
	}
}
