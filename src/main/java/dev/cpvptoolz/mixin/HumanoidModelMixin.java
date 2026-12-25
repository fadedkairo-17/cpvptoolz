package dev.cpvptoolz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import dev.cpvptoolz.module.Modules;
import dev.cpvptoolz.module.combat.OneHandedCrossbow;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
	@Shadow
	@Final
	public ModelPart head;

	@WrapOperation(
			method = {"poseRightArm", "poseLeftArm"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;animateCrossbowHold(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;Z)V"))
	private void cpvptoolz$holdOneHanded(ModelPart right, ModelPart left, ModelPart head, boolean rightHanded,
			Operation<Void> original, @Local(argsOnly = true) HumanoidRenderState state) {
		ModelPart free = rightHanded ? left : right;
		OneHandedCrossbow.ArmRotation before = OneHandedCrossbow.ArmRotation.of(free);
		original.call(right, left, head, rightHanded);

		if (Modules.ONE_HANDED_CROSSBOW.usesOneArm(state)) {
			OneHandedCrossbow.releaseFreeArm(free, before, rightHanded ? state.leftArmPose : state.rightArmPose);
		}
	}

	@WrapOperation(
			method = {"poseRightArm", "poseLeftArm"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;animateCrossbowCharge(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;FFZ)V"))
	private void cpvptoolz$reloadOneHanded(ModelPart right, ModelPart left, float duration, float ticks, boolean rightHanded,
			Operation<Void> original, @Local(argsOnly = true) HumanoidRenderState state) {
		ModelPart free = rightHanded ? left : right;
		OneHandedCrossbow.ArmRotation before = OneHandedCrossbow.ArmRotation.of(free);
		original.call(right, left, duration, ticks, rightHanded);

		if (Modules.ONE_HANDED_CROSSBOW.usesOneArm(state)) {
			OneHandedCrossbow.poseReloadingArm(rightHanded ? right : left, this.head, rightHanded);
			OneHandedCrossbow.releaseFreeArm(free, before, rightHanded ? state.leftArmPose : state.rightArmPose);
		}
	}
}
