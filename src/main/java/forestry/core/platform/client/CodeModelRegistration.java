package forestry.core.platform.client;

import forestry.api.ForestryConstants;
import forestry.arboriculture.features.ArboricultureEntities;
import forestry.core.content.energy.features.EnergyBlockEntities;
import forestry.core.features.CoreTiles;
import forestry.core.platform.render.*;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

/** Renderers for the blocks and entities that are drawn by code. */
public final class CodeModelRegistration {
	public static void register(IEventBus modBus) {
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			event.registerLayerDefinition(ForestryModelLayers.ENGINE_LAYER, EngineRenderer::createBodyLayer);
			event.registerLayerDefinition(ForestryModelLayers.NATURALIST_CHEST_LAYER, NaturalistChestRenderer::createBodyLayer);
		});
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
			event.registerBlockEntityRenderer(EnergyBlockEntities.CLOCKWORK_ENGINE.tileType(), context -> new EngineRenderer(context, "engine_clock_"));
			event.registerBlockEntityRenderer(EnergyBlockEntities.BIOGAS_ENGINE.tileType(), context -> new EngineRenderer(context, "engine_bronze_"));
			event.registerBlockEntityRenderer(EnergyBlockEntities.PEAT_ENGINE.tileType(), context -> new EngineRenderer(context, "engine_copper_"));
			event.registerBlockEntityRenderer(EnergyBlockEntities.COMBUSTION_ENGINE.tileType(), context -> new EngineRenderer(context, "engine_iron_"));
			event.registerBlockEntityRenderer(EnergyBlockEntities.SOLAR_ENGINE.tileType(), context -> new EngineRenderer(context, "engine_tin_"));
			event.registerBlockEntityRenderer(CoreTiles.APIARIST_CHEST.tileType(), context -> new NaturalistChestRenderer(context, "apiaristchest"));
			event.registerBlockEntityRenderer(CoreTiles.ARBORIST_CHEST.tileType(), context -> new NaturalistChestRenderer(context, "arbchest"));
			// TODO port: Forestry boats are invisible until their renderer is ported; without one they crash the game
			event.registerEntityRenderer(ArboricultureEntities.BOAT.entityType(), NoopRenderer::new);
			event.registerEntityRenderer(ArboricultureEntities.CHEST_BOAT.entityType(), NoopRenderer::new);
		});
		modBus.addListener((RegisterSpecialModelRendererEvent event) -> {
			event.register(ForestryConstants.forestry("engine"), CodeItemModels.Engine.CODEC);
			event.register(ForestryConstants.forestry("naturalist_chest"), CodeItemModels.Chest.CODEC);
		});
	}
}
