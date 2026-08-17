package com.BreadRes.DesertStorms.client.screenshake;

import net.minecraft.client.Camera;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ScreenShakeHandler {
    private static final List<ScreenshakeInstance> ACTIVE = new ArrayList<>();

    private ScreenShakeHandler() {}

    public static void add(ScreenshakeInstance shake) {
        if (shake != null) ACTIVE.add(shake);
    }

    public static void clear() {
        ACTIVE.clear();
    }

    public static void tick() {
        Iterator<ScreenshakeInstance> iterator = ACTIVE.iterator();
        while (iterator.hasNext()) {
            ScreenshakeInstance shake = iterator.next();
            shake.tick();
            if (shake.isExpired()) iterator.remove();
        }
    }

    public static float getIntensity(Camera camera) {
        float total = 0f;
        for (ScreenshakeInstance shake : ACTIVE) {
            total += Math.max(0f, shake.getStrength(camera));
        }
        return Math.min(total, 10f);
    }
}
