package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarryPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Poses a carried downed player limp and raises the carrier's left arm.
@Mixin(PlayerModel.class)
public abstract class DownedCarryModelMixin extends HumanoidModel<AvatarRenderState> {

    protected DownedCarryModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void mmsCombat$poseDownedCarry(AvatarRenderState state, CallbackInfo ci) {
        if (state.getDataOrDefault(DownedCarryPose.CARRIED, false)) {
            DownedCarryPose.limp(this);
        }
        if (state.getDataOrDefault(DownedCarryPose.CARRYING, false)) {
            DownedCarryPose.raiseLeftArm(this);
        }
    }
}
