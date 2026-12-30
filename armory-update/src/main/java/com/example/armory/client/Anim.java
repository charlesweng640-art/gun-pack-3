package com.example.armory.client;

import net.minecraft.Util;

/** Frame-rate independent animation state for the gun in your hands. */
public final class Anim {
    public static float aim, kick, reload, sprint;
    public static float pendingPitch, pendingYaw;
    private static long last, inspectStart = -1;
    private static final float LENGTH = 4.2f;
    // time, yaw, pitch, roll, x, y, z
    private static final float[][] KEYS = {
            {0.00f, 0, 0, 0, 0, 0, 0},
            {0.60f, 62, 8, -28, -0.30f, 0.10f, 0.06f},
            {1.55f, 74, 4, -18, -0.32f, 0.11f, 0.06f},
            {2.35f, -28, 12, 55, -0.20f, 0.08f, 0.02f},
            {3.10f, -36, 8, 68, -0.20f, 0.09f, 0.02f},
            {3.60f, 8, 26, -8, -0.08f, 0.02f, 0},
            {4.20f, 0, 0, 0, 0, 0, 0}};

    public static void inspect() { inspectStart = Util.getMillis(); }
    public static void stopInspect() { inspectStart = -1; }

    public static void shot() {
        kick = Math.min(1.4f, kick + 1);
        stopInspect();
    }

    /** Called once per frame. Returns the milliseconds since the last frame. */
    static float frame(boolean aiming, boolean reloading) {
        long now = Util.getMillis();
        float dt = Math.min(100, now - last);
        last = now;
        aim = ease(aim, aiming ? 1 : 0, dt, 65);
        reload = ease(reload, reloading ? 1 : 0, dt, 110);
        kick = ease(kick, 0, dt, 70);
        var p = net.minecraft.client.Minecraft.getInstance().player;
        boolean running = p != null && p.isSprinting() && !aiming && !reloading && kick < 0.1f;
        sprint = ease(sprint, running ? 1 : 0, dt, 110);
        if (aiming || reloading) stopInspect();
        return dt;
    }

    private static float ease(float from, float to, float dt, float time) {
        return from + (to - from) * (1 - (float) Math.exp(-dt / time));
    }

    /** Current inspect pose as {yaw, pitch, roll, x, y, z}, or null when not inspecting. */
    static float[] inspectPose() {
        if (inspectStart < 0) return null;
        float t = (Util.getMillis() - inspectStart) / 1000f;
        if (t >= LENGTH) {
            stopInspect();
            return null;
        }
        int i = 0;
        while (t > KEYS[i + 1][0]) i++;
        // Catmull-Rom spline, so the gun never stops dead between poses
        float[] a = KEYS[Math.max(i - 1, 0)], b = KEYS[i], c = KEYS[i + 1], d = KEYS[Math.min(i + 2, KEYS.length - 1)];
        float u = (t - b[0]) / (c[0] - b[0]), u2 = u * u, u3 = u2 * u;
        float[] out = new float[6];
        for (int k = 1; k < 7; k++)
            out[k - 1] = 0.5f * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u2
                    + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u3);
        return out;
    }
}
