package dev.cpvptoolz.module.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.cpvptoolz.module.Category;
import dev.cpvptoolz.module.Module;
import dev.cpvptoolz.setting.BoolSetting;
import dev.cpvptoolz.setting.ColorSetting;
import dev.cpvptoolz.setting.NumberSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;

/**
 * Colours held shields by whether they can block right now.
 *
 * <p>For your own shield the client has the real cooldown. For everyone else the server only sends the
 * "shield disabled" sound, played where the player stands, so that sound starts a timer here.
 */
public final class ShieldStatuses extends Module {
	/** Every vanilla axe disables a shield for this long. */
	private static final float AXE_STUN_SECONDS = 5.0F;
	/** The sound can arrive before the player is seen lowering the shield, so ignore a raised shield this long. */
	private static final int RAISED_GRACE_TICKS = 10;
	private static final double SOUND_RADIUS_SQR = 2.0 * 2.0;

	private final ColorSetting readyColor = add(new ColorSetting("readyColor", "Ready", 0x26FF4D));
	private final NumberSetting readyOpacity = add(new NumberSetting("readyOpacity", "Ready opacity", 75, 20, 100, 5, "%"));
	private final ColorSetting stunnedColor = add(new ColorSetting("stunnedColor", "Stunned", 0xFF2626));
	private final NumberSetting stunnedOpacity = add(new NumberSetting("stunnedOpacity", "Stunned opacity", 75, 20, 100, 5, "%"));
	private final BoolSetting own = add(new BoolSetting("own", "My shield", true));
	private final BoolSetting others = add(new BoolSetting("others", "Other players", true));

	private final Map<UUID, Stun> stuns = new HashMap<>();
	private int ticks;

	private record Stun(int start, int end) {
	}

	/** A shield's components with the colour to draw it in, so the colour travels with the queued render. */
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
			return player != null && (player.isDeadOrDying() || ticks - stun.start() > RAISED_GRACE_TICKS && isRaised(player));
		});
	}

	@Override
	public void clear() {
		stuns.clear();
	}

	public void onSound(ClientboundSoundPacket packet) {
		Minecraft client = Minecraft.getInstance();

		if (!isEnabled() || client.level == null || client.player == null) {
			return;
		}

		Player closest = null;
		BlocksAttacks closestShield = null;
		double closestScore = Double.MAX_VALUE;

		// You are a candidate too, so that your own stun is never pinned on whoever hit you.
		for (Player player : client.level.players()) {
			BlocksAttacks shield = heldShield(player);

			if (shield == null || shield.disableSound().filter(sound -> sound.value().equals(packet.getSound().value())).isEmpty()) {
				continue;
			}

			Vec3 position = player == client.player ? player.position() : player.trackingPosition();
			double distance = position.distanceToSqr(packet.getX(), packet.getY(), packet.getZ());
			double score = distance + (isRaised(player) ? 0.0 : 1.0);

			if (distance <= SOUND_RADIUS_SQR && score < closestScore) {
				closest = player;
				closestShield = shield;
				closestScore = score;
			}
		}

		if (closest != null && closest != client.player) {
			int duration = Math.round(AXE_STUN_SECONDS * 20.0F * closestShield.disableCooldownScale());
			stuns.put(closest.getUUID(), new Stun(ticks, ticks + duration));
		}
	}

	private static BlocksAttacks heldShield(Player player) {
		for (InteractionHand hand : InteractionHand.values()) {
			BlocksAttacks shield = player.getItemInHand(hand).get(DataComponents.BLOCKS_ATTACKS);

			if (shield != null) {
				return shield;
			}
		}

		return null;
	}

	private static boolean isRaised(Player player) {
		return player.isUsingItem() && player.getUseItem().has(DataComponents.BLOCKS_ATTACKS);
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
				? stunnedColor.argb(Math.round(stunnedOpacity.percent() * 255.0F))
				: readyColor.argb(Math.round(readyOpacity.percent() * 255.0F));
		return new Tinted(components, argb);
	}

	/**
	 * Draws a coloured shield. The base meant for banners is used because its front is nearly white and takes the
	 * colour well. Banner designs are left out: a dark one would hide the colour, and each layer would add opacity.
	 */
	public static void submit(Tinted tinted, MaterialSet materials, ShieldModel model, PoseStack poseStack,
			SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
		Material material = ModelBakery.SHIELD_BASE;
		TextureAtlasSprite sprite = materials.get(material);
		// This type skips back faces. Without that you'd see the far side through the near one and lose the opacity.
		RenderType renderType = RenderTypes.itemEntityTranslucentCull(material.atlasLocation());

		poseStack.pushPose();
		poseStack.scale(1.0F, -1.0F, -1.0F);
		collector.submitModelPart(model.handle(), poseStack, renderType, light, overlay, sprite, false, false, tinted.argb(), null, outline);
		collector.submitModelPart(model.plate(), poseStack, renderType, light, overlay, sprite, false, foil, tinted.argb(), null, outline);
		poseStack.popPose();
	}
}
