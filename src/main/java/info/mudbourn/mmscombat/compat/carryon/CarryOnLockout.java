package info.mudbourn.mmscombat.compat.carryon;

import info.mudbourn.mmscombat.combatlog.CombatManager;
import info.mudbourn.mmstweaks.command.tier.Tier;
import info.mudbourn.mmstweaks.command.tier.Tiers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.common.carry.PlacementHandler;

// Keeps combat-flagged players from carrying anything but downed players, and others from carrying players who are not downed.
public final class CarryOnLockout {

    private CarryOnLockout() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(CarryOnLockout::tick);
    }

    public static boolean locked(ServerPlayer player) {
        return CombatManager.get().isFlagged(player);
    }

    private static final boolean TWEAKS = FabricLoader.getInstance().isModLoaded("mms_tweaks");

    private static final boolean REVIVE = FabricLoader.getInstance().isModLoaded("absolutrevive");

    // Whether the entity is a downed player, false without AbsolutRevive.
    public static boolean downed(Entity entity) {
        return REVIVE && DownedCarry.isDowned(entity);
    }

    // Whether a carrier may pick up this entity: any non-player, a downed player, or anyone for moderators.
    public static boolean mayCarry(ServerPlayer carrier, Entity target) {
        if (!(target instanceof Player) || target.entityTags().contains("ar_downed")) {
            return true;
        }
        if (TWEAKS) {
            return Tiers.effective(carrier).atLeast(Tier.MODERATOR);
        }
        return carrier.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    // Before carrying a downed player, moves the offhand item into the inventory; false and a warning when there is no room.
    public static boolean freeOffhand(ServerPlayer carrier, Entity target) {
        if (!REVIVE || !DownedCarry.isDowned(target) || stowOffhand(carrier)) {
            return true;
        }
        carrier.sendSystemMessage(Component.literal("You have too much on you to carry a person."));
        return false;
    }

    // Moves the offhand item into a free inventory slot; false when there is none.
    private static boolean stowOffhand(ServerPlayer player) {
        ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.isEmpty()) {
            return true;
        }
        int slot = player.getInventory().getFreeSlot();
        if (slot < 0) {
            return false;
        }
        player.getInventory().setItem(slot, offhand);
        player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        return true;
    }

    // Sets down whatever a flagged player was already carrying, unless it is a downed player, and keeps a downed player's carrier offhand empty.
    private static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (locked(player) && CarryOnDataManager.getCarryData(player).isCarrying() && !(REVIVE && DownedCarry.isCarryingDowned(player))) {
                PlacementHandler.placeCarried(player);
            }
            if (REVIVE && DownedCarry.isCarryingDowned(player) && !stowOffhand(player)) {
                player.spawnAtLocation(player.level(), player.getItemBySlot(EquipmentSlot.OFFHAND));
                player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            }
        }
    }
}
