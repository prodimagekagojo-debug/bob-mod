package com.bobmod.entity;

import com.bobmod.story.BobDialogue;
import com.bobmod.story.BobStory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Боб путеводитель: самый главный и начальный боб. При разговоре объясняет,
 * что конкретно делать дальше, исходя из текущей стадии сюжета.
 */
public class GuideBobEntity extends BobEntity {
    public GuideBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && player instanceof ServerPlayer sp) {
            BobStory story = BobStory.get(sp.serverLevel());
            java.util.List<String> advice = BobDialogue.adviceForStage(story.stage());
            String line = advice.get(sp.serverLevel().random.nextInt(advice.size()));
            sp.sendSystemMessage(BobDialogue.guide(line));
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }
}
