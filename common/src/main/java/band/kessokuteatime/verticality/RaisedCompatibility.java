package band.kessokuteatime.verticality;

import dev.yurisuika.raised.util.Translate;

import java.util.function.ToIntFunction;

public final class RaisedCompatibility {
	private static final String HOTBAR = "minecraft:hotbar";
	private static final String CHAT = "minecraft:chat";

	private static ToIntFunction<String> getX = ignored -> 0;
	private static ToIntFunction<String> getY = ignored -> 0;
	private static boolean installed;

	private RaisedCompatibility() {
	}

	public static void install() {
		if (installed) {
			return;
		}
		getX = Translate::getX;
		getY = Translate::getY;
		installed = true;
	}

	public static int hotbarX() {
		return getX.applyAsInt(HOTBAR);
	}

	public static int hotbarY() {
		return getY.applyAsInt(HOTBAR);
	}

	public static int chatX() {
		return getX.applyAsInt(CHAT);
	}

	public static int chatY() {
		return getY.applyAsInt(CHAT);
	}

	public static boolean chatSyncedWithHotbar() {
		return installed && Translate.findGroupsWithLayer(CHAT).stream()
				.anyMatch(Translate.findGroupsWithLayer(HOTBAR)::contains);
	}
}
