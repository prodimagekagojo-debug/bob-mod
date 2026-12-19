package com.bobmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

/**
 * Боб в коробке: можно носить с собой (см. BobInBoxItem — предмет-коробка
 * уже реализует переноску и лечение); эта сущность — его форма, когда он
 * выставлен в мир.
 */
public class BobInBoxEntity extends BobEntity {
    public BobInBoxEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }
}
