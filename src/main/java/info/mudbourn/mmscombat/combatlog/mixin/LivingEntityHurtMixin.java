package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.CombatManager;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

// Drops player hits blocked by PvP before any on-hit effect runs, and marks the rest as player-vs-player hits.
@Mixin(LivingEntity.class)
public abstract class LivingEntityHurtMixin {

    @WrapMethod(method = "hurtServer")
    private boolean mmsCombat$pvpHurt(
        ServerLevel level,
        DamageSource source,
        float amount,
        Operation<Boolean> original
    ) {
        if ((Object) this instanceof ServerPlayer victim
            && source.getEntity() instanceof ServerPlayer attacker
            && attacker != victim
            && !CombatManager.get().canPvp(victim, attacker)) {
            return false;
        }
        UUID[] previous = PvpEnchants.enter(source.getEntity(), (LivingEntity) (Object) this);
        try {
            return original.call(level, source, amount);
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
