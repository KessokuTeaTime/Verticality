package band.kessokuteatime.verticality;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Util;
import net.minecraft.world.entity.HumanoidArm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Verticality {
	public static final String ID = "verticality";
	public static final Logger LOGGER = LoggerFactory.getLogger(ID);
	public static final int HOTBAR_WIDTH = 182;
	public static final int HOTBAR_HEIGHT = 23;
	public static final int HOTBAR_FULL_HEIGHT = 24;
	public static final int SPECTATOR_BAR_HEIGHT = 22;
	public static final int CONTEXTUAL_BAR_HEIGHT = 5;
	public static final int GAP = 2;
	public static final int ITEM_SIZE = 16;
	public static final int HOTBAR_ITEM_GAP = (HOTBAR_FULL_HEIGHT - ITEM_SIZE) / 2 - 1;
	public static final int INFO_MAX_WIDTH = 26;
	public static final int INFO_ICON_SIZE = 9;
	public static final int OFFHAND_WIDTH = 29;
	public static final int TOOLTIP_OFFSET = 7;
	public static final float UI_SCALE = 1.25F;

	public static final Identifier GATE_LATCH_ID = id("gate_latch");
	public static final Identifier LIGHT_SWITCH_ID = id("light_switch");
	public static final SoundEvent GATE_LATCH =
			SoundEvent.createVariableRangeEvent(GATE_LATCH_ID);
	public static final SoundEvent LIGHT_SWITCH =
			SoundEvent.createVariableRangeEvent(LIGHT_SWITCH_ID);

	private static final ConfigHolder<VerticalityConfig> CONFIG =
			AutoConfig.register(VerticalityConfig.class, Toml4jConfigSerializer::new);
	private static final TimedTransition ORIENTATION = new TimedTransition(0.45);
	private static final TimedTransition ALTERNATIVE = new TimedTransition(0.175);
	private static final SmoothValue OFFHAND_OFFSET = new SmoothValue(0.013);
	private static final SmoothValue SWAP = new SmoothValue(0.015);
	private static final SmoothValue LATER = new SmoothValue(0.013);
	private static final SmoothValue EARLIER = new SmoothValue(0.013);

	private static OrientationPhase orientationPhase = OrientationPhase.ENTERING;
	private static boolean displayedVertical;
	private static boolean targetVertical;
	private static boolean displayedAlternative;
	private static boolean targetAlternative;
	private static boolean reversed;
	private static float spectatorMenuHeightScalar;
	private static long lastUpdateNanos;

	static {
		VerticalityConfig config = CONFIG.get();
		displayedVertical = config.enabled;
		targetVertical = displayedVertical;
		displayedAlternative = config.alternativeLayoutEnabled;
		targetAlternative = displayedAlternative;
		reversed = config.upsideDownEnabled;
		ORIENTATION.play();
		ALTERNATIVE.play();
		lastUpdateNanos = Util.getNanos();
	}

	private Verticality() {
	}

	public static void init() {
		lastUpdateNanos = Util.getNanos();
	}

	public static void update() {
		long now = Util.getNanos();
		double elapsedSeconds = Math.max(0L, now - lastUpdateNanos) / 1_000_000_000.0;
		lastUpdateNanos = now;
		updateOrientation(elapsedSeconds);
		ALTERNATIVE.advance(elapsedSeconds);
		if (!ALTERNATIVE.playing() && displayedAlternative != targetAlternative) {
			displayedAlternative = targetAlternative;
			VerticalityConfig config = CONFIG.get();
			config.alternativeLayoutEnabled = displayedAlternative;
			CONFIG.save();
		}
		updateSmoothingTargets();
		OFFHAND_OFFSET.update(elapsedSeconds);
		SWAP.update(elapsedSeconds);
		LATER.update(elapsedSeconds);
		EARLIER.update(elapsedSeconds);
	}

	public static boolean enabled() {
		update();
		return displayedVertical;
	}

	public static boolean partiallyEnabled() {
		update();
		return targetVertical;
	}

	public static boolean fullyEnabled() {
		update();
		return targetVertical && displayedVertical;
	}

	public static boolean fullyDisabled() {
		update();
		return !targetVertical && !displayedVertical;
	}

	public static boolean alternativeLayoutEnabled() {
		update();
		return displayedAlternative;
	}

	public static boolean alternativeLayoutPartiallyEnabled() {
		update();
		return targetAlternative;
	}

	public static boolean alternativeLayoutFullyEnabled() {
		update();
		return targetAlternative && displayedAlternative;
	}

	public static boolean alternativeLayoutFullyDisabled() {
		update();
		return !targetAlternative && !displayedAlternative;
	}

	public static boolean upsideDown() {
		update();
		return reversed;
	}

	public static float orientation() {
		update();
		return displayedVertical ? 1.0F : 0.0F;
	}

	public static float transition() {
		update();
		float progress = (float) ORIENTATION.progress();
		return switch (orientationPhase) {
			case EXITING -> 1.0F - backOut(1.0F - progress);
			case ENTERING -> 1.0F - backOut(progress);
			case IDLE -> 0.0F;
		};
	}

	public static float progress() {
		update();
		return switch (orientationPhase) {
			case EXITING -> (float) ORIENTATION.progress();
			case ENTERING -> 1.0F - (float) ORIENTATION.progress();
			case IDLE -> 0.0F;
		};
	}

	public static float alternativeProgress() {
		update();
		float progress = quadraticEase((float) ALTERNATIVE.progress());
		return targetAlternative ? progress : 1.0F - progress;
	}

	public static float reverseProgress() {
		update();
		return (float) SWAP.value();
	}

	public static float offhandOffset() {
		update();
		return (float) lerp(OFFHAND_OFFSET.value(), 0.0, alternativeProgress());
	}

	public static float swap() {
		update();
		return (float) SWAP.value();
	}

	public static boolean swapped() {
		return swap() > 0.5F;
	}

	public static float later() {
		update();
		return (float) LATER.value();
	}

	public static float earlier() {
		update();
		return (float) EARLIER.value();
	}

	public static boolean unavailable() {
		update();
		return orientationPhase != OrientationPhase.IDLE || ALTERNATIVE.playing();
	}

	public static float hotbarShift() {
		return HOTBAR_HEIGHT - RaisedCompatibility.hotbarY();
	}

	public static float raisedHotbarCorrectionX() {
		return -RaisedCompatibility.hotbarY() - RaisedCompatibility.hotbarX();
	}

	public static float raisedHotbarCorrectionY() {
		return RaisedCompatibility.hotbarX() - RaisedCompatibility.hotbarY();
	}

	public static int raisedHotbarEdge() {
		return RaisedCompatibility.hotbarY() < 0 ? 1 : 0;
	}

	public static float horizontalBarEdgeOffsetX() {
		return !alternativeLayoutPartiallyEnabled() && !enabled()
				? -raisedHotbarEdge()
				: 0.0F;
	}

	public static float statusBarShift() {
		update();
		float path = alternativeLayoutFullyEnabled() ? transition() : later();
		return hotbarShift() * path;
	}

	public static float chatOffsetX() {
		update();
		float syncCorrection = RaisedCompatibility.chatSyncedWithHotbar()
				? RaisedCompatibility.chatX()
				: 0.0F;
		if (Minecraft.getInstance().player != null
				&& Minecraft.getInstance().player.isSpectator()) {
			float path = Math.min(earlier(), spectatorMenuHeightScalar);
			return (hotbarShift() - syncCorrection) * path;
		}
		return (hotbarShift()
				+ lerp(0.0F, GAP + CONTEXTUAL_BAR_HEIGHT, alternativeProgress())
				- syncCorrection)
				* earlier();
	}

	public static float chatOffsetY() {
		update();
		float syncCorrection = RaisedCompatibility.chatSyncedWithHotbar()
				? RaisedCompatibility.hotbarX() - RaisedCompatibility.chatY()
				: 0.0F;
		return lerp(
				lerp(0.0F, -HOTBAR_FULL_HEIGHT, alternativeProgress()),
				syncCorrection - 3.0F * (INFO_ICON_SIZE + GAP),
				earlier()
		);
	}

	public static float alternativeOffsetX(int width) {
		return enabled()
				? 0.0F
				: -(width - HOTBAR_WIDTH) * 0.5F * alternativeProgress()
				+ raisedHotbarEdge();
	}

	public static float alternativeOffsetY(int height) {
		return enabled()
				? (height - HOTBAR_WIDTH) * 0.5F * alternativeProgress()
				- raisedHotbarEdge()
				: 0.0F;
	}

	public static float spectatorMenuHeightScalar() {
		return spectatorMenuHeightScalar;
	}

	public static void spectatorMenuHeightScalar(float scalar) {
		spectatorMenuHeightScalar = scalar;
	}

	public static void switchEnabled() {
		update();
		targetVertical = !targetVertical;
		orientationPhase = OrientationPhase.EXITING;
		ORIENTATION.play();
	}

	public static void switchAlternativeLayout() {
		update();
		targetAlternative = !targetAlternative;
		ALTERNATIVE.play();
	}

	public static void switchUpsideDown() {
		update();
		reversed = !reversed;
		CONFIG.get().upsideDownEnabled = reversed;
	}

	public static void play(SoundEvent sound) {
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	private static void updateOrientation(double elapsedSeconds) {
		double remaining = elapsedSeconds;
		while (orientationPhase != OrientationPhase.IDLE) {
			remaining = ORIENTATION.advance(remaining);
			if (ORIENTATION.playing()) {
				break;
			}
			if (orientationPhase == OrientationPhase.EXITING) {
				displayedVertical = targetVertical;
				VerticalityConfig config = CONFIG.get();
				config.enabled = displayedVertical;
				CONFIG.save();
				orientationPhase = OrientationPhase.ENTERING;
				ORIENTATION.play();
				if (remaining <= 0.0) {
					break;
				}
			} else {
				orientationPhase = OrientationPhase.IDLE;
			}
		}
	}

	private static void updateSmoothingTargets() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null) {
			HumanoidArm offhandArm = minecraft.options.mainHand().get().getOpposite();
			if (minecraft.player.getOffhandItem().isEmpty()) {
				OFFHAND_OFFSET.target(0.0);
			} else if (offhandArm == HumanoidArm.LEFT) {
				OFFHAND_OFFSET.target(reversed ? -1.0 : 1.0);
			} else {
				OFFHAND_OFFSET.target(reversed ? 1.0 : -1.0);
			}

			if (offhandArm == HumanoidArm.LEFT) {
				SWAP.target(reversed ? 1.0 : 0.0);
			} else {
				SWAP.target(reversed ? 0.0 : 1.0);
			}
		}
		LATER.target(targetVertical && displayedVertical ? 1.0 : 0.0);
		EARLIER.target(!targetVertical && !displayedVertical ? 0.0 : 1.0);
	}

	private static float backOut(float progress) {
		float shifted = progress - 1.0F;
		return shifted * shifted * (2.70158F * shifted + 1.70158F) + 1.0F;
	}

	private static float quadraticEase(float progress) {
		if (progress < 0.5F) {
			return 2.0F * progress * progress;
		}
		float remaining = 1.0F - progress;
		return 1.0F - 2.0F * remaining * remaining;
	}

	private static float lerp(float start, float end, float progress) {
		return start + (end - start) * progress;
	}

	private static double lerp(double start, double end, double progress) {
		return start + (end - start) * progress;
	}

	private enum OrientationPhase {
		IDLE,
		EXITING,
		ENTERING
	}

	private static final class SmoothValue {
		private final double ratioPerMillisecond;
		private double value;
		private double target;

		private SmoothValue(double ratioPerMillisecond) {
			this.ratioPerMillisecond = ratioPerMillisecond;
		}

		private void target(double target) {
			this.target = target;
		}

		private void update(double elapsedSeconds) {
			if (this.value == this.target || elapsedSeconds <= 0.0) {
				return;
			}
			double factor = 1.0 - Math.pow(
					1.0 - this.ratioPerMillisecond,
					elapsedSeconds * 1_000.0
			);
			this.value = lerp(this.value, this.target, factor);
			if (Math.abs(this.target - this.value) < 1.0E-6) {
				this.value = this.target;
			}
		}

		private double value() {
			return this.value;
		}
	}
}
