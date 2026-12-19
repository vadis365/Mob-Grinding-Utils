package mob_grinding_utils.inventory.server;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class RestrictedHandlerSlot extends ResourceHandlerSlot implements EmptySlotTooltip {
    private final Predicate<ItemStack> item;
    private final Function<ItemStack, Integer> maxItemsFunction;
    private final List<Component > emptySlotTooltip;

    public static RestrictedHandlerSlot.Builder builder(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition) {
        return new RestrictedHandlerSlot.Builder(itemHandler, index, xPosition, yPosition);
    }

    public RestrictedHandlerSlot(Builder builder) {
        super(builder.itemHandler, builder.indexModifier, builder.index, builder.xPosition, builder.yPosition);
        this.item = builder.item;
        this.maxItemsFunction = builder.maxItemsFunction;
        this.emptySlotTooltip = builder.emptySlotTooltip;
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return item.test(stack);
    }

    @Override
    public int getMaxStackSize(@Nonnull ItemStack stack) {
        return maxItemsFunction.apply(stack);
    }

    @Override
    public int getMaxStackSize() {
        return maxItemsFunction.apply(ItemStack.EMPTY);
    }

    @Override
    public List<Component> getEmptySlotTooltip() {
        return emptySlotTooltip;
    }

    public static final class Builder {
        private final ItemStacksResourceHandler itemHandler;
        private IndexModifier<ItemResource> indexModifier;
        private final int index;
        private final int xPosition;
        private final int yPosition;

        private Predicate<ItemStack> item = $ -> true;
        private Function<ItemStack, Integer> maxItemsFunction = $ -> 64;
        private List<Component> emptySlotTooltip = List.of();

        public Builder(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition) {
            this.itemHandler = itemHandler;
            this.index = index;
            this.xPosition = xPosition;
            this.yPosition = yPosition;
            this.indexModifier = itemHandler::set;
        }

        public Builder itemFilter(Predicate<ItemStack> item) {
            this.item = item;
            return this;
        }

        public Builder maxItems(Function<ItemStack, Integer> maxItemsFunction) {
            this.maxItemsFunction = maxItemsFunction;
            return this;
        }

        public Builder maxItems(int maxItems) {
            this.maxItemsFunction = $ -> maxItems;
            return this;
        }

        public Builder emptySlotTooltip(List<Component> emptySlotTooltip) {
            this.emptySlotTooltip = emptySlotTooltip;
            return this;
        }

        public Builder emptySlotTooltip(Component... emptySlotTooltip) {
            this.emptySlotTooltip = List.of(emptySlotTooltip);
            return this;
        }

        public Builder emptySlotTooltip(Component emptySlotTooltip) {
            this.emptySlotTooltip = List.of(emptySlotTooltip);
            return this;
        }

        public Builder IndexModifier(IndexModifier<ItemResource> indexModifier) {
            this.indexModifier = indexModifier;
            return this;
        }

        public RestrictedHandlerSlot build() {
            return new RestrictedHandlerSlot(this);
        }
    }
}
