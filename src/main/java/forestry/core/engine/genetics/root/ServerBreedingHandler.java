package forestry.core.engine.genetics.root;

import forestry.api.ForestryConstants;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.Codec;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Locale;
import java.util.Map;
import com.mojang.authlib.GameProfile;
import forestry.api.core.genetics.IBreedingTracker;
import forestry.api.core.genetics.ISpeciesType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;

public class ServerBreedingHandler implements BreedingTrackerManager.SidedHandler {
	private static final Map<String, SavedDataType<SavedData>> TYPES = new ConcurrentHashMap<>();

	private static SavedDataType<SavedData> savedDataType(ISpeciesType<?, ?> type, String filename) {
		Codec<SavedData> codec = CompoundTag.CODEC.xmap(
			tag -> (SavedData) type.createBreedingTracker(tag),
			data -> {
				CompoundTag tag = new CompoundTag();
				((IBreedingTracker) data).save(tag);
				return tag;
			});
		Identifier id = ForestryConstants.forestry(filename.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_"));
		return new SavedDataType<>(id, () -> (SavedData) type.createBreedingTracker(), codec);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends IBreedingTracker> T getTracker(ISpeciesType<?, ?> type, LevelAccessor level, @Nullable GameProfile profile) {
		String filename = type.getBreedingTrackerFile(profile);
		ServerLevel overworld = level.getServer().getLevel(Level.OVERWORLD);
		T tracker = (T) overworld.getDataStorage().computeIfAbsent(TYPES.computeIfAbsent(filename, name -> savedDataType(type, name)));
		type.initializeBreedingTracker(tracker, overworld, profile);
		return tracker;
	}
}
