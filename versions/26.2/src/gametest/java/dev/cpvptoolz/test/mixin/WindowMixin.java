package dev.cpvptoolz.test.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;

/** Keeps the test client's window hidden so running the tests doesn't steal focus. Screenshots still work. */
@Mixin(Minecraft.class)
abstract class WindowMixin {
	@WrapWithCondition(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwShowWindow(J)V"))
	private boolean cpvptoolzTest$stayHidden(long window) {
		return false;
	}
}
