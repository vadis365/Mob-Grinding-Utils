package mob_grinding_utils.BlockEntities;

import io.netty.buffer.Unpooled;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.inventory.server.ContainerAbsorptionHopper;
import mob_grinding_utils.items.ItemAbsorptionUpgrade;
import mob_grinding_utils.util.CapHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;


public class BlockEntityAbsorptionHopper extends BlockEntity implements MenuProvider, BEGuiClickable {
    public FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, 1000 *  16){
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            BlockEntityAbsorptionHopper.this.setChanged();
        }
    };
    public ItemStacksResourceHandler upgradeHandler = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.getItem() instanceof ItemAbsorptionUpgrade;
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            BlockEntityAbsorptionHopper.this.setChanged();
        }
    };
    public ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(16) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            BlockEntityAbsorptionHopper.this.setChanged();
        }
    };
    public int prevTankAmount;
    public BlockEntityAbsorptionHopper(BlockPos pos, BlockState state) {
        super(ModBlocks.ABSORPTION_HOPPER.getTileEntityType(), pos, state);
    }

    @Override
    public void buttonClicked(int buttonID) {
        switch (buttonID) {
            case 0,1,2,3,4,5 -> toggleMode(Direction.values()[buttonID]);
            case 6 -> toggleRenderBox();
            case 7,8,9,10,11,12 -> toggleOffset(buttonID);
            case 13 -> IncRedstoneMode();
        };
        setChanged();
        updateBlock();
    }

    public ItemStacksResourceHandler getItemHandler(@Nullable Direction side) {
        return itemHandler;
    }
    public FluidStacksResourceHandler getTank(final Direction side) {
        return tank;
    }

    public enum EnumStatus implements StringRepresentable {
        STATUS_NONE("none"),
        STATUS_OUTPUT_ITEM("item"),
        STATUS_OUTPUT_FLUID("fluid");

        private final String name;

        EnumStatus(String name) {
            this.name = name;
        }

        @Nonnull
        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public EnumStatus[] status = new EnumStatus[] { EnumStatus.STATUS_NONE, EnumStatus.STATUS_NONE, EnumStatus.STATUS_NONE, EnumStatus.STATUS_NONE, EnumStatus.STATUS_NONE, EnumStatus.STATUS_NONE };
    public boolean showRenderBox;
    public int offsetX, offsetY, offsetZ;
    private RedstoneMode redstoneMode = RedstoneMode.ACTIVE_LOW;

    public RedstoneMode getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode redstoneMode) {
        this.redstoneMode = redstoneMode;
    }

    public RedstoneMode IncRedstoneMode() {
        switch (redstoneMode) {
            case IGNORED -> redstoneMode = RedstoneMode.ACTIVE_LOW;
            case ACTIVE_HIGH -> redstoneMode = RedstoneMode.IGNORED;
            case ACTIVE_LOW -> redstoneMode = RedstoneMode.ACTIVE_HIGH;
        }
        return redstoneMode;
    }

    @Override
    public void onDataPacket(@Nonnull Connection net, @Nonnull ValueInput packet) {
        super.onDataPacket(net, packet);
        EnumStatus[] old = new EnumStatus[] { status[0], status[1], status[2], status[3], status[4], status[5] };
        loadAdditional(packet);
        for (Direction facing : Direction.values()) {
            if (old[facing.ordinal()] != status[facing.ordinal()]) {
                getLevel().setBlocksDirty(getBlockPos(), getLevel().getBlockState(getBlockPos()), getLevel().getBlockState(getBlockPos()));
                return;
            }
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Nonnull
    @Override
    public CompoundTag getUpdateTag(@Nonnull HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void loadAdditional(@Nonnull ValueInput input) {
        super.loadAdditional(input);
        status[0] = EnumStatus.values()[input.getByteOr("down", (byte) 0)];
        status[1] = EnumStatus.values()[input.getByteOr("up", (byte) 0)];
        status[2] = EnumStatus.values()[input.getByteOr("north", (byte) 0)];
        status[3] = EnumStatus.values()[input.getByteOr("south", (byte) 0)];
        status[4] = EnumStatus.values()[input.getByteOr("west", (byte) 0)];
        status[5] = EnumStatus.values()[input.getByteOr("east", (byte) 0)];
        showRenderBox = input.getBooleanOr("showRenderBox", false);
        redstoneMode = input.read("redstoneMode", RedstoneMode.CODEC).orElse(RedstoneMode.ACTIVE_LOW);
        offsetX = input.getIntOr("offsetX", 0);
        offsetY = input.getIntOr("offsetY", 0);
        offsetZ = input.getIntOr("offsetZ", 0);

        input.child("tank").ifPresent(tank::deserialize);
        input.child("upgrade").ifPresent(upgradeHandler::deserialize);
        input.child("contents").ifPresent(itemHandler::deserialize);
    }

    @Override
    public void saveAdditional(@Nonnull ValueOutput output) {
        super.saveAdditional(output);
        output.putByte("down", (byte) status[0].ordinal());
        output.putByte("up", (byte) status[1].ordinal());
        output.putByte("north", (byte) status[2].ordinal());
        output.putByte("south", (byte) status[3].ordinal());
        output.putByte("west", (byte) status[4].ordinal());
        output.putByte("east", (byte) status[5].ordinal());
        output.putBoolean("showRenderBox", showRenderBox);
        output.store("redstoneMode", RedstoneMode.CODEC, redstoneMode);
        output.putInt("offsetX", offsetX);
        output.putInt("offsetY", offsetY);
        output.putInt("offsetZ", offsetZ);

        tank.serialize(output.child("tank"));
        upgradeHandler.serialize(output.child("upgrade"));
        itemHandler.serialize(output.child("contents"));
    }

    @Override
    public void preRemoveSideEffects(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        CapHelper.dropContents(this.level, pos, itemHandler);
        CapHelper.dropContents(this.level, pos, upgradeHandler);
    }

    public EnumStatus getSideStatus(Direction side) {
        return status[side.ordinal()];
    }

    public void toggleMode(Direction side) {
        switch (status[side.ordinal()]) {
            case STATUS_NONE:
                status[side.ordinal()] = EnumStatus.STATUS_OUTPUT_ITEM;
                break;
            case STATUS_OUTPUT_ITEM:
                status[side.ordinal()] = EnumStatus.STATUS_OUTPUT_FLUID;
                break;
            case STATUS_OUTPUT_FLUID:
                status[side.ordinal()] = EnumStatus.STATUS_NONE;
                break;
        }
        setChanged();
    }

    public void toggleRenderBox() {
        showRenderBox = !showRenderBox;
        setChanged();
    }

    public void toggleOffset(int direction) {
        int modifierAmount = Math.abs(getModifierAmount());
        switch (direction) {
            case 7:
                if (getOffsetY() >= -3 - modifierAmount)
                    offsetY = getOffsetY() - 1;
                break;
            case 8:
                if (getOffsetY() <= 3 + modifierAmount)
                    offsetY = getOffsetY() + 1;
                break;
            case 9:
                if (getOffsetZ() >= - 3 - modifierAmount)
                    offsetZ = getOffsetZ() - 1;
                break;
            case 10:
                if (getOffsetZ() <= 3 + modifierAmount)
                    offsetZ = getOffsetZ() + 1;
                break;
            case 11:
                if (getOffsetX() >= -3 - modifierAmount)
                    offsetX = getOffsetX() - 1;
                break;
            case 12:
                if (getOffsetX() <= 3 + modifierAmount)
                    offsetX = getOffsetX() + 1;
                break;
        }
        setChanged();
    }

    public void updateBlock() {
        getLevel().sendBlockUpdated(worldPosition, getLevel().getBlockState(worldPosition), getLevel().getBlockState(worldPosition), 3);
    }

    public static <T extends BlockEntity> void serverTick(Level level, BlockPos worldPosition, BlockState blockState, T t) {
        if (t instanceof BlockEntityAbsorptionHopper tile) {
            tile.prevTankAmount = tile.tank.getAmountAsInt(0);
            for (Direction facing : Direction.values()) {
                if (tile.status[facing.ordinal()] == EnumStatus.STATUS_OUTPUT_ITEM) {
                    BlockEntity otherTile = level.getBlockEntity(worldPosition.relative(facing));
                    Optional<ResourceHandler<ItemResource>> handlerOptional = CapHelper.getItemHandler(level, worldPosition.relative(facing), facing.getOpposite());
                    if (otherTile != null && handlerOptional.isPresent()) {
                        handlerOptional.ifPresent((handler) -> {
                            if (level.getGameTime() % 8 == 0) {
                                for (int i = 0; i < tile.itemHandler.size(); ++i) {
                                    if (!tile.itemHandler.getResource(i).isEmpty()) {
                                        ItemResource stack = tile.itemHandler.getResource(i);
                                        try(Transaction transaction = Transaction.openRoot()) {
                                            if (handler.insert(stack, 1, transaction) == 1 && tile.itemHandler.extract(i, stack, 1, transaction) == 1) {
                                                transaction.commit();
                                                tile.setChanged();
                                                otherTile.setChanged();
                                            } else
                                                transaction.close();
                                            }
                                        }
                                    }
                                }
                        });
                    } else if (otherTile instanceof Container iInventory) {
                        if (tile.isInventoryFull(iInventory, facing))
                            break; //TODO hmm
                        else if (level.getGameTime() % 8 == 0) {
                            for (int i = 0; i < tile.itemHandler.size(); ++i) {
                                if (!tile.itemHandler.getResource(i).isEmpty()) {
                                    try(Transaction transaction = Transaction.openRoot()) {
                                    ItemResource stack = tile.itemHandler.getResource(i);
                                    if (tile.itemHandler.extract(i, stack, 1, transaction) == 1) {
                                        ItemStack result = putStackInInventoryAllSlots(iInventory, stack.toStack(), facing.getOpposite());
                                        if (result.isEmpty() || result.getCount() == 0) {
                                            iInventory.setChanged();
                                            tile.setChanged();
                                            transaction.commit();
                                        } else
                                            transaction.close();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (tile.status[facing.ordinal()] == EnumStatus.STATUS_OUTPUT_FLUID) {
                    Optional<ResourceHandler<FluidResource>> handlerOptional = CapHelper.getFluidHandler(level, worldPosition.relative(facing), facing.getOpposite());
                    handlerOptional.ifPresent((receptacle) -> {
                        int tanks = receptacle.size();
                        for (int x = 0; x < tanks; x++) {
                            if (receptacle.getCapacityAsInt(x, FluidResource.EMPTY) > 0) {
                                FluidResource contents = receptacle.getResource(x);
                                if (!tile.tank.getResource(0).isEmpty()) {
                                    if (contents.isEmpty() || receptacle.getAmountAsInt(x) <= receptacle.getCapacityAsInt(x, tile.tank.getResource(0)) - 100 && contents.getFluid().isSame(tile.tank.getResource(0).getFluid())) {
                                        try(Transaction transaction = Transaction.openRoot()) {
                                            if (tile.tank.extract(0, tile.tank.getResource(0), 100, transaction) == 100 && receptacle.insert(x, tile.tank.getResource(0), 100, transaction) == 100) {
                                                transaction.commit();
                                                tile.setChanged();
                                            } else
                                                transaction.close();
                                        }
                                    }
                                }
                            }
                        }
                    });
                }
            }


            if (level.getGameTime() % 3 == 0 && tile.shouldRun(level.hasNeighborSignal(worldPosition))) {
                if (!tile.isInventoryFull(tile))
                    tile.captureDroppedItems();
                if (tile.tank.getResource(0).isEmpty() || tile.tank.getResource(0).getFluid().isSame(ModBlocks.FLUID_XP.get()))
                    tile.captureDroppedXP();
            }

            if (tile.prevTankAmount != tile.tank.getAmountAsInt(0))
                tile.updateBlock();
        }
    }

    public boolean shouldRun(boolean isPowered) {
        return switch (redstoneMode) {
            case IGNORED -> true;
            case ACTIVE_HIGH -> isPowered;
            case ACTIVE_LOW -> !isPowered;
        };
    }

    public boolean captureDroppedItems() {
        for (ItemEntity entityitem : getCaptureItems())
            if (putDropInInventoryAllSlots(this.itemHandler, entityitem))
                return true;
        return false;
    }

    public List<ItemEntity> getCaptureItems() {
        return getLevel().<ItemEntity>getEntitiesOfClass(ItemEntity.class, getAABBWithModifiers(), EntitySelector.ENTITY_STILL_ALIVE);
    }

    public boolean captureDroppedXP() {
        for (ExperienceOrb entity : getCaptureXP()) {
            int xpAmount = entity.getValue();
            if (tank.getAmountAsInt(0) < tank.getCapacityAsInt(0, FluidResource.EMPTY) - xpAmount * 20) {
                try(Transaction transaction = Transaction.openRoot()) {
                    int transferred = tank.insert(0, FluidResource.of(ModBlocks.FLUID_XP), xpAmount * 20, transaction);
                    if (transferred == xpAmount * 20) {
                        transaction.commit();
                        entity.setValue(0);
                        entity.remove(Entity.RemovalReason.DISCARDED);
                    } else if (transferred != xpAmount * 20 && transferred > 0) {
                        entity.setValue(xpAmount - (transferred / 20));
                        transaction.commit();
                    } else
                        transaction.close();
                }
            }
            return true;
        }
        return false;
    }

    public List<ExperienceOrb> getCaptureXP() {
        return getLevel().<ExperienceOrb>getEntitiesOfClass(ExperienceOrb.class, getAABBWithModifiers(), EntitySelector.ENTITY_STILL_ALIVE);
    }

    public AABB getAABBWithModifiers() {
        double x = getBlockPos().getX() + 0.5D;
        double y = getBlockPos().getY() + 0.5D;
        double z = getBlockPos().getZ() + 0.5D;
        int radiusModifier = getModifierAmount();
        return new AABB(x - 3.5D - radiusModifier, y - 3.5D - radiusModifier, z - 3.5D - radiusModifier, x + 3.5D + radiusModifier, y + 3.5D + radiusModifier, z + 3.5D + radiusModifier).move(getOffsetX(), getOffsetY(), getOffsetZ());
    }

    public AABB getAABBForRender() {
        return new AABB(- 3D - getModifierAmount(), - 3D - getModifierAmount(), - 3D - getModifierAmount(), 4D + getModifierAmount(), 4D + getModifierAmount(), 4D + getModifierAmount()).move(getOffsetX(), getOffsetY(), getOffsetZ());
    }

    public int getOffsetX() {
        int modifierAmount = Math.abs(getModifierAmount());
        return Math.max(- 4 - modifierAmount, Math.min(offsetX, 4 + modifierAmount));
    }

    public int getOffsetY() {
        int modifierAmount = Math.abs(getModifierAmount());
        return Math.max(- 4 - modifierAmount, Math.min(offsetY, 4 + modifierAmount));
    }

    public int getOffsetZ() {
        int modifierAmount = Math.abs(getModifierAmount());
        return Math.max(- 4 - modifierAmount, Math.min(offsetZ, 4 + modifierAmount));
    }

    private boolean hasUpgrade() {
        return !upgradeHandler.getResource(0).isEmpty() && upgradeHandler.getResource(0).getItem() instanceof ItemAbsorptionUpgrade;
    }

    public int getModifierAmount() {
        if (hasUpgrade()) {
            int count = upgradeHandler.getAmountAsInt(0);
            if (upgradeHandler.getResource(0).getItem() instanceof ItemAbsorptionUpgrade upgrade)
                return upgrade.isUpgrade() ? count : -count;
        }
        return 0;
    }

    private boolean isInventoryFull(Container inventoryIn, Direction side) {
        if (inventoryIn instanceof WorldlyContainer) {
            WorldlyContainer isidedinventory = (WorldlyContainer) inventoryIn;
            int[] aint = isidedinventory.getSlotsForFace(side);

            for (int k : aint) {
                ItemStack itemstack1 = isidedinventory.getItem(k);

                if (itemstack1.isEmpty() || itemstack1.getCount() != itemstack1.getMaxStackSize())
                    return false;
            }
        } else {
            int i = inventoryIn.getContainerSize();

            for (int j = 0; j < i; ++j) {
                ItemStack itemstack = inventoryIn.getItem(j);

                if (itemstack.isEmpty() || itemstack.getCount() != itemstack.getMaxStackSize())
                    return false;
            }
        }

        return true;
    }
    private boolean isInventoryFull(BlockEntityAbsorptionHopper entity) {
        ItemStacksResourceHandler handler = entity.itemHandler;
        for (int i = 0; i < handler.size(); ++i) {
            if (handler.getResource(i).isEmpty() || handler.getAmountAsInt(i) != handler.getResource(i).getMaxStackSize())
                return false;
        }
        return true;
    }

    public static ItemStack putStackInInventoryAllSlots(Container inventory, ItemStack stack, @Nullable Direction facing) {
        if (inventory instanceof WorldlyContainer && facing != null && !(inventory instanceof BlockEntityAbsorptionHopper) && inventory.canPlaceItem(0, stack.copy())) {
            WorldlyContainer isidedinventory = (WorldlyContainer)inventory;
            int[] aint = isidedinventory.getSlotsForFace(facing);
            for (int k = 0; k < aint.length && !stack.isEmpty(); ++k)
                stack = insertStack(inventory, stack, aint[k], facing);
        } else {
            int i = inventory.getContainerSize();
            for (int j = 0; j < i && !stack.isEmpty(); ++j)
                stack = insertStack(inventory, stack, j, facing);
        }
        return stack;
    }

    public static boolean putDropInInventoryAllSlots(ItemStacksResourceHandler inventoryIn, ItemEntity itemIn) {
        boolean flag = false;

        if (itemIn == null || itemIn.isRemoved()){
            return false;
        } else {
            ItemStack itemstack = itemIn.getItem().copy();
            try(Transaction transaction = Transaction.openRoot()) {
                int transferred = inventoryIn.insert(ItemResource.of(itemstack.getItem()), itemstack.getCount(), transaction);
                if (transferred < itemstack.getCount()) {
                    ItemStack itemstack1 = itemstack.copyWithCount(itemstack.getCount() - transferred);
                    itemIn.setItem(itemstack1);
                } else {
                    flag = true;
                    itemIn.remove(Entity.RemovalReason.DISCARDED);
                }
                if (transferred > 0)
                    transaction.commit();
                else
                    transaction.close();
            }
            return flag;
        }
    }

    private static boolean canInsertItemInSlot(Container inventoryIn, ItemStack stack, int index, Direction side) {
        return inventoryIn.canPlaceItem(index, stack) && (!(inventoryIn instanceof WorldlyContainer) || ((WorldlyContainer) inventoryIn).canPlaceItemThroughFace(index, stack, side));
    }

    private static ItemStack insertStack( Container inventory, ItemStack stack, int index, Direction side) {
        ItemStack itemstack = inventory.getItem(index);
        if (canInsertItemInSlot(inventory, stack, index, side)) {
            if (itemstack.isEmpty()) {
                inventory.setItem(index, stack);
                stack = ItemStack.EMPTY;
            }
            else if (canCombine(itemstack, stack)) {
                int i = stack.getMaxStackSize() - itemstack.getCount();
                int j = Math.min(stack.getCount(), i);
                stack.shrink(j);
                itemstack.grow(j);
            }
        }
        return stack;
    }

    private static boolean canCombine(ItemStack stack1, ItemStack stack2) {
        return stack1.getItem() != stack2.getItem() ? false : (stack1.getDamageValue() != stack2.getDamageValue() ? false : (stack1.getCount() > stack1.getMaxStackSize() ? false : ItemStack.isSameItemSameComponents(stack1, stack2)));
    }

// FLUID & INVENTORY CAPABILITIES STUFF

    public int getScaledFluid(int scale) {
        return !tank.getResource(0).isEmpty() ? (int) ((float) tank.getAmountAsInt(0) / (float) tank.getCapacityAsInt(0, FluidResource.EMPTY) * scale) : 0;
    }

    @Override
    public AbstractContainerMenu createMenu(int windowID, Inventory playerInventory, Player player) {
        return new ContainerAbsorptionHopper(windowID, playerInventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(worldPosition));
    }

    @Nonnull
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.mob_grinding_utils.absorption_hopper");
    }

}

