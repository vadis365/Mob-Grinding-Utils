package mob_grinding_utils.network;


import mob_grinding_utils.util.RL;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ChickenExplosionPacket(BlockPos chickenPos) implements CustomPacketPayload {
    public static final Type<ChickenExplosionPacket> TYPE = new Type<>(RL.mgu("chicken_explosion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChickenExplosionPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ChickenExplosionPacket::chickenPos, ChickenExplosionPacket::new
        );

    public static void handle(ChickenExplosionPacket message, final IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            MGUClientPackets.spawnChickenExplosionParticles(ctx.player().level(), message.chickenPos.getX(), message.chickenPos.getY(), message.chickenPos.getZ());
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}