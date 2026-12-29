package info.mudbourn.mmscombat.client.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import net.spell_engine.api.effect.CustomModelStatusEffect;
import net.spell_engine.api.render.CustomLayers;
import net.spell_engine.api.render.CustomModels;
import net.spell_engine.api.render.LightEmission;

public final class DuelistsFocusRenderer implements CustomModelStatusEffect.Renderer {

    private static final RenderType LAYER = CustomLayers.spellEffect(
            LightEmission.RADIATE,
            false);

    private static final float ORBIT_RADIUS = 0.75F;
    private static final float DEGREES_PER_TICK = 2.25F;
    private static final float SCALE = 0.5F;

    private final Identifier model;

    public DuelistsFocusRenderer(Identifier model) {
        this.model = model;
    }

    @Override
    public void renderEffect(
            long appliedAtWorldTime,
            int amplifier,
            LivingEntity entity,
            float delta,
            PoseStack poses,
            SubmitNodeCollector collector,
            int light) {
        float base = (entity.level().getGameTime() + delta) * DEGREES_PER_TICK;
        float radius = ORBIT_RADIUS * entity.getAgeScale();

        poses.pushPose();

        for (int i = 0; i < 3; i++) {
            poses.pushPose();

            poses.rotateDegrees(
                    Axis.YP,
                    base + i * 120.0F);

            poses.translate(
                    0,
                    entity.getBbHeight() / 2.0F,
                    -radius);

            poses.rotateDegrees(
                    Axis.XP,
                    90);

            poses.scale(
                    SCALE,
                    SCALE,
                    SCALE);

            CustomModels.render(
                    LAYER,
                    model,
                    poses,
                    collector,
                    light,
                    entity.getId() + i);

            poses.popPose();
        }

        poses.popPose();
    }
}
