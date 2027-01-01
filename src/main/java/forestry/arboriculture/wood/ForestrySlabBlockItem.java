package forestry.arboriculture.wood;

import forestry.core.platform.registration.RegistrationIds;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

public class ForestrySlabBlockItem extends BlockItem {
	public ForestrySlabBlockItem(ForestrySlabBlock block) {
		super(block, RegistrationIds.item(new Item.Properties()));
	}

	@Override
	public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType, FuelValues fuelValues) {
		ForestrySlabBlock forestrySlab = (ForestrySlabBlock) getBlock();

		if (forestrySlab.isFireproof()) {
			return 0;
		} else {
			return 150;
		}
	}
}
