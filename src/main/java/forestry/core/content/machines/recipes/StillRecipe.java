package forestry.core.content.machines.recipes;

import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IStillRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record StillRecipe(int processingSteps, SizedFluidIngredient fluidIngredient, FluidStackTemplate resultTemplate) implements IStillRecipe {
	@Override
	public FluidStack resultFluid() {
		return this.resultTemplate.create();
	}

	@Override
	public boolean matches(FluidStack input) {
		return this.fluidIngredient.test(input);
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return FactoryRecipeTypes.STILL.serializer();
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return FactoryRecipeTypes.STILL.type();
	}

	public static class Serializer {
		public static RecipeSerializer<StillRecipe> create() {
			Serializer serializer = new Serializer();
			return new RecipeSerializer<>(serializer.codec(), serializer.streamCodec());
		}

		private static final MapCodec<StillRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.INT.fieldOf("processing_steps").forGetter(StillRecipe::processingSteps),
			SizedFluidIngredient.CODEC.fieldOf("fluid_ingredient").forGetter(StillRecipe::fluidIngredient),
			FluidStackTemplate.CODEC.fieldOf("result_fluid").forGetter(StillRecipe::resultTemplate)
		).apply(instance, StillRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, StillRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, StillRecipe::processingSteps,
			SizedFluidIngredient.STREAM_CODEC, StillRecipe::fluidIngredient,
			FluidStackTemplate.STREAM_CODEC, StillRecipe::resultTemplate,
			StillRecipe::new
		);

		public MapCodec<StillRecipe> codec() {
			return CODEC;
		}

		public StreamCodec<RegistryFriendlyByteBuf, StillRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
