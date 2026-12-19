package com.bobmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Боб крот: если игрок заблудился в шахте, этот боб копается к игроку и
 * ведёт его к выходу из шахты (ближайшая колонна, открытая небу).
 */
public class MoleBobEntity extends BobEntity {
    private static final double FIND_RADIUS = 24.0D;
    private static final double LEAD_SPEED = 1.15D;

    private ServerPlayer leading;
    private BlockPos waypoint;

    public MoleBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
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
        if (this.waypoint == null || this.tickCount % 40 == 0) {
            this.waypoint = findSurfaceWaypoint(sl, this.leading.blockPosition());
        }
        if (this.waypoint != null) {
            this.getNavigation().moveTo(this.waypoint.getX() + 0.5D, this.waypoint.getY(), this.waypoint.getZ() + 0.5D, LEAD_SPEED);
            if (this.blockPosition().closerThan(this.waypoint, 2.0D)) {
                this.waypoint = null;
            }
        } else {
            this.getNavigation().moveTo(this.leading, LEAD_SPEED);
        }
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

    /** Walks outward in rings from the target, picking the nearest column open to the sky. */
    private BlockPos findSurfaceWaypoint(ServerLevel sl, BlockPos from) {
        for (int r = 2; r <= 32; r += 2) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    int wx = from.getX() + dx;
                    int wz = from.getZ() + dz;
                    int top = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
                    BlockPos surface = new BlockPos(wx, top, wz);
                    if (sl.canSeeSky(surface)) {
                        return surface;
                    }
                }
            }
        }
        return null;
    }
}
