package com.bobmod.entity;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Общая база боссов (Демонический боб, Херабоб): реально преследуют игрока,
 * бьют больно, почти не отбрасываются и раз в ~7 секунд бьют AoE-криком.
 */
public abstract class BossBobEntity extends BobEntity {
    private int screamCooldown = 0;

    protected BossBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (screamCooldown > 0) {
            screamCooldown--;
            return;
        }
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) <= 36.0D) {
            screamAttack(sl);
            screamCooldown = 140;
        }
    }

    private void screamAttack(ServerLevel sl) {
        sl.playSound(null, this.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.HOSTILE, 1.3F, 0.6F);
        sl.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 0.6D, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        AABB area = this.getBoundingBox().inflate(6.0D);
        List<Player> hit = sl.getEntitiesOfClass(Player.class, area, p -> true);
        for (Player p : hit) {
            p.hurt(this.damageSources().mobAttack(this), (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6D));
            Vec3 push = p.position().subtract(this.position()).normalize().scale(1.4D).add(0.0D, 0.35D, 0.0D);
            p.setDeltaMovement(push);
            p.hurtMarked = true;
        }
    }

    public static AttributeSupplier.Builder bossAttributes(double maxHealth, double attackDamage, double speed) {
        return Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.ATTACK_DAMAGE, attackDamage)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 6.0D);
    }
}
