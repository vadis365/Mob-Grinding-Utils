package mob_grinding_utils.items;

import com.mojang.serialization.Codec;
import mob_grinding_utils.components.MGUComponents;
import mob_grinding_utils.util.RL;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class ItemGMChickenFeed extends Item {
	public enum FeedType implements StringRepresentable {
		MOB("mob"), CURSED("cursed"), NUTRITIOUS("nutritious");

        private final String name;
        public static final Codec<FeedType> CODEC = StringRepresentable.fromEnum(FeedType::values);
        public static final StreamCodec<RegistryFriendlyByteBuf, FeedType> STREAM_CODEC =
                NeoForgeStreamCodecs.enumCodec(FeedType.class);

        FeedType(String name) {
            this.name = name;
        }

        @Nonnull
        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
	public final FeedType type;
	public ItemGMChickenFeed(Properties properties, FeedType typeIn) {
		super(properties);
		this.type = typeIn;
	}

    public FeedType getType() {
        return type;
    }

    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull TooltipDisplay display, @Nonnull Consumer<Component> builder, @Nonnull TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("tooltip.chickenfeed_1").withStyle(ChatFormatting.YELLOW));
        builder.accept(Component.translatable("tooltip.chickenfeed_2").withStyle(ChatFormatting.YELLOW));

		if (type == FeedType.MOB)
			if (stack.has(MGUComponents.MOB_DNA))
                builder.accept(Component.translatable("tooltip.chickenfeed_3").withStyle(ChatFormatting.GREEN).append(stack.getOrDefault(MGUComponents.MOB_DNA, RL.mc("nobody")) + " 'DNA'."));

		if (type == FeedType.CURSED)
            builder.accept(Component.translatable("tooltip.chickenfeed_4").withStyle(ChatFormatting.YELLOW));

		if (type == FeedType.NUTRITIOUS)
            builder.accept(Component.translatable("tooltip.chickenfeed_5").withStyle(ChatFormatting.YELLOW));
	}

}