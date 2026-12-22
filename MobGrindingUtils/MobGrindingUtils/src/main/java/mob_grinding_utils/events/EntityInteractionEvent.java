package mob_grinding_utils.events;

import mob_grinding_utils.attachments.ChickenData;
import mob_grinding_utils.attachments.MGUAttachments;
import mob_grinding_utils.components.MGUComponents;
import mob_grinding_utils.items.ItemGMChickenFeed;
import mob_grinding_utils.items.ItemMobSwab;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;

public class EntityInteractionEvent {

    @SubscribeEvent
    public void clickOnEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof LivingEntity entity) {
            if ((entity instanceof WanderingTrader || entity instanceof AbstractHorse) && !event.getItemStack().isEmpty() && event.getItemStack().getItem() instanceof ItemMobSwab) {
                event.getItemStack().interactLivingEntity(event.getEntity(), entity, event.getHand());
                return;
            }

            if (entity instanceof Chicken && !entity.isBaby()) {
                Level world = entity.level();
                ItemStack eventItem = event.getItemStack();
                if (!eventItem.isEmpty() && eventItem.getItem() instanceof ItemGMChickenFeed chickenFeed) {
                    if (!world.isClientSide()) {
                        if (!entity.hasData(MGUAttachments.CHICKEN_DATA)) {
                            entity.setInvulnerable(true);
                            entity.setData(MGUAttachments.CHICKEN_DATA, new ChickenData(
                                    chickenFeed.getType(), 0, Optional.ofNullable(eventItem.get(MGUComponents.MOB_DNA))));
                        }
                        Vec3 vec3d = entity.getDeltaMovement();
                        entity.setDeltaMovement(vec3d.x, 0.06D, vec3d.z);
                        entity.setNoGravity(true);

                        if (!event.getEntity().getAbilities().instabuild)
                            event.getItemStack().shrink(1);
                    }
                }

            }
        }
    }
}