package info.mudbourn.mmscombat.loadout;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

record InventoryKitSlot(
    Player player,
    Slot slot
) implements KitSlot {

    static final String PREFIX = "inventory:";

    int index() {
        return slot.getContainerSlot();
    }

    boolean isMain() {
        return index() < SlotRules.MAIN_SIZE;
    }

    boolean isStorage() {
        return isMain() && index() >= 9;
    }

    @Override
    public String key() {
        return PREFIX + index();
    }

    @Override
    public ItemStack get() {
        return slot.getItem();
    }

    @Override
    public boolean put(ItemStack stack) {
        slot.setByPlayer(stack);

        return true;
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return slot.mayPlace(stack);
    }

    @Override
    public boolean canTake() {
        return slot.mayPickup(player);
    }

    @Override
    public int limit(ItemStack stack) {
        return slot.getMaxStackSize(stack);
    }
}
