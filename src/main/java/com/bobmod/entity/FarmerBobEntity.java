package com.bobmod.entity;

import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Боб фармер: редкий, встречается в шахтах. Приручается ПКМ с зерном в руке,
 * а если дать ему кирку, начинает сам ходить и добывать ближайшую руду.
 */
public class FarmerBobEntity extends BobEntity {
    @Nullable
    private UUID ownerId;
    private boolean hasPickaxe = false;

    public FarmerBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    public boolean isTamed() {
        return ownerId != null;
    }

    public boolean hasPickaxe() {
        return hasPickaxe;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(1, new MineOreGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.CONSUME;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!isTamed()) {
            if (stack.is(Items.WHEAT_SEEDS)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.ownerId = player.getUUID();
                this.playSound(net.minecraft.sounds.SoundEvents.CHICKEN_EGG, 1.0F, 1.4F);
                player.displayClientMessage(com.bobmod.story.BobDialogue.say("Фармер", net.minecraft.ChatFormatting.GREEN,
                        "ко-ко! теперь я твой, дай кирку - буду копать руду."), false);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        if (player.getUUID().equals(this.ownerId) && stack.getItem() instanceof net.minecraft.world.item.PickaxeItem) {
            this.hasPickaxe = true;
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.displayClientMessage(com.bobmod.story.BobDialogue.say("Фармер", net.minecraft.ChatFormatting.GREEN,
                    "о, кирка! пошёл добывать."), false);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        tag.putBoolean("HasPickaxe", hasPickaxe);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            ownerId = tag.getUUID("Owner");
        }
        hasPickaxe = tag.getBoolean("HasPickaxe");
    }

    private static class FollowOwnerGoal extends Goal {
        private final FarmerBobEntity bob;

        FollowOwnerGoal(FarmerBobEntity bob) {
            this.bob = bob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!bob.isTamed() || bob.hasPickaxe) {
                return false;
            }
            Player owner = bob.level().getPlayerByUUID(bob.ownerId);
            return owner != null && bob.distanceToSqr(owner) > 9.0D && bob.distanceToSqr(owner) < 900.0D;
        }

        @Override
        public void tick() {
            Player owner = bob.level().getPlayerByUUID(bob.ownerId);
            if (owner != null) {
                bob.getNavigation().moveTo(owner, 1.1D);
            }
        }
    }

    private static class MineOreGoal extends Goal {
        private final FarmerBobEntity bob;
        private BlockPos target;
        private int mineTicks;
        private int searchCooldown;

        MineOreGoal(FarmerBobEntity bob) {
            this.bob = bob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!bob.isTamed() || !bob.hasPickaxe) {
                return false;
            }
            if (searchCooldown > 0) {
                searchCooldown--;
                return target != null;
            }
            searchCooldown = 60;
            target = findNearestOre();
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && bob.level().getBlockState(target).is(net.minecraftforge.common.Tags.Blocks.ORES);
        }

        @Override
        public void tick() {
            if (target == null) {
                return;
            }
            double dist = bob.distanceToSqr(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
            if (dist > 3.0D) {
                bob.getNavigation().moveTo(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D, 1.1D);
                mineTicks = 0;
                return;
            }
            mineTicks++;
            if (mineTicks >= 40 && bob.level() instanceof ServerLevel sl) {
                sl.destroyBlock(target, true, bob);
                target = null;
                mineTicks = 0;
            }
        }

        @Override
        public void stop() {
            mineTicks = 0;
        }

        @Nullable
        private BlockPos findNearestOre() {
            BlockPos origin = bob.blockPosition();
            BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            int r = 7;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-r, -r, -r), origin.offset(r, r, r))) {
                BlockState st = bob.level().getBlockState(p);
                if (st.is(net.minecraftforge.common.Tags.Blocks.ORES)) {
                    double d = origin.distSqr(p);
                    if (d < bestDist) {
                        bestDist = d;
                        best = p.immutable();
                    }
                }
            }
            return best;
        }
    }
}
