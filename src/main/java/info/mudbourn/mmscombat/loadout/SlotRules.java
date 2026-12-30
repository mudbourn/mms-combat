package info.mudbourn.mmscombat.loadout;

import com.mojang.serialization.Codec;
import info.mudbourn.mmscombat.MmsCombat;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public record SlotRules(Map<Integer, SlotRule> slots) {

    public static final int MAIN_SIZE = 36;
    public static final int OFFHAND = 40;

    private static final SlotRules EMPTY = new SlotRules(Map.of());

    private static final Codec<SlotRules> CODEC = Codec.unboundedMap(
            Codec.STRING.xmap(
                Integer::valueOf,
                String::valueOf
            ),
            SlotRule.CODEC
        )
        .promotePartial(error -> MmsCombat.LOG.warn("Dropped a loadout slot rule: {}", error))
        .xmap(
            SlotRules::new,
            SlotRules::slots
        );

    private static final StreamCodec<ByteBuf, SlotRules> STREAM_CODEC = ByteBufCodecs.<ByteBuf, Integer, SlotRule, Map<Integer, SlotRule>>map(
            HashMap::new,
            ByteBufCodecs.VAR_INT,
            SlotRule.STREAM_CODEC
        )
        .map(
            SlotRules::new,
            SlotRules::slots
        );

    private static final AttachmentType<SlotRules> RULES = AttachmentRegistry.<SlotRules>builder()
        .persistent(CODEC)
        .copyOnDeath()
        .syncWith(
            STREAM_CODEC,
            AttachmentSyncPredicate.targetOnly()
        )
        .buildAndRegister(Identifier.fromNamespaceAndPath(
            MmsCombat.MOD_ID,
            "loadout_slots"
        ));

    public SlotRules {
        slots = Map.copyOf(slots);
    }

    public static void register() {
        MmsCombat.LOG.debug("Registered {}", RULES.identifier());
    }

    public static SlotRules of(Player player) {
        return player.getAttachedOrElse(
            RULES,
            EMPTY
        );
    }

    public static boolean isRuleSlot(int slot) {
        return slot >= 0 && slot < MAIN_SIZE || slot == OFFHAND;
    }

    public static void set(Player player, int slot, SlotRule rule) {
        if (!isRuleSlot(slot)) {
            return;
        }

        Map<Integer, SlotRule> changed = new HashMap<>(of(player).slots);

        SlotRule allowed = slot == OFFHAND ? rule.withLocked(false) : rule;

        if (allowed.equals(SlotRule.NONE)) {
            changed.remove(slot);
        } else {
            changed.put(
                slot,
                allowed
            );
        }

        if (changed.isEmpty()) {
            player.removeAttached(RULES);
            return;
        }

        player.setAttached(
            RULES,
            new SlotRules(changed)
        );
    }

    public SlotRule at(int slot) {
        return slots.getOrDefault(
            slot,
            SlotRule.NONE
        );
    }

    public boolean admits(int slot, ItemStack stack) {
        SlotRule rule = at(slot);

        return !rule.locked() || rule.rank(stack) > 0;
    }

    public static int freeSlot(Inventory inventory, ItemStack stack, int vanilla, boolean allowOffhand) {
        SlotRules rules = of(inventory.player);

        if (rules.slots.isEmpty()) {
            return vanilla;
        }

        int assigned = rules.assigned(
            stack,
            slot -> (allowOffhand || slot != OFFHAND) && inventory.getItem(slot).isEmpty()
        );

        if (assigned != -1) {
            return assigned;
        }

        for (int slot = 0; slot < MAIN_SIZE; slot++) {
            if (inventory.getItem(slot).isEmpty() && !rules.at(slot).locked()) {
                return slot;
            }
        }

        return -1;
    }

    public static int hotbarSlot(Inventory inventory, ItemStack stack, int vanilla) {
        SlotRules rules = of(inventory.player);

        if (rules.slots.isEmpty()) {
            return vanilla;
        }

        int assigned = rules.assigned(
            stack,
            slot -> Inventory.isHotbarSlot(slot) && inventory.getItem(slot).isEmpty()
        );

        if (assigned != -1) {
            return assigned;
        }

        List<IntPredicate> preferences = List.of(
            slot -> inventory.getItem(slot).isEmpty(),
            slot -> !inventory.getItem(slot).isEnchanted(),
            slot -> true
        );

        for (IntPredicate preference : preferences) {
            for (int offset = 0; offset < Inventory.getSelectionSize(); offset++) {
                int slot = (inventory.getSelectedSlot() + offset) % Inventory.getSelectionSize();

                if (!rules.at(slot).locked() && preference.test(slot)) {
                    return slot;
                }
            }
        }

        return vanilla;
    }

    public static boolean allowsQuickMove(Slot slot, ItemStack stack, List<Slot> range) {
        if (!(slot.container instanceof Inventory inventory)) {
            return true;
        }

        SlotRules rules = of(inventory.player);

        if (rules.slots.isEmpty()) {
            return true;
        }

        int assigned = rules.assigned(
            stack,
            index -> range.stream().anyMatch(other -> other.container == inventory
                && other.getContainerSlot() == index
                && !other.hasItem()
                && other.mayPlace(stack))
        );

        if (assigned != -1) {
            return slot.getContainerSlot() == assigned;
        }

        return !rules.at(slot.getContainerSlot()).locked();
    }

    private int assigned(ItemStack stack, IntPredicate usable) {
        int best = -1;
        int bestRank = 0;

        for (int slot = 0; slot <= OFFHAND; slot++) {
            int rank = at(slot).rank(stack);

            if (rank > bestRank && usable.test(slot)) {
                best = slot;
                bestRank = rank;
            }
        }

        return best;
    }
}
