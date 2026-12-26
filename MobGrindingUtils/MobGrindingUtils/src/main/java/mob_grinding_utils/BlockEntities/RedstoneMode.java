package mob_grinding_utils.BlockEntities;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import javax.annotation.Nonnull;

public enum RedstoneMode implements StringRepresentable {
    ACTIVE_LOW("active_low"),
    ACTIVE_HIGH("active_high"),
    IGNORED("ignored");

    private final String name;
    public static final Codec<RedstoneMode> CODEC = StringRepresentable.fromEnum(RedstoneMode::values);
    public static final StreamCodec<RegistryFriendlyByteBuf, RedstoneMode> STREAM_CODEC =
            NeoForgeStreamCodecs.enumCodec(RedstoneMode.class);

    RedstoneMode(String name) {
        this.name = name;
    }

    @Nonnull
    @Override
    public String getSerializedName() {
        return name;
    }

    public Component getDisplayText() {
        return switch (this) {
            case ACTIVE_LOW -> Component.translatable("redstone_mode.active_low");
            case ACTIVE_HIGH -> Component.translatable("redstone_mode.active_high");
            case IGNORED -> Component.translatable("redstone_mode.ignored");
        };
    }
}
