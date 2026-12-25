package dev.cpvptoolz.util;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Inventories {
	private Inventories() {
	}

	/** Total across the hotbar, main inventory, armour and offhand. */
	public static int count(Player player, Item item) {
		Inventory inventory = player.getInventory();
		int total = 0;

		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);

			if (stack.is(item)) {
				total += stack.getCount();
			}
		}

		return total;
	}
}
