package mob_grinding_utils.attachments;

import mob_grinding_utils.Reference;
import mob_grinding_utils.items.ItemGMChickenFeed;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.function.Supplier;

public class MGUAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Reference.MOD_ID);

    public static final Supplier<AttachmentType<ChickenData>> CHICKEN_DATA = ATTACHMENT_TYPES.register("chicken_data", () ->
            AttachmentType.<ChickenData>builder(() -> new ChickenData(ItemGMChickenFeed.FeedType.NUTRITIOUS, 0, Optional.empty()))
                    .serialize(ChickenData.CODEC.fieldOf("chicken_data"))
                    .sync(ChickenData.STREAM_CODEC)
                    .build());

    public static void init(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }
}
