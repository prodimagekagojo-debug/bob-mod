package com.bobmod.item;

import com.bobmod.entity.BobInBoxEntity;
import com.bobmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BobInBoxItem extends Item {
    public BobInBoxItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), SoundEvents.CHICKEN_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 100;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide) {
            if (level.random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.HEART, entity.getRandomX(0.5D), entity.getY() + 1.2D, entity.getRandomZ(0.5D), 0, 0, 0);
            }
            return;
        }
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 3, false, false));
        if (remaining % 20 == 0) {
            entity.heal(4.0F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            entity.heal(6.0F);
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            if (entity instanceof Player p) {
                p.getCooldowns().addCooldown(this, 600);
            }
        }
        return stack;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!level.isClientSide && entity instanceof Player p) {
            p.getCooldowns().addCooldown(this, 100);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player p = ctx.getPlayer();
        if (p == null || !p.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BobInBoxEntity e = ModEntities.BOX_BOB.get().create(level);
            if (e != null) {
                BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
                e.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, p.getYRot(), 0.0F);
                level.addFreshEntity(e);
                if (!p.getAbilities().instabuild) {
                    ctx.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
