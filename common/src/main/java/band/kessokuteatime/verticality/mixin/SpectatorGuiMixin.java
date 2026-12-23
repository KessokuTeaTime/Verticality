package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.HotbarTransform;
import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.gui.spectator.categories.SpectatorPage;
import net.minecraft.resources.Identifier;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpectatorGui.class)
public abstract class SpectatorGuiMixin {
	@Shadow
	@Final
	private static Identifier HOTBAR_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_SELECTION_SPRITE;

	@Unique
	private @Nullable HotbarTransform verticality$activeTransform;

	@WrapMethod(method = "extractHotbar")
	private void verticality$resetMenuHeight(
			GuiGraphicsExtractor graphics,
			Operation<Void> original
	) {
		Verticality.spectatorMenuHeightScalar(0.0F);
		original.call(graphics);
	}

	@WrapMethod(method = "extractPage")
	private void verticality$trackPageTransform(
			GuiGraphicsExtractor graphics,
			float alpha,
			int screenCenter,
			int y,
			SpectatorPage page,
			Operation<Void> original
	) {
		Verticality.spectatorMenuHeightScalar(alpha);
		float antiAliasingOffset =
				-(1.0F - (Verticality.SPECTATOR_BAR_HEIGHT * alpha) % 1.0F) % 1.0F;
		this.verticality$activeTransform = HotbarTransform.spectator(
				graphics.guiWidth(),
				graphics.guiHeight(),
				alpha,
				Verticality.enabled(),
				Verticality.transition(),
				Verticality.alternativeProgress(),
				antiAliasingOffset
		);
		try {
			original.call(graphics, alpha, screenCenter, y, page);
		} finally {
			this.verticality$activeTransform = null;
		}
	}

	@WrapOperation(
			method = "extractPage",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"
			)
	)
	private void verticality$placePageSprite(
			GuiGraphicsExtractor graphics,
			RenderPipeline pipeline,
			Identifier sprite,
			int x,
			int y,
			int width,
			int height,
			int color,
			Operation<Void> original
	) {
		HotbarTransform transform = this.verticality$activeTransform;
		if (transform == null) {
			original.call(graphics, pipeline, sprite, x, y, width, height, color);
			return;
		}

		graphics.pose().pushMatrix();
		transform.apply(graphics.pose());
		if (sprite.equals(HOTBAR_SELECTION_SPRITE) && Verticality.enabled()) {
			float center = x + width * 0.5F;
			graphics.pose().translate(
					lerp(0.0F, -2.0F * (center - graphics.guiWidth() * 0.5F), Verticality.swap()),
					0.0F
			);
		}
		try {
			original.call(graphics, pipeline, sprite, x, y, width, height, color);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@WrapMethod(method = "extractSlot")
	private void verticality$placeSlot(
			GuiGraphicsExtractor graphics,
			int slot,
			int x,
			float y,
			float alpha,
			SpectatorMenuItem item,
			Operation<Void> original
	) {
		HotbarTransform transform = this.verticality$activeTransform;
		if (transform == null) {
			original.call(graphics, slot, x, y, alpha, item);
			return;
		}

		float centerX = x + 8.0F;
		float centerY = y + 8.0F;
		float pathX = Verticality.enabled()
				? lerp(centerX, graphics.guiWidth() - centerX, Verticality.swap())
				: centerX;
		Vector2f target = transform.transform(pathX, centerY);
		graphics.pose().pushMatrix();
		graphics.pose().translate(target.x - centerX, target.y - centerY);
		try {
			original.call(graphics, slot, x, y, alpha, item);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@WrapMethod(method = "extractAction")
	private void verticality$shiftAction(
			GuiGraphicsExtractor graphics,
			Operation<Void> original
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(0.0F, Verticality.hotbarShift() * Verticality.later());
		try {
			original.call(graphics);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private static float lerp(float start, float end, float progress) {
		return start + (end - start) * progress;
	}
}
