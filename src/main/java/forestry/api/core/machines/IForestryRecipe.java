package forestry.api.core.machines;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;

public interface IForestryRecipe extends Recipe<RecipeInput> {
	ItemStack getResultItem(HolderLookup.Provider lookup);

	@Deprecated
	@Override
	default boolean matches(RecipeInput inv, Level level) {
		return false;
	}

	@Deprecated
	@Override
	default ItemStack assemble(RecipeInput inv) {
		return ItemStack.EMPTY;
	}

	default NonNullList<ItemStack> getRemainingItems(RecipeInput inv) {
		return NonNullList.create();
	}

	// keeps machine recipes out of the vanilla recipe book
	@Deprecated
	@Override
	default boolean isSpecial() {
		return true;
	}

	@Override
	default boolean showNotification() {
		return false;
	}

	@Override
	default String group() {
		return "forestry";
	}

	@Override
	default PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	default RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}
}
