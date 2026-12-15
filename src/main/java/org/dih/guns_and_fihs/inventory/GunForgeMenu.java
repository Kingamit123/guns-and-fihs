package org.dih.guns_and_fihs.inventory;

import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.network.ModNetworking;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;
import org.dih.guns_and_fihs.registry.ModMenuTypes;
import org.dih.guns_and_fihs.secret.SecretCode;

import java.util.concurrent.CompletableFuture;

public class GunForgeMenu extends AbstractContainerMenu {

    private static final int HOTBAR_START = 27;
    private static final int SLOT_COUNT = 36;

    private final ContainerLevelAccess access;
    private boolean checkingCode = false;

    // Used on the client, which does not know where the block is
    public GunForgeMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public GunForgeMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenuTypes.GUN_FORGE_MENU.get(), containerId);
        this.access = access;

        // This math draws the standard player inventory slots at the bottom of your GUI
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    // Crafts the recipe the player picked, if it is a Gun Forge recipe and they have everything for it
    public void forge(ServerPlayer player, ResourceLocation recipeId) {
        player.server.getRecipeManager().byKey(recipeId).ifPresent(holder -> {
            if (holder.value() instanceof GunForgeRecipe recipe && recipe.craft(player)) {
                access.execute((level, pos) ->
                        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.2F));
            }
        });
    }

    // Checks the code in the background because that is slow, one try at a time
    public void tryCode(ServerPlayer player, String code) {
        if (checkingCode) {
            return;
        }
        checkingCode = true;
        CompletableFuture.supplyAsync(() -> SecretCode.isCorrect(code), Util.backgroundExecutor())
                .thenAcceptAsync(correct -> finishCode(player, correct), player.server);
    }

    private void finishCode(ServerPlayer player, boolean correct) {
        checkingCode = false;
        if (correct) {
            SecretCode.unlock(player);
            ModNetworking.sendSecretStatus(player);
        }
        player.playNotifySound(correct ? SoundEvents.PLAYER_LEVELUP : SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    // Shift-click moves items between the inventory and the hotbar
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index >= HOTBAR_START
                ? moveItemStackTo(stack, 0, HOTBAR_START, false)
                : moveItemStackTo(stack, HOTBAR_START, SLOT_COUNT, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        // This ensures the menu closes if the block is broken while the player is using it
        return stillValid(access, player, ModBlocks.GUN_FORGE.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 124 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 182));
        }
    }
}