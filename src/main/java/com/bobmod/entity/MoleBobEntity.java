package com.bobmod.entity;

import com.bobmod.story.BobDialogue;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Боб крот: если игрок заблудился в шахте, Крот сам к нему спавнится и прокапывает
 * настоящий туннель 2х2 наружу, периодически подбадривая игрока репликами.
 */
public class MoleBobEntity extends BobEntity {
    private static final double LEAD_SPEED = 1.1D;
    /** Players currently being led by a Mole Bob, so we never spawn a second one for them. */
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private ServerPlayer leading;
    private BlockPos waypoint;
    private int chatCooldown = 0;
    private boolean introduced = false;

    public MoleBobEntity(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    public void beginLeading(ServerPlayer player) {
        this.leading = player;
        ACTIVE.add(player.getUUID());
    }

    public static boolean isBeingLed(ServerPlayer player) {
        return ACTIVE.contains(player.getUUID());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.leading == null || this.leading.isRemoved()) {
            if (this.leading != null) {
                ACTIVE.remove(this.leading.getUUID());
            }
            this.discard();
            return;
        }
        if (!introduced) {
            introduced = true;
            this.leading.displayClientMessage(BobDialogue.mole(pick(sl, BobDialogue.MOLE_LINES)), false);
        }
        double distSqr = this.distanceToSqr(this.leading);
        if (distSqr > 400.0D) {
            ACTIVE.remove(this.leading.getUUID());
            this.discard();
            return;
        }
        if (this.waypoint == null || this.tickCount % 60 == 0) {
            this.waypoint = findSurfaceWaypoint(sl, this.blockPosition());
        }
        if (this.waypoint == null) {
            return;
        }
        if (sl.canSeeSky(this.blockPosition()) && this.blockPosition().closerThan(this.waypoint, 3.0D)) {
            this.leading.displayClientMessage(BobDialogue.mole("ну вот и выход, дальше сам, не теряйся больше."), false);
            ACTIVE.remove(this.leading.getUUID());
            this.leading = null;
            return;
        }
        if (distSqr > 36.0D) {
            this.getNavigation().moveTo(this.leading, LEAD_SPEED);
            return;
        }
        if (this.tickCount % 10 == 0) {
            digStep(sl);
        }
        if (--chatCooldown <= 0) {
            chatCooldown = 120 + sl.random.nextInt(140);
            boolean story = sl.random.nextBoolean();
            this.leading.displayClientMessage(
                    story ? BobDialogue.mole(pick(sl, BobDialogue.MOLE_STORIES))
                          : BobDialogue.mole(pick(sl, BobDialogue.MOLE_PROGRESS)),
                    false);
        }
    }

    private void digStep(ServerLevel sl) {
        BlockPos here = this.blockPosition();
        int dx = Integer.signum(this.waypoint.getX() - here.getX());
        int dz = Integer.signum(this.waypoint.getZ() - here.getZ());
        int dy = this.waypoint.getY() > here.getY() ? 1 : 0;
        if (dx == 0 && dz == 0) {
            dx = 1;
        }
        BlockPos next = here.offset(dx, dy, dz);
        BlockPos side = dx != 0 ? next.offset(0, 0, 1) : next.offset(1, 0, 0);
        for (BlockPos p : new BlockPos[]{next, next.above(), side, side.above()}) {
            clear(sl, p);
        }
        sl.sendParticles(ParticleTypes.CRIT, next.getX() + 0.5D, next.getY() + 0.5D, next.getZ() + 0.5D, 4, 0.2D, 0.2D, 0.2D, 0.01D);
        this.getNavigation().moveTo(next.getX() + 0.5D, next.getY(), next.getZ() + 0.5D, LEAD_SPEED);
    }

    private static void clear(ServerLevel sl, BlockPos p) {
        BlockState st = sl.getBlockState(p);
        if (st.isAir() || st.is(BlockTags.FEATURES_CANNOT_REPLACE) || st.is(Blocks.BEDROCK) || st.is(Blocks.CHEST)
                || st.is(Blocks.SPAWNER) || st.is(BlockTags.PORTALS)) {
            return;
        }
        if (st.getDestroySpeed(sl, p) < 0 || st.is(net.minecraftforge.common.Tags.Blocks.ORES)) {
            return;
        }
        if (!st.getFluidState().isEmpty()) {
            return;
        }
        if (st.getCollisionShape(sl, p).isEmpty()) {
            return;
        }
        sl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        sl.playSound(null, p, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.4F, 1.0F);
    }

    private static BlockPos findSurfaceWaypoint(ServerLevel sl, BlockPos from) {
        for (int r = 2; r <= 40; r += 2) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    int wx = from.getX() + dx;
                    int wz = from.getZ() + dz;
                    int top = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
                    BlockPos surface = new BlockPos(wx, top, wz);
                    if (sl.canSeeSky(surface)) {
                        return surface;
                    }
                }
            }
        }
        return null;
    }

    private static String pick(ServerLevel sl, java.util.List<String> lines) {
        return lines.get(sl.random.nextInt(lines.size()));
    }
}
