package info.mudbourn.mmscombat.compat.carryon.mixin;

import goetic.mods.absolutrevive.common.EventHandler;
import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Hides carried downed players from rescuers, so no one can revive them and any rescue in progress resets.
@Mixin(value = EventHandler.class, remap = false)
public abstract class DownedCarryReviveMixin {

    @Shadow
    private static Player findClosestRescueTarget(Player rescuer) {
        throw new AssertionError();
    }

    @Redirect(
        method = {"tickRescueProgress", "attemptImmediateRescue"},
        at = @At(
            value = "INVOKE",
            target = "Lgoetic/mods/absolutrevive/common/EventHandler;findClosestRescueTarget(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/entity/player/Player;"
        )
    )
    private static Player mmsCombat$skipCarried(Player rescuer) {
        Player target = findClosestRescueTarget(rescuer);
        return target == null || DownedCarry.isCarriedDowned(target) ? null : target;
    }
}
