package com.bobmod.item;

import com.bobmod.entity.BellBobEntity;
import com.bobmod.story.BobDialogue;
import com.bobmod.story.BobStory;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Телефон Боба-звонилы. Боб-звонила звонит сам, когда рядом, но телефон
 * позволяет игроку перезвонить ему вручную и получить подсказку по сюжету.
 */
public class BobPhoneItem extends Item {
    public BobPhoneItem(Item.Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.success(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0F, 1.4F);
        BobStory story = BobStory.get(sp.serverLevel());
        List<String> lines = BobDialogue.callLines(story.stage());
        String line = lines.get(level.random.nextInt(lines.size()));
        sp.displayClientMessage(BobDialogue.call(line), false);
        story.onPhoneCall(sp);
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.consume(stack);
    }

    /** Боб-звонила сам звонит игроку, когда оказывается рядом. */
    public static void ringNearby(ServerPlayer player, BellBobEntity bell) {
        Level level = player.level();
        level.playSound(null, bell.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 1.0F, 1.6F);
        BobStory story = BobStory.get(player.serverLevel());
        List<String> lines = BobDialogue.callLines(story.stage());
        String line = lines.get(level.random.nextInt(lines.size()));
        player.displayClientMessage(BobDialogue.call(line), false);
    }
}
