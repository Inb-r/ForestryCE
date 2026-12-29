package forestry.apiculture.client;

import forestry.api.apiculture.IBeeHousing;
import forestry.api.core.genetics.IGenome;
import forestry.apiculture.particles.BeeParticleRender;
import net.minecraft.core.BlockPos;
import java.util.List;

import forestry.api.client.apiculture.IBeeClientManager;
import forestry.api.core.genetics.ILifeStage;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;

public class BeeClientManager implements IBeeClientManager {
	public static final FileToIdConverter CUSTOM_MODEL_LISTER = FileToIdConverter.json("models/item/bees");

	// life stage -> default model location
	private final IdentityHashMap<ILifeStage, Identifier> defaultModels;
	// life stage -> (species id -> custom model location)
	private final IdentityHashMap<ILifeStage, Map<Identifier, Identifier>> customModels;
	// life stage -> (species id -> resource pack model location)
	private final IdentityHashMap<ILifeStage, Map<Identifier, Identifier>> packCustomModels = new IdentityHashMap<>();

	public BeeClientManager(IdentityHashMap<ILifeStage, Identifier> defaultModels, IdentityHashMap<ILifeStage, Map<Identifier, Identifier>> customModels) {
		this.defaultModels = defaultModels;
		this.customModels = customModels;
	}

	// ids are relative to models/item/bees (ex. forestry:forest/drone)
	public void setPackCustomModels(Collection<Identifier> modelIds) {
		this.packCustomModels.clear();

		for (ILifeStage stage : this.defaultModels.keySet()) {
			String stageSuffix = "/" + stage.getSerializedName();
			Map<Identifier, Identifier> models = new HashMap<>();

			for (Identifier id : modelIds) {
				String path = id.getPath();

				if (path.endsWith(stageSuffix)) {
					Identifier speciesId = id.withPath(path.substring(0, path.length() - stageSuffix.length()));
					models.put(speciesId, id.withPrefix("item/bees/"));
				}
			}

			this.packCustomModels.put(stage, models);
		}
	}

	@Override
	public Identifier getModelLocation(ILifeStage stage, Identifier speciesId) {
		Identifier packCustomModel = this.packCustomModels.getOrDefault(stage, Map.of()).get(speciesId);

		if (packCustomModel != null) {
			return packCustomModel;
		}

		Map<Identifier, Identifier> customs = this.customModels.get(stage);
		Identifier custom = customs == null ? null : customs.get(speciesId);

		if (custom != null) {
			return custom;
		}

		return Objects.requireNonNull(this.defaultModels.get(stage), "No default bee model registered for life stage " + stage.getSerializedName());
	}

	@Override
	public Identifier getDefaultModelLocation(ILifeStage stage) {
		return Objects.requireNonNull(this.defaultModels.get(stage), "No default bee model registered for life stage " + stage.getSerializedName());
	}

	@Override
	public Collection<Identifier> getAllModelLocations(ILifeStage stage) {
		LinkedHashSet<Identifier> locations = new LinkedHashSet<>();
		Identifier defaultModel = this.defaultModels.get(stage);

		if (defaultModel != null) {
			locations.add(defaultModel);
		}

		Map<Identifier, Identifier> customs = this.customModels.get(stage);

		if (customs != null) {
			locations.addAll(customs.values());
		}

		locations.addAll(this.packCustomModels.getOrDefault(stage, Map.of()).values());

		return locations;
	}

	@Override
	public void addBeeHiveParticles(IBeeHousing housing, IGenome genome, List<BlockPos> flowerPositions) {
		BeeParticleRender.addBeeHiveFX(housing, genome, flowerPositions);
	}
}
