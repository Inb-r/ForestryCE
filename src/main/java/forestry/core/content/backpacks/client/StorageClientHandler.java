package forestry.core.content.backpacks.client;

import forestry.api.client.IClientModuleHandler;
import forestry.core.platform.gui.NaturalistInventoryScreen;
import forestry.core.content.backpacks.features.BackpackMenuTypes;
import forestry.core.content.backpacks.gui.NaturalistBackpackMenu;
import forestry.core.content.backpacks.gui.BackpackScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

// TODO port: models, renderers, colour handlers and block highlighting are parked (see git history)
public class StorageClientHandler implements IClientModuleHandler {
	@Override
	public void registerEvents(IEventBus modBus) {
		modBus.addListener(StorageClientHandler::onClientSetup);
	}

	private static void onClientSetup(RegisterMenuScreensEvent event) {
		event.register(BackpackMenuTypes.BACKPACK.menuType(), BackpackScreen::new);
		event.register(BackpackMenuTypes.NATURALIST_BACKPACK.menuType(), NaturalistInventoryScreen<NaturalistBackpackMenu>::new);
	}
}
