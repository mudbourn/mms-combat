package info.mudbourn.mmscombat.client;

import info.mudbourn.mmscombat.client.magic.MagicEffectsClient;
import info.mudbourn.mmscombat.client.hud.CombatHudRenderer;
import info.mudbourn.mmscombat.client.hud.CombatHudState;
import info.mudbourn.mmscombat.client.render.KillstreakCrateRenderer;
import info.mudbourn.mmscombat.client.screen.LoadoutMenuScreen;
import info.mudbourn.mmscombat.compat.carryon.DownedCarryThrowHud;
import info.mudbourn.mmscombat.net.CombatStatePayload;
import info.mudbourn.mmscombat.net.LoadoutMenuPayload;
import info.mudbourn.mmscombat.registry.MmsCombatRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;

public class MmsCombatClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CombatStatePayload.TYPE, (payload, context) ->
            context.client().execute(() -> CombatHudState.update(
                payload.inCombat(),
                payload.secondsLeft(),
                payload.streak(),
                payload.decaySeconds())));

        ClientPlayNetworking.registerGlobalReceiver(
            LoadoutMenuPayload.TYPE,
            (payload, context) -> context.client().execute(() -> LoadoutMenuScreen.receive(
                context.client(),
                payload
            ))
        );

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            CombatHudRenderer.ID,
            new CombatHudRenderer());
        if (FabricLoader.getInstance().isModLoaded("carryon") && FabricLoader.getInstance().isModLoaded("absolutrevive")) {
            DownedCarryThrowHud.register();
        }

        if (FabricLoader.getInstance().isModLoaded("spell_engine")) {
            MagicEffectsClient.register();
        }

        EntityRendererRegistry.register(MmsCombatRegistries.KILLSTREAK_CRATE, KillstreakCrateRenderer::new);
    }
}
