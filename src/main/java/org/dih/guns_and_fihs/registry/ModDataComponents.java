package org.dih.guns_and_fihs.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;

import java.util.function.Supplier;

// Extra data saved on item stacks
public class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Guns_and_fihs.MODID);

    // How many bullets are in a gun's magazine
    public static final Supplier<DataComponentType<Integer>> LOADED_AMMO = COMPONENTS.registerComponentType("loaded_ammo",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    // The game time when the current reload is done. Only on a gun while it reloads, and not saved with the world.
    public static final Supplier<DataComponentType<Long>> RELOAD_DONE_AT = COMPONENTS.registerComponentType("reload_done_at",
            builder -> builder.networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
