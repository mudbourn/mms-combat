package info.mudbourn.mmscombat;

import info.mudbourn.mmscombat.roll.RollTuning;
import info.mudbourn.mmscombat.compat.carryon.CarryOnLockout;
import info.mudbourn.mmscombat.compat.carryon.DownedCarry;
import info.mudbourn.mmscombat.combatlog.CombatManager;
import info.mudbourn.mmscombat.combatlog.LoadoutChoices;
import info.mudbourn.mmscombat.config.CombatConfig;
import info.mudbourn.mmscombat.killstreak.Perishable;
import info.mudbourn.mmscombat.killstreak.RewardPool;
import info.mudbourn.mmscombat.killstreak.StreakManager;
import info.mudbourn.mmscombat.command.MmsCombatCommands;
import info.mudbourn.mmscombat.magic.MagicEffects;
import info.mudbourn.mmscombat.net.CombatStatePayload;
import info.mudbourn.mmscombat.net.LoadoutChoicePayload;
import info.mudbourn.mmscombat.net.LoadoutPromptPayload;
import info.mudbourn.mmscombat.dummy.TrainingDummy;
import info.mudbourn.mmscombat.registry.MmsCombatRegistries;
import info.mudbourn.mmscombat.zone.ZoneStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Wires the subsystems: combat logging, combat zones, the HUD payload, and killstreak rewards.
public class MmsCombat implements ModInitializer {
    public static final String MOD_ID = "mms_combat";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CombatConfig.load();
        MmsCombatRegistries.register();
        TrainingDummy.register();
        MagicEffects.register();
        if (FabricLoader.getInstance().isModLoaded("combat_roll")) {
            RollTuning.register();
        }
        if (FabricLoader.getInstance().isModLoaded("carryon")) {
            CarryOnLockout.register();
            if (FabricLoader.getInstance().isModLoaded("absolutrevive")) {
                DownedCarry.register();
            }
        }
        PayloadTypeRegistry.clientboundPlay().register(CombatStatePayload.TYPE, CombatStatePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LoadoutPromptPayload.TYPE, LoadoutPromptPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(LoadoutChoicePayload.TYPE, LoadoutChoicePayload.CODEC);
        LoadoutChoices.register();
        CombatManager.register();
        StreakManager.register();
        Perishable.register();
        RewardPool.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            MmsCombatCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTED.register(ZoneStore::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ZoneStore.save());

        LOG.info("MMS Combat loaded");
    }
}
