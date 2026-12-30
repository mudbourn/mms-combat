package info.mudbourn.mmscombat.net;

import info.mudbourn.mmscombat.MmsCombat;
import info.mudbourn.mmscombat.loadout.SlotRule;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SlotRulePayload(
    int slot,
    SlotRule rule
) implements CustomPacketPayload {

    public static final Type<SlotRulePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(
        MmsCombat.MOD_ID,
        "slot_rule"
    ));

    public static final StreamCodec<ByteBuf, SlotRulePayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        SlotRulePayload::slot,
        SlotRule.STREAM_CODEC,
        SlotRulePayload::rule,
        SlotRulePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
