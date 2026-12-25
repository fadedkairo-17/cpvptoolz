package dev.cpvptoolz.util;

import net.minecraft.util.Mth;

public final class Colors {
	private Colors() {
	}

	/** RGB to hue, saturation and value, each 0-1. */
	public static float[] toHsv(int rgb) {
		float r = (rgb >> 16 & 0xFF) / 255.0F;
		float g = (rgb >> 8 & 0xFF) / 255.0F;
		float b = (rgb & 0xFF) / 255.0F;
		float max = Math.max(r, Math.max(g, b));
		float delta = max - Math.min(r, Math.min(g, b));
		float hue = 0.0F;

		if (delta > 0.0F) {
			if (max == r) {
				hue = (g - b) / delta;
			} else if (max == g) {
				hue = 2.0F + (b - r) / delta;
			} else {
				hue = 4.0F + (r - g) / delta;
			}

			hue = Mth.positiveModulo(hue / 6.0F, 1.0F);
		}

		return new float[] {hue, max == 0.0F ? 0.0F : delta / max, max};
	}

	/** Pushes washed-out potion colours apart so they can be told from each other at a distance. */
	public static int vivid(int rgb) {
		float[] hsv = toHsv(rgb);
		return Mth.hsvToRgb(Math.min(hsv[0], 0.999F), Math.min(1.0F, hsv[1] * 1.7F), Math.min(1.0F, hsv[2] * 1.25F + 0.1F)) & 0xFFFFFF;
	}

	/** Mixes a colour towards white. 0 keeps the colour, 1 gives white. */
	public static int lighten(int rgb, float amount) {
		int r = Mth.lerpInt(amount, rgb >> 16 & 0xFF, 255);
		int g = Mth.lerpInt(amount, rgb >> 8 & 0xFF, 255);
		int b = Mth.lerpInt(amount, rgb & 0xFF, 255);
		return r << 16 | g << 8 | b;
	}
}
