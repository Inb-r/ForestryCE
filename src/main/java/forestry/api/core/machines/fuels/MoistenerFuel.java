package forestry.api.core.machines.fuels;

import net.minecraft.world.item.ItemStackTemplate;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

/**
 * Data map value for items usable as a resource by the Moistener.
 *
 * @param product        The item that leaves the moistener's working slot (i.e. mouldy wheat, decayed wheat, mulch)
 * @param stage          What stage this product represents. Resources with lower stage value are consumed first
 * @param moistenerValue How much this item contributes to the final product of the moistener (i.e. mycelium)
 */
public record MoistenerFuel(ItemStackTemplate productTemplate, int stage, int moistenerValue) {
	/** A new stack of the product. Only usable once a world or datapack has loaded. */
	public ItemStack product() {
		return this.productTemplate.create();
	}

	public static final Codec<MoistenerFuel> CODEC = RecordCodecBuilder.create(inst -> inst.group(
			ItemStackTemplate.CODEC.fieldOf("product").forGetter(MoistenerFuel::productTemplate),
			Codec.INT.fieldOf("stage").forGetter(MoistenerFuel::stage),
			Codec.INT.fieldOf("moistener_value").forGetter(MoistenerFuel::moistenerValue)
	).apply(inst, MoistenerFuel::new));
}
