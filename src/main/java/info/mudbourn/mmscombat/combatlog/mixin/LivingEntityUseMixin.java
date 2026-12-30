package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class LivingEntityUseMixin {

    @WrapMethod(method = "updatingUsingItem")
    private void mmsCombat$pvpUseTick(Operation<Void> original) {
        boolean previous = PvpEnchants.enterUse((LivingEntity) (Object) this);

        try {
            original.call();
        } finally {
            PvpEnchants.exit(previous);
        }
    }

    @WrapMethod(method = "releaseUsingItem")
    private void mmsCombat$pvpRelease(Operation<Void> original) {
        boolean previous = PvpEnchants.enterUse((LivingEntity) (Object) this);

        try {
            original.call();
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
