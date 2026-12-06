package info.mudbourn.mmscombat.compat.carryon.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import info.mudbourn.mmscombat.compat.carryon.DownedCarryPose;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Folds a carried downed player over the carrier's shoulder in place of the usual body rotation.
@Mixin(AvatarRenderer.class)
public abstract class DownedCarryRotationMixin {

    @Inject(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsCombat$foldCarried(
        AvatarRenderState state,
        PoseStack poseStack,
        float bodyRot,
        float scale,
        CallbackInfo ci
    ) {
        if (state.getDataOrDefault(DownedCarryPose.CARRIED, false)) {
            DownedCarryPose.fold(poseStack, state.bodyRot);
            ci.cancel();
        }
    }
}
