package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.GuiTint;
import band.kessokuteatime.verticality.Verticality;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends net.minecraft.client.gui.screens.Screen {
	@Unique
	private static final Identifier ENABLE = Verticality.id("textures/ui/enable.png");
	@Unique
	private static final Identifier DISABLE = Verticality.id("textures/ui/disable.png");
	@Unique
	private static final Identifier UPSIDE_DOWN = Verticality.id("textures/ui/upside_down.png");
	@Unique
	private static final Identifier ALTERNATIVE_HORIZONTAL =
			Verticality.id("textures/ui/alternative_layout_horizontal.png");
	@Unique
	private static final Identifier ALTERNATIVE_VERTICAL =
			Verticality.id("textures/ui/alternative_layout_vertical.png");

	@Shadow
	@Final
	private boolean showPauseMenu;

	protected PauseScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void verticality$extractControls(
			GuiGraphicsExtractor graphics,
			int mouseX,
			int mouseY,
			float partialTick,
			CallbackInfo callback
	) {
		if (!this.showPauseMenu || this.minecraft.player == null) {
			return;
		}

		float transitionAlpha = 1.0F - Verticality.progress() * Verticality.progress();
		Control toggle = this.verticality$toggleControl(graphics.guiWidth(), graphics.guiHeight());
		this.verticality$drawControl(
				graphics,
				toggle,
				Verticality.enabled() ? DISABLE : ENABLE,
				3,
				10,
				(toggle.contains(mouseX, mouseY) ? 1.0F : 0.3F) * transitionAlpha,
				1.0F,
				1.0F
		);

		Control alternative = this.verticality$alternativeControl(
				graphics.guiWidth(),
				graphics.guiHeight()
		);
		float alternativeFlip = (float) Math.cos(Math.PI * Verticality.alternativeProgress());
		this.verticality$drawControl(
				graphics,
				alternative,
				Verticality.enabled() ? ALTERNATIVE_VERTICAL : ALTERNATIVE_HORIZONTAL,
				Verticality.enabled() ? 10 : 3,
				Verticality.enabled() ? 3 : 10,
				(alternative.contains(mouseX, mouseY) ? 1.0F : 0.3F) * transitionAlpha,
				Verticality.enabled() ? 1.0F : alternativeFlip,
				Verticality.enabled() ? alternativeFlip : 1.0F
		);

		if (Verticality.enabled()) {
			Control reverse = this.verticality$reverseControl(
					graphics.guiWidth(),
					graphics.guiHeight()
			);
			this.verticality$drawControl(
					graphics,
					reverse,
					UPSIDE_DOWN,
					2,
					10,
					(reverse.contains(mouseX, mouseY) ? 1.0F : 0.3F) * transitionAlpha,
					1.0F,
					(float) Math.cos(Math.PI * Verticality.swap())
			);
		}
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.showPauseMenu && this.minecraft.player != null) {
			int width = this.minecraft.getWindow().getGuiScaledWidth();
			int height = this.minecraft.getWindow().getGuiScaledHeight();
			if (this.verticality$toggleControl(width, height).contains(event.x(), event.y())) {
				Verticality.play(Verticality.GATE_LATCH);
				Verticality.switchEnabled();
			}
			if (this.verticality$alternativeControl(width, height).contains(event.x(), event.y())) {
				Verticality.play(Verticality.GATE_LATCH);
				Verticality.switchAlternativeLayout();
			}
			if (Verticality.enabled()
					&& this.verticality$reverseControl(width, height).contains(event.x(), event.y())) {
				Verticality.play(Verticality.LIGHT_SWITCH);
				Verticality.switchUpsideDown();
			}
		}
		return super.mouseReleased(event);
	}

	@Unique
	private Control verticality$toggleControl(int width, int height) {
		if (Verticality.enabled()) {
			Vector2f alternative = this.verticality$verticalAlternativeControl(height);
			return new Control(
					new Vector2f(
							alternative.x - 3.25F,
							lerp(
									height * 0.5F,
									height - Verticality.HOTBAR_WIDTH * 0.5F,
									Verticality.alternativeProgress()
							)
					),
					3.0F,
					10.0F
			);
		}

		Vector2f alternative = this.verticality$horizontalAlternativeControl(height);
		return new Control(
				new Vector2f(
						lerp(
								width * 0.5F,
								Verticality.HOTBAR_WIDTH * 0.5F,
								Verticality.alternativeProgress()
						),
						alternative.y
				),
				3.0F,
				10.0F
		);
	}

	@Unique
	private Control verticality$alternativeControl(int width, int height) {
		Vector2f center = Verticality.enabled()
				? this.verticality$verticalAlternativeControl(height)
				: this.verticality$horizontalAlternativeControl(height);
		return new Control(
				center,
				Verticality.enabled() ? 10.0F : 3.0F,
				Verticality.enabled() ? 3.0F : 10.0F
		);
	}

	@Unique
	private Control verticality$reverseControl(int width, int height) {
		Vector2f alternative = this.verticality$verticalAlternativeControl(height);
		return new Control(
				new Vector2f(
						alternative.x + 4.25F,
						lerp(
								height * 0.5F,
								height - Verticality.HOTBAR_WIDTH * 0.5F,
								Verticality.alternativeProgress()
						)
				),
				2.0F,
				10.0F
		);
	}

	@Unique
	private Vector2f verticality$verticalAlternativeControl(int height) {
		return new Vector2f(
				Verticality.hotbarShift() * (1.0F - Verticality.transition())
						- Verticality.HOTBAR_HEIGHT * 0.5F,
				height - Verticality.HOTBAR_HEIGHT * 0.5F - Verticality.raisedHotbarEdge()
		);
	}

	@Unique
	private Vector2f verticality$horizontalAlternativeControl(int height) {
		return new Vector2f(
				Verticality.HOTBAR_HEIGHT * 0.5F + Verticality.raisedHotbarEdge(),
				height - (
						Verticality.hotbarShift() * (1.0F - Verticality.transition())
								- Verticality.HOTBAR_HEIGHT * 0.5F
				)
		);
	}

	@Unique
	private void verticality$drawControl(
			GuiGraphicsExtractor graphics,
			Control control,
			Identifier texture,
			int width,
			int height,
			float alpha,
			float scaleX,
			float scaleY
	) {
		if (alpha <= 0.001F || Math.abs(scaleX) <= 0.001F || Math.abs(scaleY) <= 0.001F) {
			return;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate(control.center.x, control.center.y);
		graphics.pose().scale(
				Verticality.UI_SCALE * Math.abs(scaleX),
				Verticality.UI_SCALE * Math.abs(scaleY)
		);
		int x = -width / 2;
		int y = -height / 2;
		float u0 = scaleX < 0.0F ? 1.0F : 0.0F;
		float u1 = 1.0F - u0;
		float v0 = scaleY < 0.0F ? 1.0F : 0.0F;
		float v1 = 1.0F - v0;
		GuiTint.withAlpha(alpha, () -> graphics.blit(
				texture,
				x,
				y,
				x + width,
				y + height,
				u0,
				u1,
				v0,
				v1
		));
		graphics.pose().popMatrix();
	}

	@Unique
	private static float lerp(float start, float end, float progress) {
		return start + (end - start) * progress;
	}

	@Unique
	private record Control(Vector2f center, float width, float height) {
		boolean contains(double x, double y) {
			if (Verticality.unavailable()) {
				return false;
			}
			float scaledWidth = this.width * Verticality.UI_SCALE;
			float scaledHeight = this.height * Verticality.UI_SCALE;
			return x >= this.center.x - scaledWidth * 0.5F
					&& x <= this.center.x + scaledWidth * 0.5F
					&& y >= this.center.y - scaledHeight * 0.5F
					&& y <= this.center.y + scaledHeight * 0.5F;
		}
	}
}
