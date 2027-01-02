package forestry.core.platform.client;

import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.block.FluidModel;
import forestry.core.platform.registration.FeatureFluid;
import forestry.api.ForestryConstants;
import forestry.arboriculture.features.ArboricultureEntities;
import forestry.core.content.energy.features.EnergyBlockEntities;
import forestry.core.features.CoreTiles;
import forestry.core.platform.render.*;
import forestry.core.content.machines.features.FactoryBlockEntities;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

/** Renderers for the blocks and entities that are drawn by code. */
public final class CodeModelRegistration {
	public static void register(IEventBus modBus) {
		modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
			event.registerLayerDefinition(ForestryModelLayers.MILL_LAYER, RainmakerRenderer::createBodyLayer);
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
			event.registerBlockEntityRenderer(FactoryBlockEntities.RAINMAKER.tileType(), RainmakerRenderer::new);
			event.registerEntityRenderer(ArboricultureEntities.BOAT.entityType(), context -> new ForestryBoatRenderer(context, false));
			event.registerEntityRenderer(ArboricultureEntities.CHEST_BOAT.entityType(), context -> new ForestryBoatRenderer(context, true));
		});
		modBus.addListener((RegisterFluidModelsEvent event) -> {
			for (Fluid fluid : BuiltInRegistries.FLUID) {
				if (fluid.getFluidType() instanceof FeatureFluid.ForestryFluidType type) {
					event.register(new FluidModel.Unbaked(new Material(type.getStillTexture()), new Material(type.getFlowingTexture()),
						null, (FluidTintSource) null), fluid);
				}
			}
		});
		modBus.addListener((RegisterSpecialModelRendererEvent event) -> {
			event.register(ForestryConstants.forestry("engine"), CodeItemModels.Engine.CODEC);
			event.register(ForestryConstants.forestry("naturalist_chest"), CodeItemModels.Chest.CODEC);
			event.register(ForestryConstants.forestry("rainmaker"), CodeItemModels.Rainmaker.CODEC);
		});
	}
}
