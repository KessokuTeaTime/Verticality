package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.GuiTint;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
	@ModifyVariable(
			method = "innerBlit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lcom/mojang/renderpearl/api/textures/GpuSampler;IIIIFFFFI)V",
			at = @At("HEAD"),
			argsOnly = true,
			index = 12
	)
	private int verticality$tintBlit(int color) {
		return GuiTint.apply(color);
	}

	@ModifyVariable(
			method = "innerTiledBlit",
			at = @At("HEAD"),
			argsOnly = true,
			index = 14
	)
	private int verticality$tintTiledBlit(int color) {
		return GuiTint.apply(color);
	}

	@ModifyVariable(
			method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
			at = @At("HEAD"),
			argsOnly = true,
			index = 5
	)
	private int verticality$tintText(int color) {
		return GuiTint.apply(color);
	}
}
