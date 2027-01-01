package forestry.arboriculture.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import forestry.api.core.genetics.IIndividual;
import forestry.api.core.genetics.capability.IIndividualHandlerItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** The species of the individual in a stack, so an item definition can choose a model for it. */
public record SpeciesSelectProperty() implements SelectItemModelProperty<Identifier> {
	public static final SelectItemModelProperty.Type<SpeciesSelectProperty, Identifier> TYPE =
		SelectItemModelProperty.Type.create(MapCodec.unit(new SpeciesSelectProperty()), Identifier.CODEC);

	@Nullable
	@Override
	public Identifier get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
		IIndividual individual = IIndividualHandlerItem.getIndividual(stack);
		return individual == null ? null : individual.getSpecies().id();
	}

	@Override
	public Codec<Identifier> valueCodec() {
		return Identifier.CODEC;
	}

	@Override
	public SelectItemModelProperty.Type<SpeciesSelectProperty, Identifier> type() {
		return TYPE;
	}
}
