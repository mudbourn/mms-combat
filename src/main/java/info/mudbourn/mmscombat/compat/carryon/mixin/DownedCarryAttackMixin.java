package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tschipp.carryon.CarryOnCommon;

// Lets a player carrying a downed player attack with a one-handed weapon, never a two-handed one.
@Mixin(value = CarryOnCommon.class, remap = false)
public abstract class DownedCarryAttackMixin {

    @Inject(method = "onAttackedByPlayer", at = @At("HEAD"), cancellable = true)
    private static void mmsCombat$oneHandedOnly(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (DownedCarry.isCarryingDowned(player)) {
            cir.setReturnValue(DownedCarry.mayAttack(player));
        }
    }
}
