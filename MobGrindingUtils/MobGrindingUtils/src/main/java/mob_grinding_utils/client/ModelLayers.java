package mob_grinding_utils.client;

import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.Reference;
import mob_grinding_utils.client.render.*;
import mob_grinding_utils.models.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ModelLayers {
    public static final ModelLayerLocation SAW_BASE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "saw_base"), "saw_base");
    public static final ModelLayerLocation SAW_BLADE = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "saw_blade"), "saw_blade");
    public static final ModelLayerLocation ABSORPTION_HOPPER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "absorption_hopper"), "absorption_hopper");
    public static final ModelLayerLocation TANK = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "tank"), "tank");
    public static final ModelLayerLocation XPSOLIDIFIER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "xp_solidifier"), "xp_solidifier");

    public static void init(IEventBus bus) {
        bus.addListener(ModelLayers::registerEntityRenderers);
        bus.addListener(ModelLayers::registerLayerDefinitions);
    }
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.FAN.getTileEntityType(), BlockEntityFanRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.SAW.getTileEntityType(), BlockEntitySawRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.ABSORPTION_HOPPER.getTileEntityType(), BlockEntityAbsorptionRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.TANK.getTileEntityType(), BlockEntityTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.TANK_SINK.getTileEntityType(), BlockEntityTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.JUMBO_TANK.getTileEntityType(), BlockEntityTankRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.XPSOLIDIFIER.getTileEntityType(), BlockEntityXPSolidifierRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.ENTITY_SPAWNER.getTileEntityType(), BlockEntityMGUSpawnerRenderer::new);
    }
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SAW_BASE, ModelSawBase::createBodyLayer);
        event.registerLayerDefinition(SAW_BLADE, ModelSawBlade::createBodyLayer);
        event.registerLayerDefinition(ABSORPTION_HOPPER, ModelAHConnect::createBodyLayer);
        event.registerLayerDefinition(TANK, ModelTankBlock::createBodyLayer);
        event.registerLayerDefinition(XPSOLIDIFIER, ModelXPSolidifier::createBodyLayer);
    }
}
