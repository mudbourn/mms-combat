package info.mudbourn.mmscombat.client.magic;

import info.mudbourn.mmscombat.magic.MagicEffects;
import info.mudbourn.mmsweapons.magic.MoreSpellParticles;

import net.fabricmc.loader.api.FabricLoader;

import net.spell_engine.api.effect.CustomModelStatusEffect;
import net.spell_engine.api.effect.CustomParticleStatusEffect;
import net.spell_engine.api.render.BuffParticleSpawner;
import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroupBuilder;
import net.spell_engine.client.util.Color;
import net.spell_engine.fx.ParticleHelper;
import net.spell_engine.fx.SpellEngineParticles;

public final class MagicEffectsClient {

    private MagicEffectsClient() {
    }

    public static void register() {
        CustomModelStatusEffect.register(
                MagicEffects.DUELISTS_FOCUS_OWNER.value(),
                new DuelistsFocusRenderer(MagicEffects.id("spell_effect/duelists_focus_owner")));

        CustomModelStatusEffect.register(
                MagicEffects.DUELISTS_FOCUS_TARGET.value(),
                new DuelistsFocusRenderer(MagicEffects.id("spell_effect/duelists_focus_target")));

        CustomModelStatusEffect.register(
                MagicEffects.FROZEN_SOLID.value(),
                new FrozenSolidRenderer());

        CustomParticleStatusEffect.register(
                MagicEffects.FROSTED.value(),
                spawner(ParticleGroupBuilder.magic(
                                SpellEngineParticles.magic_frost,
                                ParticleGroup.Motion.BURST,
                                Color.FROST)
                        .batch(batch -> batch
                                .shape(ParticleGroup.Shape.CONE)
                                .count(10)
                                .speed(
                                        0.2F,
                                        0.8F))));

        if (FabricLoader.getInstance().isModLoaded("spell_power")) {
            CustomParticleStatusEffect.register(
                    MagicEffects.SOAKED.value(),
                    spawner(ParticleGroupBuilder.of(MoreSpellParticles.SPLASH)
                            .batch(batch -> batch
                                    .shape(ParticleGroup.Shape.SPHERE)
                                    .count(20)
                                    .speed(
                                            0.1F,
                                            0.3F))));
        }

        var sparks = BuffParticleSpawner.defaultBatch(
                SpellEngineParticles.magic_spark.id().toString(),
                4,
                Color.from(0x83f4e6).toRGBA());

        sparks.batch.extent(0.5F);

        CustomParticleStatusEffect.register(
                MagicEffects.SIRENS_TEAR.value(),
                new BuffParticleSpawner(sparks)
                        .invertFrequency()
                        .withFrequency(20)
                        .scaleWithAmplifier(false));
    }

    private static CustomParticleStatusEffect.Spawner spawner(ParticleGroup particles) {
        return (entity, amplifier) -> ParticleHelper.play(
                entity.level(),
                entity,
                particles.copy());
    }
}
