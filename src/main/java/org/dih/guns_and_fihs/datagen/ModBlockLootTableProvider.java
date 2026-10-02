package org.dih.guns_and_fihs.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.item.ModItem;

import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {


    public ModBlockLootTableProvider( HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
dropSelf(ModBlocks.HEXY.get());
dropSelf(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK.get());
dropSelf(ModBlocks.GUN_FORGE.get());

add(ModBlocks.DEEPSLATE_GUN_ORE.get(),
block -> createOreDrop(ModBlocks.DEEPSLATE_GUN_ORE.get(), ModItem.PISTOL.get())
);
add(ModBlocks.GUN_ORE.get(),
block -> createOreDrop(ModBlocks.GUN_ORE.get(), ModItem.PISTOL.get())
);










    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
