package org.dih.guns_and_fihs.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;
import java.util.function.Supplier;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "guns_and_fihs");

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, "guns_and_fihs");

    // We will add the actual Gun Forge Recipe here in the next step!

    public static final Supplier<RecipeSerializer<?>> GUN_FORGE_SERIALIZER =
            SERIALIZERS.register("gun_forging", () -> new GunForgeRecipe.Serializer());

    public static final Supplier<RecipeType<?>> GUN_FORGE_TYPE =
            TYPES.register("gun_forging", () -> new RecipeType<GunForgeRecipe>() {
                @Override
                public String toString() {
                    return "gun_forging";
                }
            });



    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}