package org.dih.guns_and_fihs.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.dih.guns_and_fihs.item.custom.GunItem;
import org.dih.guns_and_fihs.network.ModNetworking;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "guns_and_fihs", value = Dist.CLIENT)
public class ReloadKeyHandler {
    public static final KeyMapping RELOAD_KEY = new KeyMapping("key.guns_and_fihs.reload", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.guns_and_fihs");

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (RELOAD_KEY.consumeClick()) {
            if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof GunItem) {
                PacketDistributor.sendToServer(new ModNetworking.ReloadPayload());
            }
        }
    }
}
