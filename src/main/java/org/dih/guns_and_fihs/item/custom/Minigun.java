package org.dih.guns_and_fihs.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

// The barrels spin up, then it fires until you let go or run out of ammo
public class Minigun extends AutomaticGun {
    private static final int SPIN_UP_TICKS = 20;
    private static final int FULL_SPEED_TICKS = 40;
    private static final int SLOW_FIRE_DELAY = 2; // 10 shots per second right after spinning up
    private static final int FAST_FIRE_DELAY = 1; // 20 shots per second at full speed

    private static final float DAMAGE = 8.0f;
    private static final float SPEED = 16.0f;
    private static final float SPREAD = 1.5f;

    public Minigun(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected void triggerRecoil() {
        // Small per shot, but it adds up fast at 20 shots per second
        GunClientProxy.triggerRecoil(0.3f, 0.5f, 0.6f);
    }

    @Override
    public int getMagazineSize() {
        return 100;
    }

    @Override
    protected int getReloadTicks() {
        return 80; // 4 seconds
    }

    @Override
    protected void fireProjectile(Level level, Player player) {
        shootRapidBullet(level, player, DAMAGE, SPEED, SPREAD);
    }

    @Override
    protected int getSpinUpTicks() {
        return SPIN_UP_TICKS;
    }

    @Override
    protected int getFireDelay(int heldTicks) {
        return heldTicks < FULL_SPEED_TICKS ? SLOW_FIRE_DELAY : FAST_FIRE_DELAY;
    }

    @Override
    protected void playFireSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 2.0F);
    }

    // Clicks that rise in pitch while the barrels get up to speed
    @Override
    protected void onSpinUp(Level level, Player player, int heldTicks) {
        if (!level.isClientSide() && heldTicks % 3 == 0) {
            float pitch = 0.6F + 1.2F * heldTicks / SPIN_UP_TICKS;
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.8F, pitch);
        }
    }
}
