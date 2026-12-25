package dev.cpvptoolz.gui;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Item icons for screens, which can also be opened from the title screen. */
public final class Icons {
	private Icons() {
	}

	public static ItemStack of(Item item) {
		return new ItemStack(item);
	}
}
