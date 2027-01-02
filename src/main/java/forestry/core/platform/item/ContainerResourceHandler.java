package forestry.core.platform.item;

import forestry.core.features.CoreDataComponents;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

/** Cans and capsules hold exactly one bucket, and are used up when they are emptied. */
class ContainerResourceHandler extends ItemAccessFluidHandler {
	private final FluidContainerType type;

	ContainerResourceHandler(ItemAccess access, FluidContainerType type) {
		super(access, CoreDataComponents.FLUID_CONTENT.get(), FluidType.BUCKET_VOLUME);
		this.type = type;
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		// wax melts at 310.15 kelvin
		boolean melts = this.type == FluidContainerType.WAX_CAPSULE
			&& resource.getFluid().getFluidType().getTemperature(resource.toStack(1)) >= 310.15;
		return super.isValid(index, resource) && !melts;
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return amount < FluidType.BUCKET_VOLUME ? 0 : super.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return amount < FluidType.BUCKET_VOLUME ? 0 : super.extract(index, resource, amount, transaction);
	}

	@Override
	@Nullable
	protected ItemResource update(ItemResource accessResource, int index, FluidResource newResource, int newAmount) {
		if (newResource.isEmpty() || newAmount <= 0) {
			return ItemResource.EMPTY;
		}
		return super.update(accessResource, index, newResource, newAmount);
	}
}
