package com.bobmod.story;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Все реплики Бобов. Текст лежит прямо в коде (не в lang), потому что реплики
 * выбираются случайно по сюжетной стадии, а не по фиксированному ключу перевода.
 */
public final class BobDialogue {
    private BobDialogue() {
    }

    public static MutableComponent say(String name, ChatFormatting color, String text) {
        return Component.literal("[" + name + "] ").withStyle(color)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }

    public static MutableComponent guide(String text) {
        return say("Путеводитель", ChatFormatting.AQUA, text);
    }

    public static MutableComponent wise(String text) {
        return say("Мудрый боб", ChatFormatting.GRAY, text);
    }

    public static MutableComponent manager(String text) {
        return say("Заведующий", ChatFormatting.RED, text);
    }

    public static MutableComponent mole(String text) {
        return say("Крот", ChatFormatting.GOLD, text);
    }

    public static MutableComponent liar(String text) {
        return say("Крот", ChatFormatting.GOLD, text);
    }

    public static MutableComponent call(String text) {
        return say("Звонила", ChatFormatting.YELLOW, text);
    }

    public static MutableComponent demonic(String text) {
        return say("Демонический боб", ChatFormatting.DARK_RED, text);
    }

    public static MutableComponent hera(String text) {
        return say("ХЕРАБОБ", ChatFormatting.DARK_PURPLE, text);
    }

    public static final List<String> GUIDE_INTRO = List.of(
            "Так, курятник стоит, забор стоит, ворота на месте. Поздравляю, с этого момента всё официально твоя проблема.",
            "Запер хотя бы одного боба внутри? Отлично. Значит, курятник теперь живёт своей жизнью.",
            "Я путеводитель. Если что-то не так — спроси у меня. Если всё так — тоже спроси, мало ли.",
            "Короче. Бобы разные. Одни безобидные, другие нет. Разбираться будешь по ходу дела."
    );

    public static final List<String> GUIDE_WARN_BALAMUT = List.of(
            "Видишь того, кто ведёт себя как придурок? Это баламут. С ним не затягивай.",
            "Баламут портит весь коллектив. Возьми топор-присекатель и не медли.",
            "Баламута нужно присечь. Не поймал нужного — будет только хуже."
    );

    public static final List<String> GUIDE_MISTAKE_1 = List.of(
            "Так, это был не он. Ещё раз ошибёшься — и у тебя будут проблемы посерьёзнее.",
            "Мимо. Приглядись получше, прежде чем махать топором."
    );

    public static final List<String> GUIDE_MISTAKE_2 = List.of(
            "Второй раз мимо. Ладно, зови заведующего — он укажет точно, пока всё совсем не развалилось.",
            "Хватит гадать. Команда /bob manager — и заведующий покажет, кто из них баламут."
    );

    public static final List<String> MANAGER_HELP = List.of(
            "Так, ошибся дважды — ладно, бывает. Вот он, баламут, смотри внимательно на разницу в поведении.",
            "Я заведующий, моя работа — порядок. Баламут вон там. В этот раз не промахнись."
    );

    public static final List<String> COOP_DESTROYED = List.of(
            "Три раза мимо — курятник разнесён, бобы разбежались. Теперь лови их всех вручную, умник.",
            "Поздравляю, забор в щепки. Бобы по всей округе. Собирай."
    );

    public static final List<String> DEMONIC_WARN = List.of(
            "Ты забыл про баламута совсем, да? Поздравляю, теперь это не боб, а демон.",
            "Заброшенный баламут не прощает. Приготовься, demonic bob вышел на охоту."
    );

    public static final List<String> DEMONIC_LINES = List.of(
            "кудах... КУДАХ... я помню каждого, кто меня игнорировал.",
            "ты опоздал. теперь будем разговаривать иначе."
    );

    public static final List<String> MOLE_LINES = List.of(
            "ко-ко, не паникуй, я сюда прокопаюсь, держись рядом.",
            "шахта большая, но я знаю, где выход. иди на мой стук."
    );

    public static final List<String> LIAR_LINES = List.of(
            "ко-кхе-ко! иди за мной, тут точно выход... наверное.",
            "ко-ко-кхо! ну что встал, шагай, не ошибёшься... ну почти."
    );

    public static final List<String> WISE_INTRO = List.of(
            "Я тут с самого начала. Видел, как путеводитель был ещё яйцом.",
            "Старый я, да. Но кое-что знаю — например, как не кончить как ХЕРАБОБ.",
            "Присядь, цыплёнок. Расскажу про баламута, про крота и про того, кого лучше не будить."
    );

    public static final List<String> HERA_INTRO = List.of(
            "...курятник был только началом.",
            "ты думал, присекатель топор — это всё? нет. это было только начало."
    );

    public static final List<String> CALL_EARLY = List.of(
            "але! тут у тебя курятник пустой стоит, может, пора бобика какого поселить?",
            "привет-привет! звоню просто проверить, живой там курятник или как."
    );

    public static final List<String> CALL_MID = List.of(
            "слыш, там баламут бегает, не прозевай, а то я потом разгребай.",
            "але, это я. если шахта пугает — у тебя крот есть, можно позвать."
    );

    public static final List<String> CALL_LATE = List.of(
            "ты там демонического боба видел? я тебе сочувствую, если да.",
            "звоню предупредить: ХЕРАБОБ не спит. будь начеку."
    );

    public static final List<String> MOLE_STORIES = List.of(
            "ко-ко... а я ведь раньше на поверхности жил, пока не затянуло под землю одно приключение.",
            "знаешь, тут раньше кто-то бур потерял. до сих пор где-то лежит, наверное.",
            "ко-кхе, самое страшное в шахте - не монстры, а тишина. зато мы с тобой тут вдвоём.",
            "если встретишь крота, который ведёт не туда и по-другому кукарекает - беги. это не я."
    );

    public static final List<String> MOLE_PROGRESS = List.of(
            "пошли за мной, осталось ещё чуть-чуть.",
            "не отставай, тут рядом уже светлее становится.",
            "ещё немного, я чувствую свежий воздух.",
            "почти пришли, держись рядом."
    );

    public static final List<String> LIAR_BETRAYAL = List.of(
            "ко-ко-ко! ну наконец-то... попался!",
            "ты правда думал, что я тебя выведу? ко-ХА-ХА!",
            "вот мы и на месте. жаль, выхода тут нет - только я."
    );

    public static final List<String> ADVICE_STAGE_0 = List.of(
            "Пока всё спокойно. Следи за курятником - рано или поздно кто-то из бобов испортится.",
            "Построй курятник с забором и воротами и посели туда боба - тогда сюжет сдвинется."
    );

    public static final List<String> ADVICE_STAGE_1 = List.of(
            "Баламут где-то рядом. Возьми топор-присекатель и найди его - отличается поведением от обычных бобов.",
            "Если ошибёшься дважды - позову заведующего, он укажет точно. Три ошибки - и курятник не выдержит."
    );

    public static final List<String> ADVICE_STAGE_2 = List.of(
            "Если заблудился в шахте - просто подожди, Крот сам тебя найдёт и прокопает выход.",
            "Опасайся Вруна - он притворяется Кротом, но кукарекает иначе и ведёт только вглубь."
    );

    public static final List<String> ADVICE_STAGE_3 = List.of(
            "Дела плохи. Поговори с мудрым бобом - он знает больше, чем я, про то, что будет дальше.",
            "Если где-то бродит демонический боб - он не просто курица, будь осторожен."
    );

    public static final List<String> ADVICE_STAGE_4 = List.of(
            "ХЕРАБОБ пробудился. Это конец пути - готовься как следует перед встречей с ним.",
            "Больше подсказок у меня нет. Дальше только ты."
    );

    public static List<String> adviceForStage(int stage) {
        return switch (Math.max(0, Math.min(stage, 4))) {
            case 0 -> ADVICE_STAGE_0;
            case 1 -> ADVICE_STAGE_1;
            case 2 -> ADVICE_STAGE_2;
            case 3 -> ADVICE_STAGE_3;
            default -> ADVICE_STAGE_4;
        };
    }

    public static final List<String> WISE_LORE = List.of(
            "ко-ко... я помню времена, когда тут не было ни курятника, ни тебя.",
            "ХЕРАБОБ не всегда был таким. Раньше это был просто забытый баламут, с которым никто не разговаривал.",
            "если хочешь выжить против него - не ходи один, возьми лучшее снаряжение и не геройствуй.",
            "путеводитель молодой ещё, многого не видел. а я видел, как первый курятник сгорел дотла.",
            "запомни: каждый баламут мог стать твоим другом, если бы ты не промедлил."
    );

    public static final List<String> EPILOGUE = List.of(
            "...тишина. первая настоящая тишина с тех пор, как всё началось.",
            "ХЕРАБОБ побеждён. куры разбегаются по дворам - теперь здесь снова безопасно. почти.",
            "путеводитель молчит дольше обычного, а потом тихо говорит: 'ты справился. я не был уверен, что получится.'"
    );

    public static final List<String> CALL_ACK = List.of(
            "ко-ко!", "иду-иду!", "ко?.. ладно, иду."
    );

    public static final List<String> CALM_ACK = List.of(
            "ко-ко... ладно, успокоился.",
            "...хорошо, хорошо, не буду больше."
    );

    public static List<String> callLines(int stage) {
        if (stage >= 3) {
            return CALL_LATE;
        }
        if (stage >= 1) {
            return CALL_MID;
        }
        return CALL_EARLY;
    }
}
