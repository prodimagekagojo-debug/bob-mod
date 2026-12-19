package com.bobmod.event;

import com.bobmod.BobMod;
import com.bobmod.registry.ModEntities;
import com.bobmod.story.BobStory;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BobMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side.isClient()) {
            return;
        }
        if (!(e.level instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) {
            return;
        }
        if (sl.getGameTime() % 20L != 0L) {
            return;
        }
        BobStory.get(sl).pass(sl);
    }

    private interface Action {
        void run(ServerLevel sl, ServerPlayer p, BobStory s);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(String name, Action action) {
        return Commands.literal(name).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            ServerLevel sl = p.serverLevel();
            action.run(sl, p, BobStory.get(sl));
            return 1;
        });
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("bob").requires(s -> s.hasPermission(2));
        root.then(sub("status", (sl, p, s) -> p.sendSystemMessage(Component.literal(s.status()))));
        root.then(sub("start", (sl, p, s) -> s.forceStart(sl, p)));
        root.then(sub("reset", (sl, p, s) -> {
            s.reset();
            p.sendSystemMessage(Component.literal("Сюжет сброшен."));
        }));
        root.then(sub("balamut", (sl, p, s) -> s.spawnBalamut(sl)));
        root.then(sub("ripper", (sl, p, s) -> s.spawnRipper(sl)));
        root.then(sub("manager", (sl, p, s) -> s.spawnManager(sl)));
        root.then(sub("wise", (sl, p, s) -> s.spawnWise(sl)));
        root.then(sub("hera", (sl, p, s) -> s.startFinal(sl)));
        root.then(sub("demonic", (sl, p, s) -> s.spawn(sl, ModEntities.DEMONIC_BOB.get(), p.getX() + 3.0D, p.getY(), p.getZ())));
        root.then(sub("mole", (sl, p, s) -> BobStory.spawnHelper(sl, p, false)));
        root.then(sub("liar", (sl, p, s) -> BobStory.spawnHelper(sl, p, true)));
        root.then(Commands.literal("stage").then(Commands.argument("n", IntegerArgumentType.integer(0, 4)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            BobStory.get(p.serverLevel()).setStage(IntegerArgumentType.getInteger(c, "n"));
            return 1;
        })));
        e.getDispatcher().register(root);
    }
}
