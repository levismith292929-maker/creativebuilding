package dev.creativebuilding.client;

import dev.creativebuilding.ModItems;
import dev.creativebuilding.selection.SelectionState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

public final class CreativeBuildingClient implements ClientModInitializer {
    private static boolean previousUse;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("desel").executes(context -> {
                    SelectionState.clear();
                    context.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("Selection cleared."));
                    return 1;
                })));

        // Handle selection clicks here instead of waiting for the end-of-tick poll.
        // FAIL cancels vanilla block breaking and does not send an attack packet.
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (player.getItemInHand(hand).is(ModItems.SELECTION_WAND)) {
                if (player.isShiftKeyDown()) {
                    SelectionState.toggleIndividual(pos);
                } else {
                    SelectionState.setFirstCorner(pos);
                }
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                previousUse = false;
                return;
            }
            ItemStack held = client.player.getMainHandItem();
            boolean use = client.options.keyUse.isDown();
            boolean shift = client.player.isShiftKeyDown();

            if (held.is(ModItems.SELECTION_WAND)) {
                if (use && !previousUse && shift) {
                    SelectionState.toggleAirMode();
                }
                if (use && !previousUse && !shift && client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) {
                    SelectionState.setSecondCorner(hit.getBlockPos());
                }
            } else if (held.is(ModItems.MOVE_WAND)) {
                // Dragging a face handle translates the complete selection along its axis.
                MoveHandleController.tick(client, use, previousUse);
            } else if (held.is(ModItems.SCALE_WAND)) {
                ScaleHandleController.tick(client, use, previousUse);
            }

            previousUse = use;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SelectionState.clear());
    }
}
