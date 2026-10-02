package org.dih.guns_and_fihs.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.block.ModBlocks;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Guns_and_fihs.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.GUN_ORE.get())
                .add(ModBlocks.DEEPSLATE_GUN_ORE.get())
                .add(ModBlocks.HEXY.get())
                .add(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK.get());

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.GUN_ORE.get())
                .add(ModBlocks.DEEPSLATE_GUN_ORE.get());
    }
}
