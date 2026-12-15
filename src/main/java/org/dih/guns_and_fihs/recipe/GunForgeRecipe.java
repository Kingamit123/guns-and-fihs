package org.dih.guns_and_fihs.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.dih.guns_and_fihs.registry.ModRecipes;
import org.dih.guns_and_fihs.secret.SecretCode;

import java.util.Comparator;
import java.util.List;

// A secret recipe can only be seen and crafted by players who entered the secret code
public record GunForgeRecipe(List<ItemStack> inputs, ItemStack output, boolean secret) implements Recipe<RecipeInput> {

    @SuppressWarnings("unchecked")
    public static List<RecipeHolder<GunForgeRecipe>> getAll(Level level) {
        RecipeType<GunForgeRecipe> type = (RecipeType<GunForgeRecipe>) ModRecipes.GUN_FORGE_TYPE.get();
        return level.getRecipeManager().getAllRecipesFor(type).stream()
                .sorted(Comparator.comparing(RecipeHolder::id))
                .toList();
    }

    public boolean isVisibleTo(Player player) {
        return !secret || SecretCode.isUnlocked(player);
    }

    public static int countOwned(Player player, ItemStack ingredient) {
        return player.getInventory().countItem(ingredient.getItem());
    }

    public static boolean hasEnough(Player player, ItemStack ingredient) {
        return countOwned(player, ingredient) >= ingredient.getCount();
    }

    public boolean canCraft(Player player) {
        return isVisibleTo(player) && inputs.stream().allMatch(ingredient -> hasEnough(player, ingredient));
    }

    // Takes the ingredients and gives the result. Returns false and changes nothing if something is missing.
    public boolean craft(Player player) {
        if (!canCraft(player)) {
            return false;
        }
        for (ItemStack ingredient : inputs) {
            player.getInventory().clearOrCountMatchingItems(
                    stack -> stack.is(ingredient.getItem()),
                    ingredient.getCount(),
                    player.inventoryMenu.getCraftSlots()
            );
        }
        ItemStack result = output.copy();
        if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
        return true;
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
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

        public static final MapCodec<GunForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                ItemStack.CODEC.listOf().fieldOf("inputs").forGetter(GunForgeRecipe::inputs),
                ItemStack.CODEC.fieldOf("output").forGetter(GunForgeRecipe::output),
                Codec.BOOL.optionalFieldOf("secret", false).forGetter(GunForgeRecipe::secret)
        ).apply(inst, GunForgeRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, GunForgeRecipe> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), GunForgeRecipe::inputs,
                ItemStack.STREAM_CODEC, GunForgeRecipe::output,
                ByteBufCodecs.BOOL, GunForgeRecipe::secret,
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