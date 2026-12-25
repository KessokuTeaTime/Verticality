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
	private static final Identifier ALTERNATIVE_ENABLE_HORIZONTAL =
			Verticality.id("textures/ui/alternative_layout_enable_horizontal.png");
	@Unique
	private static final Identifier ALTERNATIVE_DISABLE_HORIZONTAL =
			Verticality.id("textures/ui/alternative_layout_disable_horizontal.png");
	@Unique
	private static final Identifier ALTERNATIVE_ENABLE_VERTICAL =
			Verticality.id("textures/ui/alternative_layout_enable_vertical.png");
	@Unique
	private static final Identifier ALTERNATIVE_DISABLE_VERTICAL =
			Verticality.id("textures/ui/alternative_layout_disable_vertical.png");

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
				(toggle.contains(mouseX, mouseY) ? 1.0F : 0.3F) * transitionAlpha,
				1.0F,
				1.0F
		);

		Control alternative = this.verticality$alternativeControl(
				graphics.guiWidth(),
				graphics.guiHeight()
		);
		float flip = (float) Math.cos(Math.PI * Verticality.alternativeProgress());
		Identifier layout = Verticality.enabled()
				? (flip < 0 ? ALTERNATIVE_DISABLE_VERTICAL : ALTERNATIVE_ENABLE_VERTICAL)
				: (flip < 0 ? ALTERNATIVE_DISABLE_HORIZONTAL : ALTERNATIVE_ENABLE_HORIZONTAL);
		this.verticality$drawControl(
				graphics,
				alternative,
				layout,
				(alternative.contains(mouseX, mouseY) ? 1.0F : 0.3F) * transitionAlpha,
				Verticality.enabled() ? 1.0F : Math.abs(flip),
				Verticality.enabled() ? Math.abs(flip) : 1.0F
		);

		if (Verticality.enabled()) {
			Control reverse = this.verticality$reverseControl(graphics.guiHeight());
			this.verticality$drawControl(
					graphics,
					reverse,
					UPSIDE_DOWN,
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
					&& this.verticality$reverseControl(height).contains(event.x(), event.y())) {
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
							alternative.x,
							lerp(
									height * 0.5F,
									height - Verticality.HOTBAR_WIDTH * 0.5F,
									Verticality.alternativeProgress()
							)
					)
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
				)
		);
	}

	@Unique
	private Control verticality$alternativeControl(int width, int height) {
		Vector2f center = Verticality.enabled()
				? this.verticality$verticalAlternativeControl(height)
				: this.verticality$horizontalAlternativeControl(height);
		float travel = (1.0F - Verticality.alternativeProgress()) * 0.5F;
		if (Verticality.enabled()) {
			center.y -= (height - Verticality.HOTBAR_WIDTH) * travel;
		} else {
			center.x += (width - Verticality.HOTBAR_WIDTH) * travel;
		}
		return new Control(center);
	}

	@Unique
	private Control verticality$reverseControl(int height) {
		Vector2f alternative = this.verticality$verticalAlternativeControl(height);
		return new Control(
				new Vector2f(
						alternative.x + Verticality.HOTBAR_HEIGHT,
						lerp(
								height * 0.5F,
								height - Verticality.HOTBAR_WIDTH * 0.5F,
								Verticality.alternativeProgress()
						)
				)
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
			float alpha,
			float scaleX,
			float scaleY
	) {
		if (alpha <= 0.001F || Math.abs(scaleX) <= 0.001F || Math.abs(scaleY) <= 0.001F) {
			return;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate(control.center.x, control.center.y);
		graphics.pose().scale(Math.abs(scaleX), Math.abs(scaleY));
		int half = Control.SIZE / 2;
		float u0 = scaleX < 0.0F ? 1.0F : 0.0F;
		float u1 = 1.0F - u0;
		float v0 = scaleY < 0.0F ? 1.0F : 0.0F;
		float v1 = 1.0F - v0;
		GuiTint.withAlpha(alpha, () -> graphics.blit(
				texture,
				-half,
				-half,
				half,
				half,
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
	private record Control(Vector2f center) {
		static final int SIZE = 16;

		boolean contains(double x, double y) {
			if (Verticality.unavailable()) {
				return false;
			}
			float half = SIZE * 0.5F;
			return Math.abs(x - this.center.x) <= half && Math.abs(y - this.center.y) <= half;
		}
	}
}
