package info.mudbourn.mmscombat.loadout;

import net.minecraft.world.item.ItemStack;

interface KitSlot {

    String key();

    ItemStack get();

    boolean put(ItemStack stack);

    boolean accepts(ItemStack stack);

    boolean canTake();

    int limit(ItemStack stack);
}
