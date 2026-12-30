package info.mudbourn.mmscombat.loadout;

import info.mudbourn.mmscombat.net.LoadoutActionPayload;
import info.mudbourn.mmscombat.net.LoadoutMenuPayload;
import info.mudbourn.mmscombat.net.SlotRulePayload;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class LoadoutMenu {

    private LoadoutMenu() {
    }

    public static void register() {
        SlotRules.register();
        Kits.register();

        PayloadTypeRegistry.clientboundPlay().register(
            LoadoutMenuPayload.TYPE,
            LoadoutMenuPayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
            LoadoutActionPayload.TYPE,
            LoadoutActionPayload.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
            SlotRulePayload.TYPE,
            SlotRulePayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
            LoadoutActionPayload.TYPE,
            (payload, context) -> context.server().execute(() -> act(
                context.player(),
                payload
            ))
        );

        ServerPlayNetworking.registerGlobalReceiver(
            SlotRulePayload.TYPE,
            (payload, context) -> context.server().execute(() -> changeRule(
                context.player(),
                payload
            ))
        );
    }

    public static void open(ServerPlayer player) {
        send(
            player,
            true,
            Optional.empty()
        );
    }

    private static void act(ServerPlayer player, LoadoutActionPayload payload) {
        Component message = switch (payload.action()) {
            case SAVE -> Kits.save(player, payload.kit());
            case WEAR -> Kits.wear(player, payload.kit());
            case DELETE -> Kits.delete(player, payload.kit());
        };

        send(
            player,
            false,
            Optional.of(message)
        );
    }

    private static void changeRule(ServerPlayer player, SlotRulePayload payload) {
        if (payload.rule().item().isPresent() && !BuiltInRegistries.ITEM.containsKey(payload.rule().item().get())) {
            return;
        }

        SlotRules.set(
            player,
            payload.slot(),
            payload.rule()
        );
    }

    private static void send(ServerPlayer player, boolean open, Optional<Component> message) {
        ServerPlayNetworking.send(
            player,
            new LoadoutMenuPayload(
                open,
                Kits.of(player),
                message
            )
        );
    }
}
