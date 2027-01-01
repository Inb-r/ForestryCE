package forestry.core.content.machines.recipes;

import java.util.Optional;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.ForestryCodecs;
import forestry.api.core.IFluidProduct;
import forestry.api.core.machines.ISqueezerRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;

public record SqueezerRecipe(int processingSteps, List<Ingredient> ingredients, IFluidProduct fluidProduct,
							 Optional<ItemStackTemplate> remnantsTemplate, float remnantsChance) implements ISqueezerRecipe {
	@Override
	public ItemStack remnants() {
		return this.remnantsTemplate.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return FactoryRecipeTypes.SQUEEZER.serializer();
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return FactoryRecipeTypes.SQUEEZER.type();
	}

	public static class Serializer {
		public static RecipeSerializer<SqueezerRecipe> create() {
			Serializer serializer = new Serializer();
			return new RecipeSerializer<>(serializer.codec(), serializer.streamCodec());
		}

		// ingredient list [1,9] because of 3x3 grid
		private static final MapCodec<SqueezerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.INT.fieldOf("processing_steps").forGetter(SqueezerRecipe::processingSteps),
			Codec.list(Ingredient.CODEC, 1, 9).fieldOf("ingredients").forGetter(SqueezerRecipe::ingredients),
			IFluidProduct.CODEC.fieldOf("fluid_product").forGetter(SqueezerRecipe::fluidProduct),
			ItemStackTemplate.CODEC.optionalFieldOf("remnants").forGetter(SqueezerRecipe::remnantsTemplate),
			Codec.FLOAT.fieldOf("remnants_chance").forGetter(SqueezerRecipe::remnantsChance)
		).apply(instance, SqueezerRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, SqueezerRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SqueezerRecipe::processingSteps,
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(9)), SqueezerRecipe::ingredients,
			IFluidProduct.STREAM_CODEC, SqueezerRecipe::fluidProduct,
			ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), SqueezerRecipe::remnantsTemplate,
			ByteBufCodecs.FLOAT, SqueezerRecipe::remnantsChance,
			SqueezerRecipe::new
		);

		public MapCodec<SqueezerRecipe> codec() {
			return CODEC;
		}

		public StreamCodec<RegistryFriendlyByteBuf, SqueezerRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
