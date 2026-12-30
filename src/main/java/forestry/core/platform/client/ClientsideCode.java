package forestry.core.platform.client;

import forestry.core.engine.genetics.root.ClientBreedingHandler;
import forestry.core.engine.genetics.root.ServerBreedingHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.material.Fluid;

import javax.annotation.Nullable;
import java.util.Optional;

// Rule of thumb for safely calling client code: client classes must be in the body of a static method
// in another class (like this one), guarded by an if statement checking FMLEnvironment.dist == Dist.CLIENT
// Calls to this class must be guarded by an if statement.
// DistExecutor will be deprecated for removal in 1.20, and it doesn't work anyway.
public class ClientsideCode {
	public static ServerBreedingHandler newBreedingHandler() {
		return new ClientBreedingHandler();
	}

	// clients no longer hold the full recipe list, so the server sends the types Forestry needs
	private static RecipeMap recipes = RecipeMap.EMPTY;

	public static void setRecipeMap(RecipeMap received) {
		recipes = received;
	}

	@Nullable
	public static RecipeMap getRecipeMap() {
		return Minecraft.getInstance().getConnection() == null ? null : recipes;
	}

	public static Registry<Fluid> getFluidRegistry() {
		return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.FLUID);
	}

	public static void markForUpdate(BlockPos pos) {
		Minecraft.getInstance().levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
	}

	public static RegistryAccess getRegistryAccess() {
		return Minecraft.getInstance().level.registryAccess();
	}

	public static Optional<Resource> getResource(Identifier path) {
		return Minecraft.getInstance().getResourceManager().getResource(path);
	}
}
