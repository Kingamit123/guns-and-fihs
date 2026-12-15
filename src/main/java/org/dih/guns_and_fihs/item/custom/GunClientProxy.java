package org.dih.guns_and_fihs.item.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.dih.guns_and_fihs.client.ScopeHandler;


@EventBusSubscriber(modid = "guns_and_fihs", value = Dist.CLIENT)
public class GunClientProxy {

    private static float targetPitch = 0f;
    private static float targetYaw = 0f;
    private static float shakeIntensity = 0f;
    // How far the gun is pushed back in the hand: 0 = resting, 1 = full kick
    private static float handKick = 0f;
    private static float previousHandKick = 0f;

    public static void triggerRecoil(float pitch, float yaw, float shake) {

        targetPitch -= pitch;
        targetYaw += (float)((Math.random() - 0.5) * 2.0 * yaw);
        shakeIntensity = shake;
        // Guns with more upward recoil also kick harder in the hand
        handKick = Math.min(1f, handKick + 0.25f + pitch * 0.06f);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        previousHandKick = handKick;
        handKick *= 0.6f;

        // 1. Smoothly pull the crosshair up and sideways over a few frames
        if (Math.abs(targetPitch) > 0.01f || Math.abs(targetYaw) > 0.01f) {
            float pitchStep = targetPitch * 0.3f;
            float yawStep = targetYaw * 0.3f;

            mc.player.setXRot(mc.player.getXRot() + pitchStep);
            mc.player.setYRot(mc.player.getYRot() + yawStep);

            targetPitch -= pitchStep;
            targetYaw -= yawStep;
        }


        if (shakeIntensity > 0) {
            shakeIntensity -= 0.15f;
            if (shakeIntensity < 0) shakeIntensity = 0;
        }
    }

    // Registered for every gun in ClientSetup
    public static final IClientItemExtensions GUN_HANDLING = new IClientItemExtensions() {
        // Other players see the gun held up and aimed, not hanging at the side
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return HumanoidModel.ArmPose.BOW_AND_ARROW;
        }

        // Recoil: moves the first-person gun back and tips it up
        @Override
        public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                               float partialTick, float equipProcess, float swingProcess) {
            if (GunItem.isReloading(stack)) {
                float timeLeft = player.getCooldowns().getCooldownPercent(stack.getItem(), partialTick);
                lowerForReload(poseStack, Mth.sin(timeLeft * Mth.PI));
            }
            float kick = Mth.lerp(partialTick, previousHandKick, handKick);
            poseStack.translate(0f, 0.04f * kick, 0.25f * kick);
            poseStack.mulPose(Axis.XP.rotationDegrees(6f * kick));
            return false; // Let Minecraft apply its normal hand position on top
        }
    };

    // Tips the gun down and back up again. amount: 0 = normal position, 1 = all the way down
    private static void lowerForReload(PoseStack poseStack, float amount) {
        poseStack.translate(0f, -0.25f * amount, 0f);
        poseStack.mulPose(Axis.XP.rotationDegrees(-20f * amount));
        poseStack.mulPose(Axis.ZP.rotationDegrees(15f * amount));
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {

        if (shakeIntensity > 0) {
            // Zooming in makes shaking look bigger, so shake less while scoped
            float shake = shakeIntensity / ScopeHandler.getZoom();
            float pitchShake = (float)(Math.random() - 0.5) * shake * 2.0f;
            float rollShake = (float)(Math.random() - 0.5) * shake * 1.5f;

            event.setPitch(event.getPitch() + pitchShake);
            event.setRoll(event.getRoll() + rollShake);
        }
    }
}