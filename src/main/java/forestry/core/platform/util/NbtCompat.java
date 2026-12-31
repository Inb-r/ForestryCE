package forestry.core.platform.util;

import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

/** Reads and writes values in the layout used by earlier versions of the mod. */
public final class NbtCompat {
	public static Tag saveItem(ItemStack stack, HolderLookup.Provider registries) {
		if (stack.isEmpty()) {
			return new CompoundTag();
		}
		return ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
	}

	public static Optional<ItemStack> parseItem(HolderLookup.Provider registries, Tag tag) {
		if (tag instanceof CompoundTag compound && compound.isEmpty()) {
			return Optional.empty();
		}
		return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result();
	}

	public static Tag saveFluid(FluidStack stack, HolderLookup.Provider registries) {
		return FluidStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
	}

	public static FluidStack parseFluid(HolderLookup.Provider registries, Tag tag) {
		return FluidStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(FluidStack.EMPTY);
	}

	public static boolean hasUUID(CompoundTag tag, String key) {
		return tag.read(key, UUIDUtil.CODEC).isPresent();
	}

	public static UUID getUUID(CompoundTag tag, String key) {
		return tag.read(key, UUIDUtil.CODEC).orElseThrow();
	}

	public static void putUUID(CompoundTag tag, String key, UUID id) {
		tag.store(key, UUIDUtil.CODEC, id);
	}

	public static Optional<BlockPos> readBlockPos(CompoundTag tag, String key) {
		return tag.read(key, BlockPos.CODEC);
	}

	public static Tag writeBlockPos(BlockPos pos) {
		return BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).getOrThrow();
	}
}
