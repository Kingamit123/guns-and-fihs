package org.dih.guns_and_fihs.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import org.dih.guns_and_fihs.item.ModItem; // Make sure your ModItem class is imported!

public class minigun extends Item {

    public minigun(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        boolean isCreative = player.getAbilities().instabuild;

        boolean hasAmmo = false;
        ItemStack ammoStack = ItemStack.EMPTY;

        // 1. Check the player's inventory for the Ammo item
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == ModItem.AMMO.get()) {
                hasAmmo = true;
                ammoStack = stack;
                break; // Stop searching once we find the ammo
            }
        }

        // 2. If the player has ammo OR is in Creative Mode, allow firing
        if (hasAmmo || isCreative) {
            for (int skill = 0; skill <= 10; skill++) {
                // Play firing sound
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1000.5F, 1000.0F);

                // Spawn the projectile on the server side
                if (!level.isClientSide) {
                    Arrow bullet = new Arrow(level, player, new ItemStack(Items.ARROW), itemstack);
                    bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.01F, 8.0F, 0.001F);
                    level.addFreshEntity(bullet);


                }


                // 3. Consume 1 ammo if the player is in Survival Mode
                if (!isCreative) {
                    ammoStack.shrink(1);


                }


                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }

            // 4. If they have no ammo and are not in Creative, fail the action (gun clicks/does nothing)
            return InteractionResultHolder.fail(itemstack);
        }
 return InteractionResultHolder.pass(itemstack);
    }
}