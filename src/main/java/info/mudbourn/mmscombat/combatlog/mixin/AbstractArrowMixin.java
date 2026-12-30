package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {

    @WrapMethod(method = "onHitEntity")
    private void mmsCombat$pvpArrowHit(EntityHitResult result, Operation<Void> original) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        boolean previous = PvpEnchants.enterHit(
            arrow.getOwner(),
            result.getEntity()
        );

        try {
            original.call(result);
        } finally {
            PvpEnchants.exit(previous);
        }
    }

    @WrapOperation(
        method = "onHitEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V"
        )
    )
    private void mmsCombat$noFlameInPvp(Entity target, float seconds, Operation<Void> original) {
        if (!PvpEnchants.active()) {
            original.call(
                target,
                seconds
            );
        }
    }
}
