package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerAttackMixin {

    @WrapMethod(method = "attack")
    private void mmsCombat$pvpAttack(Entity target, Operation<Void> original) {
        boolean previous = PvpEnchants.enterHit(
            (Player) (Object) this,
            target
        );

        try {
            original.call(target);
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
