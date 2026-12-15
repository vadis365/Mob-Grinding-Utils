package mob_grinding_utils.components;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

public class FluidContents implements TooltipProvider {
    private final FluidStack inner;
    public static final Codec<FluidContents> CODEC = FluidStack.OPTIONAL_CODEC.xmap(FluidContents::of, FluidContents::inner);
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidContents> STREAM_CODEC = FluidStack.OPTIONAL_STREAM_CODEC.map(FluidContents::of, FluidContents::inner);

    public static final FluidContents EMPTY = FluidContents.of(FluidStack.EMPTY);

    public static FluidContents of(FluidStack stack) {
        return new FluidContents(stack);
    }

    private	FluidStack inner() {
        return inner;
    }

    private FluidContents(FluidStack inner) {
        this.inner = inner;
    }

    public FluidStack get() {
        return inner.copy();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FluidContents other) {
            return FluidStack.matches(inner, other.inner);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return FluidStack.hashFluidAndComponents(inner);
    }

    @Override
    public void addToTooltip(@Nonnull Item.TooltipContext context, @Nonnull Consumer<Component> consumer, @Nonnull TooltipFlag flag, @Nonnull DataComponentGetter components) {
        if (!inner.isEmpty()) {
            int capacity = components.getOrDefault(MGUComponents.FLUID_CAPACITY, 0);
            consumer.accept(Component.literal("Contains: " + inner.getHoverName()).withStyle(ChatFormatting.GREEN));
            if(capacity > 0)
                consumer.accept(Component.literal(String.format("%dMb / %dMb", inner.getAmount(), capacity)).withStyle(ChatFormatting.BLUE));
            else
                consumer.accept(Component.literal(String.format("%dMb", inner.getAmount())).withStyle(ChatFormatting.BLUE));
        }
    }
}
