package com.bobmod.story;

import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public final class CoopScanner {
    public record Result(BlockPos center, int minX, int maxX, int minZ, int maxZ, int y) {
    }

    private static final int MAX_CELLS = 360;

    private CoopScanner() {
    }

    public static Result scan(ServerLevel level, BlockPos start) {
        if (!isOpen(level, start)) {
            return null;
        }
        int y = start.getY();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        HashSet<Long> seen = new HashSet<>();
        HashSet<Long> walls = new HashSet<>();
        queue.add(start);
        seen.add(start.asLong());
        int minX = start.getX();
        int maxX = minX;
        int minZ = start.getZ();
        int maxZ = minZ;
        int fences = 0;
        boolean gate = false;
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (seen.size() > MAX_CELLS) {
                return null;
            }
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(d);
                if (isOpen(level, n)) {
                    if (seen.add(n.asLong())) {
                        queue.add(n);
                    }
                } else if (walls.add(n.asLong())) {
                    BlockState st = level.getBlockState(n);
                    if (st.is(BlockTags.FENCE_GATES)) {
                        gate = true;
                        fences++;
                    } else if (st.is(BlockTags.FENCES) || st.is(BlockTags.WALLS)) {
                        fences++;
                    }
                }
            }
        }
        if (!gate || fences < 6 || seen.size() < 4) {
            return null;
        }
        return new Result(new BlockPos((minX + maxX) / 2, y, (minZ + maxZ) / 2), minX, maxX, minZ, maxZ, y);
    }

    private static boolean isOpen(ServerLevel level, BlockPos p) {
        BlockState st = level.getBlockState(p);
        return st.getCollisionShape(level, p).isEmpty();
    }
}
