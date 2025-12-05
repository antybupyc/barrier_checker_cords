package org.CaffeimMC.barrier_cords_checker.client;

import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.MathHelper;

public class BarrierData {
    private static Vec2f center = new Vec2f(0, 0);
    private static double startSize = 0.0;
    private static double lerpTargetSize = 0.0;
    private static long lerpTime = 0;
    private static long lerpStartTimeMillis = 0;

    public static void update(double centerX, double centerZ, double currentSize, double targetSize, long duration) {
        BarrierData.center = new Vec2f((float) centerX, (float) centerZ);
        BarrierData.startSize = currentSize;
        BarrierData.lerpTargetSize = targetSize;
        BarrierData.lerpTime = duration;
        BarrierData.lerpStartTimeMillis = System.currentTimeMillis();
    }

    public static Vec2f getCenter() {
        return center;
    }

    public static double getSize() {
        if (lerpTime <= 0) {
            return startSize;
        }

        long durationMillis = lerpTime;
        long timeElapsedMillis = System.currentTimeMillis() - lerpStartTimeMillis;

        if (timeElapsedMillis >= durationMillis) {
            double finalSize = lerpTargetSize;
            resetLerpState();
            return finalSize;
        }

        double progress = (double) timeElapsedMillis / durationMillis;
        return MathHelper.lerp(progress, startSize, lerpTargetSize);
    }

    public static void resetLerpState() {
        startSize = lerpTargetSize;
        lerpTime = 0;
        lerpTargetSize = startSize;
    }

    public static boolean hasLerpFinished() {
        if (lerpTime > 0) {
            long durationMillis = lerpTime;
            long timeElapsedMillis = System.currentTimeMillis() - lerpStartTimeMillis;
            return timeElapsedMillis >= durationMillis;
        }
        return false;
    }

    public static long getLastUpdatedMillis() {
        return lerpStartTimeMillis;
    }

    public static double getLerpTargetSize() {
        return lerpTargetSize;
    }

    public static long getLerpTime() {
        return lerpTime;
    }

    public static boolean isInitialized() {
        return lerpStartTimeMillis > 0;
    }

    public static double getStartSize() {
        return startSize;
    }
}