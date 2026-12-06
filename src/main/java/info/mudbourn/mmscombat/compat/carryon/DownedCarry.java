package info.mudbourn.mmscombat.compat.carryon;

import goetic.mods.absolutrevive.common.damagesystem.PlayerDamageModel;
import goetic.mods.absolutrevive.common.util.CommonUtils;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// A player carrying a downed player with Carry On: the carried player is a passenger of the carrier.
public final class DownedCarry {

    private DownedCarry() {
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> offhandResult(player, hand));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> offhandResult(player, hand));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> offhandResult(player, hand));
    }

    public static boolean isDowned(Entity entity) {
        return entity instanceof Player player
            && CommonUtils.getExistingDamageModel(player) instanceof PlayerDamageModel model
            && model.isUnconscious();
    }

    public static boolean isCarriedDowned(Entity entity) {
        return isDowned(entity) && entity.getVehicle() instanceof Player;
    }

    public static boolean isCarryingDowned(Entity entity) {
        if (!(entity instanceof Player)) {
            return false;
        }
        for (Entity passenger : entity.getPassengers()) {
            if (isDowned(passenger)) {
                return true;
            }
        }
        return false;
    }

    // Refuses offhand use while carrying a downed player.
    private static InteractionResult offhandResult(Player player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND && isCarryingDowned(player)) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }
}
