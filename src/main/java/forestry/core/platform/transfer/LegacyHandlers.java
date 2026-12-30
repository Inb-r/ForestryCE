package forestry.core.platform.transfer;

import forestry.core.content.energy.ForestryEnergyStorage;
import forestry.core.platform.fluids.StandardTank;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Exposes Forestry's inventories, tanks and energy buffers through NeoForge's transfer API.
 * Changes made inside a transaction that is later aborted are rolled back.
 */
public final class LegacyHandlers {
	public static ResourceHandler<ItemResource> items(Container container, @Nullable Direction side) {
		if (side != null && container instanceof WorldlyContainer worldly) {
			return new WorldlyContainerWrapper(worldly, side);
		}
		return VanillaContainerWrapper.of(container);
	}

	public static EnergyHandler energy(ForestryEnergyStorage storage) {
		SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
			@Override
			protected Integer createSnapshot() {
				return storage.getEnergyStored();
			}

			@Override
			protected void revertToSnapshot(Integer snapshot) {
				storage.setEnergyStored(snapshot);
			}
		};

		return new EnergyHandler() {
			@Override
			public long getAmountAsLong() {
				return storage.getEnergyStored();
			}

			@Override
			public long getCapacityAsLong() {
				return storage.getMaxEnergyStored();
			}

			@Override
			public int insert(int amount, TransactionContext transaction) {
				journal.updateSnapshots(transaction);
				return storage.receiveEnergy(amount, false);
			}

			@Override
			public int extract(int amount, TransactionContext transaction) {
				journal.updateSnapshots(transaction);
				return storage.extractEnergy(amount, false);
			}
		};
	}

	public static ResourceHandler<FluidResource> fluids(List<StandardTank> tanks) {
		return new TankHandler(tanks);
	}

	private static final class TankHandler implements ResourceHandler<FluidResource> {
		private final List<StandardTank> tanks;
		private final List<SnapshotJournal<FluidStack>> journals;

		private TankHandler(List<StandardTank> tanks) {
			this.tanks = tanks;
			this.journals = tanks.stream().map(TankHandler::journal).toList();
		}

		private static SnapshotJournal<FluidStack> journal(StandardTank tank) {
			return new SnapshotJournal<>() {
				@Override
				protected FluidStack createSnapshot() {
					return tank.getFluid().copy();
				}

				@Override
				protected void revertToSnapshot(FluidStack snapshot) {
					tank.setFluid(snapshot);
				}
			};
		}

		@Override
		public int size() {
			return this.tanks.size();
		}

		@Override
		public FluidResource getResource(int index) {
			return FluidResource.of(this.tanks.get(index).getFluid());
		}

		@Override
		public long getAmountAsLong(int index) {
			return this.tanks.get(index).getFluidAmount();
		}

		@Override
		public long getCapacityAsLong(int index, FluidResource resource) {
			return this.tanks.get(index).getCapacity();
		}

		@Override
		public boolean isValid(int index, FluidResource resource) {
			return this.tanks.get(index).isFluidValid(resource.toStack(1));
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (resource.isEmpty() || amount <= 0) {
				return 0;
			}
			this.journals.get(index).updateSnapshots(transaction);
			return this.tanks.get(index).fill(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE);
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (resource.isEmpty() || amount <= 0) {
				return 0;
			}
			this.journals.get(index).updateSnapshots(transaction);
			return this.tanks.get(index).drain(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE).getAmount();
		}
	}
}
