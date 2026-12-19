package mob_grinding_utils.BlockEntities;

import io.netty.buffer.Unpooled;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.ModItems;
import mob_grinding_utils.blocks.BlockFan;
import mob_grinding_utils.config.ServerConfig;
import mob_grinding_utils.inventory.server.ContainerFan;
import mob_grinding_utils.items.ItemFanUpgrade;
import mob_grinding_utils.util.CapHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import javax.annotation.Nonnull;
import java.util.List;

public class BlockEntityFan extends BlockEntity implements MenuProvider, BEGuiClickable {

    private static final int[] SLOTS = new int[] {0, 1, 2};
    public ItemStacksResourceHandler upgrades = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case 0 -> resource.is(ModItems.FAN_UPGRADE_WIDTH.get());
                case 1 -> resource.is(ModItems.FAN_UPGRADE_HEIGHT.get());
                case 2 -> (resource.is(ModItems.FAN_UPGRADE_SPEED.get()) || resource.is(ModItems.FAN_DOWNGRADE_SLOW.get()));
                default -> resource.getItem() instanceof ItemFanUpgrade;
            };
        }

        @Override
        protected int getCapacity(int index, @Nonnull ItemResource resource) {
            return switch (index) {
                case 0, 1 -> 3;
                case 2 -> {
                    if (resource.is(ModItems.FAN_UPGRADE_SPEED.get()))
                        yield 10;
                    else
                        yield 4;
                }
                default -> 0;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            BlockEntityFan.this.setChanged();
        }
    };
    public boolean showRenderBox;
    float xPos, yPos, zPos;
    float xNeg, yNeg, zNeg;

    public BlockEntityFan(BlockPos pos, BlockState state) {
        super(ModBlocks.FAN.getTileEntityType(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState blockState, T t) {
        if(t instanceof BlockEntityFan fan) {
            if (level.getGameTime() % 2 == 0 && level.getBlockState(pos).getBlock() instanceof BlockFan)
                if (level.getBlockState(pos).getValue(BlockFan.POWERED)) {
                    fan.activateBlock();
                }
            if (!level.isClientSide())
                fan.setAABBWithModifiers();
        }
    }

    public int getWidthModifier() {
        return hasWidthUpgrade() ? upgrades.getAmountAsInt(0) : 0;
    }

    public int getHeightModifier() {
        return hasHeightUpgrade() ? upgrades.getAmountAsInt(1) : 0;
    }

    public int getSpeedModifier() {
        if (hasSpeedUpgrade()) {
            int count = upgrades.getAmountAsInt(2);
            if (upgrades.getResource(2).is(ModItems.FAN_UPGRADE_SPEED.get()))
                return count;
            else if (upgrades.getResource(2).is(ModItems.FAN_DOWNGRADE_SLOW.get()))
                return -count;
        }
        return 0;
    }

    public void setAABBWithModifiers() {
        BlockState state = getLevel().getBlockState(getBlockPos());
        if (!(state.getBlock() instanceof BlockFan))
            return;
        Direction facing = state.getValue(BlockFan.FACING);
        boolean strongBlades = ServerConfig.FAN_REINFORCED_BLADES.get();

        int distance;
        for (distance = 1; distance < 5 + getSpeedModifier(); distance++) {
            BlockState targetState = getLevel().getBlockState(getBlockPos().relative(facing, distance));
            if (!(targetState.getBlock() instanceof AirBlock) && (strongBlades ? targetState.canOcclude() : !(targetState.is(BlockTags.REPLACEABLE_BY_TREES) || targetState.is(BlockTags.SMALL_FLOWERS))))
                break;
        }

        if (facing == Direction.UP) {
            yPos = distance;
            yNeg = -1;
            xPos = getHeightModifier();
            xNeg = getHeightModifier();
            zPos = getWidthModifier();
            zNeg = getWidthModifier();
        }
        if (facing == Direction.DOWN) {
            yNeg = distance;
            yPos = -1;
            xPos = getHeightModifier();
            xNeg = getHeightModifier();
            zPos = getWidthModifier();
            zNeg = getWidthModifier();
        }
        if (facing == Direction.WEST) {
            xNeg = distance;
            xPos = -1;
            zPos = getWidthModifier();
            zNeg = getWidthModifier();
            yPos = getHeightModifier();
            yNeg = getHeightModifier();
        }
        if (facing == Direction.EAST) {
            xPos = distance;
            xNeg = -1;
            zPos = getWidthModifier();
            zNeg = getWidthModifier();
            yPos = getHeightModifier();
            yNeg = getHeightModifier();
        }
        if (facing == Direction.NORTH) {
            zNeg = distance;
            zPos = -1;
            xPos = getWidthModifier();
            xNeg = getWidthModifier();
            yPos = getHeightModifier();
            yNeg = getHeightModifier();
        }
        if (facing == Direction.SOUTH) {
            zPos = distance;
            zNeg = -1;
            xPos = getWidthModifier();
            xNeg = getWidthModifier();
            yPos = getHeightModifier();
            yNeg = getHeightModifier();
        }
        getLevel().sendBlockUpdated(getBlockPos(), state, state, 8);
    }

    public AABB getAABBWithModifiers() {
        return new AABB(getBlockPos().getX() - xNeg, getBlockPos().getY() - yNeg, getBlockPos().getZ() - zNeg, getBlockPos().getX() + 1D + xPos, getBlockPos().getY() + 1D + yPos, getBlockPos().getZ() + 1D + zPos);
    }

    public AABB getAABBForRender() {
        return new AABB(- xNeg, - yNeg, - zNeg, 1D + xPos, 1D + yPos, 1D + zPos);
    }

    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos().getX() - xNeg, getBlockPos().getY() - yNeg, getBlockPos().getZ() - zNeg, getBlockPos().getX() + 1D + xPos, getBlockPos().getY() + 1D + yPos, getBlockPos().getZ() + 1D + zPos);
    }
    public void toggleRenderBox() {
        showRenderBox = !showRenderBox;
        setChanged();
    }

    protected void activateBlock() {
        BlockState state = getLevel().getBlockState(getBlockPos());
        if (!(state.getBlock() instanceof BlockFan))
            return;
        Direction facing = state.getValue(BlockFan.FACING);
        List<LivingEntity> list = getLevel().getEntitiesOfClass(LivingEntity.class, getAABBWithModifiers());
        for (Entity entity : list) {
            if (entity != null) {
                if (entity instanceof LivingEntity) {
                    if (facing != Direction.UP && facing != Direction.DOWN) {
                        entity.push(Mth.sin(facing.getOpposite().toYRot() * 3.141593F / 180.0F) * 0.5D, 0D, -Mth.cos(facing.getOpposite().toYRot() * 3.141593F / 180.0F) * 0.5D);
                    } else if (facing == Direction.UP) {
                        //entity.motionY += 0.125D;
                        float f = 0.125F;
                        Vec3 vec3d = entity.getDeltaMovement();
                        entity.setDeltaMovement(vec3d.x, (double) f, vec3d.z);
                        entity.push(0D, 0.25D, 0D);
                        entity.fallDistance = 0;
                    } else entity.push(0D, -0.2D, 0D);
                }
            }
        }
        return;
    }

    private boolean hasWidthUpgrade() {
        return !upgrades.getResource(0).isEmpty() && upgrades.getResource(0).is(ModItems.FAN_UPGRADE_WIDTH.get());
    }

    private boolean hasHeightUpgrade() {
        return !upgrades.getResource(1).isEmpty() && upgrades.getResource(1).is(ModItems.FAN_UPGRADE_HEIGHT.get());
    }

    private boolean hasSpeedUpgrade() {
        return !upgrades.getResource(2).isEmpty() && (upgrades.getResource(2).is(ModItems.FAN_UPGRADE_SPEED.get()) || upgrades.getResource(2).is(ModItems.FAN_DOWNGRADE_SLOW.get()));
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("showRenderBox", showRenderBox);
        output.putFloat("xPos", xPos);
        output.putFloat("yPos", yPos);
        output.putFloat("zPos", zPos);
        output.putFloat("xNeg", xNeg);
        output.putFloat("yNeg", yNeg);
        output.putFloat("zNeg", zNeg);

        upgrades.serialize(output.child("upgrades"));
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        showRenderBox = input.getBooleanOr("showRenderBox", false);
        xPos = input.getFloatOr("xPos", 0F);
        yPos = input.getFloatOr("yPos", 0F);
        zPos = input.getFloatOr("zPos", 0F);
        xNeg = input.getFloatOr("xNeg", 0F);
        yNeg = input.getFloatOr("yNeg", 0F);
        zNeg = input.getFloatOr("zNeg", 0F);

        input.child("upgrades").ifPresent(upgrades::deserialize);
    }

    @Nonnull
    @Override
    public CompoundTag getUpdateTag(@Nonnull HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(@Nonnull Connection net, @Nonnull ValueInput packet) {
        loadAdditional(packet);
        onContentsChanged();
    }

    public void onContentsChanged() {
        if (!getLevel().isClientSide()) {
            final BlockState state = getLevel().getBlockState(getBlockPos());
            setAABBWithModifiers();
            getLevel().sendBlockUpdated(getBlockPos(), state, state, 8);
            setChanged();
        }
    }

    @Override
    public AbstractContainerMenu createMenu(int windowID, @Nonnull Inventory playerInventory, @Nonnull Player player) {
        return new ContainerFan(windowID, playerInventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(worldPosition));
    }

    @Nonnull
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.mob_grinding_utils.fan");
    }

    @Override
    public void buttonClicked(int buttonID) {
        if (buttonID == 0) {
            toggleRenderBox();
            getLevel().sendBlockUpdated(worldPosition, getLevel().getBlockState(worldPosition), getLevel().getBlockState(worldPosition), 3);
        }
    }

    @Override
    public void preRemoveSideEffects(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        CapHelper.dropContents(this.level, pos, upgrades);
    }
}
