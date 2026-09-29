package org.dih.guns_and_fihs.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.block.custom.Hexy;
import org.dih.guns_and_fihs.block.custom.howitfeelscookingyammyfoodasaboyblock;
import org.dih.guns_and_fihs.item.ModItem;
import java.util.function.Supplier;
import org.dih.guns_and_fihs.block.custom.GunForgeBlock;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Guns_and_fihs.MODID);

    public static final DeferredBlock<Block> GUN_FORGE = registerBlock("gun_forge",
            () -> new GunForgeBlock(BlockBehaviour.Properties.of()
                    .instabreak()));

    public static final DeferredBlock<Block> GUN_ORE = registerBlock("gun_ore",
            () -> new DropExperienceBlock (UniformInt.of(2,4),BlockBehaviour.Properties.of()
                    .strength(6f).requiresCorrectToolForDrops().destroyTime(2.5f)));
    public static final DeferredBlock<Block> HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK = registerBlock("howitfeelscookingyammyfoodasaboyblock",
            () -> new howitfeelscookingyammyfoodasaboyblock(BlockBehaviour.Properties.of()
                    .strength(6f).requiresCorrectToolForDrops().destroyTime(2.5f).instabreak().sound(SoundType.ANVIL)));
    public static final DeferredBlock<Block> HEXY = registerBlock("hexy",
            () -> new Hexy(BlockBehaviour.Properties.of()
                    .strength(6f).requiresCorrectToolForDrops().destroyTime(2.5f).instabreak().sound(SoundType.CHAIN)));


    public static final DeferredBlock<Block> DEEPSLATE_GUN_ORE = registerBlock("deepslate_gun_ore",
            () -> new DropExperienceBlock (UniformInt.of(6,7),BlockBehaviour.Properties.of()
                    .strength(7f).requiresCorrectToolForDrops().destroyTime(3.7f)));
    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }


    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItem.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
