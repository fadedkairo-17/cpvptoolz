package dev.cpvptoolz.gui;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Item icons for screens, which can also be opened from the title screen. */
public final class Icons {
	private Icons() {
	}

	/**
	 * Items only get their components when a world is joined, and a plain stack made before that crashes. On the title
	 * screen the icon gets just the one component that says how it looks.
	 */
	public static ItemStack of(Item item) {
		Holder.Reference<Item> holder = item.builtInRegistryHolder();

		if (holder.areComponentsBound()) {
			return new ItemStack(item);
		}

		DataComponentMap look = DataComponentMap.builder().set(DataComponents.ITEM_MODEL, holder.key().identifier()).build();
		return new ItemStack(Holder.direct(item, look), 1);
	}
}
