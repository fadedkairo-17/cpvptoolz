package dev.cpvptoolz.test.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps the test client's window hidden so running the tests doesn't steal focus. Screenshots still work. */
@Mixin(Window.class)
abstract class WindowMixin {
	@WrapOperation(method = "show", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_ShowWindow(J)Z"))
	private boolean cpvptoolzTest$stayHidden(long window, Operation<Boolean> original) {
		return true;
	}
}
