package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Keeps a downed player in the standing pose next to walls, so they lie down instead of crouching.
@Mixin(Player.class)
public abstract class DownedCarryStandMixin {

    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void mmsCombat$stayLying(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (DownedCarry.isDowned(player) && !player.isPassenger()) {
            player.setPose(Pose.STANDING);
            ci.cancel();
        }
    }
}
