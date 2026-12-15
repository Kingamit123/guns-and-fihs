package org.dih.guns_and_fihs.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

// A fair bolt-action sniper: one strong shot, then a short wait before the next
public class Sniper extends ScopedGun {
    private static final float DAMAGE = 24.0f;
    private static final float SPEED = 24.0f;
    private static final float SCOPE_ZOOM = 5.0f;
    private static final int FIRE_COOLDOWN = 30; // 1.5 seconds between shots
    private static final int MAGAZINE_SIZE = 5;
    private static final int RELOAD_TICKS = 50; // 2.5 seconds

    public Sniper(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected void triggerRecoil() {
        GunClientProxy.triggerRecoil(5.0f, 0.6f, 1.5f);
    }

    @Override
    protected void fireProjectile(Level level, Player player) {
        shootBullet(level, player, DAMAGE, SPEED);
    }

    @Override
    protected int getFireCooldown() {
        return FIRE_COOLDOWN;
    }

    @Override
    public int getMagazineSize() {
        return MAGAZINE_SIZE;
    }

    @Override
    protected int getReloadTicks() {
        return RELOAD_TICKS;
    }

    @Override
    public float getScopeZoom() {
        return SCOPE_ZOOM;
    }

    @Override
    protected void playFireSound(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3.0F, 1.6F);
    }
}
