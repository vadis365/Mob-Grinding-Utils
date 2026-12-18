package mob_grinding_utils.BlockEntities;

import io.netty.buffer.Unpooled;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.ModItems;
import mob_grinding_utils.blocks.BlockSaw;
import mob_grinding_utils.components.MGUComponents;
import mob_grinding_utils.config.ServerConfig;
import mob_grinding_utils.inventory.server.ContainerSaw;
import mob_grinding_utils.items.ItemSawUpgrade;
import mob_grinding_utils.util.CapHelper;
import mob_grinding_utils.util.FakePlayerHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.UUID;

public class BlockEntitySaw extends BlockEntity implements MenuProvider {

    public boolean active;
    public int animationTicks, prevAnimationTicks;
    public ItemStacksResourceHandler upgradeHandler = new ItemStacksResourceHandler(6) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.getItem() instanceof ItemSawUpgrade && ((ItemSawUpgrade) resource.getItem()).upgradeType.ordinal() == index;
        }

        @Override
        protected int getCapacity(int index, @Nonnull ItemResource resource) {
            return ServerConfig.MASHER_MAX_UPGRADES.get();
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            BlockEntitySaw.this.setChanged();
        }
    };

    public ItemStacksResourceHandler getUpgradeHandler(@Nullable Direction side) {
        return upgradeHandler;
    }

    private UUID placer = null;
    private WeakReference<FakePlayer> fakePlayer = new WeakReference<>(null);

    public BlockEntitySaw(BlockPos pos, BlockState state) {
        super(ModBlocks.SAW.getTileEntityType(), pos, state);
    }



    public static <T extends BlockEntity> void clientTick(Level level, BlockPos blockPos, BlockState blockState, T t) {
        if (t instanceof BlockEntitySaw tile ) {
            if (tile.active) {
                tile.prevAnimationTicks = tile.animationTicks;
                if (tile.animationTicks < 360)
                    tile.animationTicks += 18;
                if (tile.animationTicks >= 360) {
                    tile.animationTicks -= 360;
                    tile.prevAnimationTicks -= 360;
                }
            } else
                tile.prevAnimationTicks = tile.animationTicks = 0;
        }
    }
    public static <T extends BlockEntity > void serverTick(Level level, BlockPos blockPos, BlockState blockState, T t) {
        if (t instanceof BlockEntitySaw tile) {
            if (level.getGameTime() % 10 == 0 && level.getBlockState(blockPos).getBlock() instanceof BlockSaw)
                if (level.getBlockState(blockPos).getValue(BlockSaw.POWERED))
                    tile.activateBlock();
        }
    }

    public void setActive(boolean isActive) {
        active = isActive;
        getLevel().sendBlockUpdated(worldPosition, getLevel().getBlockState(worldPosition), getLevel().getBlockState(worldPosition), 3);
    }

    protected void activateBlock() {
        List<LivingEntity> list = getLevel().getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), worldPosition.getX() + 1D, worldPosition.getY() + 1D, worldPosition.getZ() + 1D).inflate(0.0625D, 0.0625D, 0.0625D));
        if (list.isEmpty() || level == null)
            return;

        fakePlayer = FakePlayerHandler.get(fakePlayer, (ServerLevel) getLevel(), placer, this.worldPosition.atY(-100));
        FakePlayer fakePlayer = this.fakePlayer.get();
        if (fakePlayer == null) return;
        ItemStack tempSword = new ItemStack(ModItems.NULL_SWORD.get(), 1);

        int sharpness = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.SHARPNESS);
        if(sharpness > 0)
            tempSword.enchant(level.holderOrThrow(Enchantments.SHARPNESS), sharpness * 10);

        int looting = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.LOOTING);
        if(looting > 0)
            tempSword.enchant(level.holderOrThrow(Enchantments.LOOTING), looting);

        int flame = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.FIRE);
        if(flame > 0)
            tempSword.enchant(level.holderOrThrow(Enchantments.FIRE_ASPECT), flame);

        int smite = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.SMITE);
        if(smite > 0)
            tempSword.enchant(level.holderOrThrow(Enchantments.SMITE), smite * 10);

        int arthropod = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.ARTHROPOD);
        if(arthropod > 0)
            tempSword.enchant(level.holderOrThrow(Enchantments.BANE_OF_ARTHROPODS), arthropod * 10);

        int beheading = getUpgradeCount(ItemSawUpgrade.SawUpgradeType.BEHEADING);
        if(beheading > 0)
            tempSword.set(MGUComponents.BEHEADING, beheading);

        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, tempSword);
        fakePlayer.detectEquipmentUpdates();

        for (Entity entity : list) {
            if (entity != null) {
                if (entity instanceof LivingEntity) {
                    fakePlayer.attack(entity);
                    fakePlayer.attackStrengthTicker = 100;
                }
            }
        }

        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private int getUpgradeCount(ItemSawUpgrade.SawUpgradeType type) {
        int slot = type.ordinal();
        ItemResource stack = upgradeHandler.getResource(slot);
        return !stack.isEmpty() && stack.getItem() instanceof ItemSawUpgrade upgrade && upgrade.upgradeType == type ? Math.min(upgradeHandler.getAmountAsInt(slot), ServerConfig.MASHER_MAX_UPGRADES.get()) : 0;
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        active = input.getBooleanOr("active", false);
        placer = input.read("placer", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("active", active);
        if (placer != null) output.store("placer", UUIDUtil.CODEC, placer);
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
        super.onDataPacket(net, packet);
        loadAdditional(packet);
        if(!level.isClientSide())
            level.sendBlockUpdated(worldPosition, level.getBlockState(worldPosition), level.getBlockState(worldPosition), 3);
    }

    @Override
    public AbstractContainerMenu createMenu(int windowID, Inventory playerInventory, Player player) {
        return new ContainerSaw(windowID, playerInventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(worldPosition));
    }

    @Nonnull
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.mob_grinding_utils.saw");
    }

    public void setPlacer(Player player) {
        placer = player.getUUID();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        CapHelper.dropContents(this.level, pos, upgradeHandler);
    }
}
