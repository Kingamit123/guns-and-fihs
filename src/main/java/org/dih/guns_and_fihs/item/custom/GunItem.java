package org.dih.guns_and_fihs.item.custom;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.dih.guns_and_fihs.entity.Bullet;
import org.dih.guns_and_fihs.item.ModItem; // Make sure your ModItem class is imported!
import org.dih.guns_and_fihs.registry.ModDataComponents;

// Base class of every gun. A normal gun needs triggerRecoil, fireProjectile, getMagazineSize and getReloadTicks.
// Extend ScopedGun for a gun with a scope, or AutomaticGun for one that fires while right click is held.
// All times are in ticks (20 ticks = 1 second).
public abstract class GunItem extends Item {

    protected GunItem(Item.Properties properties) {
        super(properties);
    }

    protected abstract void triggerRecoil();

    protected abstract void fireProjectile(Level level, Player player);

    //How many shots before the gun must be reloaded
    public abstract int getMagazineSize();

    //How long reloading takes
    protected abstract int getReloadTicks();

    //How long to wait between shots. 0 means no waiting.
    protected int getFireCooldown() {
        return 0;
    }

    //Override this to give a gun its own sound
    protected void playFireSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1000.5F, 1000.0F);
    }

    protected void shootBullet(Level level, Player player, float damage, float speed) {
        Bullet bullet = new Bullet(level, player, damage);
        bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.01F, speed, 0.001F);
        level.addFreshEntity(bullet);
    }

    // ----- Firing -----

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (getLoadedAmmo(gun) == 0) {
            startReload(level, player, gun);
            return InteractionResultHolder.fail(gun);
        }
        return pullTrigger(level, player, hand, gun);
    }

    //Called on right click when the gun is loaded
    protected InteractionResultHolder<ItemStack> pullTrigger(Level level, Player player, InteractionHand hand, ItemStack gun) {
        fire(level, player, gun);
        if (getFireCooldown() > 0) {
            player.getCooldowns().addCooldown(this, getFireCooldown());
        }
        return InteractionResultHolder.sidedSuccess(gun, level.isClientSide());
    }

    //One complete shot: recoil on the client, bullet and sound on the server.
    //Only the server counts ammo, the client gets the new number from it.
    protected void fire(Level level, Player player, ItemStack gun) {
        if (level.isClientSide()) {
            triggerRecoil();
            return;
        }
        fireProjectile(level, player);
        playFireSound(level, player);
        setLoadedAmmo(gun, getLoadedAmmo(gun) - 1);
    }

    // ----- Ammo -----

    public static int getLoadedAmmo(ItemStack gun) {
        return gun.getOrDefault(ModDataComponents.LOADED_AMMO.get(), 0);
    }

    private static void setLoadedAmmo(ItemStack gun, int amount) {
        gun.set(ModDataComponents.LOADED_AMMO.get(), amount);
    }

    public static int countSpareAmmo(Player player) {
        return player.getInventory().countItem(ModItem.AMMO.get());
    }

    //Creative players never need ammo
    private static boolean canReload(Player player) {
        return player.getAbilities().instabuild || countSpareAmmo(player) > 0;
    }

    //Returns how much ammo was actually taken, which is less if the player does not have enough
    private static int takeSpareAmmo(Player player, int amount) {
        if (player.getAbilities().instabuild) {
            return amount;
        }
        return player.getInventory().clearOrCountMatchingItems(
                stack -> stack.is(ModItem.AMMO.get()), amount, player.inventoryMenu.getCraftSlots());
    }

    // ----- Reloading -----

    public static boolean isReloading(ItemStack gun) {
        return gun.has(ModDataComponents.RELOAD_DONE_AT.get());
    }

    public void startReload(Level level, Player player, ItemStack gun) {
        if (level.isClientSide() || isReloading(gun) || getLoadedAmmo(gun) >= getMagazineSize()) {
            return;
        }
        if (!canReload(player)) {
            playReloadSound(level, player, SoundEvents.DISPENSER_FAIL);
            return;
        }
        player.stopUsingItem();
        gun.set(ModDataComponents.RELOAD_DONE_AT.get(), level.getGameTime() + getReloadTicks());
        player.getCooldowns().addCooldown(this, getReloadTicks()); // Blocks firing while reloading
        playReloadSound(level, player, SoundEvents.IRON_TRAPDOOR_OPEN);
    }

    //Runs every tick for guns in the inventory. Putting the gun away cancels the reload.
    @Override
    public void inventoryTick(ItemStack gun, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide() || !isReloading(gun) || !(entity instanceof Player player)) {
            return;
        }
        boolean isHeld = player.getMainHandItem() == gun || player.getOffhandItem() == gun;
        if (!isHeld) {
            gun.remove(ModDataComponents.RELOAD_DONE_AT.get());
            player.getCooldowns().removeCooldown(this);
        } else if (level.getGameTime() >= gun.get(ModDataComponents.RELOAD_DONE_AT.get())) {
            finishReload(level, player, gun);
        }
    }

    private void finishReload(Level level, Player player, ItemStack gun) {
        gun.remove(ModDataComponents.RELOAD_DONE_AT.get());
        int loaded = getLoadedAmmo(gun);
        setLoadedAmmo(gun, loaded + takeSpareAmmo(player, getMagazineSize() - loaded));
        playReloadSound(level, player, SoundEvents.IRON_TRAPDOOR_CLOSE);
    }

    private static void playReloadSound(Level level, Player player, SoundEvent sound) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.8F, 1.5F);
    }

    //Without this the gun would drop and come back up every time its ammo number changes
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
