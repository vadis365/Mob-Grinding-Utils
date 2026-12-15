package mob_grinding_utils.events;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mob_grinding_utils.client.RenderStateModifier;
import mob_grinding_utils.models.ChickenBodyModel;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

public class RenderChickenSwell {

	@SuppressWarnings("rawtypes")
	@SubscribeEvent(priority = EventPriority.LOWEST)
	@OnlyIn(Dist.CLIENT)
	public void renderChickenSwell(RenderLivingEvent.Post event) {
		if (event.getRenderer() instanceof ChickenRenderer renderer && event.getRenderState().getRenderDataOrDefault(RenderStateModifier.SHOULD_EXPLODE, false)) {
            int count = event.getRenderState().getRenderDataOrDefault(RenderStateModifier.SWELL_COUNTDOWN, 0);
				if (event.getRenderState() instanceof ChickenRenderState chickenState && renderer.getModel() instanceof ChickenModel) {
					ModelPart tempPart = ChickenBodyModel.createBodyLayer().bakeRoot();
					ChickenBodyModel model = new ChickenBodyModel(tempPart);
					float scale = count * 0.04F;
					if (scale >= 0.75F)
						scale = 0.75F;
                    PoseStack poseStack = event.getPoseStack();
                    poseStack.pushPose();
					poseStack.translate(0D, - 0.5D - scale, 0D);
					poseStack.mulPose(Axis.YN.rotationDegrees(event.getRenderState().bodyRot)); //is this the right rotation? was yBodyRot.
					poseStack.scale(1F + scale, 1F + scale, 1F + scale * 0.75F);
                    event.getSubmitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(renderer.getTextureLocation(chickenState)), (pose, buffer) -> {
                        PoseStack modelStack = new PoseStack();
                        modelStack.last().set(pose);
                        model.renderToBuffer(modelStack, buffer, chickenState.lightCoords, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                    });
					poseStack.popPose();
				}
		}
	}
}
