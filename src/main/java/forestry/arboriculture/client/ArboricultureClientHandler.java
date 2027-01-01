package forestry.arboriculture.client;

import forestry.api.ForestryConstants;
import forestry.api.client.IClientModuleHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;

// TODO port: leaf models, renderers, colour handlers and block highlighting are parked (see git history)
public class ArboricultureClientHandler implements IClientModuleHandler {
	@Override
	public void registerEvents(IEventBus modBus) {
		modBus.addListener((RegisterBlockStateModels event) ->
			event.registerModel(ForestryConstants.forestry("sapling"), SaplingStateModel.Unbaked.CODEC));
		modBus.addListener((RegisterSelectItemModelPropertyEvent event) ->
			event.register(ForestryConstants.forestry("species"), SpeciesSelectProperty.TYPE));
	}
}
