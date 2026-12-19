package mob_grinding_utils.inventory.server;

import net.minecraft.network.chat.Component;

import java.util.List;

public interface EmptySlotTooltip {
    abstract List<Component> getEmptySlotTooltip();
}
