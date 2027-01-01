package forestry.core.content.machines.recipes;

import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IFabricatorSmeltingRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

public record FabricatorSmeltingRecipe(Ingredient ingredient, FluidStackTemplate resultTemplate,
									   int meltingPoint) implements IFabricatorSmeltingRecipe {
	@Override
	public FluidStack resultFluid() {
		return this.resultTemplate.create();
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return FactoryRecipeTypes.FABRICATOR_SMELTING.serializer();
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return FactoryRecipeTypes.FABRICATOR_SMELTING.type();
	}

	public static class Serializer {
		public static RecipeSerializer<FabricatorSmeltingRecipe> create() {
			Serializer serializer = new Serializer();
			return new RecipeSerializer<>(serializer.codec(), serializer.streamCodec());
		}

		private static final MapCodec<FabricatorSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(FabricatorSmeltingRecipe::ingredient),
			FluidStackTemplate.CODEC.fieldOf("result_fluid").forGetter(FabricatorSmeltingRecipe::resultTemplate),
			Codec.INT.fieldOf("melting_point").forGetter(FabricatorSmeltingRecipe::meltingPoint)
		).apply(instance, FabricatorSmeltingRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, FabricatorSmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, FabricatorSmeltingRecipe::ingredient,
			FluidStackTemplate.STREAM_CODEC, FabricatorSmeltingRecipe::resultTemplate,
			ByteBufCodecs.VAR_INT, FabricatorSmeltingRecipe::meltingPoint,
			FabricatorSmeltingRecipe::new
		);

		public MapCodec<FabricatorSmeltingRecipe> codec() {
			return CODEC;
		}

		public StreamCodec<RegistryFriendlyByteBuf, FabricatorSmeltingRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
