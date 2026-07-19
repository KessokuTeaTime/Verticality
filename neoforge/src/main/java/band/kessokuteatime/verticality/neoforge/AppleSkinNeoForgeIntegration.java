package band.kessokuteatime.verticality.neoforge;

import band.kessokuteatime.verticality.Verticality;
import net.neoforged.neoforge.common.NeoForge;
import squeek.appleskin.api.event.HUDOverlayEvent;

final class AppleSkinNeoForgeIntegration {
	private AppleSkinNeoForgeIntegration() {
	}

	static void install() {
		NeoForge.EVENT_BUS.addListener(AppleSkinNeoForgeIntegration::adjust);
	}

	private static void adjust(HUDOverlayEvent event) {
		event.y += Math.round(Verticality.statusBarShift());
	}
}
