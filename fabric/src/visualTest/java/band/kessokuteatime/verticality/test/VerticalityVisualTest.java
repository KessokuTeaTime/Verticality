package band.kessokuteatime.verticality.test;

import band.kessokuteatime.verticality.Verticality;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class VerticalityVisualTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);
		context.runOnClient(minecraft -> {
			minecraft.options.guiScale().set(2);
			minecraft.options.renderDistance().set(2);
		});

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			context.runOnClient(minecraft -> {
				minecraft.player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
				minecraft.player.getInventory().setItem(1, new ItemStack(Items.GOLDEN_APPLE, 16));
				minecraft.player.getInventory().setItem(2, new ItemStack(Items.BOW));
				minecraft.player.getInventory().setItem(3, new ItemStack(Items.ARROW, 32));
				minecraft.player.getInventory().setItem(40, new ItemStack(Items.SHIELD));
			});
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
