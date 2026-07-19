package band.kessokuteatime.verticality.fabric.mixin;

import band.kessokuteatime.verticality.GuiTint;
import band.kessokuteatime.verticality.Verticality;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "squeek.appleskin.client.HUDOverlayHandler", remap = false)
public abstract class AppleSkinHudOverlayMixin {
	@Inject(
			method = {
					"drawSaturationOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Saturation;Lnet/minecraft/client/Minecraft;FFI)V",
					"drawHungerOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HungerRestored;Lnet/minecraft/client/Minecraft;IFZI)V",
					"drawHealthOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HealthRestored;Lnet/minecraft/client/Minecraft;FI)V",
					"drawExhaustionOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Exhaustion;F)V"
			},
			at = @At("HEAD")
	)
	private void verticality$beginFade(CallbackInfo callback) {
		GuiTint.pushAlpha(1.0F - Verticality.alternativeProgress());
	}

	@Inject(
			method = {
					"drawSaturationOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Saturation;Lnet/minecraft/client/Minecraft;FFI)V",
					"drawHungerOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HungerRestored;Lnet/minecraft/client/Minecraft;IFZI)V",
					"drawHealthOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HealthRestored;Lnet/minecraft/client/Minecraft;FI)V",
					"drawExhaustionOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Exhaustion;F)V"
			},
			at = @At("RETURN")
	)
	private void verticality$endFade(CallbackInfo callback) {
		GuiTint.popAlpha();
	}
}
