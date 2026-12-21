package info.mudbourn.mmscombat.roll;

import info.mudbourn.mmscombat.CombatAdvancements;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.combat_roll.CombatRollMod;
import net.combat_roll.api.event.ServerSideRollEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class RollTuning {

    public static final int ROLL_TICKS = 14;
    public static final float ROLL_INACCURACY = 8.0f;
    public static final float ROLL_STEP_HEIGHT = 1.0f;
    private static final Map<UUID, Long> STARTED_AT = new ConcurrentHashMap<>();
    private static final List<Consumer<ServerPlayer>> START_HOOKS = new CopyOnWriteArrayList<>();

    private RollTuning() {
    }

    public static void register() {
        ServerSideRollEvents.PLAYER_START_ROLLING.register((player, velocity) -> {
            STARTED_AT.put(
                player.getUUID(),
                player.level().getGameTime()
            );

            CombatAdvancements.ROLL.grant(player);

            for (Consumer<ServerPlayer> hook : START_HOOKS) {
                hook.accept(player);
            }
        });
    }

    public static void addStartHook(Consumer<ServerPlayer> hook) {
        START_HOOKS.add(hook);
    }

    public static float exhaustOnRoll() {
        return CombatRollMod.config.exhaust_on_roll;
    }

    public static boolean rolling(Entity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return false;
        }
        Long started = STARTED_AT.get(player.getUUID());
        return started != null && player.level().getGameTime() - started < ROLL_TICKS;
    }
}
