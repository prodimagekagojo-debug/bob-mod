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
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer sp) {
            java.util.List<String> lore = com.bobmod.story.BobDialogue.WISE_LORE;
            String line = lore.get(sp.serverLevel().random.nextInt(lore.size()));
            sp.sendSystemMessage(com.bobmod.story.BobDialogue.wise(line));
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }
}
