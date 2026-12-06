package info.mudbourn.mmscombat.compat.carryon;

import goetic.mods.absolutrevive.common.damagesystem.PlayerDamageModel;
import goetic.mods.absolutrevive.common.util.CommonUtils;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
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

// A player carrying a downed player with Carry On: the carried player is a passenger of the carrier.
public final class DownedCarry {

    private static final boolean BETTER_COMBAT = FabricLoader.getInstance().isModLoaded("bettercombat");
    private static final double THROW_FORWARD = 0.7;
    private static final double THROW_UP = 0.25;
    private static final double THROW_AIM_UP = 0.55;
    private static final double THROW_JUMP_UP = 0.2;
    private static final double THROW_MAX_UP = 1.0;
    private static final double SHOULDER_UP = 1.45;

    private static final Set<UUID> ARMED = new HashSet<>();

    private DownedCarry() {
    }

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> handResult(player, hand));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> handResult(player, hand));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> handResult(player, hand));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> handResult(player, hand));
        ServerTickEvents.END_SERVER_TICK.register(DownedCarry::tickThrows);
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

    // Whether a player carrying a downed player may attack with the item in their main hand.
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

    // Refuses the offhand, and a two-handed main hand, while carrying a downed player.
    private static InteractionResult handResult(Player player, InteractionHand hand) {
        if (!isCarryingDowned(player)) {
            return InteractionResult.PASS;
        }
        if (hand == InteractionHand.OFF_HAND || !mayAttack(player)) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    // Throws the carried player on a fresh crouch, armed once the carrier has stood up after the pickup.
    private static void tickThrows(MinecraftServer server) {
        for (ServerPlayer carrier : server.getPlayerList().getPlayers()) {
            Player victim = carriedDowned(carrier);
            if (victim == null) {
                ARMED.remove(carrier.getUUID());
            } else if (!carrier.isShiftKeyDown()) {
                ARMED.add(carrier.getUUID());
            } else if (ARMED.remove(carrier.getUUID())) {
                throwVictim(carrier, victim);
            }
        }
    }

    private static void throwVictim(ServerPlayer carrier, Player victim) {
        Vec3 look = carrier.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
        double up = THROW_UP + Math.max(0.0, look.y) * THROW_AIM_UP;
        if (!carrier.onGround()) {
            up += THROW_JUMP_UP;
        }
        Vec3 velocity = new Vec3(
            flat.x * THROW_FORWARD,
            Mth.clamp(up, 0.0, THROW_MAX_UP),
            flat.z * THROW_FORWARD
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
