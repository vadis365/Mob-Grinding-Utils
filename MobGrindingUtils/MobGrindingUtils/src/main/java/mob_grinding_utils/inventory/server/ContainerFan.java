package mob_grinding_utils.inventory.server;

import mob_grinding_utils.BlockEntities.BlockEntityFan;
import mob_grinding_utils.ModContainers;
import mob_grinding_utils.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nonnull;

public class ContainerFan extends AbstractContainerMenu {
	private final int numRows = 2;
	public BlockEntityFan fan;

	public ContainerFan(final int windowId, final Inventory playerInventory, FriendlyByteBuf extra) {
		super(ModContainers.FAN.get(), windowId);
		BlockPos tilePos = extra.readBlockPos();
		BlockEntity tile = playerInventory.player.level().getBlockEntity(tilePos);
		if (!(tile instanceof BlockEntityFan))
			return;
		fan = (BlockEntityFan) tile;

		int i = (numRows - 4) * 18;
		addSlot(RestrictedHandlerSlot
                .builder(fan.upgrades, 0, 44, 18)
                .itemFilter($ -> $.is(ModItems.FAN_UPGRADE_WIDTH))
                .emptySlotTooltip(Component.translatable("item.mob_grinding_utils.fan_upgrade_width").withStyle(ChatFormatting.GRAY))
                .maxItems(3).build());
		addSlot(RestrictedHandlerSlot
                .builder(fan.upgrades, 1, 80, 18)
                .itemFilter($ -> $.is(ModItems.FAN_UPGRADE_HEIGHT))
                .emptySlotTooltip(Component.translatable("item.mob_grinding_utils.fan_upgrade_height").withStyle(ChatFormatting.GRAY))
                .maxItems(3).build());
		addSlot(RestrictedHandlerSlot.builder(fan.upgrades, 2, 116, 18)
                .itemFilter($ -> ($.is(ModItems.FAN_UPGRADE_SPEED) || $.is(ModItems.FAN_DOWNGRADE_SLOW)))
                .emptySlotTooltip(Component.translatable("item.mob_grinding_utils.fan_upgrade_speed").withStyle(ChatFormatting.GRAY),
                        Component.translatable("item.mob_grinding_utils.fan_downgrade_speed").withStyle(ChatFormatting.GRAY))
                .maxItems($ -> $.is(ModItems.FAN_UPGRADE_SPEED) ? 10 : 4)
                .build());

		for (int j = 0; j < 3; j++)
			for (int k = 0; k < 9; k++)
				addSlot(new Slot(playerInventory, k + j * 9 + 9, 8 + k * 18, 104 + j * 18 + i));
		for (int j = 0; j < 9; j++)
			addSlot(new Slot(playerInventory, j, 8 + j * 18, 162 + i));
	}
	
	@Override
	public boolean stillValid(@Nonnull Player player) {
		return true;
	}

	@Nonnull
	@Override
	public ItemStack quickMoveStack(@Nonnull Player player, int slotIndex) {
		ItemStack stack = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			ItemStack stack1 = slot.getItem();
			stack = stack1.copy();
			if (slotIndex > 2) {
				if (stack1.getItem() == ModItems.FAN_UPGRADE_WIDTH.get())
					if (!moveItemStackTo(stack1, 0, 1, false))
						return ItemStack.EMPTY;
				if (stack1.getItem() == ModItems.FAN_UPGRADE_HEIGHT.get())
					if (!moveItemStackTo(stack1, 1, 2, false))
						return ItemStack.EMPTY;
				if (stack1.is(ModItems.FAN_UPGRADE_SPEED.get()) || stack1.is(ModItems.FAN_DOWNGRADE_SLOW.get()))
					if (!moveItemStackTo(stack1, 2, 3, false))
						return ItemStack.EMPTY;
			} else if (!moveItemStackTo(stack1, 3, slots.size(), false))
				return ItemStack.EMPTY;
			if (stack1.isEmpty())
				slot.set(ItemStack.EMPTY);
			else
				slot.setChanged();
			if (stack1.getCount() != stack.getCount())
				slot.onTake(player, stack1);
			else
				return ItemStack.EMPTY;
		}
		return stack;
	}

	@Override
	protected boolean moveItemStackTo(@Nonnull ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {
		boolean merged = false;
		int slotIndex = startIndex;

		if (reverseDirection)
			slotIndex = endIndex - 1;

		Slot slot;
		ItemStack slotstack;

		if (stack.isStackable()) {
			while (stack.getCount() > 0 && (!reverseDirection && slotIndex < endIndex || reverseDirection && slotIndex >= startIndex)) {
				slot = this.slots.get(slotIndex);
				slotstack = slot.getItem();

				if (!slotstack.isEmpty() && slotstack.getItem() == stack.getItem() && stack.getDamageValue() == slotstack.getDamageValue() && ItemStack.isSameItemSameComponents(stack, slotstack) && slotstack.getCount() < slot.getMaxStackSize(stack)) {
					int mergedStackSize = stack.getCount() + Math.min(slotstack.getCount(), slot.getMaxStackSize(stack));

					if (mergedStackSize <= stack.getMaxStackSize() && mergedStackSize <= slot.getMaxStackSize(stack)) {
						stack.setCount(0);
						slotstack.setCount(mergedStackSize);
						slot.setChanged();
						merged = true;
					} else if (slotstack.getCount() < stack.getMaxStackSize() && slotstack.getCount() < slot.getMaxStackSize(stack)) {
						if (slot.getMaxStackSize(stack) >= stack.getMaxStackSize()) {
							stack.shrink(stack.getMaxStackSize() - slotstack.getCount());
							slotstack.setCount(stack.getMaxStackSize());
							slot.setChanged();
							merged = true;
						}
						else if (slot.getMaxStackSize(stack) < stack.getMaxStackSize()) {
							stack.shrink(slot.getMaxStackSize(stack) - slotstack.getCount());
							slotstack.setCount(slot.getMaxStackSize(stack));
							slot.setChanged();
							merged = true;
						}
					}
				}

				if (reverseDirection)
					--slotIndex;
				else
					++slotIndex;
			}
		}

		if (stack.getCount() > 0) {
			if (reverseDirection)
				slotIndex = endIndex - 1;
			else
				slotIndex = startIndex;

			while (!reverseDirection && slotIndex < endIndex || reverseDirection && slotIndex >= startIndex) {
				slot = this.slots.get(slotIndex);
				slotstack = slot.getItem();
				if (slotstack.isEmpty() && slot.mayPlace(stack) && slot.getMaxStackSize(stack) < stack.getCount()) {
					ItemStack copy = stack.copy();
					copy.setCount(slot.getMaxStackSize(stack));
					stack.shrink(slot.getMaxStackSize(stack));
					slot.set(copy);
					slot.setChanged();
					merged = true;
					break;
				} else if (slotstack.isEmpty() && slot.mayPlace(stack)) {
					slot.set(stack.copy());
					slot.setChanged();
					stack.setCount(0);
					merged = true;
					break;
				}

				if (reverseDirection)
					--slotIndex;
				else
					++slotIndex;
			}
		}

		return merged;
	}
}