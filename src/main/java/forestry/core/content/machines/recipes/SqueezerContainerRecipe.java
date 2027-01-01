package forestry.core.content.machines.recipes;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.FluidProductType;
import forestry.api.core.IFluidProduct;
import forestry.api.core.machines.ISqueezerContainerRecipe;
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

import java.util.List;

// todo does this even work?
public record SqueezerContainerRecipe(ItemStackTemplate emptyTemplate, int processingSteps, ItemStackTemplate remnantsTemplate,
                                      float remnantsChance) implements ISqueezerContainerRecipe {
	// Container recipes have no fluid output at all; this is never serialized (there is no "output" codec field
	// below), so createFluidStack() being EMPTY is enough to make TileSqueezer refuse a fluid-fill for these recipes.
	private static final IFluidProduct NO_FLUID_OUTPUT = new IFluidProduct() {
		@Override
		public FluidStack createFluidStack() {
			return FluidStack.EMPTY;
		}

		@Override
		public FluidProductType<?> type() {
			throw new UnsupportedOperationException("SqueezerContainerRecipe's fluid output is never serialized");
		}
	};


	@Override
	public ItemStack emptyContainer() {
		return this.emptyTemplate.create();
	}

	@Override
	public ItemStack remnants() {
		return this.remnantsTemplate.create();
	}

	@Override
	public List<Ingredient> ingredients() {
		return List.of();
	}

	@Override
	public IFluidProduct fluidProduct() {
		return NO_FLUID_OUTPUT;
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return remnants();
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return FactoryRecipeTypes.SQUEEZER_CONTAINER.serializer();
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return FactoryRecipeTypes.SQUEEZER_CONTAINER.type();
	}

	public static class Serializer {
		public static RecipeSerializer<SqueezerContainerRecipe> create() {
			Serializer serializer = new Serializer();
			return new RecipeSerializer<>(serializer.codec(), serializer.streamCodec());
		}

		private static final MapCodec<SqueezerContainerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ItemStackTemplate.CODEC.fieldOf("empty_container").forGetter(SqueezerContainerRecipe::emptyTemplate),
			Codec.INT.fieldOf("processing_steps").forGetter(SqueezerContainerRecipe::processingSteps),
			ItemStackTemplate.CODEC.fieldOf("remnants").forGetter(SqueezerContainerRecipe::remnantsTemplate),
			Codec.FLOAT.fieldOf("remnants_chance").forGetter(SqueezerContainerRecipe::remnantsChance)
		).apply(instance, SqueezerContainerRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, SqueezerContainerRecipe> STREAM_CODEC = StreamCodec.composite(
			ItemStackTemplate.STREAM_CODEC, SqueezerContainerRecipe::emptyTemplate,
			ByteBufCodecs.VAR_INT, SqueezerContainerRecipe::processingSteps,
			ItemStackTemplate.STREAM_CODEC, SqueezerContainerRecipe::remnantsTemplate,
			ByteBufCodecs.FLOAT, SqueezerContainerRecipe::remnantsChance,
			SqueezerContainerRecipe::new
		);

		public MapCodec<SqueezerContainerRecipe> codec() {
			return CODEC;
		}

		public StreamCodec<RegistryFriendlyByteBuf, SqueezerContainerRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
