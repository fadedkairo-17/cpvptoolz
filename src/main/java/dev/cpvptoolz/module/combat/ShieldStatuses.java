package dev.cpvptoolz.module.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Lays a colour over held shields that shows whether they can block right now.
 *
 * <p>For your own shield the client has the real cooldown. For everyone else it only hears that the shield was
 * disabled, so that starts a timer here. {@link Shields} has the details.
 */
public final class ShieldStatuses extends Module {
	/** The news can arrive before the player is seen lowering the shield, so ignore a raised shield this long. */
	private static final int RAISED_GRACE_TICKS = 10;

	private final ColorSetting readyColor = add(new ColorSetting("readyColor", "Ready", 0x26FF4D));
	private final NumberSetting readyOverlay = add(new NumberSetting("readyOverlay", "Ready opacity", 40, 0, 100, 5, "%"));
	private final ColorSetting stunnedColor = add(new ColorSetting("stunnedColor", "Stunned", 0xFF2626));
	private final NumberSetting stunnedOverlay = add(new NumberSetting("stunnedOverlay", "Stunned opacity", 40, 0, 100, 5, "%"));
	private final BoolSetting own = add(new BoolSetting("own", "My shield", true));
	private final BoolSetting others = add(new BoolSetting("others", "Other players", true));

	private final Map<UUID, Stun> stuns = new HashMap<>();
	private int ticks;

	private record Stun(int start, int end) {
	}

	/** A shield's components with the colour to lay over it, so the colour travels with the queued render. */
	public record Tinted(DataComponentMap components, int argb) implements DataComponentMap {
		@Override
		public <T> T get(DataComponentType<? extends T> type) {
			return components.get(type);
		}

		@Override
		public Set<DataComponentType<?>> keySet() {
			return components.keySet();
		}
	}

	public ShieldStatuses() {
		super("shield_statuses", "Shield Statuses", Category.COMBAT, Items.SHIELD,
				"Shields are green when they can block and red while stunned by an axe.", true);
	}

	@Override
	public void tick(Minecraft client) {
		ticks++;
		stuns.entrySet().removeIf(entry -> {
			Stun stun = entry.getValue();

			if (ticks >= stun.end()) {
				return true;
			}

			Player player = client.level.getPlayerByUUID(entry.getKey());
			// Blocking again, or a fresh life, means the server has already lifted the stun.
			return player != null && (player.isDeadOrDying() || ticks - stun.start() > RAISED_GRACE_TICKS && Shields.isRaised(player));
		});
	}

	@Override
	public void clear() {
		stuns.clear();
	}

	/** Someone's shield was just disabled. Yours is left to the real cooldown. */
	public void stun(Player player, int duration) {
		if (isEnabled() && player != Minecraft.getInstance().player) {
			stuns.put(player.getUUID(), new Stun(ticks, ticks + duration));
		}
	}

	public boolean isStunned(Player player, ItemStack shield) {
		return player == Minecraft.getInstance().player
				? player.getCooldowns().isOnCooldown(shield)
				: stuns.containsKey(player.getUUID());
	}

	/** Attaches a colour to a shield about to be drawn in someone's hand. Icons and dropped shields are left alone. */
	public DataComponentMap tint(DataComponentMap components, ItemStack shield, ItemDisplayContext context, LivingEntity holder) {
		boolean inHand = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
				|| context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;

		if (!isEnabled() || !inHand || !(holder instanceof Player player)
				|| !(player == Minecraft.getInstance().player ? own : others).get()) {
			return components;
		}

		int argb = isStunned(player, shield)
				? stunnedColor.argb(Math.round(stunnedOverlay.percent() * 255.0F))
				: readyColor.argb(Math.round(readyOverlay.percent() * 255.0F));
		return new Tinted(components, argb);
	}
}
