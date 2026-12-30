package info.mudbourn.mmscombat.net;

import info.mudbourn.mmscombat.MmsCombat;
import info.mudbourn.mmscombat.loadout.Kit;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record LoadoutMenuPayload(
    boolean open,
    List<Kit> kits,
    Optional<Component> message
) implements CustomPacketPayload {

    public static final Type<LoadoutMenuPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
        MmsCombat.MOD_ID,
        "loadout_menu"
    ));

    public static final StreamCodec<RegistryFriendlyByteBuf, LoadoutMenuPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        LoadoutMenuPayload::open,
        Kit.STREAM_CODEC.apply(ByteBufCodecs.list()),
        LoadoutMenuPayload::kits,
        ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC),
        LoadoutMenuPayload::message,
        LoadoutMenuPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
