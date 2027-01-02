package forestry.core.platform.client;


import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import forestry.core.platform.render.ForestrySpriteUploader;
import forestry.api.client.ForestrySprites;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.neoforged.neoforge.client.event.RegisterTextureAtlasesEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import forestry.api.ForestryConstants;
import forestry.api.client.IClientModuleHandler;
import forestry.api.client.IForestryClientApi;
import forestry.apiimpl.client.ForestryClientApiImpl;
import forestry.apiimpl.plugin.PluginManager;
import forestry.core.engine.circuits.SolderingIronScreen;
import forestry.core.features.*;
import forestry.core.platform.gui.*;
import forestry.core.content.analyzer.*;
import forestry.core.content.burnbarrel.BurnBarrelScreen;
import forestry.core.content.escritoire.*;
import forestry.core.platform.particles.CoreParticles;
import forestry.core.platform.render.*;
import forestry.core.content.machines.*;
import forestry.modules.ModuleUtil;
import net.minecraft.client.renderer.*;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.awt.*;

// TODO port: models, renderers, colour handlers and block highlighting are parked (see git history)
public class CoreClientHandler implements IClientModuleHandler {
	@Override
	public void registerEvents(IEventBus modBus) {
		CodeModelRegistration.register(modBus);
		modBus.addListener((RegisterColorHandlersEvent.ItemTintSources event) ->
			event.register(ForestryConstants.forestry("item_tint"), ForestryTintSource.CODEC));
		modBus.addListener(CoreClientHandler::registerMenuScreens);
		modBus.addListener(CoreClientHandler::registerParticleFactory);
		modBus.addListener(CoreClientHandler::onClientSetup);
		NeoForge.EVENT_BUS.addListener((RecipesReceivedEvent event) -> ClientsideCode.setRecipeMap(event.getRecipeMap()));
		modBus.addListener(CoreClientHandler::registerReloadListeners);
		modBus.addListener((RegisterTextureAtlasesEvent event) -> event.register(
			new AtlasManager.AtlasConfig(ForestrySprites.TEXTURE_ATLAS, ForestrySpriteUploader.ATLAS_PATH, false)));
		ModuleUtil.getModBus(ForestryConstants.MOD_ID).addListener(EventPriority.HIGHEST, ((ForestryClientApiImpl) IForestryClientApi.INSTANCE)::initializeTextureManager);
	}

	private static void registerMenuScreens(RegisterMenuScreensEvent event) {
		event.register(CoreMenuTypes.PORTABLE_ANALYZER.menuType(), PortableAnalyzerScreen::new);
		event.register(CoreMenuTypes.ANALYZER.menuType(), AnalyzerScreen::new);
		event.register(CoreMenuTypes.NATURALIST_INVENTORY.menuType(), NaturalistInventoryScreen<NaturalistInventoryMenu>::new);
		event.register(CoreMenuTypes.ESCRITOIRE.menuType(), EscritoireScreen::new);
		event.register(CoreMenuTypes.BURN_BARREL.menuType(), BurnBarrelScreen::new);
		event.register(CoreMenuTypes.SOLDERING_IRON.menuType(), SolderingIronScreen::new);
	}

	private static void registerParticleFactory(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(CoreParticles.REFRACTORY_WAX.get(), RefractoryWaxParticle::new);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			forestry.core.ModuleCore.ensureApiInitialized();
			PluginManager.registerClient();
		});
	}

	private static void registerReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(ForestryConstants.forestry("colour_properties"), ColourProperties.INSTANCE);
	}
}
