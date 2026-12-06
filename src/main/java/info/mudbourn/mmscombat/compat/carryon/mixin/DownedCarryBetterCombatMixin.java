package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.client.AttackInteractor;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Stops a Better Combat two-handed swing while the local player carries a downed player.
@Mixin(value = AttackInteractor.class, remap = false)
public abstract class DownedCarryBetterCombatMixin {

    @Inject(method = "startUpswing", at = @At("HEAD"), cancellable = true)
    private void mmsCombat$noTwoHandedSwing(WeaponAttributes attributes, CallbackInfo ci) {
        if (attributes != null
            && attributes.isTwoHanded()
            && DownedCarry.isCarryingDowned(Minecraft.getInstance().player)) {
            ci.cancel();
        }
    }
}
