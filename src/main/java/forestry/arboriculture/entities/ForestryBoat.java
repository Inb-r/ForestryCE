package forestry.arboriculture.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import forestry.arboriculture.wood.ForestryWoodType;
import forestry.arboriculture.features.ArboricultureBlocks;
import forestry.arboriculture.features.ArboricultureEntities;
import forestry.arboriculture.features.ArboricultureItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ForestryBoat extends Boat {
	private static final EntityDataAccessor<Integer> DATA_ID_WOOD_TYPE = SynchedEntityData.defineId(ForestryBoat.class, EntityDataSerializers.INT);

	public ForestryBoat(EntityType<? extends Boat> type, Level level) {
		this(type, level, new ForestryBoat[1]);
	}

	// vanilla wants the drop item as a supplier, which cannot refer to this boat until it is constructed
	private ForestryBoat(EntityType<? extends Boat> type, Level level, ForestryBoat[] self) {
		super(type, level, () -> self[0].dropItem());
		self[0] = this;
	}

	public ForestryBoat(Level level, double x, double y, double z) {
		this(ArboricultureEntities.BOAT.entityType(), level);

		setPos(x, y, z);
		this.xo = x;
		this.yo = y;
		this.zo = z;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ID_WOOD_TYPE, ForestryWoodType.CAMELTHORN.ordinal());
	}

	protected Item dropItem() {
		return ArboricultureItems.BOAT.item(getWoodType());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putString("type", getWoodType().name());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		try {
			setWoodType(ForestryWoodType.valueOf(input.getStringOr("type", ForestryWoodType.CAMELTHORN.name())));
		} catch (IllegalArgumentException e) {
			setWoodType(ForestryWoodType.CAMELTHORN);
		}
	}

	public void setWoodType(ForestryWoodType woodType) {
		this.entityData.set(DATA_ID_WOOD_TYPE, woodType.ordinal());
	}

	public ForestryWoodType getWoodType() {
		return ForestryWoodType.VALUES[this.entityData.get(DATA_ID_WOOD_TYPE)];
	}
}
