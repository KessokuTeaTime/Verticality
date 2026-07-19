package band.kessokuteatime.verticality.fabric;

import band.kessokuteatime.verticality.Verticality;
import squeek.appleskin.api.event.HUDOverlayEvent;

final class AppleSkinFabricIntegration {
	private AppleSkinFabricIntegration() {
	}

	static void install() {
		HUDOverlayEvent.Exhaustion.EVENT.register(AppleSkinFabricIntegration::adjust);
		HUDOverlayEvent.Saturation.EVENT.register(AppleSkinFabricIntegration::adjust);
		HUDOverlayEvent.HungerRestored.EVENT.register(AppleSkinFabricIntegration::adjust);
		HUDOverlayEvent.HealthRestored.EVENT.register(AppleSkinFabricIntegration::adjust);
	}

	private static void adjust(HUDOverlayEvent event) {
		event.y += Math.round(Verticality.statusBarShift());
	}
}
