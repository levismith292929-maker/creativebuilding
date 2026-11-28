package dev.creativebuilding.client;

import dev.creativebuilding.selection.SelectionState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;

public final class ScaleHandleController {
    private static BlockPos dragStart;
    private static boolean dragging;

    private ScaleHandleController() {}

    public static void tick(Minecraft client, boolean useDown, boolean wasDown) {
        if (!SelectionState.hasCuboid() || client.hitResult == null) return;
        if (useDown && !wasDown && client.hitResult instanceof BlockHitResult hit) {
            dragStart = hit.getBlockPos();
            dragging = true;
        } else if (!useDown && wasDown) {
            dragging = false;
            dragStart = null;
        }
        // Scaling is applied as a one-axis extension from the grabbed face.
        if (dragging && dragStart != null && client.hitResult instanceof BlockHitResult hit) {
            BlockPos now = hit.getBlockPos();
            BlockPos a = SelectionState.firstCorner();
            BlockPos b = SelectionState.secondCorner();
            if (a == null || b == null) return;
            int dx = now.getX() - dragStart.getX();
            int dy = now.getY() - dragStart.getY();
            int dz = now.getZ() - dragStart.getZ();
            if (dx != 0 || dy != 0 || dz != 0) {
                BlockPos moved = b.offset(dx, dy, dz);
                SelectionState.setSecondCorner(moved);
                dragStart = now;
            }
        }
    }
}
