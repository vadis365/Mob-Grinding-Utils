package mob_grinding_utils.inventory.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import javax.annotation.Nonnull;

public class TankGauge extends AbstractWidget {
    private final FluidStacksResourceHandler tank;
    private Fluid oldFluid;
    private TextureAtlasSprite sprite;
    public TankGauge(int pX, int pY, int pWidth, int pHeight, FluidStacksResourceHandler tankIn) {
        super(pX, pY, pWidth, pHeight, Component.empty());
        tank = tankIn;
    }

    @Override
    protected void extractWidgetRenderState(@Nonnull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Byscos fix from AA
        float fluidLevel = getFluidLevel();

        if (tank == null)
            return;

        FluidStack stack = tank.copyToList().getFirst();

        if (fluidLevel > 0) {
            FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(tank.getResource(0).getFluid().defaultFluidState());
            int color = fluidModel.fluidTintSource().color(stack.getFluid().defaultFluidState());

            if (this.sprite == null || this.oldFluid != stack.getFluid()) {
                this.oldFluid = stack.getFluid();

                this.sprite = fluidModel.stillMaterial().sprite();
            }

            if (this.sprite != null) {
                float minU = sprite.getU0();
                float maxU = sprite.getU1();
                float minV = sprite.getV0();
                float maxV = sprite.getV1();
                float deltaV = maxV - minV;

                double tankLevel = fluidLevel * height;

                int count = 1 + ((int) Math.ceil(tankLevel)) / 16;
                for (int i = 0; i < count; i++) {
                    float subHeight = (float) Math.min(16.0f, tankLevel - (16.0f * i));
                    double offsetY = height - 16.0 * i - subHeight;
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX(), (int)(getY() + offsetY), width, (int)subHeight, color); //TODO this probably is wrong
                    //drawQuad(getX(), (float)(getY() + offsetY), width, subHeight, minU, (float) (maxV - deltaV * (subHeight / 16.0)), maxU, maxV);
                }
            }
        }
    }

/*    private void drawQuad(float x, float y, float width, float height, float minU, float minV, float maxU, float maxV) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(x, y + height, 0).setUv(minU, maxV);
        buffer.addVertex(x + width, y + height, 0).setUv(maxU, maxV);
        buffer.addVertex(x + width, y, 0).setUv(maxU, minV);
        buffer.addVertex(x, y, 0).setUv(minU, minV);

        //buffer.build();
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }*/

    public float getFluidLevel() {
        return tank != null ? ((float) tank.getAmountAsInt(0) / tank.getCapacityAsInt(0, FluidResource.EMPTY)) : 0.0f;
    }

    @Override
    protected void updateWidgetNarration(@Nonnull NarrationElementOutput narrationElementOutput) {

    }
}
