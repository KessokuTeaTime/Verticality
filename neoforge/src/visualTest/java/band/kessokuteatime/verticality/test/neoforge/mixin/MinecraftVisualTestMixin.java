package band.kessokuteatime.verticality.test.neoforge.mixin;

import band.kessokuteatime.verticality.Verticality;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(Minecraft.class)
public abstract class MinecraftVisualTestMixin {
	@Unique
	private int verticality$phase;
	@Unique
	private int verticality$phaseTicks;
	@Unique
	private volatile boolean verticality$screenshotSaved;
	@Unique
	private volatile RuntimeException verticality$screenshotFailure;

	@Inject(method = "tick", at = @At("TAIL"))
	private void verticality$runVisualTest(CallbackInfo callback) {
		if (!Boolean.getBoolean("verticality.visualTest")) {
			return;
		}
		if (this.verticality$screenshotFailure != null) {
			throw this.verticality$screenshotFailure;
		}

		Minecraft minecraft = (Minecraft) (Object) this;
		if (minecraft.player == null
				|| minecraft.level == null
				|| minecraft.player.tickCount < 100
				|| minecraft.level.getChunk(
						SectionPos.blockToSectionCoord(minecraft.player.getBlockX()),
						SectionPos.blockToSectionCoord(minecraft.player.getBlockZ())
				).isEmpty()) {
			return;
		}

		this.verticality$phaseTicks++;
		switch (this.verticality$phase) {
			case 0 -> this.verticality$capture(
					minecraft,
					"verticality-hud-default.png"
			);
			case 1 -> {
				if (this.verticality$screenshotSaved) {
					minecraft.gui.setScreen(new PauseScreen(true));
					this.verticality$advance();
				}
			}
			case 2 -> {
				if (this.verticality$phaseTicks >= 4) {
					this.verticality$capture(
							minecraft,
							"verticality-controls-default.png"
					);
				}
			}
			case 3 -> {
				if (this.verticality$screenshotSaved) {
					Verticality.switchAlternativeLayout();
					this.verticality$advance();
				}
			}
			case 4 -> {
				if (this.verticality$phaseTicks >= 4 && !Verticality.unavailable()) {
					this.verticality$capture(
							minecraft,
							"verticality-controls-alternative-back-face.png"
					);
				}
			}
			case 5 -> {
				if (this.verticality$screenshotSaved) {
					this.verticality$phase++;
					minecraft.stop();
				}
			}
			default -> {
			}
		}
	}

	@Unique
	private void verticality$capture(Minecraft minecraft, String name) {
		this.verticality$screenshotSaved = false;
		this.verticality$phase++;
		File screenshot = new File(new File(minecraft.gameDirectory, "screenshots"), name);
		Screenshot.grab(
				minecraft.gameDirectory,
				name,
				minecraft.gameRenderer.mainRenderTarget(),
				1,
				message -> {
					if (screenshot.isFile()) {
						this.verticality$screenshotSaved = true;
					} else {
						this.verticality$screenshotFailure =
								new IllegalStateException("Screenshot was not saved: " + screenshot);
					}
				}
		);
	}

	@Unique
	private void verticality$advance() {
		this.verticality$screenshotSaved = false;
		this.verticality$phase++;
		this.verticality$phaseTicks = 0;
	}
}
