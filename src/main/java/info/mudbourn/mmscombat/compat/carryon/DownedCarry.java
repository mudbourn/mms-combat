package info.mudbourn.mmscombat.compat.carryon;

import info.mudbourn.mmscombat.CombatAdvancements;
import goetic.mods.absolutrevive.common.damagesystem.PlayerDamageModel;
import goetic.mods.absolutrevive.common.util.CommonUtils;
import info.mudbourn.mmscombat.net.ThrowCarriedPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import tschipp.carryon.common.carry.PlacementHandler;

public final class DownedCarry {

    private static final boolean BETTER_COMBAT = FabricLoader.getInstance().isModLoaded("bettercombat");
    private static final double THROW_FORWARD = 0.9;
    private static final double THROW_UP = 0.25;
    private static final double THROW_AIM_UP = 0.55;
    private static final double THROW_JUMP_UP = 0.2;
    private static final double THROW_MAX_UP = 1.0;
    private static final double SHOULDER_UP = 1.45;
    public static final int FULL_CHARGE_TICKS = 20;
    private static final double MIN_STRENGTH = 0.35;

    private static final Map<UUID, Integer> CHARGE = new HashMap<>();
    private static final Map<UUID, UUID> CARRYING = new HashMap<>();
    private static final Map<UUID, Vec3> PICKED_UP_AT = new HashMap<>();
    private static final double SAFE_DISTANCE = 50.0;

    private DownedCarry() {
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> handResult(player, hand));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> handResult(player, hand));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> handResult(player, hand));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> handResult(player, hand));
        ServerTickEvents.END_SERVER_TICK.register(DownedCarry::tickCharge);
        ServerTickEvents.END_SERVER_TICK.register(DownedCarry::dropRevived);
        PayloadTypeRegistry.serverboundPlay().register(ThrowCarriedPayload.TYPE, ThrowCarriedPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ThrowCarriedPayload.TYPE, (payload, context) ->
            releaseThrow(context.player()));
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
        return carriedDowned(entity) != null;
    }

    public static boolean isTwoHanded(ItemStack stack) {
        return BETTER_COMBAT && !stack.isEmpty() && BetterCombatHands.isTwoHanded(stack);
    }

    public static boolean mayAttack(Player player) {
        return !isTwoHanded(player.getMainHandItem());
    }

    private static Player carriedDowned(Entity entity) {
        if (!(entity instanceof Player)) {
            return null;
        }
        for (Entity passenger : entity.getPassengers()) {
            if (isDowned(passenger)) {
                return (Player) passenger;
            }
        }
        return null;
    }

    private static InteractionResult handResult(Player player, InteractionHand hand) {
        if (!isCarryingDowned(player)) {
            return InteractionResult.PASS;
        }
        if (hand == InteractionHand.OFF_HAND || !mayAttack(player)) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    private static void tickCharge(MinecraftServer server) {
        for (ServerPlayer carrier : server.getPlayerList().getPlayers()) {
            if (carrier.isShiftKeyDown() && isCarryingDowned(carrier)) {
                CHARGE.merge(carrier.getUUID(), 1, Integer::sum);
            } else {
                CHARGE.remove(carrier.getUUID());
            }
        }
    }

    private static void dropRevived(MinecraftServer server) {
        for (ServerPlayer carrier : server.getPlayerList().getPlayers()) {
            UUID was = CARRYING.remove(carrier.getUUID());
            Player victim = carriedDowned(carrier);
            if (victim != null) {
                CARRYING.put(
                    carrier.getUUID(),
                    victim.getUUID()
                );

                creditCarry(carrier);
                continue;
            }

            PICKED_UP_AT.remove(carrier.getUUID());

            if (was == null) {
                continue;
            }
            for (Entity passenger : carrier.getPassengers()) {
                if (passenger.getUUID().equals(was)) {
                    PlacementHandler.placeCarried(carrier);
                    passenger.stopRiding();
                }
            }
        }
    }

    private static void creditCarry(ServerPlayer carrier) {
        Vec3 from = PICKED_UP_AT.computeIfAbsent(
            carrier.getUUID(),
            id -> carrier.position()
        );

        if (carrier.position().distanceTo(from) >= SAFE_DISTANCE) CombatAdvancements.CARRY_TO_SAFETY.grant(carrier);
    }

    private static void releaseThrow(ServerPlayer carrier) {
        Player victim = carriedDowned(carrier);
        Integer charge = CHARGE.remove(carrier.getUUID());
        if (victim == null || charge == null || !carrier.getMainHandItem().isEmpty()) {
            return;
        }
        double charged = Math.min(1.0, charge / (double) FULL_CHARGE_TICKS);
        throwVictim(carrier, victim, MIN_STRENGTH + (1.0 - MIN_STRENGTH) * charged);
    }

    private static void throwVictim(ServerPlayer carrier, Player victim, double strength) {
        Vec3 look = carrier.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
        double up = THROW_UP + Math.max(0.0, look.y) * THROW_AIM_UP;
        if (!carrier.onGround()) {
            up += THROW_JUMP_UP;
        }
        Vec3 velocity = new Vec3(
            flat.x * THROW_FORWARD * strength,
            Mth.clamp(up * strength, 0.0, THROW_MAX_UP),
            flat.z * THROW_FORWARD * strength
        ).add(carrier.getDeltaMovement().multiply(1.0, 0.0, 1.0));
        Vec3 from = carrier.position().add(0.0, SHOULDER_UP, 0.0);
        PlacementHandler.placeCarried(carrier);
        victim.stopRiding();
        victim.teleportTo(from.x, from.y, from.z);
        victim.setDeltaMovement(velocity);
        if (victim instanceof ServerPlayer target) {
            target.connection.send(new ClientboundSetEntityMotionPacket(target));
        }
    }
}
