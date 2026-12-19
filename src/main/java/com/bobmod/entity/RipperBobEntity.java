package com.bobmod.entity;

import com.bobmod.story.BobStory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Боб потрашитель: убивает своих, если его не присечь Присекателем.
 */
public class RipperBobEntity extends BobEntity {
    private static final double HUNT_RADIUS = 8.0D;

    public RipperBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isPresekaemy() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.tickCount % 30 != 0 || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(HUNT_RADIUS);
        List<BobEntity> victims = sl.getEntitiesOfClass(BobEntity.class, area,
                b -> b != this && !b.isBoss() && !(b instanceof RipperBobEntity));
        if (victims.isEmpty()) {
            return;
        }
        BobEntity victim = victims.get(sl.random.nextInt(victims.size()));
        this.getNavigation().moveTo(victim, 1.2D);
        if (this.distanceToSqr(victim) < 2.5D) {
            victim.hurt(this.level().damageSources().mobAttack(this), 6.0F);
            if (victim.isDeadOrDying()) {
                BobStory.get(sl).onRipperKill(this, victim);
            }
        }
    }
}
