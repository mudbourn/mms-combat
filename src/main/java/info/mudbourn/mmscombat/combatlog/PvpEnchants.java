package info.mudbourn.mmscombat.combatlog;

import info.mudbourn.mmscombat.config.CombatConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class PvpEnchants {

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private PvpEnchants() {
    }

    public static boolean enterHit(Entity attacker, Entity victim) {
        boolean previous = ACTIVE.get();

        if (attacker != null) {
            ACTIVE.set(CombatConfig.get().nerfPvpEnchants
                && attacker instanceof Player
                && victim instanceof Player
                && attacker != victim);
        }

        return previous;
    }

    public static boolean enterUse(Entity user) {
        boolean previous = ACTIVE.get();

        if (CombatConfig.get().nerfPvpEnchants
            && user instanceof ServerPlayer player
            && CombatManager.get().isFighting(player)) {
            ACTIVE.set(true);
        }

        return previous;
    }

    public static void exit(boolean previous) {
        ACTIVE.set(previous);
    }

    public static boolean active() {
        return ACTIVE.get();
    }

    public static ItemEnchantments levels(ItemEnchantments real) {
        return active() ? FairPlayEnchants.restrict(real) : real;
    }
}
