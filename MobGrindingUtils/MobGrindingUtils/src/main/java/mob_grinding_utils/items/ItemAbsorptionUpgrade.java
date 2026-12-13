package mob_grinding_utils.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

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
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable(isUpgrade ? "tooltip.hopperupgrade" : "tooltip.hopperdowngrade").withStyle(ChatFormatting.YELLOW));
    }
}