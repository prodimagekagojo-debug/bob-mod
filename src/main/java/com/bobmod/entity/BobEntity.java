package com.bobmod.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Боб: самая обычная курица с именем Боб — ведёт себя спокойно и примерно.
 * Also the shared base class for every other Bob variant.
 */
public class BobEntity extends Chicken {
    private Player calledBy;
    private int calledTicks = 0;

    public BobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    public void obey(Player player) {
        this.calledBy = player;
        this.calledTicks = 140;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || calledTicks <= 0 || calledBy == null || calledBy.isRemoved()) {
            return;
        }
        calledTicks--;
        if (this.distanceToSqr(calledBy) > 2.5D) {
            this.getNavigation().moveTo(calledBy, 1.15D);
        } else {
            calledTicks = 0;
        }
    }

    /** Boss Bobs fight normally; the Prisekatel axe's cut-logic never applies to them. */
    public boolean isBoss() {
        return false;
    }

    /** Whether this is the Bob the axe is actually meant to cut (e.g. Balamut Bob, Ripper Bob). */
    public boolean isPresekaemy() {
        return false;
    }

    /** Whether cutting this Bob, when it is not the one to cut, counts as a mistake. */
    public boolean countsAsMistake() {
        return true;
    }

    /** The correct cut on a presekaemy Bob. Overridden where the cut has a real effect. */
    public void presech(ServerPlayer sp) {
        this.playSound(SoundEvents.CHICKEN_HURT, 1.0F, 1.0F);
        this.discard();
    }
}
