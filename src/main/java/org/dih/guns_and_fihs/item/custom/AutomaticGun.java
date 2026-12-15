package org.dih.guns_and_fihs.item.custom;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.dih.guns_and_fihs.entity.Bullet;

// A gun that keeps firing while right click is held, until the magazine is empty
public abstract class AutomaticGun extends GunItem {

    protected AutomaticGun(Item.Properties properties) {
        super(properties);
    }

    // Ticks between shots, which can change the longer the gun has been firing
    protected abstract int getFireDelay(int heldTicks);

    // How long right click must be held before the first shot
    protected int getSpinUpTicks() {
        return 0;
    }

    // Called every tick before the first shot, for example to play a sound
    protected void onSpinUp(Level level, Player player, int heldTicks) {
    }

    // Like shootBullet, but every bullet hurts even when many hit the same target quickly
    protected void shootRapidBullet(Level level, Player player, float damage, float speed, float spread) {
        Bullet bullet = new Bullet(level, player, damage);
        bullet.setIgnoresHitCooldown(true);
        bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, speed, spread);
        level.addFreshEntity(bullet);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    protected InteractionResultHolder<ItemStack> pullTrigger(Level level, Player player, InteractionHand hand, ItemStack gun) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(gun);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        // On the client, only the player holding the gun matters. The server handles everyone else.
        if (!(entity instanceof Player player) || (level.isClientSide() && !player.isLocalPlayer())) {
            return;
        }

        int heldTicks = getUseDuration(stack, entity) - remainingTicks;
        if (heldTicks < getSpinUpTicks()) {
            onSpinUp(level, player, heldTicks);
        } else if (getLoadedAmmo(stack) == 0) {
            player.stopUsingItem();
            startReload(level, player, stack);
        } else if (heldTicks % getFireDelay(heldTicks) == 0) {
            fire(level, player, stack);
        }
    }
}
