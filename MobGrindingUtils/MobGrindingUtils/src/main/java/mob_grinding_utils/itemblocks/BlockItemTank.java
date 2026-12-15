package mob_grinding_utils.itemblocks;

import mob_grinding_utils.blocks.BlockTank;
import mob_grinding_utils.components.MGUComponents;
import net.minecraft.world.item.BlockItem;

public class BlockItemTank extends BlockItem {

	public BlockItemTank(BlockTank blockIn, int capacity, Properties builder) {
		super(blockIn, builder.component(MGUComponents.FLUID_CAPACITY, capacity));
		this.capacity = capacity;
	}
	private final int capacity;

/*	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
		if (stack.has(MGUComponents.FLUID)) {
			FluidStack fluid = stack.getOrDefault(MGUComponents.FLUID, FluidContents.EMPTY).get();
			if (!fluid.isEmpty()) {
				builder.accept(Component.literal("Contains: " + fluid.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
				builder.accept(Component.literal(String.format("%dMb/%dMb", fluid.getAmount(),capacity)).withStyle(ChatFormatting.BLUE));
			}
		}
		else
			builder.accept(Component.literal(String.format("Holds %dMb (%d Buckets)", capacity, capacity / 1000)).withStyle(ChatFormatting.BLUE));
	} //TODO replace with the new tooltip system.*/
}
