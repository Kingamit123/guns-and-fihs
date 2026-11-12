package org.dih.guns_and_fihs.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Coolassgun extends GunItem {
    public Coolassgun(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected void triggerRecoil() {
        GunClientProxy.triggerRecoil(10.5f, 0.8f, 10.2f);
    }

    @Override
    protected void fireProjectile(Level level, Player player) {
        shootBullet(level, player, 160.0f, 800.0f);
    }
}
