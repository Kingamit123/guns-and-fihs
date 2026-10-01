package org.dih.guns_and_fihs.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.block.ModBlocks;

import java.util.function.Supplier;

public class ModCreativeModeTabs {

    // 1. Declare the DeferredRegister FIRST
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB_ = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Guns_and_fihs.MODID);

    // 2. Use your DeferredRegister (CREATIVE_MODE_TAB_) to register the new tab
    public static final Supplier<CreativeModeTab> FIHS_AND_GUNS = CREATIVE_MODE_TAB_.register("fihs",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItem.GUN.get()))
                    .title(Component.translatable("fihs items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItem.AMMO);
                        output.accept(ModItem.GUN);
                        output.accept(ModItem.PISTOL);
                        output.accept(ModItem.REALGUN);
                        output.accept(ModItem.COOLASSGUN);
                        output.accept(ModItem.MINIGUN);
                    })
                    .build());// 1. Declare the DeferredRegister FIRST
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB_blocks = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Guns_and_fihs.MODID);

    // 2. Use your DeferredRegister (CREATIVE_MODE_TAB_) to register the new tab
    public static final Supplier<CreativeModeTab> FIHS_AND_GUNS_BLOCKS = CREATIVE_MODE_TAB_.register("fihs_blocks",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.GUN_FORGE.get()))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(Guns_and_fihs.MODID,"fihs"))


                    .title(Component.translatable("fihs blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.GUN_FORGE);
output.accept(ModBlocks.GUN_FORGE);
output.accept(ModBlocks.GUN_ORE);
output.accept(ModBlocks.DEEPSLATE_GUN_ORE);
output.accept(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK);
output.accept(ModBlocks.HEXY);



                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB_.register(eventBus);
    }
}