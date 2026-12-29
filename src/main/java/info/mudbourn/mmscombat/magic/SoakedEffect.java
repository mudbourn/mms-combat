package info.mudbourn.mmscombat.magic;

import info.mudbourn.mmsweapons.magic.MoreSpellParticles;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class SoakedEffect extends MobEffect {

    public SoakedEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }

    public static boolean stays(
            ServerLevel level,
            LivingEntity entity) {
        boolean burning = entity.isOnFire();

        if (!burning && !entity.isInLava()) {
            return true;
        }

        steam(
                level,
                entity);

        level.playSound(
                null,
                entity.blockPosition(),
                MagicEffectSounds.SOAKED_EXTINGUISH,
                SoundSource.NEUTRAL,
                2.0F,
                1.0F);

        if (burning) {
            entity.clearFire();
        }

        return false;
    }

    @Override
    public boolean applyEffectTick(
            ServerLevel level,
            LivingEntity entity,
            int amplifier) {
        return stays(
                level,
                entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(
            int duration,
            int amplifier) {
        return true;
    }

    private static void steam(
            ServerLevel level,
            LivingEntity entity) {
        ParticleOptions mist = FabricLoader.getInstance().isModLoaded("spell_engine") && FabricLoader.getInstance().isModLoaded("spell_power")
                ? MoreSpellParticles.WATER_MIST.type()
                : ParticleTypes.CLOUD;

        send(
                level,
                entity,
                mist);

        send(
                level,
                entity,
                ParticleTypes.LARGE_SMOKE);
    }

    private static void send(
            ServerLevel level,
            LivingEntity entity,
            ParticleOptions particle) {
        level.sendParticles(
                particle,
                entity.getX(),
                entity.getY(0.5),
                entity.getZ(),
                8,
                0.4,
                0.5,
                0.4,
                0.05);
    }
}
