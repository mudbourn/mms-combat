package info.mudbourn.mmscombat.compat.carryon.mixin;

import goetic.mods.absolutrevive.common.EventHandler;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Lets fall damage through AbsolutRevive's damage filter for downed players, so a long enough fall kills them.
@Mixin(value = EventHandler.class, remap = false)
public abstract class DownedCarryFallMixin {

    @Inject(method = "lambda$registerServerEvents$5", at = @At("HEAD"), cancellable = true)
    private static void mmsCombat$allowDownedFall(
        LivingEntity entity,
        DamageSource source,
        float amount,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (source.is(DamageTypeTags.IS_FALL)) {
            cir.setReturnValue(true);
        }
    }
}
