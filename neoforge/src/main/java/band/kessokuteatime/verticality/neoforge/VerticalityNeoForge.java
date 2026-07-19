package band.kessokuteatime.verticality.neoforge;

import band.kessokuteatime.verticality.RaisedCompatibility;
import band.kessokuteatime.verticality.Verticality;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Verticality.ID, dist = Dist.CLIENT)
public final class VerticalityNeoForge {
	public VerticalityNeoForge(IEventBus modBus) {
		if (ModList.get().isLoaded("raised")) {
			RaisedCompatibility.install();
		}
		Verticality.init();
		modBus.addListener(VerticalityNeoForge::registerSounds);
		if (ModList.get().isLoaded("appleskin")) {
			AppleSkinNeoForgeIntegration.install();
		}
	}

	private static void registerSounds(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, Verticality.GATE_LATCH_ID, () -> Verticality.GATE_LATCH);
		event.register(Registries.SOUND_EVENT, Verticality.LIGHT_SWITCH_ID, () -> Verticality.LIGHT_SWITCH);
	}
}
