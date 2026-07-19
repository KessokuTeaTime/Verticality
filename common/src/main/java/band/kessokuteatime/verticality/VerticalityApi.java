package band.kessokuteatime.verticality;

public final class VerticalityApi {
	private VerticalityApi() {
	}

	public static float orientation() {
		return Verticality.orientation();
	}

	public static boolean isVertical() {
		return Verticality.enabled();
	}

	public static ExitVector hudExitVector(float distance) {
		return isVertical()
				? new ExitVector(-distance, 0.0F)
				: new ExitVector(0.0F, distance);
	}

	public record ExitVector(float x, float y) {
	}
}
