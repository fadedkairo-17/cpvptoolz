package dev.cpvptoolz.module.hud;

import java.util.ArrayList;
import java.util.List;

import dev.cpvptoolz.gui.Icons;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.EnumSetting;
import dev.cpvptoolz.util.Inventories;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Running count of everything a crystal kit burns through. */
public final class SupplyHud extends HudModule {
	public enum Direction {
		GRID,
		HORIZONTAL,
		VERTICAL
	}

	private static final int CELL = 20;
	/** Two short rows stay clear of the hotbar even at large GUI scales. */
	private static final int GRID_COLUMNS = 4;

	private final EnumSetting<Direction> direction = add(new EnumSetting<>("direction", "Layout", Direction.GRID));
	private final BoolSetting hideEmpty = add(new BoolSetting("hideEmpty", "Hide items I don't have", true));

	private List<Supply> supplies = List.of();

	/** An item and the count at which it turns red. */
	private record Kind(Item item, int low) {
	}

	private record Supply(ItemStack icon, int count, boolean low) {
	}

	/** Built on first use because item stacks can't be created while the game is still starting up. */
	private static final class Kinds {
		private static final List<Kind> ALL = List.of(
				new Kind(Items.TOTEM_OF_UNDYING, 2),
				new Kind(Items.END_CRYSTAL, 32),
				new Kind(Items.OBSIDIAN, 32),
				new Kind(Items.RESPAWN_ANCHOR, 16),
				new Kind(Items.GLOWSTONE, 16),
				new Kind(Items.EXPERIENCE_BOTTLE, 32),
				new Kind(Items.GOLDEN_APPLE, 16),
				new Kind(Items.ENDER_PEARL, 4));
	}

	public SupplyHud() {
		super("supply_hud", "Supply HUD", Items.CHEST, "Counts totems, crystals, obsidian, anchors and more.", 0.0F, 1.0F);
	}

	@Override
	public void tick(Minecraft client) {
		List<Supply> found = new ArrayList<>();

		for (Kind kind : Kinds.ALL) {
			int count = Inventories.count(client.player, kind.item());

			if (count > 0 || !hideEmpty.get()) {
				found.add(new Supply(new ItemStack(kind.item()), count, count <= kind.low()));
			}
		}

		supplies = found;
	}

	@Override
	public void clear() {
		supplies = List.of();
	}

	private List<Supply> shown(boolean preview) {
		if (preview && supplies.isEmpty()) {
			return Kinds.ALL.stream().map(kind -> new Supply(Icons.of(kind.item()), 64, false)).toList();
		}

		return supplies;
	}

	@Override
	protected boolean hasContent(Minecraft client) {
		return !supplies.isEmpty();
	}

	@Override
	protected int width(Minecraft client, boolean preview) {
		return columns(shown(preview).size()) * CELL;
	}

	@Override
	protected int height(Minecraft client, boolean preview) {
		int count = shown(preview).size();
		return Mth.positiveCeilDiv(count, columns(count)) * CELL;
	}

	private int columns(int count) {
		return Math.max(1, switch (direction.get()) {
			case GRID -> Math.min(GRID_COLUMNS, count);
			case HORIZONTAL -> count;
			case VERTICAL -> 1;
		});
	}

	@Override
	protected void draw(GuiGraphics graphics, Minecraft client, boolean preview) {
		List<Supply> shown = shown(preview);
		int columns = columns(shown.size());

		for (int i = 0; i < shown.size(); i++) {
			Supply supply = shown.get(i);
			int x = 2 + i % columns * CELL;
			int y = 2 + i / columns * CELL;
			String count = Integer.toString(supply.count());
			graphics.renderItem(supply.icon(), x, y);
			graphics.drawString(client.font, count, x + 17 - client.font.width(count), y + 9, supply.low() ? 0xFFFF5555 : 0xFFFFFFFF, true);
		}
	}
}
