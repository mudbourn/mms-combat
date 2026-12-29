package info.mudbourn.mmscombat.client.magic;

import com.mojang.blaze3d.vertex.PoseStack;

import info.mudbourn.mmscombat.magic.MagicEffects;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import net.spell_engine.api.effect.CustomModelStatusEffect;
import net.spell_engine.api.render.CustomLayers;
import net.spell_engine.api.render.CustomModels;
import net.spell_engine.api.render.LightEmission;

public final class FrozenSolidRenderer implements CustomModelStatusEffect.Renderer {

    private static final RenderType LAYER = CustomLayers.spellEffect(
            LightEmission.RADIATE,
            true);

    private static final Identifier MODEL = MagicEffects.id("spell_effect/frozen_solid");

    @Override
    public void renderEffect(
            long appliedAtWorldTime,
            int amplifier,
            LivingEntity entity,
            float delta,
            PoseStack poses,
            SubmitNodeCollector collector,
            int light) {
        float scale = entity.getScale();

        poses.pushPose();

        poses.translate(
                0,
                0.6,
                0);

        poses.scale(
                scale + 0.25F,
                scale,
                scale + 0.25F);

        CustomModels.render(
                LAYER,
                MODEL,
                poses,
                collector,
                light,
                entity.getId());

        poses.popPose();
    }
}
