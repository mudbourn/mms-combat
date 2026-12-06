package info.mudbourn.mmscombat.compat.carryon.mixin;

import goetic.mods.absolutrevive.common.damagesystem.PlayerDamageModel;
import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Slows a downed player's bleed-out countdown while they are carried.
@Mixin(value = PlayerDamageModel.class, remap = false)
public abstract class DownedCarryBleedMixin {

    @Unique
    private static final float CARRIED_SLOWDOWN = 0.35F;

    @Shadow
    private int unconsciousTicks;

    @Unique
    private float mmsCombat$heldBack;

    @Inject(method = "tick", at = @At("HEAD"))
    private void mmsCombat$slowCarriedBleed(Level level, Player player, CallbackInfo ci) {
        if (unconsciousTicks <= 1 || !DownedCarry.isCarriedDowned(player)) {
            return;
        }
        mmsCombat$heldBack += CARRIED_SLOWDOWN;
        if (mmsCombat$heldBack >= 1.0F) {
            mmsCombat$heldBack -= 1.0F;
            unconsciousTicks++;
        }
    }
}
