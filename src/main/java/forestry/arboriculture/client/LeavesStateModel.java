package forestry.arboriculture.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.ForestryConstants;
import forestry.api.arboriculture.ITreeSpecies;
import forestry.api.arboriculture.genetics.IFruit;
import forestry.api.client.IForestryClientApi;
import forestry.api.core.genetics.alleles.TreeChromosomes;
import forestry.arboriculture.leaves.DecorativeLeavesBlock;
import forestry.arboriculture.leaves.DefaultFruitLeavesBlock;
import forestry.arboriculture.leaves.DefaultLeavesBlock;
import forestry.arboriculture.leaves.LeavesBlockEntity;
import forestry.core.platform.util.SpeciesUtil;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws Forestry leaves: a leaf cube chosen by species, plus a fruit overlay. The blockstate file lists
 * the leaf and fruit textures, and there is one small model file for each of them.
 */
public class LeavesStateModel implements DynamicBlockStateModel {
	private static final Identifier DEFAULT_LEAF = ForestryConstants.forestry("block/leaves/oak");

	private final Map<Identifier, BlockStateModelPart> leaves;
	private final Map<Identifier, BlockStateModelPart> fruits;

	private LeavesStateModel(Map<Identifier, BlockStateModelPart> leaves, Map<Identifier, BlockStateModelPart> fruits) {
		this.leaves = leaves;
		this.fruits = fruits;
	}

	private record Look(BlockStateModelPart leaf, @Nullable BlockStateModelPart fruit) {
	}

	private Look lookAt(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		Block block = state.getBlock();
		ITreeSpecies species = null;
		boolean pollinated = false;
		Identifier fruit = null;

		Identifier fixedSpecies = block instanceof DefaultLeavesBlock leavesBlock ? leavesBlock.getSpeciesId()
			: block instanceof DecorativeLeavesBlock leavesBlock ? leavesBlock.getSpeciesId()
			: block instanceof DefaultFruitLeavesBlock leavesBlock ? leavesBlock.getSpeciesId()
			: null;

		if (fixedSpecies != null) {
			species = SpeciesUtil.TREE_TYPE.get().getSpeciesSafe(fixedSpecies);
			if (species != null && !(block instanceof DefaultLeavesBlock)) {
				IFruit bearing = species.getDefaultGenome().resolveActive(TreeChromosomes.FRUIT);
				fruit = bearing.getDecorativeSprite();
			}
		} else {
			ModelData data = level.getModelData(pos);
			species = data.get(LeavesBlockEntity.PROPERTY_SPECIES);
			pollinated = Boolean.TRUE.equals(data.get(LeavesBlockEntity.PROPERTY_POLLINATED));
			fruit = data.get(LeavesBlockEntity.PROPERTY_FRUIT_TEXTURE);
		}

		Identifier leaf = DEFAULT_LEAF;
		if (species != null) {
			leaf = IForestryClientApi.INSTANCE.getTreeManager().getLeafSprite(species).get(pollinated, true);
		}
		return new Look(this.leaves.getOrDefault(leaf, this.leaves.get(DEFAULT_LEAF)), fruit == null ? null : this.fruits.get(fruit));
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
		Look look = lookAt(level, pos, state);
		output.add(look.leaf());
		if (look.fruit() != null) {
			output.add(look.fruit());
		}
	}

	@Override
	public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
		return lookAt(level, pos, state);
	}

	@Override
	public Material.Baked particleMaterial() {
		return this.leaves.get(DEFAULT_LEAF).particleMaterial();
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		return lookAt(level, pos, state).leaf().particleMaterial();
	}

	@Override
	public int materialFlags() {
		return this.leaves.get(DEFAULT_LEAF).materialFlags();
	}

	public record Unbaked(List<Identifier> leaves, List<Identifier> fruits) implements CustomUnbakedBlockStateModel {
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Identifier.CODEC.listOf().fieldOf("leaves").forGetter(Unbaked::leaves),
			Identifier.CODEC.listOf().fieldOf("fruits").forGetter(Unbaked::fruits)
		).apply(instance, Unbaked::new));

		/** The model file that shows one texture. */
		private static Identifier model(String folder, Identifier texture) {
			String path = texture.getPath();
			return ForestryConstants.forestry("block/" + folder + "/" + path.substring(path.lastIndexOf('/') + 1));
		}

		@Override
		public MapCodec<Unbaked> codec() {
			return CODEC;
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			Map<Identifier, BlockStateModelPart> leafParts = new HashMap<>();
			Map<Identifier, BlockStateModelPart> fruitParts = new HashMap<>();
			this.leaves.forEach(texture -> leafParts.put(texture, new Variant(model("leaf_cube", texture)).bake(baker)));
			this.fruits.forEach(texture -> fruitParts.put(texture, new Variant(model("leaf_fruit", texture)).bake(baker)));
			return new LeavesStateModel(leafParts, fruitParts);
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			this.leaves.forEach(texture -> new Variant(model("leaf_cube", texture)).resolveDependencies(resolver));
			this.fruits.forEach(texture -> new Variant(model("leaf_fruit", texture)).resolveDependencies(resolver));
		}
	}
}
