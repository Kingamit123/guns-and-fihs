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
        GunClientProxy.triggerRecoil(1.5f, 0.8f, 1.2f);
    }

    @Override
    protected void fireProjectile(Level level, Player player) {
        shootBullet(level, player, 16.0f, 8.0f);
    }
}
