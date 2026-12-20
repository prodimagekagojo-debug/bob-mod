package com.bobmod.story;

import com.bobmod.entity.BalamutBobEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import java.util.List;
import com.bobmod.entity.BobEntity;
import com.bobmod.entity.RipperBobEntity;
import com.bobmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Per-world "Bob story" state: quest stage, and each player's count of wrong cuts with
 * the Prisekatel axe (2 wrong cuts summons a Manager Bob to help; 3 destroys the coop
 * and scatters the flock, per spec).
 */
public class BobStory extends SavedData {
    private static final String ID = "bobmod_story";

    private int stage = 0;
    private boolean started = false;
    private final Map<UUID, Integer> wrongCuts = new HashMap<>();

    public static BobStory get(ServerLevel level) {
        DimensionDataStorage storage = level.getServer().overworld().getDataStorage();
        return storage.computeIfAbsent(BobStory::load, BobStory::new, ID);
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("stage", stage);
        tag.putBoolean("started", started);
        CompoundTag wc = new CompoundTag();
        wrongCuts.forEach((uuid, n) -> wc.putInt(uuid.toString(), n));
        tag.put("wrongCuts", wc);
        return tag;
    }

    public static BobStory load(CompoundTag tag) {
        BobStory s = new BobStory();
        s.stage = tag.getInt("stage");
        s.started = tag.getBoolean("started");
        CompoundTag wc = tag.getCompound("wrongCuts");
        for (String key : wc.getAllKeys()) {
            s.wrongCuts.put(UUID.fromString(key), wc.getInt(key));
        }
        return s;
    }

    public String status() {
        return "Стадия сюжета Бобов: " + stage + (started ? " (идёт)" : " (не начат)");
    }

    public int stage() {
        return this.stage;
    }

    public void setStage(int n) {
        this.stage = n;
        setDirty();
    }

    public void reset() {
        this.stage = 0;
        this.started = false;
        this.wrongCuts.clear();
        setDirty();
    }

    public void forceStart(ServerLevel sl, ServerPlayer p) {
        this.started = true;
        this.stage = 0;
        setDirty();
        spawnNear(sl, p, ModEntities.WISE_BOB.get());
        spawnNear(sl, p, ModEntities.GUIDE_BOB.get());
        p.sendSystemMessage(BobDialogue.guide(pick(sl, BobDialogue.GUIDE_INTRO)));
        p.sendSystemMessage(BobDialogue.wise(pick(sl, BobDialogue.WISE_INTRO)));
        p.sendSystemMessage(BobDialogue.guide(pick(sl, BobDialogue.GUIDE_WARN_BALAMUT)));
    }

    /** Ticked roughly once a second from ForgeEvents. Watches for a finished coop (fence
     *  + gate) with at least one plain Bob inside and, the first time it finds one,
     *  randomly corrupts one of the Bobs into a Balamut Bob. */
    public void pass(ServerLevel sl) {
        if (this.started) {
            return;
        }
        for (ServerPlayer p : sl.players()) {
            CoopScanner.Result coop = CoopScanner.scan(sl, p.blockPosition());
            if (coop == null) {
                continue;
            }
            AABB area = new AABB(coop.minX(), coop.y() - 1, coop.minZ(), coop.maxX() + 1, coop.y() + 3, coop.maxZ() + 1);
            List<BobEntity> candidates = sl.getEntitiesOfClass(BobEntity.class, area,
                    b -> !b.isBoss() && !(b instanceof BalamutBobEntity));
            if (candidates.isEmpty()) {
                continue;
            }
            this.started = true;
            setDirty();
            BobEntity victim = candidates.get(sl.random.nextInt(candidates.size()));
            corruptIntoBalamut(sl, victim);
            p.sendSystemMessage(BobDialogue.guide(pick(sl, BobDialogue.GUIDE_INTRO)));
            p.sendSystemMessage(BobDialogue.guide(pick(sl, BobDialogue.GUIDE_WARN_BALAMUT)));
            return;
        }
    }

    private static void corruptIntoBalamut(ServerLevel sl, BobEntity victim) {
        Entity bal = ModEntities.BALAMUT_BOB.get().create(sl);
        if (bal == null) {
            return;
        }
        bal.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), 0.0F);
        sl.addFreshEntity(bal);
        sl.sendParticles(ParticleTypes.SMOKE, victim.getX(), victim.getY() + 0.3D, victim.getZ(), 12, 0.2D, 0.2D, 0.2D, 0.01D);
        sl.playSound(null, victim.blockPosition(), SoundEvents.CHICKEN_HURT, SoundSource.NEUTRAL, 1.0F, 0.1F);
        victim.discard();
    }

    public void spawnBalamut(ServerLevel sl) {
        withAnyPlayer(sl, p -> spawnNear(sl, p, ModEntities.BALAMUT_BOB.get()));
    }

    public void spawnRipper(ServerLevel sl) {
        withAnyPlayer(sl, p -> spawnNear(sl, p, ModEntities.RIPPER_BOB.get()));
    }

    public void spawnManager(ServerLevel sl) {
        withAnyPlayer(sl, p -> spawnNear(sl, p, ModEntities.MANAGER_BOB.get()));
    }

    public void spawnWise(ServerLevel sl) {
        withAnyPlayer(sl, p -> spawnNear(sl, p, ModEntities.WISE_BOB.get()));
    }

    public void startFinal(ServerLevel sl) {
        withAnyPlayer(sl, p -> {
            this.stage = 4;
            setDirty();
            spawnNear(sl, p, ModEntities.HERABOB.get());
            p.sendSystemMessage(BobDialogue.hera(pick(sl, BobDialogue.HERA_INTRO)));
        });
    }

    public void spawn(ServerLevel sl, EntityType<?> type, double x, double y, double z) {
        Entity e = type.create(sl);
        if (e != null) {
            e.moveTo(x, y, z, 0.0F, 0.0F);
            sl.addFreshEntity(e);
        }
    }

    public static void spawnHelper(ServerLevel sl, ServerPlayer p, boolean liar) {
        EntityType<?> type = liar ? ModEntities.LIAR_BOB.get() : ModEntities.MOLE_BOB.get();
        spawnNear(sl, p, type);
    }

    public void onBalamutCut(ServerPlayer sp, BalamutBobEntity bal) {
        sp.sendSystemMessage(Component.literal("Баламут обезврежен!"));
        if (this.stage < 1) {
            this.stage = 1;
            setDirty();
        }
    }

    public void onBalamutTransformed(ServerLevel sl, BalamutBobEntity bal) {
        for (ServerPlayer p : sl.players()) {
            p.sendSystemMessage(BobDialogue.guide(pick(sl, BobDialogue.DEMONIC_WARN)));
        }
    }

    public void onPhoneCall(ServerPlayer sp) {
        if (this.stage < 1) {
            this.stage = 1;
            setDirty();
        }
    }

    /** Reserved hook for future story pacing around the Ripper Bob's kills. */
    public void onRipperKill(RipperBobEntity ripper, BobEntity victim) {
    }

    public void onWrongCut(ServerPlayer sp, BobEntity bob) {
        int n = this.wrongCuts.merge(sp.getUUID(), 1, Integer::sum);
        setDirty();
        if (n == 2) {
            sp.sendSystemMessage(BobDialogue.guide(pick(sp.serverLevel(), BobDialogue.GUIDE_MISTAKE_2)));
            spawnNear(sp.serverLevel(), sp, ModEntities.MANAGER_BOB.get());
            return;
        }
        if (n < 3) {
            sp.sendSystemMessage(BobDialogue.guide(pick(sp.serverLevel(), BobDialogue.GUIDE_MISTAKE_1)));
            return;
        }
        this.wrongCuts.put(sp.getUUID(), 0);
        sp.sendSystemMessage(BobDialogue.guide(pick(sp.serverLevel(), BobDialogue.COOP_DESTROYED)));
        destroyCoop(sp.serverLevel(), bob.blockPosition());
    }

    private void destroyCoop(ServerLevel sl, BlockPos near) {
        CoopScanner.Result coop = CoopScanner.scan(sl, near);
        AABB area = coop != null
                ? new AABB(coop.minX(), coop.y() - 1, coop.minZ(), coop.maxX() + 1, coop.y() + 3, coop.maxZ() + 1)
                : new AABB(near).inflate(6.0D);
        if (coop != null) {
            for (BlockPos p : BlockPos.betweenClosed(
                    new BlockPos(coop.minX(), coop.y(), coop.minZ()),
                    new BlockPos(coop.maxX(), coop.y(), coop.maxZ()))) {
                if (sl.getBlockState(p).is(BlockTags.FENCE_GATES)) {
                    sl.destroyBlock(p, false);
                }
            }
        }
        sl.getEntitiesOfClass(BobEntity.class, area).forEach(b -> {
            if (b.isBoss()) {
                return;
            }
            double angle = sl.random.nextDouble() * Math.PI * 2;
            b.setDeltaMovement(Math.cos(angle) * 0.6D, 0.35D, Math.sin(angle) * 0.6D);
            b.hurtMarked = true;
        });
        sl.playSound(null, near, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
    }

    private static String pick(ServerLevel sl, java.util.List<String> lines) {
        return lines.get(sl.random.nextInt(lines.size()));
    }

    private static void withAnyPlayer(ServerLevel sl, Consumer<ServerPlayer> action) {
        if (!sl.players().isEmpty()) {
            action.accept(sl.players().get(0));
        }
    }

    private static void spawnNear(ServerLevel sl, ServerPlayer p, EntityType<?> type) {
        Entity e = type.create(sl);
        if (e == null) {
            return;
        }
        double angle = sl.random.nextDouble() * Math.PI * 2;
        double x = p.getX() + Math.cos(angle) * 3.0D;
        double z = p.getZ() + Math.sin(angle) * 3.0D;
        e.moveTo(x, p.getY(), z, p.getYRot(), 0.0F);
        sl.addFreshEntity(e);
    }
}
