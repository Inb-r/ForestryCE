package forestry.core.content.sorting.inventory;

import forestry.core.content.sorting.tiles.GeneticFilterBlockEntity;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Insert-only view of one side of a genetic filter: items go to the outputs whose rules accept them. */
public class FilterResourceHandler implements ResourceHandler<ItemResource> {
	private final GeneticFilterBlockEntity filter;
	private final ResourceHandler<ItemResource> inventory;
	private final Direction facing;

	public FilterResourceHandler(GeneticFilterBlockEntity filter, Direction facing) {
		this.filter = filter;
		this.facing = facing;
		this.inventory = VanillaContainerWrapper.of(filter);
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		return ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		return 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return 64;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		int inserted = 0;
		for (Direction direction : this.filter.getValidDirections(resource.toStack(amount), this.facing)) {
			inserted += this.inventory.insert(direction.get3DDataValue(), resource, amount - inserted, transaction);
			if (inserted >= amount) {
				break;
			}
		}
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return 0;
	}
}
