package dev.cpvptoolz.module.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dev.cpvptoolz.gui.Icons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Seconds left on pearls, a disabled shield, wind charges and anything else on cooldown. */
public final class CooldownTimer extends HudModule {
	private static final int ROW = 18;
	private static final int WIDTH = 46;

	private List<Row> rows = List.of();

	private record Row(ItemStack icon, int ticks) {
	}

	public CooldownTimer() {
		super("cooldown_timer", "Cooldown Timer", Items.CLOCK, "Seconds left on pearls, shields and other cooldowns.", 0.62F, 0.55F);
	}

	@Override
	public void tick(Minecraft client) {
		ItemCooldowns cooldowns = client.player.getCooldowns();

		if (cooldowns.cooldowns.isEmpty()) {
			rows = List.of();
			return;
		}

		List<Row> found = new ArrayList<>();
		cooldowns.cooldowns.forEach((group, cooldown) -> {
			// A custom cooldown group has no item of its own, so there is no icon to show for it.
			Item item = BuiltInRegistries.ITEM.getOptional(group).orElse(Items.AIR);
			int left = cooldown.endTime - cooldowns.tickCount;

			if (item != Items.AIR && left > 0) {
				found.add(new Row(new ItemStack(item), left));
			}
		});
		rows = found;
	}

	@Override
	public void clear() {
		rows = List.of();
	}

	private List<Row> shown(boolean preview) {
		return preview && rows.isEmpty() ? List.of(new Row(Icons.of(Items.ENDER_PEARL), 14)) : rows;
	}

	@Override
	protected boolean hasContent(Minecraft client) {
		return !rows.isEmpty();
	}

	@Override
	protected int width(Minecraft client, boolean preview) {
		return WIDTH;
	}

	@Override
	protected int height(Minecraft client, boolean preview) {
		return shown(preview).size() * ROW;
	}

	@Override
	protected void draw(GuiGraphics graphics, Minecraft client, boolean preview) {
		int y = 0;

		for (Row row : shown(preview)) {
			graphics.renderItem(row.icon(), 1, y + 1);
			graphics.drawString(client.font, String.format(Locale.ROOT, "%.1fs", row.ticks() / 20.0F), 20, y + 5, 0xFFFFFFFF, true);
			y += ROW;
		}
	}
}
