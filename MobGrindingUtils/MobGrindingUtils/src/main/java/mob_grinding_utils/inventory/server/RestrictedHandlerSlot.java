package mob_grinding_utils.inventory.server;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import javax.annotation.Nonnull;
import java.util.function.Predicate;

public class RestrictedHandlerSlot extends ResourceHandlerSlot {
    Predicate<ItemStack> item;
    int maxItems;

    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, Predicate<ItemStack> itemStackPredicate, int max) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        item = itemStackPredicate;
        maxItems = max;
    }
    public RestrictedHandlerSlot(ItemStacksResourceHandler itemHandler, int index, int xPosition, int yPosition, int maxItems) {
        super(itemHandler, itemHandler::set, index, xPosition, yPosition);
        this.maxItems = maxItems;
        item = $ -> true;
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return item.test(stack);
    }

    @Override
    public int getMaxStackSize(@Nonnull ItemStack stack) {
        return maxItems;
    }

    @Override
    public int getMaxStackSize() {
        return maxItems;
    }


}
