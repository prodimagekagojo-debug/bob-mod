package com.bobmod.entity;

import com.bobmod.item.BobPhoneItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/** Боб звонила: не просто кудахчет, а реально звонит ближайшему игроку по сюжетному телефону. */
public class BellBobEntity extends BobEntity {
    private int callCooldown = 0;

    public BellBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BELL_BLOCK;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 100;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (callCooldown > 0) {
            callCooldown--;
            return;
        }
        ServerPlayer nearest = this.level().getNearestPlayer(this, 5.0D) instanceof ServerPlayer sp ? sp : null;
        if (nearest != null) {
            BobPhoneItem.ringNearby(nearest, this);
            callCooldown = 600 + this.random.nextInt(600);
        }
    }
}
