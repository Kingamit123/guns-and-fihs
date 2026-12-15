package org.dih.guns_and_fihs.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;
import org.dih.guns_and_fihs.secret.SecretCode;

import java.util.List;

// Only loaded when JEI is installed. Shows the Gun Forge recipes and hides the secret ones until they are unlocked.
@JeiPlugin
public class GunsJeiPlugin implements IModPlugin {
    public static final RecipeType<RecipeHolder<GunForgeRecipe>> GUN_FORGING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_forging"));

    private static IJeiRuntime runtime;
    private static boolean secretsHidden;

    static {
        SecretCode.onClientChange(GunsJeiPlugin::updateSecrets);
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new GunForgeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(GUN_FORGING, GunForgeRecipe.getAll(Minecraft.getInstance().level));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModBlocks.GUN_FORGE.get(), GUN_FORGING);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        secretsHidden = false; // JEI starts with everything visible
        updateSecrets();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    private static void updateSecrets() {
        Minecraft mc = Minecraft.getInstance();
        if (runtime == null || mc.player == null) {
            return;
        }
        boolean shouldHide = !SecretCode.isUnlocked(mc.player);
        if (shouldHide == secretsHidden) {
            return;
        }
        secretsHidden = shouldHide;

        List<RecipeHolder<GunForgeRecipe>> recipes = GunForgeRecipe.getAll(mc.level).stream()
                .filter(holder -> holder.value().secret())
                .toList();
        List<ItemStack> guns = recipes.stream().map(holder -> holder.value().output()).toList();
        if (guns.isEmpty()) {
            return;
        }
        if (shouldHide) {
            runtime.getRecipeManager().hideRecipes(GUN_FORGING, recipes);
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, guns);
        } else {
            runtime.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, guns);
            runtime.getRecipeManager().unhideRecipes(GUN_FORGING, recipes);
        }
    }
}
