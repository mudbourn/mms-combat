package info.mudbourn.mmscombat.magic.mixin;

import info.mudbourn.mmscombat.magic.MagicEffects;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class FrostShiverMixin {

    @Inject(
            method = "baseTick",
            at = @At("TAIL"))
    private void mms_combat$shiver(CallbackInfo callback) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (self.hasEffect(MagicEffects.FROSTED)
                || self.hasEffect(MagicEffects.FROZEN_SOLID)) {
            self.isInPowderSnow = true;
        }
    }
}
