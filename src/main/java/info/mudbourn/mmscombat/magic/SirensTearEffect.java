package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class SirensTearEffect extends MobEffect {

    public SirensTearEffect(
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
        float health = entity.getHealth() / entity.getMaxHealth();
        float share = health < 0.05F
                ? 0.05F
                : 0.05F * (1.0F - health);

        entity.heal(entity.getMaxHealth() * share);

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return duration % 20 == 0;
    }
}
