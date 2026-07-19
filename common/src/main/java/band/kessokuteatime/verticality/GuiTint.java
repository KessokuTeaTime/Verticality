package band.kessokuteatime.verticality;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.util.ARGB;

public final class GuiTint {
	private static final ThreadLocal<Float> ALPHA = ThreadLocal.withInitial(() -> 1.0F);
	private static final ThreadLocal<Deque<Float>> STACK =
			ThreadLocal.withInitial(ArrayDeque::new);

	private GuiTint() {
	}

	public static void withAlpha(float alpha, Runnable action) {
		pushAlpha(alpha);
		try {
			action.run();
		} finally {
			popAlpha();
		}
	}

	public static int apply(int color) {
		return ARGB.multiplyAlpha(color, ALPHA.get());
	}

	public static void pushAlpha(float alpha) {
		float previous = ALPHA.get();
		STACK.get().push(previous);
		ALPHA.set(previous * Math.clamp(alpha, 0.0F, 1.0F));
	}

	public static void popAlpha() {
		ALPHA.set(STACK.get().pop());
	}
}
