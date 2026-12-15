package org.dih.guns_and_fihs.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.dih.guns_and_fihs.item.custom.GunItem;
import org.dih.guns_and_fihs.item.custom.ScopedGun;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

// Looking through the scope of any ScopedGun while the scope key is held
@EventBusSubscriber(modid = "guns_and_fihs", value = Dist.CLIENT)
public class ScopeHandler {
    public static final KeyMapping SCOPE_KEY = new KeyMapping(ScopedGun.SCOPE_KEY, KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.guns_and_fihs");

    private static final ResourceLocation SCOPE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "textures/gui/scope.png");
    private static final int TEXTURE_SIZE = 512;
    private static final int BLACK = 0xFF000000;

    // These would cover the view, especially the hearts because the COOL ASS GUN gives so many
    private static final Set<ResourceLocation> HIDDEN_WHILE_SCOPING = Set.of(
            VanillaGuiLayers.CROSSHAIR, VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL,
            VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.SELECTED_ITEM_NAME);

    private static boolean scoping = false;
    private static float zoom = 1f;
    private static float previousZoom = 1f;

    // 1 = not zoomed in
    public static float getZoom() {
        return zoom;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        float targetZoom = findTargetZoom();
        boolean shouldScope = targetZoom > 1f;
        if (shouldScope != scoping) {
            scoping = shouldScope;
            playScopeSound();
        }
        previousZoom = zoom;
        zoom = Mth.lerp(0.5f, zoom, targetZoom);
    }

    private static float findTargetZoom() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.screen == null && SCOPE_KEY.isDown()
                && mc.options.getCameraType().isFirstPerson()
                && mc.player.getMainHandItem().getItem() instanceof ScopedGun gun
                && !GunItem.isReloading(mc.player.getMainHandItem())) {
            return gun.getScopeZoom();
        }
        return 1f;
    }

    private static void playScopeSound() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.playSound(scoping ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1f, 1f);
        }
    }

    @SubscribeEvent
    public static void zoomView(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov()) {
            event.setFOV(event.getFOV() / Mth.lerp((float) event.getPartialTick(), previousZoom, zoom));
        }
    }

    // Turn slower while zoomed in so aiming stays precise.
    // Minecraft turns by (sensitivity * 0.6 + 0.2) cubed, so this divides the final speed by the zoom.
    @SubscribeEvent
    public static void slowDownMouse(CalculatePlayerTurnEvent event) {
        if (scoping) {
            double speed = (event.getMouseSensitivity() * 0.6 + 0.2) / Math.cbrt(zoom);
            event.setMouseSensitivity((speed - 0.2) / 0.6);
        }
    }

    @SubscribeEvent
    public static void hideGunWhileScoping(RenderHandEvent event) {
        if (scoping) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hideHudWhileScoping(RenderGuiLayerEvent.Pre event) {
        if (scoping && HIDDEN_WHILE_SCOPING.contains(event.getName())) {
            event.setCanceled(true);
        }
    }

    // Registered as a HUD layer in ClientSetup
    public static void renderScope(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!scoping) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int size = Math.min(width, height);
        int left = (width - size) / 2;
        int top = (height - size) / 2;

        RenderSystem.enableBlend();
        graphics.blit(SCOPE_TEXTURE, left, top, size, size, 0f, 0f, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
        RenderSystem.disableBlend();

        // The picture is square, so cover the rest of the screen around it
        graphics.fill(0, 0, left, height, BLACK);
        graphics.fill(left + size, 0, width, height, BLACK);
        graphics.fill(left, 0, left + size, top, BLACK);
        graphics.fill(left, top + size, left + size, height, BLACK);
    }
}
