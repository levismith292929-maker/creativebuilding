package dev.creativebuilding.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import dev.creativebuilding.ModItems;
import dev.creativebuilding.selection.SelectionState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class CreativeBuildingClient implements ClientModInitializer {
    private static boolean previousUse;
    private static boolean previousAttack;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("desel").executes(context -> {
                    SelectionState.clear();
                    context.getSource().sendFeedback(net.minecraft.network.chat.Component.literal("Selection cleared."));
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                previousUse = false;
                previousAttack = false;
                return;
            }
            ItemStack held = client.player.getMainHandItem();
            boolean use = client.options.keyUse.isDown();
            boolean attack = client.options.keyAttack.isDown();
            boolean shift = client.player.isShiftKeyDown();

            if (held.is(ModItems.SELECTION_WAND)) {
                if (use && !previousUse && shift) {
                    SelectionState.toggleAirMode();
                    client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            "Air mode " + (SelectionState.airMode() ? "enabled" : "disabled")), true);
                }
                if (attack && !previousAttack && client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) {
                    BlockPos pos = hit.getBlockPos();
                    if (shift) SelectionState.toggleIndividual(pos);
                    else SelectionState.setFirstCorner(pos);
                }
                if (use && !previousUse && !shift && client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) {
                    SelectionState.setSecondCorner(hit.getBlockPos());
                }
            } else if (held.is(ModItems.MOVE_WAND)) {
                // Dragging a face handle translates the complete selection along its axis.
                // The interactive handle controller is initialized in the client module.
                MoveHandleController.tick(client, use, previousUse);
            } else if (held.is(ModItems.SCALE_WAND)) {
                ScaleHandleController.tick(client, use, previousUse);
            }

            previousUse = use;
            previousAttack = attack;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SelectionState.clear());
    }
}
