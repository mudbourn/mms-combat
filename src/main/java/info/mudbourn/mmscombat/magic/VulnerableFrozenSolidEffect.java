package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import net.spell_power.api.statuseffects.SpellVulnerabilityStatusEffect;

public final class VulnerableFrozenSolidEffect extends SpellVulnerabilityStatusEffect {

    public VulnerableFrozenSolidEffect(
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

        FrozenSolidEffect.applied(entity);
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        return FrozenSolidEffect.stays(entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }
}
