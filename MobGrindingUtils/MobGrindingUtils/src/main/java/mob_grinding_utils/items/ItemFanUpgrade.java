package mob_grinding_utils.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class ItemFanUpgrade extends Item {
	public enum UpgradeType {
		WIDTH, HEIGHT, SPEED, SLOW
	}
	public final UpgradeType upgradeType;

	public ItemFanUpgrade(Properties properties, UpgradeType type) {
		super(properties);
		upgradeType = type;
	}

	@Override
	public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
        builder.accept(switch(upgradeType) {
            case WIDTH -> Component.translatable("tooltip.fanupgrade_width").withStyle(ChatFormatting.YELLOW);
            case HEIGHT -> Component.translatable("tooltip.fanupgrade_height").withStyle(ChatFormatting.YELLOW);
            case SPEED -> Component.translatable("tooltip.fanupgrade_distance").withStyle(ChatFormatting.YELLOW);
            case SLOW -> Component.translatable("tooltip.fandowngrade_distance").withStyle(ChatFormatting.YELLOW);
        });
	}

}