package info.mudbourn.mmscombat.compat.carryon;

import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.item.ItemStack;

// Better Combat's two-handed flag, kept in its own class so nothing loads Better Combat classes when it is absent.
final class BetterCombatHands {

    private BetterCombatHands() {
    }

    static boolean isTwoHanded(ItemStack stack) {
        WeaponAttributes attributes = WeaponRegistry.getAttributes(stack);
        return attributes != null && attributes.isTwoHanded();
    }
}
