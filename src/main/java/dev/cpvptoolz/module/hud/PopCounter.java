package dev.cpvptoolz.module.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

/** Counts totem pops for players near you. The server already sends every pop to everyone in range. */
public final class PopCounter extends HudModule {
	private static final int LINE_HEIGHT = 10;

	private final BoolSetting chat = add(new BoolSetting("chat", "Say it in my chat", true));
	private final BoolSetting self = add(new BoolSetting("self", "Count my own pops", true));
	private final NumberSetting lines = add(new NumberSetting("lines", "Players shown", 4, 1, 8, 1, ""));

	private final Map<UUID, Pops> pops = new HashMap<>();
	private long sequence;

	private static final class Pops {
		private final String name;
		private int count;
		private long lastPop;

		private Pops(String name) {
			this.name = name;
		}
	}

	public PopCounter() {
		super("pop_counter", "Pop Counter", Items.WRITABLE_BOOK, "Counts totem pops for you and players nearby.", 0.0F, 0.35F);
	}

	public void onPop(Player player) {
		if (!isEnabled() || !self.get() && player == Minecraft.getInstance().player) {
			return;
		}

		Pops entry = pops.computeIfAbsent(player.getUUID(), id -> new Pops(player.getGameProfile().name()));
		entry.count++;
		entry.lastPop = ++sequence;
		say(entry.name + " popped " + totems(entry.count), ChatFormatting.LIGHT_PURPLE);
	}

	public int popsOf(Player player) {
		Pops entry = pops.get(player.getUUID());
		return entry == null ? 0 : entry.count;
	}

	@Override
	public void tick(Minecraft client) {
		if (pops.isEmpty()) {
			return;
		}

		for (Player player : client.level.players()) {
			if (player.isDeadOrDying()) {
				Pops entry = pops.remove(player.getUUID());

				if (entry != null) {
					say(entry.name + " died after " + totems(entry.count), ChatFormatting.RED);
				}
			}
		}

		// Forget anyone who logged out; people who only ran out of range keep their count.
		for (Iterator<UUID> ids = pops.keySet().iterator(); ids.hasNext();) {
			if (client.getConnection() != null && client.getConnection().getPlayerInfo(ids.next()) == null) {
				ids.remove();
			}
		}
	}

	@Override
	public void clear() {
		pops.clear();
	}

	private static String totems(int count) {
		return count == 1 ? "1 totem" : count + " totems";
	}

	private void say(String message, ChatFormatting color) {
		if (chat.get()) {
			// Added to the local chat window only; nothing is sent to the server.
			Minecraft.getInstance().gui.getChat().addMessage(Component.literal(message).withStyle(color));
		}
	}

	private List<String> rows(boolean preview) {
		if (preview) {
			return List.of("Opponent: 3", "You: 1");
		}

		List<Pops> recent = new ArrayList<>(pops.values());
		recent.sort(Comparator.comparingLong((Pops entry) -> entry.lastPop).reversed());
		return recent.stream().limit(lines.get()).map(entry -> entry.name + ": " + entry.count).toList();
	}

	@Override
	protected boolean hasContent(Minecraft client) {
		return !pops.isEmpty();
	}

	@Override
	protected int width(Minecraft client, boolean preview) {
		int widest = client.font.width("Totem pops");

		for (String row : rows(preview)) {
			widest = Math.max(widest, client.font.width(row));
		}

		return widest + 6;
	}

	@Override
	protected int height(Minecraft client, boolean preview) {
		return (rows(preview).size() + 1) * LINE_HEIGHT + 4;
	}

	@Override
	protected void draw(GuiGraphics graphics, Minecraft client, boolean preview) {
		graphics.fill(0, 0, width(client, preview), height(client, preview), 0x70000000);
		graphics.drawString(client.font, "Totem pops", 3, 3, 0xFFFFD45C, true);
		int y = 3 + LINE_HEIGHT;

		for (String row : rows(preview)) {
			graphics.drawString(client.font, row, 3, y, 0xFFFFFFFF, true);
			y += LINE_HEIGHT;
		}
	}
}
