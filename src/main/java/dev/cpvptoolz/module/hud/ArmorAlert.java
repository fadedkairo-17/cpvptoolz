package dev.cpvptoolz.module.hud;

import java.util.ArrayList;
import java.util.List;

import dev.cpvptoolz.gui.Icons;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shows only the armour pieces that are about to break, so it's empty until it matters. */
public final class ArmorAlert extends HudModule {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final int ROW = 18;
	private static final int WIDTH = 46;

	private final NumberSetting threshold = add(new NumberSetting("threshold", "Warn below", 35, 5, 95, 5, "%"));

	private List<Piece> low = List.of();

	private record Piece(ItemStack icon, int percent) {
	}

	public ArmorAlert() {
		super("armor_alert", "Armor Alert", Items.NETHERITE_CHESTPLATE, "Shows armor pieces that are close to breaking.", 0.38F, 0.55F);
	}

	@Override
	public void tick(Minecraft client) {
		List<Piece> found = new ArrayList<>();

		for (EquipmentSlot slot : SLOTS) {
			ItemStack stack = client.player.getItemBySlot(slot);

			if (stack.isDamageableItem()) {
				int percent = Math.round(100.0F * (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage());

				if (percent < threshold.get()) {
					found.add(new Piece(stack.copy(), percent));
				}
			}
		}

		low = found;
	}

	@Override
	public void clear() {
		low = List.of();
	}

	private List<Piece> shown(boolean preview) {
		return preview && low.isEmpty() ? List.of(new Piece(Icons.of(Items.NETHERITE_CHESTPLATE), 12)) : low;
	}

	@Override
	protected boolean hasContent(Minecraft client) {
		return !low.isEmpty();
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

		for (Piece piece : shown(preview)) {
			graphics.renderItem(piece.icon(), 1, y + 1);
			graphics.drawString(client.font, piece.percent() + "%", 20, y + 5, piece.percent() < 15 ? 0xFFFF4040 : 0xFFFFB84D, true);
			y += ROW;
		}
	}
}
