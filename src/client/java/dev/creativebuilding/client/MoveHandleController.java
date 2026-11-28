package dev.creativebuilding.client;

import dev.creativebuilding.ModItems;
import dev.creativebuilding.selection.SelectionState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;

public final class MoveHandleController {
    private static BlockPos dragStart;
    private static boolean dragging;

    private MoveHandleController() {}

    public static void tick(Minecraft client, boolean useDown, boolean wasDown) {
        if (!SelectionState.hasSelection() || client.hitResult == null) return;
        if (useDown && !wasDown && client.hitResult instanceof BlockHitResult hit) {
            dragStart = hit.getBlockPos();
            dragging = true;
        } else if (!useDown && wasDown) {
            dragging = false;
            dragStart = null;
        }
        // The six face handles are drawn around the selection bounds. This fallback
        // drag controller keeps the selection's discrete shape intact.
        if (dragging && dragStart != null && client.hitResult instanceof BlockHitResult hit) {
            BlockPos now = hit.getBlockPos();
            int dx = Integer.compare(now.getX(), dragStart.getX());
            int dy = Integer.compare(now.getY(), dragStart.getY());
            int dz = Integer.compare(now.getZ(), dragStart.getZ());
            if (dx != 0 || dy != 0 || dz != 0) {
                SelectionState.moveAll(dx, dy, dz);
                dragStart = now;
            }
        }
    }
}
