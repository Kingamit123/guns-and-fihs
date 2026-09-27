package org.dih.guns_and_fihs.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;

public class ModItem {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Guns_and_fihs.MODID);
public static final DeferredItem<Item> GUN = ITEMS.register("gun",
        () -> new Item(new Item.Properties()));
public static final DeferredItem<Item> PISTOL = ITEMS.register("pistol",
        () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> AMMO = ITEMS.register("ammo",
            () -> new Item(new Item.Properties()));


public static void regiser(IEventBus eventBus) {
    ITEMS.register(eventBus);
}

}
