package info.mudbourn.mmscombat.magic;

import java.util.Optional;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class MagicEffects {

    public static final String NAMESPACE = "mrpg_lib";

    private static final String DAMAGE_TAKEN = "spell_engine:damage_taken";

    private static final boolean SPELL_POWER = FabricLoader.getInstance().isModLoaded("spell_power");

    public static Holder<MobEffect> SOAKED;
    public static Holder<MobEffect> FROZEN_SOLID;
    public static Holder<MobEffect> FROSTED;
    public static Holder<MobEffect> CARVE;
    public static Holder<MobEffect> WITHERS_CURSE;
    public static Holder<MobEffect> ARCANE_PRECISION;
    public static Holder<MobEffect> ZEPHYRS_SPEED;
    public static Holder<MobEffect> SIRENS_TEAR;
    public static Holder<MobEffect> DUELISTS_FOCUS_OWNER;
    public static Holder<MobEffect> DUELISTS_FOCUS_TARGET;
    public static Holder<MobEffect> DRAGONSLAYERS_FURY;

    private MagicEffects() {
    }

    public static void register() {
        MagicEffectSounds.register();

        // [OPEN] Frost and water.
            MobEffect frozenSolid = SPELL_POWER
                    ? SpellPowerEffects.frozenSolid(
                            MobEffectCategory.HARMFUL,
                            0x3beeff)
                    : new FrozenSolidEffect(
                            MobEffectCategory.HARMFUL,
                            0x3beeff);

            modifier(
                    frozenSolid,
                    "frozen_solid",
                    DAMAGE_TAKEN,
                    0.15F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

            FROZEN_SOLID = add(
                    "frozen_solid",
                    frozenSolid);

            MobEffect frosted = new FrostedEffect(
                    MobEffectCategory.HARMFUL,
                    0x3beeff);

            frosted.addAttributeModifier(
                    Attributes.MOVEMENT_SPEED,
                    id("frosted"),
                    -0.05F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

            FROSTED = add(
                    "frosted",
                    frosted);

            SOAKED = add(
                    "soaked",
                    SPELL_POWER
                            ? SpellPowerEffects.soaked(
                                    MobEffectCategory.HARMFUL,
                                    0x01d9cf)
                            : new SoakedEffect(
                                    MobEffectCategory.HARMFUL,
                                    0x01d9cf));
        // [CLOSE] Frost and water.

        // [OPEN] Curses.
            MobEffect carve = new BasicEffect(
                    MobEffectCategory.HARMFUL,
                    0xdd4e00);

            carve.addAttributeModifier(
                    Attributes.ARMOR,
                    id("carve"),
                    -0.1F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            modifier(
                    carve,
                    "carve",
                    DAMAGE_TAKEN,
                    0.05F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            CARVE = add(
                    "carve",
                    carve);

            MobEffect withersCurse = new WithersCurseEffect(
                    MobEffectCategory.HARMFUL,
                    0x2a1b01);

            modifier(
                    withersCurse,
                    "withers_curse",
                    DAMAGE_TAKEN,
                    0.05F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            WITHERS_CURSE = add(
                    "withers_curse",
                    withersCurse);

            ARCANE_PRECISION = add(
                    "arcane_precision",
                    SPELL_POWER
                            ? SpellPowerEffects.arcanePrecision(MobEffectCategory.HARMFUL)
                            : new BasicEffect(
                                    MobEffectCategory.HARMFUL,
                                    0xff66ff));
        // [CLOSE] Curses.

        // [OPEN] Blessings.
            MobEffect zephyrsSpeed = new BasicEffect(
                    MobEffectCategory.BENEFICIAL,
                    0xd4e3fe);

            modifier(
                    zephyrsSpeed,
                    "zephyrs_speed",
                    "spell_power:critical_chance",
                    0.03F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            zephyrsSpeed.addAttributeModifier(
                    Attributes.MOVEMENT_SPEED,
                    id("zephyrs_speed"),
                    0.05F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            ZEPHYRS_SPEED = add(
                    "zephyrs_speed",
                    zephyrsSpeed);

            SIRENS_TEAR = add(
                    "sirens_tear",
                    new SirensTearEffect(
                            MobEffectCategory.BENEFICIAL,
                            0x7abfff));

            DUELISTS_FOCUS_OWNER = add(
                    "duelists_focus_owner",
                    new BasicEffect(
                            MobEffectCategory.BENEFICIAL,
                            0xcc6600));

            DUELISTS_FOCUS_TARGET = add(
                    "duelists_focus_target",
                    new BasicEffect(
                            MobEffectCategory.HARMFUL,
                            0xcc6600));

            MobEffect dragonslayersFury = new BasicEffect(
                    MobEffectCategory.BENEFICIAL,
                    0x9999ff);

            modifier(
                    dragonslayersFury,
                    "dragonslayers_fury",
                    "spell_power:critical_damage",
                    0.3F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            modifier(
                    dragonslayersFury,
                    "dragonslayers_fury",
                    "critical_strike:damage",
                    0.3F,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

            DRAGONSLAYERS_FURY = add(
                    "dragonslayers_fury",
                    dragonslayersFury);
        // [CLOSE] Blessings.

        if (FabricLoader.getInstance().isModLoaded("spell_engine")) {
            SpellEngineEffects.configure();
        }
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE,
                name);
    }

    private static void modifier(
            MobEffect effect,
            String name,
            String attribute,
            float value,
            AttributeModifier.Operation operation) {
        Optional<Holder.Reference<Attribute>> found = BuiltInRegistries.ATTRIBUTE.get(Identifier.parse(attribute));

        found.ifPresent(holder -> effect.addAttributeModifier(
                holder,
                id(name),
                value,
                operation));
    }

    private static Holder<MobEffect> add(
            String name,
            MobEffect effect) {
        return Registry.registerForHolder(
                BuiltInRegistries.MOB_EFFECT,
                id(name),
                effect);
    }
}
