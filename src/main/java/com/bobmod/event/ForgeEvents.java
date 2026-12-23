package com.bobmod.event;

import com.bobmod.BobMod;
import com.bobmod.entity.BobEntity;
import com.bobmod.entity.GuideBobEntity;
import com.bobmod.entity.MoleBobEntity;
import com.bobmod.registry.ModEntities;
import com.bobmod.story.BobDialogue;
import com.bobmod.story.BobDiscovery;
import com.bobmod.story.BobStory;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import com.bobmod.entity.HerabobEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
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
        for (ServerPlayer p : sl.players()) {
            scanDiscoveries(sl, p);
            maybeSendMole(sl, p);
        }
    }

    /** Любой Боб в радиусе 16 блоков от игрока автоматически отмечается в книге открытий. */
    private static void scanDiscoveries(ServerLevel sl, ServerPlayer p) {
        AABB area = p.getBoundingBox().inflate(16.0D);
        List<BobEntity> nearby = sl.getEntitiesOfClass(BobEntity.class, area, b -> true);
        for (BobEntity b : nearby) {
            String key = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(b.getType()).getPath();
            if (BobDiscovery.markDiscovered(p, key)) {
                p.sendSystemMessage(Component.translatable("book.bobmod.discovered",
                        Component.translatable("entity.bobmod." + key)).withStyle(net.minecraft.ChatFormatting.GOLD));
            }
        }
    }

    /** Если игрок заблудился под землёй и рядом ещё нет Крота, иногда спавнит его на помощь. */
    private static void maybeSendMole(ServerLevel sl, ServerPlayer p) {
        if (MoleBobEntity.isBeingLed(p)) {
            return;
        }
        if (p.getY() >= sl.getSeaLevel() || sl.canSeeSky(p.blockPosition())) {
            return;
        }
        if (sl.random.nextInt(50) != 0) {
            return;
        }
        BlockPos spot = findOpenSpotNear(sl, p.blockPosition());
        if (spot == null) {
            return;
        }
        MoleBobEntity mole = ModEntities.MOLE_BOB.get().create(sl);
        if (mole == null) {
            return;
        }
        mole.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, p.getYRot(), 0.0F);
        sl.addFreshEntity(mole);
        mole.beginLeading(p);
    }

    private static BlockPos findOpenSpotNear(ServerLevel sl, BlockPos center) {
        for (int i = 0; i < 10; i++) {
            int dx = sl.random.nextInt(7) - 3;
            int dz = sl.random.nextInt(7) - 3;
            BlockPos p = center.offset(dx, 0, dz);
            if (sl.getBlockState(p).getCollisionShape(sl, p).isEmpty()
                    && sl.getBlockState(p.above()).getCollisionShape(sl, p.above()).isEmpty()
                    && !sl.getBlockState(p.below()).getCollisionShape(sl, p.below()).isEmpty()) {
                return p;
            }
        }
        return null;
    }

    /** Боб путеводитель встречает игрока в самом начале игры, один раз на игрока. */
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) {
            return;
        }
        if (sp.getPersistentData().getBoolean("bobmod:guide_met")) {
            return;
        }
        sp.getPersistentData().putBoolean("bobmod:guide_met", true);
        BlockPos spot = findOpenSpotNear(sl, sp.blockPosition());
        if (spot == null) {
            spot = sp.blockPosition();
        }
        Entity guide = ModEntities.GUIDE_BOB.get().create(sl);
        if (guide != null) {
            guide.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, sp.getYRot(), 0.0F);
            sl.addFreshEntity(guide);
            sp.sendSystemMessage(BobDialogue.guide(BobDialogue.GUIDE_INTRO.get(0)));
        }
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

    /** Эпилог: ХЕРАБОБ побеждён - история завершена, мудрый боб и путеводитель подводят итог. */
    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof HerabobEntity) || !(e.getEntity().level() instanceof ServerLevel sl)) {
            return;
        }
        for (ServerPlayer p : sl.players()) {
            for (String line : BobDialogue.EPILOGUE) {
                p.sendSystemMessage(BobDialogue.guide(line));
            }
        }
        BobStory.get(sl).setStage(5);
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
        root.then(sub("rabid", (sl, p, s) -> s.spawn(sl, ModEntities.RABID_BOB.get(), p.getX() + 2.0D, p.getY(), p.getZ())));
        root.then(sub("farmer", (sl, p, s) -> s.spawn(sl, ModEntities.FARMER_BOB.get(), p.getX() + 2.0D, p.getY(), p.getZ())));
        root.then(Commands.literal("stage").then(Commands.argument("n", IntegerArgumentType.integer(0, 4)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            BobStory.get(p.serverLevel()).setStage(IntegerArgumentType.getInteger(c, "n"));
            return 1;
        })));
        e.getDispatcher().register(root);
    }
}
