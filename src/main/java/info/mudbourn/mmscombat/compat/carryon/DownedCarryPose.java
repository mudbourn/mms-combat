package info.mudbourn.mmscombat.compat.carryon;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.HumanoidModel;

// Model angles, in radians, for a carried downed player and their carrier.
public final class DownedCarryPose {

    public static final RenderStateDataKey<Boolean> CARRIED = RenderStateDataKey.create(() -> "mms_combat:carried_downed");
    public static final RenderStateDataKey<Boolean> CARRYING = RenderStateDataKey.create(() -> "mms_combat:carrying_downed");

    private static final float HEAD_DROOP = 0.45F;
    private static final float ARM_HANG = 0.1F;
    private static final float ARM_SPLAY = 0.06F;
    private static final float LEG_HANG = 0.05F;
    private static final float LEG_SPLAY = 0.03F;
    private static final float CARRIER_ARM_PITCH = -2.7F;
    private static final float CARRIER_ARM_ROLL = 0.15F;

    private DownedCarryPose() {
    }

    // Head drooping a little, arms and legs hanging nearly straight toward the ground.
    public static void limp(HumanoidModel<?> model) {
        model.head.xRot = HEAD_DROOP;
        model.head.yRot = 0.0F;
        model.head.zRot = 0.0F;
        model.rightArm.xRot = ARM_HANG;
        model.rightArm.yRot = 0.0F;
        model.rightArm.zRot = ARM_SPLAY;
        model.leftArm.xRot = ARM_HANG;
        model.leftArm.yRot = 0.0F;
        model.leftArm.zRot = -ARM_SPLAY;
        model.rightLeg.xRot = LEG_HANG;
        model.rightLeg.yRot = 0.0F;
        model.rightLeg.zRot = LEG_SPLAY;
        model.leftLeg.xRot = LEG_HANG;
        model.leftLeg.yRot = 0.0F;
        model.leftLeg.zRot = -LEG_SPLAY;
    }

    public static void raiseLeftArm(HumanoidModel<?> model) {
        model.leftArm.xRot = CARRIER_ARM_PITCH;
        model.leftArm.yRot = 0.0F;
        model.leftArm.zRot = CARRIER_ARM_ROLL;
    }
}
