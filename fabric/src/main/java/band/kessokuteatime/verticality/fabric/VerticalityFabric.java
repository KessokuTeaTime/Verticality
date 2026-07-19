package band.kessokuteatime.verticality.fabric;

import band.kessokuteatime.verticality.RaisedCompatibility;
import band.kessokuteatime.verticality.Verticality;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class VerticalityFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (FabricLoader.getInstance().isModLoaded("raised")) {
			RaisedCompatibility.install();
		}
		Verticality.init();
		Registry.register(BuiltInRegistries.SOUND_EVENT, Verticality.GATE_LATCH_ID, Verticality.GATE_LATCH);
		Registry.register(BuiltInRegistries.SOUND_EVENT, Verticality.LIGHT_SWITCH_ID, Verticality.LIGHT_SWITCH);
		if (FabricLoader.getInstance().isModLoaded("appleskin")) {
			AppleSkinFabricIntegration.install();
		}
	}
}
