package mob_grinding_utils.client;

import com.google.common.reflect.TypeToken;
import mob_grinding_utils.attachments.MGUAttachments;
import mob_grinding_utils.util.RL;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

public class RenderStateModifier {
    public static final ContextKey<Boolean> SHOULD_EXPLODE = new ContextKey<>(RL.mgu("should_explode"));
    public static final ContextKey<Integer> SWELL_COUNTDOWN = new ContextKey<>(RL.mgu("swell_countdown"));

    public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(
                new TypeToken<ChickenRenderer>() {}, (chicken, renderState) -> {
                    if (chicken.getData(MGUAttachments.CHICKEN_SHOULD_EXPLODE)) {
                        int time = chicken.getData(MGUAttachments.CHICKEN_SWELL_COUNTDOWN);
                        renderState.setRenderData(SHOULD_EXPLODE, true);
                        renderState.setRenderData(SWELL_COUNTDOWN, time);
                    }
                }
        );
    }
}
