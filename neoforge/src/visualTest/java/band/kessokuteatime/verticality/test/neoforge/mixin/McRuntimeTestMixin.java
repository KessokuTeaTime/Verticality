package band.kessokuteatime.verticality.test.neoforge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "me.earth.mc_runtime_test.McRuntimeTest", remap = false)
public abstract class McRuntimeTestMixin {
	@Inject(method = "tickHook", at = @At("HEAD"), cancellable = true, remap = false)
	private static void verticality$holdClient(CallbackInfoReturnable<Boolean> callback) {
		if (!Boolean.getBoolean("verticality.visualTest")) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null
				&& minecraft.level != null
				&& minecraft.player.tickCount >= 95
				&& !minecraft.level.getChunk(
						SectionPos.blockToSectionCoord(minecraft.player.getBlockX()),
						SectionPos.blockToSectionCoord(minecraft.player.getBlockZ())
				).isEmpty()) {
			callback.setReturnValue(false);
		}
	}
}
