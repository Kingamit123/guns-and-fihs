package org.dih.guns_and_fihs;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.dih.guns_and_fihs.registry.ModEntities;
import org.dih.guns_and_fihs.registry.ModMenuTypes;
import org.dih.guns_and_fihs.screen.GunForgeScreen;

@EventBusSubscriber(modid = "guns_and_fihs", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BULLET.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {

        event.register(ModMenuTypes.GUN_FORGE_MENU.get(), GunForgeScreen::new);


    }
}