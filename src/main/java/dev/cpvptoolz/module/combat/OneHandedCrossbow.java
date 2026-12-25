package dev.cpvptoolz.module.combat;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.Items;

/** Holds and reloads the crossbow with one arm, so the totem in the other hand stays on screen. */
public final class OneHandedCrossbow extends Module {
	private final BoolSetting showOffhand = add(new BoolSetting("showOffhand", "Keep offhand visible", true));
	private final BoolSetting keepAside = add(new BoolSetting("keepAside", "Don't center when loaded", true));
	private final BoolSetting thirdPerson = add(new BoolSetting("thirdPerson", "Third person pose", true));
	private final BoolSetting otherPlayers = add(new BoolSetting("otherPlayers", "Apply to other players", true));

	public OneHandedCrossbow() {
		super("one_handed_crossbow", "One-Handed Crossbow", Category.COMBAT, Items.CROSSBOW,
				"Hold the crossbow in one hand and keep your totem in view.", true);
	}

	/** Vanilla hides the other hand while a crossbow is loaded or loading. True when it should stay. */
	public boolean showsBothHands(LocalPlayer player) {
		return isEnabled() && showOffhand.get()
				&& (player.getMainHandItem().is(Items.CROSSBOW) || player.getOffhandItem().is(Items.CROSSBOW))
				&& !(player.isUsingItem() && player.getUseItem().is(Items.BOW));
	}

	public boolean keepsLoadedCrossbowAside() {
		return isEnabled() && keepAside.get();
	}

	public boolean usesOneArm(HumanoidRenderState state) {
		if (!isEnabled() || !thirdPerson.get() || !(state instanceof AvatarRenderState avatar)) {
			return false;
		}

		LocalPlayer self = Minecraft.getInstance().player;
		return otherPlayers.get() || self != null && avatar.id == self.getId();
	}

	/** Rotation of an arm, remembered so vanilla's two-handed animation can be undone on the free one. */
	public record ArmRotation(float x, float y, float z) {
		public static ArmRotation of(ModelPart arm) {
			return new ArmRotation(arm.xRot, arm.yRot, arm.zRot);
		}
	}

	/** Puts the free arm back where it was before the crossbow animation, holding its own item normally. */
	public static void releaseFreeArm(ModelPart arm, ArmRotation before, HumanoidModel.ArmPose pose) {
		arm.xRot = before.x();
		arm.yRot = 0.0F;
		arm.zRot = before.z();

		if (pose != HumanoidModel.ArmPose.EMPTY) {
			// Same numbers vanilla uses for an arm carrying an ordinary item.
			arm.xRot = arm.xRot * 0.5F - (float) (Math.PI / 10);
		}
	}

	/** While reloading, vanilla tucks the crossbow against the chest for the other hand to pull. Keep it out in front. */
	public static void poseReloadingArm(ModelPart arm, ModelPart head, boolean rightArm) {
		arm.xRot = -1.05F + head.xRot * 0.5F;
		arm.yRot = (rightArm ? -0.3F : 0.3F) + head.yRot;
	}
}
