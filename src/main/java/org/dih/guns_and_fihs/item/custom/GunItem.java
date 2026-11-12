package org.dih.guns_and_fihs.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.dih.guns_and_fihs.entity.Bullet;
import org.dih.guns_and_fihs.item.ModItem; // Make sure your ModItem class is imported!

public abstract class GunItem extends Item {

    protected GunItem(Item.Properties properties) {
        super(properties);
    }

    protected abstract void triggerRecoil();

    protected abstract void fireProjectile(Level level, Player player);

    protected void shootBullet(Level level, Player player, float damage, float speed) {
        Bullet bullet = new Bullet(level, player, damage);
        bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.01F, speed, 0.001F);
        level.addFreshEntity(bullet);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        boolean isCreative = player.getAbilities().instabuild;

        boolean hasAmmo = false;
        ItemStack ammoStack = ItemStack.EMPTY;

        //Check the player's inventory for the Ammo item
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == ModItem.AMMO.get()) {
                hasAmmo = true;
                ammoStack = stack;
                break; //Stop searching once it finds ammo
            }
        }

        //If the player has ammo OR is in Creative Mode, allow firing
        if (hasAmmo || isCreative) {

            if (level.isClientSide()) {
                triggerRecoil();
            }

            //Play firing sound
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1000.5F, 1000.0F);

            //Spawn the projectile on the server side
            if (!level.isClientSide) {
                fireProjectile(level, player);


            }


            //Consume 1 ammo if the player is in Survival Mode
            if (!isCreative) {
                ammoStack.shrink(1);



            }


            return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
        }

        //If they have no ammo and are not in Creative, fail the action (gun clicks/does nothing)
        return InteractionResultHolder.fail(itemstack);
    }
}