package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
	@WrapMethod(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V")
	private void verticality$translateChat(
			GuiGraphicsExtractor graphics,
			Font font,
			int ticks,
			int mouseX,
			int mouseY,
			ChatComponent.DisplayMode displayMode,
			boolean changeCursorOnInsertions,
			Operation<Void> original
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(Verticality.chatOffsetX(), Verticality.chatOffsetY());
		try {
			original.call(
					graphics,
					font,
					ticks,
					mouseX,
					mouseY,
					displayMode,
					changeCursorOnInsertions
			);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@WrapMethod(method = "captureClickableText")
	private void verticality$translateClickableChat(
			ActiveTextCollector collector,
			int screenHeight,
			int ticks,
			ChatComponent.DisplayMode displayMode,
			Operation<Void> original
	) {
		ActiveTextCollector.Parameters originalParameters = collector.defaultParameters();
		Matrix3x2f translated = new Matrix3x2f(originalParameters.pose())
				.translate(Verticality.chatOffsetX(), Verticality.chatOffsetY());
		collector.defaultParameters(originalParameters.withPose(translated));
		try {
			original.call(collector, screenHeight, ticks, displayMode);
		} finally {
			collector.defaultParameters(originalParameters);
		}
	}
}
