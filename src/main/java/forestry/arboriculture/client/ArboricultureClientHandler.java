package forestry.arboriculture.client;

import java.util.List;
import forestry.api.ForestryConstants;
import forestry.api.client.IClientModuleHandler;
import forestry.core.platform.block.IColoredBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;

// TODO port: renderers, colour handlers and block highlighting are parked (see git history)
public class ArboricultureClientHandler implements IClientModuleHandler {
	@Override
	public void registerEvents(IEventBus modBus) {
		modBus.addListener((RegisterBlockStateModels event) ->
			event.registerModel(ForestryConstants.forestry("sapling"), SaplingStateModel.Unbaked.CODEC));
		modBus.addListener((RegisterBlockStateModels event) ->
			event.registerModel(ForestryConstants.forestry("leaves"), LeavesStateModel.Unbaked.CODEC));
		modBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> {
			for (Block block : BuiltInRegistries.BLOCK) {
				if (block instanceof IColoredBlock colored
					&& BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ForestryConstants.MOD_ID)) {
					event.register(List.of(new LeafTintSource(colored, 0), new LeafTintSource(colored, 1), new LeafTintSource(colored, 2)), block);
				}
			}
		});
		modBus.addListener((RegisterSelectItemModelPropertyEvent event) ->
			event.register(ForestryConstants.forestry("species"), SpeciesSelectProperty.TYPE));
	}
}
