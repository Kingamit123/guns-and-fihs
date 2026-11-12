package org.dih.guns_and_fihs.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.worldgen.ModConfiguredFeatures;
import org.dih.guns_and_fihs.worldgen.ModPlacedFeatures;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

// Feeds the ModConfiguredFeatures/ModPlacedFeatures bootstrap methods into "gradlew runData"
// so the worldgen JSON under data/guns_and_fihs/worldgen/ can be regenerated instead of hand-edited.
public class ModWorldGenProvider extends DatapackBuiltinEntriesProvider {
    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap);

    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(Guns_and_fihs.MODID));
    }
}
