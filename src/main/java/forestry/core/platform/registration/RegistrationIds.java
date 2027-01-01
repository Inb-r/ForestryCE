package forestry.core.platform.registration;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Minecraft requires items and blocks to know their ID while they are constructed. Registration records
 * the ID here, and every place that creates properties passes them through {@link #item} or {@link #block}.
 */
public final class RegistrationIds {
	private static final ThreadLocal<ResourceKey<Item>> ITEM = new ThreadLocal<>();
	private static final ThreadLocal<ResourceKey<Block>> BLOCK = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> BLOCK_ITEM = ThreadLocal.withInitial(() -> false);

	public static <T> T constructItem(String namespace, String path, boolean blockItem, Supplier<T> constructor) {
		ITEM.set(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, path)));
		BLOCK_ITEM.set(blockItem);
		try {
			return constructor.get();
		} finally {
			ITEM.remove();
			BLOCK_ITEM.remove();
		}
	}

	public static <T> T constructBlock(String namespace, String path, Supplier<T> constructor) {
		BLOCK.set(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, path)));
		try {
			return constructor.get();
		} finally {
			BLOCK.remove();
		}
	}

	public static Item.Properties item(Item.Properties properties) {
		@Nullable ResourceKey<Item> id = ITEM.get();
		if (id != null) {
			properties.setId(id);
			if (BLOCK_ITEM.get()) {
				// keeps the "block.forestry.*" translation keys
				properties.useBlockDescriptionPrefix();
			}
		}
		return properties;
	}

	public static BlockBehaviour.Properties block(BlockBehaviour.Properties properties) {
		@Nullable ResourceKey<Block> id = BLOCK.get();
		if (id != null) {
			properties.setId(id);
		}
		return properties;
	}
}
