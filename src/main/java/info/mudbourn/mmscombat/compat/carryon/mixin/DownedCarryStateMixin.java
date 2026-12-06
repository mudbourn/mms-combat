package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import info.mudbourn.mmscombat.compat.carryon.DownedCarryPose;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Marks render states of a carried downed player and of the player carrying them.
@Mixin(LivingEntityRenderer.class)
public abstract class DownedCarryStateMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mmsCombat$markDownedCarry(
        LivingEntity entity,
        LivingEntityRenderState state,
        float partialTick,
        CallbackInfo ci
    ) {
        state.setData(DownedCarryPose.CARRIED, DownedCarry.isCarriedDowned(entity));
        state.setData(DownedCarryPose.CARRYING, DownedCarry.isCarryingDowned(entity));
    }
}
