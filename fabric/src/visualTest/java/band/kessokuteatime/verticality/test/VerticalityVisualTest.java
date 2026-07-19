package band.kessokuteatime.verticality.test;

import band.kessokuteatime.verticality.Verticality;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.PauseScreen;

public final class VerticalityVisualTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		context.runOnClient(minecraft -> {
			minecraft.options.guiScale().set(2);
			minecraft.options.renderDistance().set(2);
		});

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getClientLevel().waitForChunksRender();
			context.waitTicks(10);
			context.takeScreenshot("verticality-hud-default");

			context.setScreen(() -> new PauseScreen(true));
			context.waitForScreen(PauseScreen.class);
			context.waitTicks(4);
			context.takeScreenshot("verticality-controls-default");

			context.runOnClient(minecraft -> Verticality.switchAlternativeLayout());
			context.waitFor(minecraft -> !Verticality.unavailable());
			context.waitTicks(2);
			context.takeScreenshot("verticality-controls-alternative-back-face");
		}
	}
}
