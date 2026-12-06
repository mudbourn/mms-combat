package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import info.mudbourn.mmscombat.compat.carryon.DownedCarryPose;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Marks render states of a carried downed player and their carrier, moves the carried player onto the carrier's shoulder, and hides them from the carrier in first person.
@Mixin(LivingEntityRenderer.class)
public abstract class DownedCarryStateMixin {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mmsCombat$markDownedCarry(
        LivingEntity entity,
        LivingEntityRenderState state,
        float partialTick,
        CallbackInfo ci
    ) {
        boolean carried = DownedCarry.isCarriedDowned(entity);
        state.setData(DownedCarryPose.CARRIED, carried);
        if (carried && entity.getVehicle() instanceof LivingEntity carrier) {
            DownedCarryPose.place(state, carrier, partialTick);
            Minecraft client = Minecraft.getInstance();
            if (carrier == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) {
                state.isInvisible = true;
                state.nameTag = null;
            }
        }
        state.setData(DownedCarryPose.CARRYING, DownedCarry.isCarryingDowned(entity));
    }
}
