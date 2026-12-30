package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackEnchantsMixin {

    @ModifyReturnValue(
        method = "getEnchantments",
        at = @At("RETURN")
    )
    private ItemEnchantments mmsCombat$pvpLevels(ItemEnchantments enchantments) {
        return PvpEnchants.levels(enchantments);
    }

    @WrapMethod(method = "inventoryTick")
    private void mmsCombat$pvpCrossbowTick(
        Level level,
        Entity owner,
        EquipmentSlot slot,
        Operation<Void> original
    ) {
        boolean crossbow = ((ItemStack) (Object) this).getItem() instanceof CrossbowItem;

        boolean previous = PvpEnchants.enterUse(crossbow ? owner : null);

        try {
            original.call(
                level,
                owner,
                slot
            );
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
