package info.mudbourn.mmscombat.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellSchool;
import net.spell_power.api.SpellSchools;
import net.spell_power.api.statuseffects.VulnerabilityEffect;

public final class VulnerableSoakedEffect extends MobEffect implements VulnerabilityEffect {

    public VulnerableSoakedEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }

    @Override
    public SpellPower.Vulnerability getVulnerability(
            SpellSchool school,
            int amplifier) {
        if (school == SpellSchools.LIGHTNING) {
            return new SpellPower.Vulnerability(
                    0.15F,
                    0.1F,
                    0).multiply(amplifier + 1);
        }

        if (school == SpellSchools.FROST) {
            return new SpellPower.Vulnerability(
                    0.15F,
                    0,
                    0.3F).multiply(amplifier + 1);
        }

        return SpellPower.Vulnerability.none;
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        return SoakedEffect.stays(
                level,
                entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }
}
