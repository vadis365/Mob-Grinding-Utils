package mob_grinding_utils.events;

import mob_grinding_utils.BlockEntities.BlockEntityTank;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.blocks.BlockTank;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FillXPBottleEvent {

    @SubscribeEvent
    public void clickBottle(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide() && event.getEntity() != null) {
            Player player = event.getEntity();
            ItemStack handItem = player.getItemInHand(event.getHand());
            if (!handItem.isEmpty()) {
                if (handItem.getItem() == Items.GLASS_BOTTLE) {
                    if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BlockTank && event.getLevel().getBlockEntity(event.getPos()) instanceof BlockEntityTank tankEntity) {
                        var tank = tankEntity.getTank();
                            if (!tank.getResource(0).isEmpty() && tank.getResource(0).is(ModBlocks.FLUID_XP.get())) {
                                if (tank.getAmountAsInt(0) >= 200) {
                                    try(Transaction transaction = Transaction.openRoot()) {
                                        if (tank.extract(0, FluidResource.of(ModBlocks.FLUID_XP.get()), 200, transaction) == 200) {
                                            event.getLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
                                            turnBottleIntoItem(handItem, player, new ItemStack(Items.EXPERIENCE_BOTTLE));
                                            handItem.shrink(1);
                                            event.getLevel().sendBlockUpdated(tankEntity.getBlockPos(), event.getLevel().getBlockState(tankEntity.getBlockPos()), event.getLevel().getBlockState(tankEntity.getBlockPos()), 3);
                                            transaction.commit();
                                        }
                                    }
                                }
                            }
                    }
                }
            }
        }
    }

    protected ItemStack turnBottleIntoItem(ItemStack stackIn, Player player, ItemStack stack) {
        if (stackIn.getCount() <= 0)
            return stack;
        else {
            if (!player.getInventory().add(stack))
                player.drop(stack, false);
            return stackIn;
        }
    }
}
