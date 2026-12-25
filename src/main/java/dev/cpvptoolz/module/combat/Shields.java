package dev.cpvptoolz.module.combat;

import dev.cpvptoolz.module.Modules;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;

/**
 * What counts as a shield, and how the game tells us that one was stunned: the server sends nothing but the
 * "shield disabled" sound, played where its owner stands.
 */
public final class Shields {
	/** Every vanilla axe disables a shield for this long. */
	private static final float AXE_STUN_SECONDS = 5.0F;
	private static final double SOUND_RADIUS_SQR = 2.0 * 2.0;

	private Shields() {
	}

	public static void onSound(ClientboundSoundPacket packet) {
		Minecraft client = Minecraft.getInstance();

		if (!Modules.SHIELD_STATUSES.isEnabled() || client.level == null || client.player == null) {
			return;
		}

		Player closest = null;
		BlocksAttacks closestShield = null;
		double closestScore = Double.MAX_VALUE;

		// You are a candidate too, so that your own stun is never pinned on whoever hit you.
		for (Player player : client.level.players()) {
			BlocksAttacks shield = held(player);

			if (shield == null || shield.disableSound().filter(sound -> sound.value().equals(packet.getSound().value())).isEmpty()) {
				continue;
			}

			Vec3 position = player == client.player ? player.position() : player.trackingPosition();
			double distance = position.distanceToSqr(packet.getX(), packet.getY(), packet.getZ());
			double score = distance + (isRaised(player) ? 0.0 : 1.0);

			if (distance <= SOUND_RADIUS_SQR && score < closestScore) {
				closest = player;
				closestShield = shield;
				closestScore = score;
			}
		}

		if (closest != null) {
			Modules.SHIELD_STATUSES.stun(closest, Math.round(AXE_STUN_SECONDS * 20.0F * closestShield.disableCooldownScale()));
		}
	}

	private static BlocksAttacks held(Player player) {
		for (InteractionHand hand : InteractionHand.values()) {
			BlocksAttacks shield = player.getItemInHand(hand).get(DataComponents.BLOCKS_ATTACKS);

			if (shield != null) {
				return shield;
			}
		}

		return null;
	}

	static boolean isRaised(Player player) {
		return player.isUsingItem() && player.getUseItem().has(DataComponents.BLOCKS_ATTACKS);
	}
}
