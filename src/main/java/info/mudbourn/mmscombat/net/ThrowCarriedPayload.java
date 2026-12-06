package info.mudbourn.mmscombat.net;

import info.mudbourn.mmscombat.MmsCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// Client to server: an empty-hand right click releasing the charged throw of a carried downed player.
public record ThrowCarriedPayload() implements CustomPacketPayload {

    public static final ThrowCarriedPayload INSTANCE = new ThrowCarriedPayload();

    public static final Type<ThrowCarriedPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(MmsCombat.MOD_ID, "throw_carried"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ThrowCarriedPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
