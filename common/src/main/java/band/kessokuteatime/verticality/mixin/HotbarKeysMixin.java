package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.HotbarTransform;
import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "fourfaces.hotbarkeys.client.settings.LabelRenderer", remap = false)
public abstract class HotbarKeysMixin {
	@WrapMethod(method = "draw", require = 0)
	private static void verticality$placeLabel(GuiGraphicsExtractor graphics, Font font, String label,
			int x, int y, int inset, Operation<Void> original) {
		HotbarTransform transform = HotbarTransform.active();
		if (transform == null) {
			original.call(graphics, font, label, x, y, inset);
			return;
		}
		boolean offhand = Math.abs(x + Verticality.ITEM_SIZE / 2 - graphics.guiWidth() / 2)
				> Verticality.HOTBAR_WIDTH / 2;
		graphics.pose().pushMatrix();
		try {
			transform.placeSlot(graphics, x, y, offhand, Minecraft.getInstance().player);
			original.call(graphics, font, label, x, y, inset);
		} finally {
			graphics.pose().popMatrix();
		}
	}
}
