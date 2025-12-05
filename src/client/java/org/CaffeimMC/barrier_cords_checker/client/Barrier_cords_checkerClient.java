package org.CaffeimMC.barrier_cords_checker.client;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec2f;
import net.minecraft.registry.Registry;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class Barrier_cords_checkerClient implements ClientModInitializer {

    public static final Identifier BARRIER_SOUND_ID = Identifier.of("barrier_cords_checker", "barrier_change");
    public static final SoundEvent BARRIER_SOUND_EVENT = SoundEvent.of(BARRIER_SOUND_ID);

    private static void registerSounds() {
        Registry.register(Registries.SOUND_EVENT, BARRIER_SOUND_ID, BARRIER_SOUND_EVENT);
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(this::registerCommands);

        registerSounds();
    }

    private void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandRegistryAccess registryAccess) {
        dispatcher.register(
                literal("barriercheck")
                        .executes(context -> {
                            return executeBarrierCheck(context.getSource());
                        })
        );
    }

    private int executeBarrierCheck(FabricClientCommandSource source) {
        if (!BarrierData.isInitialized()) {
            source.sendFeedback(Text.literal("World Border data not yet initialized."));
            return 0;
        }

        if (BarrierData.getLerpTime() > 0 && BarrierData.hasLerpFinished()) {
            source.sendFeedback(Text.literal(String.format("World border change to %.1f finished.", BarrierData.getLerpTargetSize())).formatted(Formatting.GREEN));
        }

        double currentSize = BarrierData.getSize();
        double radius = currentSize / 2.0;
        long currentTime = System.currentTimeMillis();
        long lastUpdate = BarrierData.getLastUpdatedMillis();
        long timeElapsedSeconds = (currentTime - lastUpdate) / 1000;

        String timeString;
        if (timeElapsedSeconds < 60) {
            timeString = String.format("%d sec", timeElapsedSeconds);
        } else if (timeElapsedSeconds < 3600) {
            timeString = String.format("%d min %d sec", timeElapsedSeconds / 60, timeElapsedSeconds % 60);
        } else {
            timeString = String.format("%d hr %d min", timeElapsedSeconds / 3600, (timeElapsedSeconds % 3600) / 60);
        }

        MutableText message = Text.literal("=== World Border Info ===\n")
                .formatted(Formatting.GREEN, Formatting.BOLD);

        message.append(Text.literal("Last updated: ").formatted(Formatting.GREEN))
                .append(Text.literal(timeString + " ago").formatted(Formatting.WHITE))
                .append(Text.literal("\n"));

        message.append(Text.literal("Center (X, Z): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f, %.1f", BarrierData.getCenter().x, BarrierData.getCenter().y)).formatted(Formatting.WHITE))
                .append(Text.literal("\n"));
        message.append(Text.literal("Radius (Size): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f (Total: %.1f)", radius, currentSize)).formatted(Formatting.WHITE))
                .append(Text.literal("\n"));

        long durationMillis = BarrierData.getLerpTime();
        if (durationMillis > 0) {
            long timeElapsed = currentTime - lastUpdate;
            long remainingDuration = Math.max(0, durationMillis - timeElapsed);

            long remainingSeconds = remainingDuration / 1000;

            if (remainingDuration > 0) {
                message.append(Text.literal("\nMovement: ").formatted(Formatting.GREEN))
                        .append(Text.literal(String.format("Moving to %.1f in %d sec",
                                BarrierData.getLerpTargetSize(),
                                remainingSeconds)).formatted(Formatting.WHITE));
            }
        }

        message.append(Text.literal("\n--- Coordinates ---\n").formatted(Formatting.GREEN, Formatting.UNDERLINE));
        message.append(Text.literal("North (Z-): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f", BarrierData.getCenter().y - radius)).formatted(Formatting.WHITE))
                .append(Text.literal(" | South (Z+): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f", BarrierData.getCenter().y + radius)).formatted(Formatting.WHITE))
                .append(Text.literal("\n"));
        message.append(Text.literal("West (X-): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f", BarrierData.getCenter().x - radius)).formatted(Formatting.WHITE))
                .append(Text.literal(" | East (X+): ").formatted(Formatting.GREEN))
                .append(Text.literal(String.format("%.1f", BarrierData.getCenter().x + radius)).formatted(Formatting.WHITE));

        source.sendFeedback(message);
        return Command.SINGLE_SUCCESS;
    }
}