package mob_grinding_utils.inventory.server;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class RestrictedHandlerSlot extends ResourceHandlerSlot implements EmptySlotTooltip {
    Predicate<ItemStack> item;
    Function<ItemStack, Integer> maxItemsFunction;

    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, Predicate<ItemStack> itemStackPredicate, Function<ItemStack, Integer> maxItemsFunction) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        item = itemStackPredicate;
        this.maxItemsFunction = maxItemsFunction;
    }

    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, Predicate<ItemStack> itemStackPredicate, int maxItems) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        item = itemStackPredicate;
        this.maxItemsFunction = $ -> maxItems;
    }


    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, Function<ItemStack, Integer> maxItemsFunction) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        this.maxItemsFunction = maxItemsFunction;
        item = $ -> true;
    }

    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, int maxItems) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        this.maxItemsFunction = $ -> maxItems;
        item = $ -> true;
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
        return List.of();
    }
}
