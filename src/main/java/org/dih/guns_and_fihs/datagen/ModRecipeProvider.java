package org.dih.guns_and_fihs.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.item.ModItem;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItem.AMMO.get(), 16)
                .pattern("B")
                .pattern("B")
                .pattern("B")
                .define('B', Items.IRON_INGOT)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(output);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItem.PISTOL.get()), RecipeCategory.MISC, ModItem.GUN.get(), 1.0F, 200)
                .group("gun")
                .unlockedBy("has_pistol", has(ModItem.PISTOL.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GUN_FORGE.get())
                .pattern("GGG")
                .pattern("GGG")
                .pattern("GGG")
                .define('G', ModItem.GUN.get())
                .unlockedBy("has_gun", has(ModItem.GUN.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HEXY.get())
                .pattern("GGG")
                .pattern("GGG")
                .pattern("GGG")
                .define('G', ModItem.PISTOL.get())
                .unlockedBy("has_pistol", has(ModItem.PISTOL.get()))
                .save(output);

        gunForging(output, "realgun", new ItemStack(ModItem.REALGUN.get()),
                new ItemStack(Items.IRON_INGOT, 5),
                new ItemStack(ModItem.GUN.get(), 2));

        gunForging(output, "minigun", new ItemStack(ModItem.MINIGUN.get()),
                new ItemStack(Items.IRON_INGOT, 64),
                new ItemStack(ModItem.GUN.get(), 1),
                new ItemStack(ModItem.REALGUN.get(), 5));

        // coolassgun deliberately has no generated recipe, it stays as its hand-written recipe json
    }

    private static void gunForging(RecipeOutput output, String name, ItemStack result, ItemStack... inputs) {
        output.accept(
                ResourceLocation.fromNamespaceAndPath(Guns_and_fihs.MODID, name),
                new GunForgeRecipe(List.of(inputs), result),
                null
        );
    }
}
