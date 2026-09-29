package org.dih.guns_and_fihs.worldgen;

import org.dih.guns_and_fihs.block.ModBlocks; // 📌 Automatically links to your blocks class
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModConfiguredFeatures {
    // One key per ore "family" (e.g. an ore + its deepslate variant share one configured feature, like vanilla).
    public static final ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_GUN_ORE_KEY = registerKey("overworld_gun_ore");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> overworldGunOreTargets = List.of(
                OreConfiguration.target(stoneReplaceables, ModBlocks.GUN_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, ModBlocks.DEEPSLATE_GUN_ORE.get().defaultBlockState())
        );

        register(context, OVERWORLD_GUN_ORE_KEY, Feature.ORE, new OreConfiguration(overworldGunOreTargets, 9));

        // To add another ore: declare a new ResourceKey above, build its target list here,
        // then call register(...) again with the new key/targets. Also add a matching
        // PlacedFeature in ModPlacedFeatures and a biome_modifier JSON under data/guns_and_fihs/neoforge/biome_modifier/.
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        // 📌 Replace "guns_and_fihs" below if your actual Mod ID string is named differently in your main class
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath("guns_and_fihs", name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
