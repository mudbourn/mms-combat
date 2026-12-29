package info.mudbourn.mmscombat.magic;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import net.spell_power.api.SpellPower;
import net.spell_power.api.SpellSchools;
import net.spell_power.api.statuseffects.SpellVulnerabilityStatusEffect;

public final class SpellPowerEffects {

    private SpellPowerEffects() {
    }

    public static MobEffect frozenSolid(
            MobEffectCategory category,
            int color) {
        return new VulnerableFrozenSolidEffect(
                category,
                color).setVulnerability(
                        SpellSchools.FROST,
                        new SpellPower.Vulnerability(
                                0,
                                0.1F,
                                0.2F));
    }

    public static MobEffect soaked(
            MobEffectCategory category,
            int color) {
        return new VulnerableSoakedEffect(
                category,
                color);
    }

    public static MobEffect arcanePrecision(MobEffectCategory category) {
        return new SpellVulnerabilityStatusEffect(
                category,
                SpellSchools.ARCANE.color).setVulnerability(
                        SpellSchools.ARCANE,
                        new SpellPower.Vulnerability(
                                0.025F,
                                0.05F,
                                0.1F));
    }
}
