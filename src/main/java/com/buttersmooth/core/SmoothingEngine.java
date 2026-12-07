package com.buttersmooth.core;

import com.buttersmooth.ButterSmoothClient;
import com.buttersmooth.config.ButterSmoothConfig;
import net.minecraft.util.math.Vec3d;

public final class SmoothingEngine {
    private static long lastFrameNanos = 0L;
    private static double rawDt = 1.0 / 60.0;
    private static double smoothedDt = 1.0 / 60.0;
    private static double estimatedFps = 60.0;

    // Mouse residual smoothing state
    private static double smoothedDeltaX = 0.0;
    private static double smoothedDeltaY = 0.0;

    // Camera position smoothing state
    private static boolean hasCameraPos = false;
    private static double camX = 0.0;
    private static double camY = 0.0;
    private static double camZ = 0.0;

    private SmoothingEngine() {}

    public static void onFrameStart() {
        long now = System.nanoTime();
        if (lastFrameNanos == 0L) {
            lastFrameNanos = now;
            return;
        }
        double dt = (now - lastFrameNanos) / 1_000_000_000.0;
        lastFrameNanos = now;

        // Clamp extreme pauses (e.g., world load or alt-tab)
        dt = Math.max(0.0005, Math.min(dt, 0.25));
        rawDt = dt;

        // Exponential moving average of frame time for spike detection & FPS estimation
        smoothedDt = smoothedDt + (dt - smoothedDt) * 0.15;
        if (smoothedDt > 0.0001) {
            estimatedFps = 1.0 / smoothedDt;
        }
    }

    public static double getEstimatedFps() {
        return estimatedFps;
    }

    public static double getEffectiveDt() {
        ButterSmoothConfig cfg = ButterSmoothClient.CONFIG;
        if (cfg.spikeDampening && rawDt > smoothedDt * 1.65) {
            // Dampen single-frame micro-stutter spikes so motion doesn't jump abruptly
            return smoothedDt * 1.35;
        }
        return rawDt;
    }

    /**
     * Computes a low-FPS boost factor in [0.0, 1.0].
     * At >= 60 FPS -> 0.0 (minimal smoothing).
     * At <= 25 FPS -> 1.0 (full configured low-FPS smoothing boost).
     */
    private static double getLowFpsFactor(ButterSmoothConfig cfg) {
        if (estimatedFps >= 60.0 || cfg.lowFpsBoostStrength <= 0.0) {
            return 0.0;
        }
        double t = (60.0 - estimatedFps) / (60.0 - 25.0);
        t = Math.max(0.0, Math.min(1.0, t));
        return t * cfg.lowFpsBoostStrength;
    }

    public static double[] smoothMouseDelta(double deltaX, double deltaY) {
        ButterSmoothConfig cfg = ButterSmoothClient.CONFIG;
        if (!cfg.enabled) {
            smoothedDeltaX = 0.0;
            smoothedDeltaY = 0.0;
            return new double[]{deltaX, deltaY};
        }

        double dt = getEffectiveDt();
        double lowFpsFactor = getLowFpsFactor(cfg);

        // Lower responsiveness = smoother; scale down gently at low FPS
        double rate = cfg.mouseResponsiveness * (1.0 - 0.45 * lowFpsFactor);

        // Velocity-adaptive flick protection: fast flicks stay crisp & responsive
        if (cfg.adaptiveFlickProtection) {
            double speed = Math.hypot(deltaX, deltaY);
            if (speed > 18.0) {
                double flickBoost = Math.min(2.5, 1.0 + (speed - 18.0) / 35.0);
                rate *= flickBoost;
            }
        }

        double alpha = 1.0 - Math.exp(-rate * dt);
        alpha = Math.max(0.08, Math.min(1.0, alpha));

        smoothedDeltaX += (deltaX - smoothedDeltaX) * alpha;
        smoothedDeltaY += (deltaY - smoothedDeltaY) * alpha;

        // Prevent tiny sub-pixel drift when mouse is stationary
        if (Math.abs(deltaX) < 1e-4 && Math.abs(smoothedDeltaX) < 1e-3) {
            smoothedDeltaX = 0.0;
        }
        if (Math.abs(deltaY) < 1e-4 && Math.abs(smoothedDeltaY) < 1e-3) {
            smoothedDeltaY = 0.0;
        }

        return new double[]{smoothedDeltaX, smoothedDeltaY};
    }

    public static Vec3d smoothCameraPosition(Vec3d targetPos) {
        ButterSmoothConfig cfg = ButterSmoothClient.CONFIG;
        if (!cfg.enabled || targetPos == null) {
            hasCameraPos = false;
            return targetPos;
        }

        if (!hasCameraPos) {
            camX = targetPos.x;
            camY = targetPos.y;
            camZ = targetPos.z;
            hasCameraPos = true;
            return targetPos;
        }

        double dx = targetPos.x - camX;
        double dy = targetPos.y - camY;
        double dz = targetPos.z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        // Snap immediately on teleports, respawns, or high-speed elytra/boat jumps
        if (distSq > 9.0) {
            camX = targetPos.x;
            camY = targetPos.y;
            camZ = targetPos.z;
            return targetPos;
        }

        double dt = getEffectiveDt();
        double lowFpsFactor = getLowFpsFactor(cfg);
        double rate = cfg.cameraPosResponsiveness * (1.0 - 0.40 * lowFpsFactor);
        double alpha = 1.0 - Math.exp(-rate * dt);
        alpha = Math.max(0.12, Math.min(1.0, alpha));

        camX += dx * alpha;
        camY += dy * alpha;
        camZ += dz * alpha;

        return new Vec3d(camX, camY, camZ);
    }

    public static void reset() {
        hasCameraPos = false;
        smoothedDeltaX = 0.0;
        smoothedDeltaY = 0.0;
    }
}
