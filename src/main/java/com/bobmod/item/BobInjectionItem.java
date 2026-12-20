package com.bobmod.item;

import com.bobmod.entity.RabidBobEntity;
import com.bobmod.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BobInjectionItem extends Item {
    public BobInjectionItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, net.minecraft.world.entity.LivingEntity target, InteractionHand hand) {
        if (!(target instanceof RabidBobEntity rabid) || player.level().isClientSide) {
            return InteractionResult.PASS;
        }
        if (!(target.level() instanceof ServerLevel sl)) {
            return InteractionResult.PASS;
        }
        Entity cured = ModEntities.BOB.get().create(sl);
        if (cured != null) {
            cured.moveTo(rabid.getX(), rabid.getY(), rabid.getZ(), rabid.getYRot(), 0.0F);
            sl.addFreshEntity(cured);
        }
        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, rabid.getX(), rabid.getY() + 0.5D, rabid.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
        sl.playSound(null, rabid.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.NEUTRAL, 1.0F, 1.2F);
        rabid.discard();
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
