package org.dih.guns_and_fihs.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import org.dih.guns_and_fihs.item.ModItem; // Make sure your ModItem class is imported!

import java.util.List;

public class minigun extends Item {





    public minigun(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }






    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {


        ItemStack itemstack = player.getItemInHand(hand);

        player.startUsingItem(hand);

        boolean isCreative = player.getAbilities().instabuild;
        return InteractionResultHolder.consume(itemstack);
    }


    @Override
    public void onUseTick(Level level, net.minecraft.world.entity.LivingEntity livingEntity, ItemStack stack, int count) {
        if (livingEntity instanceof Player player) {
            boolean isCreative = player.getAbilities().instabuild;
            boolean hasAmmo = false;
            ItemStack ammoStack = ItemStack.EMPTY;

            // Check inventory for ammo
            for (ItemStack invStack : player.getInventory().items) {
                if (invStack.getItem() == ModItem.AMMO.get()) {
                    hasAmmo = true;
                    ammoStack = invStack;
                    break;
                }
            }

            // If they have ammo, fire one bullet and consume one ammo
            if (hasAmmo || isCreative) {
                // Lowered sound volume so 20 explosions a second doesn't deafen you
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.2F, 1.5F);

                if (!level.isClientSide) {
                    Arrow bullet = new Arrow(level, player, new ItemStack(Items.ARROW), stack);
                    // Moderate spread (5.0F) so it looks like a minigun spray
                    bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 1.0F, 6.0F, 5.0F);
                    level.addFreshEntity(bullet);

                    // Consume ammo
                    if (!isCreative) {
                        ammoStack.shrink(1);
                        // If they just shot their very last bullet, force the gun to stop firing
                        if (ammoStack.isEmpty()) {
                            player.releaseUsingItem();
                        }
                    }
                }
            } else {
                // If they are completely out of ammo, force the gun to stop firing
                player.releaseUsingItem();
            }
        }
    }
    @Override
    public void appendHoverText(ItemStack  stack, Item.TooltipContext context, List<Component> tooltipC, TooltipFlag tooltipFla ) {

        tooltipC.add(Component.translatable("tooltip.guns_and_fihs.minigun.tooltip"));

        super.appendHoverText(stack, context, tooltipC, tooltipFla);


    }}


