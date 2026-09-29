package org.dih.guns_and_fihs.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.dih.guns_and_fihs.registry.ModRecipes;

import java.util.List;

public record GunForgeRecipe(List<ItemStack> inputs, ItemStack output) implements Recipe<RecipeInput> {

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false; // We will write the inventory checking logic in Phase 3
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GUN_FORGE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.GUN_FORGE_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<GunForgeRecipe> {
        // This tells the game to look for an array (list) of input items in your JSON
        public static final MapCodec<GunForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                ItemStack.CODEC.listOf().fieldOf("inputs").forGetter(GunForgeRecipe::inputs),
                ItemStack.CODEC.fieldOf("output").forGetter(GunForgeRecipe::output)
        ).apply(inst, GunForgeRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, GunForgeRecipe> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), GunForgeRecipe::inputs,
                ItemStack.STREAM_CODEC, GunForgeRecipe::output,
                GunForgeRecipe::new
        );

        @Override
        public MapCodec<GunForgeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GunForgeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}