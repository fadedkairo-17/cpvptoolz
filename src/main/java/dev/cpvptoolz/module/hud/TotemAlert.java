package dev.cpvptoolz.module.hud;

import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.util.Inventories;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;

/** Warns when there is no totem in either hand. It never moves one for you. */
public final class TotemAlert extends HudModule {
	/** How long "out of totems" stays up after a pop, so it doesn't nag outside of fights. */
	private static final int RECENT_POP_TICKS = 20 * 30;

	private final BoolSetting sound = add(new BoolSetting("sound", "Play a sound", true));

	private boolean holdingTotem = true;
	private int totemsLeft;
	private int ticksSincePop = RECENT_POP_TICKS;

	public TotemAlert() {
		super("totem_alert", "Totem Alert", Items.TOTEM_OF_UNDYING, "Big warning when you aren't holding a totem.", 0.5F, 0.62F);
	}

	public void onOwnPop() {
		ticksSincePop = 0;
	}

	@Override
	public void tick(Minecraft client) {
		boolean wasHolding = holdingTotem;
		holdingTotem = client.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) || client.player.getMainHandItem().is(Items.TOTEM_OF_UNDYING);
		totemsLeft = Inventories.count(client.player, Items.TOTEM_OF_UNDYING);
		ticksSincePop = Math.min(ticksSincePop + 1, RECENT_POP_TICKS);

		if (wasHolding && hasContent(client) && sound.get()) {
			client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 0.6F));
		}
	}

	@Override
	public void clear() {
		holdingTotem = true;
		ticksSincePop = RECENT_POP_TICKS;
	}

	@Override
	protected boolean hasContent(Minecraft client) {
		return !holdingTotem && !client.player.isCreative() && !client.player.isSpectator()
				&& (totemsLeft > 0 || ticksSincePop < RECENT_POP_TICKS);
	}

	private String text(boolean preview) {
		if (preview) {
			return "NO TOTEM (3 left)";
		}

		return totemsLeft > 0 ? "NO TOTEM (" + totemsLeft + " left)" : "OUT OF TOTEMS";
	}

	@Override
	protected int width(Minecraft client, boolean preview) {
		return client.font.width(text(preview));
	}

	@Override
	protected int height(Minecraft client, boolean preview) {
		return client.font.lineHeight;
	}

	@Override
	protected void draw(GuiGraphics graphics, Minecraft client, boolean preview) {
		graphics.drawString(client.font, text(preview), 0, 0, 0xFFFF4040, true);
	}
}
