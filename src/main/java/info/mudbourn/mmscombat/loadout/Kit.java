package info.mudbourn.mmscombat.loadout;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import info.mudbourn.mmscombat.MmsCombat;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record Kit(
    String name,
    List<Entry> entries
) {

    public static final int MAX_NAME = 24;
    public static final int EXACT = 7;

    public static final Codec<Kit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(Kit::name),
        Entry.CODEC.listOf()
            .promotePartial(error -> MmsCombat.LOG.warn("Dropped a loadout kit item: {}", error))
            .fieldOf("items")
            .forGetter(Kit::entries)
    ).apply(instance, Kit::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Kit> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        Kit::name,
        Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
        Kit::entries,
        Kit::new
    );

    public record Entry(
        String slot,
        ItemStack stack
    ) {

        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("slot").forGetter(Entry::slot),
            ItemStack.CODEC.fieldOf("item").forGetter(Entry::stack)
        ).apply(instance, Entry::new));

        static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            Entry::slot,
            ItemStack.STREAM_CODEC,
            Entry::stack,
            Entry::new
        );

        static Entry of(KitSlot slot) {
            ItemStack worn = slot.get();
            ItemStack saved = new ItemStack(worn.getItem());

            copy(
                DataComponents.ENCHANTMENTS,
                worn,
                saved
            );

            copy(
                DataComponents.CUSTOM_NAME,
                worn,
                saved
            );

            copy(
                DataComponents.POTION_CONTENTS,
                worn,
                saved
            );

            return new Entry(
                slot.key(),
                saved
            );
        }

        int score(ItemStack candidate) {
            if (!candidate.is(stack.getItem()) || !same(DataComponents.POTION_CONTENTS, candidate)) {
                return 0;
            }

            int score = 1;

            if (candidate.getEnchantments().equals(stack.getEnchantments())) {
                score += 4;
            }

            if (same(DataComponents.CUSTOM_NAME, candidate)) {
                score += 2;
            }

            return score;
        }

        private boolean same(DataComponentType<?> type, ItemStack candidate) {
            return Objects.equals(
                stack.get(type),
                candidate.get(type)
            );
        }

        private static <T> void copy(DataComponentType<T> type, ItemStack from, ItemStack to) {
            T value = from.get(type);

            if (value != null) {
                to.set(
                    type,
                    value
                );
            }
        }
    }
}
