package mob_grinding_utils.items;

import net.minecraft.world.item.Item;

public class ItemAbsorptionUpgrade extends Item {
    private final boolean isUpgrade;
    public ItemAbsorptionUpgrade(Properties properties, boolean isUpgrade) {
        super(properties);
        this.isUpgrade = isUpgrade;
    }

    public boolean isUpgrade() {
        return isUpgrade;
    }

/*    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable(isUpgrade ? "tooltip.hopperupgrade" : "tooltip.hopperdowngrade").withStyle(ChatFormatting.YELLOW));
    }*/ //Testing new tooltip system.
}