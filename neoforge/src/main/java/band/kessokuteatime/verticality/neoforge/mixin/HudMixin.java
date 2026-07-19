package band.kessokuteatime.verticality.neoforge.mixin;

import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Hud.class)
public abstract class HudMixin {
	@WrapMethod(method = "maybeExtractSelectedItemName")
	private void verticality$shiftSelectedItemName(
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Operation<Void> original
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(0.0F, Verticality.hotbarShift() * Verticality.later());
		try {
			original.call(graphics, deltaTracker);
		} finally {
			graphics.pose().popMatrix();
		}
	}
}
