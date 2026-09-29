package org.dih.guns_and_fihs.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;
import org.dih.guns_and_fihs.registry.ModRecipes;

@EventBusSubscriber(modid = "guns_and_fihs", bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    // 1. The Packet Data (Empty because we just need to know the button was pressed)
    public record ForgeGunPayload() implements CustomPacketPayload {
        public static final Type<ForgeGunPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "forge_gun"));
        public static final StreamCodec<ByteBuf, ForgeGunPayload> STREAM_CODEC = StreamCodec.unit(new ForgeGunPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // 2. Registering the Packet to travel from Client -> Server
    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                ForgeGunPayload.TYPE,
                ForgeGunPayload.STREAM_CODEC,
                ModNetworking::handleForgeClick
        );
    }

    // 3. The Server-Side Logic (What happens when the packet arrives)
    public static void handleForgeClick(final ForgeGunPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {

                System.out.println("1. Server received button click from " + player.getName().getString());

                var recipeManager = player.server.getRecipeManager();
                var recipes = recipeManager.getAllRecipesFor((RecipeType<GunForgeRecipe>) ModRecipes.GUN_FORGE_TYPE.get());

                System.out.println("2. Found " + recipes.size() + " gun forge recipes loaded.");

                for (RecipeHolder<GunForgeRecipe> holder : recipes) {
                    GunForgeRecipe recipe = holder.value();
                    boolean hasAllItems = true;

                    System.out.println("3. Checking recipe ID: " + holder.id().toString());

                    for (ItemStack requiredItem : recipe.inputs()) {
                        int countInInv = player.getInventory().countItem(requiredItem.getItem());
                        System.out.println("   - Need: " + requiredItem.getCount() + " of " + requiredItem.getItem() + " | You have: " + countInInv);

                        if (countInInv < requiredItem.getCount()) {
                            hasAllItems = false;
                            System.out.println("   - FAILED: Not enough items.");
                            break;
                        }
                    }

                    if (hasAllItems) {
                        System.out.println("4. SUCCESS: Consuming items and crafting gun!");
                        for (ItemStack requiredItem : recipe.inputs()) {
                            player.getInventory().clearOrCountMatchingItems(
                                    item -> item.is(requiredItem.getItem()),
                                    requiredItem.getCount(),
                                    player.inventoryMenu.getCraftSlots()
                            );
                        }

                        ItemStack result = recipe.output().copy();
                        if (!player.getInventory().add(result)) {
                            player.drop(result, false);
                        }
                        break;
                    }
                }
            }
        });
    }
    }