package org.dih.guns_and_fihs.entity;

import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.dih.guns_and_fihs.item.ModItem;
import org.dih.guns_and_fihs.registry.ModEntities;

public class Bullet extends ThrowableItemProjectile {
    private static final double CHUNK_CHECK_STEP = 4.0;

    private float damage;
    private boolean ignoresHitCooldown;

    public Bullet(EntityType<? extends Bullet> type, Level level) {
        super(type, level);
    }

    public Bullet(Level level, LivingEntity shooter, float damage) {
        super(ModEntities.BULLET.get(), shooter, level);
        this.damage = damage;
    }

    // Minecraft normally ignores repeat hits for half a second, which would waste most rapid-fire bullets
    public void setIgnoresHitCooldown(boolean ignoresHitCooldown) {
        this.ignoresHitCooldown = ignoresHitCooldown;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItem.AMMO.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    @Override
    public void tick() {
        boolean leavesLoadedWorld = !level().isClientSide() && stopAtLoadedWorldEdge();
        super.tick();
        if (leavesLoadedWorld) {
            discard();
        }
    }

    // Very fast bullets fly past the loaded chunks in one tick. Minecraft would then freeze while it creates
    // all the chunks on the way, so shorten the flight to end where the loaded world ends.
    private boolean stopAtLoadedWorldEdge() {
        Vec3 movement = getDeltaMovement();
        double distance = movement.length();
        Vec3 direction = movement.normalize();
        for (double travelled = CHUNK_CHECK_STEP; travelled < distance + CHUNK_CHECK_STEP; travelled += CHUNK_CHECK_STEP) {
            Vec3 point = position().add(direction.scale(Math.min(travelled, distance)));
            if (!isChunkLoaded(point)) {
                setDeltaMovement(direction.scale(travelled - CHUNK_CHECK_STEP));
                return true;
            }
        }
        return false;
    }

    private boolean isChunkLoaded(Vec3 point) {
        return level().getChunkSource().hasChunk(
                SectionPos.blockToSectionCoord(point.x), SectionPos.blockToSectionCoord(point.z));
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide()) {
            if (ignoresHitCooldown) {
                result.getEntity().invulnerableTime = 0;
            }
            result.getEntity().hurt(damageSources().thrown(this, getOwner()), damage);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
    }
}
