package dev.cpvptoolz.test.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Keeps the test client's window hidden so running the tests doesn't steal focus. Screenshots still work. */
@Mixin(Window.class)
abstract class WindowMixin {
	@ModifyArg(method = "createWindow", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuBackend;createWindow(Ljava/lang/String;IIJ)J"), index = 3)
	private long cpvptoolzTest$hide(long flags) {
		return flags | SDLVideo.SDL_WINDOW_HIDDEN;
	}
}
