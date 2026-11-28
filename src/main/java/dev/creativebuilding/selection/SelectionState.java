package dev.creativebuilding.selection;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class SelectionState {
    private static BlockPos firstCorner;
    private static BlockPos secondCorner;
    private static boolean airMode;
    private static final Set<BlockPos> individualBlocks = new LinkedHashSet<>();

    private SelectionState() {}

    public static void setFirstCorner(BlockPos pos) {
        firstCorner = pos.immutable();
        secondCorner = null;
    }

    public static void setSecondCorner(BlockPos pos) {
        if (firstCorner == null) {
            firstCorner = pos.immutable();
        } else {
            secondCorner = pos.immutable();
        }
    }

    public static void toggleIndividual(BlockPos pos) {
        BlockPos immutable = pos.immutable();
        if (!individualBlocks.remove(immutable)) {
            individualBlocks.add(immutable);
        }
    }

    public static boolean isSelected(BlockPos pos, Level level) {
        if (insideCuboid(pos)) {
            return airMode || !level.getBlockState(pos).isAir();
        }
        return individualBlocks.contains(pos) && (airMode || !level.getBlockState(pos).isAir());
    }

    public static boolean isSelected(BlockPos pos) {
        return insideCuboid(pos) || individualBlocks.contains(pos);
    }

    private static boolean insideCuboid(BlockPos pos) {
        if (firstCorner == null || secondCorner == null) return false;
        return pos.getX() >= Math.min(firstCorner.getX(), secondCorner.getX())
                && pos.getX() <= Math.max(firstCorner.getX(), secondCorner.getX())
                && pos.getY() >= Math.min(firstCorner.getY(), secondCorner.getY())
                && pos.getY() <= Math.max(firstCorner.getY(), secondCorner.getY())
                && pos.getZ() >= Math.min(firstCorner.getZ(), secondCorner.getZ())
                && pos.getZ() <= Math.max(firstCorner.getZ(), secondCorner.getZ());
    }

    public static boolean hasSelection() {
        return (firstCorner != null && secondCorner != null) || !individualBlocks.isEmpty();
    }

    public static boolean hasCuboid() {
        return firstCorner != null && secondCorner != null;
    }

    public static BlockPos firstCorner() { return firstCorner; }
    public static BlockPos secondCorner() { return secondCorner; }
    public static Set<BlockPos> individualBlocks() { return Collections.unmodifiableSet(individualBlocks); }
    public static boolean airMode() { return airMode; }
    public static void toggleAirMode() { airMode = !airMode; }

    public static void clear() {
        firstCorner = null;
        secondCorner = null;
        individualBlocks.clear();
    }

    public static void moveAll(int dx, int dy, int dz) {
        if (firstCorner != null) firstCorner = firstCorner.offset(dx, dy, dz);
        if (secondCorner != null) secondCorner = secondCorner.offset(dx, dy, dz);
        Set<BlockPos> moved = new LinkedHashSet<>();
        for (BlockPos pos : individualBlocks) moved.add(pos.offset(dx, dy, dz));
        individualBlocks.clear();
        individualBlocks.addAll(moved);
    }
}
