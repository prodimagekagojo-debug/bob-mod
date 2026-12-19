package com.bobmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/**
 * Боб демонический: начальный босс со средним HP относительно игрока,
 * появляется из Боба баламута.
 */
public class DemonicBobEntity extends BossBobEntity implements Enemy {
    public DemonicBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }
}
