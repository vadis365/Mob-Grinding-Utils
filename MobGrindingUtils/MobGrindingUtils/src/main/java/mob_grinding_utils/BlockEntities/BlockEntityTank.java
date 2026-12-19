package mob_grinding_utils.BlockEntities;

import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.components.FluidContents;
import mob_grinding_utils.components.MGUComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockEntityTank extends BlockEntity {
    public FluidStacksResourceHandler tank = new FluidStacksResourceHandler(1, 1000 *  32)
        {
            @Override
            protected void onContentsChanged(int index, FluidStack previousContents) {
                super.onContentsChanged(index, previousContents);
                BlockEntityTank.this.setChanged();
            }
        };
    public int prevTankAmount;

    public BlockEntityTank(BlockPos pos, BlockState state) {
        super(ModBlocks.TANK.getTileEntityType(), pos, state);
    }

    public BlockEntityTank(BlockEntityType<BlockEntitySinkTank> TANK_SINK_TILE, BlockPos pos, BlockState state) {
        super(TANK_SINK_TILE, pos, state);
    }

    public BlockEntityTank(BlockEntityType<BlockEntityJumboTank> JUMBO_TANK_TILE, FluidStacksResourceHandler tankIn, BlockPos pos, BlockState state) {
        super(JUMBO_TANK_TILE, pos, state);
        this.tank = tankIn;
    }

    public static <T extends BlockEntity> void serverTick(Level world, BlockPos worldPosition, BlockState blockState, T t) {
        if (t instanceof BlockEntityTank tile) {
            if(tile.prevTankAmount != tile.tank.getAmountAsInt(0)) {
                tile.updateBlock();
                tile.setChanged();
            }
            tile.prevTankAmount = tile.tank.getAmountAsInt(0);
        }
    }

    public void updateBlock() {
        getLevel().sendBlockUpdated(worldPosition, getLevel().getBlockState(worldPosition), getLevel().getBlockState(worldPosition), 3);
    }

    @Override
    public void onDataPacket(@Nonnull Connection net, @Nonnull ValueInput input) {
        super.onDataPacket(net, input);
        loadAdditional(input);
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
        FluidStack fluidStack = input.read("tank", FluidStack.CODEC).orElse(FluidStack.EMPTY);
        tank.set(0, FluidResource.of(fluidStack.getFluid()), fluidStack.amount());
    }

    @Override
    public void saveAdditional(@Nonnull ValueOutput output) {
        super.saveAdditional(output);
        if (!tank.getResource(0).isEmpty() && tank.getAmountAsInt(0) > 0)
            output.store("tank", FluidStack.CODEC, tank.getResource(0).toStack(tank.getAmountAsInt(0)));
    }

    public FluidStacksResourceHandler getTank(){
        return this.tank;
    }
    public FluidStacksResourceHandler getTank(@Nullable Direction direction){
        return this.tank;
    }

    public int getScaledFluid(int scale) {
        return !tank.getResource(0).isEmpty() ? (int) ((float) tank.getAmountAsInt(0) / tank.getCapacityAsInt(0, tank.getResource(0)) * scale) : 0;
    }

    @Override
    protected void applyImplicitComponents(@Nonnull DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);

        var fluidStack = componentInput.getOrDefault(MGUComponents.FLUID, FluidContents.EMPTY).get();
        tank.set(0, FluidResource.of(fluidStack), fluidStack.amount());
    }

    @Override
    protected void collectImplicitComponents(@Nonnull DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);

        builder.set(MGUComponents.FLUID, FluidContents.of(tank.getResource(0).toStack(tank.getAmountAsInt(0))));
    }
}
