package dev.cpvptoolz.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The menu's logo: a respawn anchor between the two halves of the mod's name. It fills up with glowstone,
 * blows up, knocks the letters aside, and a new one drops in. Clicking it sets it off early.
 */
final class AnchorBlast {
	/** GUI pixels per block. */
	static final float BLOCK_SIZE = 21.0F;
	private static final int CANVAS_HEIGHT = 150;
	private static final int CLICK_RADIUS = 18;
	/** Where the logo sits below the top of the screen. */
	private static final int CENTER_Y = 26;

	// Timeline of one round, in milliseconds.
	private static final int LANDED = 450;
	private static final int FIRST_CHARGE = 1700;
	private static final int CHARGE_GAP = 500;
	private static final int GLOWSTONE_FALL = 300;
	private static final int FUSE = 3500;
	private static final int BOOM = 4500;
	private static final int ROUND = 6600;
	/** The menu opens on a half charged anchor, so the first blast isn't a long wait. */
	private static final int OPENING = 2400;

	private static final int DEBRIS = 26;
	private static final int PUFFS = 16;
	private static final int PUFF_FRAMES = 16;
	private static final float GRAVITY = 13.0F;

	private long roundStart = Util.getMillis() - OPENING;
	private List<Debris> debris = List.of();
	private List<Puff> puffs = List.of();

	private record Debris(BlockState block, Vector3f velocity, Vector3f axis, float spin, float size, float life) {
	}

	private record Puff(float x, float y, int delay, int life, float size, int color) {
	}

	AnchorBlast() {
		scatter();
	}

	private void scatter() {
		Random random = new Random();
		BlockState[] blocks = {
				Blocks.CRYING_OBSIDIAN.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState(),
				Blocks.OBSIDIAN.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()};
		List<Debris> newDebris = new ArrayList<>();

		for (int i = 0; i < DEBRIS; i++) {
			float angle = random.nextFloat() * Mth.TWO_PI;
			float speed = 1.5F + random.nextFloat() * 4.0F;
			Vector3f velocity = new Vector3f(Mth.cos(angle) * speed, Mth.sin(angle) * speed * 0.6F + 3.0F, random.nextFloat() * 2.0F - 1.0F);
			Vector3f axis = new Vector3f(random.nextFloat() - 0.5F, random.nextFloat() - 0.5F, random.nextFloat() - 0.5F).add(0.01F, 0.0F, 0.0F).normalize();
			newDebris.add(new Debris(blocks[random.nextInt(blocks.length)], velocity, axis,
					4.0F + random.nextFloat() * 10.0F, 0.14F + random.nextFloat() * 0.18F, 0.9F + random.nextFloat() * 0.7F));
		}

		List<Puff> newPuffs = new ArrayList<>();

		for (int i = 0; i < PUFFS; i++) {
			float angle = random.nextFloat() * Mth.TWO_PI;
			// The first puff covers the anchor as it vanishes; the rest spread out around it.
			float distance = i == 0 ? 0.0F : 8.0F + random.nextFloat() * 32.0F;
			int shade = 150 + random.nextInt(106);
			newPuffs.add(new Puff(Mth.cos(angle) * distance * 1.4F, Mth.sin(angle) * distance * 0.7F, i == 0 ? 0 : random.nextInt(260),
					350 + random.nextInt(250), i == 0 ? 60.0F : 22.0F + random.nextFloat() * 26.0F, 0xFF000000 | shade << 16 | shade << 8 | shade));
		}

		debris = newDebris;
		puffs = newPuffs;
	}

	private int time() {
		long elapsed = Util.getMillis() - roundStart;

		if (elapsed >= ROUND) {
			// Skip whole rounds in one go, in case the screen wasn't being drawn for a while.
			roundStart += elapsed / ROUND * ROUND;
			elapsed %= ROUND;
			scatter();
		}

		return (int) elapsed;
	}

	boolean isOver(double mouseX, double mouseY, int screenWidth) {
		return Math.abs(mouseX - screenWidth / 2.0) <= CLICK_RADIUS && Math.abs(mouseY - CENTER_Y) <= CLICK_RADIUS;
	}

	/** Sets the anchor off right away. The automatic blasts are silent; this one was asked for, so it makes a sound. */
	boolean detonate() {
		int time = time();

		if (time < LANDED || time >= BOOM) {
			return false;
		}

		roundStart = Util.getMillis() - BOOM;
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.3F));
		return true;
	}

	void render(GuiGraphics graphics, Font font, int screenWidth) {
		int time = time();
		int centerX = screenWidth / 2;
		renderName(graphics, font, centerX, time);

		List<AnchorBlastState.Cube> cubes = new ArrayList<>();

		if (time < BOOM) {
			addAnchor(cubes, time);
		} else {
			addDebris(cubes, (time - BOOM) / 1000.0F);
		}

		if (!cubes.isEmpty()) {
			int halfWidth = Math.min(160, centerX);
			graphics.guiRenderState.submitPicturesInPictureState(AnchorBlastState.of(cubes, centerX - halfWidth, 0,
					centerX + halfWidth, CANVAS_HEIGHT, CENTER_Y, graphics.scissorStack.peek()));
		}

		if (time >= BOOM) {
			renderPuffs(graphics, centerX, time - BOOM);
		}
	}

	private static void renderName(GuiGraphics graphics, Font font, int centerX, int time) {
		float kick = 0.0F;

		if (time >= BOOM) {
			float seconds = (time - BOOM) / 1000.0F;
			kick = (float) Math.exp(-4.5F * seconds) * Mth.cos(11.0F * seconds);
		}

		drawWord(graphics, font, "CPvP", centerX - 24 - font.width("CPvP") * 2, -kick);
		drawWord(graphics, font, "Toolz", centerX + 25, kick);
	}

	private static void drawWord(GuiGraphics graphics, Font font, String word, int x, float kick) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + font.width(word) + kick * 16.0F, CENTER_Y - Math.abs(kick) * 3.0F);
		graphics.pose().rotate(kick * 0.18F);
		graphics.pose().scale(2.0F, 2.0F);
		graphics.drawString(font, word, -font.width(word) / 2, -4, 0xFFFFFFFF, true);
		graphics.pose().popMatrix();
	}

	private static void addAnchor(List<AnchorBlastState.Cube> cubes, int time) {
		int charges = 0;
		float scale = 1.0F;

		for (int i = 0; i < RespawnAnchorBlock.MAX_CHARGES; i++) {
			int chargedAt = FIRST_CHARGE + i * CHARGE_GAP;

			if (time >= chargedAt) {
				charges = i + 1;
				scale = 1.0F + 0.09F * Math.max(0.0F, 1.0F - (time - chargedAt) / 200.0F);
			} else if (time > chargedAt - GLOWSTONE_FALL) {
				float fallen = 1.0F - (chargedAt - time) / (float) GLOWSTONE_FALL;
				cubes.add(new AnchorBlastState.Cube(Blocks.GLOWSTONE.defaultBlockState(), new Vector3f(0.0F, 1.9F - 1.3F * fallen * fallen, 1.0F),
						view(time), 0.36F, OverlayTexture.NO_OVERLAY));
			}
		}

		int overlay = OverlayTexture.NO_OVERLAY;

		if (time >= FUSE) {
			// The same white blink and swell primed TNT has.
			float burned = (time - FUSE) / (float) (BOOM - FUSE);
			scale += 0.16F * burned * burned * burned;
			boolean calm = Minecraft.getInstance().options.hideLightningFlash().get();

			if (!calm && (time - FUSE) / 125 % 2 == 0) {
				overlay = OverlayTexture.pack(OverlayTexture.u(0.7F), OverlayTexture.WHITE_OVERLAY_V);
			}
		}

		float height = time < LANDED ? 2.4F * (1.0F - bounce(time / (float) LANDED)) : 0.0F;
		BlockState anchor = Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(RespawnAnchorBlock.CHARGE, charges);
		cubes.add(new AnchorBlastState.Cube(anchor, new Vector3f(0.0F, height, 0.0F), view(time), scale, overlay));
	}

	/** The angle blocks have in the inventory, swaying a little so it reads as a solid block. */
	private static Quaternionf view(int time) {
		float sway = Mth.sin(time / (float) ROUND * Mth.TWO_PI * 2.0F) * 10.0F;
		return new Quaternionf().rotationX(30.0F * Mth.DEG_TO_RAD).rotateY((225.0F + sway) * Mth.DEG_TO_RAD);
	}

	private static float bounce(float t) {
		if (t < 0.6F) {
			return t * t / 0.36F;
		}

		float hop = (t - 0.8F) / 0.2F;
		return 1.0F - 0.12F * (1.0F - hop * hop);
	}

	private void addDebris(List<AnchorBlastState.Cube> cubes, float seconds) {
		for (Debris piece : debris) {
			if (seconds >= piece.life()) {
				continue;
			}

			Vector3f position = new Vector3f(piece.velocity()).mul(seconds);
			position.y -= GRAVITY * seconds * seconds / 2.0F;
			float left = 1.0F - seconds / piece.life();
			cubes.add(new AnchorBlastState.Cube(piece.block(), position, new Quaternionf().rotationAxis(piece.spin() * seconds, piece.axis()),
					piece.size() * Math.min(1.0F, left * 3.0F), OverlayTexture.NO_OVERLAY));
		}
	}

	private void renderPuffs(GuiGraphics graphics, int centerX, int sinceBoom) {
		for (Puff puff : puffs) {
			int age = sinceBoom - puff.delay();

			if (age < 0 || age >= puff.life()) {
				continue;
			}

			Identifier frame = Identifier.withDefaultNamespace("textures/particle/explosion_" + age * PUFF_FRAMES / puff.life() + ".png");
			int size = Math.round(puff.size());
			graphics.blit(RenderPipelines.GUI_TEXTURED, frame, Math.round(centerX + puff.x() - size / 2.0F), Math.round(CENTER_Y + puff.y() - size / 2.0F),
					0.0F, 0.0F, size, size, size, size, puff.color());
		}
	}
}
