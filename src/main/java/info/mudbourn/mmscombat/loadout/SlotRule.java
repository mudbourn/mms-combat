package info.mudbourn.mmscombat.loadout;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record SlotRule(
    boolean locked,
    Optional<ItemKind> kind,
    Optional<Identifier> item
) {

    public static final SlotRule NONE = new SlotRule(
        false,
        Optional.empty(),
        Optional.empty()
    );

    public static final Codec<SlotRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.BOOL.optionalFieldOf("locked", false).forGetter(SlotRule::locked),
        ItemKind.CODEC.optionalFieldOf("kind").forGetter(SlotRule::kind),
        Identifier.CODEC.optionalFieldOf("item").forGetter(SlotRule::item)
    ).apply(instance, SlotRule::new));

    public static final StreamCodec<ByteBuf, SlotRule> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        SlotRule::locked,
        ByteBufCodecs.optional(ItemKind.STREAM_CODEC),
        SlotRule::kind,
        ByteBufCodecs.optional(Identifier.STREAM_CODEC),
        SlotRule::item,
        SlotRule::new
    );

    public int rank(ItemStack stack) {
        if (item.isPresent()) {
            return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(item.get()) ? 2 : 0;
        }

        return kind.isPresent() && kind.get().matches(stack) ? 1 : 0;
    }

    public SlotRule withLocked(boolean value) {
        return new SlotRule(
            value,
            kind,
            item
        );
    }

    public SlotRule withKind(Optional<ItemKind> value) {
        return new SlotRule(
            locked,
            value,
            Optional.empty()
        );
    }

    public SlotRule withItem(Identifier value) {
        return new SlotRule(
            locked,
            Optional.empty(),
            Optional.of(value)
        );
    }
}
