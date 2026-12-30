package info.mudbourn.mmscombat.loadout.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmscombat.loadout.SlotRules;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

    @Shadow
    @Final
    public NonNullList<Slot> slots;

    @WrapOperation(
        method = "moveItemStackTo",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private boolean mmsCombat$followSlotRules(
        Slot slot,
        ItemStack stack,
        Operation<Boolean> original,
        @Local(argsOnly = true, ordinal = 0) int start,
        @Local(argsOnly = true, ordinal = 1) int end
    ) {
        return original.call(slot, stack) && SlotRules.allowsQuickMove(
            slot,
            stack,
            slots.subList(start, end)
        );
    }
}
