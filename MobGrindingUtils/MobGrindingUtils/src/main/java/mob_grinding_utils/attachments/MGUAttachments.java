package mob_grinding_utils.attachments;

import com.mojang.serialization.Codec;
import mob_grinding_utils.Reference;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class MGUAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Reference.MOD_ID);

    public static final Supplier<AttachmentType<Integer>> CHICKEN_SWELL_COUNTDOWN = ATTACHMENT_TYPES.register("chicken_swell_countdown", () ->
            AttachmentType.<Integer>builder(() -> 0)
                    .serialize(Codec.INT.fieldOf("countdown"))
                    .sync(ByteBufCodecs.INT)
                    .build());

    public static final Supplier<AttachmentType<Boolean>> CHICKEN_SHOULD_EXPLODE = ATTACHMENT_TYPES.register("chicken_should_explode", () ->
            AttachmentType.<Boolean>builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("should_explode"))
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    public static void init(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }
}
