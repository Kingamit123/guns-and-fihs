package org.dih.guns_and_fihs.secret;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.dih.guns_and_fihs.network.ModNetworking;

@EventBusSubscriber(modid = "guns_and_fihs")
public class SecretEvents {

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetworking.sendSecretStatus(player);
        }
    }
}
