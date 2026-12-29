package info.mudbourn.mmscombat.magic;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class BasicEffect extends MobEffect {

    public BasicEffect(
            MobEffectCategory category,
            int color) {
        super(
                category,
                color);
    }
}
