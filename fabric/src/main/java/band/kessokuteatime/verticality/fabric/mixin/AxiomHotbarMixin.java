package band.kessokuteatime.verticality.fabric.mixin;

import band.kessokuteatime.verticality.HotbarTransform;
import band.kessokuteatime.verticality.Verticality;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.moulberry.axiom.hooks.ScreenRenderHook", remap = false)
public abstract class AxiomHotbarMixin {
	@Unique
	private static boolean verticality$flipTool(boolean vertical, Player player) {
		boolean right = player.getMainArm() == HumanoidArm.RIGHT;
		// Compact layouts leave only the top (vertical) or right (horizontal) end free.
		return Verticality.alternativeLayoutPartiallyEnabled() ? right == vertical
				: vertical && Verticality.upsideDown();
	}

	@WrapMethod(method = "renderHotbar", require = 0)
	private static void verticality$placeTool(GuiGraphicsExtractor graphics, int width, int height,
			float delta, Operation<Void> original) {
		HotbarTransform transform = HotbarTransform.active();
		if (transform == null || !(Minecraft.getInstance().getCameraEntity() instanceof Player player)) {
			original.call(graphics, width, height, delta);
			return;
		}
		var pose = graphics.pose();
		pose.pushMatrix();
		try {
			transform.apply(pose);
			if (verticality$flipTool(transform.angle() != 0, player)) {
				pose.rotateAbout((float) Math.PI, width / 2, height - 11);
			}
			original.call(graphics, width, height, delta);
		} finally {
			pose.popMatrix();
		}
	}

	@WrapOperation(method = "renderHotbar", require = 0, at = @At(value = "INVOKE",
			target = "Lcom/moulberry/axiom/VersionUtilsClient;blit256(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;IIIIII)V"))
	private static void verticality$uprightTool(GuiGraphicsExtractor graphics, Identifier texture,
			int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		HotbarTransform transform = HotbarTransform.active();
		var pose = graphics.pose();
		pose.pushMatrix();
		try {
			if (transform != null && Minecraft.getInstance().getCameraEntity() instanceof Player player) {
				float angle = transform.angle();
				if (verticality$flipTool(angle != 0, player)) angle += (float) Math.PI;
				pose.rotateAbout(-angle, x + width * 0.5F, y + height * 0.5F);
			}
			original.call(graphics, texture, x, y, u, v, width, height);
		} finally {
			pose.popMatrix();
		}
	}
}
