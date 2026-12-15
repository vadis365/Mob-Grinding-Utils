package mob_grinding_utils.components;

import com.mojang.serialization.Codec;
import mob_grinding_utils.MobGrindingUtils;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.function.Consumer;

public record MGUStaticTooltip(List<Component> lines) implements TooltipProvider {
    public static final Codec<MGUStaticTooltip> CODEC = ComponentSerialization.CODEC.listOf().xmap(MGUStaticTooltip::new, MGUStaticTooltip::lines);
    public static final StreamCodec<RegistryFriendlyByteBuf, MGUStaticTooltip> STREAM_CODEC = ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()).map(MGUStaticTooltip::new, MGUStaticTooltip::lines);
    public static MGUStaticTooltip of(Component line) {
        return new MGUStaticTooltip(List.of(line));
    }
    public static MGUStaticTooltip of(List<Component> lines) {
        return new MGUStaticTooltip(lines);
    }
    public static MGUStaticTooltip of(Component... lines) {
        return new MGUStaticTooltip(List.of(lines));
    }
    public static MGUStaticTooltip of(String line) {
        return new MGUStaticTooltip(List.of(Component.translatable(line)));
    }
    public static MGUStaticTooltip literal(String line) {
        return new MGUStaticTooltip(List.of(Component.literal(line)));
    }

    public MGUStaticTooltip {
        lines = List.copyOf(lines);
    }

    @Override
    public void addToTooltip(@Nonnull Item.TooltipContext context, @Nonnull Consumer<Component> consumer, @Nonnull TooltipFlag flag, @Nonnull DataComponentGetter components) {
        lines.forEach(consumer);
        MobGrindingUtils.LOGGER.info("Adding tooltip lines: " + lines);
    }
}
