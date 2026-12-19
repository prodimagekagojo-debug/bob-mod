package com.bobmod.entity;

import com.bobmod.story.BobStory;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Мудрый боб: самый первый боб, очень старый наставник Боба путеводителя.
 */
public class WiseBobEntity extends BobEntity {
    public WiseBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer sp) {
            BobStory story = BobStory.get(sp.serverLevel());
            sp.sendSystemMessage(Component.literal("Мудрый боб кивает: " + story.status()));
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }
}
