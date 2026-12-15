package org.dih.guns_and_fihs.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.dih.guns_and_fihs.item.custom.GunItem;

// Shows "loaded / spare" ammo in the bottom right corner. Registered as a HUD layer in ClientSetup.
public class AmmoHud {
    private static final int MARGIN = 8;
    private static final int BAR_WIDTH = 60;
    private static final int WHITE = 0xFFFFFF;
    private static final int RED = 0xFF6B6B;
    private static final int BAR_BACKGROUND = 0xA0000000;
    private static final int BAR_COLOR = 0xFFFFA030;

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()
                || !(mc.player.getMainHandItem().getItem() instanceof GunItem gun)) {
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        int right = graphics.guiWidth() - MARGIN;
        int y = graphics.guiHeight() - MARGIN - mc.font.lineHeight;

        if (GunItem.isReloading(stack)) {
            float timeLeft = mc.player.getCooldowns().getCooldownPercent(gun, deltaTracker.getGameTimeDeltaPartialTick(false));
            renderReloadBar(graphics, right, y, 1f - timeLeft);
        } else {
            String text = GunItem.getLoadedAmmo(stack) + " / " + describeSpareAmmo(mc.player);
            int color = GunItem.getLoadedAmmo(stack) == 0 ? RED : WHITE;
            graphics.drawString(mc.font, text, right - mc.font.width(text), y, color);
        }
    }

    private static String describeSpareAmmo(Player player) {
        return player.getAbilities().instabuild ? "∞" : String.valueOf(GunItem.countSpareAmmo(player));
    }

    private static void renderReloadBar(GuiGraphics graphics, int right, int y, float progress) {
        Minecraft mc = Minecraft.getInstance();
        Component text = Component.translatable("hud.guns_and_fihs.reloading");
        int left = right - BAR_WIDTH;
        graphics.drawString(mc.font, text, right - mc.font.width(text), y - 6, WHITE);
        graphics.fill(left, y + 5, right, y + 8, BAR_BACKGROUND);
        graphics.fill(left, y + 5, left + (int) (BAR_WIDTH * progress), y + 8, BAR_COLOR);
    }
}
