package info.mudbourn.mmscombat.compat.carryon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// Render placement and model angles, in radians, for a downed player slung over a carrier's left shoulder.
public final class DownedCarryPose {

    public static final RenderStateDataKey<Boolean> CARRIED = RenderStateDataKey.create(() -> "mms_combat:carried_downed");
    public static final RenderStateDataKey<Boolean> CARRYING = RenderStateDataKey.create(() -> "mms_combat:carrying_downed");

    private static final double SHOULDER_LEFT = 0.3;
    private static final double SHOULDER_UP = 1.45;
    private static final double SHOULDER_FORWARD = 0.0;
    private static final float HIP_HEIGHT = 1.0F;
    private static final float FOLD = 1.8F;
    private static final float LEG_DANGLE = 0.35F;
    private static final float LEG_SPLAY = 0.05F;
    private static final float ARM_DANGLE = -0.1F;
    private static final float ARM_SPLAY = 0.08F;
    private static final float HEAD_DROOP = 0.3F;
    private static final float HOLD_PITCH = -2.32F;
    private static final float HOLD_YAW = -0.75F;
    private static final float HOLD_TWIST = 1.5708F;
    private static final float HOLD_DROP = 6.0F;
    private static final Vector3f HOLD = new Quaternionf()
        .rotationZYX(0.0F, HOLD_YAW, HOLD_PITCH)
        .rotateY(HOLD_TWIST)
        .getEulerAnglesZYX(new Vector3f());

    private DownedCarryPose() {
    }

    // Moves a carried player's render origin to the carrier's left shoulder and turns it to face the carrier's back.
    public static void place(LivingEntityRenderState state, LivingEntity carrier, float partialTick) {
        float yaw = Mth.rotLerp(partialTick, carrier.yBodyRotO, carrier.yBodyRot);
        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        Vec3 base = carrier.getPosition(partialTick);
        state.x = base.x + cos * SHOULDER_LEFT - sin * SHOULDER_FORWARD;
        state.y = base.y + SHOULDER_UP;
        state.z = base.z + sin * SHOULDER_LEFT + cos * SHOULDER_FORWARD;
        state.bodyRot = yaw + 180.0F;
        state.shadowRadius = 0.0F;
    }

    // Turns the body to the given yaw and folds it belly down over the hip, which sits at the render origin.
    public static void fold(PoseStack poseStack, float bodyRot) {
        poseStack.rotate(Axis.YP.rotationDegrees(180.0F - bodyRot));
        poseStack.rotate(Axis.XP.rotation(-FOLD));
        poseStack.translate(0.0F, -HIP_HEIGHT, 0.0F);
    }

    // Limbs hanging toward the ground from the folded body, legs on the carrier's front and head drooping.
    public static void limp(HumanoidModel<?> model) {
        model.head.xRot = HEAD_DROOP;
        model.head.yRot = 0.0F;
        model.head.zRot = 0.0F;
        model.rightArm.xRot = -FOLD + ARM_DANGLE;
        model.rightArm.yRot = 0.0F;
        model.rightArm.zRot = ARM_SPLAY;
        model.leftArm.xRot = -FOLD + ARM_DANGLE;
        model.leftArm.yRot = 0.0F;
        model.leftArm.zRot = -ARM_SPLAY;
        model.rightLeg.xRot = -FOLD + LEG_DANGLE;
        model.rightLeg.yRot = 0.0F;
        model.rightLeg.zRot = LEG_SPLAY;
        model.leftLeg.xRot = -FOLD + LEG_DANGLE;
        model.leftLeg.yRot = 0.0F;
        model.leftLeg.zRot = -LEG_SPLAY;
    }

    // Carrier's left arm reaching forward and out, palm up, under the carried player's torso.
    public static void holdWaist(HumanoidModel<?> model) {
        model.leftArm.xRot = HOLD.x;
        model.leftArm.yRot = HOLD.y;
        model.leftArm.zRot = HOLD.z;
        model.leftArm.y += HOLD_DROP;
    }
}
