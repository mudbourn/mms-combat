package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @ModifyExpressionValue(
        method = "getItemEnchantmentLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemInstance;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"
        ),
        require = 1
    )
    private static Object mmsCombat$fairLevelOf(Object enchantments) {
        return PvpEnchants.levels((ItemEnchantments) enchantments);
    }

    @ModifyExpressionValue(
        method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"
        ),
        require = 1
    )
    private static Object mmsCombat$fairLevels(Object enchantments) {
        return PvpEnchants.levels((ItemEnchantments) enchantments);
    }

    @ModifyExpressionValue(
        method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        ),
        require = 1
    )
    private static Object mmsCombat$fairLevelsInSlot(Object enchantments) {
        return enchantments == null ? null : PvpEnchants.levels((ItemEnchantments) enchantments);
    }
}
