package info.mudbourn.mmscombat.compat.carryon;

import info.mudbourn.mmscombat.MmsCombat;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

// A small blue bar just above the crosshair filling as the carrier charges a throw of a downed player.
public final class DownedCarryThrowHud implements HudElement {

    private static final Identifier ID = Identifier.fromNamespaceAndPath(MmsCombat.MOD_ID, "throw_charge");
    private static final int WIDTH = 72;
    private static final int HEIGHT = 6;
    private static final int GAP = 10;
    private static final int FRAME = 0xB40A0E26;
    private static final int TRACK = 0xB4181E4A;
    private static final int FILL = 0xDC6EA0E6;

    private static int chargeTicks;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(DownedCarryThrowHud::tick);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, ID, new DownedCarryThrowHud());
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player != null && player.isShiftKeyDown() && DownedCarry.isCarryingDowned(player)) {
            chargeTicks++;
        } else {
            chargeTicks = 0;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (chargeTicks == 0 || client.gui.hud.isHidden()) {
            return;
        }
        float ticks = chargeTicks + tickCounter.getGameTimeDeltaPartialTick(false);
        float progress = Math.min(1.0F, ticks / DownedCarry.FULL_CHARGE_TICKS);
        int left = client.getWindow().getGuiScaledWidth() / 2 - WIDTH / 2;
        int bottom = client.getWindow().getGuiScaledHeight() / 2 - GAP;
        int top = bottom - HEIGHT;
        int filled = Math.round((WIDTH - 2) * progress);
        context.fill(left, top, left + WIDTH, bottom, FRAME);
        context.fill(left + 1, top + 1, left + WIDTH - 1, bottom - 1, TRACK);
        if (filled > 0) {
            context.fill(left + 1, top + 1, left + 1 + filled, bottom - 1, FILL);
        }
    }
}
