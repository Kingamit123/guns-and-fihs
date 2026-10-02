package org.dih.guns_and_fihs.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.item.ModItem;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Guns_and_fihs.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Plain hand-held items: generated model with a single layer0 texture
        basicItem(ModItem.GUN.get());
        basicItem(ModItem.PISTOL.get());
        basicItem(ModItem.AMMO.get());
        basicItem(ModItem.REALGUN.get());
        basicItem(ModItem.MINIGUN.get());
        basicItem(ModItem.COOLASSGUN.get());
    }
}
