package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class FrostedEffect extends MobEffect {

    private static final int FREEZE_AMPLIFIER = 4;

    public FrostedEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }

    @Override
    public void onEffectStarted(
            LivingEntity entity,
            int amplifier) {
        super.onEffectStarted(
                entity,
                amplifier);

        if (entity.is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)
                || entity.hasEffect(MagicEffects.FROZEN_SOLID)) {
            entity.removeEffect(MagicEffects.FROSTED);

            return;
        }

        if (amplifier == FREEZE_AMPLIFIER) {
            entity.addEffect(new MobEffectInstance(
                    MagicEffects.FROZEN_SOLID,
                    100,
                    0,
                    false,
                    false,
                    true));

            entity.removeEffect(MagicEffects.FROSTED);
        }
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        return !entity.isOnFire() && !entity.isInLava();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }
}
