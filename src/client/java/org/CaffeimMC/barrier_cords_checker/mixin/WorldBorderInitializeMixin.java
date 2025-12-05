package org.CaffeimMC.barrier_cords_checker.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket;
import org.CaffeimMC.barrier_cords_checker.client.BarrierData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class WorldBorderInitializeMixin {

    @Inject(method = "onWorldBorderInitialize", at = @At("TAIL"))
    private void onWorldBorderInitialize(WorldBorderInitializeS2CPacket packet, CallbackInfo ci) {

        double centerX = packet.getCenterX();
        double centerZ = packet.getCenterZ();
        double size = packet.getSize();


        double targetSize = size;
        long duration = 0L;


        try {

            try {
                targetSize = (double) packet.getClass().getMethod("getSizeLerpTarget").invoke(packet);
                duration = (long) packet.getClass().getMethod("getSizeLerpTime").invoke(packet);
            } catch (Exception e1) {

                try {
                    targetSize = (double) packet.getClass().getMethod("getTargetSize").invoke(packet);
                    duration = (long) packet.getClass().getMethod("getTargetTime").invoke(packet);
                } catch (Exception e2) {

                    try {
                        targetSize = (double) packet.getClass().getMethod("getBoundaryTarget").invoke(packet);
                        duration = (long) packet.getClass().getMethod("getBoundaryTargetRemainingDuration").invoke(packet);
                    } catch (Exception e3) {
                        try {
                            targetSize = (double) packet.getClass().getMethod("getInterpolationTarget").invoke(packet);
                            duration = (long) packet.getClass().getMethod("getInterpolationDuration").invoke(packet);
                        } catch (Exception e4) {

                            System.out.println("[BCC] Could not find interpolation methods, using default values");
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[BCC] Error getting interpolation data: " + e.getMessage());

            targetSize = size;
            duration = 0L;
        }


        BarrierData.update(centerX, centerZ, size, targetSize, duration);

        System.out.println("[BCC] World Border Initialized:");
        System.out.println("  Center: (" + centerX + ", " + centerZ + ")");
        System.out.println("  Size: " + size);
        System.out.println("  Target Size: " + targetSize);
        System.out.println("  Duration: " + duration + " ticks");


        if (Math.abs(targetSize - size) > 0.001 && duration > 0) {
            System.out.println("  Border is changing from " + size + " to " + targetSize +
                    " over " + duration + " ticks");
        }
    }
}