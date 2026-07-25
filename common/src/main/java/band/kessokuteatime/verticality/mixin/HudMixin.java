package band.kessokuteatime.verticality.mixin;

import band.kessokuteatime.verticality.GuiTint;
import band.kessokuteatime.verticality.HotbarTransform;
import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.gui.contextualbar.ExperienceBarRenderer;
import net.minecraft.client.gui.contextualbar.JumpableVehicleBarRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2f;
import org.joml.Vector2i;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public abstract class HudMixin {
	@Unique
	private static final Identifier ARMOR_FULL =
			Identifier.withDefaultNamespace("hud/armor_full");
	@Unique
	private static final Identifier ARMOR_HALF =
			Identifier.withDefaultNamespace("hud/armor_half");
	@Unique
	private static final Identifier FOOD_EMPTY =
			Identifier.withDefaultNamespace("hud/food_empty");
	@Unique
	private static final Identifier FOOD_FULL =
			Identifier.withDefaultNamespace("hud/food_full");
	@Unique
	private static final Identifier FOOD_HALF =
			Identifier.withDefaultNamespace("hud/food_half");
	@Unique
	private static final Identifier FOOD_EMPTY_HUNGER =
			Identifier.withDefaultNamespace("hud/food_empty_hunger");
	@Unique
	private static final Identifier FOOD_FULL_HUNGER =
			Identifier.withDefaultNamespace("hud/food_full_hunger");
	@Unique
	private static final Identifier FOOD_HALF_HUNGER =
			Identifier.withDefaultNamespace("hud/food_half_hunger");
	@Unique
	private static final Identifier AIR =
			Identifier.withDefaultNamespace("hud/air");
	@Unique
	private static final Identifier AIR_BURSTING =
			Identifier.withDefaultNamespace("hud/air_bursting");
	@Unique
	private static final Identifier VEHICLE_CONTAINER =
			Identifier.withDefaultNamespace("hud/heart/vehicle_container");
	@Unique
	private static final Identifier VEHICLE_FULL =
			Identifier.withDefaultNamespace("hud/heart/vehicle_full");
	@Unique
	private static final Identifier VEHICLE_HALF =
			Identifier.withDefaultNamespace("hud/heart/vehicle_half");
	@Unique
	private static final Identifier EXPERIENCE_BACKGROUND =
			Identifier.withDefaultNamespace("hud/experience_bar_background");
	@Unique
	private static final Identifier EXPERIENCE_PROGRESS =
			Identifier.withDefaultNamespace("hud/experience_bar_progress");
	@Unique
	private static final Identifier JUMP_BACKGROUND =
			Identifier.withDefaultNamespace("hud/jump_bar_background");
	@Unique
	private static final Identifier JUMP_COOLDOWN =
			Identifier.withDefaultNamespace("hud/jump_bar_cooldown");
	@Unique
	private static final Identifier JUMP_PROGRESS =
			Identifier.withDefaultNamespace("hud/jump_bar_progress");
	@Unique
	private static final Identifier RAISED_HOTBAR_SELECTION =
			Identifier.fromNamespaceAndPath("raised", "hud/hotbar_selection");

	@Shadow
	@Final
	private static Identifier HOTBAR_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_SELECTION_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_OFFHAND_LEFT_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_OFFHAND_RIGHT_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE;
	@Shadow
	@Final
	private static Identifier HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE;

	@Shadow
	@Final
	private Minecraft minecraft;
	@Shadow
	@Final
	private RandomSource random;
	@Shadow
	private int tickCount;
	@Shadow
	private int displayHealth;
	@Shadow
	private long healthBlinkTime;

	@Shadow
	private @Nullable LivingEntity getPlayerVehicleWithHealth() {
		throw new AssertionError();
	}

	@Shadow
	private int getVehicleMaxHearts(LivingEntity vehicle) {
		throw new AssertionError();
	}

	@Unique
	private @Nullable HotbarTransform verticality$activeHotbarTransform;

	@WrapMethod(method = "extractItemHotbar")
	private void verticality$trackHotbarTransform(
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Operation<Void> original
	) {
		this.verticality$activeHotbarTransform = this.verticality$hotbarTransform(graphics);
		try {
			original.call(graphics, deltaTracker);
			this.verticality$drawCompactStatus(graphics);
		} finally {
			this.verticality$activeHotbarTransform = null;
		}
	}

	@WrapOperation(
			method = "extractItemHotbar",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
			)
	)
	private void verticality$placeHotbarSprite(
			GuiGraphicsExtractor graphics,
			RenderPipeline pipeline,
			Identifier sprite,
			int x,
			int y,
			int width,
			int height,
			Operation<Void> original
	) {
		HotbarTransform transform = this.verticality$activeHotbarTransform;
		if (transform == null) {
			original.call(graphics, pipeline, sprite, x, y, width, height);
			return;
		}

		if (sprite.equals(HOTBAR_SPRITE)) {
			this.verticality$withTransform(
					graphics,
					transform,
					() -> original.call(graphics, pipeline, sprite, x, y, width, height)
			);
		} else if (sprite.equals(HOTBAR_SELECTION_SPRITE)
				|| sprite.equals(RAISED_HOTBAR_SELECTION)) {
			this.verticality$withTransform(graphics, transform, () -> {
				graphics.pose().pushMatrix();
				if (Verticality.enabled()) {
					float center = x + width * 0.5F;
					graphics.pose().translate(
							lerp(0.0F, -2.0F * (center - graphics.guiWidth() * 0.5F), Verticality.swap()),
							0.0F
					);
				}
				try {
					original.call(graphics, pipeline, sprite, x, y, width, height);
				} finally {
					graphics.pose().popMatrix();
				}
			});
		} else if (sprite.equals(HOTBAR_OFFHAND_LEFT_SPRITE)
				|| sprite.equals(HOTBAR_OFFHAND_RIGHT_SPRITE)) {
			this.verticality$withTransform(
					graphics,
					transform,
					() -> this.verticality$drawOffhandSlot(
							graphics,
							pipeline,
							sprite,
							x,
							y,
							width,
							height,
							original
					)
			);
		} else if (sprite.equals(HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE)) {
			this.verticality$withAttackIndicatorPath(
					graphics,
					() -> original.call(graphics, pipeline, sprite, x, y, width, height)
			);
		} else {
			original.call(graphics, pipeline, sprite, x, y, width, height);
		}
	}

	@WrapOperation(
			method = "extractItemHotbar",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
			)
	)
	private void verticality$placeHotbarSpriteRegion(
			GuiGraphicsExtractor graphics,
			RenderPipeline pipeline,
			Identifier sprite,
			int spriteWidth,
			int spriteHeight,
			int textureX,
			int textureY,
			int x,
			int y,
			int width,
			int height,
			Operation<Void> original
	) {
		Runnable draw = () -> original.call(
				graphics,
				pipeline,
				sprite,
				spriteWidth,
				spriteHeight,
				textureX,
				textureY,
				x,
				y,
				width,
				height
		);
		if (sprite.equals(HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE)) {
			this.verticality$withAttackIndicatorPath(graphics, draw);
		} else {
			draw.run();
		}
	}

	@WrapMethod(method = "extractSlot")
	private void verticality$placeHotbarItem(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			DeltaTracker deltaTracker,
			Player player,
			ItemStack stack,
			int seed,
			Operation<Void> original
	) {
		HotbarTransform transform = this.verticality$activeHotbarTransform;
		if (transform == null) {
			original.call(graphics, x, y, deltaTracker, player, stack, seed);
			return;
		}

		boolean offhand = seed > 9;
		int itemX = x;
		int itemY = y;
		boolean separateOffhand = offhand && Verticality.alternativeLayoutPartiallyEnabled();
		if (separateOffhand) {
			boolean vertical = Verticality.enabled();
			itemX = (graphics.guiWidth() + Verticality.HOTBAR_WIDTH * (vertical ? 1 : -1)) / 2
					- Verticality.HOTBAR_ITEM_GAP * (vertical ? 1 : -1)
					- Verticality.ITEM_SIZE * (vertical ? 1 : 0);
			itemY -= Verticality.HOTBAR_FULL_HEIGHT
					+ Verticality.GAP
					+ Verticality.CONTEXTUAL_BAR_HEIGHT;
		}

		float centerX = itemX + Verticality.ITEM_SIZE * 0.5F;
		float centerY = itemY + Verticality.ITEM_SIZE * 0.5F;
		float pathX = centerX;
		if (offhand
				&& Verticality.enabled()
				&& !separateOffhand
				&& player.getMainArm() == HumanoidArm.LEFT) {
			pathX = graphics.guiWidth() - pathX;
		}
		if (Verticality.enabled() && !separateOffhand) {
			pathX = lerp(pathX, graphics.guiWidth() - pathX, Verticality.swap());
		}
		Vector2f target = transform.transform(pathX, centerY);

		graphics.pose().pushMatrix();
		graphics.pose().translate(target.x - centerX, target.y - centerY);
		try {
			original.call(graphics, itemX, itemY, deltaTracker, player, stack, seed);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@WrapMethod(method = {
			"extractPlayerHealth",
			"extractHealthLevel",
			"extractArmorLevel",
			"extractFoodLevel",
			"extractAirLevel"
	})
	private void verticality$shiftPlayerHealth(
			GuiGraphicsExtractor graphics,
			Operation<Void> original
	) {
		this.verticality$withStatusPath(graphics, true, false, () -> original.call(graphics));
	}

	@WrapMethod(method = "extractVehicleHealth")
	private void verticality$shiftVehicleHealth(
			GuiGraphicsExtractor graphics,
			Operation<Void> original
	) {
		this.verticality$withStatusPath(graphics, true, true, () -> original.call(graphics));
	}

	@WrapOperation(
			method = {
					"extractHotbarAndDecorations",
					"extractContextualInfoBarBackground"
			},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
			)
	)
	private void verticality$extractContextualBarBackground(
			ContextualBarRenderer bar,
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Operation<Void> original
	) {
		this.verticality$withContextualBarPath(
				graphics,
				() -> original.call(bar, graphics, deltaTracker)
		);
		if (Verticality.enabled() && Verticality.alternativeLayoutPartiallyEnabled()) {
			if (bar instanceof ExperienceBarRenderer) {
				this.verticality$withHotbarTransform(
						graphics,
						() -> this.verticality$drawUniqueExperienceBar(graphics)
				);
			} else if (bar instanceof JumpableVehicleBarRenderer) {
				this.verticality$withHotbarTransform(
						graphics,
						() -> this.verticality$drawUniqueJumpBar(graphics)
				);
			} else {
				this.verticality$withHotbarTransform(
						graphics,
						() -> original.call(bar, graphics, deltaTracker)
				);
			}
		}
	}

	@WrapOperation(
			method = {
					"extractHotbarAndDecorations",
					"extractContextualInfoBar"
			},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
			)
	)
	private void verticality$extractContextualBarContents(
			ContextualBarRenderer bar,
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Operation<Void> original
	) {
		this.verticality$withContextualBarPath(
				graphics,
				() -> original.call(bar, graphics, deltaTracker)
		);
		if (Verticality.enabled()
				&& Verticality.alternativeLayoutPartiallyEnabled()
				&& !(bar instanceof ExperienceBarRenderer)
				&& !(bar instanceof JumpableVehicleBarRenderer)) {
			this.verticality$withHotbarTransform(
					graphics,
					() -> original.call(bar, graphics, deltaTracker)
			);
		}
	}

	@WrapOperation(
			method = {
					"extractHotbarAndDecorations",
					"extractExperienceLevel"
			},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"
			)
	)
	private void verticality$extractExperienceLevel(
			GuiGraphicsExtractor graphics,
			Font font,
			int level,
			Operation<Void> original
	) {
		if (!Verticality.alternativeLayoutPartiallyEnabled()) {
			this.verticality$withStatusPath(
					graphics,
					true,
					false,
					() -> original.call(graphics, font, level)
			);
		}
	}

	@WrapMethod(method = "extractSelectedItemName")
	private void verticality$shiftSelectedItemName(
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

	@WrapOperation(
			method = {
					"extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
					"extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V"
			},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"
			)
	)
	private void verticality$shiftCreativeTooltipBackdrop(
			GuiGraphicsExtractor graphics,
			Font font,
			Component text,
			int x,
			int y,
			int width,
			int color,
			Operation<Void> original
	) {
		if (this.minecraft.gameMode.canHurtPlayer()) {
			original.call(graphics, font, text, x, y, width, color);
			return;
		}

		int background = this.minecraft.options.getBackgroundColor(0.0F);
		if (background != 0) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(
					0.0F,
					Verticality.TOOLTIP_OFFSET * Verticality.later()
			);
			try {
				graphics.fill(
						x - 2,
						y - 2,
						x + width + 2,
						y + 11,
						ARGB.multiply(background, color)
				);
			} finally {
				graphics.pose().popMatrix();
			}
		}
		graphics.text(font, text, x, y, color, true);
	}

	@WrapMethod(method = "extractOverlayMessage")
	private void verticality$shiftOverlayMessage(
			GuiGraphicsExtractor graphics,
			DeltaTracker deltaTracker,
			Operation<Void> original
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(
				0.0F,
				Verticality.hotbarShift() * Verticality.later()
						+ (Verticality.HOTBAR_FULL_HEIGHT + Verticality.GAP)
						* Verticality.alternativeProgress()
		);
		try {
			original.call(graphics, deltaTracker);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private HotbarTransform verticality$hotbarTransform(GuiGraphicsExtractor graphics) {
		return HotbarTransform.hud(
				graphics.guiWidth(),
				graphics.guiHeight(),
				Verticality.enabled(),
				Verticality.transition(),
				Verticality.alternativeProgress(),
				Verticality.offhandOffset()
		);
	}

	@Unique
	private void verticality$withHotbarTransform(
			GuiGraphicsExtractor graphics,
			Runnable action
	) {
		this.verticality$withTransform(graphics, this.verticality$hotbarTransform(graphics), action);
	}

	@Unique
	private void verticality$withTransform(
			GuiGraphicsExtractor graphics,
			HotbarTransform transform,
			Runnable action
	) {
		graphics.pose().pushMatrix();
		transform.apply(graphics.pose());
		try {
			action.run();
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private void verticality$drawOffhandSlot(
			GuiGraphicsExtractor graphics,
			RenderPipeline pipeline,
			Identifier originalSprite,
			int originalX,
			int originalY,
			int width,
			int height,
			Operation<Void> original
	) {
		if (Verticality.enabled()) {
			if (Verticality.alternativeLayoutPartiallyEnabled()) {
				original.call(
						graphics,
						pipeline,
						HOTBAR_OFFHAND_RIGHT_SPRITE,
						(graphics.guiWidth() + Verticality.HOTBAR_WIDTH) / 2 - Verticality.OFFHAND_WIDTH,
						originalY - Verticality.HOTBAR_FULL_HEIGHT
								- Verticality.GAP
								- Verticality.CONTEXTUAL_BAR_HEIGHT,
						width,
						height
				);
			} else {
				boolean offhandLeft =
						(this.minecraft.options.mainHand().get().getOpposite() == HumanoidArm.LEFT)
								== !Verticality.upsideDown();
				original.call(
						graphics,
						pipeline,
						offhandLeft ? HOTBAR_OFFHAND_LEFT_SPRITE : HOTBAR_OFFHAND_RIGHT_SPRITE,
						offhandLeft
								? graphics.guiWidth() / 2 - 91 - Verticality.OFFHAND_WIDTH
								: graphics.guiWidth() / 2 + 91,
						graphics.guiHeight() - Verticality.HOTBAR_HEIGHT,
						width,
						height
				);
			}
		} else if (Verticality.alternativeLayoutPartiallyEnabled()) {
			original.call(
					graphics,
					pipeline,
					HOTBAR_OFFHAND_LEFT_SPRITE,
					(graphics.guiWidth() - Verticality.HOTBAR_WIDTH) / 2,
					originalY - Verticality.HOTBAR_FULL_HEIGHT
							- Verticality.GAP
							- Verticality.CONTEXTUAL_BAR_HEIGHT,
					width,
					height
			);
		} else {
			original.call(
					graphics,
					pipeline,
					originalSprite,
					originalX,
					originalY,
					width,
					height
			);
		}
	}

	@Unique
	private void verticality$withAttackIndicatorPath(
			GuiGraphicsExtractor graphics,
			Runnable action
	) {
		graphics.pose().pushMatrix();
		if (Verticality.alternativeLayoutEnabled()
				&& this.minecraft.player != null
				&& this.minecraft.player.getMainArm() == HumanoidArm.LEFT) {
			graphics.pose().translate(Verticality.HOTBAR_WIDTH + 28.0F, 0.0F);
		}
		if (Verticality.enabled()) {
			if (Verticality.alternativeLayoutEnabled()) {
				graphics.pose().translate(
						-(graphics.guiWidth() + Verticality.HOTBAR_WIDTH) * 0.5F
								+ Verticality.HOTBAR_HEIGHT
								+ Verticality.GAP
								+ Verticality.CONTEXTUAL_BAR_HEIGHT
								+ Verticality.HOTBAR_FULL_HEIGHT,
						0.0F
				);
			}
		} else {
			graphics.pose().translate(Verticality.alternativeOffsetX(graphics.guiWidth()), 0.0F);
		}
		try {
			action.run();
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private void verticality$withStatusPath(
			GuiGraphicsExtractor graphics,
			boolean hideInAlternativeLayout,
			boolean shiftByHorizontalEdge,
			Runnable action
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(
				shiftByHorizontalEdge ? Verticality.horizontalBarEdgeOffsetX() : 0.0F,
				Verticality.statusBarShift()
		);
		float alpha = hideInAlternativeLayout || Verticality.enabled()
				? 1.0F - Verticality.alternativeProgress()
				: 1.0F;
		try {
			GuiTint.withAlpha(alpha, action);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private void verticality$withContextualBarPath(
			GuiGraphicsExtractor graphics,
			Runnable action
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(
				Verticality.alternativeOffsetX(graphics.guiWidth())
						+ Verticality.horizontalBarEdgeOffsetX(),
				Verticality.statusBarShift()
		);
		float alpha = Verticality.enabled()
				? 1.0F - Verticality.alternativeProgress()
				: 1.0F;
		try {
			GuiTint.withAlpha(alpha, action);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private void verticality$drawUniqueExperienceBar(GuiGraphicsExtractor graphics) {
		Player player = this.minecraft.player;
		if (player == null || player.getXpNeededForNextLevel() <= 0) {
			return;
		}

		int left = (graphics.guiWidth() - Verticality.HOTBAR_WIDTH) / 2;
		int top = graphics.guiHeight()
				- Verticality.HOTBAR_FULL_HEIGHT
				- Verticality.CONTEXTUAL_BAR_HEIGHT;
		int width = (int) (player.experienceProgress * (Verticality.HOTBAR_WIDTH + 1));
		int offset = (int) ((Verticality.HOTBAR_WIDTH - width) * Verticality.swap());
		graphics.blitSprite(
				RenderPipelines.GUI_TEXTURED,
				EXPERIENCE_BACKGROUND,
				left,
				top,
				Verticality.HOTBAR_WIDTH,
				Verticality.CONTEXTUAL_BAR_HEIGHT
		);
		graphics.blitSprite(
				RenderPipelines.GUI_TEXTURED,
				EXPERIENCE_PROGRESS,
				Verticality.HOTBAR_WIDTH,
				Verticality.CONTEXTUAL_BAR_HEIGHT,
				offset,
				0,
				left + offset,
				top,
				width,
				Verticality.CONTEXTUAL_BAR_HEIGHT
		);
	}

	@Unique
	private void verticality$drawUniqueJumpBar(GuiGraphicsExtractor graphics) {
		if (this.minecraft.player == null) {
			return;
		}
		PlayerRideableJumping vehicle = this.minecraft.player.jumpableVehicle();
		if (vehicle == null) {
			return;
		}

		int left = (graphics.guiWidth() - Verticality.HOTBAR_WIDTH) / 2;
		int top = graphics.guiHeight()
				- Verticality.HOTBAR_FULL_HEIGHT
				- Verticality.CONTEXTUAL_BAR_HEIGHT;
		graphics.blitSprite(
				RenderPipelines.GUI_TEXTURED,
				JUMP_BACKGROUND,
				left,
				top,
				Verticality.HOTBAR_WIDTH,
				Verticality.CONTEXTUAL_BAR_HEIGHT
		);
		if (vehicle.getJumpCooldown() > 0) {
			graphics.blitSprite(
					RenderPipelines.GUI_TEXTURED,
					JUMP_COOLDOWN,
					left,
					top,
					Verticality.HOTBAR_WIDTH,
					Verticality.CONTEXTUAL_BAR_HEIGHT
			);
			return;
		}

		int width = (int) (
				this.minecraft.player.getJumpRidingScale()
						* (Verticality.HOTBAR_WIDTH + 1)
		);
		if (width <= 0) {
			return;
		}

		int x = left + (Verticality.swapped() ? Verticality.HOTBAR_WIDTH - width : 0);
		graphics.pose().pushMatrix();
		if (Verticality.swapped()) {
			graphics.pose().translate(2.0F * x + width, 0.0F);
			graphics.pose().scale(-1.0F, 1.0F);
		}
		try {
			graphics.blitSprite(
					RenderPipelines.GUI_TEXTURED,
					JUMP_PROGRESS,
					Verticality.HOTBAR_WIDTH,
					Verticality.CONTEXTUAL_BAR_HEIGHT,
					0,
					0,
					x,
					top,
					width,
					Verticality.CONTEXTUAL_BAR_HEIGHT
			);
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private void verticality$drawCompactStatus(GuiGraphicsExtractor graphics) {
		Player player = this.minecraft.player;
		if (!Verticality.alternativeLayoutPartiallyEnabled()
				|| player == null
				|| !this.minecraft.gameMode.canHurtPlayer()) {
			return;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate(
				Verticality.alternativeOffsetX(graphics.guiWidth())
						+ (Verticality.enabled()
						? Verticality.raisedHotbarCorrectionX()
						- Verticality.hotbarShift() * Verticality.transition()
						: 0.0F),
				Verticality.alternativeOffsetY(graphics.guiHeight())
						+ (Verticality.enabled()
						? Verticality.raisedHotbarCorrectionY()
						: Verticality.hotbarShift() * Verticality.transition())
		);
		try {
			int textOffset = Verticality.enabled() ? 1 : -1;
			Component level = Component.literal(Integer.toString(player.experienceLevel));
			Vector2i levelPosition = this.verticality$infoPosition(
					graphics,
					0,
					true,
					false,
					this.minecraft.font.width(level)
			);
			this.verticality$drawBorderedText(
					graphics,
					level,
					levelPosition.x + textOffset,
					levelPosition.y + textOffset,
					0xFF80FF20
			);

			int index = 0;
			int currentHealth = Mth.ceil(player.getHealth());
			Vector2i healthPosition = this.verticality$infoPosition(
					graphics,
					index++,
					false,
					true,
					this.minecraft.font.width(Integer.toString(Mth.ceil(currentHealth / 2.0F)))
			);
			boolean blinking = this.healthBlinkTime > this.tickCount
					&& (this.healthBlinkTime - this.tickCount) / 3L % 2L == 1L;
			boolean hardcore = player.level().getLevelData().isHardcore();
			Gui.HeartType heartType = Gui.HeartType.forPlayer(player);
			this.verticality$drawIcon(
					graphics,
					Gui.HeartType.CONTAINER.getSprite(hardcore, false, blinking),
					healthPosition.x,
					healthPosition.y - 1
			);
			this.verticality$drawIcon(
					graphics,
					heartType.getSprite(hardcore, this.displayHealth % 2 == 1, blinking),
					healthPosition.x,
					healthPosition.y - 1
			);
			this.verticality$drawInfoNumber(
					graphics,
					healthPosition,
					Mth.ceil(currentHealth / 2.0F),
					0xFFFF6262
			);

			int foodLevel = player.getFoodData().getFoodLevel();
			LivingEntity vehicle = this.getPlayerVehicleWithHealth();
			int vehicleHearts = this.getVehicleMaxHearts(vehicle);
			int secondValue = vehicleHearts > 0
					? Mth.ceil(vehicleHearts / 2.0F)
					: Mth.ceil(foodLevel / 2.0F);
			Vector2i foodPosition = this.verticality$infoPosition(
					graphics,
					index++,
					false,
					true,
					this.minecraft.font.width(Integer.toString(secondValue))
			);
			if (vehicleHearts > 0) {
				this.verticality$drawIcon(
						graphics,
						VEHICLE_CONTAINER,
						foodPosition.x,
						foodPosition.y - 1
				);
				this.verticality$drawIcon(
						graphics,
						foodLevel % 2 == 1 ? VEHICLE_HALF : VEHICLE_FULL,
						foodPosition.x,
						foodPosition.y - 1
				);
				this.verticality$drawInfoNumber(
						graphics,
						foodPosition,
						secondValue,
						0xFFE97240
				);
			} else {
				boolean hungry = player.hasEffect(MobEffects.HUNGER);
				int jitter = player.getFoodData().getSaturationLevel() <= 0.0F
						&& this.tickCount % (foodLevel * 3 + 1) == 0
						? this.random.nextInt(3) - 1
						: 0;
				Identifier empty = hungry ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
				Identifier filled = foodLevel % 2 == 1
						? hungry ? FOOD_HALF_HUNGER : FOOD_HALF
						: hungry ? FOOD_FULL_HUNGER : FOOD_FULL;
				this.verticality$drawIcon(
						graphics,
						empty,
						foodPosition.x,
						foodPosition.y - 1 + jitter
				);
				this.verticality$drawIcon(
						graphics,
						filled,
						foodPosition.x,
						foodPosition.y - 1 + jitter
				);
				this.verticality$drawInfoNumber(
						graphics,
						new Vector2i(foodPosition.x, foodPosition.y + jitter),
						secondValue,
						0xFFE8A264
				);
			}

			int armor = player.getArmorValue();
			Vector2i armorPosition = this.verticality$infoPosition(
					graphics,
					index++,
					false,
					true,
					this.minecraft.font.width(Integer.toString(Mth.ceil(armor / 2.0F)))
			);
			this.verticality$drawIcon(
					graphics,
					armor % 2 == 1 ? ARMOR_HALF : ARMOR_FULL,
					armorPosition.x,
					armorPosition.y - 1
			);
			this.verticality$drawInfoNumber(
					graphics,
					armorPosition,
					Mth.ceil(armor / 2.0F),
					0xFFE6E6F2
			);

			int maximumAir = player.getMaxAirSupply();
			int air = Math.clamp(player.getAirSupply(), 0, maximumAir);
			if (player.isEyeInFluid(FluidTags.WATER) || air < maximumAir) {
				int stable = Mth.ceil((air - 2) * 10.0F / maximumAir);
				int total = Mth.ceil(air * 10.0F / maximumAir);
				Vector2i airPosition = this.verticality$infoPosition(
						graphics,
						index,
						false,
						true,
						this.minecraft.font.width(Integer.toString(stable))
				);
				this.verticality$drawIcon(
						graphics,
						player.isEyeInFluid(FluidTags.WATER) && stable != total
								? AIR_BURSTING
								: AIR,
						airPosition.x,
						airPosition.y - 1
				);
				this.verticality$drawInfoNumber(
						graphics,
						airPosition,
						stable,
						0xFF56B8FF
				);
			}
		} finally {
			graphics.pose().popMatrix();
		}
	}

	@Unique
	private Vector2i verticality$infoPosition(
			GuiGraphicsExtractor graphics,
			int index,
			boolean stickToTail,
			boolean hasIcon,
			int textWidth
	) {
		int totalWidth = textWidth
				+ (hasIcon ? Verticality.GAP + Verticality.INFO_ICON_SIZE : 0);
		int width = Math.min(totalWidth, Verticality.INFO_MAX_WIDTH);
		int x;
		int y;
		if (stickToTail) {
			x = Verticality.enabled()
					? Verticality.HOTBAR_HEIGHT
					+ Verticality.GAP
					+ Verticality.CONTEXTUAL_BAR_HEIGHT
					+ 1
					: (graphics.guiWidth() + Verticality.HOTBAR_WIDTH) / 2 - width;
			y = Verticality.enabled()
					? (graphics.guiHeight() - Verticality.HOTBAR_WIDTH) / 2
					: graphics.guiHeight()
					- Verticality.HOTBAR_HEIGHT
					- Verticality.GAP
					- Verticality.CONTEXTUAL_BAR_HEIGHT
					- Verticality.INFO_ICON_SIZE;
		} else if (Verticality.enabled()) {
			x = Verticality.HOTBAR_HEIGHT
					+ Verticality.GAP
					+ Verticality.CONTEXTUAL_BAR_HEIGHT
					+ 1;
			y = (graphics.guiHeight() + Verticality.HOTBAR_WIDTH) / 2
					- (this.verticality$offhandOccupied()
					? Verticality.HOTBAR_FULL_HEIGHT + Verticality.GAP
					: 0)
					- Verticality.INFO_ICON_SIZE
					- index * (Verticality.GAP + Verticality.INFO_ICON_SIZE);
		} else {
			x = (graphics.guiWidth() - Verticality.HOTBAR_WIDTH) / 2
					+ (this.verticality$offhandOccupied()
					? Verticality.HOTBAR_FULL_HEIGHT + Verticality.GAP
					: 0)
					+ index / 2 * Verticality.INFO_MAX_WIDTH;
			y = graphics.guiHeight()
					- Verticality.HOTBAR_HEIGHT
					- Verticality.GAP
					- Verticality.CONTEXTUAL_BAR_HEIGHT
					- Verticality.GAP
					- Verticality.INFO_ICON_SIZE
					- index % 2 * Verticality.INFO_ICON_SIZE;
		}
		return new Vector2i(x, y);
	}

	@Unique
	private boolean verticality$offhandOccupied() {
		return this.minecraft.player != null && !this.minecraft.player.getOffhandItem().isEmpty();
	}

	@Unique
	private void verticality$drawIcon(
			GuiGraphicsExtractor graphics,
			Identifier sprite,
			int x,
			int y
	) {
		graphics.blitSprite(
				RenderPipelines.GUI_TEXTURED,
				sprite,
				x,
				y,
				Verticality.INFO_ICON_SIZE,
				Verticality.INFO_ICON_SIZE
		);
	}

	@Unique
	private void verticality$drawInfoNumber(
			GuiGraphicsExtractor graphics,
			Vector2i position,
			int value,
			int color
	) {
		this.verticality$drawBorderedText(
				graphics,
				Component.literal(Integer.toString(value)),
				position.x + Verticality.INFO_ICON_SIZE + Verticality.GAP,
				position.y,
				color
		);
	}

	@Unique
	private void verticality$drawBorderedText(
			GuiGraphicsExtractor graphics,
			Component text,
			int x,
			int y,
			int color
	) {
		graphics.text(this.minecraft.font, text, x + 1, y, 0xFF000000, false);
		graphics.text(this.minecraft.font, text, x - 1, y, 0xFF000000, false);
		graphics.text(this.minecraft.font, text, x, y + 1, 0xFF000000, false);
		graphics.text(this.minecraft.font, text, x, y - 1, 0xFF000000, false);
		graphics.text(this.minecraft.font, text, x, y, color, false);
	}

	@Unique
	private static float lerp(float start, float end, float progress) {
		return start + (end - start) * progress;
	}
}
