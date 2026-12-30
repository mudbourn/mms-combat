package info.mudbourn.mmscombat.loadout.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmscombat.loadout.SlotRules;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @Inject(
        method = "add(ILnet/minecraft/world/item/ItemStack;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsCombat$addDamagedToOffhand(
        int slot,
        ItemStack stack,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (stack.isEmpty() || !stack.isDamaged() || slot != -1 && slot != SlotRules.OFFHAND) {
            return;
        }

        Inventory self = (Inventory) (Object) this;

        int target = SlotRules.freeSlot(
            self,
            stack,
            -1,
            true
        );

        if (target != SlotRules.OFFHAND) {
            return;
        }

        self.setItem(
            target,
            stack.copyAndClear()
        );

        self.getItem(target).setPopTime(5);

        cir.setReturnValue(true);
    }

    @WrapOperation(
        method = {
            "add(ILnet/minecraft/world/item/ItemStack;)Z",
            "addResource(Lnet/minecraft/world/item/ItemStack;)I"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"
        )
    )
    private int mmsCombat$pickupSlot(
        Inventory self,
        Operation<Integer> original,
        @Local(argsOnly = true) ItemStack stack
    ) {
        return SlotRules.freeSlot(
            self,
            stack,
            original.call(self),
            !stack.isDamaged()
        );
    }

    @WrapOperation(
        method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"
        )
    )
    private int mmsCombat$returnSlot(
        Inventory self,
        Operation<Integer> original,
        @Local(argsOnly = true) ItemStack stack
    ) {
        int vanilla = original.call(self);

        int slot = SlotRules.freeSlot(
            self,
            stack,
            vanilla,
            true
        );

        return slot == -1 ? vanilla : slot;
    }

    @WrapOperation(
        method = "addAndPickItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getFreeSlot()I"
        )
    )
    private int mmsCombat$displacedSlot(Inventory self, Operation<Integer> original) {
        return SlotRules.freeSlot(
            self,
            self.getSelectedItem(),
            original.call(self),
            false
        );
    }

    @WrapOperation(
        method = "addAndPickItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getSuitableHotbarSlot()I"
        )
    )
    private int mmsCombat$pickNewItem(
        Inventory self,
        Operation<Integer> original,
        @Local(argsOnly = true) ItemStack stack
    ) {
        return SlotRules.hotbarSlot(
            self,
            stack,
            original.call(self)
        );
    }

    @WrapOperation(
        method = "pickSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getSuitableHotbarSlot()I"
        )
    )
    private int mmsCombat$pickCarriedItem(
        Inventory self,
        Operation<Integer> original,
        @Local(argsOnly = true) int slot
    ) {
        return SlotRules.hotbarSlot(
            self,
            self.getItem(slot),
            original.call(self)
        );
    }
}
