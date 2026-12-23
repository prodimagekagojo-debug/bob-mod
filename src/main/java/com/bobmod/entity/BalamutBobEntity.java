package com.bobmod.entity;

import com.bobmod.registry.ModEntities;
import com.bobmod.story.BobStory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

/**
 * Боб баламут: портит весь коллектив. Нужно присечь его Присекателем, пока он не
 * демонизировался. Если его проигнорировать целиком, он сам становится Бобом
 * демоническим; удар по нему, когда он уже "alpha" (на грани), лишь ускоряет это.
 */
public class BalamutBobEntity extends BobEntity {
    private static final int CORRUPTION_TICKS = 20 * 60 * 5; // 5 minutes ignored -> transforms
    private static final int ALPHA_WARNING_TICKS = 20 * 60 * 4; // last minute telegraphs it

    /** True once the transform is imminent: hitting the Bob now forces it instantly
     *  instead of performing a normal, successful cut. */
    public boolean alpha = false;

    private int corruptionAge = 0;
    private boolean transformed = false;

    public BalamutBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    /** Жуткий, почти беззвучный крик — обычный куриный звук, растянутый до питча 0.1. */
    @Override
    public float getVoicePitch() {
        return 0.1F;
    }

    @Override
    public boolean isPresekaemy() {
        return true;
    }

    @Override
    public void presech(ServerPlayer sp) {
        if (this.alpha) {
            forceTransform();
            return;
        }
        this.playSound(SoundEvents.CHICKEN_HURT, 1.0F, 0.7F);
        if (this.level() instanceof ServerLevel sl) {
            BobStory.get(sl).onBalamutCut(sp, this);
        }
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.transformed) {
            return;
        }
        corruptionAge++;
        if (!this.alpha && corruptionAge >= ALPHA_WARNING_TICKS) {
            this.alpha = true;
        }
        if (corruptionAge >= CORRUPTION_TICKS) {
            forceTransform();
        }
    }

    public void calmDown() {
        if (this.transformed) {
            return;
        }
        this.alpha = false;
        this.corruptionAge = Math.max(0, this.corruptionAge - ALPHA_WARNING_TICKS / 2);
    }

    /** Turns into the Demonic Bob, whether because the player struck an alpha Balamut
     *  Bob or because nobody struck it in time. */
    public void forceTransform() {
        if (this.transformed || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        this.transformed = true;
        sl.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.5D, this.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.02D);
        sl.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F);
        Entity demonic = ModEntities.DEMONIC_BOB.get().create(sl);
        if (demonic != null) {
            demonic.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            sl.addFreshEntity(demonic);
        }
        BobStory.get(sl).onBalamutTransformed(sl, this);
        this.discard();
    }
}
