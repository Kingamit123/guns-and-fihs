package org.dih.guns_and_fihs.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.block.ModBlocks;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Guns_and_fihs.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // All current blocks are simple cube_all blocks, so blockstate + block model + block item model share one call
        simpleBlockWithItem(ModBlocks.GUN_FORGE.get(), cubeAll(ModBlocks.GUN_FORGE.get()));
        simpleBlockWithItem(ModBlocks.GUN_ORE.get(), cubeAll(ModBlocks.GUN_ORE.get()));
        simpleBlockWithItem(ModBlocks.DEEPSLATE_GUN_ORE.get(), cubeAll(ModBlocks.DEEPSLATE_GUN_ORE.get()));
        simpleBlockWithItem(ModBlocks.HEXY.get(), cubeAll(ModBlocks.HEXY.get()));
        simpleBlockWithItem(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK.get(), cubeAll(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK.get()));
    }
}
