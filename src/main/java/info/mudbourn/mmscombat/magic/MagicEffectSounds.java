package info.mudbourn.mmscombat.magic;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class MagicEffectSounds {

    public static final SoundEvent SOAKED_EXTINGUISH = register("soaked_extinguish");

    private MagicEffectSounds() {
    }

    public static void register() {
    }

    private static SoundEvent register(String name) {
        Identifier id = MagicEffects.id(name);

        return Registry.register(
                BuiltInRegistries.SOUND_EVENT,
                id,
                SoundEvent.createVariableRangeEvent(id));
    }
}
