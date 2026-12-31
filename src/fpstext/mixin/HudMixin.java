package fpstext.mixin;

import fpstext.Overlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The HUD method lost its DeltaTracker in 26.4. Each handler names one form, only the existing one applies. */
@Mixin(value = Hud.class, remap = false)
public abstract class HudMixin {
	/** 26.3 */
	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"), remap = false, require = 0)
	private void fpstext$extract263(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
		Overlay.renderHud(graphics);
	}

	/** 26.4 and newer */
	@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("TAIL"), remap = false, require = 0)
	private void fpstext$extract264(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		Overlay.renderHud(graphics);
	}
}
