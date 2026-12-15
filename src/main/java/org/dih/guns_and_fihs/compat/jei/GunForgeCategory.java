package org.dih.guns_and_fihs.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;

// How one Gun Forge recipe looks in JEI: ingredients, an arrow, then the gun
public class GunForgeCategory implements IRecipeCategory<RecipeHolder<GunForgeRecipe>> {
    private static final int COLUMNS = 4;
    private static final int SLOT_SIZE = 18;
    private static final int WIDTH = 130;
    private static final int HEIGHT = 38;
    private static final int ARROW_X = 77;
    private static final int OUTPUT_X = 109;
    private static final int CENTER_Y = 11;

    private final IDrawable icon;
    private final IDrawable arrow;

    public GunForgeCategory(IGuiHelper guiHelper) {
        icon = guiHelper.createDrawableItemLike(ModBlocks.GUN_FORGE.get());
        arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<RecipeHolder<GunForgeRecipe>> getRecipeType() {
        return GunsJeiPlugin.GUN_FORGING;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("screen.guns_and_fihs.gun_forge");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GunForgeRecipe> holder, IFocusGroup focuses) {
        int index = 0;
        for (ItemStack ingredient : holder.value().inputs()) {
            int x = 1 + index % COLUMNS * SLOT_SIZE;
            int y = 1 + index / COLUMNS * SLOT_SIZE;
            builder.addInputSlot(x, y).setStandardSlotBackground().addItemStack(ingredient);
            index++;
        }
        builder.addOutputSlot(OUTPUT_X, CENTER_Y).setOutputSlotBackground().addItemStack(holder.value().output());
    }

    @Override
    public void draw(RecipeHolder<GunForgeRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, ARROW_X, CENTER_Y);
    }
}
