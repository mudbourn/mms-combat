package info.mudbourn.mmscombat.magic;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

import net.spell_engine.api.effect.ActionImpairing;
import net.spell_engine.api.effect.EntityActionsAllowed;
import net.spell_engine.api.effect.RemoveOnHit;
import net.spell_engine.api.effect.Synchronized;

public final class SpellEngineEffects {

    private static final EntityActionsAllowed FROZEN = new EntityActionsAllowed(
            false,
            false,
            new EntityActionsAllowed.PlayersAllowed(
                    false,
                    false,
                    false),
            new EntityActionsAllowed.MobsAllowed(false),
            EntityActionsAllowed.SemanticType.NONE);

    private SpellEngineEffects() {
    }

    public static void configure() {
        List<Holder<MobEffect>> effects = List.of(
                MagicEffects.SOAKED,
                MagicEffects.FROZEN_SOLID,
                MagicEffects.FROSTED,
                MagicEffects.CARVE,
                MagicEffects.WITHERS_CURSE,
                MagicEffects.ARCANE_PRECISION,
                MagicEffects.ZEPHYRS_SPEED,
                MagicEffects.SIRENS_TEAR,
                MagicEffects.DUELISTS_FOCUS_OWNER,
                MagicEffects.DUELISTS_FOCUS_TARGET,
                MagicEffects.DRAGONSLAYERS_FURY);

        for (Holder<MobEffect> effect : effects) {
            Synchronized.configure(
                    effect.value(),
                    true);
        }

        RemoveOnHit.configure(
                MagicEffects.FROZEN_SOLID.value(),
                RemoveOnHit.Trigger.DIRECT_HIT,
                1,
                1);

        ActionImpairing.configure(
                MagicEffects.FROZEN_SOLID.value(),
                FROZEN);
    }
}
