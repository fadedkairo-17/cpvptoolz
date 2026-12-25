package dev.cpvptoolz.module.crystal;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.world.item.Items;

/** Stops crystals bobbing and spinning so they are easier to aim at. The hitbox doesn't change. */
public final class SteadyCrystals extends Module {
	/** Height the crystal rests at: the lowest point of vanilla's bob, closest to its real hitbox. */
	private static final float RESTING_HEIGHT = -1.4F;

	private final BoolSetting stopBob = add(new BoolSetting("stopBob", "Stop bobbing", true));
	private final NumberSetting spin = add(new NumberSetting("spin", "Spin speed", 0, 0, 200, 10, "%"));
	private final NumberSetting size = add(new NumberSetting("size", "Size", 100, 40, 120, 5, "%"));

	public SteadyCrystals() {
		super("steady_crystals", "Steady Crystals", Category.CRYSTAL, Items.END_CRYSTAL,
				"Crystals stop bobbing and spinning. Looks only.", false);
	}

	public float height(float vanilla) {
		return isEnabled() && stopBob.get() ? RESTING_HEIGHT : vanilla;
	}

	public float spinMultiplier() {
		return isEnabled() ? spin.percent() : 1.0F;
	}

	public float sizeMultiplier() {
		return isEnabled() ? size.percent() : 1.0F;
	}
}
