package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class WithersCurseEffect extends MobEffect {

    public WithersCurseEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        int harmful = (int) entity.getActiveEffects().stream()
                .filter(instance -> !instance.getEffect().equals(MagicEffects.WITHERS_CURSE))
                .filter(instance -> !instance.getEffect().value().isBeneficial())
                .count();

        MobEffectInstance curse = entity.getEffect(MagicEffects.WITHERS_CURSE);

        if (curse != null && amplifier < harmful) {
            entity.addEffect(new MobEffectInstance(
                    MagicEffects.WITHERS_CURSE,
                    curse.getDuration() + 40,
                    harmful,
                    false,
                    false,
                    true));
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }
}
