package band.kessokuteatime.verticality;

import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public record HotbarTransform(
		float x,
		float y,
		float angle
) {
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
