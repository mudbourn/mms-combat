package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeUseMixin {

    @WrapMethod(method = "useItem")
    private InteractionResult mmsCombat$pvpUse(
        ServerPlayer player,
        Level level,
        ItemStack stack,
        InteractionHand hand,
        Operation<InteractionResult> original
    ) {
        boolean previous = PvpEnchants.enterUse(player);

        try {
            return original.call(
                player,
                level,
                stack,
                hand
            );
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
