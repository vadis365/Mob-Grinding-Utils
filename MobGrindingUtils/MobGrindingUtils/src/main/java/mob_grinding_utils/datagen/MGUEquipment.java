package mob_grinding_utils.datagen;

import mob_grinding_utils.ModItems;
import mob_grinding_utils.util.RL;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.function.BiConsumer;

public class MGUEquipment extends EquipmentAssetProvider {
    public MGUEquipment(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        output.accept(ModItems.MONOCLE_ASSET, EquipmentClientInfo.builder().addLayers(EquipmentClientInfo.LayerType.HUMANOID , EquipmentClientInfo.Layer.leatherDyeable(RL.mgu("monocle_armour"), false)).build());
    }
}
