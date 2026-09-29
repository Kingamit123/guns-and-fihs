package org.dih.guns_and_fihs.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.inventory.GunForgeMenu;

import java.util.function.Supplier;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, "guns_and_fihs");

    public static final Supplier<MenuType<GunForgeMenu>> GUN_FORGE_MENU =
            MENUS.register("gun_forge_menu", () -> IMenuTypeExtension.create((windowId, inv, data) -> new GunForgeMenu(windowId, inv)));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}