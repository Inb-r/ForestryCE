package forestry.arboriculture.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.arboriculture.ITreeSpecies;
import forestry.arboriculture.sapling.SaplingBlockEntity;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws a planted sapling with the model of its species, which comes from the block entity.
 * Species that the blockstate file does not list use the default model.
 */
public class SaplingStateModel implements DynamicBlockStateModel {
	private final BlockStateModelPart defaultPart;
	private final Map<Identifier, BlockStateModelPart> parts;

	private SaplingStateModel(BlockStateModelPart defaultPart, Map<Identifier, BlockStateModelPart> parts) {
		this.defaultPart = defaultPart;
		this.parts = parts;
	}

	private BlockStateModelPart partAt(BlockAndTintGetter level, BlockPos pos) {
		ITreeSpecies species = level.getModelData(pos).get(SaplingBlockEntity.TREE_SPECIES);
		return species == null ? this.defaultPart : this.parts.getOrDefault(species.id(), this.defaultPart);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
		output.add(partAt(level, pos));
	}

	@Override
	public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		return partAt(level, pos);
	}

	@Override
	public Material.Baked particleMaterial() {
		return this.defaultPart.particleMaterial();
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		return partAt(level, pos).particleMaterial();
	}

	@Override
	public int materialFlags() {
		return this.defaultPart.materialFlags();
	}

	public record Unbaked(Identifier defaultModel, Map<Identifier, Identifier> models) implements CustomUnbakedBlockStateModel {
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Identifier.CODEC.fieldOf("default").forGetter(Unbaked::defaultModel),
			com.mojang.serialization.Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC).fieldOf("models").forGetter(Unbaked::models)
		).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> codec() {
			return CODEC;
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			Map<Identifier, BlockStateModelPart> parts = new HashMap<>();
			this.models.forEach((species, model) -> parts.put(species, new Variant(model).bake(baker)));
			return new SaplingStateModel(new Variant(this.defaultModel).bake(baker), parts);
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			new Variant(this.defaultModel).resolveDependencies(resolver);
			this.models.values().forEach(model -> new Variant(model).resolveDependencies(resolver));
		}
	}
}
