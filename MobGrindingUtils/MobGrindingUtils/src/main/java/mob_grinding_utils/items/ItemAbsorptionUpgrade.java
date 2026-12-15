package mob_grinding_utils.items;

import mob_grinding_utils.MobGrindingUtils;
import mob_grinding_utils.components.MGUComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ItemAbsorptionUpgrade extends Item {
    private final boolean isUpgrade;
    public ItemAbsorptionUpgrade(Properties properties, boolean isUpgrade) {
        super(properties);
        this.isUpgrade = isUpgrade;
    }

    public boolean isUpgrade() {
        return isUpgrade;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        MobGrindingUtils.LOGGER.info("Absorption Upgrade used: " + isUpgrade);
        MobGrindingUtils.LOGGER.info("Component: " + player.getItemInHand(hand).has(MGUComponents.STATIC_TOOLTIP));
        MobGrindingUtils.LOGGER.info("Component lines: " + player.getItemInHand(hand).get(MGUComponents.STATIC_TOOLTIP).lines());
        return super.use(level, player, hand);
    }

    /*    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable(isUpgrade ? "tooltip.hopperupgrade" : "tooltip.hopperdowngrade").withStyle(ChatFormatting.YELLOW));
    }*/ //Testing new tooltip system.
}