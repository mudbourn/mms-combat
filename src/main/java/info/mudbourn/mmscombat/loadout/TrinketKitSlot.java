package info.mudbourn.mmscombat.loadout;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketSlotUtils;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

record TrinketKitSlot(
    String key,
    TrinketSlotAccess access
) implements KitSlot {

    static List<KitSlot> all(Player player) {
        List<KitSlot> slots = new ArrayList<>();

        TrinketAttachment attachment = TrinketsApi.getAttachment(player);

        if (attachment == null) {
            return slots;
        }

        attachment.getInventories().forEach((id, inventory) -> {
            for (int index = 0; index < inventory.getContainerSize(); index++) {
                slots.add(new TrinketKitSlot(
                    "trinket:" + id + ":" + index,
                    inventory.getSlotAccess(index)
                ));
            }
        });

        return slots;
    }

    @Override
    public ItemStack get() {
        return access.get();
    }

    @Override
    public boolean put(ItemStack stack) {
        return access.set(stack);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return TrinketSlotUtils.mayPlace(
            access,
            stack
        );
    }

    @Override
    public boolean canTake() {
        return TrinketSlotUtils.mayPickup(
            access,
            access.get()
        );
    }

    @Override
    public int limit(ItemStack stack) {
        return access.maxStackSize(stack);
    }
}
