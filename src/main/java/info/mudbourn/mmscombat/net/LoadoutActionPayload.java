package info.mudbourn.mmscombat.net;

import info.mudbourn.mmscombat.MmsCombat;
import info.mudbourn.mmscombat.loadout.Kit;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record LoadoutActionPayload(
    Action action,
    String kit
) implements CustomPacketPayload {

    public static final Type<LoadoutActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
        MmsCombat.MOD_ID,
        "loadout_action"
    ));

    public static final StreamCodec<ByteBuf, LoadoutActionPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT.map(
            id -> Action.values()[Math.floorMod(id, Action.values().length)],
            Action::ordinal
        ),
        LoadoutActionPayload::action,
        ByteBufCodecs.stringUtf8(Kit.MAX_NAME),
        LoadoutActionPayload::kit,
        LoadoutActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum Action {
        SAVE,
        WEAR,
        DELETE
    }
}
