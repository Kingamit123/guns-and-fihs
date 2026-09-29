package org.dih.guns_and_fihs;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.dih.guns_and_fihs.registry.ModMenuTypes;
import org.dih.guns_and_fihs.screen.GunForgeScreen;

@EventBusSubscriber(modid = "guns_and_fihs", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        // Links the menu logic to the visual screen
        event.register(ModMenuTypes.GUN_FORGE_MENU.get(), GunForgeScreen::new);


    }
}