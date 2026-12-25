package dev.cpvptoolz.module.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** What counts as a shield, and how the game tells us that one was stunned. */
public final class Shields {
	/** Every axe disables a shield for five seconds. */
	public static final int STUN_TICKS = 100;
	/** The server sends this about the player whose shield was disabled. */
	public static final byte STUNNED_EVENT = 30;

	private Shields() {
	}

	static boolean isRaised(Player player) {
		return player.isUsingItem() && player.getUseItem().is(Items.SHIELD);
	}
}
