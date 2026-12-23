package com.bobmod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Бешеный боб: с виду обычный Боб, но бросается на игроков. Лечится инъекцией
 * (см. BobInjectionItem), после чего превращается обратно в обычного Боба.
 */
public class RabidBobEntity extends BobEntity {
    private int calmTicks = 0;

    public RabidBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    public void pacify() {
        this.calmTicks = 20 * 20;
        this.setTarget(null);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && calmTicks > 0) {
            calmTicks--;
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3D, true));
        this.targetSelector.addGoal(1, new CalmAwareTargetGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    private static class CalmAwareTargetGoal extends NearestAttackableTargetGoal<Player> {
        private final RabidBobEntity rabid;

        CalmAwareTargetGoal(RabidBobEntity rabid) {
            super(rabid, Player.class, true);
            this.rabid = rabid;
        }

        @Override
        public boolean canUse() {
            return rabid.calmTicks <= 0 && super.canUse();
        }
    }

    @Override
    public boolean countsAsMistake() {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_HURT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 50;
    }
}
