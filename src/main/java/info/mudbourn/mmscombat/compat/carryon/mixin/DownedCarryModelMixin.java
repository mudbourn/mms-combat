package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarryPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tschipp.carryon.client.render.ICarryOnRenderState;
import tschipp.carryon.common.carry.CarryOnData;

// Poses a carried downed player limp and puts the carrier's left arm around them, right arm left free.
@Mixin(PlayerModel.class)
public abstract class DownedCarryModelMixin extends HumanoidModel<AvatarRenderState> {

    protected DownedCarryModelMixin(ModelPart root) {
        super(root);
    }

    // Hides the carry from Carry On's arm pose so the carrier's arms start from the vanilla pose.
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("HEAD"))
    private void mmsCombat$skipCarryOnArms(AvatarRenderState state, CallbackInfo ci) {
        if (state.getDataOrDefault(DownedCarryPose.CARRYING, false) && state instanceof ICarryOnRenderState carry) {
            carry.setCarryOnData(new CarryOnData(new CompoundTag()));
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void mmsCombat$poseDownedCarry(AvatarRenderState state, CallbackInfo ci) {
        if (state.getDataOrDefault(DownedCarryPose.CARRIED, false)) {
            DownedCarryPose.limp(this);
        }
        if (state.getDataOrDefault(DownedCarryPose.CARRYING, false)) {
            DownedCarryPose.holdWaist(this);
        }
    }
}
