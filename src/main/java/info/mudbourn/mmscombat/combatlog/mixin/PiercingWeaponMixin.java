package info.mudbourn.mmscombat.combatlog.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import info.mudbourn.mmscombat.combatlog.PvpEnchants;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.PiercingWeapon;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PiercingWeapon.class)
public abstract class PiercingWeaponMixin {

    @WrapMethod(method = "attack")
    private void mmsCombat$pvpPierce(
        LivingEntity attacker,
        EquipmentSlot slot,
        Operation<Void> original
    ) {
        boolean previous = PvpEnchants.enterUse(attacker);

        try {
            original.call(
                attacker,
                slot
            );
        } finally {
            PvpEnchants.exit(previous);
        }
    }
}
