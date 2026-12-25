package dev.cpvptoolz.gui;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.navigation.CommonInputs;

/** A key press, bundled up the way newer versions of the game do it. */
record KeyEvent(int key, int scancode, int modifiers) {
	boolean isSelection() {
		return CommonInputs.selected(key);
	}

	boolean isEscape() {
		return key == InputConstants.KEY_ESCAPE;
	}
}
