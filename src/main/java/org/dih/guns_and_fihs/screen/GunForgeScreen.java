package org.dih.guns_and_fihs.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.dih.guns_and_fihs.inventory.GunForgeMenu;
import net.minecraft.client.gui.components.Button;
import org.dih.guns_and_fihs.network.ModNetworking;


public class GunForgeScreen extends AbstractContainerScreen<GunForgeMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "textures/gui/gun_forge.png");

    public GunForgeScreen(GunForgeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();


        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight);


        this.addRenderableWidget(Button.builder(Component.literal("cook yammy food as a boy  #male"), button -> {


            PacketDistributor.sendToServer(new ModNetworking.ForgeGunPayload());

        }).bounds(x + 50, y + 35, 70, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY); // Renders item names when hovering
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
    }
}