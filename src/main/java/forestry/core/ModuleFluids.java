package forestry.core;

import forestry.core.features.CoreDataComponents;
import forestry.core.content.tools.ItemPipette;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import net.neoforged.neoforge.fluids.FluidType;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import forestry.api.modules.ForestryModule;
import forestry.api.modules.ForestryModuleIds;
import forestry.core.features.FluidsItems;
import forestry.core.platform.item.FluidContainerItem;
import forestry.modules.BlankForestryModule;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@ForestryModule
public class ModuleFluids extends BlankForestryModule {
	@Override
	public void registerEvents(IEventBus modBus) {
		modBus.addListener(ModuleFluids::registerCapabilities);
	}

	private static void registerCapabilities(RegisterCapabilitiesEvent event) {
		for (Item item : BuiltInRegistries.ITEM) {
			if (item instanceof FluidContainerItem container) {
				event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> container.createResourceHandler(access), item);
			} else if (item instanceof ItemPipette) {
				event.registerItem(Capabilities.Fluid.ITEM, (stack, access) ->
					new ItemAccessFluidHandler(access, CoreDataComponents.FLUID_CONTENT.get(), FluidType.BUCKET_VOLUME), item);
			}
		}
	}

	@Override
	public Identifier getId() {
		return ForestryModuleIds.FLUIDS;
	}
}
