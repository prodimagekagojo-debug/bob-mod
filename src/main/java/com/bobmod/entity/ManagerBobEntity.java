package com.bobmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Боб заведующий: помогает найти Боба баламута — идёт прямо к ближайшему,
 * указывая дорогу. Спавлен (см. BobStory) когда игрок ошибается в поиске дважды.
 */
public class ManagerBobEntity extends BobEntity {
    private static final double SEARCH_RADIUS = 64.0D;

    public ManagerBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.tickCount % 20 != 0 || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        BalamutBobEntity target = findNearestBalamut(sl);
        if (target != null) {
            this.getNavigation().moveTo(target, 1.1D);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }

    private BalamutBobEntity findNearestBalamut(ServerLevel sl) {
        AABB area = this.getBoundingBox().inflate(SEARCH_RADIUS);
        List<BalamutBobEntity> found = sl.getEntitiesOfClass(BalamutBobEntity.class, area);
        BalamutBobEntity closest = null;
        double best = Double.MAX_VALUE;
        for (BalamutBobEntity b : found) {
            double d = b.distanceToSqr(this);
            if (d < best) {
                best = d;
                closest = b;
            }
        }
        return closest;
    }
}
