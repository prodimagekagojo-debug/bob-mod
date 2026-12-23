package com.bobmod.event;

import com.bobmod.BobMod;
import com.bobmod.entity.BalamutBobEntity;
import com.bobmod.entity.BobEntity;
import com.bobmod.entity.RabidBobEntity;
import com.bobmod.story.BobDialogue;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Голосовые команды в чате: "боб, иди ко мне" зовёт ближайших Бобов к игроку,
 * "не буянь"/"успокойся" усмиряет бешеного боба или откатывает Баламута из alpha.
 */
@Mod.EventBusSubscriber(modid = BobMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BobVoiceCommands {
    private static final double RADIUS = 10.0D;
    private static final List<String> CALL_PHRASES = List.of("иди ко мне", "ко мне", "иди сюда", "сюда боб");
    private static final List<String> CALM_PHRASES = List.of("не буянь", "не буяньте", "успокойся", "успокойтесь", "веди себя хорошо", "хорош буянить");

    @SubscribeEvent
    public static void onChat(ServerChatEvent e) {
        ServerPlayer sp = e.getPlayer();
        if (!(sp.level() instanceof ServerLevel sl)) {
            return;
        }
        String text = e.getRawText().toLowerCase(java.util.Locale.ROOT);
        boolean call = CALL_PHRASES.stream().anyMatch(text::contains);
        boolean calm = !call && CALM_PHRASES.stream().anyMatch(text::contains);
        if (!call && !calm) {
            return;
        }
        AABB area = sp.getBoundingBox().inflate(RADIUS);
        List<BobEntity> nearby = sl.getEntitiesOfClass(BobEntity.class, area, b -> !b.isBoss());
        if (nearby.isEmpty()) {
            return;
        }
        if (call) {
            for (BobEntity b : nearby) {
                b.obey(sp);
            }
            BobEntity one = nearby.get(sl.random.nextInt(nearby.size()));
            sp.sendSystemMessage(BobDialogue.say("Боб", net.minecraft.ChatFormatting.WHITE,
                    pick(sl, BobDialogue.CALL_ACK)));
        } else {
            boolean calmedAny = false;
            for (BobEntity b : nearby) {
                if (b instanceof RabidBobEntity rabid) {
                    rabid.pacify();
                    calmedAny = true;
                } else if (b instanceof BalamutBobEntity balamut) {
                    balamut.calmDown();
                    calmedAny = true;
                }
            }
            if (calmedAny) {
                sp.sendSystemMessage(BobDialogue.say("Боб", net.minecraft.ChatFormatting.WHITE,
                        pick(sl, BobDialogue.CALM_ACK)));
            }
        }
    }

    private static String pick(ServerLevel sl, List<String> lines) {
        return lines.get(sl.random.nextInt(lines.size()));
    }
}
