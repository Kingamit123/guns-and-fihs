package org.dih.guns_and_fihs.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dih.guns_and_fihs.Guns_and_fihs;
import org.dih.guns_and_fihs.item.custom.Coolassgun;
import org.dih.guns_and_fihs.item.custom.Minigun;
import org.dih.guns_and_fihs.item.custom.RealGun;
import org.dih.guns_and_fihs.item.custom.Sniper;

public class ModItem {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Guns_and_fihs.MODID);
public static final DeferredItem<Item> GUN = ITEMS.register("gun",
        () -> new Item(new Item.Properties()));
public static final DeferredItem<Item> PISTOL = ITEMS.register("pistol",
        () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> AMMO = ITEMS.register("ammo",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> REALGUN = ITEMS.register("realgun",
            () -> new RealGun(new Item.Properties().rarity(Rarity.EPIC ).stacksTo(1)));
    public static final DeferredItem<Item> SNIPER = ITEMS.register("sniper",
            () -> new Sniper(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final DeferredItem<Item> MINIGUN = ITEMS.register("minigun",
            () -> new Minigun(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final DeferredItem<Item> COOLASSGUN = ITEMS.register("coolassgun",
            () -> new Coolassgun(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant().attributes(ItemAttributeModifiers.builder()
                    .add(

                            Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND
                    )
                            .add(  Attributes.ATTACK_SPEED,
                                    new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800.0, AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.ENTITY_INTERACTION_RANGE ,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.SAFE_FALL_DISTANCE,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.ARMOR,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 8000.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.ARMOR_TOUGHNESS,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 80000000000000000000.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.FOLLOW_RANGE,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.LUCK,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800000.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.FLYING_SPEED,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 800000.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .add(  Attributes.MAX_HEALTH,
                            new AttributeModifier(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "gun_damage"), 8000000000000000000000000000000000000000000000000000000000.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND )
                    .build())));


public static void regiser(IEventBus eventBus) {
    ITEMS.register(eventBus);
}

}
