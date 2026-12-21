package info.mudbourn.mmscombat;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public enum CombatAdvancements {
    STREAK_3,
    STREAK_5,
    STREAK_10,
    STREAK_CRATE,
    STREAK_ENDED,
    DUMMY_100,
    ROLL,
    CARRY_TO_SAFETY;

    private final Identifier id = Identifier.fromNamespaceAndPath(
        "mms_gameplay",
        "combat/" + name().toLowerCase(Locale.ROOT)
    );

    public void grant(ServerPlayer player) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(this.id);

        if (advancement == null) return;

        PlayerAdvancements advancements = player.getAdvancements();

        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(
                advancement,
                criterion
            );
        }
    }
}
