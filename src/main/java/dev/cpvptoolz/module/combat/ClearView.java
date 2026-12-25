package dev.cpvptoolz.module.combat;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.EnumSetting;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.world.item.Items;

/** Cuts down the effects that cover the screen in a crystal fight. */
public final class ClearView extends Module {
	public enum Explosions {
		VANILLA,
		SMALL,
		HIDDEN
	}

	/** Distance from the bottom of the screen to the average flame tip, in the overlay's own units. */
	private static final float FIRE_HEIGHT = 0.35F;
	/** Distance from the bottom of the screen to the top edge of the overlay. */
	private static final float FIRE_HIDDEN = 0.55F;

	private final EnumSetting<Explosions> explosions = add(new EnumSetting<>("explosions", "Explosion particles", Explosions.SMALL));
	private final NumberSetting fire = add(new NumberSetting("fire", "Fire height", 40, 0, 100, 5, "%"));
	private final NumberSetting totem = add(new NumberSetting("totem", "Totem pop size", 40, 0, 100, 5, "%"));
	private final BoolSetting ownTotemParticles = add(new BoolSetting("hideOwnTotemParticles", "Hide own totem particles", true));

	public ClearView() {
		super("clear_view", "Clear View", Category.COMBAT, Items.SPYGLASS,
				"Lower fire, a smaller totem pop and lighter explosions.", false);
	}

	public Explosions explosions() {
		return isEnabled() ? explosions.get() : Explosions.VANILLA;
	}

	/** How far to push the fire overlay down so the flames keep the chosen share of their usual height. */
	public float fireOffset() {
		if (!isEnabled()) {
			return 0.0F;
		}

		// At 0% even the tallest flicker has to stay off screen.
		return fire.get() == 0 ? -FIRE_HIDDEN : (1.0F - fire.percent()) * -FIRE_HEIGHT;
	}

	public float totemScale() {
		return isEnabled() ? totem.percent() : 1.0F;
	}

	public boolean hidesOwnTotemParticles() {
		return isEnabled() && ownTotemParticles.get();
	}
}
