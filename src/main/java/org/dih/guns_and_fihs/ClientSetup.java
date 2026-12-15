package org.dih.guns_and_fihs;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.dih.guns_and_fihs.client.AmmoHud;
import org.dih.guns_and_fihs.client.ReloadKeyHandler;
import org.dih.guns_and_fihs.client.ScopeHandler;
import org.dih.guns_and_fihs.item.ModItem;
import org.dih.guns_and_fihs.item.custom.GunClientProxy;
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
    public static void registerGunRecoil(RegisterClientExtensionsEvent event) {
        event.registerItem(GunClientProxy.GUN_HANDLING,
                ModItem.GUN.get(), ModItem.PISTOL.get(),
                ModItem.SNIPER.get(), ModItem.REALGUN.get(), ModItem.COOLASSGUN.get(), ModItem.MINIGUN.get());
    }

    // Tells minigun.json which barrel position to show, so the barrels spin while it is in use
    @SubscribeEvent
    public static void registerMinigunSpin(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModItem.MINIGUN.get(),
                ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "spin"),
                (stack, level, entity, seed) -> {
                    if (entity == null || !entity.isUsingItem() || !entity.getUseItem().is(stack.getItem())) {
                        return 0f;
                    }
                    return (1 + entity.getTicksUsingItem() % 3) / 3f;
                }));
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ScopeHandler.SCOPE_KEY);
        event.register(ReloadKeyHandler.RELOAD_KEY);
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
                ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "scope"), ScopeHandler::renderScope);
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "ammo"), AmmoHud::render);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {

        event.register(ModMenuTypes.GUN_FORGE_MENU.get(), GunForgeScreen::new);


    }
}