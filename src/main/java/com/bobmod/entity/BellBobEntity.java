package com.bobmod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** Боб звонила: просто звонит. */
public class BellBobEntity extends BobEntity {
    public BellBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BELL_BLOCK;
    }

    @Override
    protected int getAmbientSoundInterval() {
        return 100;
    }
}
