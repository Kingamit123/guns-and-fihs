package org.dih.guns_and_fihs.item.custom;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;


@EventBusSubscriber(modid = "guns_and_fihs", value = Dist.CLIENT)
public class GunClientProxy {

    private static float targetPitch = 0f;
    private static float targetYaw = 0f;
    private static float shakeIntensity = 0f;

    public static void triggerRecoil(float pitch, float yaw, float shake) {

        targetPitch -= pitch;
        targetYaw += (float)((Math.random() - 0.5) * 2.0 * yaw);
        shakeIntensity = shake;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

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

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {

        if (shakeIntensity > 0) {
            float pitchShake = (float)(Math.random() - 0.5) * shakeIntensity * 2.0f;
            float rollShake = (float)(Math.random() - 0.5) * shakeIntensity * 1.5f;

            event.setPitch(event.getPitch() + pitchShake);
            event.setRoll(event.getRoll() + rollShake);
        }
    }
}