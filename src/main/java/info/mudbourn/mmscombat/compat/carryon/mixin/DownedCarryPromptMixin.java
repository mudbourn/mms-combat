package info.mudbourn.mmscombat.compat.carryon.mixin;

import goetic.mods.absolutrevive.client.ClientEventHandler;
import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Hides the rescue prompt while carrying a downed player, and for a target that is being carried.
@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class DownedCarryPromptMixin {

    @Inject(method = "findInteractionPrompt", at = @At("RETURN"), cancellable = true)
    private static void mmsCombat$hideCarriedPrompt(Minecraft client, CallbackInfoReturnable<Object> cir) {
        Object prompt = cir.getReturnValue();
        if (prompt == null || client.player == null || client.level == null) {
            return;
        }
        if (DownedCarry.isCarryingDowned(client.player)) {
            cir.setReturnValue(null);
            return;
        }
        Entity target = client.level.getEntity(mmsCombat$targetId(prompt));
        if (target != null && DownedCarry.isCarriedDowned(target)) {
            cir.setReturnValue(null);
        }
    }

    private static int mmsCombat$targetId(Object prompt) {
        try {
            Method targetId = prompt.getClass().getDeclaredMethod("targetId");
            targetId.setAccessible(true);
            return (int) targetId.invoke(prompt);
        } catch (ReflectiveOperationException e) {
            return -1;
        }
    }
}
