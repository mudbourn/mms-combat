package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.CarryOnLockout;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tschipp.carryon.common.carry.PickupHandler;

// Refuses Carry On pickups while combat-flagged, and player pickups the carrier is not allowed.
@Mixin(value = PickupHandler.class, remap = false)
public abstract class CarryOnPickupMixin {

    @Inject(method = "canCarryGeneral", at = @At("HEAD"), cancellable = true)
    private static void mmsCombat$blockInCombat(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (CarryOnLockout.locked(player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tryPickupEntity", at = @At("HEAD"), cancellable = true)
    private static void mmsCombat$gatePlayerCarry(
        ServerPlayer player,
        Entity target,
        Function<Entity, Boolean> callback,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!CarryOnLockout.mayCarry(player, target) || !CarryOnLockout.freeOffhand(player, target)) {
            cir.setReturnValue(false);
        }
    }
}
