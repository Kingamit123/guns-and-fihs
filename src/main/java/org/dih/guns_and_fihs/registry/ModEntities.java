package org.dih.guns_and_fihs.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.entity.Bullet;

import java.util.function.Supplier;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Guns_and_fihs.MODID);

    public static final Supplier<EntityType<Bullet>> BULLET = ENTITIES.register("bullet",
            () -> EntityType.Builder.<Bullet>of(Bullet::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(4)
                    .updateInterval(1)
                    .build("guns_and_fihs:bullet"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
