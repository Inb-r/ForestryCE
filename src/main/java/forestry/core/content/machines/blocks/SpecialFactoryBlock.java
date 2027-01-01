package forestry.core.content.machines.blocks;

import forestry.core.platform.registration.RegistrationIds;
import forestry.core.platform.block.BaseBlock;

public class SpecialFactoryBlock extends BaseBlock<SpecialFactoryBlockType> {
	public SpecialFactoryBlock(SpecialFactoryBlockType type) {
		super(RegistrationIds.block(Properties.of()), type);
	}
}
