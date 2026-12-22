package mob_grinding_utils.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mob_grinding_utils.items.ItemGMChickenFeed;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record ChickenData(ItemGMChickenFeed.FeedType feedType, int timer, Optional<Identifier> mobDNA) {
    public static final Codec<ChickenData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemGMChickenFeed.FeedType.CODEC.fieldOf("feedType").forGetter(ChickenData::feedType),
            Codec.INT.fieldOf("timer").forGetter(ChickenData::timer),
            Identifier.CODEC.optionalFieldOf("mobDNA").forGetter(ChickenData::mobDNA)
    ).apply(instance, ChickenData::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChickenData> STREAM_CODEC = StreamCodec.composite(
            ItemGMChickenFeed.FeedType.STREAM_CODEC, ChickenData::feedType,
            ByteBufCodecs.INT, ChickenData::timer,
            Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), ChickenData::mobDNA,
            ChickenData::new);

    public ChickenData tickTimer() {
        return new ChickenData(feedType, timer + 1, mobDNA);
    }
}
