package forestry.core.content.machines.recipes;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.core.machines.IMoistenerRecipe;
import forestry.core.content.machines.features.FactoryRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public record MoistenerRecipe(Ingredient ingredient, ItemStackTemplate resultTemplate, int processingTime) implements IMoistenerRecipe {
	@Override
	public ItemStack result() {
		return this.resultTemplate.create();
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return result();
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return FactoryRecipeTypes.MOISTENER.serializer();
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return FactoryRecipeTypes.MOISTENER.type();
	}

	public static class Serializer {
		public static RecipeSerializer<MoistenerRecipe> create() {
			Serializer serializer = new Serializer();
			return new RecipeSerializer<>(serializer.codec(), serializer.streamCodec());
		}

		private static final MapCodec<MoistenerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(MoistenerRecipe::ingredient),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(MoistenerRecipe::resultTemplate),
			Codec.INT.fieldOf("processing_time").forGetter(MoistenerRecipe::processingTime)
		).apply(instance, MoistenerRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, MoistenerRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, MoistenerRecipe::ingredient,
			ItemStackTemplate.STREAM_CODEC, MoistenerRecipe::resultTemplate,
			ByteBufCodecs.VAR_INT, MoistenerRecipe::processingTime,
			MoistenerRecipe::new
		);

		public MapCodec<MoistenerRecipe> codec() {
			return CODEC;
		}

		public StreamCodec<RegistryFriendlyByteBuf, MoistenerRecipe> streamCodec() {
			return STREAM_CODEC;
		}
	}
}
