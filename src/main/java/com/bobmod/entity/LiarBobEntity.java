package com.bobmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Боб врун: дизориентирует игрока в шахте, притворяясь Бобом кротом — но ведёт
 * не к выходу, а в случайную сторону. Отличается от Крота звуком кукареканья.
 */
public class LiarBobEntity extends BobEntity {
    private static final double FIND_RADIUS = 24.0D;

    private ServerPlayer leading;
    private BlockPos waypoint;

    public LiarBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_SCREECH;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.leading == null || this.leading.isRemoved() || this.leading.distanceToSqr(this) > FIND_RADIUS * FIND_RADIUS * 4) {
            this.leading = findLostPlayer(sl);
        }
        if (this.leading == null) {
            return;
        }
        if (this.waypoint == null || this.tickCount % 60 == 0 || this.blockPosition().closerThan(this.waypoint, 2.0D)) {
            this.waypoint = randomDecoyWaypoint(sl);
        }
        this.getNavigation().moveTo(this.waypoint.getX() + 0.5D, this.waypoint.getY(), this.waypoint.getZ() + 0.5D, 1.1D);
    }

    private ServerPlayer findLostPlayer(ServerLevel sl) {
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(this) <= FIND_RADIUS * FIND_RADIUS
                    && p.getY() < sl.getSeaLevel()
                    && !sl.canSeeSky(p.blockPosition())) {
                return p;
            }
        }
        return null;
    }

    private BlockPos randomDecoyWaypoint(ServerLevel sl) {
        BlockPos base = this.blockPosition();
        int dx = sl.random.nextInt(17) - 8;
        int dy = sl.random.nextInt(5) - 2;
        int dz = sl.random.nextInt(17) - 8;
        return base.offset(dx, dy, dz);
    }
}
