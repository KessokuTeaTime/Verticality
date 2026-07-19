package band.kessokuteatime.verticality.neoforge.mixin;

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
					"drawSaturationOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Saturation;Lnet/minecraft/world/entity/player/Player;FFI)V",
					"drawHungerOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HungerRestored;Lnet/minecraft/world/entity/player/Player;IFZI)V",
					"drawHealthOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HealthRestored;Lnet/minecraft/world/entity/player/Player;FI)V",
					"drawExhaustionOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Exhaustion;Lnet/minecraft/world/entity/player/Player;F)V"
			},
			at = @At("HEAD")
	)
	private static void verticality$beginFade(CallbackInfo callback) {
		GuiTint.pushAlpha(1.0F - Verticality.alternativeProgress());
	}

	@Inject(
			method = {
					"drawSaturationOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Saturation;Lnet/minecraft/world/entity/player/Player;FFI)V",
					"drawHungerOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HungerRestored;Lnet/minecraft/world/entity/player/Player;IFZI)V",
					"drawHealthOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HealthRestored;Lnet/minecraft/world/entity/player/Player;FI)V",
					"drawExhaustionOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$Exhaustion;Lnet/minecraft/world/entity/player/Player;F)V"
			},
			at = @At("RETURN")
	)
	private static void verticality$endFade(CallbackInfo callback) {
		GuiTint.popAlpha();
	}
}
