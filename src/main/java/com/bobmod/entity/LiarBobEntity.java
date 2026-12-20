package com.bobmod.entity;

import com.bobmod.story.BobDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Боб врун: дизориентирует игрока в шахте, притворяясь Кротом (другой звук),
 * заводит его в самые глубины, а затем сбрасывает маску и нападает.
 */
public class LiarBobEntity extends BobEntity {
    private static final double FIND_RADIUS = 24.0D;
    private static final int BETRAYAL_TICKS = 20 * 45;

    private ServerPlayer leading;
    private BlockPos waypoint;
    private int leadingTicks = 0;
    private boolean betrayed = false;

    public LiarBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new BetrayalAttackGoal(this));
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.FOX_SCREECH;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || betrayed || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.leading == null || this.leading.isRemoved() || this.leading.distanceToSqr(this) > FIND_RADIUS * FIND_RADIUS * 4) {
            this.leading = findLostPlayer(sl);
            this.leadingTicks = 0;
        }
        if (this.leading == null) {
            return;
        }
        leadingTicks++;
        if (leadingTicks >= BETRAYAL_TICKS) {
            betray(sl);
            return;
        }
        if (this.waypoint == null || this.tickCount % 60 == 0 || this.blockPosition().closerThan(this.waypoint, 2.0D)) {
            this.waypoint = randomDecoyWaypoint(sl);
        }
        this.getNavigation().moveTo(this.waypoint.getX() + 0.5D, this.waypoint.getY(), this.waypoint.getZ() + 0.5D, 1.1D);
    }

    private void betray(ServerLevel sl) {
        this.betrayed = true;
        this.leading.displayClientMessage(BobDialogue.liar(pick(sl, BobDialogue.LIAR_BETRAYAL)), false);
        this.setTarget(this.leading);
        sl.playSound(null, this.blockPosition(), SoundEvents.FOX_SCREECH, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.8F);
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
        int dy = sl.random.nextInt(5) - 4;
        int dz = sl.random.nextInt(17) - 8;
        return base.offset(dx, dy, dz);
    }

    private static String pick(ServerLevel sl, java.util.List<String> lines) {
        return lines.get(sl.random.nextInt(lines.size()));
    }

    private static class BetrayalAttackGoal extends MeleeAttackGoal {
        private final LiarBobEntity liar;

        BetrayalAttackGoal(LiarBobEntity liar) {
            super(liar, 1.3D, true);
            this.liar = liar;
        }

        @Override
        public boolean canUse() {
            return liar.betrayed && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return liar.betrayed && super.canContinueToUse();
        }
    }
}
