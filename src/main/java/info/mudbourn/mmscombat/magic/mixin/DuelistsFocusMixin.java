package info.mudbourn.mmscombat.magic.mixin;

import info.mudbourn.mmscombat.magic.MagicEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class DuelistsFocusMixin {

    @ModifyArg(
            method = "hurtServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"),
            index = 2)
    private float mms_combat$duelistsFocus(
            ServerLevel level,
            DamageSource source,
            float amount) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (!(source.getEntity() instanceof LivingEntity attacker)) {
            return amount;
        }

        float result = amount;

        if (self.hasEffect(MagicEffects.DUELISTS_FOCUS_OWNER)
                && !attacker.hasEffect(MagicEffects.DUELISTS_FOCUS_TARGET)) {
            result *= 0.75F;
        }

        if (self.hasEffect(MagicEffects.DUELISTS_FOCUS_TARGET)
                && attacker.hasEffect(MagicEffects.DUELISTS_FOCUS_OWNER)) {
            result *= 1.25F;
        }

        return result;
    }
}
