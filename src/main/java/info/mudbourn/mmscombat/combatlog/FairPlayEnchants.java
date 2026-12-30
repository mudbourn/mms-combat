package info.mudbourn.mmscombat.combatlog;

import info.mudbourn.mmscombat.MmsCombat;
import info.mudbourn.mmscombat.config.CombatConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.AllOf;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.Ignite;

public final class FairPlayEnchants {

    private static final TagKey<Enchantment> FREE_IN_PVP = tag("free_in_pvp");
    private static final TagKey<Enchantment> OFF_IN_PVP = tag("off_in_pvp");
    private static final TagKey<Enchantment> FIRST_LEVEL_IN_PVP = tag("first_level_in_pvp");

    private FairPlayEnchants() {
    }

    private static TagKey<Enchantment> tag(String path) {
        return TagKey.create(
            Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(
                MmsCombat.MOD_ID,
                path
            )
        );
    }

    public static ItemEnchantments restrict(ItemEnchantments enchantments) {
        if (enchantments.keySet().stream().noneMatch(enchantment -> restricted(enchantments, enchantment))) {
            return enchantments;
        }

        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(enchantments);

        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            mutable.set(
                enchantment,
                Math.min(
                    limit(enchantment),
                    enchantments.getLevel(enchantment)
                )
            );
        }

        return mutable.toImmutable();
    }

    private static boolean restricted(ItemEnchantments enchantments, Holder<Enchantment> enchantment) {
        return limit(enchantment) < enchantments.getLevel(enchantment);
    }

    public static int limit(Holder<Enchantment> enchantment) {
        if (enchantment.is(FREE_IN_PVP)) {
            return Integer.MAX_VALUE;
        }

        if (enchantment.is(OFF_IN_PVP) || afflicts(enchantment.value())) {
            return 0;
        }

        return enchantment.is(FIRST_LEVEL_IN_PVP) ? 1 : Integer.MAX_VALUE;
    }

    public static ItemStack logoutCopy(ItemStack stack) {
        ItemStack copy = stack.copy();

        ItemEnchantments enchantments = copy.get(DataComponents.ENCHANTMENTS);

        if (enchantments != null && CombatConfig.get().nerfLogoutGear) {
            copy.set(
                DataComponents.ENCHANTMENTS,
                restrict(enchantments)
            );
        }

        return copy;
    }

    private static boolean afflicts(Enchantment enchantment) {
        boolean onHit = enchantment.getEffects(EnchantmentEffectComponents.POST_ATTACK)
            .stream()
            .anyMatch(effect -> effect.enchanted() != effect.affected() && afflicts(effect.effect()));

        return onHit || enchantment.getEffects(EnchantmentEffectComponents.PROJECTILE_SPAWNED)
            .stream()
            .anyMatch(effect -> afflicts(effect.effect()));
    }

    private static boolean afflicts(EnchantmentEntityEffect effect) {
        return switch (effect) {
            case Ignite ignite -> true;
            case ApplyMobEffect apply -> apply.toApply()
                .stream()
                .anyMatch(mobEffect -> mobEffect.value().getCategory() == MobEffectCategory.HARMFUL);
            case AllOf.EntityEffects all -> all.effects()
                .stream()
                .anyMatch(FairPlayEnchants::afflicts);
            default -> false;
        };
    }
}
