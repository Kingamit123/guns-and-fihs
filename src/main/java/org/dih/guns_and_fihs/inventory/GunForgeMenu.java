package org.dih.guns_and_fihs.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.dih.guns_and_fihs.registry.ModMenuTypes;

public class GunForgeMenu extends AbstractContainerMenu {

    // We will replace 'null' with our ModMenuTypes registry in the next step
    public GunForgeMenu(int containerId, Inventory playerInventory) {
        super(ModMenuTypes.GUN_FORGE_MENU.get(), containerId);

        // This math draws the standard player inventory slots at the bottom of your GUI
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        // This ensures the menu closes if the block is broken while the player is using it
        return true;
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}