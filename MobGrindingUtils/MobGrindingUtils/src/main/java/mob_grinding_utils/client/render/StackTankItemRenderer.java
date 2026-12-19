package mob_grinding_utils.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.client.ModelLayers;
import mob_grinding_utils.components.FluidContents;
import mob_grinding_utils.components.MGUComponents;
import mob_grinding_utils.models.ModelTankBlock;
import mob_grinding_utils.util.RL;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3fc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;

public class StackTankItemRenderer implements SpecialModelRenderer<StackTankItemRenderer.Data> {

    private static final Identifier TANK_TEXTURE = RL.mgu("textures/tiles/tank.png");
    private static final Identifier TANK_SINK_TEXTURE = RL.mgu("textures/tiles/tank_sink.png");
    private static final Identifier TANK_JUMBO_TEXTURE = RL.mgu("textures/tiles/tank_jumbo.png");
    private final ModelTankBlock tank_model;
    private FluidStack fluidStack;

    public StackTankItemRenderer(SpecialModelRenderer.BakingContext context) {
        tank_model = new ModelTankBlock(context.entityModelSet().bakeLayer(ModelLayers.TANK));
    }

    @Override
    public void submit(@Nullable Data data, @Nonnull PoseStack poseStack, @Nonnull SubmitNodeCollector nodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 1.5D, 0.5D);
        poseStack.scale(-0.9999F, -0.9999F, 0.9999F);
        nodeCollector.submitModelPart(tank_model.tank_box, poseStack, RenderTypes.entityCutout(getTexture(data.item.getItem())), lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFFFFFFFF, null);
        poseStack.popPose();

        fluidStack = data.fluidStack();

        float fluidLevel = fluidStack.getAmount();
        if (fluidLevel < 1)
            return;
        float tankMax = 32000F;
        if(data.item.getItem() == ModBlocks.JUMBO_TANK.getItem())
            tankMax = 1024000F;
        float height = (0.96875F / tankMax) * fluidLevel; // volumes hardcoded until config

        poseStack.pushPose();
        poseStack.translate(0D, 0D, 0D);
        float xMax, zMax, xMin, zMin, yMin = 0;
        xMax = 1.984375F;
        zMax = 1.984375F;
        xMin = 0.015625F;
        zMin = 0.015625F;
        yMin = 0.015625F;
        BlockEntityTankRenderer.renderFluidCube(poseStack, nodeCollector, fluidStack.getFluid(), xMax, xMin, yMin, height, zMin, zMax, lightCoords);
        poseStack.popPose();
    }

    private Identifier getTexture(Item item) {
        return item == ModBlocks.JUMBO_TANK.getItem() ? TANK_JUMBO_TEXTURE : item == ModBlocks.TANK_SINK.getItem() ? TANK_SINK_TEXTURE : TANK_TEXTURE;
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        tank_model.tank_box.getExtentsForGui(new PoseStack(), output);
    }

    @Override
    public @Nullable Data extractArgument(ItemStack stack) {
        return new Data(stack.getOrDefault(MGUComponents.FLUID, FluidContents.EMPTY).get(), stack.copy());
    }

    public record Data(FluidStack fluidStack, ItemStack item) {}

    public record UnbakedCodec() implements SpecialModelRenderer.Unbaked<StackTankItemRenderer.Data> {
        public static final MapCodec<SpecialModelRenderer.Unbaked<StackTankItemRenderer.Data>> CODEC = MapCodec.unit(new StackTankItemRenderer.UnbakedCodec());
        @Override
        public StackTankItemRenderer bake(@Nonnull BakingContext context) {
            return new StackTankItemRenderer(context);
        }

        @Nonnull
        @Override
        public MapCodec<SpecialModelRenderer.Unbaked<StackTankItemRenderer.Data>> type() {
            return CODEC;
        }
    }
}
