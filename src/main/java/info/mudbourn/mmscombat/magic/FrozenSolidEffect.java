package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class FrozenSolidEffect extends MobEffect {

    public FrozenSolidEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }

    public static void applied(LivingEntity entity) {
        if (entity.is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
            entity.removeEffect(MagicEffects.FROZEN_SOLID);
        }
    }

    public static boolean stays(LivingEntity entity) {
        return !entity.isOnFire() && !entity.isInLava();
    }

    @Override
    public void onEffectStarted(
            LivingEntity entity,
            int amplifier) {
        super.onEffectStarted(
                entity,
                amplifier);

        applied(entity);
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        return stays(entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }
}
