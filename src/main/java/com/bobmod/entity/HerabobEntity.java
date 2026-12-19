package com.bobmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Херабоб: самый опасный боб, конечный босс. */
public class HerabobEntity extends BossBobEntity implements Enemy {
    public HerabobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }
}
