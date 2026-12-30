package forestry.core.engine.genetics.mutations;

import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Recipe;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.IForestryApi;
import forestry.api.core.genetics.IMutationCondition;
import forestry.api.core.genetics.ISpecies;
import forestry.api.core.genetics.ISpeciesType;
import forestry.api.core.genetics.alleles.Allele;
import forestry.api.core.genetics.alleles.IChromosome;
import forestry.api.core.genetics.alleles.IKaryotype;
import forestry.api.core.machines.IForestryRecipe;
import forestry.core.engine.genetics.GenomeCodecs;
import forestry.core.features.GeneticsRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * A data-holder recipe representing a single mutation, loaded from a datapack. It is not a crafting recipe;
 * it piggybacks on Minecraft's recipe sync to load and network mutation data per species type.
 */
public record MutationRecipe(Identifier speciesTypeId, Identifier firstParentId,
							 Identifier secondParentId, Identifier resultId, float chance,
							 List<IMutationCondition> conditions,
							 Map<Identifier, Allele<?>> resultAlleles) implements IForestryRecipe {

	@Nullable
	public <S extends ISpecies<?>> Mutation<S> toMutation(ISpeciesType<S, ?> type, Function<Identifier, S> lookup) {
		S first = lookup.apply(this.firstParentId);
		S second = lookup.apply(this.secondParentId);
		S result = lookup.apply(this.resultId);
		if (first == null || second == null || result == null) {
			return null;
		}
		IKaryotype karyotype = type.getKaryotype();
		Map<IChromosome<?>, Allele<?>> resolved = new IdentityHashMap<>();
		this.resultAlleles.forEach((chromId, allele) -> {
			IChromosome<?> chrom = karyotype.getChromosome(chromId);
			if (chrom != null) {
				resolved.put(chrom, allele);
			}
		});
		return new Mutation<>(type, first, second, result, resolved, this.chance, this.conditions);
	}

	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeType<? extends Recipe<RecipeInput>> getType() {
		return Objects.requireNonNull(GeneticsRecipeTypes.forType(this.speciesTypeId), () -> "No mutation recipe type for species type " + this.speciesTypeId).type();
	}

	@Override
	public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
		return Objects.requireNonNull(GeneticsRecipeTypes.forType(this.speciesTypeId), () -> "No mutation recipe type for species type " + this.speciesTypeId).serializer();
	}

	public static class Serializer {
		public static RecipeSerializer<MutationRecipe> create(Identifier speciesTypeId) {
			Serializer serializer = new Serializer(speciesTypeId);
			// built on first use, because the species types are not ready when the serializer is registered
			return new RecipeSerializer<>(
				MapCodec.recursive("forestry_mutation", self -> serializer.codec()),
				StreamCodec.recursive(self -> serializer.streamCodec()));
		}

		private final Identifier speciesTypeId;
		@Nullable
		private MapCodec<MutationRecipe> codec;
		@Nullable
		private StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec;

		public Serializer(Identifier speciesTypeId) {
			this.speciesTypeId = speciesTypeId;
		}

		public MapCodec<MutationRecipe> codec() {
			MapCodec<MutationRecipe> codec = this.codec;
			if (codec == null) {
				codec = buildCodec(this.speciesTypeId);
				this.codec = codec;
			}
			return codec;
		}

		public StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec() {
			StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec = this.streamCodec;
			if (streamCodec == null) {
				streamCodec = buildStreamCodec(this.speciesTypeId);
				this.streamCodec = streamCodec;
			}
			return streamCodec;
		}

		private static IKaryotype karyotype(Identifier speciesTypeId) {
			ISpeciesType<?, ?> speciesType = IForestryApi.INSTANCE.getGeneticManager().getSpeciesTypeSafe(speciesTypeId);
			if (speciesType == null) {
				throw new JsonParseException("No species type is registered with id " + speciesTypeId + ", so its mutations cannot be read");
			}
			return speciesType.getKaryotype();
		}

		private static MapCodec<MutationRecipe> buildCodec(Identifier speciesTypeId) {
			Codec<Map<Identifier, Allele<?>>> resultAllelesCodec = GenomeCodecs.alleleMapCodec(karyotype(speciesTypeId));
			return RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.fieldOf("first").forGetter(MutationRecipe::firstParentId),
				Identifier.CODEC.fieldOf("second").forGetter(MutationRecipe::secondParentId),
				Identifier.CODEC.fieldOf("result").forGetter(MutationRecipe::resultId),
				Codec.FLOAT.fieldOf("chance").forGetter(MutationRecipe::chance),
				IMutationCondition.LIST_CODEC.optionalFieldOf("conditions", List.of()).forGetter(MutationRecipe::conditions),
				resultAllelesCodec.optionalFieldOf("result_alleles", Map.of()).forGetter(MutationRecipe::resultAlleles)
			).apply(instance, (first, second, result, chance, conditions, resultAlleles) -> new MutationRecipe(speciesTypeId, first, second, result, chance, conditions, resultAlleles)));
		}

		private static StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> buildStreamCodec(Identifier speciesTypeId) {
			IKaryotype karyotype = karyotype(speciesTypeId);
			StreamCodec<RegistryFriendlyByteBuf, Map<Identifier, Allele<?>>> resultAllelesStreamCodec = GenomeCodecs.alleleMapStreamCodec(karyotype);

			return StreamCodec.of(
				// encode
				(buf, recipe) -> {
					Identifier.STREAM_CODEC.encode(buf, recipe.firstParentId);
					Identifier.STREAM_CODEC.encode(buf, recipe.secondParentId);
					Identifier.STREAM_CODEC.encode(buf, recipe.resultId);
					buf.writeFloat(recipe.chance);
					IMutationCondition.LIST_STREAM_CODEC.encode(buf, recipe.conditions);
					resultAllelesStreamCodec.encode(buf, recipe.resultAlleles);
				},
				// decode
				buf -> {
					Identifier first = Identifier.STREAM_CODEC.decode(buf);
					Identifier second = Identifier.STREAM_CODEC.decode(buf);
					Identifier result = Identifier.STREAM_CODEC.decode(buf);
					float chance = buf.readFloat();
					List<IMutationCondition> conditions = IMutationCondition.LIST_STREAM_CODEC.decode(buf);
					Map<Identifier, Allele<?>> resultAlleles = resultAllelesStreamCodec.decode(buf);
					return new MutationRecipe(speciesTypeId, first, second, result, chance, conditions, resultAlleles);
				}
			);
		}
	}
}
