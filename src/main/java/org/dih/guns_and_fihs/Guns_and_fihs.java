package org.dih.guns_and_fihs;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.datagen.DataGenerators;
import org.dih.guns_and_fihs.item.ModCreativeModeTabs;
import org.dih.guns_and_fihs.item.ModItem;
import org.dih.guns_and_fihs.registry.ModAttachments;
import org.dih.guns_and_fihs.registry.ModDataComponents;
import org.dih.guns_and_fihs.registry.ModEntities;
import org.dih.guns_and_fihs.registry.ModMenuTypes;
import org.dih.guns_and_fihs.registry.ModRecipes;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Guns_and_fihs.MODID)
public class Guns_and_fihs {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "guns_and_fihs";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();


    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Guns_and_fihs(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);



        NeoForge.EVENT_BUS.register(this);
        ModCreativeModeTabs.register(modEventBus);

        ModRecipes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModItem.regiser(modEventBus);
        ModBlocks.register(modEventBus);
        modEventBus.addListener(DataGenerators::gatherData);
        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock) LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
    event.accept((ModItem.GUN));
    event.accept(ModItem.PISTOL);
    event.accept(ModItem.AMMO);
    event.accept(ModItem.REALGUN);
    event.accept(ModItem.SNIPER);
    event.accept(ModItem.MINIGUN);
    event.accept(ModItem.COOLASSGUN);


       }
if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
    event.accept(ModBlocks.GUN_FORGE);
    event.accept(ModBlocks.GUN_ORE);
    event.accept(ModBlocks.DEEPSLATE_GUN_ORE);
    event.accept(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK);
    event.accept(ModBlocks.HEXY);




}
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts

    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

        }
    }
}
