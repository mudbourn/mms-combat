package info.mudbourn.mmscombat.loadout;

import info.mudbourn.mmscombat.MmsCombat;
import info.mudbourn.mmscombat.combatlog.CombatManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class Kits {

    public static final int MAX_KITS = 12;

    private static final AttachmentType<List<Kit>> KITS = AttachmentRegistry.<List<Kit>>builder()
        .persistent(Kit.CODEC.listOf().promotePartial(error -> MmsCombat.LOG.warn("Dropped a loadout kit: {}", error)))
        .copyOnDeath()
        .buildAndRegister(Identifier.fromNamespaceAndPath(
            MmsCombat.MOD_ID,
            "loadout_kits"
        ));

    private Kits() {
    }

    public static void register() {
        MmsCombat.LOG.debug("Registered {}", KITS.identifier());
    }

    public static List<Kit> of(Player player) {
        return player.getAttachedOrElse(
            KITS,
            List.of()
        );
    }

    public static Component save(ServerPlayer player, String typedName) {
        String name = cleanName(typedName);

        if (name.isEmpty()) {
            return Component.translatable("mms_combat.loadout.kit.unnamed");
        }

        List<Kit.Entry> entries = slots(player).stream()
            .filter(slot -> !(slot instanceof InventoryKitSlot carried && carried.isStorage()))
            .filter(slot -> !slot.get().isEmpty())
            .map(Kit.Entry::of)
            .toList();

        if (entries.isEmpty()) {
            return Component.translatable("mms_combat.loadout.kit.nothing");
        }

        List<Kit> kits = new ArrayList<>(of(player));

        Kit kit = new Kit(
            name,
            entries
        );

        int existing = indexOf(
            kits,
            name
        );

        if (existing >= 0) {
            kits.set(
                existing,
                kit
            );
        } else if (kits.size() >= MAX_KITS) {
            return Component.translatable(
                "mms_combat.loadout.kit.full",
                MAX_KITS
            );
        } else {
            kits.add(kit);
        }

        player.setAttached(
            KITS,
            List.copyOf(kits)
        );

        return Component.translatable(
            "mms_combat.loadout.kit.saved",
            name
        );
    }

    public static Component delete(ServerPlayer player, String name) {
        List<Kit> kits = new ArrayList<>(of(player));

        int existing = indexOf(
            kits,
            name
        );

        if (existing < 0) {
            return unknown(name);
        }

        kits.remove(existing);

        player.setAttached(
            KITS,
            List.copyOf(kits)
        );

        return Component.translatable(
            "mms_combat.loadout.kit.deleted",
            name
        );
    }

    public static Component wear(ServerPlayer player, String name) {
        List<Kit> kits = of(player);

        int existing = indexOf(
            kits,
            name
        );

        if (existing < 0) {
            return unknown(name);
        }

        if (!player.isAlive() || player.isSpectator()) {
            return Component.translatable("mms_combat.loadout.kit.unable");
        }

        if (CombatManager.get().remainingSeconds(player) > 0) {
            return Component.translatable("mms_combat.loadout.kit.in_combat");
        }

        List<Component> missing = arrange(
            player,
            kits.get(existing)
        );

        if (missing.isEmpty()) {
            return Component.translatable(
                "mms_combat.loadout.kit.worn",
                name
            );
        }

        return Component.translatable(
            "mms_combat.loadout.kit.worn_partly",
            name,
            ComponentUtils.formatList(
                missing,
                Component.literal(", ")
            )
        );
    }

    private static List<Component> arrange(ServerPlayer player, Kit kit) {
        List<KitSlot> slots = slots(player);
        Map<String, KitSlot> byKey = new HashMap<>();
        Set<String> settled = new HashSet<>();
        List<Component> missing = new ArrayList<>();

        slots.forEach(slot -> byKey.put(
            slot.key(),
            slot
        ));

        for (Kit.Entry entry : kit.entries()) {
            KitSlot target = byKey.get(entry.slot());

            if (target != null && entry.score(target.get()) == Kit.EXACT) {
                settled.add(entry.slot());
            }
        }

        for (Kit.Entry entry : kit.entries()) {
            if (settled.contains(entry.slot())) {
                continue;
            }

            KitSlot target = byKey.get(entry.slot());

            KitSlot source = target == null ? null : bestSource(
                entry,
                target,
                slots,
                settled
            );

            if (source == null || !move(player, source, target, slots, settled)) {
                missing.add(entry.stack().getHoverName());
                continue;
            }

            settled.add(entry.slot());
        }

        return missing;
    }

    private static KitSlot bestSource(Kit.Entry entry, KitSlot target, List<KitSlot> slots, Set<String> settled) {
        KitSlot best = null;
        int bestScore = 0;

        for (KitSlot slot : slots) {
            int score = entry.score(slot.get());
            boolean better = score > bestScore || score == bestScore && slot == target;

            if (score > 0 && better && (slot == target || !settled.contains(slot.key()) && slot.canTake())) {
                best = slot;
                bestScore = score;
            }
        }

        return best;
    }

    private static boolean move(ServerPlayer player, KitSlot source, KitSlot target, List<KitSlot> slots, Set<String> settled) {
        if (source == target) {
            return true;
        }

        ItemStack stack = source.get();
        ItemStack displaced = target.get();

        if (!target.accepts(stack) || !displaced.isEmpty() && !target.canTake()) {
            return false;
        }

        int moved = Math.min(
            stack.getCount(),
            target.limit(stack)
        );

        int left = stack.getCount() - moved;

        KitSlot home = displaced.isEmpty() ? null : homeFor(
            player,
            displaced,
            source,
            left == 0,
            slots,
            settled
        );

        if (moved <= 0 || !displaced.isEmpty() && home == null) {
            return false;
        }

        ItemStack taken = stack.copyWithCount(moved);
        ItemStack remainder = left == 0 ? ItemStack.EMPTY : stack.copyWithCount(left);

        if (!source.put(remainder)) {
            return false;
        }

        if (!target.put(taken)) {
            player.getInventory().placeItemBackInInventory(
                taken,
                Prediction.SERVER_ONLY
            );

            return false;
        }

        if (home != null && !home.put(displaced)) {
            player.getInventory().placeItemBackInInventory(
                displaced,
                Prediction.SERVER_ONLY
            );
        }

        return true;
    }

    private static KitSlot homeFor(ServerPlayer player, ItemStack displaced, KitSlot source, boolean sourceEmpties, List<KitSlot> slots, Set<String> settled) {
        SlotRules rules = SlotRules.of(player);

        boolean sourceFits = sourceEmpties
            && source.accepts(displaced)
            && displaced.getCount() <= source.limit(displaced);

        boolean sourceAdmits = !(source instanceof InventoryKitSlot carried)
            || rules.admits(
                carried.index(),
                displaced
            );

        if (sourceFits && sourceAdmits) {
            return source;
        }

        for (boolean storage : List.of(true, false)) {
            for (KitSlot slot : slots) {
                if (slot instanceof InventoryKitSlot carried
                    && carried.isMain()
                    && carried.isStorage() == storage
                    && carried.get().isEmpty()
                    && !settled.contains(carried.key())
                    && rules.admits(carried.index(), displaced)) {
                    return carried;
                }
            }
        }

        return sourceFits ? source : null;
    }

    private static List<KitSlot> slots(Player player) {
        List<KitSlot> slots = new ArrayList<>();

        for (Slot slot : player.inventoryMenu.slots) {
            if (slot.container == player.getInventory()) {
                slots.add(new InventoryKitSlot(
                    player,
                    slot
                ));
            }
        }

        if (FabricLoader.getInstance().isModLoaded("trinkets")) {
            slots.addAll(TrinketKitSlot.all(player));
        }

        return slots;
    }

    private static String cleanName(String typedName) {
        String plain = typedName.replaceAll(
            "[\\p{Cntrl}\\u00a7]",
            ""
        ).strip();

        return plain.substring(
            0,
            Math.min(plain.length(), Kit.MAX_NAME)
        ).strip();
    }

    private static int indexOf(List<Kit> kits, String name) {
        for (int index = 0; index < kits.size(); index++) {
            if (kits.get(index).name().equals(name)) {
                return index;
            }
        }

        return -1;
    }

    private static Component unknown(String name) {
        return Component.translatable(
            "mms_combat.loadout.kit.unknown",
            name
        );
    }
}
