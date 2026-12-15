package org.dih.guns_and_fihs.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class RealGun extends GunItem {
    public RealGun(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected void triggerRecoil() {
        GunClientProxy.triggerRecoil(4.5f, 0.8f, 2.2f);
    }

    @Override
    public int getMagazineSize() {
        return 12;
    }

    @Override
    protected int getReloadTicks() {
        return 30; // 1.5 seconds
    }

    @Override
    protected void fireProjectile(Level level, Player player) {
        shootBullet(level, player, 64.0f, 256.0f);
    }
}
