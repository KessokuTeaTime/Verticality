package band.kessokuteatime.verticality;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

public record HotbarTransform(
		float x,
		float y,
		float angle
) {
	public interface Source {
		@Nullable HotbarTransform verticality$activeTransform();
	}

	public static @Nullable HotbarTransform active() {
		return ((Source) (Object) Minecraft.getInstance().gui.hud).verticality$activeTransform();
	}

	public void placeSlot(GuiGraphicsExtractor graphics, int x, int y, boolean offhand, Player player) {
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
			pathX += (graphics.guiWidth() - 2.0F * pathX) * Verticality.swap();
		}
		Vector2f target = transform(pathX, centerY);

		graphics.pose().translate(target.x - x - Verticality.ITEM_SIZE * 0.5F,
				target.y - y - Verticality.ITEM_SIZE * 0.5F);
	}

	public static HotbarTransform hud(
			int width,
			int height,
			boolean vertical,
			float transition,
			float alternative,
			float offhandOffset
	) {
		float edge = Verticality.raisedHotbarEdge();
		if (vertical) {
			return new HotbarTransform(
					Verticality.raisedHotbarCorrectionX()
							+ height
							- Verticality.hotbarShift() * transition,
					(height - width + Verticality.OFFHAND_WIDTH * offhandOffset) * 0.5F
							+ Verticality.raisedHotbarCorrectionY()
							+ Verticality.alternativeOffsetY(height)
							+ edge * (1.0F - alternative),
					(float) Math.PI * 0.5F
			);
		}

		return new HotbarTransform(
				Verticality.alternativeOffsetX(width) - edge * (1.0F - alternative),
				Verticality.hotbarShift() * transition,
				0.0F
		);
	}

	public static HotbarTransform spectator(
			int width,
			int height,
			float alpha,
			boolean vertical,
			float transition,
			float alternative,
			float antiAliasingOffset
	) {
		if (vertical) {
			return new HotbarTransform(
					Verticality.raisedHotbarCorrectionX()
							+ height
							- Verticality.hotbarShift() * transition
							+ antiAliasingOffset,
					(height - width) * 0.5F
							+ Verticality.raisedHotbarCorrectionY()
							+ Verticality.alternativeOffsetY(height),
					(float) Math.PI * 0.5F
			);
		}

		return new HotbarTransform(
				Verticality.alternativeOffsetX(width),
				Verticality.hotbarShift() * transition - antiAliasingOffset,
				0.0F
		);
	}

	public void apply(Matrix3x2fStack pose) {
		pose.translate(this.x, this.y);
		pose.rotate(this.angle);
	}

	public Vector2f transform(float x, float y) {
		float sin = (float) Math.sin(this.angle);
		float cos = (float) Math.cos(this.angle);
		return new Vector2f(
				this.x + x * cos - y * sin,
				this.y + x * sin + y * cos
		);
	}
}
