package info.mudbourn.mmscombat.compat.carryon.mixin;

import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import info.mudbourn.mmscombat.net.ThrowCarriedPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Turns an empty-hand right click while crouching with a carried downed player into the throw release.
@Mixin(Minecraft.class)
public abstract class DownedCarryThrowMixin {

    @Shadow
    public LocalPlayer player;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void mmsCombat$releaseThrow(CallbackInfo ci) {
        if (player != null
            && player.isShiftKeyDown()
            && player.getMainHandItem().isEmpty()
            && DownedCarry.isCarryingDowned(player)) {
            ClientPlayNetworking.send(ThrowCarriedPayload.INSTANCE);
            ci.cancel();
        }
    }
}
